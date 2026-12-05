package com.course.service.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * 课程事件发布者（Subject）—— 观察者模式中的主题角色。
 *
 * <p>维护观察者列表，提供订阅、退订、发布三个操作；发布时遍历观察者回调。
 * 采用单例是因为整个演示进程只需要一条事件总线，多个 Facade / Web 组件
 * 共享同一批订阅关系。注意：这里保留监听者列表，测试或重新演示时可清空通知，
 * 不应随意清空订阅者。</p>
 *
 * <p>注释标记：@Pattern:Observer</p>
 */
public class CourseEventPublisher {

    private static final CourseEventPublisher INSTANCE = new CourseEventPublisher();

    private final List<CourseObserver> observers = new ArrayList<>();

    private CourseEventPublisher() {
    }

    public static CourseEventPublisher getInstance() {
        return INSTANCE;
    }

    /** 订阅；重复订阅同一个观察者对象会被忽略。 */
    public synchronized void subscribe(CourseObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /** 退订。 */
    public synchronized void unsubscribe(CourseObserver observer) {
        observers.remove(observer);
    }

    /**
     * 发布事件：逐个通知观察者。单个观察者异常只打印堆栈，不影响其他观察者和主业务。
     */
    public void publish(CourseEvent event) {
        if (event == null) {
            return;
        }
        List<CourseObserver> snapshot;
        synchronized (this) {
            snapshot = new ArrayList<>(observers);
        }
        for (CourseObserver observer : snapshot) {
            try {
                observer.onCourseEvent(event);
            } catch (RuntimeException e) {
                System.err.println("[观察者异常] " + observer.getClass().getSimpleName()
                        + " 处理事件 " + event.getType() + " 失败：" + e.getMessage());
            }
        }
    }

    /** 当前订阅者数量，便于测试与演示。 */
    public synchronized int observerCount() {
        return observers.size();
    }
}
