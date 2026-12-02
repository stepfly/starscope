package com.starscope.workbench.agent.tool;

import io.agentscope.core.tool.Toolkit;

/**
 * 工具贡献者：在 Agent 构建完成后向其 {@link Toolkit} 追加工具。
 *
 * <p><b>为什么需要这个接口：</b>依赖方向是
 * api → service → orchestration / integration → agent-core。
 * MCP 客户端属于 integration 层，而 Agent 由 agent-core 构建；
 * 若 agent-core 直接依赖 MCP，就会形成反向依赖。这里用「agent-core 定义插槽、
 * integration 提供实现」的方式倒置依赖。
 *
 * <p><b>时序：</b>贡献者在 {@code HarnessAgent.build()} 之后调用。
 * 这一点经字节码确认是安全的：{@code HarnessAgent#getToolkit()} 返回其内部
 * {@code ReActAgent} 持有的未冻结 toolkit，而 {@code ReActAgent} 是在每次推理迭代时
 * 才调用 {@code Toolkit#getToolSchemas(...)}，因此构建后注册的工具会在下一次推理生效。
 *
 * <p><b>失败语义：</b>本方法抛异常即视为启动失败。实现方若需要「降级启动」，
 * 应自行吞掉异常并记录日志，而不要依赖容器兜底。
 */
public interface AgentToolkitContributor {

    /**
     * 贡献者名称，仅用于日志与排序。
     *
     * @return 稳定的短名称
     */
    String name();

    /**
     * 向目标 toolkit 注册工具。
     *
     * @param toolkit Agent 正在使用的 toolkit，不可为 {@code null}
     */
    void contribute(Toolkit toolkit);
}
