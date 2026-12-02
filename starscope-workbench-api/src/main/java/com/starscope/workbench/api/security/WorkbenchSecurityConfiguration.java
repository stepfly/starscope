package com.starscope.workbench.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.agentscope.core.agui.runtime.AguiRuntimeContextResolver;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

/**
 * 身份注入装配。
 *
 * <p>两个 Bean 分工明确、共享同一个 {@link WorkbenchIdentityExtractor}：
 * <ul>
 *   <li>{@link WorkbenchIdentityFilter}——HTTP 边界的 fail-closed 拦截，决定 401；</li>
 *   <li>{@link AguiRuntimeContextResolver}——把身份写进 {@code RuntimeContext}，决定状态分区。</li>
 * </ul>
 *
 * <p>AG-UI starter 通过 {@code ObjectProvider#getIfAvailable()} 收集 resolver，
 * 因此只能注册一个；业务方可用 {@code @ConditionalOnMissingBean} 覆盖默认策略。
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(SecurityProperties.class)
public class WorkbenchSecurityConfiguration {

    /**
     * 身份解析器，供过滤器与 runtime resolver 共用。
     *
     * @param properties 身份配置
     * @return 身份解析器
     */
    @Bean
    @ConditionalOnMissingBean
    public WorkbenchIdentityExtractor workbenchIdentityExtractor(SecurityProperties properties) {
        return new WorkbenchIdentityExtractor(properties);
    }

    /**
     * 注册 AG-UI 身份解析器。
     *
     * @param extractor 身份解析器
     * @return AG-UI runtime 上下文解析器
     */
    @Bean
    @ConditionalOnMissingBean(AguiRuntimeContextResolver.class)
    public AguiRuntimeContextResolver aguiRuntimeContextResolver(WorkbenchIdentityExtractor extractor) {
        return new WorkbenchIdentityContextResolver(extractor);
    }

    /**
     * 注册身份拦截过滤器。
     *
     * <p>只挂在 {@code /agui/*} 下，避免把 actuator 等运维端点也纳入用户身份校验。
     * 顺序尽量靠前，确保任何业务逻辑之前就完成认证。
     *
     * @param extractor    身份解析器
     * @param objectMapper JSON 序列化器
     * @return 过滤器注册信息
     */
    @Bean
    public FilterRegistrationBean<WorkbenchIdentityFilter> workbenchIdentityFilter(
            WorkbenchIdentityExtractor extractor, ObjectMapper objectMapper) {
        FilterRegistrationBean<WorkbenchIdentityFilter> registration =
                new FilterRegistrationBean<>(new WorkbenchIdentityFilter(extractor, objectMapper));
        registration.addUrlPatterns("/agui/*");
        registration.setName("workbenchIdentityFilter");
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}
