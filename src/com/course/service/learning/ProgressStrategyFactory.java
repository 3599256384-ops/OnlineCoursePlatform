package com.course.service.learning;

/**
 * 进度策略工厂：把前端传入的策略名转换为具体策略对象。
 *
 * <p>这里只是一个简单的查表工厂，不属于课程报告重点分析的 4 个模式；
 * 之所以保留它，是为了让 LearningService 不出现 if-else 策略分支。</p>
 */
public final class ProgressStrategyFactory {

    private static final ProgressStrategy COURSEWARE = new CoursewareProgressStrategy();
    private static final ProgressStrategy TIME = new TimeProgressStrategy();

    private ProgressStrategyFactory() {
    }

    /**
     * @param name 策略名，为空时默认按课件完成度
     * @return 对应策略实现
     * @throws IllegalArgumentException 未知策略名
     */
    public static ProgressStrategy of(String name) {
        if (name == null || name.trim().isEmpty()
                || CoursewareProgressStrategy.NAME.equalsIgnoreCase(name.trim())) {
            return COURSEWARE;
        }
        if (TimeProgressStrategy.NAME.equalsIgnoreCase(name.trim())) {
            return TIME;
        }
        throw new IllegalArgumentException("未知的进度计算策略：" + name
                + "（可选 COURSEWARE / TIME）");
    }
}
