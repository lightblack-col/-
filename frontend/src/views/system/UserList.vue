<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="searchForm.realName" placeholder="请输入真实姓名" clearable />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable>
            <el-option
              v-for="item in deptOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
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
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('system:user:add')">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>
        <el-button type="success" @click="handleImport" v-if="hasPermission('system:user:import')">
          <el-icon><Upload /></el-icon>
          批量导入
        </el-button>
        <el-button type="warning" @click="handleExport" v-if="hasPermission('system:user:export')">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        border
        style="width: 100%"
      >
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="gradeCode" label="职级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.gradeCode" type="info" size="small">
              {{ row.gradeCode }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="deptId" label="部门" width="150">
          <template #default="{ row }">
            <span v-if="row.deptId">
              {{ getDeptName(row.deptId) || '-' }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="phone" label="手机号" width="120" />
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
            <el-button link type="primary" @click="handleEdit(row)" v-if="hasPermission('system:user:edit')">
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row.id)" v-if="hasPermission('system:user:delete')">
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
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" :disabled="!!formData.id" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="formData.realName" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!formData.id">
          <el-input v-model="formData.password" type="password" />
        </el-form-item>
        <el-form-item label="所属部门" prop="deptId">
          <el-select v-model="formData.deptId" placeholder="请选择部门" style="width: 100%">
            <el-option
              v-for="item in deptOptions"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="职级" prop="gradeCode">
          <el-select v-model="formData.gradeCode" placeholder="请选择职级（不能大于A7）" style="width: 100%">
            <el-option
              v-for="item in gradeOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="角色" prop="roleIds" v-if="!formData.id">
          <el-select 
            v-model="formData.roleIds" 
            placeholder="请选择角色" 
            multiple
            style="width: 100%"
          >
            <el-option
              v-for="item in roleOptions"
              :key="item.id"
              :label="item.roleName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="formData.phone" />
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
import userApi from '@/api/user'
import roleApi from '@/api/role'
import positionApi from '@/api/hrPosition'
import { hasPermission } from '@/utils/auth'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'UserList',
  setup() {
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增用户')
    const formRef = ref(null)
    const {
      loadBasicData,
      deptList,
      deptMap,
      getDeptName
    } = useBasicData()
    const deptOptions = computed(() => deptList.value || [])
    const gradeOptions = ref([])
    const roleOptions = ref([])
    
    const searchForm = reactive({
      username: '',
      realName: '',
      deptId: null
    })

    const pagination = reactive({
      pageNum: 1,
      pageSize: 10,
      total: 0
    })

    const tableData = ref([])

    const formData = reactive({
      id: null,
      username: '',
      realName: '',
      password: '',
      deptId: null,
      gradeCode: null,
      roleIds: [],
      email: '',
      phone: '',
      status: 1
    })

    const formRules = {
      username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
      realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
      password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
      deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
      gradeCode: [{ required: true, message: '请选择职级', trigger: 'change' }],
      roleIds: [{ required: true, message: '请至少选择一个角色', trigger: 'change' }]
    }

    // 加载数据
    const loadData = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.pageNum,
          pageSize: pagination.pageSize,
          username: searchForm.username || undefined,
          realName: searchForm.realName || undefined,
          deptId: searchForm.deptId || undefined
        }
        const res = await userApi.getUserList(params)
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
      Object.assign(searchForm, {
        username: '',
        realName: '',
        deptId: null
      })
      handleSearch()
    }

    // 加载职级和角色选项
    const loadOptions = async () => {
      try {
        // 加载职级选项（只显示A1-A7）
        const positionRes = await positionApi.getOptions()
        if (positionRes.code === 200) {
          gradeOptions.value = (positionRes.data || [])
            .filter(item => {
              const gradeCode = item.gradeCode || ''
              const gradeNum = parseInt(gradeCode.replace('A', ''))
              return gradeCode.startsWith('A') && gradeNum >= 1 && gradeNum <= 7
            })
            .map(item => ({
              value: item.gradeCode,
              label: `${item.gradeCode} - ${item.positionName || ''}`
            }))
            .sort((a, b) => {
              const numA = parseInt(a.value.replace('A', ''))
              const numB = parseInt(b.value.replace('A', ''))
              return numA - numB
            })
        }
        
        // 加载角色选项
        const roleRes = await roleApi.getAllRoles()
        if (roleRes.code === 200) {
          roleOptions.value = (roleRes.data || []).filter(role => role.status === 1)
        }
      } catch (error) {
        console.error('加载选项失败:', error)
      }
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '新增用户'
      Object.assign(formData, {
        id: null,
        username: '',
        realName: '',
        password: '',
        deptId: null,
        gradeCode: null,
        roleIds: [],
        email: '',
        phone: '',
        status: 1
      })
      dialogVisible.value = true
    }

    // 编辑
    const handleEdit = async (row) => {
      dialogTitle.value = '编辑用户'
      // 编辑时不需要角色信息，因为角色是单独管理的
      Object.assign(formData, {
        id: row.id,
        username: row.username,
        realName: row.realName,
        password: '',
        deptId: row.deptId,
        gradeCode: row.gradeCode,
        roleIds: [], // 编辑时不显示角色，需要通过分配角色功能单独管理
        email: row.email,
        phone: row.phone,
        status: row.status
      })
      dialogVisible.value = true
    }

    // 删除
    const handleDelete = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await userApi.deleteUser(id)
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

    // 分配角色
    const handleAssignRole = (row) => {
      // TODO: 实现分配角色功能
      ElMessage.info('分配角色功能开发中...')
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      // 编辑时不需要验证角色
      const currentRules = formData.id 
        ? { ...formRules, roleIds: [] } 
        : formRules
      
      // 临时修改验证规则
      const originalRules = formRef.value.rules
      formRef.value.rules = currentRules
      
      await formRef.value.validate(async (valid) => {
        // 恢复原始验证规则
        formRef.value.rules = originalRules
        
        if (valid) {
          submitting.value = true
          try {
            if (formData.id) {
              // 更新（编辑时不包含角色信息）
              const updateData = {
                username: formData.username,
                realName: formData.realName,
                deptId: formData.deptId,
                gradeCode: formData.gradeCode,
                email: formData.email,
                phone: formData.phone,
                status: formData.status
              }
              if (formData.password) {
                updateData.password = formData.password
              }
              const res = await userApi.updateUser(formData.id, updateData)
              if (res.code === 200) {
                ElMessage.success('更新成功')
                dialogVisible.value = false
                loadData()
              }
            } else {
              // 新增（包含职级和角色）
              const addData = {
                username: formData.username,
                realName: formData.realName,
                password: formData.password,
                deptId: formData.deptId,
                gradeCode: formData.gradeCode,
                roleIds: formData.roleIds,
                email: formData.email,
                phone: formData.phone,
                status: formData.status
              }
              const res = await userApi.addUser(addData)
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

    // 导入
    const handleImport = () => {
      // TODO: 实现导入功能
      ElMessage.info('导入功能开发中...')
    }

    // 导出
    const handleExport = async () => {
      try {
        loading.value = true
        const response = await userApi.exportUsers()
        
        // 处理blob响应
        const blob = response.data instanceof Blob 
          ? response.data 
          : new Blob([response.data], {
              type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
            })
        
        // 创建下载链接
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        
        // 从响应头获取文件名
        const contentDisposition = response.headers?.['content-disposition'] || response.headers?.['Content-Disposition']
        let fileName = '用户数据.xlsx'
        if (contentDisposition) {
          // 尝试解析 UTF-8 编码的文件名
          const fileNameMatch = contentDisposition.match(/filename\*=utf-8''(.+)/)
          if (fileNameMatch) {
            fileName = decodeURIComponent(fileNameMatch[1])
          } else {
            // 尝试解析普通文件名
            const fileNameMatch2 = contentDisposition.match(/filename="(.+)"/)
            if (fileNameMatch2) {
              fileName = fileNameMatch2[1]
            } else {
              const fileNameMatch3 = contentDisposition.match(/filename=([^;]+)/)
              if (fileNameMatch3) {
                fileName = fileNameMatch3[1].trim()
              }
            }
          }
        } else {
          // 如果没有响应头，使用时间戳生成文件名
          const now = new Date()
          const timestamp = now.getFullYear() + 
            String(now.getMonth() + 1).padStart(2, '0') + 
            String(now.getDate()).padStart(2, '0') + '_' +
            String(now.getHours()).padStart(2, '0') + 
            String(now.getMinutes()).padStart(2, '0') + 
            String(now.getSeconds()).padStart(2, '0')
          fileName = `用户数据_${timestamp}.xlsx`
        }
        
        link.download = fileName
        document.body.appendChild(link)
        link.click()
        
        // 清理
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        
        ElMessage.success('导出成功')
      } catch (error) {
        console.error('导出失败:', error)
        ElMessage.error('导出失败：' + (error.message || '未知错误'))
      } finally {
        loading.value = false
      }
    }

    // 分页
    const handleSizeChange = () => {
      loadData()
    }

    const handlePageChange = () => {
      loadData()
    }

    onMounted(async () => {
      try {
        await loadBasicData()
        console.log('基础数据加载完成，部门列表:', deptList.value.length, '部门映射大小:', deptMap.value.size)
        // 调试：打印部门映射内容
        if (deptMap.value.size > 0) {
          console.log('部门映射内容 (前5个):', Array.from(deptMap.value.entries()).slice(0, 5))
        } else {
          console.warn('部门映射为空！可能是权限问题或API调用失败')
        }
      } catch (error) {
        console.error('加载基础数据失败:', error)
        ElMessage.warning('基础数据加载失败，部分信息可能无法显示')
      }
      // 加载职级和角色选项
      await loadOptions()
      // 确保基础数据加载完成后再加载用户数据
      await loadData()
      // 调试：打印前几个用户数据的 deptId
      if (tableData.value.length > 0) {
        console.log('用户数据示例 (前3个):', tableData.value.slice(0, 3).map(u => ({
          username: u.username,
          realName: u.realName,
          deptId: u.deptId,
          deptIdType: typeof u.deptId,
          deptName: getDeptName(u.deptId),
          deptMapHasKey: u.deptId ? deptMap.value.has(Number(u.deptId)) : false
        })))
      }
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
      handleAssignRole,
      handleSubmit,
      handleDialogClose,
      handleImport,
      handleExport,
      handleSizeChange,
      handlePageChange,
      hasPermission,
      deptOptions,
      deptMap,
      gradeOptions,
      roleOptions,
      getDeptName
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

