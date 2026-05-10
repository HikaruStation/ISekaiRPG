# 🚀 Isekai 项目运行指南

由于 Maven 命令行存在仓库配置问题，推荐使用 IDE 运行项目。

---

## ✅ 前置检查

- [x] 代码无 linter 错误
- [x] IDE 已解析所有依赖
- [x] Java 21 已安装
- [ ] DashScope API Key 已配置

---

## 📝 配置 API Key

### 方法 1: 修改 application.yml（推荐）

编辑 `isekai_backend/src/main/resources/application.yml`：

```yaml
spring:
  ai:
    dashscope:
      api-key: sk-你的真实API_KEY  # 替换这里
```

### 方法 2: 使用环境变量

在 IDE 的运行配置中添加环境变量：
```
DASHSCOPE_API_KEY=sk-你的真实API_KEY
```

---

## 🎮 启动项目

### 使用 IntelliJ IDEA

1. **找到主类**
   - 打开 `isekai_backend/src/main/java/com/chsim/isekai/IsekaiApplication.java`

2. **运行项目**
   - 点击类名旁边的绿色运行按钮 ▶️
   - 或右键 → `Run 'IsekaiApplication'`
   - 或使用快捷键 `Shift + F10`

3. **查看日志**
   - 在 Run 窗口查看启动日志
   - 看到 "Started IsekaiApplication" 表示启动成功

4. **验证启动**
   - 服务运行在 `http://localhost:8080`
   - 打开浏览器访问 `http://localhost:8080/api/health`
   - 应该看到 `{"status":"UP"}`

---

## 🧪 测试 API

### 1. 健康检查

**浏览器访问**:
```
http://localhost:8080/api/health
```

**或使用 curl**:
```bash
curl http://localhost:8080/api/health
```

**预期响应**:
```json
{"status":"UP"}
```

---

### 2. 获取游戏快照

```bash
curl http://localhost:8080/api/game/snapshot
```

**预期响应**:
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

### 3. 测试 AI 对话（核心功能）

#### 场景 1: 查询队伍状态

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"我的队伍情况怎么样？\"}"
```

**预期行为**:
- AI 调用 `queryState` Tool
- 返回队伍信息的叙事描述

---

#### 场景 2: 开始战斗

先用传统 API 开始关卡：

```bash
curl -X POST http://localhost:8080/api/game/act \
  -H "Content-Type: application/json" \
  -d "{\"actionType\": \"START_LEVEL\", \"payload\": {\"levelId\": \"1-1\"}}"
```

**预期响应**:
```json
{
  "reply": {
    "text": "你接下了任务，城外传来巨型蟾蜍的低鸣。战斗开始。",
    "speaker": "旁白",
    "toolEvents": [...]
  },
  "snapshot": {
    "mode": "BATTLE",
    ...
  }
}
```

---

#### 场景 3: AI 战斗攻击

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"我要攻击巨型蟾蜍\"}"
```

**预期行为**:
- AI 理解攻击意图
- 调用 `attack` Tool
- 造成伤害（5-9 点）
- 返回生动的战斗叙事

**查看日志**:
在 IDE 的 Run 窗口中，你应该看到类似：
```
INFO  isekaiManus的思考：...
INFO  isekaiManus选择了 1 个工具来使用
INFO  工具名称：attack，参数：{"attackerId":"kazuma","targetId":"giant_toad_1","skillName":"basic attack"}
INFO  工具 attack 返回的结果：佐藤和真 使用 普通攻击 攻击 巨型蟾蜍，造成 7 点伤害！...
```

---

#### 场景 4: 继续攻击

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"再攻击一次\"}"
```

重复几次直到敌人 HP 降到 0。

---

#### 场景 5: 查看战斗状态

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"敌人还剩多少血？\"}"
```

**预期行为**:
- AI 调用 `queryState(battle)` Tool
- 返回当前战况描述

---

#### 场景 6: 结束战斗

```bash
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"敌人都被击败了，结束战斗吧\"}"
```

**预期行为**:
- AI 调用 `endBattle(true)` Tool
- 游戏模式从 BATTLE 切换回 LOBBY
- 返回胜利叙事

---

## 🐛 故障排查

