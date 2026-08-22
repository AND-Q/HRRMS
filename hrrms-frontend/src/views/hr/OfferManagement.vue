<template>
  <div class="offer-management">
    <div class="page-header">
      <h1>录用管理</h1>
      <el-button type="primary" @click="showAddDialog">
        <el-icon>
          <Plus/>
        </el-icon>
        新增录用
      </el-button>
    </div>

    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="应聘者姓名">
          <el-input v-model="searchForm.candidateName" placeholder="请输入应聘者姓名" clearable style="width: 150px"/>
        </el-form-item>
        <el-form-item label="录用状态">
          <el-select v-model="searchForm.offerStatus" placeholder="请选择录用状态" clearable style="width: 120px">
            <el-option label="待确认" :value="0"/>
            <el-option label="已接受" :value="1"/>
            <el-option label="已拒绝" :value="2"/>
          </el-select>
        </el-form-item>
        <el-form-item label="合同签署">
          <el-select v-model="searchForm.contractSigned" placeholder="请选择合同状态" clearable style="width: 120px">
            <el-option label="未签署" :value="0"/>
            <el-option label="已签署" :value="1"/>
          </el-select>
        </el-form-item>
        <el-form-item label="入职材料">
          <el-select v-model="searchForm.documentsSubmitted" placeholder="请选择材料状态" clearable style="width: 150px">
            <el-option label="未提交" :value="0"/>
            <el-option label="已提交" :value="1"/>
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
      <el-table :data="offerList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80"/>
        <el-table-column prop="candidateName" label="应聘者" width="120"/>
        <el-table-column prop="jobTitle" label="录用岗位" width="150"/>
        <el-table-column prop="idCard" label="身份证号" width="180"/>
        <el-table-column prop="salary" label="录用薪资" width="120">
          <template #default="{ row }">
            ¥{{ row.salary }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="入职日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.startDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="offerStatus" label="录用状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getOfferStatusType(row.offerStatus)">
              {{ getOfferStatusText(row.offerStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contractSigned" label="合同签署" width="100">
          <template #default="{ row }">
            <el-tag :type="row.contractSigned === 1 ? 'success' : 'warning'">
              {{ row.contractSigned === 1 ? '已签署' : '未签署' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="documentsSubmitted" label="入职材料" width="100">
          <template #default="{ row }">
            <el-tag :type="row.documentsSubmitted === 1 ? 'success' : 'warning'">
              {{ row.documentsSubmitted === 1 ? '已提交' : '未提交' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-dropdown size="small" style="margin-left: 5px">
              <el-button type="success" size="small">
                状态更新<el-icon class="el-icon--right"><arrow-down /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="handleStatusUpdate(row, 'offer')">录用状态</el-dropdown-item>
                  <el-dropdown-item @click="handleStatusUpdate(row, 'contract')">合同签署</el-dropdown-item>
                  <el-dropdown-item @click="handleStatusUpdate(row, 'documents')">入职材料</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" size="small" @click="handleDelete(row)" style="margin-left: 5px">删除</el-button>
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
      <el-form ref="offerFormRef" :model="offerForm" :rules="offerRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="面试记录" prop="offerId">
              <el-select v-model="offerForm.offerId" placeholder="请选择面试记录" filterable>
                <el-option
                    v-for="interview in interviewOptions"
                    :key="interview.id"
                    :label="`${interview.candidateName} - ${interview.jobTitle}`"
                    :value="interview.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="offerForm.idCard" placeholder="请输入身份证号"/>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="录用薪资" prop="salary">
              <el-input-number v-model="offerForm.salary" :min="0.01" :precision="2" placeholder="录用薪资(元)"/>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期" prop="startDate">
              <el-date-picker
                  v-model="offerForm.startDate"
                  type="date"
                  placeholder="请选择入职日期"
                  style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20" v-if="offerForm.id">
          <el-col :span="8">
            <el-form-item label="录用状态" prop="offerStatus">
              <el-tag :type="getOfferStatusType(offerForm.offerStatus)">
                {{ getOfferStatusText(offerForm.offerStatus) }}
              </el-tag>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="合同签署" prop="contractSigned">
              <el-tag :type="offerForm.contractSigned === 1 ? 'success' : 'info'">
                {{ offerForm.contractSigned === 1 ? '已签署' : '未签署' }}
              </el-tag>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="入职材料" prop="documentsSubmitted">
              <el-tag :type="offerForm.documentsSubmitted === 1 ? 'success' : 'info'">
                {{ offerForm.documentsSubmitted === 1 ? '已提交' : '未提交' }}
              </el-tag>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 状态更新对话框 -->
    <el-dialog
      v-model="statusDialogVisible"
      :title="statusDialogTitle"
      width="400px"
    >
      <el-form :model="statusForm" label-width="100px">
        <el-form-item :label="statusForm.label">
          <el-select v-model="statusForm.value" placeholder="请选择状态" style="width: 100%">
            <el-option
              v-for="option in statusForm.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="statusDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleStatusSave" :loading="statusSaveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {ref, reactive, onMounted} from 'vue'
import {ElMessage, ElMessageBox} from 'element-plus'
import {Plus, ArrowDown} from '@element-plus/icons-vue'
import {
  getOfferList,
  createOffer,
  getOfferDetail,
  updateOffer,
  deleteOffer,
  updateOfferStatus,
  updateContractStatus,
  updateDocumentsStatus,
  getPassedInterviews
} from '../../api/offer'

// 响应式数据
const loading = ref(false)
const saveLoading = ref(false)
const statusSaveLoading = ref(false)
const dialogVisible = ref(false)
const statusDialogVisible = ref(false)
const dialogTitle = ref('新增录用')
const statusDialogTitle = ref('状态更新')
const offerFormRef = ref()

const searchForm = reactive({
  candidateName: '',
  offerStatus: null,
  contractSigned: null,
  documentsSubmitted: null
})

const offerList = ref([])
const interviewOptions = ref([])

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const offerForm = reactive({
  id: null,
  offerId: null,
  idCard: '',
  salary: null,
  startDate: null,
  offerStatus: 0,
  contractSigned: 0,
  documentsSubmitted: 0
})

const statusForm = reactive({
  id: null,
  type: '',
  value: null,
  label: '',
  options: []
})

const offerRules = {
  offerId: [{required: true, message: '请选择面试记录', trigger: 'change'}],
  idCard: [
    {required: true, message: '请输入身份证号', trigger: 'blur'},
    {
      pattern: /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\d{3}[0-9Xx]$/,
      message: '请输入正确的身份证号格式',
      trigger: 'blur'
    }
  ],
  salary: [{required: true, message: '请输入录用薪资', trigger: 'blur'}],
  startDate: [{required: true, message: '请选择入职日期', trigger: 'change'}]
}

// 方法
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString()
}

const getOfferStatusType = (status) => {
  const types = {0: 'warning', 1: 'success', 2: 'danger'}
  return types[status] || 'info'
}

const getOfferStatusText = (status) => {
  const texts = {0: '待确认', 1: '已接受', 2: '已拒绝'}
  return texts[status] || '未知'
}

const loadOfferList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...searchForm
    }
    const response = await getOfferList(params)
    if (response.code === 200) {
      offerList.value = response.data.list || []
      pagination.total = response.data.total || 0
    }
  } catch (error) {
    console.error('加载录用列表失败:', error)
    ElMessage.error('加载录用列表失败')
  } finally {
    loading.value = false
  }
}

const loadInterviewOptions = async () => {
  try {
    const response = await getPassedInterviews()
    if (response.code === 200) {
      interviewOptions.value = response.data.list || []
    }
  } catch (error) {
    console.error('加载面试选项失败:', error)
    ElMessage.error('加载面试选项失败')
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  loadOfferList()
}

const handleReset = () => {
  Object.assign(searchForm, {
    candidateName: '',
    offerStatus: null,
    contractSigned: null,
    documentsSubmitted: null
  })
  handleSearch()
}

const showAddDialog = () => {
  dialogTitle.value = '新增录用'
  resetOfferForm()
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑录用'
  Object.assign(offerForm, row)
  if (row.startDate) {
    offerForm.startDate = new Date(row.startDate)
  }
  dialogVisible.value = true
}

const resetOfferForm = () => {
  Object.assign(offerForm, {
    id: null,
    offerId: null,
    idCard: '',
    salary: null,
    startDate: null,
    offerStatus: 0,
    contractSigned: 0,
    documentsSubmitted: 0
  })
  if (offerFormRef.value) {
    offerFormRef.value.clearValidate()
  }
}

const handleDialogClose = () => {
  resetOfferForm()
}

const handleSave = async () => {
  if (!offerFormRef.value) return

  try {
    await offerFormRef.value.validate()
    saveLoading.value = true

    let response
    const payload = {
      id: offerForm.id,
      offerId: offerForm.offerId,
      idCard: offerForm.idCard,
      salary: offerForm.salary,
      startDate: offerForm.startDate
    }
    if (offerForm.id) {
      response = await updateOffer(payload)
    } else {
      response = await createOffer(payload)
    }

    if (response.code === 200) {
      ElMessage.success(offerForm.id ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadOfferList()
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个录用记录吗？删除后不可恢复！', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response = await deleteOffer(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadOfferList()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const handleCurrentChange = (pageNum) => {
  pagination.pageNum = pageNum
  loadOfferList()
}

// 状态更新相关方法
const handleStatusUpdate = (row, type) => {
  statusForm.id = row.id
  statusForm.type = type

  switch (type) {
    case 'offer':
      statusDialogTitle.value = '更新录用状态'
      statusForm.label = '录用状态'
      statusForm.value = row.offerStatus
      statusForm.options = row.offerStatus === 0 ? [
        { label: '已接受', value: 1 },
        { label: '已拒绝', value: 2 }
      ] : []
      break
    case 'contract':
      statusDialogTitle.value = '更新合同签署状态'
      statusForm.label = '合同签署'
      statusForm.value = row.contractSigned
      statusForm.options = row.offerStatus === 1 && row.contractSigned === 0 ? [
        { label: '已签署', value: 1 }
      ] : []
      break
    case 'documents':
      statusDialogTitle.value = '更新入职材料状态'
      statusForm.label = '入职材料'
      statusForm.value = row.documentsSubmitted
      statusForm.options = row.offerStatus === 1 && row.documentsSubmitted === 0 ? [
        { label: '已提交', value: 1 }
      ] : []
      break
  }

  if (statusForm.options.length === 0) {
    ElMessage.warning('当前状态不能继续变更')
    return
  }
  statusForm.value = statusForm.options[0].value
  statusDialogVisible.value = true
}

const handleStatusSave = async () => {
  if (statusForm.value === null) {
    ElMessage.warning('请选择状态')
    return
  }

  statusSaveLoading.value = true
  try {
    let response
    switch (statusForm.type) {
      case 'offer':
        response = await updateOfferStatus(statusForm.id, statusForm.value)
        break
      case 'contract':
        response = await updateContractStatus(statusForm.id, statusForm.value)
        break
      case 'documents':
        response = await updateDocumentsStatus(statusForm.id, statusForm.value)
        break
    }

    if (response.code === 200) {
      ElMessage.success('状态更新成功')
      statusDialogVisible.value = false
      loadOfferList()
    }
  } catch (error) {
    console.error('状态更新失败:', error)
    ElMessage.error('状态更新失败')
  } finally {
    statusSaveLoading.value = false
  }
}

onMounted(() => {
  loadOfferList()
  loadInterviewOptions()
})
</script>

<style scoped>
.offer-management {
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
