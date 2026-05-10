# Isekai 项目 — Harness Engineering 步骤表

与 [`agent.md`](../agent.md) 对齐；**单机、全内存、无 SQL 一期** 为前提。本表按 **Harness Engineering** 组织：先束具（可测、可约束、可观测），再在束具上叠产品能力。

---

## 1. 方法论：Harness Engineering 在本项目中的含义

在 AI Agent 时代，**Harness Engineering** 强调：可靠性的主战场不在「换更大模型」，而在 **模型外围的束具**——环境、约束、反馈与改进闭环。

| 维度 | 英文习惯称呼 | 在本项目中的含义 | 你要交付什么 |
|------|----------------|------------------|--------------|
| **Guides** | 前馈指引 | 人与 Agent 在写代码前就能对齐的真源 | `agent.md`、本 `STEPS`、API/状态 JSON 契约、目录与命名约定 |
| **Runtime Harness** | 运行时束具 | 状态真源、Tool 边界、编排管道——模型只能「建议」，系统负责「允许与生效」 | 内存 `GameState`、仅 Tool 改数、DashScope 编排层、HTTP 边界 |
| **Sensors** | 反馈传感 | 自动验证束具是否被违反、回归是否通过 | 单测（状态机/Tool）、契约测试、CI（编译/测试/静态检查） |
| **Observability & Guardrails** | 观测与护栏 | 线上可诊断、成本与滥用可控 | 结构化日志、超时、限流、输入长度、Token/调用预算 |
| **Delivery Slices** | 垂直切片 | 在已通过束具检查的轨道上发功能 | RAG、关卡 YAML、前端接真 API、抽卡 UI 等 |

**推进原则**：**Guides 先行 → Runtime Harness 最小闭环 → Sensors 跟上 → Guardrails 随流量增加 → Delivery 切片逐个挂载。** 换模型只微调；换束具决定系统能不能长期跑。

---

## 2. 总览表（Harness 轨道 → 目标）

| 轨道 | 名称 | 目标概要 | 关键交付物 |
|:----:|------|----------|------------|
| **G** | Guides | 任何实现/Agent 可被同一真源约束 | `agent.md`、API & 快照契约、错误码表、PR 自检项 |
| **R** | Runtime Harness | 可运行的「状态 + 编排 + Tool」内核 | `GameState`、快照 DTO、游戏 REST、Chat 编排、`ToolCallAgent` 与业务 Tools |
| **S** | Sensors | 改状态/改提示词都有自动化兜底 | 单测、（可选）契约/E2E 冒烟、CI 流水线 |
| **O** | Observability & Guardrails | 可调、可防炸、可算账 | 日志字段、超时、限流、输入与上下文上限 |
| **D** | Delivery Slices | 玩家可见能力在束具上迭代 | RAG、关卡数据、前端接 API、抽卡、存档导出等 |

---

## 3. 轨道 G — Guides（前馈指引）

| Step | 任务 | 说明 | 状态 |
|:----:|------|------|:----:|
| **G-1** | 产品真源 | `agent.md` 与玩法约束（队伍上限、战斗双模式、全内存）保持唯一口径 | 已有 |
| **G-2** | 本步骤表 | `docs/STEPS.md`（Harness 版）为进度真源；大改同步回 `agent.md` §7 | 已有 |
| **G-3** | API 契约优先 | 在实现 `POST /game/act` 等之前，先写请求/响应 JSON 示例（见 `docs/contracts/game-api.md`） | 已有 |
| **G-4** | 快照 schema | 前端与 AI system 共用「游戏快照」字段约定（版本号 `schemaVersion` 建议预留）<br>• 定义 `GameSnapshot` DTO 包含：`schemaVersion`、`mode`（lobby/battle）、`stage`、`party`、`inventory`、`battleState`<br>• 在 `docs/contracts/` 下创建 `game-snapshot-schema.json` 或 `.md` | 待做 |
| **G-5** | Agent/人协作规约 | 例如：改数值必须经 Tool；PR 描述链接对应 Step id<br>• 创建 `docs/CONTRIBUTING.md` 明确：所有游戏状态修改必须通过 Tool<br>• PR 模板要求关联 Step ID（如 `[R-10]`）<br>• Prompt 修改需附带测试用例或回归验证 | ✅ 已完成 |

---

## 4. 轨道 R — Runtime Harness（运行时束具）

