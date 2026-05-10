# Isekai 项目快速开始指南

本指南帮助你快速启动和测试 Isekai AI 驱动的游戏系统。

---

## 📋 前置要求

- Java 21+
- Maven 3.6+
- DashScope API Key（阿里云百炼）

---

## 🚀 快速启动

### 1. 配置 API Key

编辑 `isekai_backend/src/main/resources/application.yml`：

```yaml
spring:
  ai:
    dashscope:
      api-key: 你的_DASHSCOPE_API_KEY
```

或者设置环境变量：

```bash
export DASHSCOPE_API_KEY=你的_API_KEY
```

### 2. 启动后端服务

```bash
cd isekai_backend
mvn spring-boot:run
```

服务将在 `http://localhost:8080` 启动。

### 3. 验证服务

```bash
curl http://localhost:8080/api/health
```

应该返回：
```json
{"status":"UP"}
```

---

## 🎮 测试 AI 对话

### 场景 1: 查询状态

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我的队伍情况怎么样？"}'
```

**预期结果**: AI 会调用 `queryState` Tool 并返回队伍信息的叙事描述。

---

### 场景 2: 开始战斗

首先用传统 API 开始关卡：

```bash
curl -X POST http://localhost:8080/api/game/act \
  -H "Content-Type: application/json" \
  -d '{
    "actionType": "START_LEVEL",
    "payload": {"levelId": "1-1"}
  }'
```

---

### 场景 3: AI 战斗

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我要攻击巨型蟾蜍"}'
```

**预期结果**: AI 会调用 `attack` Tool，造成伤害，并返回生动的战斗叙事。

---

### 场景 4: 查看战斗状态

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "现在战斗情况如何？"}'
```

**预期结果**: AI 会调用 `queryState(battle)` Tool 并描述当前战况。

---

### 场景 5: 继续攻击

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "再攻击一次"}'
```

重复几次直到敌人 HP 降到 0。

---

### 场景 6: 结束战斗

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "敌人都被击败了，结束战斗吧"}'
```

**预期结果**: AI 会调用 `endBattle(true)` Tool，返回胜利叙事，游戏模式切换回 LOBBY。

---

## 📊 查看游戏状态

随时可以查看当前游戏快照：

```bash
curl http://localhost:8080/api/game/snapshot
```

返回完整的游戏状态 JSON。

---

## 🔄 重置游戏

### 重置对话历史

```bash
curl -X POST http://localhost:8080/api/game/chat/reset
```

### 重置游戏状态

```bash
curl -X POST http://localhost:8080/api/game/act \
  -H "Content-Type: application/json" \
  -d '{"actionType": "RESET_GAME"}'
```

---

## 🧪 使用 Postman 测试

### 导入 Collection

创建一个新的 Postman Collection，添加以下请求：

1. **健康检查**
   - Method: GET
   - URL: `http://localhost:8080/api/health`

2. **获取快照**
   - Method: GET
   - URL: `http://localhost:8080/api/game/snapshot`

3. **AI 对话**
   - Method: POST
   - URL: `http://localhost:8080/api/game/chat`
   - Body (JSON):
     ```json
     {
       "message": "你的消息"
     }
     ```

4. **开始关卡**
   - Method: POST
   - URL: `http://localhost:8080/api/game/act`
   - Body (JSON):
     ```json
     {
       "actionType": "START_LEVEL",
       "payload": {"levelId": "1-1"}
     }
     ```

---

## 🎯 完整游戏流程示例

```bash
# 1. 查看初始状态
curl http://localhost:8080/api/game/snapshot

# 2. AI 查询队伍
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我的队伍有谁？"}'

# 3. 开始关卡（传统 API）
curl -X POST http://localhost:8080/api/game/act \
  -H "Content-Type: application/json" \
  -d '{"actionType": "START_LEVEL", "payload": {"levelId": "1-1"}}'

# 4. AI 战斗 - 第一次攻击
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我要攻击巨型蟾蜍"}'

# 5. AI 战斗 - 第二次攻击
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "继续攻击"}'

# 6. AI 战斗 - 第三次攻击
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "再来一次"}'

# 7. 查看战斗状态
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "敌人还剩多少血？"}'

# 8. 结束战斗
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "结束战斗"}'

# 9. 查看最终状态
curl http://localhost:8080/api/game/snapshot
```

---

## 🐛 故障排查

### 问题 1: 服务启动失败

**错误**: `Cannot resolve spring-boot-starter-parent:4.0.6`

**解决**: 检查 Maven 仓库配置，或使用本地已下载的依赖。

---

### 问题 2: AI 不调用 Tool

**症状**: AI 只返回文本，没有修改游戏状态

**检查**:
1. 查看日志中是否有 Tool 调用记录
2. 确认 `ToolRegistration` 中已注册所有 Tools
3. 检查 System 提示词是否正确加载

**解决**: 查看 `logs/` 目录下的日志文件。

---

### 问题 3: DashScope API 调用失败

**错误**: `AI_UNAVAILABLE: AI 服务暂时不可用`

**检查**:
1. API Key 是否正确
2. 网络是否可以访问 DashScope
3. API 配额是否用完

**解决**: 
```bash
# 测试 API Key
curl -X POST https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation \
  -H "Authorization: Bearer 你的_API_KEY" \
  -H "Content-Type: application/json" \
  -d '{"model":"qwen-plus","input":{"messages":[{"role":"user","content":"你好"}]}}'
```

---

### 问题 4: 对话历史过长

**症状**: AI 响应变慢或失败

**解决**: 重置对话历史
```bash
curl -X POST http://localhost:8080/api/game/chat/reset
```

系统会自动截断超过 20 条的历史消息。

---

## 📚 更多文档

- **API 详细文档**: `docs/API_GUIDE.md`
- **开发进度**: `docs/PROGRESS.md`
- **完成报告**: `docs/COMPLETION_REPORT.md`
- **步骤表**: `docs/STEPS.md`
- **协作规约**: `docs/CONTRIBUTING.md`

---

## 🎉 成功标志

如果你看到以下结果，说明系统运行正常：

1. ✅ 健康检查返回 `{"status":"UP"}`
2. ✅ AI 能够理解自然语言输入
3. ✅ AI 正确调用 Tool（日志中可见）
4. ✅ 游戏状态正确更新
5. ✅ AI 返回生动的叙事文本
6. ✅ 对话保持连贯性

---

## 🚀 下一步

1. **前端集成**: 修改前端调用 `/api/game/chat`
2. **添加更多关卡**: 在 `resources/stages/` 中定义
3. **实现 RAG**: 注入世界观文档
4. **添加更多角色**: 实现招募系统
5. **优化叙事**: 调整 System 提示词

---

**祝你游戏愉快！** 🎮

如有问题，请查看日志或参考详细文档。
