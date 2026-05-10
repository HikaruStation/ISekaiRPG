# 🎮 Isekai - AI 驱动的异世界冒险游戏

一个基于 Spring AI 和 DashScope 的 AI 驱动文字冒险游戏，采用 Harness Engineering 方法论开发。

---

## 📖 项目简介

Isekai 是一个类似《为美好的世界献上祝福》的异世界冒险游戏，玩家通过**自然语言**与 AI 交互，进行战斗、探索和冒险。

### 核心特性

- 🤖 **AI 驱动**: 使用阿里云 DashScope (Qwen) 模型理解玩家意图
- 🎯 **Tool 系统**: AI 通过 Tool 调用修改游戏状态，确保数值准确
- 💬 **自然语言交互**: 玩家用自然语言输入，AI 生成生动的叙事
- 🎭 **上下文感知**: 智能的对话历史管理，保持叙事连贯性
- 🏗️ **Harness Engineering**: 可测试、可约束、可观测的架构

---

## 🚀 快速开始

### 前置要求

- Java 21+
- IntelliJ IDEA（推荐）
- DashScope API Key（[获取地址](https://dashscope.aliyun.com/)）

### 1. 配置 API Key

编辑 `isekai_backend/src/main/resources/application.yml`：

```yaml
spring:
  ai:
    dashscope:
      api-key: sk-你的真实API_KEY  # 替换这里
```

### 2. 启动项目

**使用 IDE（推荐）**:
1. 打开 `IsekaiApplication.java`
2. 点击绿色运行按钮 ▶️
3. 等待启动完成

**使用 Maven**（如果仓库配置正确）:
```bash
cd isekai_backend
mvn spring-boot:run
```

### 3. 测试 API

```bash
# 健康检查
curl http://localhost:8080/api/health

# AI 对话
curl -X POST http://localhost:8080/api/game/chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"我的队伍有谁？\"}"
```

或运行测试脚本：
```bash
# Windows
test-api.bat

# Linux/Mac
chmod +x test-api.sh
./test-api.sh
```

---

## 🎮 游戏玩法

### 自然语言交互示例

```
玩家: "我的队伍有谁？"
AI: 调用 queryState → "目前队伍中只有你一个人——佐藤和真..."

玩家: "我要攻击巨型蟾蜍"
AI: 调用 attack → "和真冲上前去，挥出短剑！造成了 7 点伤害！..."

玩家: "我受伤了，喝治疗药水"
AI: 调用 modifyHP → "你喝下药水，HP 恢复了 12 点！..."

玩家: "敌人还剩多少血？"
AI: 调用 queryState(battle) → "巨型蟾蜍还剩 11/18 HP..."

玩家: "结束战斗"
AI: 调用 endBattle → "战斗胜利！你们回到了公会..."
```

---

## 🏗️ 架构设计

### Harness Engineering 方法论

```
Guides (文档先行)
  ├─ agent.md (产品真源)
  ├─ STEPS.md (步骤表)
  └─ API_GUIDE.md (API 文档)

Runtime Harness (运行时束具)
  ├─ GameState (状态真源)
  ├─ Tools (唯一修改入口)
  └─ ChatOrchestrator (AI 编排)

Sensors (反馈传感)
  ├─ 单元测试
  └─ 契约测试

Observability (可观测性)
  └─ 结构化日志
```

### 技术栈

**后端**:
- Spring Boot 3.2.5
- Spring AI Alibaba
- DashScope (Qwen-Plus)
- Java 21

**前端**:
- Vue 3
- TypeScript
- Naive UI
- Vite

---

## 📊 项目进度

**第一阶段完成度**: 85% ✅

| 模块 | 状态 | 说明 |
|------|------|------|
| 游戏状态管理 | ✅ | GameState 聚合根 |
| HTTP API | ✅ | REST 端点 |
| 业务 Tools | ✅ | 4 个核心 Tool |
| AI 编排 | ✅ | ChatOrchestrator |
| 会话记忆 | ✅ | 自动管理 |
| System 提示词 | ✅ | 版本化模板 |
| 单元测试 | ✅ | 核心逻辑覆盖 |
| 前端对接 | ⏳ | 待完成 |
| RAG 系统 | ⏳ | 待完成 |

---

## 📚 文档

### 开发文档
- 📋 [步骤表](docs/STEPS.md) - 完整的开发步骤
- 📊 [进度报告](docs/PROGRESS.md) - 当前进度
- 🎉 [最终总结](docs/FINAL_SUMMARY.md) - 完成情况
- 🤝 [协作规约](docs/CONTRIBUTING.md) - 开发规范

### 使用文档
- 🚀 [快速开始](docs/QUICKSTART.md) - 快速上手指南
- 📖 [API 指南](docs/API_GUIDE.md) - 详细的 API 文档
- 🎮 [运行指南](docs/RUN_GUIDE.md) - 运行和测试

### 设计文档
- 🎯 [产品设计](agent.md) - 产品真源
- 📝 [API 契约](docs/contracts/) - 接口定义
- 🔧 [快照 Schema](docs/contracts/snapshot-schema.md) - 数据结构

---

## 🎯 核心功能

### 已实现

- ✅ **游戏状态管理**: 队伍、背包、战斗状态
- ✅ **AI 对话系统**: 自然语言理解和生成
- ✅ **Tool 调用**: QueryState, ModifyHP, Attack, EndBattle
- ✅ **会话记忆**: 自动截断和场景感知清空
- ✅ **战斗系统**: 回合制战斗，伤害计算
- ✅ **道具系统**: 背包管理，道具使用

### 待实现

- ⏳ **RAG 系统**: 世界观文档检索
- ⏳ **关卡系统**: YAML 配置的关卡数据
- ⏳ **招募系统**: 抽卡和角色招募
- ⏳ **前端集成**: Vue 前端接入真实 API
- ⏳ **存档系统**: 导出/导入游戏进度

---

## 🧪 测试

### 运行测试

```bash
# 单元测试（需要 Maven 仓库配置正确）
cd isekai_backend
mvn test

# 或在 IDE 中运行测试类
```

### 测试覆盖

- ✅ `GameStateTests` - 状态机测试
- ✅ `GameServiceToolTests` - Tool 功能测试
- ✅ `MessageHistoryTests` - 会话记忆测试

---

## 🐛 故障排查

### Maven 仓库问题

如果 `mvn` 命令失败，使用 IDE 运行：
1. 打开 `IsekaiApplication.java`
2. 点击运行按钮 ▶️

### AI 不调用 Tool

检查：
1. API Key 是否正确
2. 查看 IDE 日志中的 Tool 调用记录
3. System 提示词是否正确加载

详细故障排查见 [运行指南](docs/RUN_GUIDE.md)。

---

## 🤝 贡献

本项目采用 Harness Engineering 方法论，请阅读 [协作规约](docs/CONTRIBUTING.md) 了解：

- 状态修改必须通过 Tool
- PR 必须关联 Step ID
- Prompt 修改需附带测试

---

## 📄 许可证

MIT License

---

## 🙏 致谢

- [Spring AI](https://spring.io/projects/spring-ai) - AI 集成框架
- [DashScope](https://dashscope.aliyun.com/) - 阿里云大模型服务
- [Naive UI](https://www.naiveui.com/) - Vue 3 组件库

---

## 📞 联系方式

- 项目文档: `docs/`
- 问题反馈: 查看日志或参考故障排查文档

---

**开始你的异世界冒险吧！** 🎮✨

```
你站在阿克塞尔冒险者公会的公告板前，
新的任务正等待领取...
```
