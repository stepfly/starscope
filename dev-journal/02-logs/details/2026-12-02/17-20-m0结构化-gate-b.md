---
type: log-detail
date: 2026-12-02
time: '17:20'
module: M0-6-结构化结果输出
intent: 澄清模板与结构化结果数据对象
result: pending
tags: [log]
---
# 17:20 · M0-6 · Gate B 模板与结果数据对象

## 诉求
- 确认 output_template 与 structured_result 对象、Schema 子集、版本与关联规则。

## 过程与动作
- 提出模板：租户级、ADMIN 维护、名称唯一、版本递增；历史结果保存 schema 快照。
- 提出 Schema 子集：对象根 + 基础类型/required/enum/title/description，不支持 $ref/组合/条件校验。
- 提出结果：template_id/version/schema_snapshot/source_type/source_id/content JSONB/status/attempt_count。
- 提出生成修复：校验失败自动修复重试 1 次，仍失败 FAILED；用户可手动重新生成。
- 待确认：对象字段、Schema 子集、关联与保留规则。

## 结果
- pending：等待用户确认 Gate B。
