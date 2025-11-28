# 智慧园区资产管理系统前端

基于 Vue 3 + Element Plus 的前端项目

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vue Router 4** - 官方路由管理器
- **Vuex 4** - 状态管理
- **Element Plus** - Vue 3 UI 组件库
- **Axios** - HTTP 客户端
- **ECharts** - 数据可视化图表库
- **Day.js** - 日期处理库

## 项目结构

```
frontend/
├── public/                 # 静态资源
│   └── index.html          # HTML 模板
├── src/
│   ├── api/                # API 接口封装
│   │   ├── auth.js         # 认证相关 API
│   │   ├── user.js         # 用户管理 API
│   │   ├── asset.js        # 资产管理 API
│   │   ├── booking.js      # 预约管理 API
│   │   ├── role.js         # 角色管理 API
│   │   ├── purchase.js     # 资产申购 API
│   │   ├── borrow.js       # 资产领用 API
│   │   ├── repair.js       # 资产维修 API
│   │   └── scrap.js        # 资产报废 API
│   ├── assets/             # 资源文件
│   ├── components/         # 公共组件
│   ├── layout/             # 布局组件
│   │   └── index.vue       # 主布局
│   ├── router/             # 路由配置
│   │   └── index.js        # 路由定义
│   ├── store/              # Vuex 状态管理
│   │   └── index.js        # Store 配置
│   ├── styles/             # 全局样式
│   │   └── index.css       # 主样式文件
│   ├── utils/              # 工具函数
│   │   ├── request.js      # Axios 封装
│   │   └── auth.js         # 权限工具
│   ├── views/              # 页面组件
│   │   ├── Login.vue       # 登录页
│   │   ├── Dashboard.vue   # 仪表盘
│   │   ├── asset/          # 资产管理页面
│   │   │   └── AssetList.vue
│   │   ├── booking/        # 预约管理页面
│   │   │   ├── BookingList.vue
│   │   │   └── BookingCalendar.vue
│   │   └── system/         # 系统管理页面
│   │       ├── UserList.vue
│   │       └── RoleList.vue
│   ├── App.vue             # 根组件
│   └── main.js             # 入口文件
├── package.json            # 项目配置
├── vue.config.js           # Vue CLI 配置
└── README.md               # 项目说明
```

## 安装依赖

```bash
cd frontend
npm install
```

## 开发环境运行

```bash
npm run serve
```

访问地址：http://localhost:8080

## 生产环境构建

```bash
npm run build
```

构建后的文件在 `dist/` 目录

## 配置说明

### 后端 API 地址

在 `vue.config.js` 中配置代理：

```javascript
proxy: {
  '/api': {
    target: 'http://localhost:8081',
    changeOrigin: true,
    ws: true
  }
}
```

### 环境变量

可以创建 `.env.development` 和 `.env.production` 文件配置不同环境：

```bash
# .env.development
VUE_APP_API_BASE_URL=http://localhost:8081

# .env.production
VUE_APP_API_BASE_URL=https://api.example.com
```

## 主要功能

### 1. 用户认证
- 登录/退出
- JWT Token 认证
- 权限控制

### 2. 资产管理
- 资产列表查询
- 资产新增/编辑/删除
- 资产导入/导出
- 资产详情查看

### 3. 预约管理
- 预约列表
- 创建预约
- 取消预约
- 预约日历视图

### 4. 系统管理
- 用户管理
- 角色管理
- 权限管理
- 部门管理

### 5. 资产流程管理
- 资产申购
- 资产领用/归还
- 资产维修
- 资产报废

### 6. 数据统计
- 仪表盘总览
- 资产状态分布
- 费用趋势分析

## 权限控制

### 路由权限

在路由配置中使用 `meta.permission` 定义权限：

```javascript
{
  path: 'asset/list',
  name: 'AssetList',
  component: () => import('@/views/asset/AssetList.vue'),
  meta: { title: '资产列表', permission: 'asset:list' }
}
```

### 按钮权限

在组件中使用 `v-if` 和 `hasPermission` 函数：

```vue
<el-button v-if="hasPermission('asset:add')">新增资产</el-button>
```

## API 封装

所有 API 请求都封装在 `src/api/` 目录下，使用统一的请求拦截器和响应拦截器处理：

- 自动添加 JWT Token
- 统一错误处理
- 401 自动跳转登录页

## 注意事项

1. **浏览器兼容性**：支持现代浏览器（Chrome、Firefox、Edge、Safari）
2. **Node.js 版本**：建议使用 Node.js 14+ 版本
3. **后端服务**：确保后端服务运行在 http://localhost:8081
4. **跨域问题**：开发环境使用代理解决，生产环境需要配置 CORS

## 开发规范

### 代码风格
- 使用 ESLint 进行代码检查
- 遵循 Vue 3 Composition API 规范
- 组件命名使用 PascalCase
- 文件命名使用 PascalCase

### 提交规范
- feat: 新功能
- fix: 修复 bug
- docs: 文档更新
- style: 代码格式调整
- refactor: 代码重构
- test: 测试相关
- chore: 构建过程或辅助工具的变动

## 常见问题

### 1. 登录后跳转失败
检查路由配置和权限设置

### 2. API 请求失败
检查后端服务是否启动，以及代理配置是否正确

### 3. 样式不生效
检查 Element Plus 是否正确引入

## 后续开发计划

- [ ] 完善资产流程管理页面
- [ ] 实现权限管理页面
- [ ] 实现部门管理页面
- [ ] 完善预约日历功能
- [ ] 实现数据导出功能
- [ ] 添加更多图表展示
- [ ] 优化移动端适配

## 许可证

MIT License

