<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
      <div class="logo">
        <h2 v-if="!isCollapse">人力资源招聘系统</h2>
        <h2 v-else>H</h2>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <!-- HR菜单 -->
        <template v-if="userType === 0">
          <el-menu-item index="/hr/dashboard">
            <el-icon><House /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>

          <el-menu-item index="/hr/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>

          <el-menu-item index="/hr/jobs">
            <el-icon><Briefcase /></el-icon>
            <span>岗位管理</span>
          </el-menu-item>

          <el-menu-item index="/hr/resumes">
            <el-icon><Document /></el-icon>
            <span>简历管理</span>
          </el-menu-item>

          <el-menu-item index="/hr/interviews">
            <el-icon><ChatDotRound /></el-icon>
            <span>面试管理</span>
          </el-menu-item>

          <el-menu-item index="/hr/offers">
            <el-icon><Check /></el-icon>
            <span>录用管理</span>
          </el-menu-item>

          <el-menu-item index="/hr/statistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>统计报表</span>
          </el-menu-item>
        </template>
        
        <!-- 应聘者菜单 -->
        <template v-else>
          <el-menu-item index="/candidate/dashboard">
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </el-menu-item>

          <el-menu-item index="/candidate/jobs">
            <el-icon><Search /></el-icon>
            <span>职位列表</span>
          </el-menu-item>

          <el-menu-item index="/candidate/applications">
            <el-icon><List /></el-icon>
            <span>我的申请</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="header">
        <div class="header-left">
          <el-button
            link
            @click="toggleCollapse"
            class="collapse-btn"
          >
            <el-icon><Fold v-if="!isCollapse" /><Expand v-else /></el-icon>
          </el-button>
          
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userInfo.name || '用户' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 主要内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  House, User, Fold, Expand, ArrowDown, Briefcase, Document,
  ChatDotRound, Check, DataAnalysis, Search, List
} from '@element-plus/icons-vue'
import { logout } from '../api/user'

const route = useRoute()
const router = useRouter()

// 响应式数据
const isCollapse = ref(false)
const userType = ref(parseInt(localStorage.getItem('userType') || '1'))
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

// 计算属性
const activeMenu = computed(() => route.path)
const currentPageTitle = computed(() => route.meta.title || '页面')

// 方法
const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = async (command) => {
  switch (command) {
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        try {
          await logout()
        } catch (error) {
          console.warn('服务端登出失败，继续清理本地登录状态:', error)
        }
        
        // 清除本地存储
        localStorage.removeItem('authToken')
        localStorage.removeItem('userType')
        localStorage.removeItem('userId')
        localStorage.removeItem('userInfo')
        
        // 跳转到登录页
        router.push('/login')
        ElMessage.success('退出登录成功')
      } catch {
        // 用户取消
      }
      break
  }
}

onMounted(() => {
  // 组件挂载时的初始化逻辑
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4b;
  color: white;
  margin-bottom: 10px;
}

.logo h2 {
  margin: 0;
  font-size: 20px;
  font-weight: bold;
}

.header {
  background-color: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.collapse-btn {
  font-size: 18px;
  color: #606266;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  color: #606266;
}

.main-content {
  background-color: #f5f5f5;
  padding: 20px;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

/* Element Plus 菜单样式覆盖 */
:deep(.el-menu) {
  border-right: none;
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
}

:deep(.el-menu-item:hover) {
  background-color: #263445 !important;
}

:deep(.el-menu-item.is-active) {
  background-color: rgba(64, 158, 255, 0.1) !important;
  border-left: 4px solid #409EFF;
  position: relative;
}
</style>
