# 智慧园区资产管理系统 - 后端项目

## 项目概述

本项目是基于Spring Boot开发的企业级资产管理系统后端，采用前后端分离架构，实现了资产全生命周期管理、RBAC权限控制、资源预约等功能。

## 技术栈

- **框架**: Spring Boot 3.5.7
- **数据库**: MySQL 5.7+
- **ORM**: MyBatis-Plus 3.5.5
- **缓存**: Redis
- **安全**: Spring Security + JWT
- **工具**: Lombok, Hutool, EasyExcel
- **Java版本**: JDK 17

## 项目结构

```
src/main/java/com/smartparkassetmanagementsystem/
├── common/              # 通用类
│   ├── Result.java      # 统一响应结果
│   ├── PageResult.java  # 分页结果
│   ├── UserContext.java # 用户上下文
│   └── exception/       # 异常处理
├── config/              # 配置类
│   ├── MyBatisPlusConfig.java  # MyBatis Plus配置
│   ├── RedisConfig.java        # Redis配置
│   └── SecurityConfig.java     # Security配置
├── controller/          # 控制器层
│   ├── AuthController.java     # 认证控制器
│   ├── AssetController.java    # 资产管理控制器
│   └── BookingController.java  # 预约管理控制器
├── service/            # 服务层接口
│   ├── AuthService.java
│   ├── AssetService.java
│   └── BookingService.java
├── service/impl/       # 服务层实现
│   ├── AuthServiceImpl.java
│   ├── AssetServiceImpl.java
│   └── BookingServiceImpl.java
├── mapper/             # 数据访问层
│   ├── SysUserMapper.java
│   ├── SysAssetMapper.java
│   ├── BizBookingMapper.java
│   └── ...
├── entity/             # 实体类
│   ├── SysUser.java
│   ├── SysAsset.java
│   ├── BizBooking.java
│   └── ...
├── dto/                 # 数据传输对象
│   ├── LoginRequest.java
│   └── LoginResponse.java
├── util/                # 工具类
│   ├── JwtUtil.java          # JWT工具
│   ├── RedisLockUtil.java    # Redis分布式锁
│   ├── CodeGenerator.java    # 单号生成器
│   └── PasswordUtil.java     # 密码工具
├── security/            # 安全相关
│   └── JwtAuthenticationFilter.java  # JWT认证过滤器
└── aspect/              # AOP切面
    └── LogAspect.java   # 操作日志切面
```

## 已实现功能

### 1. 基础架构
- ✅ 统一响应格式（Result）
- ✅ 全局异常处理
- ✅ 分页查询支持
- ✅ 用户上下文工具

### 2. 认证授权
- ✅ JWT令牌生成和验证
- ✅ Spring Security集成
- ✅ 用户登录认证
- ✅ 密码加密（BCrypt）

### 3. 系统管理（基础）
- ✅ 用户管理（实体、Mapper）
- ✅ 角色管理（实体、Mapper）
- ✅ 权限管理（实体、Mapper）
- ✅ 部门管理（实体、Mapper）

### 4. 资产管理
- ✅ 资产CRUD操作
- ✅ 资产分类管理（实体、Mapper）
- ✅ 资产状态管理
- ✅ 资产查询（支持多条件）

### 5. 预约管理
- ✅ 预约创建（含分布式锁）
- ✅ 预约取消
- ✅ 预约冲突检测
- ✅ 预约时间规则验证
- ✅ 预约列表查询

### 6. 工具类
- ✅ JWT工具类
- ✅ Redis分布式锁
- ✅ 单号生成器（申购、领用、维修、报废、预约）
- ✅ 密码加密工具

### 7. AOP日志
- ✅ 操作日志自动记录
- ✅ 记录操作人、时间、IP、参数等信息

## 数据库表结构

所有数据库表对应的实体类已创建，包括：
- 系统管理：sys_user, sys_role, sys_permission, sys_dept, sys_log, sys_user_role, sys_role_permission
- 资产管理：sys_category, sys_asset, biz_purchase_request, biz_asset_borrow, biz_asset_repair, biz_asset_scrap
- 预约管理：biz_booking

## 配置说明

### application.properties配置

```properties
# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/smart_park_asset
spring.datasource.username=root
spring.datasource.password=root

# Redis配置
spring.data.redis.host=localhost
spring.data.redis.port=6379

# JWT配置
jwt.secret=smartParkAssetManagementSystemSecretKey2024
jwt.expiration=86400000  # 24小时
```

### 数据库初始化

请根据需求规格文档中的SQL语句创建数据库表结构。

## API接口

### 认证接口
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/logout` - 退出登录
- `GET /api/auth/info` - 获取当前用户信息

### 资产管理接口
- `GET /api/asset/list` - 分页查询资产列表
- `GET /api/asset/{id}` - 获取资产详情
- `POST /api/asset` - 新增资产
- `PUT /api/asset/{id}` - 更新资产
- `DELETE /api/asset/{id}` - 删除资产

### 预约管理接口
- `POST /api/booking` - 创建预约
- `PUT /api/booking/{id}/cancel` - 取消预约
- `GET /api/booking/list` - 查询预约列表
- `GET /api/booking/my` - 查询我的预约

## 待完善功能

以下功能模块的Service和Controller需要根据业务需求完善：

1. **系统管理模块**
   - 用户管理（增删改查、批量导入导出）
   - 角色管理（增删改查、权限分配）
   - 权限管理（增删改查）
   - 部门管理（树形结构管理）
   - 操作日志查询

2. **资产流程管理**
   - 资产申购流程
   - 资产领用/归还流程
   - 资产维修流程
   - 资产报废流程

3. **数据统计与仪表盘**
   - 资产总览统计
   - 费用分析
   - 预约分析
   - 维修统计

4. **其他功能**
   - Excel导入导出
   - 文件上传（故障图片等）
   - 权限验证（@PreAuthorize注解）

## 运行说明

1. **环境要求**
   - JDK 17+
   - Maven 3.6+
   - MySQL 5.7+
   - Redis 5.0+

2. **启动步骤**
   ```bash
   # 1. 创建数据库
   CREATE DATABASE smart_park_asset;
   
   # 2. 执行SQL脚本创建表结构（参考需求规格文档）
   
   # 3. 启动Redis服务
   
   # 4. 修改application.properties中的数据库配置
   
   # 5. 运行项目
   mvn spring-boot:run
   ```

3. **测试接口**
   - 使用Postman或其他API工具测试接口
   - 登录接口：POST http://localhost:8081/api/auth/login
   - 请求体：{"username":"admin","password":"123456"}

## 注意事项

1. 所有接口（除登录接口外）都需要在请求头中携带JWT令牌：
   ```
   Authorization: Bearer {token}
   ```

2. 用户密码使用BCrypt加密存储

3. 预约功能使用Redis分布式锁确保并发安全

4. 操作日志通过AOP自动记录，无需手动调用

## 开发建议

1. 其他模块的Service和Controller可以参考AssetService和BookingService的实现方式
2. 权限验证使用@PreAuthorize注解，格式：@PreAuthorize("hasAuthority('权限编码')")
3. 分页查询统一使用MyBatis-Plus的Page对象
4. 业务异常统一使用BusinessException抛出
5. 所有Controller方法返回Result<T>类型

## 作者

根据需求规格文档开发

## 版本

V1.0 - 初始版本

