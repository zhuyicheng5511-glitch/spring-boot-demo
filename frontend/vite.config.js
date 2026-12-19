import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 开发服务器配置：浏览器只与 localhost:5173 同源通信，
// /auth 与 /todos 请求由 Vite 代理转发到 Spring Boot 后端（8080），因此后端无需配置 CORS。
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/auth': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
      '/todos': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
