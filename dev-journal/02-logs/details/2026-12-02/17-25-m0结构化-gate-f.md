---
type: log-detail
date: 2026-12-02
time: '17:25'
module: M0-6-结构化结果输出
intent: 澄清结构化输出故障与恢复
result: pending
tags: [log]
---
# 17:25 · M0-6 · Gate F 故障与恢复

## 诉求
- 确认模型/超时/校验、DB、重启、运行中变更与模型配置失效的恢复规则。

## 过程与动作
- 提出：模型/超时/校验失败 → 结果 FAILED 脱敏，来源不受影响，手动重生成。
- 提出：DB 故障 503，恢复后对账中断期间 GENERATING 标 FAILED。
- 提出：重启对账将所有 GENERATING 标 FAILED。
- 提出：模板停用/更新不影响进行中生成（快照）；来源删除取消生成并丢弃结果；模型配置删除后重生成 409。
- 提出：自动修复调用失败同样 FAILED，不再重试。

## 结果
- pending：等待用户确认 Gate F。