### 问题 1: 启动失败 - 端口被占用

**错误**: `Port 8080 was already in use`

**解决**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <进程ID> /F

# 或修改端口
# 在 application.yml 中添加：
server:
  port: 8081
```

---

### 问题 2: AI 不响应

**症状**: `/chat` 端点超时或无响应

**检查**:
1. API Key 是否正确配置
2. 网络是否可以访问 DashScope
3. 查看 IDE 日志中的错误信息

**测试 API Key**:
```bash
curl -X POST https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation \
  -H "Authorization: Bearer sk-你的API_KEY" \
  -H "Content-Type: application/json" \
  -d '{"model":"qwen-plus","input":{"messages":[{"role":"user","content":"你好"}]}}'
```

---

### 问题 3: AI 不调用 Tool

**症状**: AI 只返回文本，没有修改游戏状态

**检查 IDE 日志**:
- 查找 "isekaiManus选择了 X 个工具来使用"
- 如果是 0 个，说明 AI 没有调用 Tool

**可能原因**:
1. System 提示词没有正确加载
2. Tool 注册失败
3. AI 模型理解有偏差

**解决**:
- 查看日志中是否有 "加载 System 提示词失败" 的警告
- 确认 `resources/prompts/system-v1.txt` 文件存在
- 尝试更明确的指令，如 "使用攻击工具攻击青蛙"

---

### 问题 4: 对话历史过长

**症状**: 响应变慢或失败

**解决**:
```bash
# 重置对话历史
curl -X POST http://localhost:8080/api/game/chat/reset
```

系统会自动截断超过 20 条的历史消息。

---

## 📊 验证清单

完成以下测试，确保系统正常运行：

- [ ] 服务成功启动
- [ ] 健康检查返回 UP
- [ ] 获取快照成功
- [ ] AI 能理解自然语言
- [ ] AI 正确调用 Tool（日志可见）
- [ ] 游戏状态正确更新
- [ ] AI 返回生动的叙事
- [ ] 对话保持连贯性
- [ ] 战斗流程完整（开始→攻击→结束）

---

## 🎯 完整测试脚本

创建一个测试脚本 `test-api.sh`（或 `.bat`）：

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"

echo "1. 健康检查..."
curl $BASE_URL/api/health
echo -e "\n"

echo "2. 获取初始快照..."
curl $BASE_URL/api/game/snapshot
echo -e "\n"

echo "3. AI 查询队伍..."
curl -X POST $BASE_URL/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我的队伍有谁？"}'
echo -e "\n"

echo "4. 开始关卡..."
curl -X POST $BASE_URL/api/game/act \
  -H "Content-Type: application/json" \
  -d '{"actionType": "START_LEVEL", "payload": {"levelId": "1-1"}}'
echo -e "\n"

echo "5. AI 战斗 - 第一次攻击..."
curl -X POST $BASE_URL/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "我要攻击巨型蟾蜍"}'
echo -e "\n"

echo "6. AI 战斗 - 第二次攻击..."
curl -X POST $BASE_URL/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "继续攻击"}'
echo -e "\n"

echo "7. 查看战斗状态..."
curl -X POST $BASE_URL/api/game/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "敌人还剩多少血？"}'
echo -e "\n"

echo "测试完成！"
```

---

## 📚 相关文档

- 📖 **API 详细文档**: `docs/API_GUIDE.md`
- 🚀 **快速开始**: `docs/QUICKSTART.md`
- 📊 **进度报告**: `docs/PROGRESS.md`
- 🎉 **最终总结**: `docs/FINAL_SUMMARY.md`

---

## 🎉 成功标志

如果你看到以下结果，说明系统运行正常：

1. ✅ 服务启动日志显示 "Started IsekaiApplication"
2. ✅ 健康检查返回 `{"status":"UP"}`
3. ✅ AI 能够理解自然语言输入
4. ✅ IDE 日志显示 Tool 调用记录
5. ✅ 游戏状态正确更新
6. ✅ AI 返回生动的叙事文本
7. ✅ 对话保持连贯性

---

**祝你测试顺利！** 🎮✨

如有问题，请查看 IDE 的 Run 窗口日志，或参考故障排查部分。
