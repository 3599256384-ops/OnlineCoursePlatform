package com.course.service.auth;

/**
 * 角色权限不足异常：例如学生调用教师发布课程、教师调用学生选课。
 *
 * <p>与 {@link AuthException} 区分：401 表示“没登录/登录失效”，
 * 403 表示“已登录但当前角色无权执行该操作”。</p>
 */
public class PermissionDeniedException extends RuntimeException {

    public PermissionDeniedException(String message) {
        super(message);
    }
}
