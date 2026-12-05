package com.course.service.factory;

import com.course.model.User;

/**
 * 工厂方法模式的“客户端”：根据角色字符串挑选具体工厂来生产 User。
 * 客户端只认识抽象 UserFactory，不直接 new 具体产品，新增角色时这里只需加一个分支。
 * 注释标记：@Pattern:FactoryMethod
 */
public class UserFactoryProvider {

    /** 角色常量，与接口契约 User.role 取值保持一致 */
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";

    private UserFactoryProvider() {
    }

    /**
     * 按角色返回对应的具体工厂。
     *
     * @param role STUDENT / TEACHER
     * @return 对应具体工厂
     */
    public static UserFactory factoryOf(String role) {
        if (ROLE_TEACHER.equalsIgnoreCase(role)) {
            return new TeacherFactory();
        }
        if (ROLE_STUDENT.equalsIgnoreCase(role)) {
            return new StudentFactory();
        }
        throw new IllegalArgumentException("未知用户角色：" + role);
    }

    /**
     * 便捷方法：直接按角色生产一个 User。
     * 注释标记：@UseCase:UC001 用户登录
     */
    public static User create(String role, String userId, String userName, String password, String bizId) {
        return factoryOf(role).createUser(userId, userName, password, bizId);
    }
}
