<template>
  <div class="job-list">
    <div class="page-header">
      <h1>职位列表</h1>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="岗位名称">
          <el-input v-model="searchForm.jobTitle" placeholder="请输入岗位名称" clearable />
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="searchForm.departmentName" placeholder="请输入部门名称" clearable />
        </el-form-item>
        <el-form-item label="工作地点">
          <el-input v-model="searchForm.workLocation" placeholder="请输入工作地点" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 职位列表 -->
    <div class="job-cards" v-loading="loading">
      <div v-if="jobList.length === 0" class="empty-state">
        <el-empty description="暂无职位信息" />
      </div>
      <div v-else class="job-grid">
        <el-card
          v-for="job in jobList"
          :key="job.id"
          class="job-card"
          shadow="hover"
        >
          <div class="job-header">
            <h3 class="job-title">{{ job.jobTitle }}</h3>
            <el-tag v-if="job.status === 2" type="success">招聘中</el-tag>
            <el-tag v-else type="info">已关闭</el-tag>
          </div>
          
          <div class="job-info">
            <div class="info-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ job.departmentName }}</span>
            </div>
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <span>{{ job.workLocation }}</span>
            </div>
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span>招聘 {{ job.recruitmentCount }} 人</span>
            </div>
            <div class="info-item" v-if="job.salaryMin && job.salaryMax">
              <el-icon><Money /></el-icon>
              <span>{{ job.salaryMin }}-{{ job.salaryMax }}元</span>
            </div>
            <div class="info-item" v-else>
              <el-icon><Money /></el-icon>
              <span>薪资面议</span>
            </div>
          </div>
          
          <div class="job-description">
            <div class="description-section">
              <h4>岗位职责：</h4>
              <p>{{ job.jobResponsibilities || '暂无描述' }}</p>
            </div>
            <div class="description-section">
              <h4>岗位要求：</h4>
              <p>{{ job.jobRequirements || '暂无要求' }}</p>
            </div>
          </div>
          
          <div class="job-actions">
            <el-button type="primary" @click="handleApply(job)" :disabled="job.status !== 2">
              {{ job.status === 2 ? '立即申请' : '已关闭' }}
            </el-button>
            <el-button type="info" @click="handleViewDetail(job)">查看详情</el-button>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="jobList.length > 0">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        :page-size="pagination.pageSize"
        :current-page="pagination.pageNum"
        :page-sizes="[6, 12, 24, 48]"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 职位详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="职位详情"
      width="800px"
    >
      <div v-if="selectedJob" class="job-detail">
        <div class="detail-header">
          <h2>{{ selectedJob.jobTitle }}</h2>
          <el-tag :type="selectedJob.status === 2 ? 'success' : 'info'">
            {{ selectedJob.status === 2 ? '招聘中' : '已关闭' }}
          </el-tag>
        </div>
        
        <div class="detail-info">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <strong>部门：</strong>{{ selectedJob.departmentName }}
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <strong>工作地点：</strong>{{ selectedJob.workLocation }}
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <strong>招聘人数：</strong>{{ selectedJob.recruitmentCount }} 人
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <strong>薪资范围：</strong>
                <span v-if="selectedJob.salaryMin && selectedJob.salaryMax">
                  {{ selectedJob.salaryMin }}-{{ selectedJob.salaryMax }}元
                </span>
                <span v-else>面议</span>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="detail-section">
          <h3>岗位职责</h3>
          <p>{{ selectedJob.jobResponsibilities || '暂无描述' }}</p>
        </div>
        
        <div class="detail-section">
          <h3>岗位要求</h3>
          <p>{{ selectedJob.jobRequirements || '暂无要求' }}</p>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button 
          type="primary" 
          @click="handleApply(selectedJob)" 
          :disabled="!selectedJob || selectedJob.status !== 2"
        >
          立即申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, getCurrentInstance } from 'vue'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Location, User, Money } from '@element-plus/icons-vue'
import { getJobList, applyJob } from '../../api/job'

const { proxy } = getCurrentInstance()

// 响应式数据
const loading = ref(false)
const detailDialogVisible = ref(false)
const selectedJob = ref(null)

