package com.course.service.facade;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.Teacher;
import com.course.model.User;
import com.course.repository.DataStore;
import com.course.service.CourseService;
import com.course.service.CoursewareService;
import com.course.service.auth.AuthException;
import com.course.service.auth.AuthService;
import com.course.service.auth.LoginResult;
import com.course.service.auth.PermissionDeniedException;
import com.course.service.learning.LearningProgress;
import com.course.service.learning.LearningService;
import com.course.service.observer.CourseEvent;
import com.course.service.observer.CourseEventPublisher;
import com.course.service.observer.CourseNotification;
import com.course.service.observer.StudentNotificationObserver;

import java.util.Collections;
import java.util.List;

/**
 * 在线课程平台统一门面（Facade）。
 *
 * <p>外观模式意图：Web 层 / 控制台入口不再分别依赖 AuthService、CourseService、
 * CoursewareService、LearningService 和观察者，只通过本门面完成“登录 → 校验角色 →
 * 执行业务 → 发布事件”的完整流程，降低调用方与多个子系统的耦合。</p>
 *
 * <p>权限统一在门面入口校验：学生只能选课/看进度，教师只能发布课程/上传课件。
 * 各业务 Service 仍然保持独立，可被单元测试直接调用。</p>
 *
 * <p>注释标记：@Pattern:Facade</p>
 */
public class CoursePlatformFacade {

    /** 演示程序共享一个门面，保证登录态与通知在 Web/控制台内一致 */
    private static final CoursePlatformFacade INSTANCE = new CoursePlatformFacade();

    private final AuthService authService = new AuthService();
    private final CourseService courseService = new CourseService();
    private final CoursewareService coursewareService = new CoursewareService();
    private final LearningService learningService = new LearningService();
    private final CourseEventPublisher eventPublisher = CourseEventPublisher.getInstance();
    private final StudentNotificationObserver notificationObserver = new StudentNotificationObserver();

    private CoursePlatformFacade() {
        // 观察者模式：门面在启动时完成订阅，业务代码只发布事件
        eventPublisher.subscribe(notificationObserver);
    }

    public static CoursePlatformFacade getInstance() {
        return INSTANCE;
    }

    // ==================== 用户权限互动 ====================

    /** 登录并返回 token。 */
    // @UseCase:UC001 用户登录
    public LoginResult login(String username, String password) {
        return authService.login(username, password);
    }

    /** 登出，token 立即失效。 */
    public void logout(String token) {
        authService.logout(token);
    }

    /** 取当前登录用户，未登录抛 401。 */
    public User currentUser(String token) {
        return authService.requireUser(token);
    }

    // ==================== 课程浏览 ====================

    /** 浏览全部课程（公开接口，不需要登录）。 */
    // @UseCase:UC003 学生浏览课程列表
    public List<Course> listCourses() {
        return courseService.listCourses();
    }

    /** 查询课程详情。 */
    public Course getCourse(String courseId) {
        return courseService.getCourse(courseId);
    }

