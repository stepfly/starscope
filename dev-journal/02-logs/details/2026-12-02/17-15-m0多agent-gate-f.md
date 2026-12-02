---
type: log-detail
date: 2026-12-02
time: '17:15'
module: M0-5-多Agent任务编排
intent: 澄清任务编排故障与恢复规则
result: pending
tags: [log]
---
# 17:15 · M0-5 · Gate F 故障与恢复

## 诉求
- 确认服务重启、PostgreSQL、依赖服务、A2A 故障与事件回放的恢复规则。

## 过程与动作
- 提出：重启对账将 RUNNING 步骤/任务标 FAILED、下游 CANCELLED，QUEUED 保留；不自动恢复。
- 提出：DB 故障返回 503，当前步骤 FAILED 保留已产出；模型/Milvus/MinIO 故障步骤 FAILED 手动重试。
- 提出：A2A 超时/协议错误步骤 FAILED，重试可能重复执行，M0 不承诺 exactly-once。
- 提出：断线不中断任务，重连按已持久化 sequence 回放，DB 状态为权威。

## 结果
- pending：等待用户确认 Gate F。
