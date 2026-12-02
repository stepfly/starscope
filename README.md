# starscope-workbench

企业级 AI 智能工作台的后端聚合工程。基于 **AgentScope Java 2.0.5 + Spring Boot 3.4.5 + JDK 17**。

## 模块职责

依赖方向严格单向：`api → service → orchestration / integration → agent-core`。

| 模块 | 职责 | 关键技术 |
|---|---|---|
| `starscope-workbench-agent-core` | Agent 定义与注册、Prompt 模板、状态后端、Tool 声明 | `HarnessAgent`、`AgentStateStore`、`Toolkit` |
| `starscope-workbench-orchestration` | 多 Agent 串并行编排、节点启停 | `SubagentDeclaration`、Reactor |
| `starscope-workbench-integration` | A2A / MCP / Skill 生态对接 | `A2aAgent`、`McpClientBuilder`、`AgentSkillRepository` |
| `starscope-workbench-service` | 任务生命周期、会话持久化、知识库、报告导出 | MyBatis-Plus、Redis、Milvus、MinIO |
| `starscope-workbench-api` | Controller、DTO、SSE / AG-UI、鉴权 | `AguiAgentAdapter` |

## 构建

```bash
mvn -DskipTests clean install
java -jar starscope-workbench-api/target/starscope-workbench-api-1.0.0-SNAPSHOT.jar
```

已验证：6 个模块 `BUILD SUCCESS`；应用可在无基础设施环境启动（`Started WorkbenchApplication`，Tomcat 正常监听）。

### 骨架期两处显式排除（接入真实依赖后必须移除）

排除项不写在注解里，统一放在 `application.yml` 的 `spring.autoconfigure.exclude`，切换环境只需改配置。

| 排除项 | 原因 | 移除时机 |
|---|---|---|
| `DataSourceAutoConfiguration` | service 已引入 MyBatis-Plus，但尚无 `spring.datasource.url` | 接入任务库 / 会话库时 |
| `AgentscopeA2aAutoConfiguration` | A2A starter 强依赖 `AgentRunner`，其来源必须是 `ReActAgent` Bean | integration 层声明 A2A 端点 Agent 后 |

> **重要：`HarnessAgent` 没有继承 `ReActAgent`**（2.0.5 实测，`HarnessAgent implements Agent, AutoCloseable`）。
> 因此不能把工作台主 Agent 直接当 A2A 端点，A2A 需要单独声明一个 `ReActAgent`。

## Agent 装配（agent-core）

| 配置键 | 默认值 | 说明 |
|---|---|---|
| `starscope.agent.name` | `workbench-assistant` | Agent 名称 |
| `starscope.agent.model` | 空 | `provider:model` 格式；**为空时不创建 Agent** |
| `starscope.agent.fallback-model` | 空 | 主模型失败时的降级模型 |
| `starscope.agent.state-store` | `memory` | `memory` / `postgres` |
| `starscope.agent.workspace` | `./workspace` | workspace skills 与 subagents 根目录 |
| `starscope.agent.postgres.schema` | `public` | PostgreSQL schema |
| `starscope.agent.postgres.table` | `agentscope_agent_state` | 状态表名 |
| `starscope.agent.postgres.create-table-if-missing` | `true` | 生产建议关闭，改由迁移脚本建表 |

- 状态后端按 `(userId, sessionId)` 自动分区，是**多租户隔离的唯一切入点**，业务代码不得手工拼 key。
- `memory` 仅用于本地开发：不跨进程、不跨副本、重启即丢。
- AG-UI 的 `agentId` 等于 Agent 的 **Bean 名** `workbenchAssistant`，必须与 `agentscope.agui.default-agent-id` 一致。
- 启用真实模型需要额外引入 provider 扩展（如 `agentscope-extensions-model-dashscope`），否则启动时直接报错并提示缺哪个依赖。

> 注意：`/actuator/health` 在未启 Redis 时返回 `503`（Redis health indicator 连接 `localhost:6379` 失败），属预期，不是启动失败。

## 多租户身份注入（api）

AgentScope 的状态后端按 `RuntimeContext.userId` 分区，所以**身份解析是隔离的唯一入口**。
实现拆成两层，共用同一个 `WorkbenchIdentityExtractor`，避免两处规则不一致：

| 层 | 类 | 职责 |
|---|---|---|
| HTTP 边界 | `WorkbenchIdentityFilter` | 只挂在 `/agui/*`，身份非法立即 `401` 并终止 |
| 运行时 | `WorkbenchIdentityContextResolver` | 把身份写进 `RuntimeContext`，决定状态分区 |

**为什么认证不能只放在 resolver 里**：`AguiMvcController` 会捕获请求处理链上的异常，
转成 SSE 错误事件后仍然返回 `200`。在 resolver 里抛异常拿不到 `401`，前端无法跳登录页，
网关也无法按状态码统计攻击。

分区键为 `tenant@user`（`WorkbenchIdentity#stateSubject`），不是裸 userId——
否则不同租户下的同名用户会共用同一份会话。`sessionId` 由 AG-UI 的 `threadId` 决定，
被包在 userId 命名空间内，因此客户端乱填 `threadId` 也无法跨用户读取。

