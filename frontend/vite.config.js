import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      // The browser calls /api/... on this server; Vite forwards it to Spring Boot.
      '/api': 'http://localhost:8080',
    },
  },
})
