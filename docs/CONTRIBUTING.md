# Isekai 项目协作规约（G-5）

本文档定义人与 AI Agent 在 Isekai 项目中的协作规则，确保 Harness Engineering 原则得到遵守。

---

## 核心原则

### 1. 状态修改必须通过 Tool

**规则**：所有游戏状态（HP/MP、背包、队伍、关卡进度等）的修改必须通过以下方式之一：

- **业务 Tool**：`ModifyHP`、`UseItem`、`RecruitCharacter`、`AdvanceStage` 等
- **GameState 方法**：仅在 Tool 内部或测试中调用
- **HTTP API**：通过 `POST /api/game/act` 触发

**禁止**：
- ❌ AI 在叙事中直接编造数值变化（如"你的 HP 恢复了 50"）
- ❌ 前端直接修改 store 中的状态（必须通过 API 获取新快照）
- ❌ 在 Controller 或 Service 中直接操作 `GameState` 字段

**验证**：
- 单测覆盖所有状态修改路径
- Code Review 检查是否绕过 Tool
- Prompt 回归测试验证 AI 是否正确调用 Tool

---

### 2. PR 必须关联 Step ID

**规则**：每个 PR 的标题或描述必须包含对应的 Step ID（如 `[R-10]`、`[S-2]`）。

**示例**：
```
[R-10] 实现 ModifyHP 和 UseItem Tools

- 添加 ModifyHPTool.java，支持伤害和治疗
- 添加 UseItemTool.java，校验背包数量
- 更新 ToolRegistration 注册新 Tools
- 关联 STEPS.md 的 R-10
```

**好处**：
- 追踪进度：快速定位 PR 对应的开发阶段
- 避免遗漏：确保每个 Step 都有对应实现
- 便于回溯：出问题时可按 Step 定位

---

### 3. Prompt 修改需附带测试

**规则**：修改 System 提示词、Tool 描述、RAG 文档时，必须：

1. **说明修改原因**：解决什么问题或改进什么行为
2. **提供测试用例**：至少 2 个输入示例 + 期望的 Tool 调用
3. **验证回归**：确保旧场景仍然正常工作

**示例**：
```markdown
## Prompt 修改：强调 HP 修改必须调用 Tool

### 原因
AI 有时会在叙事中直接说"你的 HP 恢复了 50"，但没有调用 ModifyHP Tool。

### 修改内容
在 system-v1.txt 中添加：
> **重要**：任何 HP/MP 数值变化必须调用对应 Tool，不得在叙事中编造。

### 测试用例
1. 输入："我喝下治疗药水"
   - 期望：调用 UseItem Tool → 触发 ModifyHP
2. 输入："我攻击青蛙"
   - 期望：调用 AttackEnemy Tool → 触发 ModifyHP（敌人）

### 回归验证
- 原有的"查看状态"、"移动到城外"等非战斗场景仍正常
```

---

## 开发流程

### 分支策略

- `main`：稳定分支，仅接受经过 CI 的 PR
- `feature/[step-id]-[description]`：功能分支，如 `feature/r10-business-tools`
- `fix/[issue-description]`：修复分支

### PR 检查清单

提交 PR 前，确保：

- [ ] 关联了 Step ID（标题或描述）
- [ ] 所有单测通过（`mvn test`）
- [ ] 代码符合项目风格（Java 驼峰命名、TypeScript ESLint）
- [ ] 状态修改通过 Tool 或 GameState 方法
- [ ] 如修改 Prompt，附带测试用例
- [ ] 更新了 `docs/STEPS.md` 的状态（待做 → 已完成）

### Code Review 重点

Reviewer 应检查：

1. **Harness 合规性**：状态修改是否绕过 Tool
2. **测试覆盖**：新增代码是否有对应单测
3. **契约一致性**：API 响应是否符合 `snapshot-schema.md`
4. **错误处理**：是否使用统一的 `GameException` 和错误码
5. **性能考虑**：是否有明显的性能问题（如 N+1 查询、大对象拷贝）

