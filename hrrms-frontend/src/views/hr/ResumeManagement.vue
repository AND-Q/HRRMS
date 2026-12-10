<template>
  <div class="resume-management">
    <div class="page-header">
      <h1>简历管理</h1>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="应聘者姓名">
          <el-input v-model="searchForm.candidateName" placeholder="请输入应聘者姓名" clearable />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="searchForm.phone" placeholder="请输入联系电话" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区域 -->
    <el-card class="table-card">
      <el-table :data="resumeList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="candidateName" label="应聘者姓名" min-width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column prop="educationBackground" label="教育背景" min-width="150" show-overflow-tooltip />
        <el-table-column prop="workExperience" label="工作经验" min-width="200" show-overflow-tooltip />
        <el-table-column prop="skills" label="技能描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <!-- 未解析状态或解析中状态：显示解析按钮 -->
            <template v-if="row.parseStatus === 0 || row.parseStatus === 1">
              <el-button
                type="primary"
                size="small"
                @click="handleParse(row)"
                :loading="parsingIds.includes(row.id) || row.parseStatus === 1"
                :disabled="row.parseStatus === 1"
              >
                {{ row.parseStatus === 1 || parsingIds.includes(row.id) ? 'AI解析中' : '解析' }}
              </el-button>
            </template>

            <!-- 已解析状态：显示操作按钮 -->
            <template v-else>
              <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
              <el-button type="success" size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button type="info" size="small" @click="handleDownload(row)">下载</el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="pagination.total"
          :page-size="pagination.size"
          :current-page="pagination.current"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>



    <!-- 查看/编辑简历对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="detailDialogTitle"
      width="800px"
      @close="handleDetailDialogClose"
    >
      <el-form ref="resumeFormRef" :model="resumeForm" :rules="resumeRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="应聘者姓名" prop="candidateName">
              <el-input v-model="resumeForm.candidateName" :disabled="!isEditing" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="resumeForm.phone" :disabled="!isEditing" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="教育背景" prop="educationBackground">
          <el-input
            v-model="resumeForm.educationBackground"
            type="textarea"
            :rows="3"
            :disabled="!isEditing"
            placeholder="请输入教育背景"
          />
        </el-form-item>
        
        <el-form-item label="工作经验" prop="workExperience">
          <el-input
            v-model="resumeForm.workExperience"
            type="textarea"
            :rows="4"
            :disabled="!isEditing"
            placeholder="请输入工作经验"
          />
        </el-form-item>
        
        <el-form-item label="技能描述" prop="skills">
          <el-input
            v-model="resumeForm.skills"
            type="textarea"
            :rows="3"
            :disabled="!isEditing"
            placeholder="请输入技能描述"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="detailDialogVisible = false">取消</el-button>
        <el-button v-if="!isEditing" type="primary" @click="isEditing = true">编辑</el-button>
        <el-button v-if="isEditing" type="primary" @click="handleSaveResume" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import {
  getResumeList,
  parseResumeFile,
  getResumeParseStatus,
  updateResume,
  deleteResume,
  downloadResumeFile
} from '../../api/resume'
import request from '../../utils/request'

// 响应式数据
const loading = ref(false)
const saveLoading = ref(false)
const detailDialogVisible = ref(false)
const detailDialogTitle = ref('查看简历')
const isEditing = ref(false)
const resumeFormRef = ref()
const parsingIds = ref([]) // 正在解析的简历ID列表
const parseTimers = new Map()

const searchForm = reactive({
  candidateName: '',
  phone: ''
})

const resumeList = ref([])

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const resumeForm = reactive({
  id: null,
  candidateName: '',
  phone: '',
  educationBackground: '',
  workExperience: '',
  skills: ''
})

const resumeRules = {
  candidateName: [{ required: true, message: '请输入应聘者姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

// 方法
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString()
}

const loadResumeList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.current,
      pageSize: pagination.size,
      ...searchForm
    }
    const response = await getResumeList(params)
    if (response.success) {
      resumeList.value = response.data.list || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载简历列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadResumeList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    candidateName: '',
    phone: ''
  })
  handleSearch()
}





const handleView = (row) => {
  detailDialogTitle.value = '查看简历'
  isEditing.value = false
  Object.assign(resumeForm, row)
  detailDialogVisible.value = true
}

const handleEdit = (row) => {
  detailDialogTitle.value = '编辑简历'
  isEditing.value = true
  Object.assign(resumeForm, row)
  detailDialogVisible.value = true
}

const handleDetailDialogClose = () => {
  isEditing.value = false
  resetResumeForm()
}

