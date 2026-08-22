<template>
  <div class="interview-management">
    <div class="page-header">
      <h1>面试管理</h1>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        安排面试
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="应聘者">
          <el-input v-model="searchForm.candidateName" placeholder="请输入应聘者姓名" clearable style="width: 150px;"/>
        </el-form-item>
        <el-form-item label="面试官">
          <el-input v-model="searchForm.interviewer" placeholder="请输入面试官姓名" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="面试地点">
          <el-input v-model="searchForm.interviewLocation" placeholder="请输入面试地点" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="面试状态">
          <el-select v-model="searchForm.interviewStatus" placeholder="请选择面试状态" clearable style="width: 100px;">
            <el-option label="待面试" :value="0" />
            <el-option label="已面试" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="面试结果">
          <el-select
            v-model="searchForm.interviewResult"
            placeholder="请选择面试结果"
            clearable
            :disabled="searchForm.interviewStatus === 0"
            style="width: 100px;"
          >
            <el-option label="不通过" :value="0" />
            <el-option label="通过" :value="1" />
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
      <el-table :data="interviewList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="candidateName" label="应聘者" width="120" />
        <el-table-column prop="jobTitle" label="应聘岗位" width="150" />
        <el-table-column prop="interviewer" label="面试官" width="120" />
        <el-table-column prop="interviewerPhone" label="面试官电话" width="130" />
        <el-table-column prop="interviewTime" label="面试时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.interviewTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="interviewLocation" label="面试地点" width="120" />
        <el-table-column prop="interviewStatus" label="面试状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.interviewStatus === 0 ? 'warning' : 'success'">
              {{ row.interviewStatus === 0 ? '待面试' : '已面试' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="interviewResult" label="面试结果" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.interviewStatus === 1" :type="row.interviewResult === 1 ? 'success' : 'danger'">
              {{ row.interviewResult === 1 ? '通过' : '不通过' }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="success" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
      <el-form ref="interviewFormRef" :model="interviewForm" :rules="interviewRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="简历" prop="resumeId">
              <el-select v-model="interviewForm.resumeId" placeholder="请选择简历" filterable>
                <el-option
                  v-for="resume in resumeOptions"
                  :key="resume.id"
                  :label="`${resume.candidateName} - ${resume.phone}`"
                  :value="resume.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位" prop="positionId">
              <el-select v-model="interviewForm.positionId" placeholder="请选择岗位" filterable>
                <el-option
                  v-for="job in jobOptions"
                  :key="job.id"
                  :label="`${job.jobTitle} - ${job.departmentName}`"
                  :value="job.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面试官" prop="interviewerId">
              <el-select v-model="interviewForm.interviewerId" placeholder="请选择面试官" filterable>
                <el-option
                  v-for="interviewer in interviewerOptions"
                  :key="interviewer.id"
                  :label="interviewer.name"
                  :value="interviewer.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="面试时间" prop="interviewTime">
              <el-date-picker
                v-model="interviewForm.interviewTime"
                type="datetime"
                placeholder="请选择面试时间"
                format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DDTHH:mm:ss"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面试地点" prop="interviewLocation">
              <el-input v-model="interviewForm.interviewLocation" placeholder="请输入面试地点" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" v-if="interviewForm.id">
          <el-col :span="12">
            <el-form-item label="面试状态" prop="interviewStatus">
              <el-select v-model="interviewForm.interviewStatus" placeholder="请选择面试状态" style="width: 100%;">
                <el-option label="待面试" :value="0" />
                <el-option label="已面试" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="interviewForm.interviewStatus === 1">
            <el-form-item label="面试结果" prop="interviewResult">
              <el-select v-model="interviewForm.interviewResult" placeholder="请选择面试结果" style="width: 100%;">
                <el-option label="不通过" :value="0" />
                <el-option label="通过" :value="1" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="面试评价" v-if="interviewForm.id && interviewForm.interviewStatus === 1">
          <el-input
            v-model="interviewForm.comments"
            type="textarea"
            :rows="4"
            placeholder="请输入面试评价"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getInterviewList,
  createInterview,
  getInterviewDetail,
  updateInterview,
  deleteInterview
} from '../../api/interview'
import request from '../../utils/request'

// 响应式数据
const loading = ref(false)
const saveLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('安排面试')
const interviewFormRef = ref()

const searchForm = reactive({
  candidateName: '',
  interviewer: '',
  interviewLocation: '',
  interviewStatus: null,
  interviewResult: null
})

const interviewList = ref([])
const resumeOptions = ref([])
const jobOptions = ref([])
const interviewerOptions = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const interviewForm = reactive({
  id: null,
  resumeId: null,
  positionId: null,
  interviewerId: null,
  interviewTime: null,
  interviewLocation: '',
  interviewStatus: 0,
  interviewResult: null,
  comments: ''
})

const validateInterviewResult = (_rule, value, callback) => {
  if (interviewForm.interviewStatus === 1 && value !== 0 && value !== 1) {
    callback(new Error('请选择面试结果'))
    return
  }
  if (interviewForm.interviewStatus === 0 && value !== null && value !== undefined) {
    callback(new Error('待面试不能设置面试结果'))
    return
  }
  callback()
}

const interviewRules = {
  resumeId: [{ required: true, message: '请选择简历', trigger: 'change' }],
  positionId: [{ required: true, message: '请选择岗位', trigger: 'change' }],
  interviewerId: [{ required: true, message: '请选择面试官', trigger: 'change' }],
  interviewTime: [{ required: true, message: '请选择面试时间', trigger: 'change' }],
  interviewLocation: [{ required: true, message: '请输入面试地点', trigger: 'blur' }],
  interviewResult: [{ validator: validateInterviewResult, trigger: 'change' }]
}

// 方法
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString()
}

const loadInterviewList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      orderBy: 'id',
      orderDirection: 'desc',
      ...searchForm
    }
    const response = await getInterviewList(params)
    if (response.success) {
      interviewList.value = response.data.records || response.data.list || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载面试列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadResumeOptions = async () => {
  try {
    // 使用现有的简历列表接口，获取所有简历作为选项
    const response = await request.get('/resumes', {
      params: {
        pageNum: 1,
        pageSize: 100, // 获取简历选项（最大100条）
        orderBy: 'id',
        orderDirection: 'desc'
      }
    })
    if (response.success) {
      // 提取需要的字段作为下拉选项
      resumeOptions.value = (response.data.list || response.data.records || []).map(resume => ({
        id: resume.id,
        candidateName: resume.candidateName,
        phone: resume.phone
      }))
    }
  } catch (error) {
    console.error('加载简历选项失败:', error)
  }
}

const loadJobOptions = async () => {
  try {
    // 使用现有的岗位列表接口，获取已发布的岗位作为选项
    const response = await request.get('/jobs', {
      params: {
        pageNum: 1,
        pageSize: 100, // 获取岗位选项（最大100条）
        status: 2, // 只获取已发布的岗位
        orderBy: 'id',
        orderDirection: 'desc'
      }
    })
    if (response.success) {
      // 提取需要的字段作为下拉选项
      jobOptions.value = (response.data.list || response.data.records || []).map(job => ({
        id: job.id,
        jobTitle: job.jobTitle,
        departmentName: job.departmentName
      }))
    }
  } catch (error) {
    console.error('加载岗位选项失败:', error)
  }
}

const loadInterviewerOptions = async () => {
  try {
    // 获取HR用户列表作为面试官选项
    const response = await request.get('/interviews/hr-users')
    if (response.success) {
      // 提取需要的字段作为下拉选项
      interviewerOptions.value = (response.data || []).map(user => ({
        id: user.id,
        name: user.name,
        phone: user.phone
      }))
    }
  } catch (error) {
    console.error('加载面试官选项失败:', error)
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadInterviewList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    candidateName: '',
    interviewer: '',
    interviewLocation: '',
    interviewStatus: null,
    interviewResult: null
  })
  handleSearch()
}

