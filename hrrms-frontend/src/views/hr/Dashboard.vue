<template>
  <div class="dashboard">
    <h1>HR管理仪表盘</h1>
    
    <el-card class="welcome-card">
      <h2>欢迎使用HRRMS系统</h2>
      <p>这是一个基础的人力资源招聘管理系统</p>
    </el-card>

    <!-- 快捷操作 -->
    <el-card class="quick-actions" header="快捷操作">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-button type="primary" size="large" @click="goToPage('/hr/users')">
            <el-icon><User /></el-icon>
            用户管理
          </el-button>
        </el-col>
        <el-col :span="4">
          <el-button type="success" size="large" @click="goToPage('/hr/jobs')">
            <el-icon><Briefcase /></el-icon>
            岗位管理
          </el-button>
        </el-col>
        <el-col :span="4">
          <el-button type="info" size="large" @click="goToPage('/hr/resumes')">
            <el-icon><Document /></el-icon>
            简历管理
          </el-button>
        </el-col>
        <el-col :span="4">
          <el-button type="warning" size="large" @click="goToPage('/hr/interviews')">
            <el-icon><ChatDotRound /></el-icon>
            面试管理
          </el-button>
        </el-col>
        <el-col :span="4">
          <el-button type="danger" size="large" @click="goToPage('/hr/offers')">
            <el-icon><Check /></el-icon>
            录用管理
          </el-button>
        </el-col>
        <el-col :span="4">
          <el-button type="info" size="large" @click="goToPage('/hr/statistics')">
            <el-icon><DataAnalysis /></el-icon>
            统计报表
          </el-button>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { User, Briefcase, Document, ChatDotRound, Check, DataAnalysis } from '@element-plus/icons-vue'

const router = useRouter()

// 方法
const goToPage = (path) => {
  router.push(path)
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard h1 {
  margin-bottom: 30px;
  color: #333;
}

.welcome-card {
  text-align: center;
  padding: 40px;
}

.welcome-card h2 {
  color: #409EFF;
  margin-bottom: 20px;
}

.welcome-card p {
  color: #666;
  font-size: 16px;
}

.quick-actions {
  margin-top: 30px;
}

.quick-actions .el-button {
  width: 100%;
  height: 60px;
  font-size: 16px;
}
</style>
