<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" :class="['sidebar', { 'is-collapse': isCollapse }]">
      <div class="logo">
        <img v-if="!isCollapse" src="@/assets/logo.png" alt="Logo" style="height: 40px; margin-right: 10px;">
        <span v-if="!isCollapse">资产管理系统</span>
      </div>
      <div class="sidebar-content">
        <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          :collapse-transition="false"
          router
          class="sidebar-menu"
        >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <template #title>仪表盘</template>
        </el-menu-item>
        <el-menu-item index="/todo/center">
          <el-icon><List /></el-icon>
          <template #title>待办中心</template>
        </el-menu-item>
        <el-menu-item
          index="/workflow/approval"
          v-if="hasPermission('workflow:approval:view')"
        >
          <el-icon><Edit /></el-icon>
          <template #title>审批中心</template>
        </el-menu-item>
        <el-menu-item
          index="/asset/repair/order"
          v-if="hasPermission('asset:repair:accept')"
        >
          <el-icon><Tools /></el-icon>
          <template #title>维修接单</template>
        </el-menu-item>
        
        <el-sub-menu index="asset" v-if="gradeAtLeast('A2')">
          <template #title>
            <el-icon><Box /></el-icon>
            <span>资产管理</span>
          </template>
          <el-menu-item index="/asset/list" v-if="hasPermission('asset:list')">资产列表</el-menu-item>
          <el-menu-item index="/asset/purchase" v-if="hasPermission('asset:purchase:list')">资产申购</el-menu-item>
          <el-menu-item index="/asset/borrow" v-if="hasPermission('asset:borrow:list')">资产领用</el-menu-item>
        <el-menu-item index="/asset/repair" v-if="hasPermission('asset:repair:list')">资产维修</el-menu-item>
        <el-menu-item index="/asset/scrap" v-if="hasPermission('asset:scrap:list')">资产报废</el-menu-item>
          <el-menu-item index="/asset/ledger" v-if="hasPermission('asset:ledger:view')">资产台账</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="booking">
          <template #title>
            <el-icon><Calendar /></el-icon>
            <span>预约管理</span>
          </template>
          <el-menu-item index="/booking/list">预约列表</el-menu-item>
          <el-menu-item index="/booking/calendar">预约日历</el-menu-item>
          <el-menu-item index="/booking/my" v-if="hasPermission('booking:my')">我的预约</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="support">
          <template #title>
            <el-icon><Warning /></el-icon>
            <span>员工通道</span>
          </template>
          <el-menu-item index="/complaint/center" v-if="hasPermission('complaint:submit')">
            投诉通道
          </el-menu-item>
          <el-menu-item index="/promotion/center" v-if="hasPermission('promotion:apply')">
            晋升通道
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="hr" v-if="hasPermission('hr:employee:list') || hasPermission('hr:position:list') || hasPermission('hr:employee:self')">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>人力中心</span>
          </template>
          <el-menu-item index="/hr/employee" v-if="hasPermission('hr:employee:list')">员工档案</el-menu-item>
          <el-menu-item index="/hr/position" v-if="hasPermission('hr:position:list')">职位体系</el-menu-item>
          <el-menu-item index="/hr/my-profile" v-if="hasPermission('hr:employee:self')">我的岗位</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="system" v-if="hasPermission('system:user:list')">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/system/user" v-if="hasPermission('system:user:list')">用户管理</el-menu-item>
          <el-menu-item index="/system/role" v-if="hasPermission('system:role:list')">角色管理</el-menu-item>
          <el-menu-item index="/system/permission" v-if="hasPermission('system:permission:list')">权限管理</el-menu-item>
          <el-menu-item index="/system/dept" v-if="hasPermission('system:dept:list')">部门管理</el-menu-item>
          <el-menu-item index="/system/assistant" v-if="hasPermission('system:assistant:view')">AI 助手</el-menu-item>
          <el-menu-item index="/system/log" v-if="hasPermission('system:log:list')">操作日志</el-menu-item>
        </el-sub-menu>
        </el-menu>
        <div class="mobile-entry" @click="openMobileApp">
          <el-icon class="mobile-icon"><Cellphone /></el-icon>
          <div class="mobile-text" v-if="!isCollapse">
            <div class="title">移动端入口</div>
            <div class="desc">掌上资产管理</div>
          </div>
        </div>
      </div>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="toggleCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              <span>{{ userInfo?.realName || userInfo?.username }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主要内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <el-dialog
    v-model="logoutConfirmVisible"
    class="logout-dialog"
    width="360px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    align-center
  >
    <div class="logout-dialog-icon">
      <el-icon><WarningFilled /></el-icon>
    </div>
    <div class="logout-dialog-title">提示</div>
    <div class="logout-dialog-text">确定要退出登录吗？</div>
    <template #footer>
      <div class="logout-footer">
        <el-button @click="logoutConfirmVisible = false">取消</el-button>
        <el-button type="primary" :loading="logoutLoading" @click="handleLogoutConfirm">
          确定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { computed } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { WarningFilled, Cellphone } from '@element-plus/icons-vue'