---

## 测试规范

### 单测命名

```java
// ✅ 好的命名：描述行为和期望
@Test
void recruitingFifthMemberShouldThrowPartyFullException() { ... }

// ❌ 差的命名：不清楚测什么
@Test
void testRecruit() { ... }
```

### 测试覆盖要求

| 模块 | 最低覆盖率 | 说明 |
|------|-----------|------|
| `domain` | 90% | 核心业务逻辑，必须高覆盖 |
| `dto` | 50% | 主要测试序列化/反序列化 |
| `web` | 70% | Controller 和异常处理 |
| `tools` | 90% | Tool 的前置条件和状态修改 |

### 测试数据

- 使用 `GameState` 的 `reset()` 方法初始化干净状态
- 避免硬编码魔法数字，使用常量（如 `GameState.PARTY_LIMIT`）
- 测试边界条件：0、负数、上限、空字符串

---

## 错误处理规范

### 使用统一的 GameException

```java
// ✅ 好的错误处理
if (party.size() >= PARTY_LIMIT) {
    throw new GameException(
        GameErrorCode.PARTY_FULL, 
        "队伍人数已达上限", 
        Map.of("limit", PARTY_LIMIT, "current", party.size())
    );
}

// ❌ 差的错误处理
if (party.size() >= 4) {
    throw new RuntimeException("队伍满了");
}
```

### 错误码定义

在 `GameErrorCode` 中定义所有业务错误码：

```java
public enum GameErrorCode {
    INVALID_REQUEST,      // 请求参数错误
    PARTY_FULL,          // 队伍已满
    ITEM_NOT_FOUND,      // 道具不存在
    ITEM_NOT_ENOUGH,     // 道具数量不足
    INVALID_ACTION,      // 非法操作
    BATTLE_NOT_ACTIVE,   // 不在战斗中
    // ...
}
```

---

## AI Agent 协作指南

### 给 AI 的指令模板

当需要 AI 帮助开发时，使用以下模板：

```
请实现 [Step ID]：[任务描述]

要求：
1. 遵循 CONTRIBUTING.md 的规范
2. 状态修改必须通过 Tool
3. 编写对应的单测
4. 更新 STEPS.md 的状态

参考：
- docs/STEPS.md 的 [Step ID] 说明
- docs/contracts/snapshot-schema.md
```

### AI 输出验证

人类 Reviewer 应验证 AI 生成的代码：

1. **是否遵循 Harness 原则**：状态修改路径正确
2. **是否有测试**：单测覆盖主要路径
3. **是否更新文档**：STEPS.md 状态、API 契约等
4. **是否引入新依赖**：如有，需说明理由

---

## 常见问题

### Q: 为什么不能在 AI 叙事中直接修改数值？

**A**: 这会导致前后端状态不一致。AI 的叙事只是"描述"，真正的状态变化必须通过 Tool 执行并体现在新快照中。

### Q: 如果 AI 不调用 Tool 怎么办？

**A**: 
1. 检查 System 提示词是否明确要求调用 Tool
2. 检查 Tool 描述是否清晰
3. 考虑使用强制 Tool 调用模式（如 DashScope 的 `tool_choice`）
4. 添加 Prompt 回归测试（S-5）

### Q: 如何平衡测试覆盖率和开发速度？

**A**: 
- 核心域（`domain`、`tools`）必须高覆盖（90%+）
- DTO、配置类可以低覆盖（50%）
- 优先测试边界条件和错误路径
- 使用 CI 强制要求测试通过

---

## 更新记录

| 日期 | 版本 | 修改内容 |
|------|------|----------|
| 2025-01-XX | v1.0 | 初始版本，定义核心协作规则 |

---

*本文档与 `docs/STEPS.md` 配套使用，共同构成 Isekai 项目的 Guides 层（G 轨道）。*
