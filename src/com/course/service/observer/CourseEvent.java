package com.course.service.observer;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 课程事件（观察者模式中的“事件对象”）。
 *
 * <p>发布者只负责构造事件并交给 {@link CourseEventPublisher}，
 * 不关心有哪些订阅者、订阅者如何通知学生。</p>
 *
 * <p>注释标记：@Pattern:Observer</p>
 */
public class CourseEvent {

    /** 教师发布新课程 */
    public static final String COURSE_PUBLISHED = "COURSE_PUBLISHED";
    /** 教师上传新课件 */
    public static final String COURSEWARE_UPLOADED = "COURSEWARE_UPLOADED";

    private final String type;
    private final String courseId;
    private final String courseName;
    private final String message;
    private final String operator;
    private final String createTime;

    public CourseEvent(String type, String courseId, String courseName,
                       String message, String operator) {
        this.type = type;
        this.courseId = courseId;
        this.courseName = courseName;
        this.message = message;
        this.operator = operator;
        this.createTime = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
    }

    public String getType() {
        return type;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getMessage() {
        return message;
    }

    public String getOperator() {
        return operator;
    }

    public String getCreateTime() {
        return createTime;
    }
}
