---
type: log-detail
date: 2026-12-02
time: '17:27'
module: M0-6-结构化结果输出
intent: 锁定结构化输出故障与恢复
result: completed
tags: [log]
---
# 17:27 · M0-6 · Gate F 锁定

## 诉求
- 确认模型/超时/校验、DB、重启、运行中变更与模型配置失效的恢复规则。

## 过程与动作
- 确认模型/超时/校验失败 → FAILED 脱敏，来源不受影响，手动重生成。
- 确认 DB 故障 503，恢复后对账 GENERATING→FAILED。
- 确认重启对账 GENERATING→FAILED，不自动恢复。
- 确认模板停用/更新不影响进行中生成（快照）；来源删除取消并丢弃结果；模型删除后重生成 409。
- 确认修复调用失败即 FAILED，不再重试；错误脱敏。

## 结果
- completed：Gate F 锁定；进入 Gate G API 与数据表契约。

## 相关
- 模块: [[M0-6-结构化结果输出]]
- 提示词: [[m0开发]]
