package com.course.service.learning;

/**
 * 学习进度计算上下文：策略模式中的“上下文数据”。
 *
 * <p>只放策略计算需要的只读数据，策略实现不直接访问 DataStore，
 * 便于单元测试，也避免业务规则与存储耦合。</p>
 */
public class LearningProgressContext {

    private final String userId;
    private final String courseId;
    private final boolean selected;
    private final int totalCoursewares;
    private final int completedCoursewares;
    private final int enrolledDays;

    public LearningProgressContext(String userId, String courseId, boolean selected,
                                   int totalCoursewares, int completedCoursewares, int enrolledDays) {
        this.userId = userId;
        this.courseId = courseId;
        this.selected = selected;
        this.totalCoursewares = totalCoursewares;
        this.completedCoursewares = completedCoursewares;
        this.enrolledDays = enrolledDays;
    }

    public String getUserId() {
        return userId;
    }

    public String getCourseId() {
        return courseId;
    }

    public boolean isSelected() {
        return selected;
    }

    public int getTotalCoursewares() {
        return totalCoursewares;
    }

    public int getCompletedCoursewares() {
        return completedCoursewares;
    }

    public int getEnrolledDays() {
        return enrolledDays;
    }
}
