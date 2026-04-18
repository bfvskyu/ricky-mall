import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  // 👇 主管补充的核心图纸：配置本地代理大桥
  server: {
    port: 5173,
    proxy: {
      // 只要前端发出的请求是以 /api 开头的...
      '/api': {
        // ...就统统把请求偷偷拦截下来，转发给后端的 8080 端口！
        target: 'http://localhost:8080',
        // 允许跨域（骗过浏览器，说咱们是一家子）
        changeOrigin: true,
      }
    }
  }
})