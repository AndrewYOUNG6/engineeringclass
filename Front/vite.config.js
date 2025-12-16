import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
    plugins: [vue()],
    server: {
        host: '0.0.0.0',
        port: 3000,
        proxy: {
            '/api': {
                target: 'http://127.0.0.1:8082',  // 后端服务端口（与application.yml中配置的8082一致）
                changeOrigin: true,
                secure: false,
                timeout: 60000  // 增加超时时间
            }
        }
    },
    build: {
        rollupOptions: {
            // 移除echarts的external配置，让Vite正确打包echarts
        }
    },
    resolve: {
        alias: {
            '@': resolve(__dirname, 'src')
        }
    }
})