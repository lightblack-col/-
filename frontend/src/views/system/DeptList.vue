<template>
  <div class="page-container">
  <div class="table-card">
    <div class="card-header">
      <div class="header-title">
        <span class="title-text">部门结构</span>
        <span class="title-sub">Department Hierarchy</span>
      </div>
      <el-button type="primary" @click="handleAdd" v-if="hasPermission('system:dept:add')">
        <el-icon><Plus /></el-icon>
        新增部门
      </el-button>
    </div>

    <el-table
      class="dept-table"
      :data="deptTableData"
      row-key="id"
      default-expand-all
      :tree-props="{ children: 'children' }"
      border
    >
      <el-table-column prop="deptName" label="部门名称" min-width="220">
        <template #default="{ row }">
          <div class="cell-title">{{ row.deptName }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="deptCode" label="部门编码" min-width="160" />
      <el-table-column prop="leaderId" label="负责人" min-width="200">
        <template #default="{ row }">
          <div v-if="row.leaderId" class="leader-cell">
            <div class="leader-name">{{ getLeaderName(row.leaderId) }}</div>
            <div class="leader-info" v-if="getLeaderInfo(row.leaderId)">
              <span v-if="getLeaderInfo(row.leaderId).phone" class="info-item">
                <el-icon><Phone /></el-icon>
                {{ getLeaderInfo(row.leaderId).phone }}
              </span>
              <span v-if="getLeaderInfo(row.leaderId).email" class="info-item">
                <el-icon><Message /></el-icon>
                {{ getLeaderInfo(row.leaderId).email }}
              </span>
            </div>
          </div>
          <span v-else class="empty-text">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="联系电话" min-width="150">
        <template #default="{ row }">
          <span v-if="row.phone">{{ row.phone }}</span>
          <span v-else-if="row.leaderId && getLeaderInfo(row.leaderId)?.phone" class="from-leader">
            {{ getLeaderInfo(row.leaderId).phone }}
            <el-tag size="small" type="info" effect="plain" style="margin-left: 4px;">来自负责人</el-tag>
          </span>
          <span v-else class="empty-text">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.email">{{ row.email }}</span>
          <span v-else-if="row.leaderId && getLeaderInfo(row.leaderId)?.email" class="from-leader">
            {{ getLeaderInfo(row.leaderId).email }}
            <el-tag size="small" type="info" effect="plain" style="margin-left: 4px;">来自负责人</el-tag>
          </span>
          <span v-else class="empty-text">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="orderNum" label="排序号" width="100" align="center" />
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.status === 1" type="success" effect="dark" size="small">启用</el-tag>
          <el-tag v-else type="info" effect="plain" size="small">禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)" size="small" v-if="hasPermission('system:dept:edit')">
            编辑
          </el-button>
          <el-button link type="primary" @click="handleAddChild(row)" size="small" v-if="hasPermission('system:dept:add')">
            添加子部门
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)" size="small" v-if="hasPermission('system:dept:delete')">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="formData.deptName" />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="formData.deptCode" />
        </el-form-item>
        <el-form-item label="父部门" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="deptTree"
            :props="{ label: 'deptName', value: 'id' }"
            placeholder="请选择父部门（不选择则为顶级）"
            style="width: 100%"
            check-strictly
          />
        </el-form-item>
        <el-form-item label="负责人职级">
          <el-select
            v-model="leaderGrade"
            placeholder="请选择职级"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="option in gradeOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="部门负责人" prop="leaderId">
          <el-select
            v-model="formData.leaderId"
            placeholder="请先选择职级后再选择负责人"
            clearable
            style="width: 100%"
            :disabled="filteredLeaders.length === 0"
            :no-data-text="leaderGrade ? '该职级暂无可选员工' : '请先选择职级'"
          >
            <el-option
              v-for="item in filteredLeaders"
              :key="item.userId"
              :label="`${item.realName}（${item.gradeCode || '未分级'}）`"
              :value="item.userId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" />
        </el-form-item>
        <el-form-item label="排序号" prop="orderNum">
          <el-input-number v-model="formData.orderNum" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Phone, Message, Plus } from '@element-plus/icons-vue'
