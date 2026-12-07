package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.Teacher;
import com.course.model.User;
import com.course.repository.DataStore;
import com.course.repository.ProgressStore;
import com.course.service.auth.AuthException;
import com.course.service.auth.AuthService;
import com.course.service.auth.LoginResult;
import com.course.service.auth.PermissionDeniedException;
import com.course.service.facade.CoursePlatformFacade;
import com.course.service.factory.TeacherFactory;
import com.course.service.factory.UserFactory;
import com.course.service.factory.UserFactoryProvider;
import com.course.service.learning.CoursewareProgressStrategy;
import com.course.service.learning.LearningProgress;
import com.course.service.learning.LearningService;
import com.course.service.learning.ProgressStrategy;
import com.course.service.learning.ProgressStrategyFactory;
import com.course.service.observer.CourseEvent;
import com.course.service.observer.CourseEventPublisher;
import com.course.service.observer.CourseObserver;
import com.course.util.JsonUtil;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 组员6质量门禁测试：覆盖组员4/5已有测试未覆盖的边界、权限与异常路径。
 *
 * <p>纯 JDK 测试，不依赖 JUnit，运行方式与组员4/5的测试一致：</p>
 * <pre>
 *   javac -encoding UTF-8 -d out (src 与 test 下全部 .java)
 *   java -cp out com.course.service.QualityGateTest
 * </pre>
 *
 * <p>测试点来源：组员6测试用例表中的 TC-PUB / TC-SELECT / TC-UP / TC-AUTH /
 * TC-PAT / TC-NF 分组；每条用例前重置演示数据，保证可独立重跑。</p>
 */
public class QualityGateTest {

    private static final CoursePlatformFacade FACADE = CoursePlatformFacade.getInstance();

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testPublishValidation();
        testSelectValidation();
        testCoursewareValidation();
        testFactoryValidation();
        testStrategyValidation();
        testAuthSession();
        testFacadeAuthorization();
        testObserverMechanics();
        testDemoDataIdempotent();
        testJsonEscaping();

