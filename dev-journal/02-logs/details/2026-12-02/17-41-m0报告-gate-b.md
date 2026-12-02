---
type: log-detail
date: 2026-12-02
time: '17:41'
module: M0-7-报告生成
intent: 澄清报告模板与报告对象
result: pending
tags: [log]
---
# 17:41 · M0-7 · Gate B 模板与报告对象

## 诉求
- 确认 report_template 与 report 对象、数据源快照、章节结构与存储。

## 过程与动作
- 提出模板：租户级、ADMIN 维护、一层有序章节（标题+写作要求）、版本递增、仅禁用。
- 提出报告：模板快照、来源引用+来源快照、状态 GENERATING/READY/FAILED、分章节文本 JSONB。
- 提出数据源：报告级多选 M0-6 结果/M0-5 任务，不做逐章节绑定。
- 提出快照：生成时固化来源快照，重生成用同一快照；仅最新内容。
- 待确认：对象字段、章节层级、快照与存储。

## 结果
- pending：等待用户确认 Gate B。
