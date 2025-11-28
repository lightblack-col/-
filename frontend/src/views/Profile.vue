<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :xs="24" :md="10">
        <el-card class="profile-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>基础信息</span>
            </div>
          </template>
          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="90px"
            class="profile-form"
          >
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleProfileSubmit">
                保存修改
              </el-button>
              <el-button @click="resetProfile">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :xs="24" :md="14">
        <el-card class="password-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>安全设置</span>
            </div>
          </template>
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="110px"
            class="password-form"
          >
            <el-form-item label="当前密码" prop="currentPassword">
              <el-input
                v-model="passwordForm.currentPassword"
                type="password"
                show-password
                placeholder="请输入当前密码"
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                show-password
                placeholder="请输入新密码"
              />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                show-password
                placeholder="请再次输入新密码"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handlePasswordSubmit">
                更新密码
              </el-button>
              <el-button @click="resetPassword">重置</el-button>
            </el-form-item>
          </el-form>
          <div class="password-tip">
            <el-alert
              title="建议定期修改密码，并使用不少于 6 位的复杂组合（数字、字母、符号）。"
              type="info"
              :closable="false"
              show-icon
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import authApi from '@/api/auth'

const store = useStore()

const profileFormRef = ref(null)
const passwordFormRef = ref(null)

const profileForm = reactive({
  id: null,
  username: '',
  realName: '',
  email: '',
  phone: ''
})

const profileRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }],
  phone: [
    {
      validator: (_, value, callback) => {
        if (!value) {
          callback()
        } else if (!/^1[3-9]\d{9}$/.test(value)) {
          callback(new Error('手机号格式不正确'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules = {
  currentPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 32, message: '长度在 6 到 32 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const profileLoading = ref(false)
const passwordLoading = ref(false)

const originalProfile = reactive({
  realName: '',
  email: '',
  phone: ''
})

const loadProfile = async () => {
  profileLoading.value = true
  try {
    const { data } = await authApi.getInfo()
    if (data) {
      profileForm.id = data.id
      profileForm.username = data.username
      profileForm.realName = data.realName || ''
      profileForm.email = data.email || ''
      profileForm.phone = data.phone || ''

      originalProfile.realName = profileForm.realName
      originalProfile.email = profileForm.email
      originalProfile.phone = profileForm.phone
    }
  } finally {
    profileLoading.value = false
  }
}

const handleProfileSubmit = () => {
  profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    profileLoading.value = true
    try {
      const payload = {
        realName: profileForm.realName,
        email: profileForm.email,
        phone: profileForm.phone
      }
      const { data } = await authApi.updateProfile(payload)
      ElMessage.success('个人资料已更新')
      originalProfile.realName = data.realName || ''
      originalProfile.email = data.email || ''
      originalProfile.phone = data.phone || ''

      const currentUser = store.getters.userInfo || {}
      store.commit('SET_USER_INFO', {
        ...currentUser,
        realName: data.realName,
        email: data.email,
        phone: data.phone
      })
    } finally {
      profileLoading.value = false
    }
  })
}

const resetProfile = () => {
  profileForm.realName = originalProfile.realName
  profileForm.email = originalProfile.email
  profileForm.phone = originalProfile.phone
}

const handlePasswordSubmit = () => {
  passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    passwordLoading.value = true
    try {
      await authApi.changePassword({ ...passwordForm })
      ElMessage.success('密码更新成功')
      resetPassword()
    } finally {
      passwordLoading.value = false
    }
  })
}

const resetPassword = () => {
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.clearValidate()
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.page-container {
  padding: 24px;
}

.profile-card,
.password-card {
  border-radius: 18px;
  box-shadow: 0 16px 30px rgba(15, 31, 58, 0.15);
  border: none;
}

.card-header {
  font-weight: 600;
  font-size: 16px;
  color: #0f1f3a;
}

.profile-form,
.password-form {
  padding-top: 12px;
}

.password-tip {
  margin-top: 24px;
}

@media screen and (max-width: 768px) {
  .page-container {
    padding: 16px;
  }

  .profile-card,
  .password-card {
    margin-bottom: 16px;
  }
}
</style>

