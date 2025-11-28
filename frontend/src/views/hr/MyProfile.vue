<template>
  <div class="page-container my-profile">
    <el-card class="info-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div>
            <div class="title">我的岗位</div>
            <div class="subtitle">Personal Position Profile</div>
          </div>
          <el-tag v-if="profile.gradeCode" type="warning" effect="dark">{{ profile.gradeCode }}</el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="姓名">
          {{ profile.realName || profile.username || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="所属部门">
          {{ profile.deptName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="职位名称">
          {{ profile.positionName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="直属上级">
          {{ profile.directLeaderName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="入职日期">
          {{ profile.entryDate || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="在职状态">
          <el-tag v-if="profile.employmentStatus === 1" type="success" effect="light">在职</el-tag>
          <el-tag v-else type="info" effect="plain">离职</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <div class="salary-card">
        <div class="salary-title">薪资信息</div>
        <div class="salary-amount">
          <span class="currency">¥</span>
          <span>{{ profile.monthlySalary ? Number(profile.monthlySalary).toLocaleString() : '--' }}</span>
          <span class="suffix">/月</span>
        </div>
        <div class="salary-desc">仅本人可见，包含基本月薪，不含绩效及奖金。</div>
      </div>

      <div v-if="profile.remark" class="remark-card">
        <div class="remark-title">岗位说明</div>
        <div class="remark-content">{{ profile.remark }}</div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import employeeApi from '@/api/hrEmployee'

const loading = ref(false)
const profile = ref({})

const loadProfile = async () => {
  loading.value = true
  try {
    const res = await employeeApi.getMyProfile()
    if (res.code === 200) {
      profile.value = res.data || {}
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.my-profile {
  display: flex;
  justify-content: center;
}

.info-card {
  width: 960px;
  border-radius: 20px;
  padding: 6px 6px 28px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: #1f2d3d;
}

.subtitle {
  font-size: 12px;
  color: #8d97a6;
  margin-top: 2px;
}

.salary-card {
  margin-top: 24px;
  padding: 24px;
  border-radius: 16px;
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
  color: #fff;
}

.salary-title {
  font-size: 14px;
  opacity: 0.8;
  margin-bottom: 8px;
}

.salary-amount {
  display: flex;
  align-items: baseline;
  gap: 6px;
  font-weight: 700;
}

.salary-amount span {
  line-height: 1;
}

.salary-amount .currency {
  font-size: 20px;
}

.salary-amount span:nth-child(2) {
  font-size: 40px;
}

.salary-amount .suffix {
  font-size: 16px;
  opacity: 0.8;
}

.salary-desc {
  margin-top: 12px;
  font-size: 12px;
  opacity: 0.8;
}

.remark-card {
  margin-top: 24px;
  padding: 18px;
  border-radius: 12px;
  background: #f5f7fa;
}

.remark-title {
  font-weight: 600;
  margin-bottom: 6px;
  color: #374151;
}

.remark-content {
  color: #4b5563;
  line-height: 1.6;
}
</style>

