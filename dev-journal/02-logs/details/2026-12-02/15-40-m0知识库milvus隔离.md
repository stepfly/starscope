---
type: log-detail
date: 2026-12-02
time: '15:40'
module: M0-4-知识库问答
intent: 锁定 Milvus collection 隔离粒度
result: pending
tags: [log]
---
# 15:40 · M0-4 · Milvus 隔离

## 诉求
- 确保 Milvus 查询只访问当前问答对应的知识库。

## 过程与动作
- AgentScope 2.0.5 默认 MilvusStore 查询不支持传入 tenant/knowledge-base filter。
- 用户确认每个知识库使用独立 collection；collection 标识由服务端数据库映射，客户端只提交 knowledgeBaseId。

## 结果
- pending：Gate G 继续锁定表字段和 collection 创建/删除生命周期。

## 相关
- 模块: [[M0-4-知识库问答]]
- 提示词: [[m0开发]]
