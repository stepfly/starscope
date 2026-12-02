package com.starscope.workbench.api.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 身份解析配置。
 *
 * <p><b>安全前提：</b>{@code TRUSTED_HEADER} 模式假设请求一定经过可信网关，
 * 由网关剥离客户端伪造的身份头后再注入。若工作台直接暴露在公网且没有网关，
 * 必须改用 JWT / OAuth2 校验，否则用户可以任意伪造 {@code X-User-Id}。
 * TODO: [需人工确认] 生产采用网关透传还是 JWT 自校验，取决于现有 IAM 方案。
 */
@Validated
@ConfigurationProperties(prefix = "starscope.security")
public class SecurityProperties {

    /** 身份来源。 */
    @NotNull
    private IdentitySource identitySource = IdentitySource.TRUSTED_HEADER;

    /** 用户标识请求头名。 */
    @NotBlank
    private String userIdHeader = "X-User-Id";

    /** 租户标识请求头名。 */
    @NotBlank
    private String tenantIdHeader = "X-Tenant-Id";

    /** 角色请求头名，多个角色以英文逗号分隔。 */
    @NotBlank
    private String rolesHeader = "X-User-Roles";

    /** 未提供租户头时使用的默认租户。 */
    @NotBlank
    private String defaultTenant = "default";

    /**
     * 是否允许匿名访问。
     *
     * <p>默认 {@code false}（fail-closed）：缺少身份时直接拒绝，而不是退化成匿名身份，
     * 避免越权访问被静默放过。
     */
    private boolean allowAnonymous = false;

    /** 开发模式下的固定用户标识，仅在 {@link IdentitySource#DEV} 时生效。 */
    private String devUserId;

    /** 身份来源枚举。 */
    public enum IdentitySource {

        /** 从可信网关透传的请求头解析。 */
        TRUSTED_HEADER,

        /** 本地开发：使用固定用户，跳过请求头。严禁用于生产。 */
        DEV
    }

    public IdentitySource getIdentitySource() {
        return identitySource;
    }

    public void setIdentitySource(IdentitySource identitySource) {
        this.identitySource = identitySource;
    }

    public String getUserIdHeader() {
        return userIdHeader;
    }

    public void setUserIdHeader(String userIdHeader) {
        this.userIdHeader = userIdHeader;
    }

    public String getTenantIdHeader() {
        return tenantIdHeader;
    }

    public void setTenantIdHeader(String tenantIdHeader) {
        this.tenantIdHeader = tenantIdHeader;
    }

    public String getRolesHeader() {
        return rolesHeader;
    }

    public void setRolesHeader(String rolesHeader) {
        this.rolesHeader = rolesHeader;
    }

    public String getDefaultTenant() {
        return defaultTenant;
    }

    public void setDefaultTenant(String defaultTenant) {
        this.defaultTenant = defaultTenant;
    }

    public boolean isAllowAnonymous() {
        return allowAnonymous;
    }

    public void setAllowAnonymous(boolean allowAnonymous) {
        this.allowAnonymous = allowAnonymous;
    }

    public String getDevUserId() {
        return devUserId;
    }

    public void setDevUserId(String devUserId) {
        this.devUserId = devUserId;
    }
}
