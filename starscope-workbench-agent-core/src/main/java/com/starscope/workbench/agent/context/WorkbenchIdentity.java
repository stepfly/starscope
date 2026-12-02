package com.starscope.workbench.agent.context;

import java.util.Set;

/**
 * 一次调用的身份上下文。
 *
 * <p>该对象被放入 {@link io.agentscope.core.agent.RuntimeContext} 的类型化层，
 * 工具方法只要声明 {@code WorkbenchIdentity} 参数即可由框架注入，
 * 无需从 ThreadLocal 或请求头里取——工具层因此不需要认识 HTTP。
 *
 * <p><b>为什么放在 agent-core：</b>agent 层的工具要读身份，而依赖方向是
 * api → service → orchestration → agent-core，身份类型必须落在最底层，
 * 否则工具类会反向依赖 api 模块。
 *
 * @param userId   租户内的用户标识（不含租户前缀）
 * @param tenantId 租户 / 部门标识
 * @param roles    角色集合
 * @param source   身份来源，用于审计（trusted-header / dev / anonymous）
 */
public record WorkbenchIdentity(String userId, String tenantId, Set<String> roles, String source) {

    /** 匿名用户占位标识，仅在显式允许匿名时使用。 */
    public static final String ANONYMOUS_USER = "__anonymous__";

    /** 匿名身份默认归属的租户，避免出现空租户。 */
    public static final String PUBLIC_TENANT = "public";

    public WorkbenchIdentity {
        roles = (roles == null) ? Set.of() : Set.copyOf(roles);
    }

    /**
     * 状态存储使用的分区主体。
     *
     * <p>AgentScope 的状态后端只按 {@code userId} 分区，若直接使用裸 userId，
     * 不同租户下同名用户会共用同一份会话记忆。这里组合成 {@code tenant@user}
     * 作为 {@code RuntimeContext.userId}，实现租户级硬隔离。
     *
     * <p>分隔符选 {@code @} 是因为身份解析阶段已禁止入参包含该字符，不会产生歧义。
     *
     * @return 租户与用户的组合标识
     */
    public String stateSubject() {
        return tenantId + "@" + userId;
    }

    /** @return 是否为匿名身份 */
    public boolean isAnonymous() {
        return ANONYMOUS_USER.equals(userId);
    }

    /**
     * 判断是否具备指定角色。
     *
     * @param role 角色名
     * @return 具备返回 true
     */
    public boolean hasRole(String role) {
        return roles.contains(role);
    }

    /** @return 匿名身份 */
    public static WorkbenchIdentity anonymous() {
        return new WorkbenchIdentity(ANONYMOUS_USER, PUBLIC_TENANT, Set.of(), "anonymous");
    }
}
