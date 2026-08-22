<template>
  <div class="applications">
    <div class="page-header">
      <h1>我的申请</h1>
    </div>



    <!-- 申请列表 -->
    <div class="application-cards" v-loading="loading">
      <div v-if="applicationList.length === 0" class="empty-state">
        <div class="empty-content">
          <el-icon class="empty-icon" size="64"><Document /></el-icon>
          <h3>暂时还没有申请</h3>
          <p>您还没有申请任何职位，请先到职位列表页面申请相应职位</p>
          <el-button type="primary" @click="goToJobList">
            <el-icon><Search /></el-icon>
            浏览职位
          </el-button>
        </div>
      </div>
      <div v-else>
        <el-card
          v-for="application in applicationList"
          :key="application.id"
          class="application-card"
          shadow="hover"
        >
          <div class="application-header">
            <div class="job-info">
              <h3 class="job-title">{{ application.jobTitle }}</h3>
              <p class="company-info">{{ application.departmentName }} · {{ application.workLocation }}</p>
            </div>
            <div class="status-info">
              <el-tag :type="getStatusType(application.status, application)">
                {{ getStatusText(application.status, application) }}
              </el-tag>
            </div>
          </div>
          
          <div class="application-content">
            <div class="timeline">
              <el-timeline>
                <el-timeline-item
                  timestamp="申请时间"
                  :color="application.applyTime ? '#409EFF' : '#C0C4CC'"
                >
                  <span v-if="application.applyTime">
                    {{ formatDate(application.applyTime) }}
                  </span>
                  <span v-else>-</span>
                </el-timeline-item>
                
                <el-timeline-item
                  timestamp="面试时间"
                  :color="application.interviewTime ? '#E6A23C' : '#C0C4CC'"
                  v-if="application.status !== 'applied'"
                >
                  <span v-if="application.interviewTime">
                    {{ formatDate(application.interviewTime) }}
                  </span>
                  <span v-else>待安排</span>
                </el-timeline-item>
                
                <el-timeline-item
                  :timestamp="getTimelineLabel(application.status)"
                  :color="getTimelineColor(application.status)"
                  v-if="application.status === 'interviewed_access' || application.status === 'accepted' || application.status === 'declined' || application.status === 'interviewed_rejected'"
                >
                  <span v-if="application.status === 'declined' || application.status === 'interviewed_rejected'">
                    未入职
                  </span>
                  <span v-else-if="application.startDate">
                    {{ formatDate(application.startDate) }}
                  </span>
                  <span v-else>待确定</span>
                </el-timeline-item>
              </el-timeline>
            </div>
            
            <div class="application-details">
              <div class="detail-item" v-if="application.salary">
                <strong>薪资：</strong>{{ application.salary }}元
              </div>
              <div class="detail-item" v-if="application.interviewLocation">
                <strong>面试地点：</strong>{{ application.interviewLocation }}
              </div>
              <div class="detail-item" v-if="application.interviewer">
                <strong>面试官：</strong>{{ application.interviewer }}
              </div>
              <div class="detail-item" v-if="application.comments">
                <strong>面试评价：</strong>{{ application.comments }}
              </div>
              <div class="detail-item" v-if="application.startDate">
                <strong>入职日期：</strong>{{ formatDate(application.startDate) }}
              </div>
            </div>
          </div>
          
          <div class="application-actions">
            <el-button
              type="primary"
              size="small"
              @click="handleUploadResume(application)"
              v-if="canUploadResume(application)"
            >
              上传简历
            </el-button>
            <el-button type="info" size="small" @click="handleViewDetail(application)">
              查看详情
            </el-button>
            <el-button
              type="success"
              size="small"
              @click="handleAcceptOffer(application)"
              v-if="application.status === 'interviewed_access' && application.offerId && application.offerStatus === 0"
            >
              接受录用
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="handleRejectOffer(application)"
              v-if="application.status === 'interviewed_access' && application.offerId && application.offerStatus === 0"
            >
              拒绝录用
            </el-button>
          </div>
        </el-card>
      </div>
    </div>



    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="申请详情"
      width="600px"
    >
      <div v-if="selectedApplication" class="application-detail">
        <div class="detail-section">
          <h3>职位信息</h3>
          <p><strong>岗位名称：</strong>{{ selectedApplication.jobTitle }}</p>
          <p><strong>部门：</strong>{{ selectedApplication.departmentName }}</p>
          <p><strong>工作地点：</strong>{{ selectedApplication.workLocation }}</p>
        </div>
        
        <div class="detail-section">
          <h3>申请状态</h3>
          <p>
            <strong>当前状态：</strong>
            <el-tag :type="getStatusType(selectedApplication.status, selectedApplication)">
              {{ getStatusText(selectedApplication.status, selectedApplication) }}
            </el-tag>
          </p>
          <p v-if="canUploadResume(selectedApplication)"><strong>简历状态：</strong>待上传</p>
        </div>
        
        <div class="detail-section" v-if="selectedApplication.interviewTime">
          <h3>面试信息</h3>
          <p><strong>面试时间：</strong>{{ formatDate(selectedApplication.interviewTime) }}</p>
          <p><strong>面试地点：</strong>{{ selectedApplication.interviewLocation || '-' }}</p>
          <p><strong>面试官：</strong>{{ selectedApplication.interviewer || '-' }}</p>
          <p v-if="selectedApplication.comments"><strong>面试评价：</strong>{{ selectedApplication.comments }}</p>
        </div>
        
        <div class="detail-section" v-if="selectedApplication.status === 'interviewed_access' || selectedApplication.status === 'accepted' || selectedApplication.status === 'declined'">
          <h3>录用信息</h3>
          <p><strong>录用薪资：</strong>{{ selectedApplication.salary }}元</p>
          <p><strong>入职日期：</strong>{{ formatDate(selectedApplication.startDate) }}</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Search } from '@element-plus/icons-vue'
