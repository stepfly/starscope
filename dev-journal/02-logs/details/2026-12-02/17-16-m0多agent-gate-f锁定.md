---
type: log-detail
date: 2026-12-02
time: '17:16'
module: M0-5-多Agent任务编排
intent: 锁定任务编排故障与恢复规则
result: completed
tags: [log]
---
# 17:16 · M0-5 · Gate F 锁定

## 诉求
- 确认服务重启、PostgreSQL、依赖服务、A2A 故障与事件回放的恢复规则。

## 过程与动作
- 确认重启对账：RUNNING 步骤/任务 FAILED、下游 CANCELLED、已产出保留；QUEUED 继续；不自动恢复。
- 确认 DB 故障写操作 503，恢复后对账中断期间 RUNNING 步骤标 FAILED，QUEUED 继续。
- 确认模型/Milvus/MinIO 故障时相关步骤 FAILED，任务 FAILED；并行步骤允许完成；手动重试。
- 确认 A2A 故障步骤 FAILED，重试可能重复执行，无 exactly-once；执行前 Agent 禁用则直接 FAILED。
- 确认断线不影响任务，DB 为权威，按已持久化事件回放，不补造丢失事件。

## 结果
- completed：Gate F 锁定；进入 Gate G API 与数据表契约。

## 相关
- 模块: [[M0-5-多Agent任务编排]]
- 提示词: [[m0开发]]
