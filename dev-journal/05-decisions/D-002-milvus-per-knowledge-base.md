---
type: decision
id: D-002
date: 2026-12-02
module: M0-4-知识库问答
status: accepted
tags: [decision, m0, agentscope-2.0.5, milvus]
---
# D-002 · 每知识库使用独立 Milvus collection

## 背景

M0 支持同一用户/租户内创建多个知识库；每次问答只能检索指定知识库，并必须隔离个人与租户可见范围。AgentScope Java 2.0.5 默认 MilvusStore 查询 API 不提供 tenant 或 knowledgeBase filter。

## 决策

每个知识库映射到独立的 Milvus collection。collection 标识由服务端按 knowledge_base_id 创建和映射，客户端只提交 knowledgeBaseId。问答先按 RuntimeContext 校验用户对知识库的访问权限，再查询对应 collection。

## 备选

- 按 tenant 建 collection 并在 collection 内区分多个知识库：默认 adapter 无强制知识库过滤参数，查询可能混入同租户其他知识库数据。
- 将 tenant/user metadata 放入 payload 后在应用召回后过滤：不能避免其他范围内容进入候选和占用召回配额，隔离和召回都不可靠。
- 为共享 collection 实现自定义、强制加 filter 的 Milvus adapter：可行，但首期实现与验证范围更大。

## 后果

- 查询天然限制在单一知识库索引空间，减少跨库数据泄漏风险。
- 需要管理 collection 创建、迁移、删除和故障恢复；这些生命周期在 Gate G/F 契约中继续明确。

## 相关
- 模块: [[M0-4-知识库问答]]
- 日志: [[15-40-m0知识库milvus隔离]]
