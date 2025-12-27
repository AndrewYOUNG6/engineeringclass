import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/auth/Login.vue'
import Register from '../views/auth/Register.vue'
import ForgotPassword from '../views/auth/ForgotPassword.vue'
import Model from '../views/model.vue'
import Admin from '../views/admin/Admin.vue'
import AdminLayout from '../components/AdminLayout.vue'
import SystemOverview from '../views/admin/SystemOverview.vue'
import UserManagement from '../views/admin/UserManagement.vue'
import FeedbackManagement from '../views/admin/FeedbackManagement.vue'
import ResourceManagement from '../views/admin/ResourceManagement.vue'
import QuestionManagement from '../views/admin/QuestionManagement.vue'
import ExamManagement from '../views/admin/ExamManagement.vue'
import ExamPaperManagement from '../views/admin/ExamPaperManagement.vue'
import CarouselManagement from '../views/admin/CarouselManagement.vue'
import AnnouncementManagement from '../views/admin/AnnouncementManagement.vue'
import SystemSettings from '../views/admin/SystemSettings.vue'
import AboutIndex from '../views/AboutIndex.vue'
import AboutPlatform from '../views/about/Platform.vue'
import Team from '../views/about/Team.vue'
import SupportIndex from '../views/SupportIndex.vue'
import Help from '../views/support/Help.vue'
import FAQ from '../views/support/FAQ.vue'
import Feedback from '../views/support/Feedback.vue'
import About from '../views/support/About.vue'
import Privacy from '../views/support/Privacy.vue'
import Technical from '../views/support/Technical.vue'
import Terms from '../views/support/Terms.vue'
import UserProfile from '../views/UserProfile.vue'
import QuestionDetail from '../views/QuestionDetail.vue'
import ResourceDetail from '../views/ResourceDetail.vue'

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
        path: '/profile',
        name: 'UserProfile',
        component: UserProfile
    },
    {
        path: '/model',
        name: 'Model',
        component: Model
    },
    {
        path: '/question/:id',
        name: 'QuestionDetail',
        component: QuestionDetail
    },
    {
        path: '/resource/:id',
        name: 'ResourceDetail',
        component: ResourceDetail
    },
    {
        path: '/instructor',
        name: 'Instructor',
        component: Model
    },
    {
        path: '/admin',
        component: AdminLayout,
        children: [
            {
                path: '',
                name: 'Admin',
                redirect: '/admin/overview'
            },
            {
                path: 'overview',
                name: 'SystemOverview',
                component: SystemOverview
            },
            {
                path: 'users',
                name: 'UserManagement',
                component: UserManagement
            },
            {
                path: 'feedbacks',
                name: 'FeedbackManagement',
                component: FeedbackManagement
            },
            {
                path: 'questions',
                name: 'QuestionManagement',
                component: QuestionManagement
            },
            {
                path: 'exams',
                name: 'ExamManagement',
                component: ExamPaperManagement
            },

            {
                path: 'resources',
                name: 'ResourceManagement',
                component: ResourceManagement
            },
            {
                path: 'content',
                name: 'ContentManagement',
                redirect: '/admin/questions'
            },
            {
                path: 'carousel',
                name: 'CarouselManagement',
                component: CarouselManagement
            },
            {
                path: 'announcements',
                name: 'AnnouncementManagement',
                component: AnnouncementManagement
            },
            {
                path: 'logs',
                name: 'LogManagement',
                component: () => import('../views/admin/LogManagement.vue')
            },
            {
                path: 'settings',
                name: 'SystemSettings',
                component: SystemSettings
            },
            {
                path: 'roles',
                name: 'RoleManagement',
                component: () => import('../views/admin/RoleManagement.vue')
            }
        ]
    },
    {
        path: '/about',
        name: 'About',
        component: AboutIndex,
        children: [
            {
                path: 'platform',
                component: AboutPlatform
            },
            {
                path: 'team',
                component: Team
            }
        ]
    },
    {
        path: '/support',
        name: 'Support',
        component: SupportIndex,
        children: [
            {
                path: 'help',
                component: Help
            },
            {
                path: 'faq',
                component: FAQ
            },
            {
                path: 'feedback',
                component: Feedback
            },
            {
                path: 'about',
                component: About
            },
            {
                path: 'privacy',
                component: Privacy
            },
            {
                path: 'technical',
                component: Technical
            },
            {
                path: 'terms',
                component: Terms
            }
        ]
    },
    {
        // 404处理：所有未匹配的路由都重定向到首页
        path: '/:pathMatch(.*)*',
        redirect: '/'
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 全局路由守卫
router.beforeEach((to, from, next) => {
    let userInfo = {};
    try {
        const userInfoStr = localStorage.getItem('userInfo') || localStorage.getItem('user');
        if (userInfoStr) {
            userInfo = JSON.parse(userInfoStr);
        }
    } catch (e) {
        console.error('解析用户信息失败:', e);
        localStorage.removeItem('userInfo');
        localStorage.removeItem('user');
    }

    const userRole = userInfo.role ? String(userInfo.role).toUpperCase() : '';

    // 检查管理员访问权限
    if (to.path.startsWith('/admin')) {
        // 检查用户是否已登录
        if (!userInfo.id) {
            alert('请先登录');
            next('/login');
            return;
        }

        // 检查用户是否有权限（通过permissions字段）
        const userPermissions = userInfo.permissions || [];
        const hasPermission = userPermissions.length > 0;
        
        // 如果没有权限，检查是否是默认的管理员或教师角色
        if (!hasPermission) {
            const allowedRoles = ['ADMIN', 'TEACHER', 'INSTRUCTOR', 'ROLE_ADMIN', 'ROLE_TEACHER', 'ROLE_INSTRUCTOR'];
            if (!allowedRoles.includes(userRole)) {
                alert('需要管理员或教师权限');
                next('/');
                return;
            }
        }
    }

    // 检查个人中心访问权限（需要登录）
    if (to.path === '/profile') {
        if (!userInfo.id) {
            alert('请先登录');
            next('/login');
            return;
        }
    }

    // 如果管理员访问 /model 或 /instructor，重定向到 /admin
    if ((to.path === '/model' || to.path === '/instructor') && userRole === 'ADMIN') {
        next('/admin');
        return;
    }

    next();
})

export default router