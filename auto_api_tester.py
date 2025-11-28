#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
自动化API测试工具
功能：
1. 自动登录获取Token
2. 自动查询列表获取可用ID
3. 自动填充所有参数（路径参数、查询参数、请求体）
4. 批量测试所有接口
5. 自动生成测试报告
"""

import sys
import json
import time
import argparse
import random
from datetime import datetime, timedelta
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
    from openpyxl.styles import Font, Alignment, PatternFill
    from openpyxl.utils import get_column_letter
    HAS_OPENPYXL = True
except ImportError:
    HAS_OPENPYXL = False

try:
    from docx import Document
    from docx.shared import Pt
    from docx.enum.text import WD_ALIGN_PARAGRAPH
    HAS_DOCX = True
except ImportError:
    HAS_DOCX = False


class AutoAPITester:
    """自动化API测试器"""
    
    def __init__(self, base_url: str, username: str = "admin", password: str = "123456"):
        """
        初始化测试器
        :param base_url: 后端服务地址
        :param username: 登录用户名
        :param password: 登录密码
        """
        self.base_url = base_url.rstrip('/')
        self.api_prefix = "/api"
        self.username = username
        self.password = password
        self.token = None
        self.session = requests.Session()
        
        # 配置重试策略
        retry_strategy = Retry(total=3, backoff_factor=1, status_forcelist=[429, 500, 502, 503, 504])
        adapter = HTTPAdapter(max_retries=retry_strategy)
        self.session.mount("http://", adapter)
        self.session.mount("https://", adapter)
        
        # 缓存的数据ID
        self.cached_ids = {
            "user_id": None,
            "dept_id": None,
            "role_id": None,
            "asset_id": None,
            "category_id": None,
            "position_id": None,
            "purchase_request_id": None,
            "borrow_id": None,
            "repair_id": None,
            "scrap_id": None,
            "booking_id": None
        }
        
        # 测试结果
        self.test_results: List[Dict] = []
        self.test_summary = {
            "total": 0,
            "passed": 0,
            "failed": 0,
            "skipped": 0
        }
    
    def log(self, message: str, level: str = "INFO"):
        """日志输出"""
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        print(f"[{timestamp}] [{level}] {message}")
    
    def request(self, method: str, endpoint: str, data: Optional[Dict] = None, 
                params: Optional[Dict] = None) -> requests.Response:
        """发送HTTP请求"""
        # 如果endpoint已经以/api开头，就不再添加api_prefix
        if endpoint.startswith("/api"):
            url = f"{self.base_url}{endpoint}"
        else:
            url = f"{self.base_url}{self.api_prefix}{endpoint}"
        headers = {
            "Content-Type": "application/json",
            "Accept": "application/json"
        }
        
        # 添加Token（登录接口除外）
        if self.token and not endpoint.endswith("/login"):
            headers["Authorization"] = f"Bearer {self.token}"
        
        try:
            response = self.session.request(
                method=method,
                url=url,
                json=data,
                params=params,
                headers=headers,
                timeout=10
            )
            return response
        except Exception as e:
            self.log(f"请求异常: {str(e)}", "ERROR")
            raise
    
    def auto_login(self) -> bool:
        """自动登录"""
        self.log("=" * 60)
        self.log("步骤1: 自动登录")
        self.log(f"用户名: {self.username}")
        self.log("=" * 60)
        
        try:
            # 登录接口不需要token，所以先清空
            original_token = self.token
            self.token = None
            
            response = self.request("POST", "/api/auth/login", data={
                "username": self.username,
                "password": self.password
            })
            
            # 恢复token（虽然登录时应该是None）
            self.token = original_token
            
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    self.token = data["data"].get("token")
                    user_info = data["data"].get("userInfo", {})
                    self.cached_ids["user_id"] = user_info.get("id")
                    
                    if self.token:
                        self.log(f"✓ 登录成功", "SUCCESS")
                        self.log(f"  用户ID: {self.cached_ids['user_id']}", "INFO")
                        self.log(f"  Token: {self.token[:30]}...", "INFO")
                        return True
                    else:
                        self.log("登录失败: 响应中未找到Token", "ERROR")
                        return False
                else:
                    error_msg = data.get("message", "未知错误")
                    self.log(f"登录失败: {error_msg}", "ERROR")
                    return False
            else:
                self.log(f"登录失败: HTTP状态码 {response.status_code}", "ERROR")
                try:
                    error_data = response.json()
                    error_msg = error_data.get("message", response.text[:200])
                    self.log(f"  错误信息: {error_msg}", "ERROR")
                except:
                    self.log(f"  响应内容: {response.text[:200]}", "ERROR")
                return False
        except Exception as e:
            self.log(f"登录异常: {str(e)}", "ERROR")
            import traceback
            self.log(f"异常详情: {traceback.format_exc()}", "ERROR")
            return False
    
    def fetch_ids_from_api(self):
        """从API获取可用的ID"""
        self.log("=" * 60)
        self.log("步骤2: 获取可用ID（需要Token）")
        if not self.token:
            self.log("警告: Token为空，可能无法获取ID", "WARN")
        self.log("=" * 60)
        
        # 获取用户列表
        try:
            response = self.request("GET", "/api/system/user/list", params={"pageNum": 1, "pageSize": 10})
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    users = data["data"].get("list", [])
                    if users:
                        self.cached_ids["user_id"] = users[0].get("id")
                        self.log(f"获取用户ID: {self.cached_ids['user_id']}", "INFO")
        except:
            pass
        
        # 获取部门列表
        try:
            response = self.request("GET", "/api/system/dept/list")
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    depts = data.get("data", [])
                    if isinstance(depts, list) and depts:
                        self.cached_ids["dept_id"] = depts[0].get("id")
                        self.log(f"获取部门ID: {self.cached_ids['dept_id']}", "INFO")
        except:
            pass
        
        # 获取角色列表
        try:
            response = self.request("GET", "/api/system/role/list")
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    roles = data.get("data", [])
                    if isinstance(roles, list) and roles:
                        self.cached_ids["role_id"] = roles[0].get("id")
                        self.log(f"获取角色ID: {self.cached_ids['role_id']}", "INFO")
        except:
            pass
        
        # 获取资产列表
        try:
            response = self.request("GET", "/api/asset/list", params={"pageNum": 1, "pageSize": 10})
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    assets = data["data"].get("list", [])
                    if assets:
                        self.cached_ids["asset_id"] = assets[0].get("id")
                        self.log(f"获取资产ID: {self.cached_ids['asset_id']}", "INFO")
        except:
            pass
        
        # 获取分类列表
        try:
            response = self.request("GET", "/api/asset/category/tree")
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    categories = data.get("data", [])
                    if isinstance(categories, list) and categories:
                        self.cached_ids["category_id"] = categories[0].get("id")
                        self.log(f"获取分类ID: {self.cached_ids['category_id']}", "INFO")
        except:
            pass
        
        # 获取申购单列表
        try:
            response = self.request("GET", "/api/asset/purchase/list", params={"pageNum": 1, "pageSize": 10})
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    requests = data["data"].get("list", [])
                    if requests:
                        self.cached_ids["purchase_request_id"] = requests[0].get("id")
                        self.log(f"获取申购单ID: {self.cached_ids['purchase_request_id']}", "INFO")
        except:
            pass
        
        # 获取领用单列表
        try:
            response = self.request("GET", "/api/asset/borrow/list", params={"pageNum": 1, "pageSize": 10})
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    borrows = data["data"].get("list", [])
                    if borrows:
                        self.cached_ids["borrow_id"] = borrows[0].get("id")
                        self.log(f"获取领用单ID: {self.cached_ids['borrow_id']}", "INFO")
        except:
            pass
        
        # 获取维修单列表
        try:
            response = self.request("GET", "/api/asset/repair/list", params={"pageNum": 1, "pageSize": 10})
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    repairs = data["data"].get("list", [])
                    if repairs:
                        self.cached_ids["repair_id"] = repairs[0].get("id")
                        self.log(f"获取维修单ID: {self.cached_ids['repair_id']}", "INFO")
        except:
            pass
        
        # 获取预约列表
        try:
            response = self.request("GET", "/api/booking/list", params={"pageNum": 1, "pageSize": 10})
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    bookings = data["data"].get("list", [])
                    if bookings:
                        self.cached_ids["booking_id"] = bookings[0].get("id")
                        self.log(f"获取预约ID: {self.cached_ids['booking_id']}", "INFO")
        except:
            pass
    
    def generate_test_value(self, param_name: str, param_type: str, param_info: Dict) -> Any:
        """根据参数名和类型生成测试值"""
        param_name_lower = param_name.lower()
        
        # 根据参数名推断
        if "id" in param_name_lower:
            # ID类型参数
            if "user" in param_name_lower or "applicant" in param_name_lower or "borrower" in param_name_lower:
                return self.cached_ids.get("user_id") or 1
            elif "dept" in param_name_lower:
                return self.cached_ids.get("dept_id") or 1
            elif "role" in param_name_lower:
                return self.cached_ids.get("role_id") or 1
            elif "asset" in param_name_lower:
                return self.cached_ids.get("asset_id") or 1
            elif "category" in param_name_lower:
                return self.cached_ids.get("category_id") or 1
            elif "purchase" in param_name_lower:
                return self.cached_ids.get("purchase_request_id") or 1
            elif "borrow" in param_name_lower:
                return self.cached_ids.get("borrow_id") or 1
            elif "repair" in param_name_lower:
                return self.cached_ids.get("repair_id") or 1
            elif "scrap" in param_name_lower:
                return self.cached_ids.get("scrap_id") or 1
            elif "booking" in param_name_lower:
                return self.cached_ids.get("booking_id") or 1
            else:
                return 1  # 默认ID
        
        # 根据参数名生成值
        if "username" in param_name_lower:
            return f"testuser_{int(time.time())}"
        elif "password" in param_name_lower:
            return "123456"
        elif "name" in param_name_lower:
            if "asset" in param_name_lower:
                return "测试资产"
            elif "dept" in param_name_lower:
                return "测试部门"
            elif "role" in param_name_lower:
                return "测试角色"
            else:
                return "测试名称"
        elif "code" in param_name_lower:
            return f"TEST{int(time.time())}"
        elif "email" in param_name_lower:
            return f"test{int(time.time())}@example.com"
        elif "phone" in param_name_lower:
            return "13800138000"
        elif "status" in param_name_lower:
            return 1  # 默认启用状态
        elif "quantity" in param_name_lower or "count" in param_name_lower:
            return 1
        elif "price" in param_name_lower or "cost" in param_name_lower:
            return 100.00
        elif "date" in param_name_lower:
            # LocalDateTime 需要完整的日期时间格式（包含毫秒）
            if "start" in param_name_lower:
                return (datetime.now() + timedelta(hours=1)).strftime("%Y-%m-%dT%H:%M:%S.000")
            elif "end" in param_name_lower:
                return (datetime.now() + timedelta(hours=2)).strftime("%Y-%m-%dT%H:%M:%S.000")
            else:
                # 对于日期字段，如果是LocalDateTime类型，需要包含时间部分和毫秒
                return datetime.now().strftime("%Y-%m-%dT%H:%M:%S.000")
        elif "time" in param_name_lower:
            if "start" in param_name_lower:
                return (datetime.now() + timedelta(hours=1)).strftime("%Y-%m-%dT%H:%M:%S.000")
            elif "end" in param_name_lower:
                return (datetime.now() + timedelta(hours=2)).strftime("%Y-%m-%dT%H:%M:%S.000")
            else:
                # LocalDateTime 格式（包含毫秒）
                return datetime.now().strftime("%Y-%m-%dT%H:%M:%S.000")
        elif "createtime" in param_name_lower or "updatetime" in param_name_lower:
            # 这些字段不应该在请求体中，返回None跳过
            return None
        elif "description" in param_name_lower or "remark" in param_name_lower or "purpose" in param_name_lower:
            return "自动化测试数据"
        elif "title" in param_name_lower:
            return "自动化测试"
        elif "real" in param_name_lower and "name" in param_name_lower:
            return "测试用户"
        elif "grade" in param_name_lower and "code" in param_name_lower:
            return "A1"
        elif "approved" in param_name_lower:
            return True
        elif "remark" in param_name_lower or "comment" in param_name_lower:
            return "自动化测试审批意见"
        
        # 检查param_info中的format（date-time类型）
        if isinstance(param_info, dict):
            param_format = param_info.get("format", "")
            if param_format == "date-time" or param_type == "date-time":
                return datetime.now().strftime("%Y-%m-%dT%H:%M:%S.000")
        
        # 根据类型生成默认值
        if param_type == "integer":
            return 1
        elif param_type == "number":
            return 100.00
        elif param_type == "boolean":
            return True
        elif param_type == "string":
            return f"test_{param_name}_{int(time.time())}"
        else:
            return None
    
    def auto_fill_path_params(self, path: str, parameters: List[Dict]) -> str:
        """自动填充路径参数"""
        for param in parameters:
            if param.get("in") == "path":
                param_name = param.get("name")
                value = self.generate_test_value(param_name, "integer", param)
                path = path.replace(f"{{{param_name}}}", str(value))
        return path
    
    def auto_fill_query_params(self, parameters: List[Dict]) -> Dict:
        """自动填充查询参数"""
        params = {}
        for param in parameters:
            if param.get("in") == "query":
                param_name = param.get("name")
                schema = param.get("schema", {})
                param_type = schema.get("type", "string")
                param_format = schema.get("format", "")
                
                # 对于日期时间查询参数，使用正确的格式
                if param_format == "date-time" or (param_type == "string" and ("start" in param_name.lower() or "end" in param_name.lower() or "time" in param_name.lower())):
                    # 查询参数中的日期时间格式（根据后端要求，可能需要调整）
                    # 先尝试使用空格分隔的格式
                    value = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
                else:
                    value = self.generate_test_value(param_name, param_type, param)
                
                if value is not None:
                    params[param_name] = value
        return params
    
    def resolve_schema_ref(self, schema: Dict) -> Dict:
        """解析schema中的$ref引用"""
        if "$ref" in schema:
            ref_path = schema["$ref"]
            # 提取引用路径，例如 #/components/schemas/SysUser
            if ref_path.startswith("#/components/schemas/"):
                schema_name = ref_path.split("/")[-1]
                if self.api_docs and "components" in self.api_docs:
                    schemas = self.api_docs.get("components", {}).get("schemas", {})
                    if schema_name in schemas:
                        return schemas[schema_name]
        return schema
    
    def extract_schema_properties(self, schema: Dict) -> Dict:
        """提取schema的属性定义，处理allOf、oneOf等复杂结构"""
        # 处理$ref引用
        schema = self.resolve_schema_ref(schema)
        
        # 处理allOf（合并所有schema）
        if "allOf" in schema:
            properties = {}
            required = []
            for sub_schema in schema["allOf"]:
                sub_schema = self.resolve_schema_ref(sub_schema)
                if "properties" in sub_schema:
                    properties.update(sub_schema["properties"])
                if "required" in sub_schema:
                    required.extend(sub_schema["required"])
            schema = {**schema, "properties": properties, "required": required}
        
        # 处理oneOf（使用第一个）
        if "oneOf" in schema and schema["oneOf"]:
            schema = self.resolve_schema_ref(schema["oneOf"][0])
        
        return schema
    
    def auto_fill_request_body(self, request_body: Dict, endpoint_path: str = "") -> Dict:
        """自动填充请求体"""
        if not request_body:
            # 如果接口需要请求体但没有定义，至少返回空对象
            # 对于PUT/POST接口，至少应该发送一个空对象
            return {}
        
        content = request_body.get("content", {})
        if "application/json" not in content:
            # 非JSON类型（如multipart/form-data），返回None
            return None
        
        schema = content["application/json"].get("schema", {})
        if not schema:
            return {}
        
        # 解析schema（处理$ref、allOf等）
        schema = self.extract_schema_properties(schema)
        properties = schema.get("properties", {})
        required_fields = schema.get("required", [])
        
        # 如果没有properties，尝试根据路径和接口类型生成基本数据
        if not properties:
            # 根据接口路径推断可能的字段
            return self.generate_body_by_path(endpoint_path)
        
        data = {}
        for prop_name, prop_info in properties.items():
            # 跳过不应该在请求体中的字段
            prop_name_lower = prop_name.lower()
            # 跳过不应该在请求体中的字段
            if "createtime" in prop_name_lower or "updatetime" in prop_name_lower:
                # 跳过 createTime, updateTime（这些通常由后端自动处理）
                continue
            # 对于PUT请求，id字段应该在路径参数中，不在请求体中
            if prop_name_lower == "id":
                continue
            
            # 处理嵌套的$ref
            if isinstance(prop_info, dict):
                prop_info = self.resolve_schema_ref(prop_info)
            
            prop_type = prop_info.get("type", "string")
            # 检查format字段，如果是date-time，需要特殊处理
            prop_format = prop_info.get("format", "")
            if prop_format == "date-time":
                prop_type = "date-time"
            
            prop_required = prop_name in required_fields
            
            # 生成测试值
            value = self.generate_test_value(prop_name, prop_type, prop_info)
            
            if value is not None:
                # 类型转换
                if prop_type == "integer" or prop_type == "int64":
                    try:
                        data[prop_name] = int(value) if not isinstance(value, int) else value
                    except:
                        data[prop_name] = 1
                elif prop_type == "number" or prop_type == "double" or prop_type == "float":
                    try:
                        data[prop_name] = float(value) if not isinstance(value, float) else value
                    except:
                        data[prop_name] = 100.00
                elif prop_type == "boolean":
                    if isinstance(value, bool):
                        data[prop_name] = value
                    else:
                        data[prop_name] = str(value).lower() in ["true", "1", "yes"]
                elif prop_type == "array":
                    # 数组类型，生成数组
                    items = prop_info.get("items", {})
                    if items:
                        items = self.resolve_schema_ref(items)
                        item_type = items.get("type", "string")
                        # 如果是Long类型的数组（如roleIds, permissionIds），生成数字数组
                        if item_type == "integer" or item_type == "int64":
                            # 根据参数名判断使用哪个ID
                            if "role" in prop_name_lower:
                                role_id = self.cached_ids.get("role_id") or 1
                                data[prop_name] = [role_id] if role_id else [1]
                            elif "permission" in prop_name_lower:
                                perm_id = self.cached_ids.get("permission_id") or 1
                                data[prop_name] = [perm_id] if perm_id else [1]
                            else:
                                data[prop_name] = [1]  # 默认使用1
                        else:
                            item_value = self.generate_test_value("item", item_type, items)
                            data[prop_name] = [item_value] if item_value is not None else []
                    else:
                        data[prop_name] = []
                elif prop_type == "date-time":
                    # LocalDateTime 格式（包含毫秒）
                    if isinstance(value, str):
                        if "T" not in value:
                            # 如果值不包含时间部分，添加时间
                            value = datetime.now().strftime("%Y-%m-%dT%H:%M:%S.000")
                        elif ".000" not in value and len(value) == 19:  # 如果格式是 YYYY-MM-DDTHH:MM:SS，添加毫秒
                            value = value + ".000"
                    else:
                        value = datetime.now().strftime("%Y-%m-%dT%H:%M:%S.000")
                    data[prop_name] = value
                else:
                    data[prop_name] = str(value)
        
        # 如果生成了数据，返回；否则至少返回空对象（对于需要请求体的接口）
        return data if data else {}
    
    def generate_body_by_path(self, path: str) -> Dict:
        """根据接口路径生成基本的请求体"""
        path_lower = path.lower()
        
        # 用户相关
        if "/user" in path_lower:
            return {
                "username": f"testuser_{int(time.time())}",
                "realName": "测试用户",
                "password": "123456",
                "deptId": self.cached_ids.get("dept_id") or 1,
                "gradeCode": "A1",
                "email": f"test{int(time.time())}@test.com",
                "phone": "13800138000",
                "status": 1
            }
        # 角色相关
        elif "/role" in path_lower:
            return {
                "roleName": f"测试角色_{int(time.time())}",
                "roleCode": f"TEST_{int(time.time())}",
                "description": "自动化测试角色",
                "status": 1
            }
        # 权限相关
        elif "/permission" in path_lower:
            return {
                "permissionName": f"测试权限_{int(time.time())}",
                "permissionCode": f"test:permission:{int(time.time())}",
                "permissionType": 2,
                "parentId": 0,
                "status": 1
            }
        # 部门相关
        elif "/dept" in path_lower:
            return {
                "deptName": f"测试部门_{int(time.time())}",
                "deptCode": f"TEST_{int(time.time())}",
                "parentId": 0,
                "status": 1
            }
        # 资产相关
        elif "/asset" in path_lower and "/category" not in path_lower:
            return {
                "assetName": f"测试资产_{int(time.time())}",
                "assetCode": f"AST{int(time.time())}",
                "categoryId": self.cached_ids.get("category_id") or 1,
                "deptId": self.cached_ids.get("dept_id") or 1,
                "status": 0,
                "location": "测试位置"
            }
        # 资产分类相关
        elif "/category" in path_lower:
            return {
                "categoryName": f"测试分类_{int(time.time())}",
                "categoryCode": f"CAT{int(time.time())}",
                "parentId": 0,
                "status": 1
            }
        # 预约相关
        elif "/booking" in path_lower:
            return {
                "assetId": self.cached_ids.get("asset_id") or 1,
                "startTime": (datetime.now() + timedelta(hours=1)).strftime("%Y-%m-%dT%H:%M:%S.000"),
                "endTime": (datetime.now() + timedelta(hours=2)).strftime("%Y-%m-%dT%H:%M:%S.000"),
                "purpose": "自动化测试预约"
            }
        # 其他情况，返回空对象
        else:
            return {}
    
    def create_test_user(self) -> Optional[int]:
        """创建测试用户，返回用户ID"""
        try:
            import random
            timestamp = int(time.time())
            username = f"testuser_{timestamp}_{random.randint(1000, 9999)}"
            
            # 先获取A1职级对应的positionId
            position_id = None
            try:
                position_response = self.request("GET", "/api/hr/position/options")
                if position_response.status_code == 200:
                    position_data = position_response.json()
                    if position_data.get("code") == 200 and position_data.get("data"):
                        positions = position_data.get("data", [])
                        # 查找A1职级的职位
                        for pos in positions:
                            if pos.get("gradeCode") == "A1":
                                position_id = pos.get("id")
                                break
            except:
                pass
            
            # 创建用户数据
            user_data = {
                "username": username,
                "realName": "测试用户",
                "password": "123456",
                "deptId": self.cached_ids.get("dept_id") or 1,
                "gradeCode": "A1",
                "email": f"{username}@test.com",
                "phone": f"138{random.randint(10000000, 99999999)}",
                "status": 1
            }
            
            # 如果有positionId，添加到请求中（虽然可能不是必需的，但为了兼容性）
            # 注意：根据后端代码，positionId是在创建员工档案时设置的，不是创建用户时
            # 但为了确保兼容性，我们只设置必需的字段
            
            self.log(f"创建测试用户: {username}", "INFO")
            response = self.request("POST", "/api/system/user", data=user_data)
            
            if response.status_code == 200:
                data = response.json()
                if data.get("code") == 200:
                    # 创建成功后，查询用户列表获取新用户的ID
                    list_response = self.request("GET", "/api/system/user/list", params={"username": username, "pageSize": 1})
                    if list_response.status_code == 200:
                        list_data = list_response.json()
                        if list_data.get("code") == 200 and list_data.get("data"):
                            users = list_data["data"].get("list", [])
                            if users:
                                user_id = users[0].get("id")
                                self.log(f"测试用户创建成功，ID: {user_id}", "SUCCESS")
                                return user_id
            
            self.log(f"创建测试用户失败: {response.text[:200]}", "WARN")
            return None
        except Exception as e:
            self.log(f"创建测试用户异常: {str(e)}", "WARN")
            return None
    
    def test_endpoint_auto(self, endpoint: Dict) -> Dict:
        """自动化测试单个接口"""
        method = endpoint["method"]
        path = endpoint["path"]
        summary = endpoint.get("summary", "")
        
        # 特殊处理：删除用户接口
        test_user_id = None
        if method == "DELETE" and "/system/user/" in path:
            # 检查路径参数中是否有id
            path_params = [p for p in endpoint.get("parameters", []) if p.get("in") == "path" and p.get("name") == "id"]
            if path_params:
                # 先获取默认填充的ID值
                default_id = self.generate_test_value("id", "integer", path_params[0])
                # 如果要删除的是admin（ID=1），先创建测试用户
                if default_id == 1:
                    self.log("检测到删除admin用户，先创建测试用户", "WARN")
                    test_user_id = self.create_test_user()
                    if test_user_id:
                        # 替换路径中的{id}为测试用户ID
                        path = path.replace("{id}", str(test_user_id))
                        self.log(f"将使用测试用户ID {test_user_id} 进行删除测试", "INFO")
                    else:
                        self.log("创建测试用户失败，跳过删除测试", "WARN")
                        return {
                            "endpoint": f"{method} {endpoint['path']}",
                            "summary": summary,
                            "success": False,
                            "error": "无法创建测试用户，跳过删除admin测试",
                            "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
                        }
        
        try:
            # 自动填充路径参数（如果还没有填充）
            if test_user_id is None:
                path = self.auto_fill_path_params(path, endpoint.get("parameters", []))
            
            # 自动填充查询参数
            params = self.auto_fill_query_params(endpoint.get("parameters", []))
            
            # 自动填充请求体
            data = None
            if method in ["POST", "PUT", "PATCH"]:
                data = self.auto_fill_request_body(endpoint.get("requestBody"), path)
            
            # 发送请求
            start_time = time.time()
            response = self.request(method, path, data=data, params=params)
            end_time = time.time()
            duration = (end_time - start_time) * 1000
            
            # 解析响应
            try:
                response_data = response.json()
            except:
                response_data = response.text
            
            # 判断测试结果
            is_success = 200 <= response.status_code < 300
            if isinstance(response_data, dict):
                is_success = is_success and response_data.get("code") == 200
            
            # 如果成功，尝试提取ID
            if is_success and isinstance(response_data, dict):
                response_data_obj = response_data.get("data")
                if isinstance(response_data_obj, dict):
                    # 尝试提取各种ID
                    for key in ["id", "userId", "assetId", "deptId", "roleId"]:
                        if key in response_data_obj:
                            value = response_data_obj[key]
                            if key == "id" and "user" in path.lower():
                                self.cached_ids["user_id"] = value
                            elif key == "id" and "asset" in path.lower():
                                self.cached_ids["asset_id"] = value
            
            result = {
                "endpoint": f"{method} {endpoint['path']}",
                "summary": summary,
                "request_path": path,
                "request_params": params,
                "request_data": data,
                "response_status": response.status_code,
                "response_data": response_data if isinstance(response_data, dict) else str(response_data)[:500],
                "duration_ms": round(duration, 2),
                "success": is_success,
                "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
                "error": None
            }
            
            # 更新统计
            self.test_summary["total"] += 1
            if is_success:
                self.test_summary["passed"] += 1
                self.log(f"✓ {method} {path} - 通过 ({duration:.2f}ms)", "SUCCESS")
            else:
                self.test_summary["failed"] += 1               
                error_msg = ""
                if isinstance(response_data, dict):
                    error_msg = response_data.get("message", "")
                self.log(f"✗ {method} {path} - 失败: {error_msg}", "FAIL")
                result["error"] = error_msg
            
            return result
            
        except Exception as e:
            self.test_summary["failed"] += 1
            self.log(f"✗ {method} {path} - 异常: {str(e)}", "ERROR")
            return {
                "endpoint": f"{method} {path}",
                "summary": summary,
                "success": False,
                "error": str(e),
                "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            }
    
    def load_api_docs(self) -> bool:
        """加载OpenAPI文档"""
        try:
            url = f"{self.base_url}/v3/api-docs"
            self.log(f"加载API文档: {url}")
            response = self.session.get(url, timeout=10)
            
            if response.status_code == 200:
                self.api_docs = response.json()
                self.log("API文档加载成功", "SUCCESS")
                return True
            else:
                self.log(f"加载API文档失败: {response.status_code}", "ERROR")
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
                        "parameters": details.get("parameters", []),
                        "requestBody": details.get("requestBody"),
                        "security": details.get("security", [])
                    }
                    endpoints.append(endpoint)
        
        return endpoints
    
    def run_auto_test(self, filter_endpoints: Optional[List[str]] = None):
        """运行自动化测试"""
        self.log("=" * 60)
        self.log("开始自动化API测试")
        self.log("=" * 60)
        
        # 1. 加载API文档
        if not self.load_api_docs():
            return
        
        # 2. 自动登录
        if not self.auto_login():
            self.log("登录失败，无法继续测试", "ERROR")
            return
        
        # 3. 获取可用ID
        self.fetch_ids_from_api()
        
        # 4. 获取所有接口
        endpoints = self.get_all_endpoints()
        self.log(f"找到 {len(endpoints)} 个接口", "INFO")
        
        # 5. 过滤接口（如果需要）
        if filter_endpoints:
            endpoints = [e for e in endpoints if any(f in e["path"] for f in filter_endpoints)]
            self.log(f"过滤后剩余 {len(endpoints)} 个接口", "INFO")
        
        # 6. 按HTTP方法排序：GET -> POST/PUT/PATCH -> DELETE
        def get_method_priority(method: str) -> int:
            """获取HTTP方法的优先级，数字越小优先级越高"""
            priority_map = {
                "GET": 1,
                "POST": 2,
                "PUT": 3,
                "PATCH": 4,
                "DELETE": 5
            }
            return priority_map.get(method.upper(), 99)
        
        endpoints.sort(key=lambda e: (get_method_priority(e["method"]), e["path"]))
        
        # 统计各方法的数量
        method_counts = {}
        for endpoint in endpoints:
            method = endpoint["method"]
            method_counts[method] = method_counts.get(method, 0) + 1
        
        self.log("接口执行顺序: GET -> POST -> PUT -> PATCH -> DELETE", "INFO")
        for method, count in sorted(method_counts.items(), key=lambda x: get_method_priority(x[0])):
            self.log(f"  {method}: {count} 个接口", "INFO")
        
        # 7. 验证Token
        if not self.token:
            self.log("错误: Token为空，无法继续测试", "ERROR")
            self.log("请检查登录是否成功", "ERROR")
            return
        
        # 8. 批量测试
        self.log("=" * 60)
        self.log("步骤3: 开始批量测试接口...")
        self.log(f"当前Token: {self.token[:30]}...", "INFO")
        self.log("=" * 60)
        
        self.test_summary["start_time"] = datetime.now()
        
        for i, endpoint in enumerate(endpoints, 1):
            # 跳过登录接口（已登录）
            if "login" in endpoint["path"].lower() and endpoint["method"] == "POST":
                self.log(f"[{i}/{len(endpoints)}] 跳过登录接口（已登录）", "INFO")
                self.test_summary["skipped"] += 1
                continue
            
            self.log(f"[{i}/{len(endpoints)}] 测试: {endpoint['method']} {endpoint['path']}", "INFO")
            result = self.test_endpoint_auto(endpoint)
            self.test_results.append(result)
            time.sleep(0.1)  # 避免请求过快
        
        self.test_summary["end_time"] = datetime.now()
        
        # 9. 打印报告
        self.print_report()
        
        # 10. 导出结果
        self.export_results()
    
    def print_report(self):
        """打印测试报告"""
        self.log("=" * 60)
        self.log("测试报告")
        self.log("=" * 60)
        self.log(f"总测试数: {self.test_summary['total']}")
        self.log(f"通过: {self.test_summary['passed']}")
        self.log(f"失败: {self.test_summary['failed']}")
        self.log(f"跳过: {self.test_summary['skipped']}")
        
        if self.test_summary['total'] > 0:
            pass_rate = (self.test_summary['passed'] / self.test_summary['total']) * 100
            self.log(f"通过率: {pass_rate:.2f}%")
        
        duration = (self.test_summary['end_time'] - self.test_summary['start_time']).total_seconds()
        self.log(f"执行时间: {duration:.2f}秒")
        
        # 显示失败的接口
        failed = [r for r in self.test_results if not r.get("success")]
        if failed:
            self.log("=" * 60)
            self.log("失败接口:")
            for result in failed[:10]:  # 只显示前10个
                self.log(f"  - {result['endpoint']}: {result.get('error', '未知错误')}")
            if len(failed) > 10:
                self.log(f"  ... 还有 {len(failed) - 10} 个失败接口")
        
        self.log("=" * 60)
    
    def export_results(self):
        """导出测试结果"""
        if not self.test_results:
            return
        
        timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
        
        # 导出Excel
        if HAS_OPENPYXL:
            excel_filename = f"自动化测试结果_{timestamp}.xlsx"
            if self.export_to_excel(excel_filename):
                self.log(f"Excel文件已保存: {excel_filename}", "SUCCESS")
        
        # 导出Word
        if HAS_DOCX:
            word_filename = f"自动化测试报告_{timestamp}.docx"
            if self.export_to_word(word_filename):
                self.log(f"Word文档已保存: {word_filename}", "SUCCESS")
    
    def export_to_excel(self, filename: str) -> bool:
        """导出为Excel"""
        try:
            wb = Workbook()
            ws = wb.active
            ws.title = "自动化测试结果"
            
            headers = ["接口", "描述", "请求路径", "请求参数", "请求体", "响应状态码", 
                      "响应数据", "耗时(ms)", "测试结果", "错误信息", "测试时间"]
            ws.append(headers)
            
            # 设置表头样式
            header_fill = PatternFill(start_color="366092", end_color="366092", fill_type="solid")
            header_font = Font(bold=True, color="FFFFFF", size=11)
            
            for col in range(1, len(headers) + 1):
                cell = ws.cell(row=1, column=col)
                cell.fill = header_fill
                cell.font = header_font
                cell.alignment = Alignment(horizontal="center", vertical="center")
            
            # 添加数据
            for result in self.test_results:
                row = [
                    result.get("endpoint", ""),
                    result.get("summary", ""),
                    result.get("request_path", ""),
                    json.dumps(result.get("request_params", {}), ensure_ascii=False),
                    json.dumps(result.get("request_data", {}), ensure_ascii=False),
                    result.get("response_status", ""),
                    json.dumps(result.get("response_data", {}), ensure_ascii=False)[:500],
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
            
            # 添加汇总
            ws.append([])
            summary_row = ws.max_row + 1
            ws.merge_cells(f"A{summary_row}:K{summary_row}")
            summary_cell = ws.cell(row=summary_row, column=1)
            summary_cell.value = f"测试汇总: 总计 {self.test_summary['total']} 个，通过 {self.test_summary['passed']} 个，失败 {self.test_summary['failed']} 个"
            summary_cell.font = Font(bold=True, size=12)
            summary_cell.alignment = Alignment(horizontal="center")
            
            wb.save(filename)
            return True
        except Exception as e:
            self.log(f"导出Excel失败: {str(e)}", "ERROR")
            return False
    
    def export_to_word(self, filename: str) -> bool:
        """导出为Word"""
        try:
            doc = Document()
            
            title = doc.add_heading('自动化接口测试报告', 0)
            title.alignment = WD_ALIGN_PARAGRAPH.CENTER
            
            doc.add_paragraph(f"测试时间: {self.test_summary.get('start_time', datetime.now())}")
            doc.add_paragraph(f"测试环境: {self.base_url}")
            doc.add_paragraph("")
            
            summary_para = doc.add_paragraph()
            summary_para.add_run("测试汇总: ").bold = True
            summary_para.add_run(
                f"总计 {self.test_summary['total']} 个，"
                f"通过 {self.test_summary['passed']} 个，"
                f"失败 {self.test_summary['failed']} 个"
            )
            doc.add_paragraph("")
            
            doc.add_heading('测试结果详情', level=1)
            
            for i, result in enumerate(self.test_results, 1):
                doc.add_heading(f"测试 {i}: {result.get('endpoint', '')}", level=2)
                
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
            return True
        except Exception as e:
            self.log(f"导出Word失败: {str(e)}", "ERROR")
            return False


def main():
    """主函数"""
    import getpass
    
    parser = argparse.ArgumentParser(description="自动化API测试工具")
    parser.add_argument(
        "--base-url",
        type=str,
        default="http://localhost:8080",
        help="后端服务地址 (默认: http://localhost:8080)"
    )
    parser.add_argument(
        "--username",
        type=str,
        default=None,
        help="登录用户名 (如果不提供，将提示输入)"
    )
    parser.add_argument(
        "--password",
        type=str,
        default=None,
        help="登录密码 (如果不提供，将提示输入，输入时不会显示)"
    )
    parser.add_argument(
        "--filter",
        type=str,
        nargs="+",
        help="过滤接口路径（只测试包含这些关键词的接口）"
    )
    
    args = parser.parse_args()
    
    # 如果没有提供用户名，提示输入
    username = args.username
    if not username:
        print("=" * 60)
        print("请输入登录信息")
        print("=" * 60)
        username = input("用户名: ").strip()
        if not username:
            print("错误: 用户名不能为空")
            return
    
    # 如果没有提供密码，提示输入（隐藏输入）
    password = args.password
    if not password:
        password = getpass.getpass("密码: ").strip()
        if not password:
            print("错误: 密码不能为空")
            return
    
    tester = AutoAPITester(
        base_url=args.base_url,
        username=username,
        password=password
    )
    
    tester.run_auto_test(filter_endpoints=args.filter)


if __name__ == "__main__":
    main()

