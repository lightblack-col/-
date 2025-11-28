<template>
  <div class="page-container">
    <el-card class="table-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div>
            <div class="title">职位体系</div>
            <div class="subtitle">Position & Grade Framework</div>
          </div>
          <el-button type="primary" @click="handleAdd" v-if="hasPermission('hr:position:edit')">
            <el-icon><Plus /></el-icon>
            新增职位
          </el-button>
        </div>
      </template>

      <el-table :data="positions" border :loading="loading">
        <el-table-column prop="gradeCode" label="等级" width="100">
          <template #default="{ row }">
            <el-tag type="warning" effect="dark">{{ row.gradeCode }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="positionName" label="职位名称" min-width="160" />
        <el-table-column prop="gradeOrder" label="排序" width="80" />
        <el-table-column prop="description" label="职位描述" min-width="220" show-overflow-tooltip />
        <el-table-column prop="responsibility" label="岗位职责" min-width="280" show-overflow-tooltip />
        <el-table-column prop="defaultRouter" label="默认首页" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)" v-if="hasPermission('hr:position:edit')">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)" v-if="hasPermission('hr:position:edit')">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialog.visible" :title="dialog.title" width="600px" @close="handleDialogClose">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="职位名称" prop="positionName">
          <el-input v-model="formData.positionName" />
        </el-form-item>
        <el-form-item label="等级编码" prop="gradeCode">
          <el-select v-model="formData.gradeCode" placeholder="请选择等级" style="width: 100%">
            <el-option
              v-for="item in gradeOptions"
              :key="item.value"
              :label="`${item.value} · ${item.label}`"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序号" prop="gradeOrder">
          <el-input-number v-model="formData.gradeOrder" :min="1" :max="99" style="width: 100%" />
        </el-form-item>
        <el-form-item label="职位描述">
          <el-input v-model="formData.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="岗位职责">
          <el-input v-model="formData.responsibility" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="默认首页">
          <el-input v-model="formData.defaultRouter" placeholder="例如 /dashboard /hr/my-profile" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import positionApi from '@/api/hrPosition'
import { hasPermission } from '@/utils/auth'

const loading = ref(false)
const positions = ref([])

const gradeOptions = [
  { value: 'A1', label: '学徒' },
  { value: 'A2', label: '助理' },
  { value: 'A3', label: '技术工' },
  { value: 'A4', label: '高级工程师' },
  { value: 'A5', label: '部门经理' },
  { value: 'A6', label: '事业部总监' },
  { value: 'A7', label: '副总裁' },
  { value: 'A8', label: '总裁' },
  { value: 'A9', label: '董事长' }
]

const dialog = reactive({
  visible: false,
  title: '新增职位',
  submitting: false
})

const formRef = ref(null)
const formData = reactive({
  id: null,
  positionName: '',
  gradeCode: '',
  gradeOrder: 1,
  description: '',
  responsibility: '',
  defaultRouter: '',
  featureFlags: ''
})

const formRules = {
  positionName: [{ required: true, message: '请输入职位名称', trigger: 'blur' }],
  gradeCode: [{ required: true, message: '请选择等级编码', trigger: 'change' }],
  gradeOrder: [{ required: true, message: '请输入排序号', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await positionApi.getList()
    if (res.code === 200) {
      positions.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  Object.assign(formData, {
    id: null,
    positionName: '',
    gradeCode: '',
    gradeOrder: 1,
    description: '',
    responsibility: '',
    defaultRouter: '',
    featureFlags: ''
  })
}

const handleAdd = () => {
  dialog.title = '新增职位'
  resetForm()
  dialog.visible = true
}

const handleEdit = row => {
  dialog.title = '编辑职位'
  Object.assign(formData, {
    id: row.id,
    positionName: row.positionName,
    gradeCode: row.gradeCode,
    gradeOrder: row.gradeOrder,
    description: row.description,
    responsibility: row.responsibility,
    defaultRouter: row.defaultRouter,
    featureFlags: row.featureFlags
  })
  dialog.visible = true
}

const handleDelete = async row => {
  try {
    await ElMessageBox.confirm(`确定删除职位【${row.positionName}】吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await positionApi.delete(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    dialog.submitting = true
    try {
      const res = await positionApi.save({ ...formData })
      if (res.code === 200) {
        ElMessage.success('保存成功')
        dialog.visible = false
        loadData()
      }
    } finally {
      dialog.submitting = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.table-card {
  border-radius: 18px;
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
</style>

