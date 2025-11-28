#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
完整的自动化测试流程
功能：
1. 配置数据库
2. 验证后端服务
3. 运行接口测试
"""

import sys
import subprocess
import time
import requests
import argparse

# 配置输出编码（Windows控制台）
if sys.platform == 'win32':
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')


def log(message: str, level: str = "INFO"):
    """日志输出"""
    from datetime import datetime
    timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    print(f"[{timestamp}] [{level}] {message}")


def check_service(base_url: str, timeout: int = 30) -> bool:
    """检查后端服务是否运行"""
    log(f"检查后端服务: {base_url}")
    
    for i in range(timeout):
        try:
            response = requests.get(f"{base_url}/v3/api-docs", timeout=2)
            if response.status_code == 200:
                log("后端服务运行正常", "SUCCESS")
                return True
        except:
            pass
        
        if i < timeout - 1:
            time.sleep(1)
            if (i + 1) % 5 == 0:
                log(f"等待服务启动... ({i + 1}/{timeout})", "INFO")
    
    log("后端服务未运行", "ERROR")
    return False


def run_database_setup() -> bool:
    """运行数据库配置"""
    log("=" * 60)
    log("步骤1: 配置数据库")
    log("=" * 60)
    
    try:
        result = subprocess.run(
            [sys.executable, "setup_database.py"],
            capture_output=True,
            text=True,
            encoding='utf-8'
        )
        
        print(result.stdout)
        if result.stderr:
            print(result.stderr)
        
        return result.returncode == 0
    except Exception as e:
        log(f"运行数据库配置失败: {str(e)}", "ERROR")
        return False


def run_api_test(base_url: str = "http://localhost:8080") -> bool:
    """运行接口测试"""
    log("=" * 60)
    log("步骤3: 运行接口测试")
    log("=" * 60)
    
    try:
        result = subprocess.run(
            [sys.executable, "swagger_api_tester.py", "--base-url", base_url],
            encoding='utf-8'
        )
        
        return result.returncode == 0
    except Exception as e:
        log(f"运行接口测试失败: {str(e)}", "ERROR")
        return False


def main():
    """主函数"""
    parser = argparse.ArgumentParser(description="完整的自动化测试流程")
    parser.add_argument(
        "--base-url",
        type=str,
        default="http://localhost:8080",
        help="后端服务地址 (默认: http://localhost:8080)"
    )
    parser.add_argument(
        "--skip-db",
        action="store_true",
        help="跳过数据库配置（假设数据库已配置）"
    )
    parser.add_argument(
        "--skip-service-check",
        action="store_true",
        help="跳过服务检查（假设服务已运行）"
    )
    parser.add_argument(
        "--test-only",
        action="store_true",
        help="仅运行测试（跳过数据库配置和服务检查）"
    )
    
    args = parser.parse_args()
    
    log("=" * 60)
    log("开始自动化测试流程")
    log("=" * 60)
    
    # 步骤1: 配置数据库
    if not args.test_only and not args.skip_db:
        if not run_database_setup():
            log("数据库配置失败，请检查错误信息", "ERROR")
            return
    
    # 步骤2: 检查后端服务
    if not args.test_only and not args.skip_service_check:
        log("=" * 60)
        log("步骤2: 检查后端服务")
        log("=" * 60)
        
        if not check_service(args.base_url):
            log("后端服务未运行，请先启动后端服务", "ERROR")
            log("启动命令: mvn spring-boot:run", "INFO")
            return
    
    # 步骤3: 运行测试
    run_api_test(args.base_url)
    
    log("=" * 60)
    log("测试流程完成")
    log("=" * 60)


if __name__ == "__main__":
    main()

