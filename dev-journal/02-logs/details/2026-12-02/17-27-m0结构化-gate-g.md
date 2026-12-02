---
type: log-detail
date: 2026-12-02
time: '17:27'
module: M0-6-结构化结果输出
intent: 澄清结构化输出 REST 与数据表契约
result: pending
tags: [log]
---
# 17:27 · M0-6 · Gate G API 与数据表契约

## 诉求
- 确认模板/结果 REST、模板选择传递、数据表、错误码与实时性。

## 过程与动作
- 提出模板 API：admin CRUD（无删除）+ 员工只读启用模板。
- 提出结果 API：GET /structured-results/{id}、POST /{id}/regenerate；聊天 forwardedProps.outputTemplateId、任务创建 outputTemplateId。
- 提出两表：workbench_output_template、workbench_structured_result（schema 快照/来源/状态/尝试数）。
- 提出错误码 400/401/403/404/409/422/503；M0 无结果 SSE，轮询获取。

## 结果
- pending：等待用户确认 Gate G。
