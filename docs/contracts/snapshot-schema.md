# 游戏快照 Schema（G-4）

本文件定义前端展示、后端 HTTP 响应、AI Prompt 注入共同使用的只读快照字段。后端实现可使用 Java DTO/record，前端后续可映射为 TypeScript 类型。

## 顶层结构

```json
{
  "schemaVersion": 1,
  "mode": "LOBBY",
  "levelId": "1-1",
  "location": "AXEL_GUILD",
  "party": [],
  "inventory": [],
  "battle": null,
  "flags": {},
  "lastNarration": ""
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| `schemaVersion` | number | 是 | 快照契约版本；当前固定为 `1` |
| `mode` | string | 是 | `LOBBY` 或 `BATTLE` |
| `levelId` | string | 是 | 当前关卡编号，如 `1-1` |
| `location` | string | 是 | 当前位置枚举名或稳定字符串 |
| `party` | array | 是 | 当前队伍，场上战斗单位上限 4 |
| `inventory` | array | 是 | 背包物品栈 |
| `battle` | object/null | 是 | 战斗中为战斗快照；非战斗为 `null` |
| `flags` | object | 是 | 剧情/系统布尔或字符串标记 |
| `lastNarration` | string | 是 | 最近一次权威叙事摘要，用于 UI 与 Prompt 上下文 |

## PartyMember

```json
{
  "id": "kazuma",
  "name": "佐藤和真",
  "role": "冒险者",
  "hp": 32,
  "maxHp": 32,
  "mp": 12,
  "maxMp": 12,
  "status": []
}
```

约束：

- `id` 必须稳定，作为 Tool/API 的目标引用。
- `hp` 范围为 `0..maxHp`。
- `mp` 范围为 `0..maxMp`。
- `status` 当前为字符串数组，后续可升级为结构化状态对象。

## InventoryItem

```json
{
  "itemId": "minor_heal_potion",
  "name": "小型治疗药水",
  "type": "CONSUMABLE",
  "quantity": 2
}
```

约束：

- `itemId` 必须稳定。
- `quantity` 不得为负数。
- 数量为 0 的物品默认不出现在快照中，除非调试接口明确要求。

## BattleSnapshot

```json
{
  "battleId": "battle-1-1",
  "turn": 1,
  "enemies": []
}
```

约束：

- `mode = BATTLE` 时 `battle` 必须非空。
- `mode = LOBBY` 时 `battle` 必须为 `null`。
- `turn` 从 1 开始。

## Enemy

```json
{
  "id": "giant_toad_1",
  "name": "巨型蟾蜍",
  "hp": 18,
  "maxHp": 18,
  "status": []
}
```

约束同 `PartyMember` 的 HP/status。

## Prompt 注入原则

- 只注入快照 DTO，不注入 `GameState` 可变对象。
- Prompt 中声明：自然语言不能作为数值真源，数值变化必须由 Tool/API 执行后体现在新快照中。
- 如快照字段升级，必须递增 `schemaVersion` 或保持向后兼容。
