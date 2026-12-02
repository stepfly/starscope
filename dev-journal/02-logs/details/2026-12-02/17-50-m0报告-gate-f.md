---
type: log-detail
date: 2026-12-02
time: '17:50'
module: M0-7-报告生成
intent: 澄清报告生成故障与恢复
result: pending
tags: [log]
---
# 17:50 · M0-7 · Gate F 故障与恢复

## 诉求
- 确认模型/超时、DB、重启、运行中变更、导出失败与编辑冲突规则。

## 过程与动作
- 提出：模型/超时/章节失败 → 报告 FAILED 保留已完成章节，手动重生成。
- 提出：DB 故障写操作 503，恢复对账 GENERATING→FAILED。
- 提出：重启对账所有 GENERATING→FAILED，不自动恢复。
- 提出：模板停用/更新不影响进行中生成（快照）；来源变更不影响报告。
- 提出：DOCX 导出失败不改报告状态可重试；编辑保存使用 updated_at 校验，冲突 409。

## 结果
- pending：等待用户确认 Gate F。