| Step | 任务 | 说明 | 状态 |
|:----:|------|------|:----:|
| **R-1** | 聚合根 `GameState` | 关卡、模式（大厅/战斗）、队伍≤4、背包、战斗中敌人等 **唯一真源**<br>• 创建 `domain/GameState.java`：包含 `GameMode`（enum）、`currentStage`、`Party`（max 4）、`Inventory`、`BattleState`<br>• 所有字段私有，仅通过方法修改并校验不变式（如队伍上限）<br>• 实现 `toSnapshot()` 方法生成只读快照 | ✅ 已完成 |
| **R-2** | 快照 DTO | 对外只读 JSON；禁止把可变引用直接塞进 Prompt<br>• 创建 `dto/GameSnapshot.java` 作为不可变记录（record）<br>• 包含 `schemaVersion`、所有游戏状态的只读视图<br>• Jackson 序列化配置，确保日期/枚举格式统一 | ✅ 已完成 |
| **R-3** | 持有策略 | 单机单档：`@Service` 单例；后续多 Tab 再 `sessionId`<br>• 创建 `GameStateService` 单例持有唯一 `GameState` 实例<br>• 提供 `getSnapshot()`、`executeAction(Action)` 等线程安全方法<br>• 预留 `sessionId` 字段但暂不使用 | ✅ 已完成 |
| **R-4** | 游戏 HTTP | `GET` 快照、`POST` 行动（可先同步返回「文本 + 新快照」）<br>• `GET /api/game/snapshot` 返回当前 `GameSnapshot`<br>• `POST /api/game/act` 接收 `{action: string}`，返回 `{narrative: string, snapshot: GameSnapshot}`<br>• 错误返回统一格式：`{error: string, code: string}` | ✅ 已完成 |
| **R-5** | CORS 与 `/api` 前缀 | 与 `frontend` Vite 代理一致<br>• 配置 `WebMvcConfigurer` 允许 `localhost:5173` 跨域<br>• 确保所有游戏 API 路径以 `/api` 开头 | ✅ 已完成 |
| **R-6** | 健康检查 | `GET /api/health` 或 Actuator，便于 Harness 与部署探测<br>• 启用 Spring Boot Actuator 的 `/actuator/health` 端点<br>• 或自定义 `/api/health` 返回 `{status: "UP", timestamp: ...}` | ✅ 已完成 |
| **R-7** | Chat 编排层 | Controller → 组装 Prompt（含快照）→ `IsekaiManus` / `ChatClient`<br>• 创建 `ChatOrchestrator` 服务：接收用户输入 + 当前快照<br>• 组装完整 Prompt：System 提示词 + 快照 JSON + 历史消息 + 用户输入<br>• 调用 `IsekaiManus` 或 `ChatClient`，处理 Tool 调用循环<br>• 返回最终叙事文本 | ✅ 已完成 |
| **R-8** | System 提示词 | 世界观摘要 + 战斗规则（纯叙事 vs Tool 改数）写进版本化模板<br>• 在 `resources/prompts/system-v1.txt` 定义：世界观、角色设定、战斗规则<br>• 明确：**数值修改必须调用 Tool，叙事可自由发挥**<br>• 包含快照 JSON 的解读说明和 Tool 使用示例 | ✅ 已完成 |
| **R-9** | 会话记忆 | 与战斗绑定的 `messageList` 或等价结构；边界与清空规则明确<br>• `GameState` 中维护 `List<Message>` 记录对话历史<br>• 规则：进入新关卡清空历史；战斗中保留；大厅模式保留最近 N 轮<br>• 实现历史截断策略（如保留最近 20 条或 4000 tokens） | ✅ 已完成 |
| **R-10** | 业务 Tools | HP/MP、消耗品、关卡推进、招募校验等 **仅此处** 改 `GameState`<br>• 实现核心 Tools：`ModifyHP`、`UseItem`、`RecruitCharacter`、`AdvanceStage`、`StartBattle`、`EndBattle`<br>• 每个 Tool 包含：参数校验、前置条件检查、状态修改、返回结果描述<br>• 使用 Spring AI 的 `@Tool` 注解或函数描述 JSON | ✅ 已完成 |
| **R-11** | （可选）SSE | 流式叙事；与前端 Reader、超时（O 轨道）一起设计<br>• 实现 `POST /api/game/act/stream` 返回 `text/event-stream`<br>• 前端使用 `EventSource` 或 `fetch` + `ReadableStream` 接收<br>• 设置合理超时（如 30s）和心跳机制 | 待做 |

---

## 5. 轨道 S — Sensors（反馈传感）

