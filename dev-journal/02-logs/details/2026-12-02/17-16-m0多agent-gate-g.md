---
type: log-detail
date: 2026-12-02
time: '17:16'
module: M0-5-多Agent任务编排
intent: 澄清任务编排 REST/SSE 与数据表契约
result: pending
tags: [log]
---
# 17:16 · M0-5 · Gate G API 与数据表契约

## 诉求
- 确认任务 REST、实时事件、管理 API、数据表与错误契约。

## 过程与动作
- 提出任务 REST：创建 202（异步生成计划）、列表/详情/改名/删除、confirm/reject/cancel、步骤重试。
- 提出 SSE `/api/v1/tasks/{taskId}/events/stream`（id=sequence，Last-Event-ID 重连）与 `events?afterSequence` 回放，不走聊天 AG-UI。
- 提出六表：workbench_task、task_plan、task_step、builtin_agent、a2a_agent、task_event；文件走 M0-3 引用表。
- 提出管理 API：builtin-agents、a2a-agents、tasks 只读监控；错误码 400/401/403/404/409/422/503。

## 结果
- pending：等待用户确认 Gate G。
