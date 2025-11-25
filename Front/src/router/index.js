import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/auth/Login.vue'
import Register from '../views/auth/Register.vue'
import ForgotPassword from '../views/auth/ForgotPassword.vue'
import Model from '../views/model.vue'
import Admin from '../views/admin/Admin.vue'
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
        path: '/model',
        name: 'Model',
        component: Model
    },
    {
        path: '/instructor',
        name: 'Instructor',
        component: Model
    },
    {
        path: '/admin',
        name: 'Admin',
        component: Admin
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
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router