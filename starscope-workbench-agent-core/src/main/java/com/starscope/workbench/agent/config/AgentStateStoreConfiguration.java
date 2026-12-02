package com.starscope.workbench.agent.config;

import io.agentscope.core.state.AgentStateStore;
import io.agentscope.core.state.InMemoryAgentStateStore;
import io.agentscope.extensions.postgresql.state.PostgresAgentStateStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * 状态后端装配。
 *
 * <p>AgentScope 2.0 的 Agent 实例本身不持有会话状态：对话历史存放在
 * {@code AgentState.getContext()}，由 {@link AgentStateStore} 按调用方
 * {@code RuntimeContext} 中的 {@code (userId, sessionId)} 自动分区读写。
 * 因此这里是多租户隔离的唯一切入点，不允许在业务代码里手工拼 key。
 *
 * <p>类型由 {@code starscope.agent.state-store} 决定，默认 {@code memory} 仅用于本地开发。
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(WorkbenchAgentProperties.class)
public class AgentStateStoreConfiguration {

    private static final Logger log = LoggerFactory.getLogger(AgentStateStoreConfiguration.class);

    /**
     * 按配置创建状态后端。
     *
     * @param properties          Agent 配置
     * @param dataSourceProvider  延迟获取 DataSource，避免在未启用数据库时强制初始化连接池
     * @return 状态后端实例
     * @throws IllegalStateException 选择 postgres 但容器中没有 DataSource 时抛出
     */
    @Bean
    @ConditionalOnMissingBean(AgentStateStore.class)
    public AgentStateStore agentStateStore(WorkbenchAgentProperties properties,
                                           ObjectProvider<DataSource> dataSourceProvider) {
        return switch (properties.getStateStore()) {
            case MEMORY -> {
                log.warn("状态后端为 InMemory：会话不跨进程、不跨副本、重启即丢失，仅可用于本地开发");
                yield new InMemoryAgentStateStore();
            }
            case POSTGRES -> buildPostgresStore(properties, dataSourceProvider);
        };
    }

    /**
     * 构建 PostgreSQL 状态后端。
     *
     * @param properties         Agent 配置
     * @param dataSourceProvider DataSource 提供者
     * @return PostgreSQL 状态后端
     */
    private AgentStateStore buildPostgresStore(WorkbenchAgentProperties properties,
                                               ObjectProvider<DataSource> dataSourceProvider) {
        DataSource dataSource = dataSourceProvider.getIfAvailable();
        if (dataSource == null) {
            throw new IllegalStateException("""
                    starscope.agent.state-store=postgres 需要一个 DataSource，但容器中不存在。
                    请同时完成两步：
                      1) 从 spring.autoconfigure.exclude 中移除 DataSourceAutoConfiguration
                      2) 通过配置中心或环境变量提供 spring.datasource.url / username / password
                    """);
        }

        WorkbenchAgentProperties.Postgres pg = properties.getPostgres();
        log.info("状态后端为 PostgreSQL：schema={}, table={}", pg.getSchema(), pg.getTable());

        return PostgresAgentStateStore.builder(dataSource)
                .schemaName(pg.getSchema())
                .tableName(pg.getTable())
                .createIfNotExist(pg.isCreateTableIfMissing())
                .build();
    }
}
