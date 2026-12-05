package com.course.service.factory;

import com.course.model.User;

/**
 * 工厂方法模式（Factory Method）—— 抽象创建者 Creator。
 *
 * <p>把"创建哪一种用户"的决策下放给具体子工厂，调用方只依赖本接口。
 * 新增用户类型时只需新增一个具体工厂，无需改调用方，符合开闭原则（OCP）
 * 与依赖倒置原则（DIP）。</p>
 *
 * <p>注释标记：@Pattern:FactoryMethod</p>
 */
public interface UserFactory {

    /**
     * 工厂方法：由具体子工厂决定实例化 Student 还是 Teacher。
     *
     * @param userId   用户编号
     * @param userName 用户名
     * @param password 密码
     * @param bizId    业务编号（学生传 stuId，教师传 teaId）
     * @return 具体 User 产品对象
     */
    User createUser(String userId, String userName, String password, String bizId);
}
