<template>
  <div class="job-management">
    <div class="page-header">
      <h1>岗位管理</h1>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        新增岗位
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="岗位名称">
          <el-input
            v-model="searchForm.jobTitle"
            placeholder="请输入岗位名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="部门名称">
          <el-input
            v-model="searchForm.departmentName"
            placeholder="请输入部门名称"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="工作地点">
          <el-input
            v-model="searchForm.workLocation"
            placeholder="请输入工作地点"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 120px"
          >
            <el-option label="草稿" :value="1" />
            <el-option label="已发布" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="jobTitle" label="岗位名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="departmentName" label="部门" width="120" />
        <el-table-column prop="workLocation" label="工作地点" width="120" show-overflow-tooltip />
        <el-table-column label="薪资范围" width="150">
          <template #default="{ row }">
            <span>{{ row.salaryRange || `${row.salaryMin}-${row.salaryMax}元` }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="recruitmentCount" label="招聘人数" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.statusDesc || getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="info" size="small" @click="showDetailDialog(row)">详情</el-button>
            <el-button type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button type="success" size="small" @click="publishJob(row)" v-if="row.status === 1">发布</el-button>
            <el-button type="warning" size="small" @click="closeJob(row)" v-if="row.status === 2">关闭</el-button>
            <el-button type="success" size="small" @click="republishJob(row)" v-if="row.status === 3">重新发布</el-button>
            <el-button type="danger" size="small" @click="handleDeleteJob(row)">归档</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="pagination.total"
          :page-size="pagination.pageSize"
          :current-page="pagination.pageNum"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="handleDialogClose"
    >
      <el-form ref="jobFormRef" :model="jobForm" :rules="jobRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位名称" prop="jobTitle">
              <el-input v-model="jobForm.jobTitle" placeholder="请输入岗位名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门名称" prop="departmentName">
              <el-input v-model="jobForm.departmentName" placeholder="请输入部门名称" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工作地点" prop="workLocation">
              <el-input v-model="jobForm.workLocation" placeholder="请输入工作地点" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招聘人数" prop="recruitmentCount">
              <el-input-number v-model="jobForm.recruitmentCount" :min="1" :max="100" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="最低薪资" prop="salaryMin">
              <el-input-number v-model="jobForm.salaryMin" :min="0" placeholder="最低薪资(元)" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最高薪资" prop="salaryMax">
              <el-input-number v-model="jobForm.salaryMax" :min="0" placeholder="最高薪资(元)" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="发布状态" prop="status">
              <el-select v-model="jobForm.status" placeholder="请选择发布状态" style="width: 100%">
                <el-option label="草稿" :value="1" />
                <el-option label="已发布" :value="2" />
                <el-option label="已关闭" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="岗位职责" prop="jobResponsibilities">
          <el-input
            v-model="jobForm.jobResponsibilities"
            type="textarea"
            :rows="4"
            placeholder="请输入岗位职责"
          />
        </el-form-item>

        <el-form-item label="岗位要求" prop="jobRequirements">
          <el-input
            v-model="jobForm.jobRequirements"
            type="textarea"
            :rows="4"
            placeholder="请输入岗位要求"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情查看对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="岗位详情"
      width="800px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="岗位名称">{{ currentJobDetail.jobTitle }}</el-descriptions-item>
        <el-descriptions-item label="部门名称">{{ currentJobDetail.departmentName }}</el-descriptions-item>
        <el-descriptions-item label="工作地点">{{ currentJobDetail.workLocation }}</el-descriptions-item>
        <el-descriptions-item label="招聘人数">{{ currentJobDetail.recruitmentCount }}人</el-descriptions-item>
        <el-descriptions-item label="薪资范围">{{ currentJobDetail.salaryRange }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentJobDetail.status)">
            {{ currentJobDetail.statusDesc || getStatusText(currentJobDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="负责人">{{ currentJobDetail.recruiterName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentJobDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="岗位职责" :span="2">
          <div style="white-space: pre-wrap;">{{ currentJobDetail.jobResponsibilities }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="岗位要求" :span="2">
          <div style="white-space: pre-wrap;">{{ currentJobDetail.jobRequirements }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getJobList, getJobDetail, createJob, updateJob, updateJobStatus, deleteJob } from '../../api/job'

// 响应式数据
const loading = ref(false)
const saveLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增岗位')
const jobFormRef = ref()

const searchForm = reactive({
  jobTitle: '',
  departmentName: '',
  workLocation: '',
  status: null
})

const tableData = ref([])
const detailDialogVisible = ref(false)
const currentJobDetail = ref({})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const jobForm = reactive({
  id: null,
  jobTitle: '',
  departmentName: '',
  workLocation: '',
  recruitmentCount: 1,
  salaryMin: null,
  salaryMax: null,
  jobResponsibilities: '',
  jobRequirements: '',
  status: 1 // 默认为草稿状态
})

const validateSalaryRange = (rule, value, callback) => {
  if (jobForm.salaryMin !== null && jobForm.salaryMax !== null && jobForm.salaryMin > jobForm.salaryMax) {
    callback(new Error('最低薪资不能高于最高薪资'))
    return
  }
  callback()
}

const jobRules = {
  jobTitle: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  departmentName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  workLocation: [{ required: true, message: '请输入工作地点', trigger: 'blur' }],
  recruitmentCount: [{ required: true, message: '请输入招聘人数', trigger: 'blur' }],
  salaryMin: [{ validator: validateSalaryRange, trigger: 'change' }],
  salaryMax: [{ validator: validateSalaryRange, trigger: 'change' }],
  status: [{ required: true, message: '请选择发布状态', trigger: 'change' }],
  jobResponsibilities: [{ required: true, message: '请输入岗位职责', trigger: 'blur' }],
  jobRequirements: [{ required: true, message: '请输入岗位要求', trigger: 'blur' }]
}

// 工具函数
const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusType = (status) => {
  const types = { 1: 'info', 2: 'success', 3: 'warning' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 1: '草稿', 2: '已发布', 3: '已关闭' }
  return texts[status] || '未知'
}

// 数据加载方法
const loadJobList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      orderBy: 'id',
      orderDirection: 'desc',
      ...searchForm
    }
    const response = await getJobList(params)
    if (response.success) {
      // 兼容两种响应格式
      tableData.value = response.data.records || response.data.list || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载岗位列表失败:', error)
    ElMessage.error('加载岗位列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索相关方法
const handleSearch = () => {
  pagination.pageNum = 1
  loadJobList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    jobTitle: '',
    departmentName: '',
    workLocation: '',
    status: null
  })
  handleSearch()
}

// 对话框相关方法
const showAddDialog = () => {
  dialogTitle.value = '新增岗位'
  resetJobForm()
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  dialogTitle.value = '编辑岗位'
  Object.assign(jobForm, row)
  dialogVisible.value = true
}

const showDetailDialog = async (row) => {
  try {
    const response = await getJobDetail(row.id)
    if (response.success) {
      currentJobDetail.value = response.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取岗位详情失败:', error)
    ElMessage.error('获取岗位详情失败')
  }
}

const resetJobForm = () => {
  Object.assign(jobForm, {
    id: null,
    jobTitle: '',
    departmentName: '',
    workLocation: '',
    recruitmentCount: 1,
    salaryMin: null,
    salaryMax: null,
    jobResponsibilities: '',
    jobRequirements: '',
    status: 1
  })
  if (jobFormRef.value) {
    jobFormRef.value.clearValidate()
  }
}

const handleDialogClose = () => {
  resetJobForm()
}

// 保存方法
const handleSave = async () => {
  if (!jobFormRef.value) return

  try {
    await jobFormRef.value.validate()
    saveLoading.value = true

    let response
    if (jobForm.id) {
      // 编辑岗位
      response = await updateJob(jobForm.id, jobForm)
    } else {
      // 创建岗位
      response = await createJob(jobForm)
    }

    if (response.success) {
      ElMessage.success(jobForm.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadJobList()
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

// 状态更新和删除方法
const publishJob = async (row) => {
  try {
    await ElMessageBox.confirm('确定要发布这个岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await updateJobStatus(row.id, 2) // 2表示已发布
    if (response.success) {
      ElMessage.success('发布成功')
      loadJobList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('发布失败:', error)
      ElMessage.error('发布失败')
    }
  }
}

const closeJob = async (row) => {
  try {
    await ElMessageBox.confirm('确定要关闭这个岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await updateJobStatus(row.id, 3) // 3表示已关闭
    if (response.success) {
      ElMessage.success('关闭成功')
      loadJobList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('关闭失败:', error)
      ElMessage.error('关闭失败')
    }
  }
}

const republishJob = async (row) => {
  try {
    await ElMessageBox.confirm('确定要重新发布这个岗位吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await updateJobStatus(row.id, 2) // 2表示已发布
    if (response.success) {
      ElMessage.success('重新发布成功')
      loadJobList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重新发布失败:', error)
      ElMessage.error('重新发布失败')
    }
  }
}

const handleDeleteJob = async (row) => {
  try {
    await ElMessageBox.confirm('确定要归档这个岗位吗？归档后历史数据仍会保留。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await deleteJob(row.id)
    if (response.success) {
      ElMessage.success('归档成功')
      loadJobList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('归档失败:', error)
      ElMessage.error('归档失败')
    }
  }
}

// 分页方法
const handleCurrentChange = (pageNum) => {
  pagination.pageNum = pageNum
  loadJobList()
}

// 初始化
onMounted(() => {
  loadJobList()
})
</script>

<style scoped>
.job-management {
  padding: 20px;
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

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
