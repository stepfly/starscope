package com.starscope.workbench.api.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

/**
 * AG-UI 端点的身份拦截。
 *
 * <p><b>为什么必须有这一层：</b>{@code AguiMvcController} 内部捕获了请求处理链上的异常，
 * 统一转成 SSE 错误事件并继续返回 200。因此身份校验若只放在
 * {@link WorkbenchIdentityContextResolver} 里，客户端拿到的是「200 + 错误事件」，
 * 前端无法据此跳转登录，网关也无法按状态码统计攻击。认证必须在 HTTP 边界完成。
 *
 * <p>本过滤器只做一件事：用 {@link WorkbenchIdentityExtractor} 判断身份是否合法，
 * 不合法立即返回 401 并终止请求，合法则原样放行（身份本身由 resolver 写入运行时）。
 *
 * <p>只作用于 {@code /agui/*}：actuator 健康检查等端点不应被用户身份拦住，
 * 否则探针会因缺少业务身份而持续 401。
 */
public class WorkbenchIdentityFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(WorkbenchIdentityFilter.class);

    private final WorkbenchIdentityExtractor extractor;
    private final ObjectMapper objectMapper;

    public WorkbenchIdentityFilter(WorkbenchIdentityExtractor extractor, ObjectMapper objectMapper) {
        this.extractor = extractor;
        this.objectMapper = objectMapper;
    }

    /**
     * 校验身份，失败时写出 401 JSON。
     *
     * @param request  HTTP 请求
     * @param response HTTP 响应
     * @param chain    过滤器链
     * @throws ServletException 下游过滤器抛出
     * @throws IOException      写响应失败
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            extractor.extract(request::getHeader);
        } catch (MissingIdentityException ex) {
            log.warn("拒绝未通过身份校验的 AG-UI 请求：{} {}，原因：{}",
                    request.getMethod(), request.getRequestURI(), ex.getMessage());
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            objectMapper.writeValue(response.getWriter(), Map.of(
                    "error", "unauthorized",
                    "message", ex.getMessage()));
            return;
        }

        chain.doFilter(request, response);
    }
}
