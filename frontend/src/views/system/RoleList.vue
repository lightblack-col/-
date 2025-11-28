<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="角色名称">
          <el-input v-model="searchForm.roleName" placeholder="请输入角色名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 操作按钮 -->
    <div class="table-container">
      <div style="margin-bottom: 20px">
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('system:role:add')">
          <el-icon><Plus /></el-icon>
          新增角色
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
      >
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleCode" label="角色编码" />
        <el-table-column prop="description" label="角色描述" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)" v-if="hasPermission('system:role:edit')">
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row.id)" v-if="hasPermission('system:role:delete')">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.pageNum"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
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
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="formData.roleCode" />
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="3" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import roleApi from '@/api/role'
import { hasPermission } from '@/utils/auth'

export default {
  name: 'RoleList',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增角色')
    const formRef = ref(null)
    
    const searchForm = reactive({
      roleName: ''
    })

    const pagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const tableData = ref([])

    const formData = reactive({
      id: null,
      roleName: '',
      roleCode: '',
      description: '',
      status: 1
    })

    const formRules = {
      roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
      roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          ...searchForm
        }
        const res = await roleApi.getRoleList(params)
        if (res.code === 200) {
          tableData.value = res.data.list
          pagination.total = res.data.total
        }
      } catch (error) {
        console.error('加载数据失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 查询
    const handleSearch = () => {
      pagination.pageNum = 1
      loadData()
    }

    // 重置
    const handleReset = () => {
      searchForm.roleName = ''
      handleSearch()
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '新增角色'
      Object.assign(formData, {
        id: null,
        roleName: '',
        roleCode: '',
        description: '',
        status: 1
      })
      dialogVisible.value = true
    }

    // 编辑
    const handleEdit = (row) => {
      dialogTitle.value = '编辑角色'
      Object.assign(formData, { ...row })
      dialogVisible.value = true
    }

    // 删除
    const handleDelete = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该角色吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await roleApi.deleteRole(id)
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

    // 分配权限
    const handleAssignPermission = (row) => {
      // TODO: 实现分配权限功能
      ElMessage.info('分配权限功能开发中...')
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
              const res = await roleApi.updateRole(formData.id, formData)
              if (res.code === 200) {
                ElMessage.success('更新成功')
                dialogVisible.value = false
                loadData()
              }
            } else {
              // 新增
              const res = await roleApi.addRole(formData)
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

    // 分页
    const handleSizeChange = () => {
      loadData()
    }

    const handlePageChange = () => {
      loadData()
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
      searchForm,
      pagination,
      tableData,
      formData,
      formRules,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleDelete,
      handleAssignPermission,
      handleSubmit,
      handleDialogClose,
      handleSizeChange,
      handlePageChange,
      hasPermission
    }
  }
}
</script>

<style scoped>
.page-container {
  background: #f0f2f5;
  min-height: calc(100vh - 60px);
  padding: 20px;
}
</style>

