import { createRouter, createWebHistory } from 'vue-router'

// 基础组件直接导入
import Login from '../views/auth/Login.vue'
import Register from '../views/auth/Register.vue'
import ForgotPassword from '../views/auth/ForgotPassword.vue'
import Model from '../views/model.vue'

const routes = [
    {
        path: '/',
        redirect: '/model'
    },
    {
        path: '/login',
        name: 'Login',
        component: Login
    },
    {
        path: '/register',
        name: 'Register',
        component: Register
    },
    {
        path: '/forgot-password',
        name: 'ForgotPassword',
        component: ForgotPassword
    },
    {
        path: '/help',
        name: 'Help',
        component: () => import('../views/Help.vue')
    },
    {
        path: '/faq',
        name: 'FAQ',
        component: () => import('../views/FAQ.vue')
    },
    {
        path: '/feedback',
        name: 'Feedback',
        component: () => import('../views/Feedback.vue')
    },
  {
    path: '/about',
    name: 'AboutIndex',
    component: () => import('../views/AboutIndex.vue'),
    children: [
      {
        path: 'platform',
        name: 'Platform',
        component: () => import('../views/about/Platform.vue')
      },
      {
        path: 'features',
        name: 'Features',
        component: () => import('../views/Features.vue')
      },
      {
        path: 'team',
        name: 'Team',
        component: () => import('../views/about/Team.vue')
      }
    ]
  },
  {
    path: '/support',
    name: 'SupportIndex',
    component: () => import('../views/SupportIndex.vue'),
    children: [
      {
        path: 'help',
        name: 'Help',
        component: () => import('../views/Help.vue')
      },
      {
        path: 'faq',
        name: 'FAQ',
        component: () => import('../views/FAQ.vue')
      },
      {
        path: 'feedback',
        name: 'Feedback',
        component: () => import('../views/Feedback.vue')
      },
      {
        path: 'about',
        name: 'About',
        component: () => import('../views/support/About.vue')
      },
      {
        path: 'privacy',
        name: 'Privacy',
        component: () => import('../views/support/Privacy.vue')
      },
      {
        path: 'terms',
        name: 'Terms',
        component: () => import('../views/support/Terms.vue')
      }
    ]
  },
  {
    path: '/model',
    name: 'Model',
    component: Model
  },
    {
        path: '/instructor',
        name: 'Instructor',
        component: () => import('../views/user/Instructor.vue')
    },
    {
        path: '/admin',
        name: 'Admin',
        component: () => import('../views/admin/Admin.vue')
    },
    {
        path: '/upload',
        name: 'FileUpload',
        component: () => import('../views/admin/FileUploadPage.vue')
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 简单的路由守卫优化
router.beforeEach((to, from, next) => {
  // 添加页面切换状态
  if (typeof document !== 'undefined') {
    document.body.classList.add('page-transitioning')
  }
  next()
})

router.afterEach(() => {
  // 移除页面切换状态
  if (typeof document !== 'undefined') {
    setTimeout(() => {
      document.body.classList.remove('page-transitioning')
    }, 300)
  }
  
  // 滚动到顶部
  if (typeof window !== 'undefined') {
    window.scrollTo(0, 0)
  }
})

export default router