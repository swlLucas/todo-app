/// <reference types="vite/client" />

interface ImportMetaEnv {
  readonly VITE_WX_APP_ID: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}

// vite.config.ts 注入：构建时来自 package.json#version
declare const __APP_VERSION__: string