import deptApi from '@/api/dept'
import hrEmployeeApi from '@/api/hrEmployee'
import hrPositionApi from '@/api/hrPosition'
import { hasPermission } from '@/utils/auth'

export default {
  name: 'DeptList',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增部门')
    const formRef = ref(null)
    const deptList = ref([])
    const employeeOptions = ref([])
    const gradeOptions = ref([])
    const leaderGrade = ref(null)
    
    const treeProps = {
      children: 'children',
      label: 'deptName'
    }

    const formData = reactive({
      id: null,
      deptName: '',
      deptCode: '',
      parentId: null,
      leaderId: null,
      phone: '',
      email: '',
      orderNum: 0,
      status: 1
    })

    const formRules = {
      deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
    }

    // 转换为树形结构
    const deptTree = computed(() => deptList.value || [])

    const deptTableData = computed(() => deptTree.value)

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const res = await deptApi.getDeptTree()
        if (res.code === 200) {
          deptList.value = res.data || []
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 加载用户列表
    const loadOptions = async () => {
      try {
        const [employeeRes, positionRes] = await Promise.all([
          hrEmployeeApi.getEmployeeOptions(),
          hrPositionApi.getOptions()
        ])
        if (employeeRes.code === 200) {
          employeeOptions.value = employeeRes.data || []
        }
        if (positionRes.code === 200) {
          gradeOptions.value = (positionRes.data || []).map(item => ({
            value: item.gradeCode,
            label: `${item.gradeCode} ${item.positionName}`,
            order: item.gradeOrder
          })).sort((a, b) => (a.order || 0) - (b.order || 0))
        }
      } catch (error) {
        console.error('加载员工/职级选项失败:', error)
      }
    }

    const filteredLeaders = computed(() => {
      if (!leaderGrade.value) {
        return []
      }
      return employeeOptions.value.filter(item => item.gradeCode === leaderGrade.value)
    })

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '新增部门'
      Object.assign(formData, {
        id: null,
        deptName: '',
        deptCode: '',
        parentId: null,
        leaderId: null,
        phone: '',
        email: '',
        orderNum: 0,
        status: 1
      })
      leaderGrade.value = null
      dialogVisible.value = true
    }

    // 添加子部门
    const handleAddChild = (data) => {
      dialogTitle.value = '新增子部门'
      Object.assign(formData, {
        id: null,
        deptName: '',
        deptCode: '',
        parentId: data.id,
        leaderId: null,
        phone: '',
        email: '',
        orderNum: 0,
        status: 1
      })
      leaderGrade.value = null
      dialogVisible.value = true
    }

    // 编辑
    const handleEdit = (data) => {
      dialogTitle.value = '编辑部门'
      Object.assign(formData, { ...data })
      const leader = employeeOptions.value.find(item => item.userId === data.leaderId)
      leaderGrade.value = leader?.gradeCode || null
      dialogVisible.value = true
    }

    // 删除
    const handleDelete = async (data) => {
      try {
        await ElMessageBox.confirm('确定要删除该部门吗？删除后子部门也会被删除', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await deptApi.deleteDept(data.id)
        if (res.code === 200) {
          ElMessage.success('删除成功')
          loadData()
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
        }
      }
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            if (formData.id) {
              // 更新
              const res = await deptApi.updateDept(formData.id, formData)
              if (res.code === 200) {
                ElMessage.success('更新成功')
                dialogVisible.value = false
                loadData()
              }
            } else {
              // 新增
              const res = await deptApi.addDept(formData)
              if (res.code === 200) {
                ElMessage.success('新增成功')
                dialogVisible.value = false
                loadData()
              }
            }
          } catch (error) {
            console.error('提交失败:', error)
          } finally {
            submitting.value = false
          }
        }
      })
    }

    // 对话框关闭
    const handleDialogClose = () => {
      formRef.value?.resetFields()
      leaderGrade.value = null
    }

    // 获取负责人名称
    const getLeaderName = (leaderId) => {
      const option = employeeOptions.value.find(item => item.userId === leaderId)
      return option ? `${option.realName}（${option.gradeCode || '未知级别'}）` : `用户ID: ${leaderId}`
    }

    // 获取负责人详细信息
    const getLeaderInfo = (leaderId) => {
      if (!leaderId) return null
      const option = employeeOptions.value.find(item => item.userId === leaderId)
      if (!option) return null
      
      return {
        realName: option.realName,
        gradeCode: option.gradeCode,
        phone: option.phone || null,
        email: option.email || null
      }
    }

    watch(leaderGrade, (newVal, oldVal) => {
      if (oldVal !== undefined && oldVal !== null && newVal !== oldVal) {
        formData.leaderId = null
      }
    })

    watch(employeeOptions, (newList) => {
      if (formData.leaderId && !leaderGrade.value) {
        const leader = newList.find(item => item.userId === formData.leaderId)
        if (leader) {
          leaderGrade.value = leader.gradeCode || null
        }
      }
    })

    onMounted(() => {
      loadData()
      loadOptions()
    })

    return {
      loading,
      submitting,
      dialogVisible,
      dialogTitle,
      formRef,
      deptList,
      deptTree,
      deptTableData,
      employeeOptions,
      gradeOptions,
      leaderGrade,
      filteredLeaders,
      treeProps,
      formData,
      formRules,
      handleAdd,
      handleAddChild,
      handleEdit,
      handleDelete,
      handleSubmit,
      handleDialogClose,
      getLeaderName,
      getLeaderInfo,
      hasPermission,
      Phone,
      Message,
      Plus
    }
  }
}
</script>

