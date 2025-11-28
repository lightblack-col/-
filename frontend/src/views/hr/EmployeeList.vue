<template>
  <div class="page-container">
    <el-card class="table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div>
            <div class="title">员工档案</div>
            <div class="subtitle">Human Resource Profiles</div>
          </div>
          <el-button type="primary" @click="handleAdd" v-if="hasPermission('hr:employee:edit')">
            <el-icon><Plus /></el-icon>
            新增员工
          </el-button>
        </div>
      </template>

      <el-table :data="employees" border :loading="loading" row-key="employeeId">
        <el-table-column prop="realName" label="姓名" min-width="140">
          <template #default="{ row }">
            <div class="name-cell">
              <span class="name">{{ row.realName || row.username }}</span>
              <span class="username">@{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属部门" min-width="160" />
        <el-table-column prop="positionName" label="职位" min-width="180">
          <template #default="{ row }">
            <div class="position-cell">
              <el-tag size="small" type="info">{{ row.gradeCode }}</el-tag>
              <span>{{ row.positionName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="directLeaderName" label="直属上级" min-width="150">
          <template #default="{ row }">
            {{ row.directLeaderName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="entryDate" label="入职日期" min-width="140">
          <template #default="{ row }">
            {{ row.entryDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="employmentStatus" label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.employmentStatus === 1" type="success" effect="light">在职</el-tag>
            <el-tag v-else type="info" effect="plain">离职</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="月薪(¥)" min-width="140">
          <template #default="{ row }">
            <span v-if="row.salaryVisible && row.monthlySalary">
              ¥{{ Number(row.monthlySalary).toLocaleString() }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)" v-if="hasPermission('hr:employee:edit')">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)" v-if="hasPermission('hr:employee:edit')">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialog.visible"
      :title="dialog.title"
      width="720px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="110px"
        class="form-body"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="关联账户" prop="userId">
              <el-select
                v-model="formData.userId"
                placeholder="请选择用户"
                filterable
                :disabled="!!formData.id"
                style="width: 100%"
              >
                <el-option
                  v-for="item in userOptions"
                  :key="item.id"
                  :label="`${item.realName}（${item.username}）`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-tree-select
                v-model="formData.deptId"
                :data="deptOptions"
                :props="{ label: 'deptName', value: 'id', children: 'children' }"
                check-strictly
                placeholder="请选择部门"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="职位" prop="positionId">
              <el-select v-model="formData.positionId" placeholder="请选择职位" style="width: 100%">
                <el-option
                  v-for="item in positions"
                  :key="item.id"
                  :label="`${item.gradeCode} · ${item.positionName}`"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职级">
              <el-tag type="warning" effect="dark">{{ formData.gradeCode || '-' }}</el-tag>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="直属上级">
              <el-select
                v-model="formData.directLeaderId"
                placeholder="请选择直属上级"
                filterable
                clearable
                style="width: 100%"
              >
                <el-option
                  v-for="item in leaderOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期">
              <el-date-picker
                v-model="formData.entryDate"
                type="date"
                placeholder="请选择日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="在职状态">
              <el-radio-group v-model="formData.employmentStatus">
                <el-radio :value="1">在职</el-radio>
                <el-radio :value="0">离职</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="月薪(¥)">
              <el-input-number v-model="formData.monthlySalary" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="可填写职责或其他说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="dialog.submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import deptApi from '@/api/dept'
import userApi from '@/api/user'
import employeeApi from '@/api/hrEmployee'
import positionApi from '@/api/hrPosition'
import { hasPermission } from '@/utils/auth'

const loading = ref(false)
const employees = ref([])
const positions = ref([])
const departments = ref([])
const users = ref([])

const canEdit = computed(() => hasPermission('hr:employee:edit'))
const canLoadDepartments = computed(() => hasPermission('system:dept:list') || canEdit.value)
const canLoadUsers = computed(() => hasPermission('system:user:list') || canEdit.value)
const canLoadPositions = computed(() => hasPermission('hr:position:list') || canEdit.value)
const positionsLoaded = ref(false)

const dialog = reactive({
  visible: false,
  title: '新增员工',
  submitting: false
})

const formRef = ref(null)
const formData = reactive({
  id: null,
  userId: null,
  deptId: null,
  positionId: null,
  gradeCode: '',
  directLeaderId: null,
  entryDate: '',
  employmentStatus: 1,
  monthlySalary: null,
  currency: 'CNY',
  remark: ''
})

const formRules = {
  userId: [{ required: true, message: '请选择关联账户', trigger: 'change' }],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  positionId: [{ required: true, message: '请选择职位', trigger: 'change' }]
}

watch(
  () => formData.positionId,
  value => {
    const position = positions.value.find(item => item.id === value)
    if (position) {
      formData.gradeCode = position.gradeCode
    }
  }
)

const deptOptions = computed(() => departments.value)

const userOptions = computed(() => users.value || [])

const leaderOptions = computed(() =>
  employees.value.map(item => ({
    label: item.realName || item.username,
    value: item.employeeId
  }))
)

const loadEmployees = async () => {
  loading.value = true
  try {
    const res = await employeeApi.getEmployeeList()
    if (res.code === 200) {
      employees.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

const loadPositions = async () => {
  if (!canLoadPositions.value) return
  const res = await positionApi.getList()
  if (res.code === 200) {
    positions.value = res.data || []
    positionsLoaded.value = true
  }
}

const loadDepartments = async () => {
  if (!canLoadDepartments.value) return
  const res = await deptApi.getDeptTree()
  if (res.code === 200) {
    departments.value = res.data || []
  }
}

const loadUsers = async () => {
  if (!canLoadUsers.value) return
  const res = await userApi.getUserList({ pageNum: 1, pageSize: 1000 })
  if (res.code === 200) {
    users.value = res.data.list || []
  }
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    userId: null,
    deptId: null,
    positionId: null,
    gradeCode: '',
    directLeaderId: null,
    entryDate: '',
    employmentStatus: 1,
    monthlySalary: null,
    currency: 'CNY',
    remark: ''
  })
}

const handleAdd = () => {
  if (!canEdit.value) return
  dialog.title = '新增员工'
  resetForm()
  dialog.visible = true
  if (!positionsLoaded.value) {
    loadPositions()
  }
  if (canLoadUsers.value && !users.value.length) {
    loadUsers()
  }
  if (canLoadDepartments.value && !departments.value.length) {
    loadDepartments()
  }
}

const handleEdit = row => {
  if (!canEdit.value) return
  dialog.title = '编辑员工'
  Object.assign(formData, {
    id: row.employeeId,
    userId: row.userId,
    deptId: row.deptId,
    positionId: row.positionId,
    gradeCode: row.gradeCode,
    directLeaderId: row.directLeaderId,
    entryDate: row.entryDate,
    employmentStatus: row.employmentStatus,
    monthlySalary: row.monthlySalary,
    currency: row.currency || 'CNY',
    remark: row.remark
  })
  dialog.visible = true
  if (!positionsLoaded.value) {
    loadPositions()
  }
}

const handleDelete = async row => {
  try {
    await ElMessageBox.confirm(`确定要删除【${row.realName || row.username}】的档案吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await employeeApi.deleteEmployee(row.employeeId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadEmployees()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetForm()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    dialog.submitting = true
    try {
      const payload = { ...formData }
      const res = await employeeApi.saveEmployee(payload)
      if (res.code === 200) {
        ElMessage.success('保存成功')
        dialog.visible = false
        loadEmployees()
      }
    } finally {
      dialog.submitting = false
    }
  })
}

onMounted(() => {
  loadEmployees()
  if (canLoadPositions.value) {
    loadPositions()
  }
  if (canLoadDepartments.value) {
    loadDepartments()
  }
  if (canLoadUsers.value) {
    loadUsers()
  }
})
</script>

<style scoped>
.table-card {
  border-radius: 18px;
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
}

.subtitle {
  font-size: 12px;
  color: #8d97a6;
  margin-top: 2px;
}

.name-cell {
  display: flex;
  flex-direction: column;
  line-height: 1.3;
}

.name {
  font-weight: 600;
  color: #1f2d3d;
}

.username {
  font-size: 12px;
  color: #909399;
}

.position-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.form-body {
  padding-top: 12px;
}
</style>

