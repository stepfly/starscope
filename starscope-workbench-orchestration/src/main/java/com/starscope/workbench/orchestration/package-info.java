/**
 * 多 Agent 串并行编排与节点启停控制。
 *
 * <p>AgentScope 2.0 已删除 {@code io.agentscope.core.pipeline.*}，本层采用两条路径：
 * <ul>
 *   <li><b>LLM 自主编排</b>：主 HarnessAgent 作为包工头，通过 {@code agent_spawn} 委派，
 *       子 Agent 用 {@code SubagentDeclaration} 或 {@code workspace/subagents/*.md} 声明。</li>
 *   <li><b>确定性编排</b>：报告生成、知识库问答等固定链路，直接对
 *       {@code Agent#call(Msg, RuntimeContext)} 用 Reactor 组合，不让 LLM 决策拓扑。</li>
 * </ul>
 *
 * <p>节点启停开关在 2.0 没有原生概念，实现方式为：从库表读取启用列表，
 * 运行时决定哪些 {@code SubagentDeclaration} 被注册进父 Agent。
 */
package com.starscope.workbench.orchestration;
