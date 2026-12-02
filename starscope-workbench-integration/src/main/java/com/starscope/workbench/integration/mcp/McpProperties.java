package com.starscope.workbench.integration.mcp;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * MCP 外部工具接入配置。
 *
 * <p>一个服务对应一个 MCP Server；启停与传输方式全部由配置决定，代码里不出现任何
 * 命令、URL 或密钥。
 *
 * <pre>{@code
 * starscope:
 *   mcp:
 *     fail-fast: true
 *     connect-timeout: 15s
 *     servers:
 *       filesystem:
 *         transport: stdio
 *         command: npx
 *         args: ["-y", "@modelcontextprotocol/server-filesystem", "/data/kb"]
 *       crm:
 *         transport: http
 *         url: ${MCP_CRM_URL}
 *         headers:
 *           Authorization: "Bearer ${MCP_CRM_TOKEN}"
 * }</pre>
 */
@ConfigurationProperties(prefix = "starscope.mcp")
public class McpProperties {

    /** 全局开关，关闭时完全不注册任何 MCP 客户端。 */
    private boolean enabled = true;

    /**
     * 单个 MCP 服务连接失败时是否让启动失败。
     *
     * <p>默认 {@code true}：MCP 工具缺失会让模型的可用能力与预期不符，
     * 静默降级比启动失败更难排查。确需降级时显式设为 {@code false}，
     * 失败的服务会被记录日志后跳过。
     */
    private boolean failFast = true;

    /** 连接与初始化的默认超时；单个服务可覆盖。 */
    private Duration connectTimeout = Duration.ofSeconds(15);

    /** 注册与执行工具调用的默认超时；单个服务可覆盖。 */
    private Duration requestTimeout = Duration.ofMinutes(2);

    /** 服务名 -> 连接配置，键即 MCP Client 名称。 */
    private Map<String, Server> servers = new LinkedHashMap<>();

    /** 传输方式。 */
    public enum Transport {

        /** 本地子进程，通过 stdio 通信。 */
        STDIO,

        /** 远端 SSE 端点（旧版 HTTP 传输）。 */
        SSE,

        /** 远端 Streamable HTTP 端点（MCP 2025 规范推荐）。 */
        HTTP
    }

    /** 单个 MCP 服务配置。 */
    public static class Server {

        private boolean enabled = true;

        private Transport transport = Transport.STDIO;

        /** STDIO：可执行命令。 */
        private String command;

        /** STDIO：命令行参数。 */
        private List<String> args = new ArrayList<>();

        /** STDIO：子进程环境变量。 */
        private Map<String, String> env = new LinkedHashMap<>();

        /** SSE / HTTP：服务端点。 */
        private String url;

        /** SSE / HTTP：附加请求头。 */
        private Map<String, String> headers = new LinkedHashMap<>();

        /** SSE / HTTP：附加查询参数。 */
        private Map<String, String> queryParams = new LinkedHashMap<>();

        /** 覆盖全局连接超时。 */
        private Duration initializationTimeout;

        /** 覆盖全局工具调用超时。 */
        private Duration timeout;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public Transport getTransport() {
            return transport;
        }

        public void setTransport(Transport transport) {
            this.transport = transport;
        }

        public String getCommand() {
            return command;
        }

        public void setCommand(String command) {
            this.command = command;
        }

        public List<String> getArgs() {
            return args;
        }

        public void setArgs(List<String> args) {
            this.args = args;
        }

        public Map<String, String> getEnv() {
            return env;
        }

        public void setEnv(Map<String, String> env) {
            this.env = env;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public Map<String, String> getHeaders() {
            return headers;
        }

        public void setHeaders(Map<String, String> headers) {
            this.headers = headers;
        }

        public Map<String, String> getQueryParams() {
            return queryParams;
        }

        public void setQueryParams(Map<String, String> queryParams) {
            this.queryParams = queryParams;
        }

        public Duration getInitializationTimeout() {
            return initializationTimeout;
        }

        public void setInitializationTimeout(Duration initializationTimeout) {
            this.initializationTimeout = initializationTimeout;
        }

        public Duration getTimeout() {
            return timeout;
        }

        public void setTimeout(Duration timeout) {
            this.timeout = timeout;
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isFailFast() {
        return failFast;
    }

    public void setFailFast(boolean failFast) {
        this.failFast = failFast;
    }

    public Duration getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(Duration connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public Duration getRequestTimeout() {
        return requestTimeout;
    }

    public void setRequestTimeout(Duration requestTimeout) {
        this.requestTimeout = requestTimeout;
    }

    public Map<String, Server> getServers() {
        return servers;
    }

    public void setServers(Map<String, Server> servers) {
        this.servers = servers;
    }
}
