<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'

const app = useAppStore()
const route = useRoute()
const router = useRouter()

function go(name: 'home' | 'about' | 'demo') {
  router.push({ name })
}
</script>

<template>
  <NLayout class="min-h-screen !bg-isekai-bg">
    <NLayoutHeader
      bordered
      class="!bg-isekai-surface !border-isekai-border px-4 py-3 flex items-center justify-between gap-4 shadow-panel"
    >
      <div class="flex items-center gap-3 min-w-0">
        <router-link
          to="/"
          class="text-isekai-heading font-semibold text-base truncate hover:text-isekai-guild transition-colors"
        >
          {{ app.title }}
        </router-link>
        <NTag :bordered="false" type="primary" size="small" class="shrink-0">
          关卡 {{ app.stageId }}
        </NTag>
      </div>
      <NSpace size="small" class="shrink-0">
        <NButton
          quaternary
          :type="route.name === 'home' ? 'primary' : 'default'"
          @click="go('home')"
        >
          首页
        </NButton>
        <NButton
          quaternary
          :type="route.name === 'about' ? 'primary' : 'default'"
          @click="go('about')"
        >
          关于
        </NButton>
        <NButton
          quaternary
          :type="route.name === 'demo' ? 'primary' : 'default'"
          @click="go('demo')"
        >
          演示
        </NButton>
      </NSpace>
    </NLayoutHeader>

    <NLayoutContent class="!bg-isekai-bg">
      <div class="max-w-7xl mx-auto px-4 py-6">
        <router-view />
      </div>
    </NLayoutContent>
  </NLayout>
</template>
