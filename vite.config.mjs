import {defineConfig} from 'vite'
import plugin from '@dcloudio/vite-plugin-uni'

const uni = plugin.default || plugin
export default defineConfig({
  plugins: [uni()],
  server: { port: 4184, host: '127.0.0.1', strictPort: true }
})
