package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.User;
import com.course.repository.DataStore;
import com.course.service.auth.AuthException;
import com.course.service.auth.LoginResult;
import com.course.service.auth.PermissionDeniedException;
import com.course.service.facade.CourseDetail;
import com.course.service.facade.CoursePlatformFacade;
import com.course.service.learning.LearningProgress;
import com.course.service.observer.CourseNotification;

import java.util.List;

/**
 * 用户权限互动子系统 + 学习测评子系统 —— 组员5基础单元测试（纯 JDK，不依赖 JUnit）。
 *
 * <p>运行方式（项目根目录，JDK 21）：</p>
 * <pre>
 *   javac -encoding UTF-8 -d out (src 与 test 下全部 .java)
 *   java -cp out com.course.service.UserLearningModuleTest
 * </pre>
 */
public class UserLearningModuleTest {

    private static final CoursePlatformFacade FACADE = CoursePlatformFacade.getInstance();

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testLoginSuccessAndRole();
        testLoginFailureAndLogout();
        testRolePermission();
        testCoursewareProgressStrategy();
        testTimeProgressStrategy();
        testNotSelectedCourseProgress();
        testMarkCoursewareCompleted();
        testMarkCoursewareRejected();
        testObserverNotifiesEnrolledStudents();
        testObserverNotifiesAllOnPublish();
        testCourseDetailAndMyCourses();
        testSelectCourseByUserId();
        testUnknownStrategyRejected();
        testObserverSubscribedOnce();

