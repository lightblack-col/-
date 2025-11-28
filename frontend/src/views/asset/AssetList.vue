<template>
  <div class="page-container">
    <!-- 查询表单 -->
    <div class="search-form">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="资产名称">
          <el-input v-model="searchForm.assetName" placeholder="请输入资产名称" clearable />
        </el-form-item>
        <el-form-item label="资产状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="闲置" :value="0" />
            <el-option label="在用" :value="1" />
            <el-option label="维修中" :value="2" />
            <el-option label="报废" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable filterable>
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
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
        <el-button type="primary" @click="handleAdd" v-if="hasPermission('asset:add')">
          <el-icon><Plus /></el-icon>
          新增资产
        </el-button>
        <el-button type="success" @click="handleImport" v-if="hasPermission('asset:import')">
          <el-icon><Upload /></el-icon>
          批量导入
        </el-button>
        <el-button type="warning" @click="handleExport" v-if="hasPermission('asset:export')">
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
        <el-table-column prop="assetCode" label="资产编号" width="150" />
        <el-table-column prop="assetName" label="资产名称" />
        <el-table-column prop="categoryId" label="分类" width="150">
          <template #default="{ row }">
            {{ formatCategoryName(row.categoryId) }}
          </template>
        </el-table-column>
        <el-table-column prop="deptId" label="部门" width="150">
          <template #default="{ row }">
            {{ formatDeptName(row.deptId) }}
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="责任人" width="150">
          <template #default="{ row }">
            {{ formatUserName(row.userId) || '无' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="120">
          <template #default="{ row }">
            ¥{{ row.price || '0.00' }}
          </template>
        </el-table-column>
        <el-table-column prop="purchaseDate" label="采购日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleDetail(row.id)" v-if="hasPermission('asset:detail')">
              详情
            </el-button>
            <el-button link type="primary" @click="handleEdit(row)" v-if="hasPermission('asset:edit')">
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row.id)" v-if="hasPermission('asset:delete')">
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
        <el-form-item label="资产名称" prop="assetName">
          <el-input v-model="formData.assetName" />
        </el-form-item>
        <el-form-item label="资产编号" prop="assetCode">
          <el-input v-model="formData.assetCode" />
        </el-form-item>
        <el-form-item label="资产分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%" filterable>
            <el-option
              v-for="item in categories"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属部门" prop="deptId">
          <el-select v-model="formData.deptId" placeholder="请选择部门" style="width: 100%" filterable>
            <el-option
              v-for="dept in departments"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="formData.model" />
        </el-form-item>
        <el-form-item label="规格说明" prop="specification">
          <el-input v-model="formData.specification" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="采购日期" prop="purchaseDate">
          <el-date-picker
            v-model="formData.purchaseDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="采购价格" prop="price">
          <el-input-number v-model="formData.price" :precision="2" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="存放位置" prop="location">
          <el-input v-model="formData.location" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" style="width: 100%">
            <el-option label="闲置" :value="0" />
            <el-option label="在用" :value="1" />
            <el-option label="维修中" :value="2" />
            <el-option label="报废" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="是否可预约">
          <el-switch v-model="formData.isBookable" :active-value="1" :inactive-value="0" />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import assetApi from '@/api/asset'
import { hasPermission } from '@/utils/auth'
import { useBasicData } from '@/hooks/useBasicData'

export default {
  name: 'AssetList',
  setup() {
    const router = useRouter()
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const dialogTitle = ref('新增资产')
    const formRef = ref(null)

    const {
      loadBasicData,
      categoryList,
      deptList,
      getCategoryName,
      getDeptName,
      getUserName
    } = useBasicData()
    
    const searchForm = reactive({
      assetName: '',
      status: null,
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
      assetName: '',
      assetCode: '',
      categoryId: null,
      deptId: null,
      model: '',
      specification: '',
      purchaseDate: null,
      price: null,
      location: '',
      status: 0,
      isBookable: 0
    })

    const formRules = {
      assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
      assetCode: [{ required: true, message: '请输入资产编号', trigger: 'blur' }],
      categoryId: [{ required: true, message: '请选择资产分类', trigger: 'change' }],
      deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }],
      status: [{ required: true, message: '请选择状态', trigger: 'change' }]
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
        const res = await assetApi.getAssetList(params)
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
        assetName: '',
        status: null,
        deptId: null
      })
      handleSearch()
    }

    // 新增
    const handleAdd = () => {
      dialogTitle.value = '新增资产'
      Object.assign(formData, {
        id: null,
        assetName: '',
        assetCode: '',
        categoryId: null,
        deptId: null,
        model: '',
        specification: '',
        purchaseDate: null,
        price: null,
        location: '',
        status: 0,
        isBookable: 0
      })
      dialogVisible.value = true
    }

    // 编辑
    const handleEdit = (row) => {
      dialogTitle.value = '编辑资产'
      Object.assign(formData, { ...row })
      dialogVisible.value = true
    }

    // 详情
    const handleDetail = (id) => {
      router.push(`/asset/detail/${id}`)
    }

    // 删除
    const handleDelete = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除该资产吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const res = await assetApi.deleteAsset(id)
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
              const res = await assetApi.updateAsset(formData.id, formData)
              if (res.code === 200) {
                ElMessage.success('更新成功')
                dialogVisible.value = false
                loadData()
              }
            } else {
              // 新增
              const res = await assetApi.addAsset(formData)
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
        // 构建导出参数（使用当前筛选条件）
        const params = {
          assetName: searchForm.assetName || undefined,
          status: searchForm.status !== null ? searchForm.status : undefined,
          deptId: searchForm.deptId || undefined
        }
        
        // 移除undefined参数
        Object.keys(params).forEach(key => {
          if (params[key] === undefined) {
            delete params[key]
          }
        })
        
        ElMessage.info('正在导出数据，请稍候...')
        
        // 直接使用axios请求，避免request拦截器处理blob响应
        const token = localStorage.getItem('token')
        const response = await axios({
          url: '/api/asset/export',
          method: 'get',
          params,
          responseType: 'blob',
          headers: {
            'Authorization': token ? `Bearer ${token}` : ''
          }
        })
        
        // 处理blob响应
        const blob = new Blob([response.data], {
          type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
        })
        
        // 从响应头获取文件名
        const contentDisposition = response.headers['content-disposition'] || response.headers['Content-Disposition']
        let fileName = '资产数据.xlsx'
        if (contentDisposition) {
          // 处理UTF-8编码的文件名
          const fileNameMatch = contentDisposition.match(/filename[*]?=['"]?([^'"]+)['"]?/i)
          if (fileNameMatch && fileNameMatch[1]) {
            fileName = decodeURIComponent(fileNameMatch[1])
            // 如果文件名包含.xlsx，直接使用，否则添加扩展名
            if (!fileName.endsWith('.xlsx')) {
              fileName += '.xlsx'
            }
          }
        } else {
          // 根据筛选条件生成文件名
          const timestamp = new Date().toISOString().replace(/[:.]/g, '-').slice(0, 19)
          fileName = `资产数据_${timestamp}.xlsx`
        }
        
        // 创建下载链接
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = fileName
        document.body.appendChild(link)
        link.click()
        
        // 清理
        setTimeout(() => {
          document.body.removeChild(link)
          window.URL.revokeObjectURL(url)
        }, 100)
        
        ElMessage.success('导出成功')
      } catch (error) {
        console.error('导出失败:', error)
        // 如果是blob响应但解析失败，尝试读取错误信息
        if (error.response && error.response.data instanceof Blob) {
          error.response.data.text().then(text => {
            try {
              const errorData = JSON.parse(text)
              ElMessage.error('导出失败：' + (errorData.message || '未知错误'))
            } catch {
              ElMessage.error('导出失败：服务器返回错误')
            }
          })
        } else {
          ElMessage.error('导出失败：' + (error.message || '未知错误'))
        }
      }
    }

    // 分页
    const handleSizeChange = () => {
      loadData()
    }

    const handlePageChange = () => {
      loadData()
    }

    // 状态文本
    const getStatusText = (status) => {
      const statusMap = {
        0: '闲置',
        1: '在用',
        2: '维修中',
        3: '报废'
      }
      return statusMap[status] || '未知'
    }

    // 状态类型
    const getStatusType = (status) => {
      const typeMap = {
        0: 'info',
        1: 'success',
        2: 'warning',
        3: 'danger'
      }
      return typeMap[status] || ''
    }

    const formatCategoryName = (categoryId) => getCategoryName(categoryId)
    const formatDeptName = (deptId) => getDeptName(deptId)
    const formatUserName = (userId) => getUserName(userId)

    const categories = categoryList
    const departments = deptList

    onMounted(() => {
      loadBasicData().catch(error => {
        console.error('加载基础数据失败:', error)
      })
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
      categories,
      departments,
      handleSearch,
      handleReset,
      handleAdd,
      handleEdit,
      handleDetail,
      handleDelete,
      handleSubmit,
      handleDialogClose,
      handleImport,
      handleExport,
      handleSizeChange,
      handlePageChange,
      getStatusText,
      getStatusType,
      formatCategoryName,
      formatDeptName,
      formatUserName,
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