| Step | 任务 | 说明 | 状态 |
|:----:|------|------|:----:|
| **S-1** | 状态机单测 | 例：队伍满 4 不可再招募；背包数量为 0 使用失败；青蛙 HP≤0 后行为<br>• 创建 `GameStateTest.java`：测试队伍上限、背包边界、HP/MP 范围<br>• 测试状态转换：大厅 ↔ 战斗、关卡推进条件<br>• 测试不变式：非法操作抛出异常或返回错误 | ✅ 已完成 |
| **S-2** | Tool 单测 | 每个 Tool 对给定 `GameState` 的 before/after 断言<br>• 为每个 Tool 创建测试类（如 `ModifyHPToolTest`）<br>• 测试正常路径：参数合法、状态正确修改<br>• 测试边界与异常：参数非法、前置条件不满足、状态回滚 | ✅ 已完成 |
| **S-3** | API 契约测试 | `GET` 快照 JSON 与 `G-4` schema 一致；`POST` 非法状态返回约定错误码<br>• 使用 `@WebMvcTest` 或 `RestAssured` 测试 API 契约<br>• 验证响应 JSON 结构、字段类型、必填项<br>• 测试错误场景：400/404/500 返回格式统一 | 待做 |
| **S-4** | CI 流水线 | `mvn test` + `npm run build`（及后续 `npm run test`）在 PR 上必跑<br>• 创建 `.github/workflows/ci.yml` 或等价配置<br>• 后端：Java 17、Maven 测试、编译检查<br>• 前端：Node.js、依赖安装、构建验证<br>• PR 合并前必须通过所有检查 | 待做 |
| **S-5** | （可选）Prompt 回归夹 | 固定输入集 + 期望「必须调用的 Tool 名」或快照 diff 阈值<br>• 创建 `test/resources/prompt-regression/` 存放测试用例<br>• 每个用例包含：初始快照、用户输入、期望调用的 Tool 列表<br>• 集成测试验证：给定输入是否触发正确的 Tool 调用<br>• 可使用 mock LLM 或真实调用（成本考虑） | 待做 |

---

## 6. 轨道 O — Observability & Guardrails（观测与护栏）

| Step | 任务 | 说明 | 状态 |
|:----:|------|------|:----:|
| **O-1** | 结构化日志 | `traceId` / 关卡 id / 模型耗时 / 是否发生 Tool 调用<br>• 使用 SLF4J + Logback，配置 JSON 格式输出<br>• 每次 AI 调用记录：`traceId`、`stageId`、`userInput`、`modelLatency`、`toolsCalled`、`tokenUsage`<br>• 使用 MDC 传递 `traceId` 跨层级 | 待做 |
| **O-2** | 超时与重试边界 | DashScope 调用超时；对用户返回降级文案<br>• 配置 `ChatClient` 超时（如 15s）<br>• 实现重试策略：网络错误重试 2 次，业务错误不重试<br>• 超时或失败返回友好降级文案："系统繁忙，请稍后再试" | 待做 |
| **O-3** | 限流 | 单机也可防误触：同一 IP 或会话的请求间隔/并发上限<br>• 使用 Guava RateLimiter 或 Bucket4j 实现<br>• 限制：单 IP 每秒最多 2 次请求，单会话最多 1 个并发请求<br>• 超限返回 429 状态码和 `RATE_LIMIT_EXCEEDED` 错误码 | 待做 |
| **O-4** | 输入与上下文上限 | 玩家单条字数、历史轮数、RAG 注入条数上限<br>• 用户输入限制：单条最多 500 字符<br>• 历史消息：最多保留 20 轮或 4000 tokens<br>• RAG 检索：最多注入 3 条相关文档，每条最多 500 tokens<br>• 超限时截断并记录日志 | 待做 |
| **O-5** | 成本意识 | Token/调用量粗算或配额告警（可先日志后面板）<br>• 每次调用记录 `promptTokens`、`completionTokens`、`totalTokens`<br>• 实现简单计数器：每日调用次数、累计 token 数<br>• 达到阈值（如日调用 1000 次）时发送告警日志<br>• 可选：暴露 `/api/admin/usage` 端点查看统计 | 待做 |

---

## 7. 轨道 D — Delivery Slices（在束具上的产品切片）

> 依赖：**G-4、R-4、R-7、R-10** 至少形成最小闭环后再大规模投入；**S-1～S-3** 应持续跟进。

