import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

const railwayDomain = process.env.RAILWAY_PUBLIC_DOMAIN

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
  },
  preview: {
    host: '0.0.0.0',
    port: Number(process.env.PORT) || 4173,
    allowedHosts: railwayDomain ? [railwayDomain, 'localhost'] : true,
  },
})
