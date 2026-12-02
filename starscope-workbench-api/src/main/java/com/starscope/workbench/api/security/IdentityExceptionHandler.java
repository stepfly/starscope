package com.starscope.workbench.api.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * 身份解析失败的统一出口。
 *
 * <p>只处理 {@link MissingIdentityException}：它是「没通过认证」，语义上是 401，
 * 与参数校验错误（400）、下游调用失败（5xx）必须区分开，否则前端无法正确跳转登录。
 *
 * <p>响应体不回显任何请求头内容，避免把攻击者可控的字符串回灌到客户端或日志。
 */
@RestControllerAdvice
public class IdentityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(IdentityExceptionHandler.class);

    /**
     * 把身份缺失映射为 401。
     *
     * @param ex 身份解析异常
     * @return 401 响应
     */
    @ExceptionHandler(MissingIdentityException.class)
    public ResponseEntity<Map<String, Object>> handleMissingIdentity(MissingIdentityException ex) {
        log.warn("拒绝未通过身份解析的请求：{}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "error", "unauthorized",
                        "message", ex.getMessage()));
    }
}