| Step | 任务 | 说明 | 状态 |
|:----:|------|------|:----:|
| **D-1** | RAG 文档与索引 | Markdown 分块、Embedding、内存 `VectorStore`、Advisor 注入<br>• 准备世界观文档：`resources/knowledge/world.md`、`characters.md`、`rules.md`<br>• 使用 Spring AI 的 `DocumentReader` 分块（chunk size 500，overlap 50）<br>• 使用 DashScope Embedding API 生成向量<br>• 存储到内存 `SimpleVectorStore`（单机足够）<br>• 实现 `QuestionAnswerAdvisor` 在每次对话前检索相关文档注入 Prompt | 待做 |
| **D-2** | 关卡与战前剧情 | classpath YAML/JSON；`1-1` 等加载与战前播放<br>• 创建 `resources/stages/` 目录，定义关卡配置：`stage-1-1.yml`<br>• 每个关卡包含：`id`、`name`、`preStory`（战前剧情）、`enemies`（敌人配置）、`rewards`<br>• 实现 `StageLoader` 服务加载关卡数据<br>• 进入关卡时播放 `preStory`，战斗结束后发放 `rewards` | 待做 |
| **D-3** | 前端接真 API | 替换 `gameDemo` 离线 store；路由拆分大厅/战斗<br>• 修改前端 store 从 `/api/game/snapshot` 获取状态<br>• 用户输入通过 `/api/game/act` 发送，接收叙事和新快照<br>• 根据 `snapshot.mode` 切换路由：`/lobby` 或 `/battle`<br>• 移除或保留 `gameDemo` 作为离线演示模式 | 待做 |
| **D-4** | 背包与对话一致 | 前后端同一「使用道具」语义（对齐当前演示交互）<br>• 前端背包 UI 点击道具时，发送自然语言："使用生命药水"<br>• 后端 AI 理解意图，调用 `UseItem` Tool 修改状态<br>• 返回叙事："你使用了生命药水，恢复了 50 HP"<br>• 前端更新快照显示新的 HP 和背包数量 | 待做 |
| **D-5** | 抽卡与招募 | 卡池配置 + Tool 校验 + Naive UI 表现<br>• 创建 `resources/gacha/pools.yml` 定义卡池：角色列表、稀有度、概率<br>• 实现 `GachaService`：抽卡逻辑、保底机制、概率计算<br>• 实现 `RecruitCharacter` Tool：校验队伍上限、添加角色到队伍<br>• 前端使用 Naive UI 的卡片、动画展示抽卡结果<br>• 对话中可触发："我要抽卡" → AI 调用抽卡 Tool → 返回结果 | 待做 |
| **D-6** | 存档导出/导入 | JSON 文件恢复内存态（仍可无 SQL）<br>• 实现 `GET /api/game/save` 导出当前 `GameState` 为 JSON 文件<br>• 实现 `POST /api/game/load` 上传 JSON 文件恢复状态<br>• 包含完整性校验：版本号、必填字段、数据合法性<br>• 前端提供"保存进度"和"读取存档"按钮<br>• 可选：自动保存到 `localStorage` 作为快速恢复 | 待做 |

---

## 8. 依赖顺序（Harness 视角）

```text
G（契约与文档）────────────────────────────┐
                                           ▼
R-1～R-4（状态 + HTTP）─────────────────────┤ 最小可演示「非 AI」闭环
                                           ▼
R-7～R-10（编排 + Tool）+ S-1～S-3（测试）───┤ 最小可演示「AI + 规则」闭环
                                           ▼
O-1～O-4（观测与护栏）← 流量/成本上升时加强
                                           ▼
D-1～D-6（RAG / 关卡 / UI / 抽卡 / 存档）───┘ 垂直切片，可并行但不得绕过 R/S
```

---

## 9. 与旧「阶段 0～9」编号的对照（便于迁移）

| 旧阶段 | 主要映射 |
|--------|----------|
| 0 工程基座 | **G-3～G-5** + **R-5、R-6** |
| 1 游戏域 | **R-1～R-3** |
| 2 HTTP API | **R-4** |
| 3 AI 对话 | **R-7～R-9、R-11** |
| 4 Tool | **R-10** |
| 5 RAG | **D-1** |
| 6 关卡 | **D-2** |
| 7 前端对接 | **D-3、D-4** |
| 8 抽卡 | **D-5** |
| 9 打磨 | **S-4、O-*、D-6** |

---

## 10. 与当前仓库的对应关系

