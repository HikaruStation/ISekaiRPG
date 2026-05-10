<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useGameDemoStore } from '@/stores/gameDemo'

const demo = useGameDemoStore()
const { messages, party, inventory, enemyName, enemyHp, enemyHpMax, enemyHpPercent, sending } =
  storeToRefs(demo)

const input = ref('')
const showBag = ref(false)

onMounted(() => {
  demo.seedWelcome()
})

function onSend() {
  const t = input.value
  input.value = ''
  void demo.sendPlayerLine(t)
}

function onKeydown(e: KeyboardEvent) {
  if (e.key !== 'Enter' || e.shiftKey) return
  e.preventDefault()
  onSend()
}

function hpType(hp: number, max: number): 'success' | 'warning' | 'error' {
  const r = max <= 0 ? 0 : hp / max
  if (r <= 0.2) return 'error'
  if (r <= 0.45) return 'warning'
  return 'success'
}

function onUseFromBag(itemId: string) {
  if (sending.value) return
  demo.useItemFromBag(itemId)
  showBag.value = false
}
</script>

<template>
  <div class="flex flex-col gap-4 pb-8">
    <div class="flex flex-wrap items-center justify-between gap-2">
      <div>
        <NText class="text-xl font-semibold text-isekai-heading block">冒险演示</NText>
        <NText depth="2" class="text-sm">关卡 1-1 · 阿克塞尔城外湿地（离线脚本）</NText>
      </div>
      <NSpace>
        <NButton secondary @click="showBag = true">
          背包
        </NButton>
        <NButton secondary @click="demo.resetDemo">重置演示</NButton>
      </NSpace>
    </div>

    <div class="grid gap-4 lg:grid-cols-[minmax(0,1fr)_300px] lg:items-start">
      <!-- 对话主区 -->
      <NCard
        :bordered="false"
        class="shadow-panel border border-isekai-border/50 !bg-isekai-panel/90 flex flex-col min-h-[420px] lg:min-h-[calc(100vh-220px)]"
      >
        <template #header>
          <NText strong class="text-isekai-heading">行动 / 对话</NText>
        </template>

        <NScrollbar class="flex-1 pr-2" style="max-height: min(52vh, 520px)">
          <div class="flex flex-col gap-3 pb-2">
            <div
              v-for="m in messages"
              :key="m.id"
              :class="[
                'max-w-[92%] rounded-game px-3 py-2 text-sm leading-relaxed whitespace-pre-wrap break-words',
                m.role === 'user'
                  ? 'ml-auto bg-isekai-guild/20 border border-isekai-guild/45 text-isekai-heading'
                  : m.role === 'system'
                    ? 'mx-auto bg-isekai-code/80 border border-isekai-border text-isekai-muted text-xs'
                    : 'mr-auto bg-isekai-surface border border-isekai-wood/35 text-isekai-text',
              ]"
            >
              <NText v-if="m.role === 'user'" depth="1" class="!text-isekai-heading">{{
                m.content
              }}</NText>
              <NText v-else-if="m.role === 'system'" depth="2" class="!text-isekai-muted">{{
                m.content
              }}</NText>
              <NText v-else depth="1">{{ m.content }}</NText>
            </div>
          </div>
        </NScrollbar>

        <div class="mt-4 pt-3 border-t border-isekai-border/80 flex flex-col gap-2">
          <NInput
            v-model:value="input"
            type="textarea"
            placeholder="描述行动；或使用「使用回复药水」「喝下魔力花茶」「服用史莱姆凝胶炸药」等（Enter 发送，Shift+Enter 换行）"
            :autosize="{ minRows: 2, maxRows: 5 }"
            :disabled="sending"
            @keydown="onKeydown"
          />
          <NText depth="3" class="text-xs !text-isekai-muted">
            消耗品也可点右上角「背包」在列表中点击「使用」；效果与对话触发相同（演示）。
          </NText>
          <div class="flex justify-end">
            <NButton type="primary" :loading="sending" @click="onSend">发送</NButton>
          </div>
        </div>
      </NCard>

      <!-- 状态侧栏 -->
      <div class="flex flex-col gap-4">
        <NCard
          :bordered="false"
          class="shadow-panel border border-isekai-wood/25 !bg-isekai-panel/90"
        >
          <template #header>
            <NText strong class="text-isekai-heading">队伍（上限 4）</NText>
          </template>
          <NSpace vertical class="w-full" size="medium">
            <div
              v-for="p in party"
              :key="p.id"
              class="rounded-game border border-isekai-border/60 p-3 bg-isekai-surface/80"
            >
              <template v-if="p.filled">
                <div class="flex justify-between items-baseline gap-2 mb-2">
                  <NText strong class="text-isekai-heading">{{ p.name }}</NText>
                  <NText depth="2" class="text-xs">HP {{ p.hp }}/{{ p.hpMax }}</NText>
                </div>
                <NProgress
                  type="line"
                  :percentage="Math.round((p.hp / p.hpMax) * 100)"
                  :status="hpType(p.hp, p.hpMax)"
                  :height="10"
                  :border-radius="8"
                  class="mb-2"
                />
                <NText depth="2" class="text-xs block mb-1">MP {{ p.mp }}/{{ p.mpMax }}</NText>
                <NProgress
                  type="line"
                  :percentage="Math.round((p.mp / p.mpMax) * 100)"
                  status="info"
                  :height="8"
                  :border-radius="8"
                />
              </template>
              <template v-else>
                <NText depth="2" class="text-sm italic">空缺 · 可招募伙伴</NText>
              </template>
            </div>
          </NSpace>
        </NCard>

        <NCard
          :bordered="false"
          class="shadow-panel border border-isekai-border/50 !bg-isekai-panel/90"
        >
          <template #header>
            <NText strong class="text-isekai-heading">敌人</NText>
          </template>
          <NText class="block mb-2 text-isekai-heading">{{ enemyName }}</NText>
          <NText depth="2" class="text-xs mb-2 block">HP {{ enemyHp }} / {{ enemyHpMax }}</NText>
          <NProgress
            type="line"
            :percentage="enemyHpPercent"
            :status="enemyHpPercent <= 20 ? 'error' : enemyHpPercent <= 50 ? 'warning' : 'success'"
            :height="12"
            :border-radius="8"
          />
        </NCard>
      </div>
    </div>

    <NDrawer v-model:show="showBag" :width="380" placement="right">
      <NDrawerContent title="背包 · 消耗品" closable>
        <NSpace vertical size="large" class="w-full">
          <NText depth="2" class="text-xs">
            以下为演示数据。战斗中可随时打开本面板使用道具；与输入「使用〇〇」效果一致。
          </NText>

          <div
            v-for="item in inventory"
            :key="item.id"
            class="rounded-game border border-isekai-border/70 bg-isekai-surface/90 p-3"
          >
            <div class="flex items-start justify-between gap-2 mb-1">
              <NText strong class="text-isekai-heading">{{ item.name }}</NText>
              <NTag :bordered="false" size="small" type="warning">×{{ item.count }}</NTag>
            </div>
            <NText depth="2" class="text-xs block mb-2">{{ item.description }}</NText>
            <NText depth="3" class="text-xs block mb-2 opacity-80">
              别名：{{ item.keywords.join('、') }}
            </NText>
            <NButton
              type="primary"
              size="small"
              :disabled="item.count <= 0 || sending"
              @click="onUseFromBag(item.id)"
            >
              使用
            </NButton>
          </div>
        </NSpace>
      </NDrawerContent>
    </NDrawer>
  </div>
</template>
