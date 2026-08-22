<template>
  <div class="candidate-resume-upload">
    <!-- 申请岗位信息显示 -->
    <el-card v-if="fromApply && jobInfo" class="job-info-card">
      <div class="job-info">
        <el-icon class="job-icon"><office-building /></el-icon>
        <div class="job-details">
          <h4>您正在申请：{{ jobInfo.jobTitle }}</h4>
          <p>请上传您的简历以完成申请流程</p>
        </div>
      </div>
    </el-card>

    <el-card class="upload-card">
      <template #header>
        <div class="card-header">
          <h3>{{ fromApply ? '完成申请' : '上传简历' }}</h3>
          <p class="subtitle">请上传您的简历文件，系统将解析简历内容呈现给HR</p>
        </div>
      </template>

      <el-form ref="uploadFormRef" :model="uploadForm" :rules="uploadRules" label-width="100px">
        <el-form-item label="简历文件" prop="file">
          <el-upload
            ref="uploadRef"
            :auto-upload="false"
            :limit="1"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            accept=".pdf,.doc,.docx"
            drag
            class="upload-area"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              将文件拖到此处，或<em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                只能上传 PDF 文件，且不超过 10MB
              </div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>

      <div class="upload-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" :loading="uploadLoading" @click="handleUpload">
          {{ uploadLoading ? '上传中...' : '上传简历' }}
        </el-button>
      </div>
    </el-card>

    <!-- 上传成功提示 -->
    <el-card v-if="uploadSuccess" class="success-card">
      <div class="success-content">
        <el-icon class="success-icon" color="#67C23A"><check /></el-icon>
        <h3>简历上传成功！</h3>
        <p>您的简历已成功上传到系统中。</p>

        <div class="success-actions">
          <el-button @click="handleBackToJobs">返回职位列表</el-button>
          <el-button type="primary" @click="handleUploadAnother">上传其他简历</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, getCurrentInstance, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled, Check, OfficeBuilding } from '@element-plus/icons-vue'
import { uploadResumeFile } from '../../api/resume'
import { getJobDetail } from '../../api/job'

const { proxy } = getCurrentInstance()

// 响应式数据
const uploadFormRef = ref()
const uploadRef = ref()
const uploadLoading = ref(false)
const uploadSuccess = ref(false)

// 申请流程相关数据
const fromApply = ref(false)
const jobInfo = ref(null)

// 表单数据
const uploadForm = reactive({
  file: null
})

// 表单验证规则
const uploadRules = {
  file: [{ required: true, message: '请选择简历文件', trigger: 'change' }]
}

// 文件选择处理
const handleFileChange = (file) => {
  uploadForm.file = file.raw
}

// 文件移除处理
const handleFileRemove = () => {
  uploadForm.file = null
}

// 上传处理
const handleUpload = async () => {
  if (!uploadFormRef.value) return

  try {
    await uploadFormRef.value.validate()
    uploadLoading.value = true

    // 获取当前用户ID（request拦截器会自动添加到请求头）
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('用户信息获取失败，请重新登录')
      return
    }

    const formData = new FormData()
    formData.append('file', uploadForm.file)
    formData.append('candidateId', userId) // 应聘者上传时candidateId就是自己的用户ID

    // 如果是从申请流程来的，添加jobId
    if (fromApply.value) {
      if (!jobInfo.value || !jobInfo.value.id) {
        ElMessage.error('岗位信息无效，请重新选择岗位')
        return
      }
      formData.append('jobId', jobInfo.value.id)
    }

    const response = await uploadResumeFile(formData)

    if (response.code === 200) {
      ElMessage.success('简历上传成功')
      uploadSuccess.value = true
    }
  } catch (error) {
    console.error('上传失败:', error)
    ElMessage.error(error.message || '上传失败，请重试')
  } finally {
    uploadLoading.value = false
  }
}

// 取消处理
const handleCancel = () => {
  proxy.$router.go(-1)
}

// 返回职位列表
const handleBackToJobs = () => {
  proxy.$router.push('/candidate/jobs')
}

// 上传其他简历
const handleUploadAnother = () => {
  uploadSuccess.value = false
  uploadForm.file = null
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

// 初始化页面数据
const initPageData = async () => {
  const route = proxy.$route

  // 检查是否从申请流程跳转过来
  if (route.query.from === 'apply') {
    const jobId = Number(route.query.jobId)
    if (!Number.isInteger(jobId) || jobId <= 0) {
      ElMessage.error('岗位信息无效，请重新选择岗位')
      proxy.$router.replace('/candidate/jobs')
      return
    }

    fromApply.value = true
    try {
      const response = await getJobDetail(jobId)
      const job = response.data
      if (!job || job.status !== 2) {
        ElMessage.error('该岗位暂不可投递')
        proxy.$router.replace('/candidate/jobs')
        return
      }
      jobInfo.value = job
    } catch (error) {
      console.error('获取岗位信息失败:', error)
      proxy.$router.replace('/candidate/jobs')
    }
  }
}

// 页面挂载时初始化
onMounted(() => {
  initPageData()
})
</script>

<style scoped>
.candidate-resume-upload {
  max-width: 600px;
  margin: 20px auto;
  padding: 20px;
}

.job-info-card {
  margin-bottom: 20px;
  border: 2px solid #409eff;
}

.job-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.job-icon {
  font-size: 32px;
  color: #409eff;
}

.job-details h4 {
  margin: 0 0 5px 0;
  color: #303133;
  font-size: 16px;
}

.job-details p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.upload-card {
  margin-bottom: 20px;
}

.card-header {
  text-align: center;
}

.card-header h3 {
  margin: 0 0 10px 0;
  color: #303133;
}

.subtitle {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.upload-area {
  width: 100%;
}

.upload-actions {
  text-align: center;
  margin-top: 20px;
}

.success-card {
  border: 2px solid #67C23A;
}

.success-content {
  text-align: center;
  padding: 20px;
}

.success-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.success-content h3 {
  color: #67C23A;
  margin: 0 0 10px 0;
}

.success-content p {
  color: #606266;
  margin: 0 0 20px 0;
}

.success-actions {
  margin-top: 20px;
}

.success-actions .el-button + .el-button {
  margin-left: 10px;
}
</style>