const searchForm = reactive({
  jobTitle: '',
  departmentName: '',
  workLocation: ''
})

const jobList = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 6,
  total: 0
})

// 方法
const loadJobList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      orderBy: 'id',
      orderDirection: 'desc',
      keyword: searchForm.jobTitle || searchForm.departmentName || searchForm.workLocation || ''
    }
    const response = await getJobList(params)
    if (response.code === 200) {
      jobList.value = response.data.records || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载职位列表失败:', error)
    ElMessage.error('加载职位列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadJobList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    jobTitle: '',
    departmentName: '',
    workLocation: ''
  })
  handleSearch()
}

const handleApply = async (job) => {
  // 检查用户登录状态
  const userId = localStorage.getItem('userId')
  const userType = localStorage.getItem('userType')

  console.log('申请岗位调试信息:', {
    userId,
    userType,
    jobId: job.id
  })

  if (!userId) {
    ElMessage.error('请先登录后再申请岗位')
    return
  }

  // 检查职位状态
  if (job.status !== 2) {
    ElMessage.warning('该职位已关闭，无法申请')
    return
  }

  // 添加加载状态
  const loadingInstance = ElMessage({
    message: '正在提交申请...',
    type: 'info',
    duration: 0
  })

  try {
    // 调用岗位申请API
    const response = await applyJob(job.id)

    loadingInstance.close()

    if (response.code === 200) {
      ElMessage.success(response.data || '申请已提交，请上传简历完善申请材料')
      detailDialogVisible.value = false

      // 跳转到简历上传页面，传递岗位信息
      proxy.$router.push({
        path: '/candidate/resume-upload',
        query: {
          jobId: job.id,
          jobTitle: job.jobTitle,
          from: 'apply'
        }
      })
    } else {
      ElMessage.error(response.message || '申请失败，请重试')
    }
  } catch (error) {
    loadingInstance.close()
    console.error('申请失败:', error)

    // 根据错误类型提供更具体的提示
    if (error.response && error.response.status === 400) {
      ElMessage.error('您已申请过该职位')
    } else if (error.response && error.response.status === 401) {
      ElMessage.error('请先登录后再申请')
    } else {
      ElMessage.error(error.message || '申请失败，请稍后重试')
    }
  }
}

const handleViewDetail = (job) => {
  selectedJob.value = job
  detailDialogVisible.value = true
}

const handleSizeChange = (size) => {
  pagination.pageSize = size
  pagination.pageNum = 1
  loadJobList()
}

const handleCurrentChange = (pageNum) => {
  pagination.pageNum = pageNum
  loadJobList()
}

onMounted(() => {
  loadJobList()
})
</script>

<style scoped>
.job-list {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.search-card {
  margin-bottom: 20px;
}

.job-cards {
  margin-bottom: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 0;
}

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 20px;
}

.job-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.job-title {
  margin: 0;
  color: #333;
  font-size: 18px;
}

.job-info {
  margin-bottom: 15px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  color: #666;
}

.info-item .el-icon {
  margin-right: 8px;
  color: #409EFF;
}

.job-description {
  flex: 1;
  margin-bottom: 15px;
}

.description-section {
  margin-bottom: 10px;
}

.description-section h4 {
  margin: 0 0 5px 0;
  color: #333;
  font-size: 14px;
}

.description-section p {
  margin: 0;
  color: #666;
  font-size: 13px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.job-actions {
  display: flex;
  gap: 10px;
}

.job-actions .el-button {
  flex: 1;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.job-detail .detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.job-detail .detail-header h2 {
  margin: 0;
  color: #333;
}

.job-detail .detail-info {
  margin-bottom: 20px;
}

.job-detail .detail-info .info-item {
  margin-bottom: 10px;
  color: #666;
}

.job-detail .detail-section {
  margin-bottom: 20px;
}

.job-detail .detail-section h3 {
  margin: 0 0 10px 0;
  color: #333;
  font-size: 16px;
}

.job-detail .detail-section p {
  margin: 0;
  color: #666;
  line-height: 1.6;
}
</style>
