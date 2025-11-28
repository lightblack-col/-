#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
数据库配置和测试数据自动填充脚本
功能：
1. 读取后端配置文件获取数据库连接信息
2. 自动创建数据库（如果不存在）
3. 执行SQL脚本初始化表结构
4. 填充测试数据
5. 验证数据库配置
"""

import sys
import os
import re
import argparse
from pathlib import Path

# 配置输出编码（Windows控制台）
if sys.platform == 'win32':
    import io
    sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
    sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

try:
    import pymysql
    HAS_PYMYSQL = True
except ImportError:
    HAS_PYMYSQL = False
    print("警告: 未安装pymysql，请运行: pip install pymysql")


class DatabaseSetup:
    """数据库配置和初始化类"""
    
    def __init__(self, config_file: str = None):
        """
        初始化
        :param config_file: 配置文件路径，默认读取 application.properties
        """
        self.config_file = config_file or "src/main/resources/application.properties"
        self.db_config = {}
        self.connection = None
        
    def log(self, message: str, level: str = "INFO"):
        """日志输出"""
        from datetime import datetime
        timestamp = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        print(f"[{timestamp}] [{level}] {message}")
    
    def read_config(self) -> bool:
        """读取配置文件"""
        try:
            if not os.path.exists(self.config_file):
                self.log(f"配置文件不存在: {self.config_file}", "ERROR")
                return False
            
            with open(self.config_file, 'r', encoding='utf-8') as f:
                content = f.read()
            
            # 解析数据库配置
            url_match = re.search(r'spring\.datasource\.url=jdbc:mysql://([^:]+):(\d+)/([^?]+)', content)
            username_match = re.search(r'spring\.datasource\.username=(\S+)', content)
            password_match = re.search(r'spring\.datasource\.password=(\S+)', content)
            
            if not url_match or not username_match or not password_match:
                self.log("无法解析数据库配置", "ERROR")
                return False
            
            host = url_match.group(1)
            port = int(url_match.group(2))
            database = url_match.group(3)
            username = username_match.group(1)
            password = password_match.group(1)
            
            self.db_config = {
                "host": host,
                "port": port,
                "database": database,
                "username": username,
                "password": password
            }
            
            self.log(f"数据库配置读取成功: {host}:{port}/{database}", "SUCCESS")
            return True
            
        except Exception as e:
            self.log(f"读取配置文件失败: {str(e)}", "ERROR")
            return False
    
    def connect(self, use_database: bool = False) -> bool:
        """连接数据库"""
        if not HAS_PYMYSQL:
            self.log("pymysql未安装，无法连接数据库", "ERROR")
            self.log("请运行: pip install pymysql", "INFO")
            return False
        
        try:
            config = self.db_config.copy()
            if not use_database:
                config.pop("database", None)
            
            self.connection = pymysql.connect(
                host=config["host"],
                port=config["port"],
                user=config["username"],
                password=config["password"],
                database=config.get("database"),
                charset='utf8mb4',
                cursorclass=pymysql.cursors.DictCursor
            )
            
            self.log("数据库连接成功", "SUCCESS")
            return True
            
        except pymysql.Error as e:
            self.log(f"数据库连接失败: {str(e)}", "ERROR")
            return False
    
    def create_database(self) -> bool:
        """创建数据库（如果不存在）"""
        try:
            if not self.connect(use_database=False):
                return False
            
            cursor = self.connection.cursor()
            database = self.db_config["database"]
            
            # 检查数据库是否存在
            cursor.execute(f"SHOW DATABASES LIKE '{database}'")
            if cursor.fetchone():
                self.log(f"数据库 {database} 已存在", "INFO")
                cursor.close()
                self.connection.close()
                return True
            
            # 创建数据库
            cursor.execute(f"CREATE DATABASE IF NOT EXISTS `{database}` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci")
            self.log(f"数据库 {database} 创建成功", "SUCCESS")
            
            cursor.close()
            self.connection.close()
            return True
            
        except Exception as e:
            self.log(f"创建数据库失败: {str(e)}", "ERROR")
            if self.connection:
                self.connection.close()
            return False
    
    def execute_sql_file(self, sql_file: str) -> bool:
        """执行SQL文件"""
        try:
            if not os.path.exists(sql_file):
                self.log(f"SQL文件不存在: {sql_file}", "ERROR")
                return False
            
            if not self.connect(use_database=True):
                return False
            
            self.log(f"开始执行SQL文件: {sql_file}", "INFO")
            
            with open(sql_file, 'r', encoding='utf-8') as f:
                sql_content = f.read()
            
            # 分割SQL语句（按分号和换行）
            # 移除注释和空行
            sql_statements = []
            current_statement = ""
            
            for line in sql_content.split('\n'):
                line = line.strip()
                # 跳过注释和空行
                if not line or line.startswith('--') or line.startswith('/*'):
                    continue
                
                current_statement += line + " "
                
                # 如果行以分号结尾，说明是一个完整的语句
                if line.endswith(';'):
                    if current_statement.strip():
                        sql_statements.append(current_statement.strip())
                    current_statement = ""
            
            # 执行SQL语句
            cursor = self.connection.cursor()
            success_count = 0
            error_count = 0
            
            for i, sql in enumerate(sql_statements, 1):
                if not sql or sql == ';':
                    continue
                
                try:
                    cursor.execute(sql)
                    success_count += 1
                    if i % 10 == 0:
                        self.log(f"已执行 {i} 条SQL语句...", "INFO")
                except pymysql.Error as e:
                    error_count += 1
                    # 忽略一些常见的错误（如表已存在等）
                    if "already exists" not in str(e).lower() and "duplicate" not in str(e).lower():
                        self.log(f"SQL执行错误 (第{i}条): {str(e)[:100]}", "WARN")
            
            self.connection.commit()
            cursor.close()
            self.connection.close()
            
            self.log(f"SQL文件执行完成: 成功 {success_count} 条, 失败 {error_count} 条", "SUCCESS")
            return error_count == 0
            
        except Exception as e:
            self.log(f"执行SQL文件失败: {str(e)}", "ERROR")
            if self.connection:
                self.connection.close()
            return False
    
    def verify_database(self) -> bool:
        """验证数据库配置"""
        try:
            if not self.connect(use_database=True):
                return False
            
            cursor = self.connection.cursor()
            
            # 检查表是否存在
            cursor.execute("SHOW TABLES")
            tables = [row[f'Tables_in_{self.db_config["database"]}'] for row in cursor.fetchall()]
            
            self.log(f"数据库表数量: {len(tables)}", "INFO")
            
            # 检查关键表
            key_tables = [
                "sys_user", "sys_dept", "sys_role", "sys_permission",
                "sys_asset", "sys_category", "biz_booking"
            ]
            
            missing_tables = [t for t in key_tables if t not in tables]
            if missing_tables:
                self.log(f"缺少关键表: {', '.join(missing_tables)}", "WARN")
            else:
                self.log("所有关键表都存在", "SUCCESS")
            
            # 检查用户数据
            cursor.execute("SELECT COUNT(*) as count FROM sys_user")
            user_count = cursor.fetchone()["count"]
            self.log(f"用户数量: {user_count}", "INFO")
            
            if user_count == 0:
                self.log("警告: 没有用户数据，建议填充测试数据", "WARN")
            
            # 检查部门数据
            cursor.execute("SELECT COUNT(*) as count FROM sys_dept")
            dept_count = cursor.fetchone()["count"]
            self.log(f"部门数量: {dept_count}", "INFO")
            
            # 检查资产数据
            cursor.execute("SELECT COUNT(*) as count FROM sys_asset")
            asset_count = cursor.fetchone()["count"]
            self.log(f"资产数量: {asset_count}", "INFO")
            
            cursor.close()
            self.connection.close()
            
            return True
            
        except Exception as e:
            self.log(f"验证数据库失败: {str(e)}", "ERROR")
            if self.connection:
                self.connection.close()
            return False
    
    def fill_test_data(self) -> bool:
        """填充测试数据（如果数据不足）"""
        try:
            if not self.connect(use_database=True):
                return False
            
            cursor = self.connection.cursor()
            
            # 检查用户数据
            cursor.execute("SELECT COUNT(*) as count FROM sys_user")
            user_count = cursor.fetchone()["count"]
            
            if user_count == 0:
                self.log("填充测试用户数据...", "INFO")
                # 这里可以添加更多的测试数据插入逻辑
                # 由于密码需要BCrypt加密，建议使用SQL脚本中的默认用户
            
            # 检查资产数据
            cursor.execute("SELECT COUNT(*) as count FROM sys_asset")
            asset_count = cursor.fetchone()["count"]
            
            if asset_count == 0:
                self.log("提示: 没有资产数据，可以通过接口或管理界面添加", "INFO")
            
            cursor.close()
            self.connection.close()
            
            return True
            
        except Exception as e:
            self.log(f"填充测试数据失败: {str(e)}", "ERROR")
            if self.connection:
                self.connection.close()
            return False
    
    def setup(self, sql_file: str = None) -> bool:
        """完整的数据库设置流程"""
        self.log("=" * 60)
        self.log("开始数据库配置和初始化")
        self.log("=" * 60)
        
        # 1. 读取配置
        if not self.read_config():
            return False
        
        # 2. 创建数据库
        if not self.create_database():
            return False
        
        # 3. 执行SQL脚本
        sql_file = sql_file or "database/smart_park_asset.sql"
        if os.path.exists(sql_file):
            if not self.execute_sql_file(sql_file):
                self.log("SQL脚本执行有错误，但继续验证...", "WARN")
        else:
            self.log(f"SQL文件不存在: {sql_file}，跳过初始化", "WARN")
        
        # 4. 验证数据库
        if not self.verify_database():
            return False
        
        # 5. 填充测试数据（如果需要）
        self.fill_test_data()
        
        self.log("=" * 60)
        self.log("数据库配置完成！")
        self.log("=" * 60)
        self.log("\n默认账号信息:")
        self.log("  用户名: admin, 密码: 123456")
        self.log("  用户名: manager, 密码: 123456")
        self.log("  用户名: user, 密码: 123456")
        self.log("  用户名: repair, 密码: 123456")
        self.log("\n现在可以运行接口测试工具进行测试了！")
        
        return True


def main():
    """主函数"""
    parser = argparse.ArgumentParser(description="数据库配置和测试数据自动填充工具")
    parser.add_argument(
        "--config",
        type=str,
        default="src/main/resources/application.properties",
        help="配置文件路径 (默认: src/main/resources/application.properties)"
    )
    parser.add_argument(
        "--sql-file",
        type=str,
        default="database/smart_park_asset.sql",
        help="SQL脚本文件路径 (默认: database/smart_park_asset.sql)"
    )
    parser.add_argument(
        "--skip-sql",
        action="store_true",
        help="跳过SQL脚本执行（仅验证数据库）"
    )
    
    args = parser.parse_args()
    
    setup = DatabaseSetup(config_file=args.config)
    
    if args.skip_sql:
        # 仅验证
        if setup.read_config():
            setup.verify_database()
    else:
        # 完整设置
        setup.setup(sql_file=args.sql_file)


if __name__ == "__main__":
    main()

