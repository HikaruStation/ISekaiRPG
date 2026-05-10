<script setup lang="ts">
const stack = [
  'Vue 3',
  'Vite 5',
  'TypeScript',
  'Vue Router',
  'Pinia',
  'Naive UI',
  'Tailwind CSS 3',
]
</script>

<template>
  <NCard class="shadow-panel border border-isekai-border/60" :bordered="false">
    <template #header>
      <NText strong class="text-lg text-isekai-heading">关于</NText>
    </template>
    <p class="text-isekai-text m-0 mb-3">当前前端技术栈：</p>
    <NList bordered class="rounded-game overflow-hidden">
      <NListItem v-for="item in stack" :key="item">
        <NText>{{ item }}</NText>
      </NListItem>
    </NList>
  </NCard>
</template>
