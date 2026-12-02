/**
 * Agent 定义与注册、Prompt 模板、Memory/状态策略、Tool 声明。
 *
 * <p>2.0 关键约束：
 * <ul>
 *   <li>{@code ReActAgent} 已完全无状态，单实例可并发服务多个 (userId, sessionId)。</li>
 *   <li>{@code .memory(Memory)} 已移除，改用 {@code .stateStore(AgentStateStore)}，
 *       由 RuntimeContext 中的 (userId, sessionId) 自动分区，这是多租户隔离的根基。</li>
 *   <li>对话历史存放在 {@code AgentState.getContext()}，不在 Agent 实例上。</li>
 * </ul>
 */
package com.starscope.workbench.agent;
