package com.course.service.learning;

/**
 * 具体策略二：按选课天数估算学习进度。
 *
 * <p>演示规则：每学习 1 天累计 10%，最多 100%。该策略用于展示“同一份数据、
 * 不同评价口径”的场景，答辩时可说明它只是估算策略，正式成绩仍以课件完成度为准。</p>
 *
 * <p>注释标记：@Pattern:Strategy</p>
 */
public class TimeProgressStrategy implements ProgressStrategy {

    public static final String NAME = "TIME";

    /** 每天累计的进度百分比 */
    private static final int PERCENT_PER_DAY = 10;

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public int calculate(LearningProgressContext context) {
        if (context == null || !context.isSelected()) {
            return 0;
        }
        int percent = Math.max(0, context.getEnrolledDays()) * PERCENT_PER_DAY;
        return Math.min(100, percent);
    }
}