const resetResumeForm = () => {
  Object.assign(resumeForm, {
    id: null,
    candidateName: '',
    phone: '',
    educationBackground: '',
    workExperience: '',
    skills: ''
  })
  if (resumeFormRef.value) {
    resumeFormRef.value.clearValidate()
  }
}

const handleSaveResume = async () => {
  if (!resumeFormRef.value) return
  
  try {
    await resumeFormRef.value.validate()
    saveLoading.value = true
    
    const response = await updateResume(resumeForm.id, resumeForm)
    if (response.success) {
      ElMessage.success('保存成功')
      detailDialogVisible.value = false
      loadResumeList()
    }
  } catch (error) {
    console.error('保存失败:', error)
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这份简历吗？删除后不可恢复！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const response = await deleteResume(row.id)
    if (response.success) {
      ElMessage.success('删除成功')
      loadResumeList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleDownload = async (row) => {
  try {
    // ElMessage.info('开始下载简历文件...')
    console.log('开始下载简历:', row.id, row.originalFilename)

    // 调用下载API
    const response = await downloadResumeFile(row.id)
    console.log('API响应:', response)

    // 当responseType为blob时，response.data是Blob对象
    const blob = response.data || response
    console.log('Blob对象:', blob, 'Type:', typeof blob, 'Size:', blob.size)

    if (!blob || blob.size === 0) {
      throw new Error('文件内容为空')
    }

    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.originalFilename || `简历_${row.candidateName || row.id}.pdf`
    console.log('下载文件名:', link.download)

    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)

    ElMessage.success('下载完成')
  } catch (error) {
    console.error('下载失败详情:', error)
    console.error('错误类型:', error.constructor.name)
    console.error('错误消息:', error.message)
    if (error.response) {
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
    }
    ElMessage.error(`下载失败: ${error.message || '请重试'}`)
  }
}

const stopPolling = (resumeId) => {
  const timer = parseTimers.get(resumeId)
  if (timer) {
    clearInterval(timer)
    parseTimers.delete(resumeId)
  }
}

const finishParsing = (resumeId) => {
  stopPolling(resumeId)
  parsingIds.value = parsingIds.value.filter(id => id !== resumeId)
}

const startPolling = (resumeId) => {
  let count = 0
  const timer = setInterval(async () => {
    count += 1
    try {
      const response = await getResumeParseStatus(resumeId)
      const task = response.data || {}
      if (task.status === 'SUCCEEDED') {
        finishParsing(resumeId)
        ElMessage.success('AI解析完成！')
        loadResumeList()
        return
      }
      if (task.status === 'FAILED' || task.status === 'DEAD') {
        finishParsing(resumeId)
        ElMessage.error(task.errorMessage || 'AI解析失败，请查看任务状态')
        loadResumeList()
        return
      }
      if (count >= 40) {
        finishParsing(resumeId)
        ElMessage.warning('解析时间较长，请稍后刷新列表查看结果')
        loadResumeList()
      }
    } catch (error) {
      // 404 等瞬时错误继续轮询；网络持续失败时由次数上限兜底
      if (count >= 40) {
        finishParsing(resumeId)
        ElMessage.error('查询解析状态失败，请稍后刷新列表')
      }
    }
  }, 1500)
  parseTimers.set(resumeId, timer)
}

const handleParse = async (row) => {
  let polling = false
  try {
    if (parsingIds.value.includes(row.id)) {
      return
    }
    parsingIds.value.push(row.id)
    ElMessage.info('解析任务已提交，正在处理...')

    const response = await parseResumeFile(row.id)
    const task = response.data || {}

    if (task.status === 'SUCCEEDED') {
      ElMessage.success(task.cacheHit ? '命中解析缓存，已复用结果' : 'AI解析完成！')
      loadResumeList()
      return
    }
    if (task.status === 'FAILED' || task.status === 'DEAD') {
      ElMessage.error(task.errorMessage || 'AI解析失败，请查看任务状态')
      loadResumeList()
      return
    }

    polling = true
    startPolling(row.id)
  } catch (error) {
    console.error('解析提交失败:', error)
    ElMessage.error(error.message || 'AI解析提交失败，请重试')
  } finally {
    if (!polling) {
      finishParsing(row.id)
    }
  }
}

const handleSizeChange = (size) => {
  pagination.size = size
  pagination.current = 1
  loadResumeList()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadResumeList()
}



onMounted(() => {
  loadResumeList()
})

onUnmounted(() => {
  parseTimers.forEach(timer => clearInterval(timer))
  parseTimers.clear()
})
</script>

<style scoped>
.resume-management {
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

/* 操作按钮样式 */
.el-table .el-button + .el-button {
  margin-left: 5px;
}

/* 表单提示样式 */
.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}


</style>