| 已有 | 位置 |
|------|------|
| 产品与 UI 真源 | `agent.md` |
| Spring AI Alibaba + DashScope | `isekai_backend` / `application.yml` |
| Agent 骨架 + `IsekaiManus` + `ToolCallAgent` | `isekai_backend` … `agent` |
| 前端栈 + 战斗/背包离线演示 | `frontend/`（`GameDemoView` + `gameDemo` store） |

---

## 11. 实施建议与优先级

### 第一阶段：最小可验证闭环（1-2 周）
**目标**：证明 Harness 架构可行，能跑通"状态 → Tool → 快照"流程

1. **G-3、G-4**：先定义 API 契约和快照 schema
2. **R-1、R-2、R-3**：实现 `GameState` 核心聚合根
3. **R-4、R-6**：暴露 HTTP 端点，可手动测试
4. **S-1、S-2**：编写状态机和 Tool 单测
5. **验收标准**：`curl` 可获取快照，单测全绿

### 第二阶段：AI 编排接入（1-2 周）
**目标**：AI 能理解快照、调用 Tool、返回叙事

1. **R-7、R-8**：实现 Chat 编排层和 System 提示词
2. **R-9**：添加会话记忆管理
3. **R-10**：实现核心业务 Tools（HP/MP、道具、招募）
4. **S-3**：API 契约测试确保响应格式正确
5. **O-1、O-2**：添加日志和超时保护
6. **验收标准**：Postman 发送"攻击青蛙"，AI 调用 `ModifyHP` Tool，返回叙事和新快照

### 第三阶段：前端对接与核心玩法（2-3 周）
**目标**：玩家可在浏览器中完整体验战斗和招募

1. **D-2**：准备 1-2 个关卡配置
2. **D-3、D-4**：前端接入真实 API，替换离线 store
3. **D-5**：实现抽卡和招募功能
4. **O-3、O-4**：添加限流和输入上限保护
5. **S-4**：配置 CI 流水线
6. **验收标准**：完整游玩一个关卡，抽卡招募角色，前后端状态一致

### 第四阶段：RAG 与打磨（1-2 周）
**目标**：提升叙事质量，完善可观测性

1. **D-1**：接入 RAG，注入世界观文档
2. **D-6**：实现存档导出/导入
3. **O-5**：添加成本监控
4. **R-11**（可选）：实现 SSE 流式输出
5. **S-5**（可选）：Prompt 回归测试
6. **G-5**：完善协作规约和 PR 模板
7. **验收标准**：AI 叙事符合世界观，可保存/读取进度，成本可控

---

## 12. 关键风险与缓解

| 风险 | 影响 | 缓解措施 |
|------|------|----------|
| AI 不调用 Tool，直接编造数值 | 状态不一致，游戏崩溃 | **R-8** 强调 System 提示词；**S-5** 回归测试；考虑强制 Tool 调用模式 |
| 上下文超限，历史消息过长 | 调用失败或成本暴涨 | **O-4** 严格截断；**R-9** 清空规则；监控 token 使用 |
| 前后端快照不同步 | UI 显示错误 | **G-4** 统一 schema；**S-3** 契约测试；版本号校验 |
| DashScope 调用超时或限流 | 用户体验差 | **O-2** 超时重试；**O-3** 前置限流；降级文案 |
| 单机内存不足（大量 RAG 文档） | OOM | 限制文档数量；使用分页加载；监控内存使用 |
| 测试覆盖不足，改动易破坏 | 回归频繁 | **S-1～S-4** 优先级高；PR 必须跑测试；增量覆盖 |

---

## 13. 成功指标

### 技术指标
- [ ] 单测覆盖率 ≥ 70%（核心域 ≥ 90%）
- [ ] API 响应时间 P95 < 3s（含 AI 调用）
- [ ] CI 流水线 < 5 分钟
- [ ] 零状态不一致 bug（前后端快照一致）

### 产品指标
- [ ] 完整游玩 3 个关卡无卡死
- [ ] AI 叙事符合世界观（人工抽查 20 轮对话）
- [ ] 抽卡、招募、道具使用流程顺畅
- [ ] 存档可导出/导入，恢复后状态正确

### Harness 指标
- [ ] 所有状态修改必经 Tool（代码审查 + 测试验证）
- [ ] Prompt 修改有对应测试用例
- [ ] 生产问题可通过日志快速定位（traceId 追踪）
- [ ] 成本可预测（每日 token 使用量稳定）

---

*最后更新：2025-01-XX*
*维护者：根据实际进度更新状态列，完成后标记 ✅*
