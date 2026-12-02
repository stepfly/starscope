---
type: module
module_id: M0-5
status: spec-locked
changes: []
iterations: 9
sessions: 1
last_touched: 2026-12-02
open_issues: 0
tags: [module, m0, orchestration]
---
# M0-5 多 Agent 任务编排

## 描述
面向内部员工的复杂多步骤任务，由编排器拆解并调度多个 Agent（内置 + 外部 A2A）执行，员工确认计划后后台运行，过程可见、结果可追溯。实现基于 orchestration 模块的 Subagent/Reactor，不使用 2.0 已删除的 Pipeline API。

## 已锁定对象与边界（Gate A）
- 用户：内部员工；任务独立于聊天会话，后台执行，离开页面可继续。
- 主路径：自然语言任务 → 编排器生成执行计划 → 员工确认 → 多 Agent 串/并行执行 → 汇总结果 → 持久化可回看。
- Agent 来源：内置 Agent 为基础执行单元；外部 A2A Agent 纳入 M0 范围。
- 计划生成后必须由员工确认再执行；每用户最多 3 个运行任务（沿用 M0-2 上限）。
- 边界：编排负责计划生成、调度、状态机、事件推送、失败/取消处理；文件、知识库、结构化输出、报告分别由 M0-3/M0-4/M0-6/M0-7 负责。

## 已锁定数据对象与状态机（Gate B）
- 对象：workbench_task、task_plan、task_step（DAG）、builtin_agent、a2a_agent、task_event；文件经 M0-3 登记 TASK 引用，知识库按 knowledgeBaseId 引用。
- 任务状态：PLANNING → WAITING_CONFIRMATION → QUEUED → RUNNING → COMPLETED/FAILED/CANCELLED；拒绝计划即 CANCELLED。
- 步骤状态：PENDING → RUNNING → COMPLETED/FAILED/CANCELLED；依赖失败保持 PENDING，任务终止时标 CANCELLED。
- 计划仅可确认/拒绝，不可编辑；仅 FAILED 步骤可手动重试并从该点继续，不支持跳过。
- 内置 Agent 由 ADMIN 维护角色 Prompt；任务级模型配置用于规划与全部内置 Agent；A2A Agent 由 ADMIN 注册，员工仅选用。
- 计划为 DAG（无循环、无条件分支、无人工审批节点）；任务仅创建者可见，ADMIN 只读监控。
- 每用户最多 3 个 RUNNING，其余 QUEUED FIFO；取消运行任务停止当前步骤、下游不启动、已产出保留。

## 已锁定生命周期与权限（Gate C）
- 任务确认/拒绝/取消/重试/删除仅创建者；ADMIN 只读监控全租户任务，不能操作他人任务。
- RUNNING/WAITING_CONFIRMATION 须先取消才能删除；删除物理清理任务/计划/步骤/事件并解除 M0-3 TASK 文件引用。
- 每用户最多 3 RUNNING；QUEUED FIFO；未完成任务（WAITING_CONFIRMATION/QUEUED/RUNNING）上限 10，超限 422。
- 计划确认时快照内置 Agent 配置；文件/知识库/模型每步前重新校验，失效则该步 FAILED 并阻断下游。
- A2A Agent 禁用后不启动新步骤，运行中步骤允许完成；被未完成任务引用时禁止物理删除。
- A2A 凭据仅 ADMIN 读写，API 不返回明文。
- 仅 FAILED 步骤可手动重试并从该点继续，attempt_count 递增；无自动重试、不限次数；终态任务不可重试。

## 已锁定界面与交互（Gate D）
- 页面：TaskListPage、TaskCreateDialog、TaskDetailPage、AgentRegistryAdminPage（ADMIN）、TaskMonitorAdminPage（ADMIN 只读）。
- 创建：goal 必填、选模型、可选文件（复用 M0-3 选择器）与知识库；未完成任务达 10 个禁用创建。
- 计划生成后进入 WAITING_CONFIRMATION，确认才入队；计划不可编辑；拒绝二次确认并取消。
- 详情：计划 DAG/步骤列表、实时事件流、步骤输出；运行中取消（二次确认）、失败步骤脱敏错误与重试、终态删除。
- 离开页面任务继续，重新进入按 task_event 回放；不做逐 token 续传。
- 标题默认 goal 前 30 字，可重命名 trim 1–100；A2A 选择仅显示已启用。
- ADMIN 维护内置与 A2A Agent（凭据只写不读）；监控页只读。

