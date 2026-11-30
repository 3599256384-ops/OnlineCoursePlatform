import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Vite 配置：
// 1. 引入 Vue 插件，让 .vue 单文件组件能被编译；
// 2. 开发阶段把前端的 /api 请求代理到后端 Spring Boot 的 8080 端口，
//    这样前端代码里写相对路径 /api/xxx 即可，不用跨域写死后端地址。
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
