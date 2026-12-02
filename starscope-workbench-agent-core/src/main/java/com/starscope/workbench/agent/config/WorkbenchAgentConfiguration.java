package com.starscope.workbench.agent.config;

import com.starscope.workbench.agent.tool.AgentToolkitContributor;
import io.agentscope.core.model.Model;
import io.agentscope.core.model.ModelRegistry;
import io.agentscope.core.state.AgentStateStore;
import io.agentscope.harness.agent.HarnessAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;

/**
 * 工作台默认 Agent 装配。
 *
 * <p>只有配置了 {@code starscope.agent.model} 才会创建 Agent；未配置时应用以
 * 「无 Agent」模式启动，便于本地无模型密钥时调试其它模块。
 *
 * <p><b>为什么用 HarnessAgent：</b>2.0 的编排能力（Subagent、Skill、Workspace、
 * Plan Mode）都挂在 HarnessAgent 上；{@code ReActAgent} 只保留最小推理循环。
 *
 * <p><b>Bean 名即 AG-UI 的 agentId：</b>AG-UI starter 按 Bean 名把 Agent 注册进
 * {@code AguiAgentRegistry}，因此 Bean 名必须与
 * {@code agentscope.agui.default-agent-id} 保持一致。
 */
@Configuration(proxyBeanMethods = false)
public class WorkbenchAgentConfiguration {

    private static final Logger log = LoggerFactory.getLogger(WorkbenchAgentConfiguration.class);

    /** Agent Bean 名，同时作为 AG-UI 路由使用的 agentId。 */
    public static final String AGENT_BEAN_NAME = "workbenchAssistant";

    /**
     * 按 {@code provider:model} 解析模型。
     *
     * <p>解析失败通常意味着缺少对应的 provider 扩展依赖（例如
     * {@code agentscope-extensions-model-dashscope}），而不是密钥问题；
     * 这里直接失败并给出可操作的错误信息，避免运行到第一次调用才暴露。
     *
     * @param properties Agent 配置
     * @return 模型实例
     * @throws IllegalStateException 模型标识无法被任何已加载的 provider 解析
     */
    @Bean
    @ConditionalOnMissingBean(Model.class)
    @ConditionalOnProperty(prefix = "starscope.agent", name = "model")
    public Model workbenchModel(WorkbenchAgentProperties properties) {
        String modelId = properties.getModel();
        if (!ModelRegistry.canResolve(modelId)) {
            throw new IllegalStateException("""
                    无法解析模型标识 [%s]。请检查：
                      1) 是否已引入对应的 provider 扩展，如 agentscope-extensions-model-dashscope
                      2) 标识格式是否为 provider:model（例如 dashscope:qwen-plus）
                    """.formatted(modelId));
        }
        log.info("Agent 使用模型 [{}]", modelId);
        return ModelRegistry.resolve(modelId);
    }

    /**
     * 构建工作台默认 Agent。
     *
     * <p>状态后端由 {@link AgentStateStoreConfiguration} 提供，Agent 本身无状态，
     * 同一实例可并发服务多个 (userId, sessionId)。
     *
     * <p>工具由 {@link AgentToolkitContributor} 按顺序追加：agent-core 不认识 MCP，
     * 也不认识任何具体的外部工具来源，只提供插槽。
     *
     * @param model        模型
     * @param stateStore   状态后端
     * @param contributors 工具贡献者（可为空）
     * @param properties   Agent 配置
     * @return HarnessAgent 实例
     */
    @Bean(name = AGENT_BEAN_NAME, destroyMethod = "close")
    @ConditionalOnProperty(prefix = "starscope.agent", name = "model")
    public HarnessAgent workbenchAssistant(Model model,
                                           AgentStateStore stateStore,
                                           ObjectProvider<AgentToolkitContributor> contributors,
                                           WorkbenchAgentProperties properties) {
        HarnessAgent.Builder builder = HarnessAgent.builder()
                .name(properties.getName())
                .sysPrompt(properties.getSysPrompt())
                .model(model)
                .stateStore(stateStore)
                .workspace(Path.of(properties.getWorkspace()));

        if (properties.getFallbackModel() != null && !properties.getFallbackModel().isBlank()) {
            builder.fallbackModel(properties.getFallbackModel());
        }

        HarnessAgent agent = builder.build();

        contributors.orderedStream().forEach(contributor -> {
            log.info("装配工具贡献者 [{}]", contributor.name());
            contributor.contribute(agent.getToolkit());
        });

        log.info("Agent [{}] 已装配，workspace={}, stateStore={}",
                properties.getName(), properties.getWorkspace(), properties.getStateStore());
        return agent;
    }
}