## 已锁定执行规则与安全边界（Gate E）
- 计划 ≤20 步、DAG 并行 ≤4；计划生成 60s 超时，失败任务 FAILED 且不支持重新生成；计划须含最终汇总步骤。
- 单步 5min、A2A 调用 60s 超时；超时按失败处理可手动重试；取消对 A2A 为 best-effort，下游不启动、已产出保留。
- 重试从失败步骤继续，下游重置 PENDING；复用输入快照并重新校验权限。
- 步骤间仅通过依赖输出传递文本，不共享会话状态；任务结果=汇总步骤输出；单步输出上限 100k 字符截断标记。
- 内置 Agent 步骤可访问任务绑定文件/知识库；A2A 步骤只收指令与依赖输出，不可直接访问文件/知识库。
- A2A 出网仅 HTTPS + ADMIN 域名白名单，禁私网/回环；凭据加密仅服务端注入；不转发用户身份；返回内容视为不可信文本。
- task_event 按任务单调序号持久化并支持断线回放；事件仅含脱敏摘要。

## 已锁定故障与恢复（Gate F）
- 服务重启：RUNNING 步骤/任务标 FAILED、下游 CANCELLED、已产出保留；QUEUED 保留按 FIFO 继续；不自动恢复。
- PostgreSQL 故障：写操作 503；恢复后对账将中断期间 RUNNING 步骤标 FAILED；QUEUED 继续。
- 模型/Milvus/MinIO 故障：使用该依赖的步骤 FAILED（脱敏），任务 FAILED；不再启动新步骤，已在运行的并行步骤允许完成。
- A2A 连接失败/超时/协议错误/无效响应：步骤 FAILED；重试可能重复执行，M0 不承诺 exactly-once；执行前 Agent 被禁用则直接 FAILED。
- 断线不中断任务；重连按已持久化 task_event sequence 回放；PostgreSQL 为权威，未持久化的最后事件不补造。

## 已锁定 API 与数据表（Gate G）
- 任务 REST：POST /api/v1/tasks 202（异步 PLANNING）、GET 列表/详情、PATCH 改名、DELETE 终态、confirm/reject/cancel、步骤 retry。
- 事件：GET /events?afterSequence（默认100/最大500）回放；GET /events/stream SSE（id=sequence，Last-Event-ID 重连）；不复用聊天 AG-UI。
- 管理：/api/v1/admin/builtin-agents、/a2a-agents（被未完成任务引用 DELETE 409）、/admin/tasks 只读监控。
- 六表：workbench_task、task_plan、task_step、builtin_agent、a2a_agent、task_event；唯一 (task_id, sequence_no)；文件走 M0-3 引用表。
- 统一错误 code/message/data/traceId；400/401/403/404/409/422/503；状态非法 409、超限/配置无效 422；事件脱敏。

## 迭代记录
| 次数 | 日期 | 意图 | 结果 |
|------|------|------|------|
| 1 | 2026-12-02 | Gate A 定位 | completed |
| 2 | 2026-12-02 | Gate B 数据对象与状态机 | completed |
| 3 | 2026-12-02 | Gate C 生命周期与权限流转 | completed |
| 4 | 2026-12-02 | Gate D 界面与交互 | completed |
| 5 | 2026-12-02 | Gate E 执行规则与安全边界 | completed |
| 6 | 2026-12-02 | Gate F 故障与恢复 | completed |
| 7 | 2026-12-02 | Gate G API 与数据表契约 | completed |
| 8 | 2026-12-02 | Gate H 模块锁定确认 | completed |

## 遗留问题
- [x] Gate A-H 全部锁定；实现待 M0 完整需求说明书确认后开始。

## 相关日志
| 日期 | 日志 |
|------|------|
| 2026-12-02 | [[17-02-m0知识库模块锁定]] |
| 2026-12-02 | [[17-03-m0多agent-gate-a]] |
| 2026-12-02 | [[17-08-m0多agent-gate-a锁定]] |
| 2026-12-02 | [[17-09-m0多agent-gate-b]] |
| 2026-12-02 | [[17-10-m0多agent-gate-b锁定]] |
| 2026-12-02 | [[17-10-m0多agent-gate-c]] |
| 2026-12-02 | [[17-13-m0多agent-gate-c锁定]] |
| 2026-12-02 | [[17-13-m0多agent-gate-d]] |
| 2026-12-02 | [[17-14-m0多agent-gate-d锁定]] |
| 2026-12-02 | [[17-14-m0多agent-gate-e]] |
| 2026-12-02 | [[17-15-m0多agent-gate-e锁定]] |
| 2026-12-02 | [[17-15-m0多agent-gate-f]] |
| 2026-12-02 | [[17-16-m0多agent-gate-f锁定]] |
| 2026-12-02 | [[17-16-m0多agent-gate-g]] |
| 2026-12-02 | [[17-17-m0多agent-gate-g锁定]] |
| 2026-12-02 | [[17-17-m0多agent-gate-h]] |
| 2026-12-02 | [[17-18-m0多agent模块锁定]] |

## 相关提示词
| 提示词 | 意图 |
|------|------|
| [[m0开发]] | 启动 M0 并逐门澄清规格 |
