#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
Swagger API测试工具
功能：
1. 从Swagger/OpenAPI文档读取接口信息
2. 交互式测试接口（类似Swagger UI）
3. 记录测试结果
4. 导出测试结果为Excel和Word文档
"""

import sys
import json
import time
import argparse
from datetime import datetime
from typing import Dict, List, Optional, Any
import requests
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry

# 配置输出编码（Windows控制台）
if sys.platform == 'win32':
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

try:
    from openpyxl import Workbook
    from openpyxl.styles import Font, Alignment, PatternFill, Border, Side
    from openpyxl.utils import get_column_letter
    HAS_OPENPYXL = True
except ImportError:
    HAS_OPENPYXL = False
    print("警告: 未安装openpyxl，Excel导出功能将不可用。请运行: pip install openpyxl")

try:
    from docx import Document
    from docx.shared import Pt, Inches, RGBColor
    from docx.enum.text import WD_ALIGN_PARAGRAPH
    HAS_DOCX = True
except ImportError:
    HAS_DOCX = False
    print("警告: 未安装python-docx，Word导出功能将不可用。请运行: pip install python-docx")


class SwaggerAPITester:
    """Swagger API测试器"""
    
    def __init__(self, base_url: str, api_docs_path: str = "/v3/api-docs"):
        """
        初始化测试器
        :param base_url: 后端服务地址，如 http://localhost:8081
        :param api_docs_path: OpenAPI文档路径，默认 /v3/api-docs
        """
        self.base_url = base_url.rstrip('/')
        self.api_docs_path = api_docs_path
        self.api_docs = None
        self.token = None
        self.session = requests.Session()
        
        # 配置重试策略
        retry_strategy = Retry(
            total=3,
            backoff_factor=1,
            status_forcelist=[429, 500, 502, 503, 504]
        )
        adapter = HTTPAdapter(max_retries=retry_strategy)
        self.session.mount("http://", adapter)
        self.session.mount("https://", adapter)
        
        # 测试结果
        self.test_results: List[Dict] = []
        self.test_summary = {
            "total": 0,
            "passed": 0,
            "failed": 0,
            "skipped": 0,
            "start_time": None,
            "end_time": None
        }
    
    def log(self, message: str, level: str = "INFO"):
        """日志输出"""
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        print(f"[{timestamp}] [{level}] {message}")
    
    def load_api_docs(self) -> bool:
        """加载OpenAPI文档"""
        try:
            url = f"{self.base_url}{self.api_docs_path}"
            self.log(f"正在加载API文档: {url}")
            response = self.session.get(url, timeout=10)
            
            if response.status_code == 200:
                self.api_docs = response.json()
                self.log("API文档加载成功", "SUCCESS")
                return True
            else:
                self.log(f"加载API文档失败，状态码: {response.status_code}", "ERROR")
                return False
        except Exception as e:
            self.log(f"加载API文档异常: {str(e)}", "ERROR")
            return False
    
    def get_all_endpoints(self) -> List[Dict]:
        """获取所有接口端点"""
        if not self.api_docs:
            return []
        
        endpoints = []
        paths = self.api_docs.get("paths", {})
        
        for path, methods in paths.items():
            for method, details in methods.items():
                if method.upper() in ["GET", "POST", "PUT", "DELETE", "PATCH"]:
                    endpoint = {
                        "path": path,
                        "method": method.upper(),
                        "summary": details.get("summary", ""),
                        "description": details.get("description", ""),
                        "operationId": details.get("operationId", ""),
                        "tags": details.get("tags", []),
                        "parameters": details.get("parameters", []),
                        "requestBody": details.get("requestBody"),
                        "responses": details.get("responses", {}),
                        "security": details.get("security", [])
                    }
                    endpoints.append(endpoint)
        
        return endpoints
    
    def format_parameter_value(self, param: Dict, value: str) -> Any:
        """格式化参数值"""
        param_type = param.get("schema", {}).get("type", "string")
        
        if param_type == "integer":
            try:
                return int(value)
            except ValueError:
                return value
        elif param_type == "number":
            try:
                return float(value)
            except ValueError:
                return value
        elif param_type == "boolean":
            return value.lower() in ["true", "1", "yes"]
        else:
            return value
    
    def build_request_data(self, endpoint: Dict) -> tuple:
        """构建请求数据和参数"""
        params = {}
        data = None
        path_params = {}
        
        # 处理路径参数
        path = endpoint["path"]
        for param in endpoint.get("parameters", []):
            param_name = param.get("name")
            param_in = param.get("in")
            param_required = param.get("required", False)
            
            if param_in == "path":
                # 路径参数需要从path中提取
                if "{" + param_name + "}" in path:
                    value = input(f"请输入路径参数 {param_name} ({'必填' if param_required else '可选'}): ").strip()
                    if value:
                        path = path.replace("{" + param_name + "}", value)
                        path_params[param_name] = value
            elif param_in == "query":
                value = input(f"请输入查询参数 {param_name} ({'必填' if param_required else '可选，直接回车跳过'}): ").strip()
                if value:
                    params[param_name] = self.format_parameter_value(param, value)
            elif param_in == "header":
                # Header参数在请求时处理
                pass
        
        # 处理请求体
        if endpoint["method"] in ["POST", "PUT", "PATCH"]:
            request_body = endpoint.get("requestBody")
            if request_body:
                content = request_body.get("content", {})
                if "application/json" in content:
                    schema = content["application/json"].get("schema", {})
                    properties = schema.get("properties", {})
                    required_fields = schema.get("required", [])
                    
                    # 检查是否是登录接口
                    is_login = "login" in endpoint["path"].lower()
                    
                    if is_login:
                        # 登录接口特殊处理：即使properties为空，也要求输入username和password
                        if not properties:
                            # 如果OpenAPI文档中没有properties，使用默认的登录字段
                            properties = {
                                "username": {"type": "string"},
                                "password": {"type": "string"}
                            }
                            required_fields = ["username", "password"]
                        
                        # 确保username和password在properties中（无论properties是否为空）
                        if "username" not in properties:
                            properties["username"] = {"type": "string"}
                        if "password" not in properties:
                            properties["password"] = {"type": "string"}
                        if "username" not in required_fields:
                            required_fields.append("username")
                        if "password" not in required_fields:
                            required_fields.append("password")
                        
                        if properties:
                            print("\n" + "=" * 60)
                            print("🔐 登录接口 - 请输入登录信息（必填）")
                            print("=" * 60)
                            data = {}
                            # 对于登录接口，username和password总是必填的（即使文档未标记）
                            login_required_fields = ["username", "password"]
                            # 合并文档中的required字段和登录接口的默认必填字段
                            all_required = list(set(required_fields + login_required_fields))
                            # 先收集所有必填字段
                            missing_required = []
                            
                            # 强制先输入username和password
                            print("\n⚠️  注意：username和password是必填字段，不能为空！\n")
                            
                            for prop_name, prop_info in properties.items():
                                prop_type = prop_info.get("type", "string")
                                # 对于登录接口，username和password总是必填
                                prop_required = prop_name in all_required or prop_name.lower() in ["username", "password"]
                                
                                # 对于密码字段，使用getpass隐藏输入
                                if prop_name.lower() in ["password", "pwd"]:
                                    try:
                                        import getpass
                                        prompt = f"请输入 {prop_name} ({'必填' if prop_required else '可选'}): "
                                        value = getpass.getpass(prompt)
                                    except:
                                        value = input(f"请输入 {prop_name} ({'必填' if prop_required else '可选'}): ").strip()
                                else:
                                    value = input(f"请输入 {prop_name} ({'必填' if prop_required else '可选'}): ").strip()
                                
                                if value:
                                    if prop_type == "integer":
                                        data[prop_name] = int(value)
                                    elif prop_type == "number":
                                        data[prop_name] = float(value)
                                    elif prop_type == "boolean":
                                        data[prop_name] = value.lower() in ["true", "1", "yes"]
                                    else:
                                        data[prop_name] = value
                                elif prop_required:
                                    missing_required.append(prop_name)
                            
                            # 检查必填字段
                            if missing_required:
                                self.log(f"错误: 以下必填字段未输入: {', '.join(missing_required)}", "ERROR")
                                print(f"\n❌ 以下必填字段未输入: {', '.join(missing_required)}")
                                print("请重新输入:")
                                # 重新输入缺失的必填字段
                                for prop_name in missing_required:
                                    prop_info = properties[prop_name]
                                    prop_type = prop_info.get("type", "string")
                                    
                                    if prop_name.lower() in ["password", "pwd"]:
                                        try:
                                            import getpass
                                            value = getpass.getpass(f"请输入 {prop_name} (必填): ")
                                        except:
                                            value = input(f"请输入 {prop_name} (必填): ").strip()
                                    else:
                                        value = input(f"请输入 {prop_name} (必填): ").strip()
                                    
                                    if value:
                                        if prop_type == "integer":
                                            data[prop_name] = int(value)
                                        elif prop_type == "number":
                                            data[prop_name] = float(value)
                                        elif prop_type == "boolean":
                                            data[prop_name] = value.lower() in ["true", "1", "yes"]
                                        else:
                                            data[prop_name] = value
                                    
                                    if not value:
                                        # 如果还是为空，使用默认值或提示错误
                                        self.log(f"严重错误: {prop_name} 仍然为空，无法继续", "ERROR")
                                        raise ValueError(f"必填字段 {prop_name} 不能为空")
                            
                            # 验证必填字段（特别是username和password）
                            if "username" not in data or not data.get("username"):
                                self.log("错误: username未输入或为空", "ERROR")
                                print("\n❌ username是必填字段，请重新输入")
                                username = input("请输入 username: ").strip()
                                if username:
                                    data["username"] = username
                                else:
                                    raise ValueError("username不能为空")
                            
                            if "password" not in data or not data.get("password"):
                                self.log("错误: password未输入或为空", "ERROR")
                                print("\n❌ password是必填字段，请重新输入")
                                try:
                                    import getpass
                                    password = getpass.getpass("请输入 password: ")
                                except:
                                    password = input("请输入 password: ").strip()
                                if password:
                                    data["password"] = password
                                else:
                                    raise ValueError("password不能为空")
                            
                            # 验证数据不为空
                            if not data:
                                self.log("错误: 未输入任何参数", "ERROR")
                                print("\n❌ 未输入任何参数，请至少输入必填字段")
                                raise ValueError("请求体数据不能为空")
                        else:
                            # 非登录接口，提供两种输入方式
                            print("\n请输入请求体参数:")
                            print("方式1: 直接输入JSON格式（推荐）")
                            print("方式2: 直接回车，然后逐个输入字段")
                            json_input = input("JSON格式（直接回车使用方式2）: ").strip()
                            
                            if json_input:
                                try:
                                    data = json.loads(json_input)
                                except json.JSONDecodeError:
                                    self.log("JSON格式错误，改为逐个输入字段", "WARN")
                                    data = {}
                                    for prop_name, prop_info in properties.items():
                                        prop_type = prop_info.get("type", "string")
                                        prop_required = prop_name in required_fields
                                        value = input(f"请输入 {prop_name} ({prop_type}, {'必填' if prop_required else '可选'}): ").strip()
                                        if value:
                                            if prop_type == "integer":
                                                data[prop_name] = int(value)
                                            elif prop_type == "number":
                                                data[prop_name] = float(value)
                                            elif prop_type == "boolean":
                                                data[prop_name] = value.lower() in ["true", "1", "yes"]
                                            else:
                                                data[prop_name] = value
                            else:
                                # 逐个输入字段
                                data = {}
                                for prop_name, prop_info in properties.items():
                                    prop_type = prop_info.get("type", "string")
                                    prop_required = prop_name in required_fields
                                    value = input(f"请输入 {prop_name} ({prop_type}, {'必填' if prop_required else '可选'}): ").strip()
                                    if value:
                                        if prop_type == "integer":
                                            data[prop_name] = int(value)
                                        elif prop_type == "number":
                                            data[prop_name] = float(value)
                                        elif prop_type == "boolean":
                                            data[prop_name] = value.lower() in ["true", "1", "yes"]
                                        else:
                                            data[prop_name] = value
                    else:
                        data = {}
        
        # 验证登录接口的数据
        if endpoint["method"] == "POST" and "login" in endpoint["path"].lower():
            if not data or not isinstance(data, dict) or len(data) == 0:
                self.log("错误: 登录接口数据为空！", "ERROR")
                print("\n❌ 登录接口数据为空，无法继续")
                print("这可能是程序错误，请检查OpenAPI文档或联系开发者")
                raise ValueError("登录接口数据不能为空")
            else:
                self.log(f"登录请求数据: username={data.get('username', 'N/A')}, password={'*' * len(str(data.get('password', ''))) if data.get('password') else 'N/A'}", "DEBUG")
        
        return path, params, data, path_params
    
    def send_request(self, endpoint: Dict, path: str, params: Dict, data: Optional[Dict]) -> requests.Response:
        """发送HTTP请求"""
        url = f"{self.base_url}{path}"
        method = endpoint["method"]
        
        headers = {
            "Content-Type": "application/json",
            "Accept": "application/json"
        }
        
        # 添加认证token
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
            self.log(f"使用Token: {self.token[:20]}...", "DEBUG")
        else:
            self.log("未提供Token", "DEBUG")
        
        try:
            response = self.session.request(
                method=method,
                url=url,
                params=params,
                json=data,
                headers=headers,
                timeout=10
            )
            return response
        except Exception as e:
            self.log(f"请求异常: {str(e)}", "ERROR")
            raise
    
    def test_endpoint(self, endpoint: Dict) -> Dict:
        """测试单个接口"""
        self.log("=" * 60)
        self.log(f"测试接口: {endpoint['method']} {endpoint['path']}")
        self.log(f"描述: {endpoint.get('summary', '无描述')}")
        
        try:
            # 构建请求
            path, params, data, path_params = self.build_request_data(endpoint)
            
            # 发送请求
            start_time = time.time()
            response = self.send_request(endpoint, path, params, data)
            end_time = time.time()
            duration = (end_time - start_time) * 1000  # 毫秒
            
            # 解析响应
            try:
                response_data = response.json()
            except:
                response_data = response.text
            
            # 判断测试结果
            is_success = 200 <= response.status_code < 300
            if isinstance(response_data, dict):
                business_code = response_data.get("code")
                is_success = is_success and business_code == 200
                
                # 如果是400错误，显示更详细的参数校验信息
                if business_code == 400:
                    error_message = response_data.get("message", "")
                    if "参数校验失败" in error_message or "validation" in error_message.lower():
                        self.log(f"参数校验失败: {error_message}", "WARN")
                        print(f"\n⚠️  参数校验失败，请检查输入的参数是否正确")
                        print(f"   错误详情: {error_message}")
            
            # 检查认证错误
            error_message = None
            if response.status_code == 401:
                error_message = "认证失败：Token无效或已过期，请重新登录"
                if not self.token:
                    error_message = "认证失败：未提供Token，请先登录"
            elif response.status_code == 403:
                error_message = "权限不足：当前用户没有访问此接口的权限"
                if not self.token:
                    error_message = "权限不足：未提供Token，请先登录"
            
            result = {
                "endpoint": f"{endpoint['method']} {endpoint['path']}",
                "summary": endpoint.get("summary", ""),
                "request_path": path,
                "request_params": params,
                "request_data": data,
                "response_status": response.status_code,
                "response_data": response_data,
                "duration_ms": round(duration, 2),
                "success": is_success,
                "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                "error": error_message
            }
            
            # 更新统计
            self.test_summary["total"] += 1
            if is_success:
                self.test_summary["passed"] += 1
                self.log(f"✓ 测试通过 (状态码: {response.status_code}, 耗时: {duration:.2f}ms)", "SUCCESS")
            else:
                self.test_summary["failed"] += 1
                self.log(f"✗ 测试失败 (状态码: {response.status_code})", "FAIL")
                if error_message:
                    self.log(f"  错误原因: {error_message}", "WARN")
            
            # 显示响应
            print(f"\n响应状态码: {response.status_code}")
            print(f"响应时间: {duration:.2f}ms")
            if error_message:
                print(f"错误信息: {error_message}")
            print(f"响应内容: {json.dumps(response_data, ensure_ascii=False, indent=2)}")
            
            # 如果是认证错误，提示重新登录
            if response.status_code in [401, 403] and self.token:
                print("\n" + "=" * 60)
                print("提示: 如果Token已过期，请选择登录接口重新登录")
                print("=" * 60)
            
            return result
            
        except KeyboardInterrupt:
            self.log("测试被用户中断", "WARN")
            self.test_summary["skipped"] += 1
            return {
                "endpoint": f"{endpoint['method']} {endpoint['path']}",
                "summary": endpoint.get("summary", ""),
                "success": False,
                "error": "用户中断",
                "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            }
        except Exception as e:
            self.log(f"测试异常: {str(e)}", "ERROR")
            self.test_summary["failed"] += 1
            return {
                "endpoint": f"{endpoint['method']} {endpoint['path']}",
                "summary": endpoint.get("summary", ""),
                "success": False,
                "error": str(e),
                "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            }
    
    def interactive_test(self):
        """交互式测试"""
        if not self.load_api_docs():
            return
        
        endpoints = self.get_all_endpoints()
        if not endpoints:
            self.log("未找到任何接口", "ERROR")
            return
        
        self.log(f"找到 {len(endpoints)} 个接口", "INFO")
        
        # 先尝试登录获取token
        login_endpoints = [e for e in endpoints if "login" in e["path"].lower() and e["method"] == "POST"]
        if login_endpoints:
            print("\n" + "=" * 60)
            print("检测到登录接口，是否先进行登录？(y/n): ", end="")
            if input().strip().lower() == 'y':
                login_result = self.test_endpoint(login_endpoints[0])
                if login_result.get("success") and login_result.get("response_data"):
                    try:
                        token = login_result["response_data"].get("data", {}).get("token")
                        if token:
                            self.token = token
                            self.log(f"登录成功，Token已保存: {token[:20]}...", "SUCCESS")
                    except:
                        pass
        
        # 显示接口列表
        while True:
            print("\n" + "=" * 60)
            print("可用接口列表:")
            print("=" * 60)
            for i, endpoint in enumerate(endpoints, 1):
                tags = ", ".join(endpoint.get("tags", []))
                # 标记需要认证的接口
                auth_mark = "🔒" if endpoint.get("security") else ""
                print(f"{i}. [{endpoint['method']}] {endpoint['path']} {auth_mark} - {endpoint.get('summary', '无描述')} [{tags}]")
            print(f"{len(endpoints) + 1}. 重新登录")
            print(f"{len(endpoints) + 2}. 导出测试结果")
            print(f"{len(endpoints) + 3}. 退出")
            if self.token:
                print(f"\n当前Token状态: 已登录 (Token: {self.token[:20]}...)")
            else:
                print(f"\n当前Token状态: 未登录")
            print("=" * 60)
            
            choice = input("请选择要测试的接口编号: ").strip()
            
            if choice == str(len(endpoints) + 1):
                # 重新登录
                if login_endpoints:
                    print("\n正在重新登录...")
                    login_result = self.test_endpoint(login_endpoints[0])
                    if login_result.get("success") and login_result.get("response_data"):
                        try:
                            token = login_result["response_data"].get("data", {}).get("token")
                            if token:
                                self.token = token
                                self.log(f"重新登录成功，Token已更新: {token[:20]}...", "SUCCESS")
                            else:
                                self.log("登录响应中未找到Token", "WARN")
                        except Exception as e:
                            self.log(f"解析Token失败: {str(e)}", "ERROR")
                else:
                    self.log("未找到登录接口", "WARN")
            elif choice == str(len(endpoints) + 2):
                self.export_results()
            elif choice == str(len(endpoints) + 3):
                break
            else:
                try:
                    idx = int(choice) - 1
                    if 0 <= idx < len(endpoints):
                        # 检查是否需要认证
                        endpoint = endpoints[idx]
                        if endpoint.get("security") and not self.token:
                            print("\n" + "=" * 60)
                            print("⚠️  此接口需要认证，但当前未登录")
                            print("=" * 60)
                            relogin = input("是否先登录？(y/n): ").strip().lower()
                            if relogin == 'y' and login_endpoints:
                                login_result = self.test_endpoint(login_endpoints[0])
                                if login_result.get("success") and login_result.get("response_data"):
                                    try:
                                        token = login_result["response_data"].get("data", {}).get("token")
                                        if token:
                                            self.token = token
                                            self.log(f"登录成功，Token已保存: {token[:20]}...", "SUCCESS")
                                    except:
                                        pass
                        
                        self.test_summary["start_time"] = datetime.now()
                        result = self.test_endpoint(endpoints[idx])
                        self.test_results.append(result)
                        self.test_summary["end_time"] = datetime.now()
                    else:
                        print("无效的选择")
                except ValueError:
                    print("请输入有效的数字")
    
    def export_to_excel(self, filename: str):
        """导出测试结果为Excel"""
        if not HAS_OPENPYXL:
            self.log("openpyxl未安装，无法导出Excel", "ERROR")
            return False
        
        try:
            wb = Workbook()
            ws = wb.active
            ws.title = "接口测试结果"
            
            # 设置表头
            headers = ["接口", "描述", "请求路径", "请求参数", "请求体", "响应状态码", 
                      "响应数据", "耗时(ms)", "测试结果", "错误信息", "测试时间"]
            ws.append(headers)
            
            # 设置表头样式
            header_fill = PatternFill(start_color="366092", end_color="366092", fill_type="solid")
            header_font = Font(bold=True, color="FFFFFF", size=11)
            header_alignment = Alignment(horizontal="center", vertical="center")
            
            for col in range(1, len(headers) + 1):
                cell = ws.cell(row=1, column=col)
                cell.fill = header_fill
                cell.font = header_font
                cell.alignment = header_alignment
            
            # 添加数据
            for result in self.test_results:
                row = [
                    result.get("endpoint", ""),
                    result.get("summary", ""),
                    result.get("request_path", ""),
                    json.dumps(result.get("request_params", {}), ensure_ascii=False),
                    json.dumps(result.get("request_data", {}), ensure_ascii=False),
                    result.get("response_status", ""),
                    json.dumps(result.get("response_data", {}), ensure_ascii=False)[:500],  # 限制长度
                    result.get("duration_ms", ""),
                    "通过" if result.get("success") else "失败",
                    result.get("error", ""),
                    result.get("timestamp", "")
                ]
                ws.append(row)
                
                # 设置结果列颜色
                result_cell = ws.cell(row=ws.max_row, column=9)
                if result.get("success"):
                    result_cell.fill = PatternFill(start_color="C6EFCE", end_color="C6EFCE", fill_type="solid")
                else:
                    result_cell.fill = PatternFill(start_color="FFC7CE", end_color="FFC7CE", fill_type="solid")
            
            # 调整列宽
            column_widths = [25, 20, 30, 20, 30, 12, 50, 12, 12, 20, 20]
            for col, width in enumerate(column_widths, 1):
                ws.column_dimensions[get_column_letter(col)].width = width
            
            # 添加汇总信息
            ws.append([])
            summary_row = ws.max_row + 1
            ws.merge_cells(f"A{summary_row}:K{summary_row}")
            summary_cell = ws.cell(row=summary_row, column=1)
            summary_cell.value = f"测试汇总: 总计 {self.test_summary['total']} 个，通过 {self.test_summary['passed']} 个，失败 {self.test_summary['failed']} 个，跳过 {self.test_summary['skipped']} 个"
            summary_cell.font = Font(bold=True, size=12)
            summary_cell.alignment = Alignment(horizontal="center")
            
            wb.save(filename)
            self.log(f"Excel文件已保存: {filename}", "SUCCESS")
            return True
        except Exception as e:
            self.log(f"导出Excel失败: {str(e)}", "ERROR")
            return False
    
    def export_to_word(self, filename: str):
        """导出测试结果为Word文档"""
        if not HAS_DOCX:
            self.log("python-docx未安装，无法导出Word", "ERROR")
            return False
        
        try:
            doc = Document()
            
            # 标题
            title = doc.add_heading('接口测试报告', 0)
            title.alignment = WD_ALIGN_PARAGRAPH.CENTER
            
            # 测试信息
            doc.add_paragraph(f"测试时间: {self.test_summary.get('start_time', datetime.now())}")
            doc.add_paragraph(f"测试环境: {self.base_url}")
            doc.add_paragraph("")
            
            # 汇总信息
            summary_para = doc.add_paragraph()
            summary_para.add_run("测试汇总: ").bold = True
            summary_para.add_run(
                f"总计 {self.test_summary['total']} 个，"
                f"通过 {self.test_summary['passed']} 个，"
                f"失败 {self.test_summary['failed']} 个，"
                f"跳过 {self.test_summary['skipped']} 个"
            )
            doc.add_paragraph("")
            
            # 测试结果表格
            doc.add_heading('测试结果详情', level=1)
            
            for i, result in enumerate(self.test_results, 1):
                # 接口信息
                doc.add_heading(f"测试 {i}: {result.get('endpoint', '')}", level=2)
                
                # 基本信息表格
                table = doc.add_table(rows=0, cols=2)
                table.style = 'Light Grid Accent 1'
                
                def add_row(label, value):
                    row = table.add_row()
                    row.cells[0].text = label
                    row.cells[1].text = str(value) if value else ""
                
                add_row("接口描述", result.get("summary", ""))
                add_row("请求路径", result.get("request_path", ""))
                add_row("请求参数", json.dumps(result.get("request_params", {}), ensure_ascii=False))
                add_row("请求体", json.dumps(result.get("request_data", {}), ensure_ascii=False))
                add_row("响应状态码", result.get("response_status", ""))
                add_row("响应数据", json.dumps(result.get("response_data", {}), ensure_ascii=False))
                add_row("耗时", f"{result.get('duration_ms', 0)}ms")
                add_row("测试结果", "通过" if result.get("success") else "失败")
                if result.get("error"):
                    add_row("错误信息", result.get("error"))
                add_row("测试时间", result.get("timestamp", ""))
                
                doc.add_paragraph("")
            
            doc.save(filename)
            self.log(f"Word文档已保存: {filename}", "SUCCESS")
            return True
        except Exception as e:
            self.log(f"导出Word失败: {str(e)}", "ERROR")
            return False
    
    def export_results(self):
        """导出测试结果"""
        if not self.test_results:
            self.log("没有测试结果可导出", "WARN")
            return
        
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        
        # 导出Excel
        excel_filename = f"接口测试结果_{timestamp}.xlsx"
        if self.export_to_excel(excel_filename):
            print(f"\n✓ Excel文件: {excel_filename}")
        
        # 导出Word
        word_filename = f"接口测试报告_{timestamp}.docx"
        if self.export_to_word(word_filename):
            print(f"✓ Word文档: {word_filename}")
        
        print("\n导出完成！")


def main():
    """主函数"""
    parser = argparse.ArgumentParser(description="Swagger API测试工具 - 交互式接口测试并导出结果")
    parser.add_argument(
        "--base-url",
        type=str,
        default="http://localhost:8080",
        help="后端服务地址 (默认: http://localhost:8080)"
    )
    parser.add_argument(
        "--api-docs",
        type=str,
        default="/v3/api-docs",
        help="OpenAPI文档路径 (默认: /v3/api-docs)"
    )
    
    args = parser.parse_args()
    
    tester = SwaggerAPITester(
        base_url=args.base_url,
        api_docs_path=args.api_docs
    )
    
    tester.interactive_test()


if __name__ == "__main__":
    main()

