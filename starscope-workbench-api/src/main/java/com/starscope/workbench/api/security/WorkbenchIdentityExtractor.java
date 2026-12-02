package com.starscope.workbench.api.security;

import com.starscope.workbench.agent.context.WorkbenchIdentity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * 身份解析的唯一实现。
 *
 * <p>被两处复用，且必须复用同一套规则：
 * <ul>
 *   <li>{@link WorkbenchIdentityFilter}——在 HTTP 边界做 fail-closed 拦截，决定 401 与否；</li>
 *   <li>{@link WorkbenchIdentityContextResolver}——把身份写进 {@code RuntimeContext}，
 *       供状态分区与工具注入使用。</li>
 * </ul>
 *
 * <p>如果不复用，过滤器和运行时就可能对「什么算合法身份」产生分歧，
 * 那是最危险的漏洞形态。
 *
 * <p>入参用 {@code Function<String, String>} 而不是 Servlet 类型，
 * 这样同一份逻辑既适用于 MVC 过滤器，也适用于 WebFlux 或自定义 transport。
 */
public class WorkbenchIdentityExtractor {

    private static final Logger log = LoggerFactory.getLogger(WorkbenchIdentityExtractor.class);

    /**
     * 身份标识允许的字符集。
     *
     * <p>刻意排除 {@code @}（租户与用户的分隔符）、空格与各类控制字符，
     * 避免组合键出现歧义或污染日志与 Redis / PostgreSQL 的 key。
     */
    private static final Pattern SAFE_IDENTIFIER = Pattern.compile("^[A-Za-z0-9._:\\-]{1,64}$");

    private final SecurityProperties properties;

    public WorkbenchIdentityExtractor(SecurityProperties properties) {
        this.properties = properties;
    }

    /**
     * 解析调用身份。
     *
     * @param headerLookup 按请求头名取值（大小写行为由调用方保证），可为 {@code null}
     * @return 解析出的身份，绝不返回 {@code null}
     * @throws MissingIdentityException 缺少合法身份且未允许匿名
     */
    public WorkbenchIdentity extract(Function<String, String> headerLookup) {
        return switch (properties.getIdentitySource()) {
            case DEV -> resolveDevIdentity();
            case TRUSTED_HEADER -> resolveFromHeaders(headerLookup);
        };
    }

    /**
     * 本地开发模式：使用配置中的固定用户，不读取任何请求头。
     *
     * @return 固定身份
     * @throws IllegalStateException 未配置 {@code starscope.security.dev-user-id}
     */
    private WorkbenchIdentity resolveDevIdentity() {
        String devUserId = properties.getDevUserId();
        if (devUserId == null || devUserId.isBlank()) {
            throw new IllegalStateException(
                    "starscope.security.identity-source=dev 时必须配置 starscope.security.dev-user-id");
        }
        String tenantId = requireValidIdentifier(properties.getDefaultTenant(), "starscope.security.default-tenant");
        return new WorkbenchIdentity(devUserId.trim(), tenantId, Set.of("dev"), "dev");
    }

    /**
     * 从可信网关透传的请求头解析身份。
     *
     * @param headerLookup 请求头取值函数
     * @return 解析出的身份
     * @throws MissingIdentityException 用户标识缺失或非法，且未允许匿名
     */
    private WorkbenchIdentity resolveFromHeaders(Function<String, String> headerLookup) {
        String rawUserId = header(headerLookup, properties.getUserIdHeader());
        if (rawUserId == null || rawUserId.isBlank() || !SAFE_IDENTIFIER.matcher(rawUserId.trim()).matches()) {
            if (properties.isAllowAnonymous()) {
                log.debug("未提供合法的 {} 请求头，按允许匿名配置使用匿名身份",
                        properties.getUserIdHeader());
                return WorkbenchIdentity.anonymous();
            }
            throw new MissingIdentityException("缺少或非法的用户身份标识，拒绝访问");
        }

        String userId = rawUserId.trim();
        String rawTenantId = header(headerLookup, properties.getTenantIdHeader());
        String tenantId = (rawTenantId == null || rawTenantId.isBlank())
                ? requireValidIdentifier(properties.getDefaultTenant(), "starscope.security.default-tenant")
                : requireValidIdentifier(rawTenantId, properties.getTenantIdHeader());

        Set<String> roles = parseRoles(header(headerLookup, properties.getRolesHeader()));

        log.debug("身份解析完成：tenant={}, user={}, roles={}", tenantId, userId, roles);
        return new WorkbenchIdentity(userId, tenantId, roles, "trusted-header");
    }

    /**
     * 解析逗号分隔的角色列表。
     *
     * @param rawRoles 原始请求头值，可为 {@code null}
     * @return 去重后的角色集合（不保证顺序）
     */
    private Set<String> parseRoles(String rawRoles) {
        if (rawRoles == null || rawRoles.isBlank()) {
            return Set.of();
        }
        Set<String> roles = new LinkedHashSet<>();
        Arrays.stream(rawRoles.split(","))
                .map(String::trim)
                .filter(role -> !role.isEmpty())
                .forEach(roles::add);
        return roles;
    }

    /**
     * 校验配置或请求头中的标识是否合法。
     *
     * @param value  待校验值
     * @param source 出错时用于定位的字段名
     * @return 去除首尾空白后的值
     * @throws MissingIdentityException 值不合法
     */
    private String requireValidIdentifier(String value, String source) {
        if (value == null || !SAFE_IDENTIFIER.matcher(value.trim()).matches()) {
            throw new MissingIdentityException("非法的 " + source + " 取值（仅允许字母、数字与 . _ : - ，最长 64）");
        }
        return value.trim();
    }

    /**
     * 取请求头值，兼容 {@code null} 取值函数与空结果。
     *
     * @param headerLookup 请求头取值函数
     * @param name         请求头名
     * @return 值或 {@code null}
     */
    private String header(Function<String, String> headerLookup, String name) {
        return (headerLookup == null) ? null : headerLookup.apply(name);
    }
}
