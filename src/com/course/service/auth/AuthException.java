package com.course.service.auth;

/**
 * 登录认证异常：用户名/密码错误、未登录、登录态失效等。
 *
 * <p>Web 层统一把该异常映射为 HTTP 401，前端据此提示“请重新登录”。</p>
 */
public class AuthException extends RuntimeException {

    public AuthException(String message) {
        super(message);
    }
}
