import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 3000,
    // 开发服务器放行任意 Host：内网穿透/隧道（如樱花 Frp）会用外部域名访问本机，
    // 不放开会被 Vite 的 Host 校验拦截（生产部署走 nginx，与此无关）
    allowedHosts: true,
    // 代理配置：解决跨域问题
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
