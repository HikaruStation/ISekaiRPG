# Isekai API 契约草案（G-3）

本文件先于后端实现定义最小游戏 API 契约，用于约束 `R-1`～`R-4` 的实现与后续前端对接。

## 通用约定

- Base URL：`/api`
- Content-Type：`application/json; charset=utf-8`
- 一期为单机单档全内存，不要求传 `sessionId`。
- 所有会改变游戏状态的请求必须返回服务端权威 `snapshot`。
- 自然语言叙事不作为数值真源；HP/MP、背包、关卡推进等只以后端 `GameState` 及 Tool/API 执行结果为准。

## 错误响应

非 2xx 响应统一使用以下结构：

```json
{
  "error": {
    "code": "INVALID_ACTION",
    "message": "当前状态不允许执行该行动",
    "details": {
      "mode": "LOBBY",
      "actionType": "USE_ITEM"
    }
  }
}
```

建议错误码：

| code | 含义 |
|------|------|
| `INVALID_REQUEST` | 请求 JSON 缺字段、字段类型错误或内容过长 |
| `INVALID_ACTION` | 当前游戏状态不允许该行动 |
| `ITEM_NOT_FOUND` | 道具不存在 |
| `ITEM_NOT_ENOUGH` | 道具数量不足 |
| `PARTY_FULL` | 队伍人数已达上限 |
| `BATTLE_NOT_FOUND` | 当前不在战斗中或战斗状态缺失 |
| `AI_UNAVAILABLE` | AI 编排层不可用、超时或降级 |
| `INTERNAL_ERROR` | 未预期服务端错误 |

## GET /api/game/snapshot

获取当前服务端权威游戏快照。该接口只读，不触发 AI，也不改变状态。

### Response 200

```json
{
  "snapshot": {
    "schemaVersion": 1,
    "mode": "LOBBY",
    "levelId": "1-1",
    "location": "AXEL_GUILD",
    "party": [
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
    ],
    "inventory": [
      {
        "itemId": "minor_heal_potion",
        "name": "小型治疗药水",
        "type": "CONSUMABLE",
        "quantity": 2
      }
    ],
    "battle": null,
    "flags": {
      "introPlayed": false
    },
    "lastNarration": "你站在阿克塞尔冒险者公会的公告板前，新的任务正等待领取。"
  }
}
```

## POST /api/game/act

提交玩家行动。后端根据 `actionType` 决定是否走 AI 编排、业务规则或纯状态机逻辑。一期可先同步返回文本与新快照。

### Request

```json
{
  "actionType": "CHAT",
  "message": "我想去公告板看看有没有适合新手的讨伐任务。",
  "clientContext": {
    "source": "GameDemoView",
    "requestId": "7a1d5a8e-8f20-4f6e-8a3d-bfa2e7c13d11"
  }
}
```

字段说明：

| 字段 | 类型 | 必填 | 说明 |
|------|------|:----:|------|
| `actionType` | string | 是 | 行动类型，建议枚举见下表 |
| `message` | string | 否 | 玩家自然语言输入；`CHAT` 必填 |
| `payload` | object | 否 | 结构化行动参数，如道具 id、目标 id |
| `clientContext` | object | 否 | 前端调试信息，不作为业务真源 |

建议 `actionType`：

| actionType | 用途 |
|------------|------|
| `CHAT` | 玩家自然语言行动，可能触发 AI 叙事或 Tool |
| `START_LEVEL` | 开始指定关卡或战前剧情 |
| `USE_ITEM` | 使用背包道具 |
| `RECRUIT` | 招募伙伴 |
| `RESET_GAME` | 重置单机内存状态，便于开发调试 |

### Response 200（纯叙事，不改数值）

```json
{
  "reply": {
    "text": "露娜抬头看了看你，又看了看公告板：‘新手的话，城外巨型蟾蜍讨伐怎么样？虽然听起来不太体面，但报酬是真的。’",
    "speaker": "露娜",
    "toolEvents": []
  },
  "snapshot": {
    "schemaVersion": 1,
    "mode": "LOBBY",
    "levelId": "1-1",
    "location": "AXEL_GUILD",
    "party": [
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
    ],
    "inventory": [
      {
        "itemId": "minor_heal_potion",
        "name": "小型治疗药水",
        "type": "CONSUMABLE",
        "quantity": 2
      }
    ],
    "battle": null,
    "flags": {
      "introPlayed": false
    },
    "lastNarration": "露娜向你推荐了城外巨型蟾蜍讨伐任务。"
  }
}
```

### Response 200（叙事 + 数值变更）

```json
{
  "reply": {
    "text": "你抓住巨型蟾蜍跃起前的破绽，用短剑划过它湿滑的侧腹。它发出一声沉闷的怪叫，动作明显迟缓下来。",
    "speaker": "旁白",
    "toolEvents": [
      {
        "toolName": "applyDamage",
        "summary": "对 giant_toad_1 造成 8 点伤害",
        "result": "SUCCESS"
      }
    ]
  },
  "snapshot": {
    "schemaVersion": 1,
    "mode": "BATTLE",
    "levelId": "1-1",
    "location": "AXEL_OUTSKIRTS",
    "party": [
      {
        "id": "kazuma",
        "name": "佐藤和真",
        "role": "冒险者",
        "hp": 27,
        "maxHp": 32,
        "mp": 12,
        "maxMp": 12,
        "status": []
      }
    ],
    "inventory": [
      {
        "itemId": "minor_heal_potion",
        "name": "小型治疗药水",
        "type": "CONSUMABLE",
        "quantity": 2
      }
    ],
    "battle": {
      "battleId": "battle-1-1",
      "turn": 3,
      "enemies": [
        {
          "id": "giant_toad_1",
          "name": "巨型蟾蜍",
          "hp": 10,
          "maxHp": 18,
          "status": []
        }
      ]
    },
    "flags": {
      "introPlayed": true
    },
    "lastNarration": "你对巨型蟾蜍造成了有效伤害。"
  }
}
```

### USE_ITEM Request 示例

```json
{
  "actionType": "USE_ITEM",
  "payload": {
    "itemId": "minor_heal_potion",
    "targetId": "kazuma"
  }
}
```

### USE_ITEM Response 409（数量不足）

```json
{
  "error": {
    "code": "ITEM_NOT_ENOUGH",
    "message": "小型治疗药水数量不足",
    "details": {
      "itemId": "minor_heal_potion",
      "quantity": 0
    }
  }
}
```

## 与后续步骤的关系

- `G-4` 应在本契约基础上进一步提炼 `snapshot` schema。
- `R-4` 实现 HTTP 时应优先满足本文件示例结构。
- `S-3` 契约测试应至少覆盖 `GET /api/game/snapshot` 与 `POST /api/game/act` 的成功/失败样例。
