<!-- dev-process-capture:start -->
# Project Guidance — 开发过程采集与记忆（Codex 版本）

> **MANDATORY PREFLIGHT**：你阅读本文件的此刻，SHALL 立即执行以下 3 个必选动作（不依赖任何技能文件读取）：

## 步骤 0：会话初始化（每会话一次，最先执行）

```
□ 0.1 若 dev-journal/ 存在：Read 00-overview/项目总览.md + 04-changes/变更总览.md（了解项目是什么、做到哪）
□ 0.2 用 Grep 搜索 dev-journal/02-logs/ 下有无当日日志文件（格式 YYYY-MM-DD.md）
□ 0.3 若当日日志不存在 → 按模板格式创建
```

## 步骤 1-N：六个触发点（会话中持续执行）

| 触发点 | 时机 | 动作（每条 ≤5 行，Obsidian frontmatter + wikilink） |
|-------|------|------|
| T1 新任务 | 用户开始新开发任务 | 1. 日志条目**按 [HH:MM] 时间戳升序插入**（不追加到末尾；批量补写多条时先整体排序再写）`- [HH:MM] **[模块]** intent: xxx \| 要点: xxx \| 结果: pending` 2. 新建 `01-modules/<模块>.md` 3. 重要任务（module/cross、有产出）新建 `03-prompts/<slug>.md`（记录客观指标 + importance，不评分）；低价值单次小改只记日志+模块卡 |
| T2 重复迭代 | 同模块+意图再次出现 | 1. 模块卡 `iterations+1` 2. 提示词卡 `iterations+1` 3. 日志标注"第 N 次迭代" 4. 提示词卡 wikilink 上一条记录 |
| T3 完成/失败 | 任务达明确结果 | 1. 日志条目 `结果: completed/failed` 2. 提示词卡更新 `outcome` + 最终指标 3. 模块卡更新 `open_issues` |
| T3D 决策记录 | 出现明确方案取舍（架构/接口/技术路线） | 新建 `05-decisions/D-<NNN>-<slug>.md`（背景/决策/备选/后果），关联模块卡「相关决策」 |
| T4 模块切换 | 讨论转移到另一模块 | 1. 更新 A 卡 `last_touched` 2. B 卡不存在 → T1；存在 → 更新 `last_touched` 3. 同步总览「活跃上下文」 |
| T5 复盘 | 用户要求周/月总结 或 统一分析提示词 | 1. 读取全部 01-modules/ + 03-prompts/ 2. 按 iterations 降序排模块热度 3. 仅用户要求评估时对全部提示词卡 rubric 打分后按 quality 排 4. 决策回顾 + 整合清理（勾选已解决 open_issues、合并重复模块卡、标记 superseded 决策） 5. 生成复盘报告 |
| T6 openspec 同步 | 用户要求或会话结束 | 1. `bash .agents/skills/dev-process-capture/scripts/sync-openspec.sh` 2. `python .agents/skills/dev-process-capture/scripts/generate-change-cards.py` 3. `python .agents/skills/dev-process-capture/scripts/search.py index` |

## 模板速查（内联）

### 日志条目格式（写入 02-logs/<YYYY-MM-DD>.md，整段按 [HH:MM] 时间戳升序排列）
```markdown
- [HH:MM] **[模块名]** intent: <一句话意图> | 要点: <核心要点> | 结果: <pending/completed/failed>
```
> 批量补写多条日志导致乱序时，SHALL 运行 `python .agents/skills/dev-process-capture/scripts/search.py sort-logs` 重排后再刷新索引。

### 模块卡模板（新建 01-modules/<模块名>.md）
```yaml
---
type: module
module_id: ""
status: in-progress
changes: []
iterations: 0
sessions: 0
last_touched: ""
open_issues: 0
tags: [module]
---
# <模块名>
## 描述
## 迭代记录
| 次数 | 日期 | 意图 | 结果 |
## 遗留问题
```

### 提示词卡模板（新建 03-prompts/<slug>.md）
```yaml
---
type: prompt
module: ""
intent: ""
scope: module
importance: medium
context: mixed
constraints: none
examples: no
iterations: 0
outcome: pending
summary: ""
date: ""
session: ""
prompt_preserved: true
assessed: false
tags: [prompt]
---
# <标题>
## 原始提示词
<!-- 用户首条触发消息全文，原样粘贴，不摘要、不截断；长文用代码块包裹 -->
## 迭代提示词
## 指标
## 相关
```
> 采集时原样保存原始提示词全文 + 只记客观指标不评分；assessed/quality/assessment 仅用户要求统一分析时回填（须基于原文评估）。

### 决策卡模板（新建 05-decisions/D-<NNN>-<slug>.md）
```yaml
---
type: decision
id: "D-001"
date: ""
module: ""
status: accepted
supersedes: ""
tags: [decision]
---
# D-001 · <一句话决策标题>
## 背景
## 决策
## 备选
## 后果
## 相关
```
> T3D 触发：出现明确方案取舍（架构/接口/技术路线）时写卡；编号 D-NNN 递增，被取代的旧卡 status 改 superseded。

## 约束

- wikilink 一律 basename 形式：`[[结构化写入]]`（不带目录前缀）
- 采集写入后 SHALL 运行 `python .agents/skills/dev-process-capture/scripts/search.py index` 刷新索引
- **日志时间线必须按 [HH:MM] 升序**：写入/批量补写日志条目后若发现乱序，SHALL 运行 `python .agents/skills/dev-process-capture/scripts/search.py sort-logs` 重排后再刷新索引
- 采集静默执行，**不打断主任务**；任何失败静默降级
- 用户明确要求"记录/采集/总结"时立即执行对应触发点
<!-- dev-process-capture:end -->