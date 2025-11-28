<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>预约日历</span>
          <div>
            <el-button-group>
              <el-button @click="handleToday">今天</el-button>
              <el-button @click="handlePrev">
                <el-icon><ArrowLeft /></el-icon>
              </el-button>
              <el-button @click="handleNext">
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </el-button-group>
            <el-select v-model="viewType" style="margin-left: 10px; width: 120px" @change="handleViewChange">
              <el-option label="月视图" value="dayGridMonth" />
              <el-option label="周视图" value="timeGridWeek" />
              <el-option label="日视图" value="timeGridDay" />
            </el-select>
            <el-button type="primary" @click="handleAdd" style="margin-left: 10px" v-if="hasPermission('booking:add')">
              <el-icon><Plus /></el-icon>
              创建预约
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="calendar-container">
        <FullCalendar
          ref="fullCalendar"
          :options="calendarOptions"
        />
      </div>
    </el-card>

    <!-- 创建预约对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="创建预约"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="选择资源" prop="assetId">
          <el-select v-model="formData.assetId" placeholder="请选择资源" style="width: 100%" @change="handleAssetChange">
            <el-option
              v-for="item in bookableAssets"
              :key="item.id"
              :label="item.assetName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预约事项" prop="title">
          <el-input v-model="formData.title" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="formData.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" />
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
import { ElMessage } from 'element-plus'
import FullCalendar from '@fullcalendar/vue3'
import dayGridPlugin from '@fullcalendar/daygrid'
import timeGridPlugin from '@fullcalendar/timegrid'
import interactionPlugin from '@fullcalendar/interaction'
import zhCn from '@fullcalendar/core/locales/zh-cn'
import bookingApi from '@/api/booking'
import assetApi from '@/api/asset'
import { hasPermission } from '@/utils/auth'
import dayjs from 'dayjs'

export default {
  name: 'BookingCalendar',
  components: {
    FullCalendar
  },
  setup() {
    const fullCalendar = ref(null)
    const dialogVisible = ref(false)
    const submitting = ref(false)
    const formRef = ref(null)
    const viewType = ref('dayGridMonth')
    const bookableAssets = ref([])
    const currentDate = ref(new Date())
    
    const formData = reactive({
      assetId: null,
      title: '',
      startTime: null,
      endTime: null,
      remark: ''
    })

    const formRules = {
      assetId: [{ required: true, message: '请选择资源', trigger: 'change' }],
      title: [{ required: true, message: '请输入预约事项', trigger: 'blur' }],
      startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
      endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
    }

    // 日历配置
    const calendarOptions = computed(() => ({
      plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
      initialView: viewType.value,
      headerToolbar: false,
      locales: [zhCn],
      locale: 'zh-cn',
      height: 'auto',
      events: async (info, successCallback, failureCallback) => {
        try {
          const res = await bookingApi.getBookingCalendar({
            start: dayjs(info.start).format('YYYY-MM-DD'),
            end: dayjs(info.end).format('YYYY-MM-DD')
          })
          if (res.code === 200) {
            const events = res.data.map(item => ({
              id: item.id,
              title: item.title,
              start: item.startTime,
              end: item.endTime,
              backgroundColor: '#409eff',
              borderColor: '#409eff',
              extendedProps: item
            }))
            successCallback(events)
          }
        } catch (error) {
          console.error('加载预约数据失败:', error)
          failureCallback(error)
        }
      },
      eventClick: (info) => {
        // 点击预约事件，显示详情
        ElMessage.info(`预约事项：${info.event.title}`)
      },
      dateClick: (info) => {
        // 点击日期，创建预约
        if (hasPermission('booking:add')) {
          formData.startTime = dayjs(info.date).format('YYYY-MM-DD HH:mm:ss')
          formData.endTime = dayjs(info.date).add(1, 'hour').format('YYYY-MM-DD HH:mm:ss')
          dialogVisible.value = true
        }
      },
      selectable: hasPermission('booking:add'),
      select: (info) => {
        // 选择时间段，创建预约
        if (hasPermission('booking:add')) {
          formData.startTime = dayjs(info.start).format('YYYY-MM-DD HH:mm:ss')
          formData.endTime = dayjs(info.end).format('YYYY-MM-DD HH:mm:ss')
          dialogVisible.value = true
        }
      }
    }))

    // 加载可预约资源
    const loadBookableAssets = async () => {
      try {
        const res = await assetApi.getAssetList({
          pageNum: 1,
          pageSize: 1000,
          isBookable: 1
        })
        if (res.code === 200) {
          bookableAssets.value = res.data.list || []
        }
      } catch (error) {
        console.error('加载可预约资源失败:', error)
      }
    }

    // 今天
    const handleToday = () => {
      if (fullCalendar.value) {
        fullCalendar.value.getApi().today()
      }
    }

    // 上一页
    const handlePrev = () => {
      if (fullCalendar.value) {
        fullCalendar.value.getApi().prev()
      }
    }

    // 下一页
    const handleNext = () => {
      if (fullCalendar.value) {
        fullCalendar.value.getApi().next()
      }
    }

    // 切换视图
    const handleViewChange = (view) => {
      if (fullCalendar.value) {
        fullCalendar.value.getApi().changeView(view)
      }
    }

    // 新增预约
    const handleAdd = () => {
      formData.assetId = null
      formData.title = ''
      formData.startTime = null
      formData.endTime = null
      formData.remark = ''
      dialogVisible.value = true
    }

    // 资源选择变化
    const handleAssetChange = () => {
      // 可以在这里加载资源信息
    }

    // 提交表单
    const handleSubmit = async () => {
      if (!formRef.value) return
      
      await formRef.value.validate(async (valid) => {
        if (valid) {
          submitting.value = true
          try {
            const res = await bookingApi.createBooking(formData)
            if (res.code === 200) {
              ElMessage.success('创建预约成功')
              dialogVisible.value = false
              // 刷新日历
              if (fullCalendar.value) {
                fullCalendar.value.getApi().refetchEvents()
              }
            }
          } catch (error) {
            console.error('创建预约失败:', error)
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
      loadBookableAssets()
    })

    return {
      fullCalendar,
      dialogVisible,
      submitting,
      formRef,
      viewType,
      bookableAssets,
      formData,
      formRules,
      calendarOptions,
      handleToday,
      handlePrev,
      handleNext,
      handleViewChange,
      handleAdd,
      handleAssetChange,
      handleSubmit,
      handleDialogClose,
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

.calendar-container {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
}

:deep(.fc) {
  font-family: inherit;
}

:deep(.fc-event) {
  cursor: pointer;
}

:deep(.fc-event:hover) {
  opacity: 0.8;
}
</style>