import authApi from '@/api/auth'
import { hasPermission, hasGradeAtLeast } from '@/utils/auth'

export default {
  name: 'Layout',
  components: {
    WarningFilled,
    Cellphone
  },
  setup() {
    const store = useStore()
    const route = useRoute()
    const router = useRouter()
    
    return {
      store,
      route,
      router
    }
  },
  data() {
    return {
      isCollapse: false,
      logoutConfirmVisible: false,
      logoutLoading: false
    }
  },
  computed: {
    userInfo() {
      return this.store.getters.userInfo
    },
    activeMenu() {
      return this.$route.path
    }
  },
  methods: {
    toggleCollapse() {
      this.isCollapse = !this.isCollapse
    },
    hasPermission(permission) {
      return hasPermission(permission)
    },
    gradeAtLeast(grade) {
      return hasGradeAtLeast(grade)
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.logoutConfirmVisible = true
      } else if (command === 'profile') {
        // 跳转到个人中心
        this.$router.push('/profile')
      }
    },
    async handleLogoutConfirm() {
      if (this.logoutLoading) return
      this.logoutLoading = true
      try {
        await authApi.logout()
        this.store.dispatch('logout')
        ElMessage.success('退出登录成功')
        this.$router.push('/login')
      } catch (error) {
        console.error('退出登录失败:', error)
      } finally {
        this.logoutLoading = false
        this.logoutConfirmVisible = false
      }
    },
    openMobileApp() {
      const base = window.location.origin || ''
      window.open(`${base}/app/index.html`, '_blank', 'noopener')
    }
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background: linear-gradient(180deg, #0f1f3a 0%, #11294f 45%, #0f1f3a 100%);
  transition: width 0.3s;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding-bottom: 12px;
}

.sidebar-menu {
  border: none;
  background-color: transparent;
  flex: 1;
  overflow-y: auto;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.85);
  transition: all 0.3s;
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(24, 144, 255, 0.25);
  color: #ffffff;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #1890ff 0%, #1677ff 100%);
  color: #ffffff;
  border-radius: 4px;
  margin: 4px 8px;
}

.sidebar-menu :deep(.el-sub-menu.is-opened .el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.92);
  background-color: rgba(24, 144, 255, 0.18);
  border-radius: 4px;
  margin: 0 8px;
  margin-bottom: 4px;
}

.sidebar-menu :deep(.el-sub-menu .el-menu) {
  background: rgba(12, 30, 58, 0.88);
  border: none;
  padding: 4px 0 8px 0;
}

.sidebar-menu :deep(.el-sub-menu .el-menu .el-menu-item) {
  color: rgba(255, 255, 255, 0.82);
}

.sidebar-menu :deep(.el-sub-menu .el-menu .el-menu-item:hover) {
  background-color: rgba(24, 144, 255, 0.22);
  color: #ffffff;
}

.sidebar-menu :deep(.el-menu--popup) {
  background: rgba(17, 41, 79, 0.95);
  border: 1px solid rgba(24, 144, 255, 0.35);
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.03);
}

.sidebar-menu :deep(.el-menu--popup .el-menu-item) {
  color: rgba(255, 255, 255, 0.85);
  background-color: transparent;
}

.sidebar-menu :deep(.el-menu--popup .el-menu-item:hover) {
  background-color: rgba(24, 144, 255, 0.25);
  color: #ffffff;
}

.mobile-entry {
  margin: 12px 10px 0;
  padding: 10px 12px;
  border-radius: 12px;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.18), rgba(59, 130, 246, 0.24));
  border: 1px solid rgba(96, 165, 250, 0.35);
  display: flex;
  align-items: center;
  gap: 10px;
  color: rgba(255, 255, 255, 0.95);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.mobile-entry:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.25);
}

.mobile-entry:active {
  transform: translateY(0);
}

.mobile-icon {
  font-size: 20px;
}

.mobile-text .title {
  font-size: 14px;
  font-weight: 600;
}

.mobile-text .desc {
  font-size: 12px;
  opacity: 0.8;
}

.sidebar.is-collapse .mobile-entry {
  justify-content: center;
  padding: 10px;
}

.sidebar.is-collapse .mobile-text {
  display: none;
}


.header {
  background: linear-gradient(90deg, #ffffff 0%, #f8f9fa 100%);
  border-bottom: 1px solid #e4e7ed;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-icon {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
  transition: color 0.3s;
}

.collapse-icon:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.user-info span {
  margin: 0 8px;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
  min-height: calc(100vh - 60px);
}

.logout-dialog :deep(.el-dialog__header) {
  display: none;
}

.logout-dialog :deep(.el-dialog__body) {
  padding: 28px 28px 8px;
  text-align: center;
}

.logout-dialog-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 16px;
  border-radius: 50%;
  background: rgba(251, 191, 36, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #f59e0b;
  font-size: 28px;
}

.logout-dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
  margin-bottom: 8px;
}

.logout-dialog-text {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.6;
}

.logout-dialog :deep(.el-dialog__footer) {
  padding: 18px 20px 24px;
}

.logout-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
}
</style>

