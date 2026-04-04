import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  define: {
    global: 'window'
  },
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  server: {
    host: '0.0.0.0',
    port: 3000,
    proxy: {
      '/queries': { 
        target: 'http://localhost:8080', 
        changeOrigin: true,
        secure: false
      },
      '/auth': { 
        target: 'http://localhost:8080', 
        changeOrigin: true,
        secure: false
      },
      '/api/admin': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      '/api/users': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      '/api/files': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      '/api/video': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      },
      '/api/v1': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false
      }
    }
  },
  build: {
    outDir: 'dist',
    assetsDir: 'assets',
    minify: 'terser'
  }
})
