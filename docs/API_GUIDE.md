# Isekai 游戏 API 使用指南

本文档说明如何使用 Isekai 游戏的 HTTP API，特别是新增的 AI Chat 功能。

---

## 基础端点

### 1. 健康检查

```http
GET /api/health
```

**响应**:
```json
{
  "status": "UP"
}
```

---

## 游戏状态端点

### 2. 获取游戏快照

```http
GET /api/game/snapshot
```

**响应**:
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

---

## 传统游戏行动端点

### 3. 执行游戏行动

```http
POST /api/game/act
Content-Type: application/json

{
  "actionType": "START_LEVEL",
  "payload": {
    "levelId": "1-1"
  }
}
```

**actionType 类型**:
- `CHAT` - 简单聊天（不调用 AI）
- `START_LEVEL` - 开始关卡
- `USE_ITEM` - 使用道具
- `RECRUIT` - 招募角色
- `RESET_GAME` - 重置游戏

**响应**:
```json
{
  "reply": {
    "text": "你接下了任务，城外传来巨型蟾蜍的低鸣。战斗开始。",
    "speaker": "旁白",
    "toolEvents": [
      {
        "toolName": "startLevel",
        "description": "开始关卡 1-1",
        "status": "SUCCESS"
      }
    ]
  },
  "snapshot": {
    "mode": "BATTLE",
    "levelId": "1-1",
    ...
  }
}
```

---

## AI Chat 端点（R-7 新增）

### 4. AI 对话

这是核心的 AI 驱动端点，AI 会理解游戏状态并调用相应的 Tool。

```http
POST /api/game/chat
Content-Type: application/json

{
  "message": "我要攻击巨型蟾蜍"
}
```

**响应**:
```json
{
  "narrative": "和真冲上前去，挥出短剑！你的短剑划过青蛙湿滑的皮肤，造成了 7 点伤害！巨型蟾蜍发出愤怒的叫声，它的舌头开始蠢蠢欲动...",
  "snapshot": {
    "mode": "BATTLE",
    "battle": {
      "battleId": "battle-1-1",
      "turn": 1,
      "enemies": [
        {
          "id": "giant_toad_1",
          "name": "巨型蟾蜍",
          "hp": 11,
          "maxHp": 18,
          "status": []
        }
      ]
    },
    ...
  }
}
```

**工作流程**:
1. 用户发送自然语言输入
2. `ChatOrchestrator` 组装 Prompt（包含当前游戏状态）
3. `IsekaiManus` AI 理解意图并调用相应的 Tool
4. Tool 修改游戏状态
5. AI 根据 Tool 返回结果生成叙事
6. 返回叙事文本和新的游戏快照

---

## AI Chat 示例场景

### 场景 1: 查询状态

**请求**:
```json
{
  "message": "我的队伍情况怎么样？"
}
```

**AI 行为**:
- 调用 `queryState(queryType="party")` Tool
- 根据返回的队伍信息生成叙事

**响应示例**:
```json
{
  "narrative": "你看了看身边的同伴。目前队伍中只有你一个人——佐藤和真，一名普通的冒险者。你的状态还不错，HP 32/32，MP 12/12。看来是时候招募一些可靠的伙伴了！",
  "snapshot": { ... }
}
```

---

### 场景 2: 战斗攻击

**前提**: 已经通过 `START_LEVEL` 进入战斗

**请求**:
```json
{
  "message": "我用普通攻击打青蛙"
}
```

**AI 行为**:
- 调用 `attack(attackerId="kazuma", targetId="giant_toad_1", skillName="basic attack")` Tool
- 根据伤害结果生成战斗叙事

**响应示例**:
```json
{
  "narrative": "和真握紧短剑，瞄准巨型蟾蜍的要害！\n\n【攻击命中！】\n你的攻击造成了 6 点伤害！巨型蟾蜍痛苦地嚎叫着，它的 HP 降到了 12/18。\n\n青蛙愤怒地瞪着你，看起来它要反击了！",
  "snapshot": {
    "battle": {
      "enemies": [
        {
          "id": "giant_toad_1",
          "hp": 12,
          "maxHp": 18
        }
      ]
    }
  }
}
```

---

### 场景 3: 使用道具

**请求**:
```json
{
  "message": "我受伤了，喝一瓶治疗药水"
}
```

**AI 行为**:
- 调用 `modifyHP(targetId="kazuma", amount=12, reason="使用小型治疗药水")` Tool
- 同时更新背包数量

**响应示例**:
```json
{
  "narrative": "你从背包中取出一瓶小型治疗药水，一饮而尽。温暖的感觉流遍全身，伤口开始愈合。\n\n【HP +12】\n你的 HP 恢复到了 32/32！\n\n背包中还剩 1 瓶治疗药水。",
  "snapshot": {
    "party": [
      {
        "id": "kazuma",
        "hp": 32,
        "maxHp": 32
      }
    ],
    "inventory": [
      {
        "itemId": "minor_heal_potion",
        "quantity": 1
      }
    ]
  }
}
```

