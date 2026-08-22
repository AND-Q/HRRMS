import { createRouter, createWebHistory } from 'vue-router'

// 路由配置
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/hr',
    name: 'HRLayout',
    component: () => import('../components/Layout.vue'),
    meta: { title: 'HR管理系统', requiresAuth: true, userType: 0 },
    children: [
      {
        path: '',
        name: 'HRDefault',
        redirect: '/hr/dashboard'
      },
      {
        path: 'dashboard',
        name: 'HRDashboard',
        component: () => import('../views/hr/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: () => import('../views/hr/UserManagement.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'jobs',
        name: 'JobManagement',
        component: () => import('../views/hr/JobManagement.vue'),
        meta: { title: '岗位管理' }
      },
      {
        path: 'resumes',
        name: 'ResumeManagement',
        component: () => import('../views/hr/ResumeManagement.vue'),
        meta: { title: '简历管理' }
      },
      {
        path: 'interviews',
        name: 'InterviewManagement',
        component: () => import('../views/hr/InterviewManagement.vue'),
        meta: { title: '面试管理' }
      },
      {
        path: 'offers',
        name: 'OfferManagement',
        component: () => import('../views/hr/OfferManagement.vue'),
        meta: { title: '录用管理' }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('../views/hr/Statistics.vue'),
        meta: { title: '统计报表' }
      }
    ]
  },
  {
    path: '/candidate',
    name: 'CandidateLayout',
    component: () => import('../components/Layout.vue'),
    meta: { title: '应聘者系统', requiresAuth: true, userType: 1 },
    children: [
      {
        path: '',
        name: 'CandidateDefault',
        redirect: '/candidate/dashboard'
      },
      {
        path: 'dashboard',
        name: 'CandidateDashboard',
        component: () => import('../views/candidate/Dashboard.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'jobs',
        name: 'JobList',
        component: () => import('../views/candidate/JobList.vue'),
        meta: { title: '职位列表' }
      },
      {
        path: 'applications',
        name: 'Applications',
        component: () => import('../views/candidate/Applications.vue'),
        meta: { title: '我的申请' }
      },
      {
        path: 'resume-upload',
        name: 'CandidateResumeUpload',
        component: () => import('../views/candidate/CandidateResumeUpload.vue'),
        meta: { title: '上传简历' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 简化的路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 人力资源招聘管理系统` : '人力资源招聘管理系统'
  
  // 简化的权限检查
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('authToken')
    const userType = localStorage.getItem('userType')

    if (!token || userType === null) {
      next('/login')
      return
    }
    
    // 检查用户类型权限
    if (to.meta.userType !== undefined && parseInt(userType || '0') !== to.meta.userType) {
      // 权限不足，跳转到对应的首页
      if (parseInt(userType || '0') === 0) {
        next('/hr')
      } else {
        next('/candidate')
      }
      return
    }
  }
  
  next()
})

export default router
