package com.starscope.workbench.api.security;

import com.starscope.workbench.agent.context.WorkbenchIdentity;
import io.agentscope.core.agent.RuntimeContext;
import io.agentscope.core.agui.runtime.AguiRuntimeContextRequest;
import io.agentscope.core.agui.runtime.AguiRuntimeContextResolver;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Map;

/**
 * 把身份写入 AG-UI 的 {@link RuntimeContext}。
 *
 * <p><b>职责边界：</b>本类只做「转换」，不做「拦截」。
 * 缺少身份时返回 401 是 {@link WorkbenchIdentityFilter} 的职责——
 * {@code AguiMvcController} 会捕获处理链中的异常并转成 SSE 错误事件，
 * 因此在这里抛异常永远不会变成 HTTP 401，只会让客户端看到一个 200 的错误流。
 *
 * <p><b>这是多租户隔离唯一的分区入口。</b>写入的是
 * {@link WorkbenchIdentity#stateSubject()}（{@code tenant@user}），
 * 而非裸 userId；业务代码与工具代码都不得再自行拼 key。
 *
 * <p><b>sessionId 不在这里决定。</b>框架在 {@code AguiRequestProcessor} 中会用请求的
 * {@code threadId} 覆盖 sessionId，最终分区键是 {@code (tenant@user, threadId)}。
 * threadId 由客户端提供，但被 userId 命名空间包住，因此无法跨用户读取会话。
 */
public class WorkbenchIdentityContextResolver implements AguiRuntimeContextResolver {

    private final WorkbenchIdentityExtractor extractor;

    public WorkbenchIdentityContextResolver(WorkbenchIdentityExtractor extractor) {
        this.extractor = extractor;
    }

    /**
     * 解析本次调用身份并构造运行时上下文。
     *
     * @param request AG-UI 请求上下文（含请求头、查询参数与原生请求）
     * @return 携带身份信息的运行时上下文
     * @throws MissingIdentityException 缺少合法身份且未允许匿名
     */
    @Override
    public RuntimeContext resolve(AguiRuntimeContextRequest<?> request) {
        WorkbenchIdentity identity = extractor.extract(name -> header(request, name));

        return RuntimeContext.builder()
                .userId(identity.stateSubject())
                .put(WorkbenchIdentity.class, identity)
                .build();
    }

    /**
     * 读取请求头。
     *
     * <p>优先使用原生 {@link HttpServletRequest#getHeader(String)}（Servlet 保证大小写不敏感），
     * 再退回框架提供的头映射并手工做大小写比对，避免网关/客户端大小写差异导致身份丢失。
     *
     * @param request AG-UI 请求上下文
     * @param name    请求头名
     * @return 第一个值；不存在返回 {@code null}
     */
    private String header(AguiRuntimeContextRequest<?> request, String name) {
        if (request.getNativeRequest() instanceof HttpServletRequest servletRequest) {
            String value = servletRequest.getHeader(name);
            if (value != null) {
                return value;
            }
        }

        String direct = request.firstHeader(name);
        if (direct != null) {
            return direct;
        }

        Map<String, List<String>> headers = request.getHeaders();
        if (headers == null) {
            return null;
        }
        for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
            String key = entry.getKey();
            List<String> values = entry.getValue();
            if (key != null && key.equalsIgnoreCase(name) && values != null && !values.isEmpty()) {
                return values.get(0);
            }
        }
        return null;
    }
}
