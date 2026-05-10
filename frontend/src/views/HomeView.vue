<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'

const app = useAppStore()
const router = useRouter()
</script>

<template>
  <NCard class="shadow-panel border border-isekai-border/60" :bordered="false">
    <template #header>
      <NText strong class="text-lg text-isekai-heading">{{ app.title }} · 工会大厅</NText>
    </template>
    <NSpace vertical size="large">
      <p class="text-isekai-text leading-relaxed m-0">
        对话驱动冒险；接口请使用 <NText code> @/api/client </NText> 的
        <NText code>httpJson</NText>，开发环境 <NText code>/api</NText> 由 Vite 代理至
        <NText code>http://localhost:8080</NText>。
      </p>
      <NAlert type="info" :bordered="false" class="!bg-isekai-code/80">
        主题骨架已接 Naive UI（深色 + 工会蓝）与 Tailwind（
        <NText code>isekai-*</NText> 色板），详见仓库根目录
        <NText code>agent.md</NText> §5.4–5.5。
      </NAlert>
      <NButton type="primary" size="large" @click="router.push({ name: 'demo' })">
        打开冒险演示（离线战斗对话）
      </NButton>
    </NSpace>
  </NCard>
</template>