        System.out.println("\n===== 组员5测试结果：通过 " + passed + " / 失败 " + failed + " =====");
        if (failed > 0) {
            throw new AssertionError("存在失败的单元测试");
        }
    }

    /** 登录成功返回 token 和正确角色。 */
    private static void testLoginSuccessAndRole() {
        reset();
        LoginResult student = FACADE.login("stu01", "123456");
        LoginResult teacher = FACADE.login("tea01", "123456");
        check("学生登录成功", student.getToken() != null && !student.getToken().isEmpty());
        check("学生角色为 STUDENT", "STUDENT".equals(student.getRole()));
        check("学生编号正确", "S001".equals(student.getUser().getUserId()));
        check("教师角色为 TEACHER", "TEACHER".equals(teacher.getRole()));
        check("登录后在线会话数为 2", FACADE.onlineCount() == 2);
    }

    /** 密码错误、账号为空抛认证异常；登出后 token 失效。 */
    private static void testLoginFailureAndLogout() {
        reset();
        check("密码错误被拒绝", expectThrows(AuthException.class,
                () -> FACADE.login("stu01", "wrong")));
        check("用户名不存在被拒绝", expectThrows(AuthException.class,
                () -> FACADE.login("nobody", "123456")));
        check("空用户名被拒绝", expectThrows(AuthException.class,
                () -> FACADE.login("", "123456")));

        LoginResult student = FACADE.login("stu01", "123456");
        FACADE.logout(student.getToken());
        check("登出后 token 失效", expectThrows(AuthException.class,
                () -> FACADE.currentUser(student.getToken())));
        check("登出后在线会话数归零", FACADE.onlineCount() == 0);
    }

    /** 角色权限：学生不能发布/上传，教师不能选课/看学习进度。 */
    private static void testRolePermission() {
        reset();
        LoginResult student = FACADE.login("stu01", "123456");
        LoginResult teacher = FACADE.login("tea01", "123456");

        check("学生不能发布课程", expectThrows(PermissionDeniedException.class,
                () -> FACADE.publishCourse(student.getToken(), "C900", "越权课程", 10, "")));
        check("学生不能上传课件", expectThrows(PermissionDeniedException.class,
                () -> FACADE.uploadCourseware(student.getToken(), "C001", "x.pdf")));
        check("教师不能选课", expectThrows(PermissionDeniedException.class,
                () -> FACADE.selectCourse(teacher.getToken(), "C003")));
        check("按 userId 也不能让教师选课", expectThrows(PermissionDeniedException.class,
                () -> FACADE.selectCourseByUserId("T001", "C003")));
        check("未登录不能发布课程", expectThrows(AuthException.class,
                () -> FACADE.publishCourse(null, "C900", "未登录课程", 10, "")));
    }

    /** 策略模式：按课件完成度计算，S001 在 C001 完成 1/2 → 50%。 */
    private static void testCoursewareProgressStrategy() {
        reset();
        LearningProgress progress = FACADE.getProgressByUserId("S001", "C001", "COURSEWARE");
        check("课件策略名正确", "COURSEWARE".equals(progress.getStrategy()));
        check("已完成 1 个课件", progress.getCompletedCoursewares() == 1);
        check("课件总数为 2", progress.getTotalCoursewares() == 2);
        check("进度为 50%", progress.getPercent() == 50);
        check("状态为学习中", "LEARNING".equals(progress.getStatus()));
        check("已选课标记为 true", progress.isSelected());
    }

    /** 策略模式：切换为按选课天数估算，结果应不同且为 10 的倍数。 */
    private static void testTimeProgressStrategy() {
        reset();
        LearningProgress progress = FACADE.getProgressByUserId("S001", "C001", "TIME");
        check("时间策略名正确", "TIME".equals(progress.getStrategy()));
        check("时间策略进度按天累计", progress.getPercent() >= 10
                && progress.getPercent() <= 100 && progress.getPercent() % 10 == 0);
        check("时间策略与课件策略结果不同", progress.getPercent() != 50);
    }

    /** 未选课：进度为 0，状态 NOT_SELECTED。 */
    private static void testNotSelectedCourseProgress() {
        reset();
        LearningProgress progress = FACADE.getProgressByUserId("S001", "C003", "COURSEWARE");
        check("未选课进度为 0", progress.getPercent() == 0);
        check("未选课状态正确", "NOT_SELECTED".equals(progress.getStatus()));
        check("未选课 selected 为 false", !progress.isSelected());
    }

    /** 记录课件学习：1/2 → 2/2，进度 100%，重复记录幂等。 */
    private static void testMarkCoursewareCompleted() {
        reset();
        LoginResult student = FACADE.login("stu01", "123456");
        Courseware second = findWare("C001", "第02章-类与对象.pdf");
        check("找到第02章课件", second != null);

        LearningProgress progress = FACADE.markCoursewareCompleted(
                student.getToken(), "C001", second.getWareId());
        check("完成第02章后进度 100%", progress.getPercent() == 100);
        check("完成课件数为 2", progress.getCompletedCoursewares() == 2);
        check("状态变为 COMPLETED", "COMPLETED".equals(progress.getStatus()));

        LearningProgress again = FACADE.markCoursewareCompleted(
                student.getToken(), "C001", second.getWareId());
        check("重复记录不重复计数", again.getCompletedCoursewares() == 2);
    }

    /** 未选课或课件不属于该课程时，记录学习应被拒绝。 */
    private static void testMarkCoursewareRejected() {
        reset();
        LoginResult s2 = FACADE.login("stu02", "123456");
        Courseware ware = findWare("C001", "第01章-面向对象基础.pdf");
        check("未选课不能记录学习", expectThrows(IllegalStateException.class,
                () -> FACADE.markCoursewareCompleted(s2.getToken(), "C001", ware.getWareId())));

        LoginResult s1 = FACADE.login("stu01", "123456");
        check("非法课件编号被拒绝", expectThrows(IllegalArgumentException.class,
                () -> FACADE.markCoursewareCompleted(s1.getToken(), "C001", "C001::不存在.pdf")));
    }

    /** 观察者模式：教师上传课件，只通知已选该课程的学生。 */
    private static void testObserverNotifiesEnrolledStudents() {
        reset();
        LoginResult s1 = FACADE.login("stu01", "123456");
        LoginResult s2 = FACADE.login("stu02", "123456");
        LoginResult tea = FACADE.login("tea01", "123456");

        int before = FACADE.notifications(s1.getToken()).size();
        Courseware ware = FACADE.uploadCourseware(tea.getToken(), "C001", "第04章-接口与多态.pdf");

        List<CourseNotification> s1Notifications = FACADE.notifications(s1.getToken());
        check("已选课学生收到课件通知", s1Notifications.size() == before + 1);
        check("通知标题为课件更新", s1Notifications.get(s1Notifications.size() - 1)
                .getTitle().contains("课件"));
        check("通知内容含文件名", s1Notifications.get(s1Notifications.size() - 1)
                .getContent().contains(ware.getFileName()));
        check("未选该课程的学生不被打扰", FACADE.notifications(s2.getToken()).isEmpty());
    }

    /** 观察者模式：教师发布新课程，通知全部学生。 */
    private static void testObserverNotifiesAllOnPublish() {
        reset();
        LoginResult s1 = FACADE.login("stu01", "123456");
        LoginResult s2 = FACADE.login("stu02", "123456");
        LoginResult tea = FACADE.login("tea01", "123456");

        Course course = FACADE.publishCourse(tea.getToken(), "C900", "设计模式专题", 20, "测试课程");
        check("发布课程成功", course != null);

        List<CourseNotification> n1 = FACADE.notifications(s1.getToken());
        List<CourseNotification> n2 = FACADE.notifications(s2.getToken());
        check("学生1收到新课程通知", n1.size() == 1);
        check("学生2收到新课程通知", n2.size() == 1);
        check("通知标题为新课程上线", "新课程上线".equals(n1.get(0).getTitle()));
        check("通知内容含课程名", n1.get(0).getContent().contains("设计模式专题"));
    }

    /** 外观模式：课程详情聚合课程、课件与空作业列表；我的课程只含已选课程。 */
    private static void testCourseDetailAndMyCourses() {
        reset();
        CourseDetail detail = FACADE.getCourseDetail("C001");
        check("详情返回课程", detail.getCourse() != null
                && "C001".equals(detail.getCourse().getCourseId()));
        check("详情含 2 个课件", detail.getCoursewares().size() == 2);
        check("详情作业列表为空（预留）", detail.getAssignments().isEmpty());
        check("不存在的课程详情被拒绝", expectThrows(IllegalArgumentException.class,
                () -> FACADE.getCourseDetail("NOPE")));

        LoginResult student = FACADE.login("stu01", "123456");
        List<Course> myCourses = FACADE.listMyCourses(student.getToken());
        check("我的课程包含 C001 和 C002", myCourses.size() == 2);
        check("我的课程编号正确", myCourses.stream()
                .anyMatch(c -> "C001".equals(c.getCourseId()))
                && myCourses.stream().anyMatch(c -> "C002".equals(c.getCourseId())));
    }

    /** 按 userId 选课入口：成功扣减名额，重复选课被拒绝。 */
    private static void testSelectCourseByUserId() {
        reset();
        int before = FACADE.getCourse("C003").getRemainNum();
        SelectRecord record = FACADE.selectCourseByUserId("S002", "C003");
        check("按 userId 选课成功", record != null);
        check("选课后剩余名额减一", FACADE.getCourse("C003").getRemainNum() == before - 1);
        check("重复选课被拒绝", expectThrows(IllegalStateException.class,
                () -> FACADE.selectCourseByUserId("S002", "C003")));
    }

    /** 未知进度策略应被拒绝。 */
    private static void testUnknownStrategyRejected() {
        reset();
        LoginResult student = FACADE.login("stu01", "123456");
        check("未知策略被拒绝", expectThrows(IllegalArgumentException.class,
                () -> FACADE.getProgress(student.getToken(), "C001", "BAD_STRATEGY")));
    }

    /** 外观初始化时只订阅一个观察者，避免重复通知。 */
    private static void testObserverSubscribedOnce() {
        reset();
        check("观察者只订阅一次", FACADE.observerCount() == 1);
    }

    /** 每个用例前清空内存存储、会话和通知，再恢复演示数据，避免相互干扰。 */
    private static void reset() {
        DemoDataInitializer.resetAll();
        FACADE.resetRuntimeState();
        DemoDataInitializer.ensureSeedData();
        // 组员3取消了启动自动预选，测试自行准备选课夹具，保证进度/通知用例可重复
        seedSelectionsForTests();
    }

    private static void seedSelectionsForTests() {
        CourseService courses = new CourseService();
        selectIfNeeded(courses, "S001", "C001");
        selectIfNeeded(courses, "S001", "C002");
        selectIfNeeded(courses, "S002", "C002");
    }

    /** 已选则跳过，保证在“自动预选”和“无预选”两种种子数据下都能运行。 */
    private static void selectIfNeeded(CourseService courses, String userId, String courseId) {
        for (SelectRecord record : DataStore.selectRecordList) {
            if (userId.equals(record.getUserId()) && courseId.equals(record.getCourseId())) {
                return;
            }
        }
        Student student = findStudent(userId);
        if (student != null) {
            courses.selectCourse(student, courseId);
        }
    }

    private static Student findStudent(String userId) {
        for (User user : DataStore.userList) {
            if (userId.equals(user.getUserId()) && user instanceof Student) {
                return (Student) user;
            }
        }
        return null;
    }

    private static Courseware findWare(String courseId, String fileName) {
        for (Courseware ware : FACADE.listCoursewares(courseId)) {
            if (fileName.equals(ware.getFileName())) {
                return ware;
            }
        }
        return null;
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static boolean expectThrows(Class<? extends Throwable> expected, Runnable action) {
        try {
            action.run();
            return false;
        } catch (Throwable e) {
            if (expected.isInstance(e)) {
                return true;
            }
            System.out.println("    期望 " + expected.getSimpleName()
                    + "，实际 " + e.getClass().getSimpleName() + "：" + e.getMessage());
            return false;
        }
    }
}
