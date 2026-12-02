package com.starscope.workbench.api.security;

/**
 * 未能解析出合法调用身份时抛出。
 *
 * <p>刻意使用自定义异常而不是 {@code IllegalArgumentException}：
 * 它需要被 {@code IdentityExceptionHandler} 精确映射为 HTTP 401，
 * 不能与参数校验失败（400）混在一起。
 */
public class MissingIdentityException extends RuntimeException {

    public MissingIdentityException(String message) {
        super(message);
    }
}
