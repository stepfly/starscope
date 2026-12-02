package com.starscope.workbench.api;

import com.starscope.workbench.agent.config.WorkbenchAgentConfiguration;
import io.agentscope.core.agui.registry.AguiAgentRegistry;
import io.agentscope.core.message.Msg;
import io.agentscope.core.model.ChatResponse;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.Model;
import io.agentscope.core.model.ModelRegistry;
import io.agentscope.core.model.ToolSchema;
import io.agentscope.core.state.AgentStateStore;
import io.agentscope.harness.agent.HarnessAgent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证 agent-core 的装配链路：状态后端 → 模型解析 → HarnessAgent → AG-UI 注册表。
 *
 * <p>使用桩模型避免依赖真实 provider 与网络；同时证明
 * {@code starscope.agent.model} 的 {@code provider:model} 解析路径可用。
 */
@SpringBootTest
@TestPropertySource(properties = {
        "starscope.agent.model=test:stub",
        "starscope.agent.workspace=target/test-workspace"
})
class WorkbenchAgentWiringTest {

    static {
        // 在 Spring 上下文刷新前注册，保证 ModelRegistry.canResolve(...) 返回 true
        ModelRegistry.register("test:stub", new StubModel());
    }

    @Autowired
    private AgentStateStore stateStore;

    @Autowired
    private HarnessAgent workbenchAssistant;

    @Autowired
    private AguiAgentRegistry aguiAgentRegistry;

    @AfterAll
    static void resetRegistry() {
        ModelRegistry.reset();
    }

    @Test
    void shouldWireStateStoreAgentAndAguiRegistry() {
        assertThat(stateStore).isNotNull();
        assertThat(workbenchAssistant).isNotNull();
        assertThat(aguiAgentRegistry.hasAgent(WorkbenchAgentConfiguration.AGENT_BEAN_NAME))
                .as("AG-UI 应按 Bean 名注册 Agent，供 default-agent-id 路由")
                .isTrue();
    }

    /** 最小可用的桩模型：只保证接口契约，不产生任何推理结果。 */
    private static final class StubModel implements Model {

        @Override
        public Flux<ChatResponse> stream(List<Msg> messages,
                                         List<ToolSchema> tools,
                                         GenerateOptions options) {
            return Flux.empty();
        }

        @Override
        public String getModelName() {
            return "test:stub";
        }
    }
}
