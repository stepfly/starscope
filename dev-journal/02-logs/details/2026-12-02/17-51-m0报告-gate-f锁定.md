---
type: log-detail
date: 2026-12-02
time: '17:51'
module: M0-7-报告生成
intent: 锁定报告生成故障与恢复
result: completed
tags: [log]
---
# 17:51 · M0-7 · Gate F 锁定

## 诉求
- 确认模型/超时、DB、重启、运行中变更、导出失败与编辑冲突规则。

## 过程与动作
- 确认模型/超时/章节失败 → FAILED 保留已完成，手动重生成。
- 确认 DB 故障写/导出 503，恢复对账 GENERATING→FAILED。
- 确认重启对账所有 GENERATING→FAILED，不自动恢复。
- 确认模板/来源快照不受运行中变更影响；模型删除后重生成 409。
- 确认导出失败状态不变可重试；编辑保存乐观锁冲突 409。

## 结果
- completed：Gate F 锁定；进入 Gate G API 与数据表契约。

## 相关
- 模块: [[M0-7-报告生成]]
- 提示词: [[m0开发]]
