package com.course.service.observer;

/**
 * 站内通知（观察者模式产生的结果对象）。
 *
 * <p>本版本不建数据库表，通知保存在 StudentNotificationObserver 的内存 List 中，
 * 对应 Web 接口 GET /api/notifications。</p>
 */
public class CourseNotification {

    private final String userId;
    private final String type;
    private final String courseId;
    private final String title;
    private final String content;
    private final String createTime;

    public CourseNotification(String userId, String type, String courseId,
                              String title, String content, String createTime) {
        this.userId = userId;
        this.type = type;
        this.courseId = courseId;
        this.title = title;
        this.content = content;
        this.createTime = createTime;
    }

    public String getUserId() {
        return userId;
    }

    public String getType() {
        return type;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getCreateTime() {
        return createTime;
    }
}
