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
                target: 'http://127.0.0.1:8081',  // 后端服务端口
                changeOrigin: true,
                secure: false,
                timeout: 60000  // 增加超时时间
            },
            '/ws': {
                target: 'http://127.0.0.1:8081',  // WebSocket 后端服务端口（使用 http，Vite 会自动处理 ws）
                ws: true,  // 启用 WebSocket 代理
                changeOrigin: true,
                secure: false,
                rewrite: (path) => path  // 保持路径不变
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