const showAddDialog = () => {
  dialogTitle.value = '安排面试'
  resetInterviewForm()
  dialogVisible.value = true
}

const handleView = (row) => {
  dialogTitle.value = '查看面试'
  Object.assign(interviewForm, row)
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑面试'
  // 只复制需要的字段，确保interviewerId正确映射
  Object.assign(interviewForm, {
    id: row.id,
    resumeId: row.resumeId,
    positionId: row.positionId,
    interviewerId: row.interviewerId, // 使用interviewerId而不是interviewer
    interviewTime: row.interviewTime ? new Date(row.interviewTime) : null,
    interviewLocation: row.interviewLocation,
    interviewStatus: row.interviewStatus,
    interviewResult: row.interviewResult,
    comments: row.comments
  })
  dialogVisible.value = true
}

const resetInterviewForm = () => {
  Object.assign(interviewForm, {
    id: null,
    resumeId: null,
    positionId: null,
    interviewerId: null,
    interviewTime: null,
    interviewLocation: '',
    interviewStatus: 0,
    interviewResult: null,
    comments: ''
  })
  if (interviewFormRef.value) {
    interviewFormRef.value.clearValidate()
  }
}

const handleDialogClose = () => {
  resetInterviewForm()
}

const handleSave = async () => {
  if (!interviewFormRef.value) return

  try {
    await interviewFormRef.value.validate()
    saveLoading.value = true
    const payload = {
      ...interviewForm,
      interviewResult: interviewForm.interviewStatus === 0 ? null : interviewForm.interviewResult
    }

    const response = interviewForm.id
      ? await updateInterview(interviewForm.id, payload)
      : await createInterview(payload)

    if (response.success) {
      ElMessage.success(interviewForm.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadInterviewList()
    }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个面试记录吗？删除后不可恢复！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await deleteInterview(row.id)
    if (response.success) {
      ElMessage.success('删除成功')
      loadInterviewList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleCurrentChange = (pageNum) => {
  pagination.pageNum = pageNum
  loadInterviewList()
}

watch(
  () => interviewForm.interviewStatus,
  (status) => {
    if (status === 0) {
      interviewForm.interviewResult = null
      interviewForm.comments = ''
    }
    if (interviewFormRef.value) {
      interviewFormRef.value.clearValidate('interviewResult')
    }
  }
)

watch(
  () => searchForm.interviewStatus,
  (status) => {
    if (status === 0) {
      searchForm.interviewResult = null
    }
  }
)

onMounted(() => {
  loadInterviewList()
  loadResumeOptions()
  loadJobOptions()
  loadInterviewerOptions()
})
</script>

<style scoped>
.interview-management {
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
