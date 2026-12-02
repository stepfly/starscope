package com.starscope.workbench.api.security;

import com.starscope.workbench.agent.context.WorkbenchIdentity;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.agui.model.RunAgentInput;
import io.agentscope.core.agui.runtime.AguiRuntimeContextRequest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 身份解析单元测试。
 *
 * <p>这里刻意不起 Spring 上下文：解析逻辑是纯函数，用真实
 * {@link AguiRuntimeContextRequest} 构造请求比 mock 更贴近框架实际传入的数据。
 */
class WorkbenchIdentityContextResolverTest {

    @Test
    void shouldComposeTenantQualifiedUserIdFromTrustedHeaders() {
        RuntimeContext context = resolver(defaultProperties()).resolve(request(Map.of(
                "X-User-Id", List.of("u-123"),
                "X-Tenant-Id", List.of("acme"))));

        assertThat(context.getUserId())
                .as("状态分区键必须是 tenant@user，否则跨租户同名用户会共用会话")
                .isEqualTo("acme@u-123");

        WorkbenchIdentity identity = context.get(WorkbenchIdentity.class);
        assertThat(identity).isNotNull();
        assertThat(identity.tenantId()).isEqualTo("acme");
        assertThat(identity.userId()).isEqualTo("u-123");
        assertThat(identity.source()).isEqualTo("trusted-header");
    }

    @Test
    void shouldParseCommaSeparatedRoles() {
        WorkbenchIdentity identity = resolver(defaultProperties()).resolve(request(Map.of(
                        "X-User-Id", List.of("u-123"),
                        "X-Tenant-Id", List.of("acme"),
                        "X-User-Roles", List.of("admin, analyst ,admin"))))
                .get(WorkbenchIdentity.class);

        assertThat(identity.roles()).containsExactlyInAnyOrder("admin", "analyst");
        assertThat(identity.hasRole("analyst")).isTrue();
    }

    @Test
    void shouldFallBackToDefaultTenantWhenHeaderMissing() {
        WorkbenchIdentity identity = resolver(defaultProperties())
                .resolve(request(Map.of("X-User-Id", List.of("u-123"))))
                .get(WorkbenchIdentity.class);

        assertThat(identity.tenantId()).isEqualTo("default");
        assertThat(identity.stateSubject()).isEqualTo("default@u-123");
    }

    @Test
    void shouldMatchHeadersCaseInsensitively() {
        WorkbenchIdentity identity = resolver(defaultProperties())
                .resolve(request(Map.of("x-user-id", List.of("u-123"), "x-tenant-id", List.of("acme"))))
                .get(WorkbenchIdentity.class);

        assertThat(identity.stateSubject()).isEqualTo("acme@u-123");
    }

    @Test
    void shouldRejectMissingIdentityWhenAnonymousIsNotAllowed() {
        assertThatThrownBy(() -> resolver(defaultProperties()).resolve(request(Map.of())))
                .isInstanceOf(MissingIdentityException.class);
    }

    @Test
    void shouldRejectUserIdContainingStateSeparator() {
        assertThatThrownBy(() -> resolver(defaultProperties()).resolve(request(Map.of(
                        "X-User-Id", List.of("u-123@evil")))))
                .as("userId 含 @ 会与 tenant@user 组合键产生歧义，必须拒绝")
                .isInstanceOf(MissingIdentityException.class);
    }

    @Test
    void shouldUseAnonymousIdentityOnlyWhenExplicitlyAllowed() {
        SecurityProperties properties = defaultProperties();
        properties.setAllowAnonymous(true);

        WorkbenchIdentity identity = resolver(properties)
                .resolve(request(Map.of()))
                .get(WorkbenchIdentity.class);

        assertThat(identity).isEqualTo(WorkbenchIdentity.anonymous());
        assertThat(identity.stateSubject()).isEqualTo("public@__anonymous__");
    }

    @Test
    void shouldUseConfiguredUserInDevMode() {
        SecurityProperties properties = defaultProperties();
        properties.setIdentitySource(SecurityProperties.IdentitySource.DEV);
        properties.setDevUserId("local-dev");
        properties.setDefaultTenant("acme");

        WorkbenchIdentity identity = resolver(properties)
                .resolve(request(Map.of("X-User-Id", List.of("ignored"))))
                .get(WorkbenchIdentity.class);

        assertThat(identity.userId()).isEqualTo("local-dev");
        assertThat(identity.tenantId()).isEqualTo("acme");
        assertThat(identity.source()).isEqualTo("dev");
    }

    @Test
    void shouldFailFastWhenDevModeHasNoDevUser() {
        SecurityProperties properties = defaultProperties();
        properties.setIdentitySource(SecurityProperties.IdentitySource.DEV);

        assertThatThrownBy(() -> resolver(properties).resolve(request(Map.of())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("dev-user-id");
    }

    private static WorkbenchIdentityContextResolver resolver(SecurityProperties properties) {
        return new WorkbenchIdentityContextResolver(new WorkbenchIdentityExtractor(properties));
    }

    private static SecurityProperties defaultProperties() {
        return new SecurityProperties();
    }

    private static AguiRuntimeContextRequest<Void> request(Map<String, List<String>> headers) {
        return AguiRuntimeContextRequest.<Void>builder()
                .input(RunAgentInput.builder().threadId("thread-1").runId("run-1").build())
                .transport(AguiRuntimeContextRequest.Transport.CUSTOM)
                .method("POST")
                .path("/agui")
                .headers(headers)
                .build();
    }
}
