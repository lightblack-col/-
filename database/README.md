# 数据库初始化说明

## 文件说明

- `smart_park_asset.sql` - 完整的数据库创建脚本，包含所有表结构和初始化数据

## 使用方法

### 方法1：使用Navicat导入

1. 打开Navicat
2. 连接到MySQL数据库
3. 右键点击连接 → 新建数据库 → 数据库名：`smart_park_asset`，字符集：`utf8mb4`，排序规则：`utf8mb4_unicode_ci`
4. 双击打开数据库
5. 右键点击数据库 → 运行SQL文件
6. 选择 `smart_park_asset.sql` 文件
7. 点击开始执行

### 方法2：使用命令行

```bash
mysql -u root -p < smart_park_asset.sql
```

### 方法3：使用MySQL Workbench

1. 打开MySQL Workbench
2. 连接到MySQL服务器
3. File → Open SQL Script → 选择 `smart_park_asset.sql`
4. 点击执行按钮（⚡）

## 默认账号

SQL脚本中已创建以下默认账号（密码均为：123456）：

| 用户名 | 角色 | 说明 |
|--------|------|------|
| admin | 系统管理员 | 拥有所有权限 |
| manager | 部门主管 | 可以审批和查看部门数据 |
| user | 普通员工 | 可以查询、预约、申领资产 |
| repair | 维修人员 | 可以处理维修工单 |

**注意**：默认密码哈希值已包含在SQL文件中，但建议首次登录后立即修改密码。

## 密码说明

SQL脚本中的密码哈希值是对应密码"123456"的BCrypt加密结果。

如果需要在数据库中手动修改密码，可以使用以下Java代码生成BCrypt哈希：

```java
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String encodedPassword = encoder.encode("你的密码");
System.out.println(encodedPassword);
```

或者使用Spring Boot应用启动后，通过用户管理界面修改密码。

## 表结构说明

数据库包含以下表：

### 系统管理表
- sys_user - 用户表
- sys_dept - 部门表
- sys_role - 角色表
- sys_permission - 权限表
- sys_user_role - 用户角色关联表
- sys_role_permission - 角色权限关联表
- sys_log - 操作日志表

### 资产管理表
- sys_category - 资产分类表
- sys_asset - 资产表
- biz_purchase_request - 资产申购单表
- biz_asset_borrow - 资产领用表
- biz_asset_repair - 资产维修表
- biz_asset_scrap - 资产报废表

### 预约管理表
- biz_booking - 预约表

## 初始化数据

SQL脚本包含以下初始化数据：

1. **部门数据**：4个示例部门（园区管理部、技术部、财务部、行政部）
2. **角色数据**：4个角色（系统管理员、部门主管、普通员工、维修人员）
3. **用户数据**：4个默认用户
4. **资产分类**：9个示例分类（设备、IT设备、会议室等）
5. **权限数据**：基础权限配置
6. **角色权限关联**：为各角色分配相应权限

## 注意事项

1. 执行SQL脚本前，请确保MySQL版本为5.7或以上
2. 如果数据库已存在，脚本会先创建新的数据库（如果不存在）
3. 所有表使用InnoDB引擎，支持事务
4. 字符集使用utf8mb4，支持中文和emoji
5. 所有表都有适当的主键和索引，优化查询性能

## 验证安装

执行SQL脚本后，可以通过以下SQL验证：

```sql
-- 检查数据库是否存在
SHOW DATABASES LIKE 'smart_park_asset';

-- 检查表是否创建成功
USE smart_park_asset;
SHOW TABLES;

-- 检查用户数据
SELECT id, username, real_name, status FROM sys_user;

-- 检查角色数据
SELECT id, role_name, role_code FROM sys_role;
```

## 后续操作

1. 修改默认密码（特别是admin账号）
2. 根据实际组织架构调整部门数据
3. 根据实际需求配置权限
4. 导入或创建真实的资产数据