<style scoped>
.page-container {
  background: transparent;
  padding: 0;
}

.table-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8fbff 100%);
  padding: 24px;
  border-radius: 18px;
  box-shadow: 0 18px 32px rgba(32, 99, 223, 0.14);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.header-title {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.title-text {
  font-size: 18px;
  font-weight: 600;
  color: #1f2d3d;
}

.title-sub {
  font-size: 12px;
  color: #8d97a6;
  letter-spacing: 1px;
  text-transform: uppercase;
}

.dept-table {
  margin-top: 10px;
  border-radius: 12px;
  overflow: hidden;
}

.dept-table :deep(.el-table__header-wrapper th) {
  background: #f4f7fb;
  color: #4f5b70;
  font-weight: 600;
}

.dept-table :deep(.el-table__body-wrapper tr) {
  transition: background 0.2s ease;
}

.dept-table :deep(.el-table__body-wrapper tr:hover) {
  background: rgba(64, 158, 255, 0.08);
}

.dept-table :deep(.el-table__row--level-1 td) {
  background: rgba(64, 158, 255, 0.04);
}

.dept-table :deep(.el-table__row--level-2 td) {
  background: rgba(64, 158, 255, 0.02);
}

.dept-table :deep(.el-table__indent) {
  width: 16px;
}

.dept-table :deep(.el-table__expand-icon) {
  color: #58a6ff;
}

.cell-title {
  font-weight: 600;
  color: #1f2d3d;
}

.dept-table :deep(.el-tag) {
  border-radius: 10px;
  padding: 0 10px;
}

.dept-table :deep(.el-button) {
  font-weight: 500;
}

/* 负责人信息样式 */
.leader-cell {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.leader-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
}

.leader-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 12px;
  color: #6b7280;
}

.info-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.info-item .el-icon {
  font-size: 12px;
  color: #9ca3af;
}

.empty-text {
  color: #9ca3af;
}

.from-leader {
  color: #6b7280;
  font-style: italic;
}
</style>


