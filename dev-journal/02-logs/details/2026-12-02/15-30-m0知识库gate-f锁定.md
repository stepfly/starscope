---
type: log-detail
date: 2026-12-02
time: '15:30'
module: M0-4-知识库问答
intent: 完成 Gate F 知识库故障恢复
result: completed
tags: [log]
---
# 15:30 · M0-4 · 知识库 Gate F

## 诉求
- 确认 Milvus、Embedding、索引 worker、PostgreSQL 和服务重启故障规则。

## 过程与动作
- Milvus 检索暂不可用：本问题 FAILED/503，不自动重试，用户重试创建新轮。
- Embedding 故障：文档索引 FAILED，owner/ADMIN 手动重试。
- Worker 重启：PROCESSING 超 5 分钟标 FAILED 并清理部分向量；清理失败指数退避并告警。
- READY 但向量缺失/损坏：标 FAILED，排除检索并手动重建。
- PostgreSQL 故障和知识库服务重启沿用 M0-2 失败/中止状态规则。

## 结果
- completed：Gate F 锁定，进入 Gate G 接口和数据契约。

## 相关
- 模块: [[M0-4-知识库问答]]
- 提示词: [[m0开发]]
