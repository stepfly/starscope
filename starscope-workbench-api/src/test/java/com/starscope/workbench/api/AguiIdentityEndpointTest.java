package com.starscope.workbench.api;

import io.agentscope.core.message.Msg;
import io.agentscope.core.model.ChatResponse;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.Model;
import io.agentscope.core.model.ModelRegistry;
import io.agentscope.core.model.ToolSchema;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;
import reactor.core.publisher.Flux;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AG-UI 端点的身份校验端到端测试。
 *
 * <p>目的不是测试业务逻辑，而是证明「自定义 {@code AguiRuntimeContextResolver}
 * 确实被真实的 MVC 请求链路调用」——单元测试覆盖不到这段装配。
 *
 * <p>只断言 fail-closed 场景（缺身份必须 401）。正向场景不在这里发请求：
 * SSE 响应在 {@code run-timeout} 之前不会关闭，断言 200 会让测试依赖流何时结束，
 * 属于不必要的脆弱点。正向解析由 {@code WorkbenchIdentityContextResolverTest} 覆盖。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "starscope.agent.model=test:stub",
        "starscope.agent.workspace=target/e2e-workspace"
})
class AguiIdentityEndpointTest {

    static {
        ModelRegistry.register("test:stub", new StubModel());
    }

    /** 最小 AG-UI 请求体：一个用户消息即可触发身份解析。 */
    private static final String REQUEST_BODY = """
            {
              "threadId": "thread-e2e",
              "runId": "run-e2e",
              "messages": [
                {"id": "msg-1", "role": "user", "content": "你好"}
              ],
              "tools": [],
              "context": [],
              "state": {}
            }
            """;

    @LocalServerPort
    private int port;

    @AfterAll
    static void resetRegistry() {
        ModelRegistry.reset();
    }

    @Test
    void shouldRejectAguiRunWithoutIdentityHeaders() throws Exception {
        HttpResponse<String> response = post(Map.of());

        assertThat(response.statusCode())
                .as("缺少身份头时必须是 401，而不是放行或 5xx")
                .isEqualTo(401);
        assertThat(response.body()).contains("unauthorized");
    }

    @Test
    void shouldRejectForgedStateSeparatorInUserId() throws Exception {
        HttpResponse<String> response = post(Map.of(
                "X-User-Id", "u-1@other-tenant",
                "X-Tenant-Id", "acme"));

        assertThat(response.statusCode())
                .as("userId 含 @ 会伪造出别家租户的组合键，必须拒绝")
                .isEqualTo(401);
    }

    private HttpResponse<String> post(Map<String, String> headers) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/agui/run"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(REQUEST_BODY));
        headers.forEach(builder::header);

        return HttpClient.newHttpClient()
                .send(builder.build(), HttpResponse.BodyHandlers.ofString());
    }

    /** 最小可用桩模型：只满足接口契约，不产生推理结果。 */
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