| 配置键 | 默认值 | 说明 |
|---|---|---|
| `starscope.security.identity-source` | `trusted-header` | `trusted-header` / `dev` |
| `starscope.security.user-id-header` | `X-User-Id` | 用户标识头 |
| `starscope.security.tenant-id-header` | `X-Tenant-Id` | 租户标识头 |
| `starscope.security.roles-header` | `X-User-Roles` | 逗号分隔的角色 |
| `starscope.security.default-tenant` | `default` | 未提供租户头时的兜底 |
| `starscope.security.allow-anonymous` | `false` | **fail-closed**，缺少身份直接 401 |
| `starscope.security.dev-user-id` | 空 | `dev` 模式必填 |

> **安全前提**：`trusted-header` 假设请求必经可信网关，由网关剥离客户端伪造的身份头。
> 若直接暴露公网且无网关，必须改为 JWT / OAuth2 自校验。
> `TODO: [需人工确认]` 生产采用网关透传还是 JWT 自校验，取决于现有 IAM 方案。
>
> 标识只允许 `[A-Za-z0-9._:-]`、最长 64，刻意排除 `@`，否则可构造出他人租户的组合键。

## 已核实的 AgentScope 2.0 事实（勿按 1.x 习惯改回）

1. **Pipeline 已删除**：`io.agentscope.core.pipeline.*`（`Pipeline`、`SequentialPipeline`、`FanoutPipeline`、`MsgHub`）在 2.0 全部移除，替代方案是 Subagent + Middleware + 事件流。编排层不得再引用这些类。
2. **Agent 无状态**：`ReActAgent` 不再持有当前会话；`(userId, sessionId)` 由 `RuntimeContext` 携带，`AgentStateStore` 自动分区持久化。这是多租户隔离的实现基础。
3. **`Memory` 已废弃**：`.memory(Memory)` 移除，改 `.stateStore(AgentStateStore)`；`LongTermMemory` 亦已 `@Deprecated`。
4. **状态后端坐标变更**：`agentscope-extensions-session-redis` / `-session-mysql` 停留在 `2.0.0-RC1`，2.0.5 使用 `agentscope-extensions-redis` / `-mysql` / `-postgresql`。
5. **MCP 无 `ToolsConfig`**：2.0 通过 `McpClientBuilder.stdio()/.sse()/.streamableHttp()` 构建 `McpClientWrapper`，再 `toolkit.registerMcpClient(wrapper)`（返回 `Mono`）。`workspace/tools.json` 是 1.x 写法。
6. **Skill 接口实名 `AgentSkillRepository`**，渐进式披露工具是 `load_skill_through_path(skillId, path)`，不是 `read_skill`。
7. **Skill 原生 4 层优先级**：project-global < marketplaces < `workspace/skills` < `<userId>/skills`。marketplace 内部按 `skillRepository(...)` 注册顺序，后者覆盖前者。
8. **RAG / Knowledge 已废弃重写中**：`Knowledge`、`KnowledgeRetrievalTools`、`RAGMode` 均为 `@Deprecated(forRemoval = true)`，且无 Milvus 专用扩展。Milvus 需做防腐层，不直接依赖废弃 API。
9. **事件流 28 种**：`agent.streamEvents()` 返回 `Flux<AgentEvent>`，覆盖 28 个 typed event；AG-UI starter 负责转成 `RUN_*` / `TEXT_MESSAGE_*` / `TOOL_CALL_*`。
10. **A2A 坐标**：不存在 `agentscope-extensions-protocol-a2a`，实际为 `agentscope-extensions-a2a-client` + `-a2a-server` + `agentscope-a2a-spring-boot-starter`。
11. **AG-UI 端点路径**：是 `POST /agui/run` 与 `POST /agui/run/{agentId}`（`AguiRestController`），**不是** `/agui`；agentId 也可由请求头 `X-Agent-Id` 指定。
12. **AG-UI 会吞异常**：`AguiMvcController` 捕获处理异常后记日志并返回 `200` + SSE 错误事件，所以认证/校验必须在 Filter 层完成，不能依赖 resolver 或 `@RestControllerAdvice` 拿 `401`。
13. **AG-UI 的 sessionId 由 `threadId` 决定**：`AguiRequestProcessor` 会执行 `RuntimeContext.builder(resolved).sessionId(input.getThreadId())`，resolver 里设置的 sessionId 会被覆盖，只能决定 userId 与类型化扩展。

## 待接入（尚未锁定版本，勿提前写死）

- Milvus SDK 与 `agentscope-extensions-rag-simple` 的自带向量库适配
- MinIO 客户端（`io.minio:minio`）
- 模型 Provider starter（DashScope / OpenAI 等），按部署环境选择
- Nacos 配置中心接入（`NacosAgentCardResolver` 所需的 `AiService` Bean）

## 配置规范

所有端点、密钥、注册中心地址均通过环境变量或配置中心注入，代码与 `application.yml` 中不出现明文密钥。
