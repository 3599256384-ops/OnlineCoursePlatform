package com.course.service.learning;

/**
 * 学习进度计算策略（Strategy）—— 策略模式中的抽象策略角色。
 *
 * <p>课程要求的学习进度算法可能随评价口径变化：可以按“已完成课件数 / 总课件数”
 * 计算，也可以按“选课天数”估算。把算法抽成策略后，LearningService 只依赖本接口，
 * 新增算法只需新增实现类，不需要改 LearningService，符合开闭原则（OCP）。</p>
 *
 * <p>注释标记：@Pattern:Strategy</p>
 */
public interface ProgressStrategy {

    /** 策略名称，供前端参数和演示切换使用，如 COURSEWARE / TIME。 */
    String getName();

    /**
     * 计算 0~100 的整数进度百分比。
     *
     * @param context 计算所需的只读上下文
     * @return 进度百分比，保证落在 [0, 100]
     */
    int calculate(LearningProgressContext context);
}