    /**
     * 课程详情聚合：课程 + 课件 + 作业（预留空列表）。
     */
    public CourseDetail getCourseDetail(String courseId) {
        Course course = courseService.getCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }
        return new CourseDetail(course,
                coursewareService.listCoursewares(courseId),
                listAssignments(courseId));
    }

    /** 某课程下的课件列表。 */
    // @UseCase:UC006 查看课程课件列表
    public List<Courseware> listCoursewares(String courseId) {
        return coursewareService.listCoursewares(courseId);
    }

    // ==================== 学生业务 ====================

    /**
     * 已登录学生选课：门面先校验角色，再委托 CourseService 做名额/重复校验。
     */
    // @UseCase:UC002 学生选课
    public SelectRecord selectCourse(String token, String courseId) {
        Student student = authService.requireStudent(token);
        return courseService.selectCourse(student, courseId);
    }

    /**
     * 兼容前端契约的按 userId 选课入口（前端暂未携带 token）。
     * 仍然校验该 userId 对应的用户必须是学生。
     */
    public SelectRecord selectCourseByUserId(String userId, String courseId) {
        Student student = requireStudent(userId);
        return courseService.selectCourse(student, courseId);
    }

    /** 查看我的课程。 */
    // @UseCase:UC009 查看我的课程
    public List<Course> listMyCourses(String token) {
        Student student = authService.requireStudent(token);
        return learningService.listMyCourses(student.getUserId());
    }

    /** 查询学习进度，默认按课件完成度。 */
    // @UseCase:UC007 学习进度查询
    public LearningProgress getProgress(String token, String courseId, String strategy) {
        Student student = authService.requireStudent(token);
        return learningService.getProgress(student.getUserId(), courseId, strategy);
    }

    /** 按 userId 查询学习进度（前端演示可直接传学生编号）。 */
    public LearningProgress getProgressByUserId(String userId, String courseId, String strategy) {
        Student student = requireStudent(userId);
        return learningService.getProgress(student.getUserId(), courseId, strategy);
    }

    /** 标记课件已学习。 */
    // @UseCase:UC008 记录课件学习进度
    public LearningProgress markCoursewareCompleted(String token, String courseId, String wareId) {
        Student student = authService.requireStudent(token);
        return learningService.markCoursewareCompleted(student.getUserId(), courseId, wareId);
    }

    /**
     * 作业列表：学习测评子系统预留入口。
     *
     * <p>报告规划该子系统后续扩展作业发布、提交、成绩查看；当前版本返回空列表，
     * 不伪造业务数据，接口与前端的 assignments 字段保持兼容。</p>
     */
    public List<Object> listAssignments(String courseId) {
        return Collections.emptyList();
    }

    // ==================== 教师业务 ====================

    /**
     * 教师发布课程：校验角色 → 业务校验 → 发布课程事件通知学生。
     */
    // @UseCase:UC005 教师发布课程
    public Course publishCourse(String token, String courseId, String courseName,
                                int maxNum, String intro) {
        Teacher teacher = authService.requireTeacher(token);
        Course course = courseService.publishCourse(teacher, courseId, courseName, maxNum, intro);
        // 观察者模式：发布事件，由订阅者决定通知哪些学生
        eventPublisher.publish(new CourseEvent(
                CourseEvent.COURSE_PUBLISHED,
                course.getCourseId(),
                course.getCourseName(),
                "",
                teacher.getUserName()));
        return course;
    }

    /**
     * 教师上传课件：校验角色 → 文件校验/绑定 → 发布课件更新事件。
     */
    // @UseCase:UC004 教师上传课件
    public Courseware uploadCourseware(String token, String courseId, String fileName) {
        Teacher teacher = authService.requireTeacher(token);
        Course course = courseService.getCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }
        Courseware ware = coursewareService.uploadCourseware(teacher, courseId, fileName);
        eventPublisher.publish(new CourseEvent(
                CourseEvent.COURSEWARE_UPLOADED,
                courseId,
                course.getCourseName(),
                fileName,
                teacher.getUserName()));
        return ware;
    }

    // ==================== 通知 ====================

    /** 当前登录用户的通知列表。 */
    // @UseCase:UC010 查看站内通知
    public List<CourseNotification> notifications(String token) {
        User user = authService.requireUser(token);
        return notificationObserver.listByUser(user.getUserId());
    }

    /** 按 userId 查询通知（前端演示用）。 */
    public List<CourseNotification> notificationsByUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户编号不能为空");
        }
        if (findUser(userId) == null) {
            throw new AuthException("用户不存在：" + userId);
        }
        return notificationObserver.listByUser(userId);
    }

    // ==================== 测试 / 演示辅助 ====================

    /**
     * 清空运行态（会话 + 通知），不清空 DataStore / ProgressStore。
     * 用于测试隔离与重新演示，不影响已订阅的观察者。
     */
    public void resetRuntimeState() {
        authService.clearSessions();
        notificationObserver.clear();
    }

    /** 当前订阅者数量，便于确认观察者只订阅一次。 */
    public int observerCount() {
        return eventPublisher.observerCount();
    }

    /** 当前在线会话数。 */
    public int onlineCount() {
        return authService.onlineCount();
    }

    /**
     * 按 userId 找学生并校验角色，供不携带 token 的演示接口使用。
     */
    private Student requireStudent(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户编号不能为空");
        }
        User user = findUser(userId);
        if (user == null) {
            throw new AuthException("用户不存在：" + userId);
        }
        if (!(user instanceof Student)) {
            throw new PermissionDeniedException("该操作仅限学生");
        }
        return (Student) user;
    }

    private User findUser(String userId) {
        for (User user : DataStore.userList) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }
}
