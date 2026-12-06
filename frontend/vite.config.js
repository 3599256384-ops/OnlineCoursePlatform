import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
<<<<<<< HEAD
=======
    },
  },
  server: {
    proxy: {
      // 开发阶段把 /api/** 转发到后端 8080，避免浏览器跨域；
      // 后端端口见后端 WebServer.java，两端口必须一致。
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
>>>>>>> origin/main
    },
  },
})