---

### 场景 4: 结束战斗

**前提**: 所有敌人 HP ≤ 0

**请求**:
```json
{
  "message": "敌人都被打倒了，结束战斗吧"
}
```

**AI 行为**:
- 调用 `endBattle(victory=true)` Tool
- 切换游戏模式从 BATTLE 到 LOBBY

**响应示例**:
```json
{
  "narrative": "最后一只巨型蟾蜍倒在了地上，再也爬不起来了。\n\n【战斗胜利！】\n\n你成功完成了讨伐任务！回到公会后，露娜笑着递给你任务报酬。经验值和金币都到手了！\n\n"干得不错嘛，新人！"她竖起大拇指。",
  "snapshot": {
    "mode": "LOBBY",
    "location": "AXEL_GUILD",
    "battle": null
  }
}
```

---

## 会话记忆管理（R-9）

### 5. 重置对话历史

```http
POST /api/game/chat/reset
```

**用途**:
- 清空对话历史
- 释放上下文空间
- 开始全新的对话

**响应**: 204 No Content

**自动清空规则**:
- 进入新关卡时（`START_LEVEL`）
- 重置游戏时（`RESET_GAME`）
- 手动调用 `/api/game/chat/reset`

**历史限制**:
- 最多保留 20 轮对话
- 超过限制时自动截断，保留最近的消息

---

## 错误处理

所有错误都返回统一格式：

```json
{
  "error": "错误描述",
  "code": "ERROR_CODE",
  "details": {
    "field": "value"
  }
}
```

**常见错误码**:
- `INVALID_REQUEST` - 请求参数错误
- `INVALID_ACTION` - 非法操作（如不在战斗中攻击）
- `PARTY_FULL` - 队伍已满
- `ITEM_NOT_FOUND` - 道具不存在
- `ITEM_NOT_ENOUGH` - 道具数量不足
- `BATTLE_NOT_ACTIVE` - 当前不在战斗中
- `AI_UNAVAILABLE` - AI 服务不可用

---

## 完整游戏流程示例

### 1. 获取初始状态
```http
GET /api/game/snapshot
```

### 2. 开始关卡
```http
POST /api/game/act
{
  "actionType": "START_LEVEL",
  "payload": { "levelId": "1-1" }
}
```

### 3. AI 对话战斗
```http
POST /api/game/chat
{ "message": "我要攻击巨型蟾蜍" }
```

### 4. 继续战斗
```http
POST /api/game/chat
{ "message": "再攻击一次" }
```

### 5. 使用道具
```http
POST /api/game/chat
{ "message": "我受伤了，使用治疗药水" }
```

### 6. 结束战斗
```http
POST /api/game/chat
{ "message": "敌人都被击败了，结束战斗" }
```

---

## 前端集成建议

### 使用 Fetch API

```javascript
// 获取快照
async function getSnapshot() {
  const response = await fetch('/api/game/snapshot');
  return await response.json();
}

// AI 对话
async function chat(message) {
  const response = await fetch('/api/game/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message })
  });
  return await response.json();
}

// 使用示例
const result = await chat("我要攻击青蛙");
console.log(result.narrative); // AI 叙事
console.log(result.snapshot);  // 新的游戏状态
```

### 使用 Axios

```javascript
import axios from 'axios';

const api = axios.create({
  baseURL: '/api/game'
});

// AI 对话
async function chat(message) {
  const { data } = await api.post('/chat', { message });
  return data;
}

// 重置对话
async function resetChat() {
  await api.post('/chat/reset');
}
```

---

## 注意事项

1. **状态同步**: 每次 API 调用都会返回最新的 `snapshot`，前端应该用它更新本地状态
2. **错误处理**: 始终检查响应状态码和错误信息
3. **对话历史**: 系统会自动管理，前端无需手动维护
4. **Tool 调用**: AI 会自动选择合适的 Tool，前端只需发送自然语言
5. **并发控制**: 避免同时发送多个 `/chat` 请求，等待前一个完成

---

## 开发与调试

### 使用 cURL 测试

```bash
# 健康检查
curl http://localhost:8080/api/health

# 获取快照
curl http://localhost:8080/api/game/snapshot

# AI 对话
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我要查看队伍状态"}'

# 重置对话
curl -X POST http://localhost:8080/api/game/chat/reset
```

### 使用 Postman

1. 导入 Collection（可选）
2. 设置 Base URL: `http://localhost:8080`
3. 创建请求并测试各个端点

---

**版本**: v0.1.0  
**最后更新**: 2025-01-XX
