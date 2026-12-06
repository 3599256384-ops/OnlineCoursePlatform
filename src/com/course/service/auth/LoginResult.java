package com.course.service.auth;

import com.course.model.User;

/**
 * 登录结果：登录成功后返回的令牌 + 当前用户。
 *
 * <p>对应接口契约 POST /api/auth/login 的响应体：
 * <pre>
 *   { "token": "...", "user": { "userId": "...", "username": "...",
 *                               "role": "STUDENT|TEACHER", "name": "..." } }
 * </pre>
 * 密码字段不会返回给前端。</p>
 */
public class LoginResult {

    private final String token;
    private final User user;
    private final String role;

    public LoginResult(String token, User user, String role) {
        this.token = token;
        this.user = user;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }

    public String getRole() {
        return role;
    }
}
