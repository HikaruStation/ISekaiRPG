import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

export type DemoChatRole = 'user' | 'assistant' | 'system'

export interface DemoChatMessage {
  id: string
  role: DemoChatRole
  content: string
  ts: number
}

export interface DemoPartySlot {
  id: string
  name: string
  hp: number
  hpMax: number
  mp: number
  mpMax: number
  filled: boolean
}

/** 消耗品（演示用） */
export interface DemoConsumable {
  id: string
  name: string
  description: string
  count: number
  /** 对话匹配用别名，如「红药」「蓝药」 */
  keywords: string[]
}

interface ScriptedReply {
  text: string
  enemyHpDelta?: number
  leaderHpDelta?: number
  leaderMpDelta?: number
}

function uid() {
  return `${Date.now()}-${Math.random().toString(36).slice(2, 9)}`
}

function createInitialInventory(): DemoConsumable[] {
  return [
    {
      id: 'potion',
      name: '回复药水',
      description: '恢复 HP 30',
      count: 3,
      keywords: ['回复药水', '红药', '生命药水', '药'],
    },
    {
      id: 'manatea',
      name: '魔力花茶',
      description: '恢复 MP 20',
      count: 2,
      keywords: ['魔力花茶', '魔药', '蓝药', '花茶'],
    },
    {
      id: 'slime_bomb',
      name: '史莱姆凝胶炸药',
      description: '对敌人造成 15 点伤害（演示）',
      count: 1,
      keywords: ['史莱姆凝胶炸药', '凝胶炸药', '炸药', '炸弹'],
    },
  ]
}

const SCRIPT: ScriptedReply[] = [
  {
    text: '你下意识摸了摸腰间的药水袋——战斗中可点「背包」查看消耗品，或在输入框发送「使用回复药水」这类句子来消耗道具（演示，未接后端）。\n（纯叙事）',
  },
  {
    text: '工会职员在远处喊：「新人，别靠池塘太近——那边有巨型青蛙出没！」\n（本回合：纯叙事，无数值变更。）',
  },
  {
    text: '你抄起新手短剑，对着鼓胀的蛙腹就是一记横斩！黏液四溅，青蛙痛得呱呱乱叫。\n（巨型青蛙 HP -28）',
    enemyHpDelta: -28,
  },
  {
    text: '青蛙反击，长舌啪地甩在你肩上，你狼狈地滚了一圈，灰尘呛进肺里。\n（和真 HP -12）',
    leaderHpDelta: -12,
  },
  {
    text: '你一边骂骂咧咧一边拉开距离，脑子飞速盘算下一招……\n（和真 MP -5）',
    leaderMpDelta: -5,
  },
  {
    text: '你决定先观察对手动作，没有贸然出手。风吹过芦苇，时间仿佛凝固了一瞬。\n（纯叙事，无数值变更。）',
  },
  {
    text: '你使出浑身解数的一刺，正中要害！青蛙翻白眼倒地，化作经验与少量赏金（演示中仅扣血）。\n（巨型青蛙 HP -40）',
    enemyHpDelta: -40,
  },
]

/** 解析「使用 / 喝下 / 服用 + 道具名」 */
function parseUsePhrase(line: string): string | null {
  const t = line.trim()
  const re = /^(?:使用|喝下|服用)\s*(.+)$/
  const m = t.match(re)
  if (!m) return null
  return m[1].replace(/[，。,.!！？?]+$/, '').trim()
}

function matchConsumable(phrase: string, items: DemoConsumable[]): DemoConsumable | null {
  const p = phrase.trim().toLowerCase()
  if (!p) return null
  for (const it of items) {
    if (it.count <= 0) continue
    if (it.name === phrase || it.name.toLowerCase() === p) return it
    if (it.name.includes(phrase) || phrase.includes(it.name)) return it
    for (const kw of it.keywords) {
      if (phrase === kw || phrase.includes(kw) || kw.includes(phrase)) return it
      const kl = kw.toLowerCase()
      if (p === kl || p.includes(kl) || kl.includes(p)) return it
    }
  }
  return null
}

