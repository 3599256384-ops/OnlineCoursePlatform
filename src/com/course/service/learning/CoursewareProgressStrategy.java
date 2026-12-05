package com.course.service.learning;

/**
 * 具体策略一：按已完成课件数计算进度。
 *
 * <p>公式：已完成课件数 / 课程课件总数 × 100，四舍五入取整。
 * 未选课或课程还没有课件时返回 0。</p>
 *
 * <p>注释标记：@Pattern:Strategy</p>
 */
public class CoursewareProgressStrategy implements ProgressStrategy {

    public static final String NAME = "COURSEWARE";

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public int calculate(LearningProgressContext context) {
        if (context == null || !context.isSelected() || context.getTotalCoursewares() <= 0) {
            return 0;
        }
        double percent = context.getCompletedCoursewares() * 100.0 / context.getTotalCoursewares();
        return clamp((int) Math.round(percent));
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
