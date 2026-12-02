---
type: log-detail
date: 2026-12-02
time: '16:57'
module: M0-4-知识库问答
intent: 复述 Gate G 契约并请求最终锁定
result: pending
tags: [log]
---
# 16:57 · M0-4 · 知识库 Gate G 最终确认

## 诉求
- 继续 M0-4 知识库问答澄清，确认 Gate G 最终契约后进入 Gate H 模块锁定。

## 过程与动作
- 复述 Gate G 已确认内容：知识库 CRUD/文档 API、问答会话 REST 与 AG-UI 流路径、身份仅取 RuntimeContext。
- 复述数据契约：knowledge_base 主表加 Gate G 六表（knowledge_base_file、knowledge_chunk_source、tenant_retrieval_config、qa_session、qa_message、milvus_collection_cleanup），Flyway 建于 starscope_workbench。
- 复述 collection 生命周期：建库同步建 collection（失败 503 不落库）；删除先 DB 后 Milvus，失败入清理队列，指数退避最长 1 小时并告警，管理员只读列表。
- 复述问答规则：每问固定 READY 文档与配置快照；ADMIN 配置 top_k/min_similarity；回答带 [1]/[2] 引用；source_ids 返回文件名、页码/段落/offset、fileId、5 分钟 previewUrl 且读取时重新鉴权；历史游标分页默认/最大 50。
- 复述统一错误 code/message/data/traceId 与状态码 400/401/403/404/409/422/503；Vue 组件职责。
- 请求用户确认 Gate G 最终契约并同步确认 Gate H 模块锁定。

## 结果
- pending：等待用户确认 Gate G 与 Gate H。
