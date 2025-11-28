<template>
  <div class="page-container">
  <div class="table-card">
    <div class="card-header">
      <div class="header-title">
        <span class="title-text">权限列表</span>
        <span class="title-sub">Permission Table</span>
      </div>
      <el-button type="primary" @click="handleAdd" v-if="hasPermission('system:permission:add')">
        <el-icon><Plus /></el-icon>
        新增权限
      </el-button>
    </div>

    <el-table
      class="permission-table"
      :data="permissionTableData"
      row-key="id"
      default-expand-all
      :tree-props="{ children: 'children' }"
      border
    >
      <el-table-column prop="permissionName" label="权限名称" min-width="220">
        <template #default="{ row }">
          <div class="cell-title">{{ row.permissionName }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="permissionCode" label="权限编码" min-width="160" />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="row.type === 1 ? 'primary' : 'success'" effect="dark" size="small">
            {{ row.type === 1 ? '菜单' : '按钮' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路由路径" min-width="180" show-overflow-tooltip />
      <el-table-column prop="apiPath" label="API路径" min-width="200" show-overflow-tooltip />
      <el-table-column prop="method" label="方法" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.method" effect="plain" size="small">{{ row.method }}</el-tag>
          <span v-else>-</span>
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
          <el-button link type="primary" @click="handleEdit(row)" size="small" v-if="hasPermission('system:permission:edit')">
            编辑
          </el-button>
          <el-button link type="primary" @click="handleAddChild(row)" size="small" v-if="hasPermission('system:permission:add')">
            添加子项
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)" size="small" v-if="hasPermission('system:permission:delete')">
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
        <el-form-item label="权限名称" prop="permissionName">
          <el-input v-model="formData.permissionName" />
        </el-form-item>
        <el-form-item label="权限编码" prop="permissionCode">
          <el-input v-model="formData.permissionCode" />
        </el-form-item>
        <el-form-item label="父权限" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="permissionTree"
            :props="{ label: 'permissionName', value: 'id' }"
            placeholder="请选择父权限（不选择则为顶级）"
            style="width: 100%"
            check-strictly
          />
        </el-form-item>
        <el-form-item label="权限类型" prop="type">
          <el-radio-group v-model="formData.type">
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮/接口</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="formData.type === 1">
          <el-input v-model="formData.path" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="formData.type === 1">
          <el-input v-model="formData.component" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="formData.type === 1">
          <el-input v-model="formData.icon" />
        </el-form-item>
        <el-form-item label="API路径" prop="apiPath" v-if="formData.type === 2">
          <el-input v-model="formData.apiPath" />
        </el-form-item>
        <el-form-item label="HTTP方法" prop="method" v-if="formData.type === 2">
          <el-select v-model="formData.method" placeholder="请选择" style="width: 100%">
            <el-option label="GET" value="GET" />
            <el-option label="POST" value="POST" />
            <el-option label="PUT" value="PUT" />
            <el-option label="DELETE" value="DELETE" />
          </el-select>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import permissionApi from '@/api/permission'
import { hasPermission } from '@/utils/auth'

export default {
  name: 'PermissionList',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增权限')
    const formRef = ref(null)
    const permissionList = ref([])
    
    const treeProps = {
      children: 'children',
      label: 'permissionName'
    }

    const formData = reactive({
      id: null,
      permissionName: '',
      permissionCode: '',
      parentId: null,
      type: 1,
      path: '',
      component: '',
      icon: '',
      apiPath: '',
      method: '',
      orderNum: 0,
      status: 1
    })

    const formRules = {
      permissionName: [{ required: true, message: '请输入权限名称', trigger: 'blur' }],
      permissionCode: [{ required: true, message: '请输入权限编码', trigger: 'blur' }],
      type: [{ required: true, message: '请选择权限类型', trigger: 'change' }]
    }

    // 转换为树形结构
    const permissionTree = computed(() => {
      const buildTree = (list, parentId = 0) => {
        return list
          .filter(item => item.parentId === parentId)
          .map(item => ({
            ...item,
            children: buildTree(list, item.id)
          }))
      }
      return buildTree(permissionList.value)
    })

    const permissionTableData = computed(() => permissionTree.value)

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const res = await permissionApi.getPermissionTree()
        if (res.code === 200) {
          permissionList.value = res.data || []
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '新增权限'
      Object.assign(formData, {
        id: null,
        permissionName: '',
        permissionCode: '',
        parentId: null,
        type: 1,
        path: '',
        component: '',
        icon: '',
        apiPath: '',
        method: '',
        orderNum: 0,
        status: 1
      })
      dialogVisible.value = true
    }

    // 添加子项
    const handleAddChild = (data) => {
      dialogTitle.value = '新增子权限'
      Object.assign(formData, {
        id: null,
        permissionName: '',
        permissionCode: '',
        parentId: data.id,
        type: data.type === 1 ? 2 : 2,
        path: '',
        component: '',
        icon: '',
        apiPath: '',
        method: '',
        orderNum: 0,
        status: 1
      })
      dialogVisible.value = true
    }

    // 编辑
    const handleEdit = (data) => {
      dialogTitle.value = '编辑权限'
      Object.assign(formData, { ...data })
      dialogVisible.value = true
    }

    // 删除
    const handleDelete = async (data) => {
      try {
        await ElMessageBox.confirm('确定要删除该权限吗？删除后子权限也会被删除', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await permissionApi.deletePermission(data.id)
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
              const res = await permissionApi.updatePermission(formData.id, formData)
              if (res.code === 200) {
                ElMessage.success('更新成功')
                dialogVisible.value = false
                loadData()
              }
            } else {
              // 新增
              const res = await permissionApi.addPermission(formData)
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
    }

    onMounted(() => {
      loadData()
    })

    return {
      loading,
      submitting,
      dialogVisible,
      dialogTitle,
      formRef,
      permissionList,
      permissionTree,
      permissionTableData,
      treeProps,
      formData,
      formRules,
      handleAdd,
      handleAddChild,
      handleEdit,
      handleDelete,
      handleSubmit,
      handleDialogClose,
      hasPermission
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

.permission-table {
  margin-top: 10px;
  border-radius: 12px;
  overflow: hidden;
}

.permission-table :deep(.el-table__header-wrapper th) {
  background: #f4f7fb;
  color: #4f5b70;
  font-weight: 600;
}

.permission-table :deep(.el-table__body-wrapper tr) {
  transition: background 0.2s ease;
}

.permission-table :deep(.el-table__body-wrapper tr:hover) {
  background: rgba(64, 158, 255, 0.08);
}

.cell-title {
  font-weight: 600;
  color: #1f2d3d;
}
</style>

