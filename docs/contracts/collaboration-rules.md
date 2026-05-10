# Agent/人协作规约（G-5）

本规约用于约束人类开发者与 AI Agent 在本项目中的协作方式，避免绕过 Harness 直接堆功能。

## 基本原则

1. 先看步骤号：每个实质改动都应能对应 `docs/STEPS.md` 中的一个 Step id。
2. 先契约后实现：涉及 HTTP、快照、Tool 入参/出参时，先更新 `docs/contracts/`。
3. 状态唯一真源：游戏数值以服务端 `GameState` 为准，前端只缓存和展示快照。
4. 改数值必须经边界：HP/MP、背包、关卡推进、招募等只能通过服务端状态方法、HTTP API 或业务 Tool 改变。
5. AI 只能建议：模型输出的自然语言不能直接成为数值变更依据；必须由 Tool/API 执行并返回快照。

## 代码改动要求

- 新增状态字段时，同步检查：
  - `GameState`
  - 快照 DTO
  - `docs/contracts/snapshot-schema.md`
  - 相关测试
- 新增 HTTP 接口时，同步检查：
  - `docs/contracts/game-api.md`
  - Controller 请求/响应 DTO
  - 契约或 MockMvc 测试
- 新增 Tool 时，同步检查：
  - Tool 是否是唯一改数入口之一
  - before/after 单测
  - 失败错误码是否稳定

## PR/提交自检项

提交说明或 PR 描述建议包含：

- Step id：如 `R-4`、`S-1`
- 是否改变快照 schema：是/否
- 是否改变数值规则：是/否
- 已运行验证：如 `mvn test`、`npm run build`
- 若未补测试，说明原因与后续 Step

## 禁止事项

- 禁止前端长期维护一套与后端冲突的权威游戏状态。
- 禁止在 Prompt 中塞入可变对象引用或未裁剪的大段内部状态。
- 禁止让 AI 文案“声称”扣血、回血、消耗道具但服务端快照没有对应变化。
- 禁止绕过队伍上限、背包数量等业务规则直接写字段。