import { getApplicationList, acceptOffer, rejectOffer } from '../../api/applications'

// 路由
const router = useRouter()

// 响应式数据
const loading = ref(false)
const detailDialogVisible = ref(false)
const selectedApplication = ref(null)

const applicationList = ref([])

// 方法
const goToJobList = () => {
  router.push('/candidate/jobs')
}

const canUploadResume = (application) => {
  return application
    && (application.status === 'applied' || application.status === 'pending_resume')
    && !application.resumeId
    && application.jobId
}

const getStatusType = (status, application = null) => {
  if (canUploadResume(application)) {
    return 'warning'
  }
  const types = {
    'applied': 'info',
    'pending_resume': 'warning',
    'interview_pending': 'warning',
    'interviewed_access': 'success',
    'interviewed_rejected': 'danger',
    'accepted': 'success',
    'declined': 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status, application = null) => {
  if (canUploadResume(application)) {
    return '待上传简历'
  }
  const texts = {
    'applied': '已申请',
    'pending_resume': '待上传简历',
    'interview_pending': '待面试',
    'interviewed_access': '面试通过',
    'interviewed_rejected': '面试未过',
    'accepted': '已接受',
    'declined': '已拒绝'
  }
  return texts[status] || '未知'
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString()
}

const getTimelineLabel = (status) => {
  if (status === 'declined' || status === 'interviewed_rejected') {
    return '结果'
  }
  return '入职时间'
}

const getTimelineColor = (status) => {
  if (status === 'declined' || status === 'interviewed_rejected') {
    return '#F56C6C'  // 红色表示未入职
  }
  return '#67C23A'  // 绿色表示入职
}

const loadApplicationList = async () => {
  loading.value = true
  try {
    const response = await getApplicationList()

    if (response.code === 200) {
      applicationList.value = response.data || []
    } else {
      ElMessage.error(response.message || '加载申请列表失败')
      applicationList.value = []
    }
  } catch (error) {
    console.error('加载申请列表失败:', error)
    ElMessage.error('加载申请列表失败，请稍后重试')
    applicationList.value = []
  } finally {
    loading.value = false
  }
}



const handleViewDetail = (application) => {
  selectedApplication.value = application
  detailDialogVisible.value = true
}

const handleUploadResume = (application) => {
  if (!application || !application.jobId) {
    ElMessage.error('岗位信息不存在，无法上传简历')
    return
  }
  router.push({
    path: '/candidate/resume-upload',
    query: {
      jobId: application.jobId,
      from: 'apply'
    }
  })
}

const handleAcceptOffer = async (application) => {
  try {
    await ElMessageBox.confirm('确定要接受这个录用通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })

    // 使用录用记录ID进行操作
    if (!application.offerId) {
      ElMessage.error('录用记录ID不存在，无法执行操作')
      return
    }
    const offerId = application.offerId
    const response = await acceptOffer(offerId)

    if (response.code === 200) {
      ElMessage.success('已接受录用通知')
      // 重新加载列表以获取最新状态
      await loadApplicationList()
    } else {
      ElMessage.error(response.message || '接受录用失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('接受录用失败:', error)
      ElMessage.error('接受录用失败，请稍后重试')
    }
  }
}

const handleRejectOffer = async (application) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这个录用通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // 使用录用记录ID进行操作
    if (!application.offerId) {
      ElMessage.error('录用记录ID不存在，无法执行操作')
      return
    }
    const offerId = application.offerId
    const response = await rejectOffer(offerId)

    if (response.code === 200) {
      ElMessage.success('已拒绝录用通知')
      // 重新加载列表以获取最新状态
      await loadApplicationList()
    } else {
      ElMessage.error(response.message || '拒绝录用失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝录用失败:', error)
      ElMessage.error('拒绝录用失败，请稍后重试')
    }
  }
}



onMounted(() => {
  loadApplicationList()
})
</script>

<style scoped>
.applications {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.application-cards {
  margin-bottom: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.application-card {
  margin-bottom: 20px;
}

.application-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
}

.job-title {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 18px;
}

.company-info {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.application-content {
  display: flex;
  gap: 20px;
  margin-bottom: 15px;
}

.timeline {
  flex: 1;
}

.application-details {
  flex: 1;
}

.detail-item {
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}

.application-actions {
  display: flex;
  gap: 10px;
}



.application-detail .detail-section {
  margin-bottom: 20px;
}

.application-detail .detail-section h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
  border-bottom: 1px solid #eee;
  padding-bottom: 5px;
}

.application-detail .detail-section p {
  margin: 5px 0;
  color: #666;
}

/* 空状态样式 */
.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.empty-content {
  text-align: center;
  padding: 40px;
}

.empty-icon {
  color: #c0c4cc;
  margin-bottom: 20px;
}

.empty-content h3 {
  margin: 20px 0 10px 0;
  color: #909399;
  font-size: 18px;
  font-weight: normal;
}

.empty-content p {
  margin: 0 0 30px 0;
  color: #c0c4cc;
  font-size: 14px;
  line-height: 1.5;
}
</style>
