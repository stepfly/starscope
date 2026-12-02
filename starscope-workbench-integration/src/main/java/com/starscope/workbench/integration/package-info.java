/**
 * 外部生态对接：A2A、MCP、Skill。
 *
 * <p>职责边界：
 * <ul>
 *   <li><b>A2A</b>：{@code A2aAgent} 包装远程 Agent；{@code NacosAgentCardResolver} 从 Nacos 发现；
 *       {@code AgentScopeA2aServer} 暴露本地 Agent。</li>
 *   <li><b>MCP</b>：把库表配置转成 {@code McpClientWrapper}，通过
 *       {@code toolkit.registerMcpClient(...)} 动态装配，传输方式覆盖 STDIO / SSE / Streamable HTTP。</li>
 *   <li><b>Skill</b>：基于 {@code AgentSkillRepository} 叠加多层仓库，
 *       依赖渐进式披露工具 {@code load_skill_through_path} 按需加载 SKILL.md。</li>
 * </ul>
 */
package com.starscope.workbench.integration;
