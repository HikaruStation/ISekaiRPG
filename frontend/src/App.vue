<script setup lang="ts">
import {
  NConfigProvider,
  NDialogProvider,
  NMessageProvider,
  NNotificationProvider,
} from 'naive-ui'
import { darkTheme } from 'naive-ui'
import { isekaiThemeOverrides } from '@/naive/isekaiTheme'
</script>

<template>
  <NConfigProvider :theme="darkTheme" :theme-overrides="isekaiThemeOverrides">
    <NMessageProvider>
      <NDialogProvider>
        <NNotificationProvider>
          <router-view />
        </NNotificationProvider>
      </NDialogProvider>
    </NMessageProvider>
  </NConfigProvider>
</template>
