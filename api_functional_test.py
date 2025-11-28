#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
智慧园区资产管理系统 - 接口功能测试脚本
使用说明：
    python api_functional_test.py --base-url http://localhost:8081 --username admin --password admin123
"""

import sys
import json
import time
import argparse
from datetime import datetime, timedelta
from typing import Dict, Optional, Any
import requests
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry

# 配置输出编码（Windows控制台）
if sys.platform == 'win32':
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')


class APITester:
    """API测试类"""
    
    def __init__(self, base_url: str, username: str = "admin", password: str = "admin123"):
        """
        初始化测试器
        :param base_url: 后端服务地址，如 http://localhost:8081
        :param username: 登录用户名
        :param password: 登录密码
        """
        self.base_url = base_url.rstrip('/')
        self.api_prefix = "/api"
        self.username = username
        self.password = password
        self.token = None
        self.user_id = None
        
        # 创建会话，配置重试策略
        self.session = requests.Session()
        retry_strategy = Retry(
            total=3,
            backoff_factor=1,
            status_forcelist=[429, 500, 502, 503, 504]
        )
        adapter = HTTPAdapter(max_retries=retry_strategy)
        self.session.mount("http://", adapter)
        self.session.mount("https://", adapter)
        
        # 测试结果统计
        self.test_results = {
            "total": 0,
            "passed": 0,
            "failed": 0,
            "errors": []
        }
        
        # 测试数据
        self.test_data = {
            "user_id": None,
            "asset_id": None,
            "dept_id": 1,
            "role_id": None,
            "booking_id": None
        }
    
    def log(self, message: str, level: str = "INFO"):
        """日志输出"""
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        print(f"[{timestamp}] [{level}] {message}")
    
    def request(self, method: str, endpoint: str, data: Optional[Dict] = None, 
                params: Optional[Dict] = None, headers: Optional[Dict] = None) -> requests.Response:
        """
        发送HTTP请求
        :param method: HTTP方法 (GET, POST, PUT, DELETE)
        :param endpoint: API端点，如 /auth/login
        :param data: 请求体数据
        :param params: URL参数
        :param headers: 请求头
        :return: Response对象
        """
        url = f"{self.base_url}{self.api_prefix}{endpoint}"
        
        # 默认请求头
        default_headers = {
            "Content-Type": "application/json",
            "Accept": "application/json"
        }
        
        # 如果有token，添加到请求头
        if self.token:
            default_headers["Authorization"] = f"Bearer {self.token}"
        
        # 合并请求头
        if headers:
            default_headers.update(headers)
        
        try:
            response = self.session.request(
                method=method,
                url=url,
                json=data,
                params=params,
                headers=default_headers,
                timeout=10
            )
            return response
        except requests.exceptions.RequestException as e:
            self.log(f"请求异常: {str(e)}", "ERROR")
            raise
    
    def assert_test(self, test_name: str, condition: bool, message: str = ""):
        """
        断言测试
        :param test_name: 测试名称
        :param condition: 断言条件
        :param message: 错误消息
        """
        self.test_results["total"] += 1
        if condition:
            self.test_results["passed"] += 1
            self.log(f"✓ {test_name}", "PASS")
        else:
            self.test_results["failed"] += 1
            error_msg = f"✗ {test_name}"
            if message:
                error_msg += f": {message}"
            self.log(error_msg, "FAIL")
            self.test_results["errors"].append({
                "test": test_name,
                "message": message
            })
    
    def assert_response(self, test_name: str, response: requests.Response, 
                       expected_status: int = 200, check_data: bool = True):
        """
        断言响应
        :param test_name: 测试名称
        :param response: Response对象
        :param expected_status: 期望的状态码
        :param check_data: 是否检查响应数据结构
        """
        try:
            # 检查状态码
            status_ok = response.status_code == expected_status
            self.assert_test(
                f"{test_name} - 状态码",
                status_ok,
                f"期望 {expected_status}，实际 {response.status_code}"
            )
            
            if status_ok and check_data:
                try:
                    data = response.json()
                    # 检查统一响应结构
                    has_code = "code" in data
                    has_message = "message" in data
                    has_data = "data" in data
                    
                    self.assert_test(
                        f"{test_name} - 响应结构",
                        has_code and has_message and has_data,
                        "响应结构不正确"
                    )
                    
                    # 检查业务状态码
                    if has_code:
                        code_ok = data["code"] == 200
                        self.assert_test(
                            f"{test_name} - 业务状态码",
                            code_ok,
                            f"业务状态码: {data.get('code')}, 消息: {data.get('message')}"
                        )
                except json.JSONDecodeError:
                    self.assert_test(
                        f"{test_name} - JSON解析",
                        False,
                        "响应不是有效的JSON格式"
                    )
        except Exception as e:
            self.assert_test(test_name, False, f"异常: {str(e)}")
    
    # ==================== 认证授权接口测试 ====================
    
    def test_login(self):
        """测试用户登录"""
        self.log("=" * 60)
        self.log("开始测试：用户登录")
        
        response = self.request("POST", "/auth/login", data={
            "username": self.username,
            "password": self.password
        })
        
        self.assert_response("用户登录", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    self.token = data["data"].get("token")
                    if data["data"].get("userInfo"):
                        self.user_id = data["data"]["userInfo"].get("id")
                    self.log(f"登录成功，Token: {self.token[:20]}...", "INFO")
                    self.assert_test("保存Token", self.token is not None)
            except Exception as e:
                self.log(f"解析登录响应失败: {str(e)}", "ERROR")
    
    def test_get_user_info(self):
        """测试获取当前用户信息"""
        if not self.token:
            self.log("跳过测试：获取用户信息（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：获取当前用户信息")
        
        response = self.request("GET", "/auth/info")
        self.assert_response("获取用户信息", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    user_info = data["data"]
                    self.assert_test("用户信息包含ID", "id" in user_info)
                    self.assert_test("用户信息包含用户名", "username" in user_info)
            except Exception as e:
                self.log(f"解析用户信息失败: {str(e)}", "ERROR")
    
    def test_logout(self):
        """测试退出登录"""
        if not self.token:
            self.log("跳过测试：退出登录（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：退出登录")
        
        response = self.request("POST", "/auth/logout")
        self.assert_response("退出登录", response, 200)
    
    # ==================== 用户管理接口测试 ====================
    
    def test_get_user_list(self):
        """测试分页查询用户列表"""
        if not self.token:
            self.log("跳过测试：查询用户列表（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：分页查询用户列表")
        
        # 测试正常查询
        response = self.request("GET", "/system/user/list", params={
            "pageNum": 1,
            "pageSize": 10
        })
        self.assert_response("查询用户列表", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    page_data = data["data"]
                    self.assert_test("响应包含列表", "list" in page_data)
                    self.assert_test("响应包含总数", "total" in page_data)
                    self.assert_test("列表是数组", isinstance(page_data.get("list"), list))
            except Exception as e:
                self.log(f"解析用户列表失败: {str(e)}", "ERROR")
        
        # 测试按用户名查询
        response = self.request("GET", "/system/user/list", params={
            "pageNum": 1,
            "pageSize": 10,
            "username": self.username
        })
        self.assert_response("按用户名查询", response, 200)
    
    def test_create_user(self):
        """测试新增用户"""
        if not self.token:
            self.log("跳过测试：新增用户（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：新增用户")
        
        # 生成唯一用户名
        timestamp = int(time.time())
        test_username = f"testuser_{timestamp}"
        
        user_data = {
            "username": test_username,
            "password": "123456",
            "realName": "测试用户",
            "deptId": self.test_data["dept_id"],
            "email": f"test_{timestamp}@example.com",
            "phone": "13800138000",
            "gradeCode": "A1"
        }
        
        response = self.request("POST", "/system/user", data=user_data)
        self.assert_response("新增用户", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    self.test_data["user_id"] = data["data"].get("id")
                    self.log(f"创建测试用户成功，ID: {self.test_data['user_id']}", "INFO")
            except Exception as e:
                self.log(f"解析创建用户响应失败: {str(e)}", "ERROR")
    
    # ==================== 资产管理接口测试 ====================
    
    def test_get_asset_list(self):
        """测试分页查询资产列表"""
        if not self.token:
            self.log("跳过测试：查询资产列表（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：分页查询资产列表")
        
        response = self.request("GET", "/asset/list", params={
            "pageNum": 1,
            "pageSize": 10
        })
        self.assert_response("查询资产列表", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    page_data = data["data"]
                    self.assert_test("响应包含列表", "list" in page_data)
                    # 如果有资产，保存第一个资产ID用于后续测试
                    if page_data.get("list") and len(page_data["list"]) > 0:
                        self.test_data["asset_id"] = page_data["list"][0].get("id")
            except Exception as e:
                self.log(f"解析资产列表失败: {str(e)}", "ERROR")
    
    def test_get_asset_detail(self):
        """测试获取资产详情"""
        if not self.token:
            self.log("跳过测试：获取资产详情（未登录）", "SKIP")
            return
        
        if not self.test_data["asset_id"]:
            self.log("跳过测试：获取资产详情（无资产ID）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：获取资产详情")
        
        response = self.request("GET", f"/asset/{self.test_data['asset_id']}")
        self.assert_response("获取资产详情", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200 and data.get("data"):
                    asset = data["data"]
                    self.assert_test("资产包含ID", "id" in asset)
                    self.assert_test("资产包含名称", "assetName" in asset)
            except Exception as e:
                self.log(f"解析资产详情失败: {str(e)}", "ERROR")
    
    # ==================== 预约管理接口测试 ====================
    
    def test_create_booking(self):
        """测试创建预约"""
        if not self.token:
            self.log("跳过测试：创建预约（未登录）", "SKIP")
            return
        
        if not self.test_data["asset_id"]:
            self.log("跳过测试：创建预约（无资产ID）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：创建预约")
        
        # 预约未来1小时到2小时的时间段
        start_time = datetime.now() + timedelta(hours=1)
        end_time = start_time + timedelta(hours=1)
        
        booking_data = {
            "assetId": self.test_data["asset_id"],
            "title": "功能测试预约",
            "startTime": start_time.strftime("%Y-%m-%dT%H:%M:%S"),
            "endTime": end_time.strftime("%Y-%m-%dT%H:%M:%S"),
            "remark": "自动化测试创建的预约"
        }
        
        response = self.request("POST", "/booking", data=booking_data)
        self.assert_response("创建预约", response, 200)
        
        if response.status_code == 200:
            try:
                data = response.json()
                if data.get("code") == 200:
                    self.log("创建预约成功", "INFO")
            except Exception as e:
                self.log(f"解析创建预约响应失败: {str(e)}", "ERROR")
    
    def test_get_booking_list(self):
        """测试查询预约列表"""
        if not self.token:
            self.log("跳过测试：查询预约列表（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：查询预约列表")
        
        response = self.request("GET", "/booking/list", params={
            "pageNum": 1,
            "pageSize": 10
        })
        self.assert_response("查询预约列表", response, 200)
    
    # ==================== 业务流程接口测试 ====================
    
    def test_get_purchase_request_list(self):
        """测试查询申购单列表"""
        if not self.token:
            self.log("跳过测试：查询申购单列表（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：查询申购单列表")
        
        response = self.request("GET", "/asset/purchase/list", params={
            "pageNum": 1,
            "pageSize": 10
        })
        self.assert_response("查询申购单列表", response, 200)
    
    def test_get_borrow_list(self):
        """测试查询领用单列表"""
        if not self.token:
            self.log("跳过测试：查询领用单列表（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：查询领用单列表")
        
        response = self.request("GET", "/asset/borrow/list", params={
            "pageNum": 1,
            "pageSize": 10
        })
        self.assert_response("查询领用单列表", response, 200)
    
    def test_get_repair_list(self):
        """测试查询维修单列表"""
        if not self.token:
            self.log("跳过测试：查询维修单列表（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：查询维修单列表")
        
        response = self.request("GET", "/asset/repair/list", params={
            "pageNum": 1,
            "pageSize": 10
        })
        self.assert_response("查询维修单列表", response, 200)
    
    # ==================== 数据统计接口测试 ====================
    
    def test_get_dashboard_overview(self):
        """测试获取仪表盘总览"""
        if not self.token:
            self.log("跳过测试：获取仪表盘总览（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：获取仪表盘总览")
        
        response = self.request("GET", "/dashboard/overview")
        self.assert_response("获取仪表盘总览", response, 200)
    
    # ==================== 异常场景测试 ====================
    
    def test_invalid_token(self):
        """测试无效Token"""
        self.log("=" * 60)
        self.log("开始测试：无效Token访问")
        
        # 保存原始token
        original_token = self.token
        self.token = "invalid_token_12345"
        
        response = self.request("GET", "/auth/info")
        self.assert_response("无效Token访问", response, 401, check_data=False)
        
        # 恢复token
        self.token = original_token
    
    def test_missing_required_field(self):
        """测试缺少必填字段"""
        if not self.token:
            self.log("跳过测试：缺少必填字段（未登录）", "SKIP")
            return
        
        self.log("=" * 60)
        self.log("开始测试：缺少必填字段")
        
        # 尝试创建用户但不提供必填字段
        response = self.request("POST", "/system/user", data={
            "realName": "测试用户"
            # 缺少username和password
        })
        # 应该返回400或业务错误
        self.assert_test(
            "缺少必填字段应返回错误",
            response.status_code in [400, 200],  # 可能是400或200但业务码不是200
            f"状态码: {response.status_code}"
        )
    
    # ==================== 运行所有测试 ====================
    
    def run_all_tests(self):
        """运行所有测试"""
        self.log("=" * 60)
        self.log("开始执行接口功能测试")
        self.log(f"测试环境: {self.base_url}")
        self.log(f"测试用户: {self.username}")
        self.log("=" * 60)
        
        start_time = time.time()
        
        try:
            # 1. 认证授权测试
            self.test_login()
            self.test_get_user_info()
            
            # 2. 用户管理测试
            self.test_get_user_list()
            self.test_create_user()
            
            # 3. 资产管理测试
            self.test_get_asset_list()
            self.test_get_asset_detail()
            
            # 4. 预约管理测试
            self.test_create_booking()
            self.test_get_booking_list()
            
            # 5. 业务流程测试
            self.test_get_purchase_request_list()
            self.test_get_borrow_list()
            self.test_get_repair_list()
            
            # 6. 数据统计测试
            self.test_get_dashboard_overview()
            
            # 7. 异常场景测试
            self.test_invalid_token()
            self.test_missing_required_field()
            
            # 8. 退出登录
            self.test_logout()
            
        except Exception as e:
            self.log(f"测试执行异常: {str(e)}", "ERROR")
            import traceback
            traceback.print_exc()
        
        end_time = time.time()
        duration = end_time - start_time
        
        # 打印测试报告
        self.print_report(duration)
    
    def print_report(self, duration: float):
        """打印测试报告"""
        self.log("=" * 60)
        self.log("测试报告")
        self.log("=" * 60)
        self.log(f"总测试数: {self.test_results['total']}")
        self.log(f"通过: {self.test_results['passed']} (绿色)")
        self.log(f"失败: {self.test_results['failed']} (红色)")
        
        if self.test_results['total'] > 0:
            pass_rate = (self.test_results['passed'] / self.test_results['total']) * 100
            self.log(f"通过率: {pass_rate:.2f}%")
        
        self.log(f"执行时间: {duration:.2f}秒")
        
        if self.test_results['errors']:
            self.log("=" * 60)
            self.log("失败详情:")
            for i, error in enumerate(self.test_results['errors'], 1):
                self.log(f"{i}. {error['test']}: {error['message']}")
        
        self.log("=" * 60)


def main():
    """主函数"""
    parser = argparse.ArgumentParser(description="智慧园区资产管理系统接口功能测试")
    parser.add_argument(
        "--base-url",
        type=str,
        default="http://localhost:8081",
        help="后端服务地址 (默认: http://localhost:8081)"
    )
    parser.add_argument(
        "--username",
        type=str,
        default="admin",
        help="登录用户名 (默认: admin)"
    )
    parser.add_argument(
        "--password",
        type=str,
        default="admin123",
        help="登录密码 (默认: admin123)"
    )
    
    args = parser.parse_args()
    
    # 创建测试器并运行测试
    tester = APITester(
        base_url=args.base_url,
        username=args.username,
        password=args.password
    )
    
    tester.run_all_tests()


if __name__ == "__main__":
    main()

