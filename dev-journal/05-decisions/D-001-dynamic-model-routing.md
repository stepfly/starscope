---
type: decision
id: D-001
date: 2026-12-01
module: M0-1-模型配置与聊天闭环
status: accepted
tags: [decision, m0, agentscope-2.0.5]
---
# D-001 · 按模型配置构造独立 Agent，业务层持久化会话

## 背景

M0 要求员工可以保存多套模型配置，并在同一会话中逐轮切换模型。AgentScope Java 2.0.5 的 `HarnessAgent.Builder.model(Model)` 在构造时固定模型；AG-UI starter 的 `ThreadSessionManager` 只在进程内维护 thread 到 Agent 的映射。

## 决策

由工作台服务按 `model_connection_id` 构造或缓存独立的 `HarnessAgent`，共享同一个 PostgreSQL `AgentStateStore`；每轮调用通过 `RuntimeContext(userId, threadId)` 维持租户和会话隔离。会话、消息、FIFO 队列和模型配置全部由工作台业务表持久化，不能依赖 AG-UI starter 的内存会话管理器。

## 备选

- 在 `onModelCall` 中直接替换 `ModelCallInput.model`：2.0.5 输入模型为 final，普通 middleware 不能直接替换，需额外实现并验证自定义 Model 代理。
- 只注册一个全局 Agent：无法安全支持同一会话逐轮切换模型，也无法按用户配置注入凭据。

## 后果

- 可以按用户模型配置实现动态模型和凭据隔离。
- 需要管理 Agent 实例缓存、关闭生命周期、并发限制和资源回收；具体缓存策略在实现阶段用 2.0.5 API 验证。

## 相关

- 模块: [[M0-1-模型配置与聊天闭环]]
- 日志: [[17-15-m0配置api规则]]
