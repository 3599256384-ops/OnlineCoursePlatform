package com.course.service.learning;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.repository.DataStore;
import com.course.repository.ProgressStore;
import com.course.service.CoursewareService;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 学习测评子系统 —— 当前版本实现“学习进度追踪”。
 *
 * <p>作业发布、作业提交、成绩查看按报告规划只保留扩展入口
 * （见 CoursePlatformFacade#listAssignments），本版本不实现完整业务。</p>
 *
 * <p>本类使用策略模式（{@link ProgressStrategy}）计算进度：
 * LearningService 是 Context，运行时可切换按课件完成度或按学习天数两种算法。
 * 课件完成记录通过 {@link ProgressStore} 内存保存，课程/选课记录仍使用
 * {@link DataStore} 的静态 List。</p>
 *
 * <p>注释标记：@Pattern:Strategy @UseCase:UC007 学习进度查询</p>
 */
public class LearningService {

    private final CoursewareService coursewareService = new CoursewareService();

    /**
     * 查询学习进度。
     *
     * @param userId      学生编号
     * @param courseId    课程编号
     * @param strategyName 进度策略：COURSEWARE（默认）/ TIME
     * @return 进度视图对象
     */
    // @UseCase:UC007 学习进度查询
    // @Pattern:Strategy 运行时选择进度算法
    public LearningProgress getProgress(String userId, String courseId, String strategyName) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("学生编号不能为空");
        }
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }

        boolean selected = hasSelected(userId, courseId);
        int total = coursewareService.listCoursewares(courseId).size();
        int completed = Math.min(ProgressStore.completedCount(userId, courseId), total);
        int enrolledDays = selected ? enrolledDays(userId, courseId) : 0;

        ProgressStrategy strategy = ProgressStrategyFactory.of(strategyName);
        LearningProgressContext context = new LearningProgressContext(
                userId, courseId, selected, total, completed, enrolledDays);
        // 未选课时统一返回 0，避免“没选课却有进度”的脏数据
        int percent = selected ? strategy.calculate(context) : 0;

        return new LearningProgress(userId, courseId, strategy.getName(), percent,
                completed, total, enrolledDays, selected);
    }

    /**
     * 标记某课件已学习，并返回更新后的进度（默认按课件完成度）。
     *
     * @throws IllegalStateException 未选课或课件不属于该课程
     */
    // @UseCase:UC008 记录课件学习进度
    public LearningProgress markCoursewareCompleted(String userId, String courseId, String wareId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("学生编号不能为空");
        }
        if (wareId == null || wareId.trim().isEmpty()) {
            throw new IllegalArgumentException("课件编号不能为空");
        }
        if (findCourse(courseId) == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }
        if (!hasSelected(userId, courseId)) {
            throw new IllegalStateException("请先选修课程 " + courseId + "，再记录学习进度");
        }
        if (findCourseware(courseId, wareId) == null) {
            throw new IllegalArgumentException("课件不存在或不属于该课程：" + wareId);
        }

        ProgressStore.markCompleted(userId, courseId, wareId);
        return getProgress(userId, courseId, CoursewareProgressStrategy.NAME);
    }

    /**
     * 查看某个学生已选的全部课程（我的课程）。
     */
    // @UseCase:UC009 查看我的课程
    public List<Course> listMyCourses(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("学生编号不能为空");
        }
        Set<String> courseIds = new LinkedHashSet<>();
        for (SelectRecord record : DataStore.selectRecordList) {
            if (userId.equals(record.getUserId())) {
                courseIds.add(record.getCourseId());
            }
        }
        List<Course> result = new ArrayList<>();
        for (String courseId : courseIds) {
            Course course = findCourse(courseId);
            if (course != null) {
                result.add(course);
            }
        }
        return result;
    }

    /** 是否已选某门课程。 */
    public boolean hasSelected(String userId, String courseId) {
        for (SelectRecord record : DataStore.selectRecordList) {
            if (userId.equals(record.getUserId()) && courseId.equals(record.getCourseId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 选课天数：从选课时间到今天，最少按 1 天计。
     */
    private int enrolledDays(String userId, String courseId) {
        Date earliest = null;
        for (SelectRecord record : DataStore.selectRecordList) {
            if (userId.equals(record.getUserId()) && courseId.equals(record.getCourseId())) {
                if (earliest == null || (record.getSelectTime() != null
                        && record.getSelectTime().before(earliest))) {
                    earliest = record.getSelectTime();
                }
            }
        }
        if (earliest == null) {
            return 1;
        }
        long diff = System.currentTimeMillis() - earliest.getTime();
        int days = (int) (diff / (1000L * 60 * 60 * 24)) + 1;
        return Math.max(1, days);
    }

    private Course findCourse(String courseId) {
        for (Course course : DataStore.courseList) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }

    private Courseware findCourseware(String courseId, String wareId) {
        for (Courseware ware : DataStore.coursewareList) {
            if (courseId.equals(ware.getCourseId()) && wareId.equals(ware.getWareId())) {
                return ware;
            }
        }
        return null;
    }
}