export const useGameDemoStore = defineStore('gameDemo', () => {
  const enemyName = ref('巨型青蛙')
  const enemyHp = ref(120)
  const enemyHpMax = ref(120)

  const party = ref<DemoPartySlot[]>([
    {
      id: 'kazuma',
      name: '佐藤和真',
      hp: 100,
      hpMax: 100,
      mp: 50,
      mpMax: 50,
      filled: true,
    },
    { id: 's2', name: '', hp: 0, hpMax: 1, mp: 0, mpMax: 1, filled: false },
    { id: 's3', name: '', hp: 0, hpMax: 1, mp: 0, mpMax: 1, filled: false },
    { id: 's4', name: '', hp: 0, hpMax: 1, mp: 0, mpMax: 1, filled: false },
  ])

  const inventory = ref<DemoConsumable[]>(createInitialInventory())

  const messages = ref<DemoChatMessage[]>([])
  let scriptIndex = 0
  const sending = ref(false)

  const leader = computed(() => party.value.find((p) => p.filled))

  const enemyHpPercent = computed(() =>
    Math.max(0, Math.round((enemyHp.value / enemyHpMax.value) * 100)),
  )

  function pushMessage(role: DemoChatRole, content: string) {
    messages.value.push({
      id: uid(),
      role,
      content,
      ts: Date.now(),
    })
  }

  function clampParty() {
    for (const p of party.value) {
      if (!p.filled) continue
      p.hp = Math.min(p.hpMax, Math.max(0, p.hp))
      p.mp = Math.min(p.mpMax, Math.max(0, p.mp))
    }
  }

  function applyReply(reply: ScriptedReply) {
    if (reply.enemyHpDelta) {
      enemyHp.value = Math.max(0, enemyHp.value + reply.enemyHpDelta)
    }
    const L = leader.value
    if (L) {
      if (reply.leaderHpDelta) L.hp = Math.min(L.hpMax, Math.max(0, L.hp + reply.leaderHpDelta))
      if (reply.leaderMpDelta) L.mp = Math.min(L.mpMax, Math.max(0, L.mp + reply.leaderMpDelta))
    }
    clampParty()
  }

  /**
   * 使用消耗品（背包按钮或对话解析成功后调用）
   * @returns 结果文案；失败时以「【失败】」开头
   */
  function useItem(itemId: string): string {
    const item = inventory.value.find((i) => i.id === itemId)
    if (!item) return '【失败】没有这件道具。'
    if (item.count <= 0) return `【失败】${item.name} 数量不足。`

    const L = leader.value
    if (!L) return '【失败】没有在场队员。'

    item.count -= 1

    let detail = ''
    if (itemId === 'potion') {
      L.hp = Math.min(L.hpMax, L.hp + 30)
      detail = `和真恢复了 30 HP（当前 ${L.hp}/${L.hpMax}）。`
    } else if (itemId === 'manatea') {
      L.mp = Math.min(L.mpMax, L.mp + 20)
      detail = `和真恢复了 20 MP（当前 ${L.mp}/${L.mpMax}）。`
    } else if (itemId === 'slime_bomb') {
      const dmg = 15
      enemyHp.value = Math.max(0, enemyHp.value - dmg)
      detail = `你对巨型青蛙造成了 ${dmg} 点伤害（敌人 HP ${enemyHp.value}/${enemyHpMax.value}）。`
    } else {
      detail = '（演示：无额外效果）'
    }

    clampParty()
    if (enemyHp.value <= 0) {
      detail += '\n巨型青蛙已倒下。'
    }

    return `使用了「${item.name}」。${detail}`
  }

  /** 从一整句玩家输入中尝试使用道具；返回 null 表示走普通战斗脚本 */
  function tryUseFromPlayerLine(line: string): string | null {
    const phrase = parseUsePhrase(line)
    if (phrase === null) return null
    if (!phrase) {
      return '【失败】请写出要使用的消耗品名称，例如「使用回复药水」。'
    }
    const item = matchConsumable(phrase, inventory.value)
    if (!item) {
      return `【失败】背包里没有与「${phrase}」匹配的消耗品。试试「回复药水」「魔力花茶」等全称或别名。`
    }
    return useItem(item.id)
  }

  function seedWelcome() {
    if (messages.value.length > 0) return
    pushMessage(
      'system',
      '【演示】离线模拟：支持「背包」查看消耗品；输入「使用回复药水」「喝下魔力花茶」等可消耗道具。普通发言仍按战斗脚本轮换。',
    )
    pushMessage(
      'assistant',
      '你站在阿克塞尔城外的湿地边缘，工会任务单上写着：「清理巨型青蛙」。风吹动芦苇，前方传来低沉的呱呱声……',
    )
  }

  async function sendPlayerLine(text: string) {
    const line = text.trim()
    if (!line || sending.value) return
    sending.value = true

    const useOutcome = tryUseFromPlayerLine(line)
    if (useOutcome !== null) {
      pushMessage('user', line)
      await new Promise((r) => setTimeout(r, 400))
      if (useOutcome.startsWith('【失败】')) {
        pushMessage('system', useOutcome)
      } else {
        pushMessage('assistant', useOutcome)
      }
      if (enemyHp.value <= 0) {
        pushMessage('system', '【演示】巨型青蛙已击倒（可点「重置演示」再来一局）。')
      }
      sending.value = false
      return
    }

    pushMessage('user', line)

    await new Promise((r) => setTimeout(r, 650 + Math.random() * 400))

    const reply = SCRIPT[scriptIndex % SCRIPT.length]
    scriptIndex += 1
    applyReply(reply)
    pushMessage('assistant', reply.text)

    if (enemyHp.value <= 0) {
      pushMessage('system', '【演示】巨型青蛙已击倒（可点「重置演示」再来一局）。')
    }

    sending.value = false
  }

  /** 从背包 UI 使用：写入一条「使用 xxx」气泡并结算 */
  function useItemFromBag(itemId: string) {
    const item = inventory.value.find((i) => i.id === itemId)
    if (!item) return
    pushMessage('user', `使用${item.name}`)
    const msg = useItem(itemId)
    if (msg.startsWith('【失败】')) {
      pushMessage('system', msg)
    } else {
      pushMessage('assistant', msg)
    }
    if (enemyHp.value <= 0) {
      pushMessage('system', '【演示】巨型青蛙已击倒（可点「重置演示」再来一局）。')
    }
  }

  function resetDemo() {
    messages.value = []
    enemyHp.value = enemyHpMax.value
    scriptIndex = 0
    inventory.value = createInitialInventory()
    const slots = party.value
    const k = slots[0]
    if (k?.filled) {
      k.hp = k.hpMax
      k.mp = k.mpMax
    }
    seedWelcome()
  }

  return {
    enemyName,
    enemyHp,
    enemyHpMax,
    enemyHpPercent,
    party,
    inventory,
    messages,
    sending,
    leader,
    seedWelcome,
    sendPlayerLine,
    resetDemo,
    useItem,
    useItemFromBag,
  }
})
