import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import legacy from '@vitejs/plugin-legacy'
import { resolve } from 'path'
import fs from 'fs'

// 从 package.json 读版本号，构建时注入到 __APP_VERSION__
const pkg = JSON.parse(fs.readFileSync(resolve(__dirname, 'package.json'), 'utf-8')) as { version: string }

// 微信兼容：模块脚本不执行 → 动态注入 SystemJS
// 桌面浏览器：保持原生 module 脚本（Vite 默认输出）
function wechatCompat() {
  return {
    name: 'wechat-compat',
    closeBundle() {
      const p = resolve(__dirname, 'dist/index.html')
      let html = fs.readFileSync(p, 'utf-8')

      // 移除 crossorigin
      html = html.replace(/ crossorigin(?:="[^"]*")?/g, '')

      // 提取 SystemJS 路径
      const polyfillMatch = html.match(/id="vite-legacy-polyfill" src="([^"]+)"/)
      const entryMatch = html.match(/id="vite-legacy-entry" data-src="([^"]+)"/)
      if (!polyfillMatch || !entryMatch) { fs.writeFileSync(p, html); return }

      // 插入 WeChat 检测：document.write 同步注入 SystemJS
      const wechatPatch = `<script>
(function(){
  if(!/MicroMessenger/i.test(navigator.userAgent))return;
  document.write('<script id="vite-legacy-polyfill" src="${polyfillMatch[1]}"><\\/script>');
  document.addEventListener('DOMContentLoaded', function() {
    System.import('${entryMatch[1]}');
  });
})();
</script>`

      html = html.replace('</head>', wechatPatch + '\n</head>')
      fs.writeFileSync(p, html)
    }
  }
}

export default defineConfig({
  plugins: [vue(), legacy({ targets: ['defaults', 'not IE 11'] }), wechatCompat()],
  resolve: { alias: { '@': resolve(__dirname, 'src') } },
  define: {
    __APP_VERSION__: JSON.stringify(pkg.version),
  },
  build: {
    target: ['es2020', 'chrome80', 'firefox80', 'safari14'],
    minify: 'terser',
    sourcemap: false,
  },
  server: {
    port: 5173, strictPort: false,
    proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: true } }
  }
})
