import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ForgotPassword from '../views/ForgotPassword.vue'
import Model from '../views/model.vue'
import Admin from '../views/Admin.vue'
import FileUploadPage from '../views/FileUploadPage.vue'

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
        path: '/upload',
        name: 'FileUpload',
        component: FileUploadPage
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router