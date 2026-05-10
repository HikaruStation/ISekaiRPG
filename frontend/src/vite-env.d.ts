/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** 开发环境默认 `/api`，由 Vite 代理到 Spring Boot */
  readonly VITE_API_BASE_URL: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}
