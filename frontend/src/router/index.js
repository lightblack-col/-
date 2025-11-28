import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getToken, hasPermission } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'todo/center',
        name: 'TodoCenter',
        component: () => import('@/views/TodoCenter.vue'),
        meta: { title: '待办中心', icon: 'List' }
      },
      {
        path: 'workflow/approval',
        name: 'ApprovalCenter',
        component: () => import('@/views/workflow/ApprovalCenter.vue'),
        meta: { title: '审批中心', icon: 'Edit', permission: 'workflow:approval:view' }
      },
      // 资产管理
      {
        path: 'asset/list',
        name: 'AssetList',
        component: () => import('@/views/asset/AssetList.vue'),
        meta: { title: '资产列表', icon: 'Box', permission: 'asset:list' }
      },
      {
        path: 'asset/ledger',
        name: 'AssetLedger',
        component: () => import('@/views/asset/AssetLedger.vue'),
        meta: { title: '资产台账', permission: 'asset:ledger:view' }
      },
      {
        path: 'asset/detail/:id',
        name: 'AssetDetail',
        component: () => import('@/views/asset/AssetDetail.vue'),
        meta: { title: '资产详情', hidden: true }
      },
      {
        path: 'asset/purchase',
        name: 'PurchaseRequest',
        component: () => import('@/views/asset/PurchaseRequest.vue'),
        meta: { title: '资产申购', permission: 'asset:purchase:list' }
      },
      {
        path: 'asset/borrow',
        name: 'AssetBorrow',
        component: () => import('@/views/asset/AssetBorrow.vue'),
        meta: { title: '资产领用', permission: 'asset:borrow:list' }
      },
      {
        path: 'asset/repair',
        name: 'AssetRepair',
        component: () => import('@/views/asset/AssetRepair.vue'),
        meta: { title: '资产维修', permission: 'asset:repair:list' }
      },
      {
        path: 'asset/repair/order',
        name: 'RepairOrder',
        component: () => import('@/views/asset/RepairOrder.vue'),
        meta: { title: '维修接单', permission: 'asset:repair:accept' }
      },
      {
        path: 'asset/scrap',
        name: 'AssetScrap',
        component: () => import('@/views/asset/AssetScrap.vue'),
        meta: { title: '资产报废', permission: 'asset:scrap:list' }
      },
      // 预约管理
      {
        path: 'booking/list',
        name: 'BookingList',
        component: () => import('@/views/booking/BookingList.vue'),
        meta: { title: '预约列表', icon: 'Calendar', permission: 'booking:list' }
      },
      {
        path: 'booking/calendar',
        name: 'BookingCalendar',
        component: () => import('@/views/booking/BookingCalendar.vue'),
        meta: { title: '预约日历', icon: 'Calendar', permission: 'booking:calendar' }
      },
      {
        path: 'booking/my',
        name: 'MyBooking',
        component: () => import('@/views/booking/MyBooking.vue'),
        meta: { title: '我的预约', icon: 'Calendar', permission: 'booking:my' }
      },
      // 人力中心
      {
        path: 'hr/employee',
        name: 'EmployeeList',
        component: () => import('@/views/hr/EmployeeList.vue'),
        meta: { title: '员工档案', permission: 'hr:employee:list' }
      },
      {
        path: 'hr/position',
        name: 'PositionList',
        component: () => import('@/views/hr/PositionList.vue'),
        meta: { title: '职位体系', permission: 'hr:position:list' }
      },
      {
        path: 'hr/my-profile',
        name: 'MyHrProfile',
        component: () => import('@/views/hr/MyProfile.vue'),
        meta: { title: '我的岗位', permission: 'hr:employee:self' }
      },
      {
        path: 'complaint/center',
        name: 'ComplaintCenter',
        component: () => import('@/views/complaint/ComplaintCenter.vue'),
        meta: { title: '投诉通道', icon: 'Warning', permission: 'complaint:submit' }
      },
      {
        path: 'promotion/center',
        name: 'PromotionCenter',
        component: () => import('@/views/promotion/PromotionCenter.vue'),
        meta: { title: '晋升通道', icon: 'UploadFilled', permission: 'promotion:apply' }
      },
      // 系统管理
      {
        path: 'system/user',
        name: 'UserList',
        component: () => import('@/views/system/UserList.vue'),
        meta: { title: '用户管理', icon: 'User', permission: 'system:user:list' }
      },
      {
        path: 'system/role',
        name: 'RoleList',
        component: () => import('@/views/system/RoleList.vue'),
        meta: { title: '角色管理', icon: 'UserFilled', permission: 'system:role:list' }
      },
      {
        path: 'system/permission',
        name: 'PermissionList',
        component: () => import('@/views/system/PermissionList.vue'),
        meta: { title: '权限管理', icon: 'Key', permission: 'system:permission:list' }
      },
      {
        path: 'system/dept',
        name: 'DeptList',
        component: () => import('@/views/system/DeptList.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding', permission: 'system:dept:list' }
      },
      {
        path: 'system/assistant',
        name: 'AIAssistant',
        component: () => import('@/views/system/AIAssistant.vue'),
        meta: { title: 'AI 助手', icon: 'MessageBox', permission: 'system:assistant:view' }
      },
      {
        path: 'system/log',
        name: 'SystemLog',
        component: () => import('@/views/system/SystemLog.vue'),
        meta: { title: '操作日志', icon: 'Document', permission: 'system:log:list' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/Forbidden.vue'),
    meta: { title: '无权限访问' }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 智慧园区资产管理系统` : '智慧园区资产管理系统'
  
  // 检查是否需要登录
  const token = getToken()
  
  if (to.path === '/login') {
    // 如果已登录，访问登录页时重定向到首页
    if (token) {
      next({ path: '/' })
    } else {
      next()
    }
  } else {
    // 需要登录的页面
    if (!token) {
      next({ path: '/login', query: { redirect: to.fullPath } })
    } else {
      const requiredPermissions = to.matched
        .flatMap(record => {
          const permissions = []
          if (record.meta?.permission) {
            permissions.push(record.meta.permission)
          }
          if (Array.isArray(record.meta?.permissions)) {
            permissions.push(...record.meta.permissions)
          }
          return permissions
        })
        .filter(Boolean)

      if (requiredPermissions.length > 0) {
        const pass = requiredPermissions.some(permission => hasPermission(permission))
        if (!pass) {
          ElMessage.error('无权限访问')
          next({ path: '/403', replace: true })
          return
        }
      }

      next()
    }
  }
})

export default router

