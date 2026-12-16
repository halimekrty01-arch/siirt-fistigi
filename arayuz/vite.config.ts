import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

// Geliştirme sunucusu: arayüz 5173'te çalışır, /api ile başlayan istekleri
// Spring Boot api'ye (8080) iletir. Böylece tarayıcı tek adresle konuşur ve
// iki sunucu arasında CORS ayarı gerekmez.
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
});