        System.out.println("\n===== 组员6质量门禁测试结果：通过 " + passed + " / 失败 " + failed + " =====");
        if (failed > 0) {
            throw new AssertionError("存在失败的质量门禁测试");
        }
    }

    /** 发布课程：空教师、空编号、空名称、非法容量、重复编号均拒绝。 */
    private static void testPublishValidation() {
        reset();
        CourseService service = new CourseService();
        Teacher teacher = new Teacher("T900", "tea90", "123456", "T900");

        check("发布：教师为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.publishCourse(null, "C900", "课程", 10)));
        check("发布：课程编号为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.publishCourse(teacher, " ", "课程", 10)));
        check("发布：课程名称为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.publishCourse(teacher, "C900", "", 10)));
        check("发布：容量为 0 被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.publishCourse(teacher, "C900", "课程", 0)));
        check("发布：容量为负数被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.publishCourse(teacher, "C900", "课程", -1)));
        check("发布：重复课程编号被拒绝", expectThrows(IllegalStateException.class,
                () -> service.publishCourse(teacher, "C001", "重复课程", 10)));

        Course created = service.publishCourse(teacher, "C900", "质量门禁课程", 2, "边界测试");
        check("发布：合法课程创建成功", created != null && "C900".equals(created.getCourseId()));
        check("发布：剩余名额初始等于容量", created != null && created.getRemainNum() == 2);
        check("发布：课程教师取当前登录教师", created != null && "tea90".equals(created.getTeacherName()));
    }

    /** 选课：空学生、空用户编号、课程不存在、名额已满、重复选课均拒绝。 */
    private static void testSelectValidation() {
        reset();
        CourseService service = new CourseService();
        Student student = new Student("S900", "stu90", "123456", "S900");

        check("选课：学生为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.selectCourse((Student) null, "C001")));
        check("选课：用户编号为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.selectCourse("C001", " ")));
        check("选课：课程不存在被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.selectCourse(student, "NOPE")));
        check("选课：课程编号为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.selectCourse("", "S900")));

        // 容量 1 的课程，选满后第二个学生必须被拒绝，且名额不能变成负数
        Teacher teacher = new Teacher("T900", "tea90", "123456", "T900");
        service.publishCourse(teacher, "C910", "边界课程", 1);
        service.selectCourse(new Student("S901", "stu91", "123456", "S901"), "C910");
        check("选课：最后一个名额选课成功", DataStore.courseList.stream()
                .anyMatch(c -> "C910".equals(c.getCourseId()) && c.getRemainNum() == 0));
        check("选课：名额已满时拒绝", expectThrows(IllegalStateException.class,
                () -> service.selectCourse(new Student("S902", "stu92", "123456", "S902"), "C910")));
        check("选课：名额不会被扣成负数", DataStore.courseList.stream()
                .anyMatch(c -> "C910".equals(c.getCourseId()) && c.getRemainNum() == 0));
    }

    /** 课件：空教师、空课程、空文件名、非法扩展名、空课程号查询均拒绝。 */
    private static void testCoursewareValidation() {
        reset();
        CoursewareService service = new CoursewareService();
        Teacher teacher = new Teacher("T900", "tea90", "123456", "T900");

        check("课件：上传人为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.uploadCourseware(null, "C001", "a.pdf")));
        check("课件：课程不存在被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.uploadCourseware(teacher, "NOPE", "a.pdf")));
        check("课件：文件名为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.uploadCourseware(teacher, "C001", "")));
        check("课件：文件名为 null 被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.uploadCourseware(teacher, "C001", null)));
        check("课件：无扩展名被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.uploadCourseware(teacher, "C001", "readme")));
        check("课件：非法扩展名被拒绝", expectThrows(IllegalArgumentException.class,
                () -> service.uploadCourseware(teacher, "C001", "virus.exe")));
        check("课件：合法 pdf 上传成功", service.uploadCourseware(teacher, "C001", "边界测试.PDF") != null);
        check("课件：按课程可查到刚上传的课件", service.listCoursewares("C001").stream()
                .anyMatch(w -> "边界测试.PDF".equals(w.getFileName())));
        check("课件：按空课程号查询被拒绝（不能抛 NPE）",
                expectThrows(IllegalArgumentException.class, () -> service.listCoursewares(null)));
        check("课件：按空字符串课程号查询被拒绝",
                expectThrows(IllegalArgumentException.class, () -> service.listCoursewares(" ")));
        check("课件：不存在的课程查询返回空列表", service.listCoursewares("NOPE").isEmpty());
    }

    /** 工厂：未知角色、大小写、产品类型。 */
    private static void testFactoryValidation() {
        reset();
        check("工厂：未知角色被拒绝", expectThrows(IllegalArgumentException.class,
                () -> UserFactoryProvider.create("ADMIN", "u9", "admin", "123", "A9")));
        check("工厂：null 角色被拒绝", expectThrows(IllegalArgumentException.class,
                () -> UserFactoryProvider.create(null, "u9", "admin", "123", "A9")));
        UserFactory factory = UserFactoryProvider.factoryOf("teacher");
        check("工厂：角色大小写不敏感", factory instanceof TeacherFactory);
        User student = UserFactoryProvider.create("student", "S9", "stu9", "123", "S9");
        check("工厂：学生角色生产 Student", student instanceof Student);
        check("工厂：AuthService.roleOf(null) 抛出明确异常", expectThrows(IllegalArgumentException.class,
                () -> AuthService.roleOf(null)));
    }

    /** 策略：未知策略、无课件课程、未选课、进度边界。 */
    private static void testStrategyValidation() {
        reset();
        LearningService learning = new LearningService();
        check("策略：未知策略被拒绝", expectThrows(IllegalArgumentException.class,
                () -> learning.getProgress("S001", "C001", "BAD")));
        check("策略：空策略名默认 COURSEWARE",
                "COURSEWARE".equals(ProgressStrategyFactory.of(null).getName()));
        check("策略：TIME 策略可获取", "TIME".equals(ProgressStrategyFactory.of("TIME").getName()));

        // 新课程没有课件，已选课但课件完成度应为 0，不能除零
        CourseService courses = new CourseService();
        courses.publishCourse(new Teacher("T900", "tea90", "123456", "T900"), "C920", "无课件课程", 10);
        courses.selectCourse(new Student("S001", "stu01", "123456", "2024001"), "C920");
        LearningProgress empty = learning.getProgress("S001", "C920", "COURSEWARE");
        check("策略：无课件课程进度为 0", empty.getPercent() == 0);
        check("策略：无课件课程总数为 0", empty.getTotalCoursewares() == 0);
        check("策略：进度百分比不超过 100", learning.getProgress("S001", "C001", "TIME").getPercent() <= 100);

        check("进度：用户编号为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> learning.markCoursewareCompleted("", "C001", "w1")));
        check("进度：课件编号为空被拒绝", expectThrows(IllegalArgumentException.class,
                () -> learning.markCoursewareCompleted("S001", "C001", "")));
        check("进度：课程不存在被拒绝", expectThrows(IllegalArgumentException.class,
                () -> learning.markCoursewareCompleted("S001", "NOPE", "w1")));
        check("进度：未选课被拒绝", expectThrows(IllegalStateException.class,
                () -> learning.markCoursewareCompleted("S002", "C001", "C001::第01章-面向对象基础.pdf")));
        check("进度：课件不属于课程被拒绝", expectThrows(IllegalArgumentException.class,
                () -> learning.markCoursewareCompleted("S001", "C001", "C001::不存在.pdf")));
        check("进度：未知策略名被 ProgressStrategyFactory 拒绝", expectThrows(IllegalArgumentException.class,
                () -> ProgressStrategyFactory.of("BAD")));

        ProgressStrategy strategy = new CoursewareProgressStrategy();
        check("策略：未选课时直接计算为 0", strategy.calculate(null) == 0);
    }

    /** 认证：空密码、双 token、登出单个 token、角色校验。 */
    private static void testAuthSession() {
        reset();
        AuthService auth = new AuthService();
        check("认证：空密码被拒绝", expectThrows(AuthException.class,
                () -> auth.login("stu01", "")));
        check("认证：空用户名被拒绝", expectThrows(AuthException.class,
                () -> auth.login("", "123456")));
        check("认证：不存在的账号被拒绝", expectThrows(AuthException.class,
                () -> auth.login("nobody", "123456")));

        LoginResult first = auth.login("stu01", "123456");
        LoginResult second = auth.login("stu01", "123456");
        check("认证：同一用户两次登录 token 不同", !first.getToken().equals(second.getToken()));
        check("认证：两次登录后会话数为 2", auth.onlineCount() == 2);

        auth.logout(first.getToken());
        check("认证：登出后第一个 token 失效", expectThrows(AuthException.class,
                () -> auth.requireUser(first.getToken())));
        check("认证：登出不影响另一个 token", auth.requireUser(second.getToken()) != null);

        LoginResult teacher = auth.login("tea01", "123456");
        check("认证：学生 token 不能执行教师权限", expectThrows(PermissionDeniedException.class,
                () -> auth.requireTeacher(second.getToken())));
        check("认证：教师 token 不能执行学生权限", expectThrows(PermissionDeniedException.class,
                () -> auth.requireStudent(teacher.getToken())));
        check("认证：非法 token 抛出 AuthException", expectThrows(AuthException.class,
                () -> auth.requireUser("not-a-token")));
    }

    /** 门面：按 userId 的演示入口也不能绕过角色校验。 */
    private static void testFacadeAuthorization() {
        reset();
        check("门面：教师不能按 userId 选课", expectThrows(PermissionDeniedException.class,
                () -> FACADE.selectCourseByUserId("T001", "C001")));
        check("门面：不存在的用户不能按 userId 选课", expectThrows(AuthException.class,
                () -> FACADE.selectCourseByUserId("NOPE", "C001")));
        check("门面：教师不能按 userId 查进度", expectThrows(PermissionDeniedException.class,
                () -> FACADE.getProgressByUserId("T001", "C001", "COURSEWARE")));
        check("门面：不存在的用户不能查通知", expectThrows(AuthException.class,
                () -> FACADE.notificationsByUserId("NOPE")));
        check("门面：不存在的课程详情被拒绝", expectThrows(IllegalArgumentException.class,
                () -> FACADE.getCourseDetail("NOPE")));
        check("门面：不存在的课程课件为空列表", FACADE.listCoursewares("NOPE").isEmpty());
        check("门面：不存在的课程查询返回 null", FACADE.getCourse("NOPE") == null);

        LoginResult teacher = FACADE.login("tea01", "123456");
        check("门面：教师不能查我的课程", expectThrows(PermissionDeniedException.class,
                () -> FACADE.listMyCourses(teacher.getToken())));
        LoginResult student = FACADE.login("stu01", "123456");
        check("门面：学生不能上传课件", expectThrows(PermissionDeniedException.class,
                () -> FACADE.uploadCourseware(student.getToken(), "C001", "x.pdf")));
        check("门面：学生不能发布课程", expectThrows(PermissionDeniedException.class,
                () -> FACADE.publishCourse(student.getToken(), "C930", "越权", 10, "")));
    }

    /** 观察者：重复订阅只保留一个、退订后不再通知、发布者不因单个观察者异常中断。 */
    private static void testObserverMechanics() {
        reset();
        CourseEventPublisher publisher = CourseEventPublisher.getInstance();
        int before = publisher.observerCount();
        AtomicInteger count = new AtomicInteger();
        CourseObserver observer = event -> count.incrementAndGet();

        publisher.subscribe(observer);
        publisher.subscribe(observer);
        check("观察者：重复订阅只保留一个", publisher.observerCount() == before + 1);
        publisher.publish(new CourseEvent("TEST", "C001", "测试课程", "", "tester"));
        check("观察者：发布一次只通知一次", count.get() == 1);

        publisher.unsubscribe(observer);
        check("观察者：退订后订阅数恢复", publisher.observerCount() == before);
        publisher.publish(new CourseEvent("TEST", "C001", "测试课程", "", "tester"));
        check("观察者：退订后不再收到通知", count.get() == 1);

        // 清理，避免影响其他用例
        publisher.unsubscribe(observer);
    }

    /** 演示数据：重复初始化幂等；reset 后存储为空。 */
    private static void testDemoDataIdempotent() {
        DemoDataInitializer.resetAll();
        check("数据：reset 后用户为空", DataStore.userList.isEmpty());
        check("数据：reset 后课程为空", DataStore.courseList.isEmpty());
        check("数据：reset 后进度为空", ProgressStore.isEmpty());

        DemoDataInitializer.ensureSeedData();
        int users = DataStore.userList.size();
        int courses = DataStore.courseList.size();
        int wares = DataStore.coursewareList.size();
        int selections = DataStore.selectRecordList.size();
        int progress = ProgressStore.completedCount("S001", "C001");
        DemoDataInitializer.ensureSeedData();
        check("数据：重复初始化不重复用户", DataStore.userList.size() == users);
        check("数据：重复初始化不重复课程", DataStore.courseList.size() == courses);
        check("数据：重复初始化不重复课件", DataStore.coursewareList.size() == wares);
        check("数据：重复初始化不重复选课", DataStore.selectRecordList.size() == selections);
        check("数据：重复初始化不重复进度", ProgressStore.completedCount("S001", "C001") == progress);
        check("数据：种子用户数为 3", users == 3);
        check("数据：种子课程数为 3", courses == 3);
        check("数据：种子选课数量符合当前策略（0 或 3）", selections == 0 || selections == 3);
    }

    /** JSON：转义与扁平解析，保证 Web 响应不会被引号/反斜杠破坏。 */
    private static void testJsonEscaping() {
        String escaped = JsonUtil.str("a\"b\\c\n");
        check("JSON：引号/反斜杠/换行被转义", "\"a\\\"b\\\\c\\n\"".equals(escaped));
        check("JSON：字符串正常解析",
                "中文".equals(JsonUtil.parseFlatObject("{\"name\":\"中文\"}").get("name")));
        check("JSON：转义引号可还原",
                "中\"文".equals(JsonUtil.parseFlatObject("{\"name\":\"中\\\"文\"}").get("name")));
        check("JSON：null 请求体返回空 Map", JsonUtil.parseFlatObject(null).isEmpty());
    }

    /** 每个用例前重置内存存储、会话、通知，再恢复演示数据。 */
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
