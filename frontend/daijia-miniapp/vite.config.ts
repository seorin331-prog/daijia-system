import { defineConfig } from 'vite'
import uni from '@dcloudio/vite-plugin-uni'

export default defineConfig({
  plugins: [
    {
      name: 'fix-uri-decode',
      configureServer(server) {
        server.middlewares.use((req, _res, next) => {
          try {
            if (req.url) decodeURI(req.url)
          } catch {
            req.url = '/'
          }
          next()
        })
      }
    },
    uni(),
  ],
  server: {
    hmr: {
      overlay: false
    }
  }
})
