<template>
  <div class="statistics">
    <div class="page-header">
      <h1>统计报表</h1>
      <el-button type="primary" @click="loadStatistics">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
    </div>

    <!-- 数据概览 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">
              <el-icon color="#409EFF" size="40"><Briefcase /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-number">{{ getTotalJobs() }}</div>
              <div class="overview-label">总岗位数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">
              <el-icon color="#67C23A" size="40"><Document /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-number">{{ getTotalResumes() }}</div>
              <div class="overview-label">总简历数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">
              <el-icon color="#E6A23C" size="40"><ChatDotRound /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-number">{{ getTotalInterviews() }}</div>
              <div class="overview-label">总面试数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="overview-card">
          <div class="overview-content">
            <div class="overview-icon">
              <el-icon color="#F56C6C" size="40"><Check /></el-icon>
            </div>
            <div class="overview-info">
              <div class="overview-number">{{ getTotalOffers() }}</div>
              <div class="overview-label">总录用数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 招聘进度统计 -->
    <el-card class="stats-card" header="招聘进度统计" v-loading="loading">
      <div v-if="!statisticsData || !statisticsData.jobStatistics || statisticsData.jobStatistics.length === 0" class="empty-state">
        <el-empty description="暂无统计数据" />
      </div>
      <div v-else>
        <el-table :data="statisticsData.jobStatistics" stripe>
          <el-table-column prop="jobId" label="岗位ID" width="80" />
          <el-table-column prop="jobTitle" label="岗位名称" min-width="150" />
          <el-table-column prop="departmentName" label="部门" width="120" />
          <el-table-column prop="resumeCount" label="简历数量" width="100">
            <template #default="{ row }">
              <el-tag type="info">{{ row.resumeCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="interviewCount" label="面试人数" width="100">
            <template #default="{ row }">
              <el-tag type="warning">{{ row.interviewCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="offerCount" label="录用人数" width="100">
            <template #default="{ row }">
              <el-tag type="success">{{ row.offerCount || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="转化率" width="120">
            <template #default="{ row }">
              <span v-if="row.resumeCount > 0">
                {{ ((row.offerCount || 0) / row.resumeCount * 100).toFixed(1) }}%
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Briefcase, Document, ChatDotRound, Check } from '@element-plus/icons-vue'
import request from '../../utils/request'

// 响应式数据
const loading = ref(false)
const statisticsData = ref(null)

// 方法
const loadStatistics = async () => {
  loading.value = true
  try {
    const response = await request.get('/statistics/recruitment-progress')
    if (response.success) {
      statisticsData.value = response.data
      ElMessage.success('统计数据加载成功')
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败，请检查后端服务是否正常')
  } finally {
    loading.value = false
  }
}

const getTotalJobs = () => {
  if (!statisticsData.value || !statisticsData.value.jobStatistics) return 0
  return statisticsData.value.jobStatistics.length
}

const getTotalResumes = () => {
  if (!statisticsData.value || !statisticsData.value.jobStatistics) return 0
  return statisticsData.value.jobStatistics.reduce((total, job) => total + (job.resumeCount || 0), 0)
}

const getTotalInterviews = () => {
  if (!statisticsData.value || !statisticsData.value.jobStatistics) return 0
  return statisticsData.value.jobStatistics.reduce((total, job) => total + (job.interviewCount || 0), 0)
}

const getTotalOffers = () => {
  if (!statisticsData.value || !statisticsData.value.jobStatistics) return 0
  return statisticsData.value.jobStatistics.reduce((total, job) => total + (job.offerCount || 0), 0)
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.statistics {
  padding: 20px;
  height: 100%;
  overflow-y: auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h1 {
  margin: 0;
  color: #333;
}

.overview-row {
  margin-bottom: 30px;
}

.overview-card {
  height: 120px;
}

.overview-content {
  display: flex;
  align-items: center;
  height: 100%;
}

.overview-icon {
  margin-right: 20px;
}

.overview-info {
  flex: 1;
}

.overview-number {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.overview-label {
  font-size: 14px;
  color: #666;
}

.stats-card {
  margin-bottom: 30px;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
}
</style>
