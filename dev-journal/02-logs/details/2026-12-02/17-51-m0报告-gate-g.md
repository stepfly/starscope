---
type: log-detail
date: 2026-12-02
time: '17:51'
module: M0-7-报告生成
intent: 澄清报告 REST、数据表与导出契约
result: pending
tags: [log]
---
# 17:51 · M0-7 · Gate G API 与数据表契约

## 诉求
- 确认模板/报告/来源选择/导出 API、两表、错误码与轮询。

## 过程与动作
- 提出模板 API：admin GET/POST/PATCH（无删除，章节变更 version+1）；员工只读启用。
- 提出报告 API：POST 202、GET 列表/详情、PATCH 编辑乐观锁、DELETE、regenerate、export DOCX。
- 提出来源选择 API：GET /report-sources 聚合本人 READY 结果与 COMPLETED 任务，不改 M0-5/6 契约。
- 提出两表：workbench_report_template、workbench_report（快照/内容/状态）；导出不落库。
- 提出轮询与错误码 400/401/403/404/409/422/503，导出失败 500/503。

## 结果
- pending：等待用户确认 Gate G。
