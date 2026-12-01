package com.course.service.factory;

import com.course.model.Teacher;
import com.course.model.User;

/**
 * 工厂方法模式 —— 具体创建者 Concrete Creator：生产 Teacher 产品。
 * 注释标记：@Pattern:FactoryMethod
 */
public class TeacherFactory implements UserFactory {

    @Override
    public User createUser(String userId, String userName, String password, String bizId) {
        // @UseCase:UC001 用户登录 —— 按教师角色创建用户对象
        return new Teacher(userId, userName, password, bizId);
    }
}
