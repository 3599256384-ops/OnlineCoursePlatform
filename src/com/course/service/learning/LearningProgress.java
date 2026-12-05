package com.course.service.learning;

/**
 * 学习进度视图对象（DTO），供 Web 层序列化为 JSON。
 *
 * <p>只包含展示需要的字段，不暴露 DataStore 内部结构；status 取值
 * NOT_SELECTED / LEARNING / COMPLETED，前端可直接据此渲染进度条和标签。</p>
 */
public class LearningProgress {

    private final String userId;
    private final String courseId;
    private final String strategy;
    private final int percent;
    private final int completedCoursewares;
    private final int totalCoursewares;
    private final int enrolledDays;
    private final boolean selected;

    public LearningProgress(String userId, String courseId, String strategy, int percent,
                            int completedCoursewares, int totalCoursewares,
                            int enrolledDays, boolean selected) {
        this.userId = userId;
        this.courseId = courseId;
        this.strategy = strategy;
        this.percent = percent;
        this.completedCoursewares = completedCoursewares;
        this.totalCoursewares = totalCoursewares;
        this.enrolledDays = enrolledDays;
        this.selected = selected;
    }

    public String getUserId() {
        return userId;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getStrategy() {
        return strategy;
    }

    public int getPercent() {
        return percent;
    }

    public int getCompletedCoursewares() {
        return completedCoursewares;
    }

    public int getTotalCoursewares() {
        return totalCoursewares;
    }

    public int getEnrolledDays() {
        return enrolledDays;
    }

    public boolean isSelected() {
        return selected;
    }

    /** 学习状态：未选课 / 学习中 / 已完成。 */
    public String getStatus() {
        if (!selected) {
            return "NOT_SELECTED";
        }
        if (percent >= 100) {
            return "COMPLETED";
        }
        return "LEARNING";
    }
}
