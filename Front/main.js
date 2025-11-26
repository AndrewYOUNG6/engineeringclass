import { createApp } from 'vue'
import App from './src/App.vue'
import router from './src/router'
import apiClient from './src/api/request.js'

const app = createApp(App)
app.use(router)

// 挂载API客户端到Vue实例
app.config.globalProperties.$api = apiClient

app.mount('#app')