package com.starscope.workbench.agent.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * 工作台 Agent 的配置模型。
 *
 * <p>所有字段均可由环境变量或配置中心覆盖，代码中不出现任何端点和密钥。
 *
 * <pre>{@code
 * starscope:
 *   agent:
 *     name: workbench-assistant
 *     model: ${AGENT_MODEL:dashscope:qwen-plus}
 *     state-store: postgres
 *     workspace: /data/starscope/workspace
 * }</pre>
 */
@Validated
@ConfigurationProperties(prefix = "starscope.agent")
public class WorkbenchAgentProperties {

    /** Agent 名称，同时作为会话记忆与日志的标识。 */
    @NotBlank
    private String name = "workbench-assistant";

    /** 系统提示词。业务规则不应硬编码在此处，最终应来自配置中心或 Prompt 模板表。 */
    @NotBlank
    private String sysPrompt = """
            你是企业级 AI 智能工作台的助理。
            回答需基于可验证的事实；不确定时明确说明不确定性，不要编造。
            """;

    /**
     * 模型标识，格式为 {@code provider:model}，例如 {@code dashscope:qwen-plus}。
     *
     * <p>为空时不创建 Agent，应用以「无 Agent」模式启动，便于本地无密钥调试。
     * TODO: [需人工确认] 生产环境的模型选型与配额策略尚未确定，当前仅约定解析方式。
     */
    private String model;

    /** 主模型不可用时的降级模型，同样使用 {@code provider:model} 格式。 */
    private String fallbackModel;

    /** 状态后端类型。 */
    @NotNull
    private StateStore stateStore = StateStore.MEMORY;

    /** Agent 工作目录，用于 workspace skills 与 subagents 声明。 */
    @NotBlank
    private String workspace = "./workspace";

    @Valid
    private Postgres postgres = new Postgres();

    /** 状态后端类型。 */
    public enum StateStore {

        /** 进程内存储，仅用于本地开发，重启即丢失，多副本不共享。 */
        MEMORY,

        /** PostgreSQL 存储，多副本共享，按 (userId, sessionId) 分区。 */
        POSTGRES
    }

    /** PostgreSQL 状态存储参数。 */
    public static class Postgres {

        @NotBlank
        private String schema = "public";

        @NotBlank
        private String table = "agentscope_agent_state";

        /** 是否在启动时自动建表，生产环境建议关闭并由迁移脚本管理。 */
        private boolean createTableIfMissing = true;

        public String getSchema() {
            return schema;
        }

        public void setSchema(String schema) {
            this.schema = schema;
        }

        public String getTable() {
            return table;
        }

        public void setTable(String table) {
            this.table = table;
        }

        public boolean isCreateTableIfMissing() {
            return createTableIfMissing;
        }

        public void setCreateTableIfMissing(boolean createTableIfMissing) {
            this.createTableIfMissing = createTableIfMissing;
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSysPrompt() {
        return sysPrompt;
    }

    public void setSysPrompt(String sysPrompt) {
        this.sysPrompt = sysPrompt;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getFallbackModel() {
        return fallbackModel;
    }

    public void setFallbackModel(String fallbackModel) {
        this.fallbackModel = fallbackModel;
    }

    public StateStore getStateStore() {
        return stateStore;
    }

    public void setStateStore(StateStore stateStore) {
        this.stateStore = stateStore;
    }

    public String getWorkspace() {
        return workspace;
    }

    public void setWorkspace(String workspace) {
        this.workspace = workspace;
    }

    public Postgres getPostgres() {
        return postgres;
    }

    public void setPostgres(Postgres postgres) {
        this.postgres = postgres;
    }
}
