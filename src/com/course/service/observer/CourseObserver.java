package com.course.service.observer;

/**
 * 课程事件观察者（Observer）—— 观察者模式中的抽象观察者角色。
 *
 * <p>新增通知渠道（例如邮件、站内信、短信）时，只需新增一个实现类并订阅，
 * 发布者代码不变，符合开闭原则。</p>
 *
 * <p>注释标记：@Pattern:Observer</p>
 */
public interface CourseObserver {

    /**
     * 接收课程事件。实现类应保证不抛异常影响其他观察者，
     * 或由发布者统一捕获，避免一个通知渠道故障阻断业务。
     */
    void onCourseEvent(CourseEvent event);
}
