package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.Teacher;
import com.course.model.User;
import com.course.repository.DataStore;
import com.course.service.factory.UserFactoryProvider;

import java.util.List;

/**
 * 课程内容管理子系统 —— 基础单元测试（纯 JDK，不依赖 JUnit）。
 *
 * <p>运行方式（项目根目录）：
 * <pre>
 *   javac -encoding UTF-8 -d out $(find src test -name "*.java")
 *   java -cp out com.course.service.CourseModuleTest
 * </pre>
 * </p>
 */
public class CourseModuleTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        testFactoryCreatesRightType();
        testPublishAndListCourse();
        testSelectCourseSuccess();
        testDuplicateSelectRejected();
        testFullCourseRejected();
        testUploadCourseware();
        testInvalidFileNameRejected();

        System.out.println("\n===== 测试结果：通过 " + passed + " / 失败 " + failed + " =====");
        if (failed > 0) {
            throw new AssertionError("存在失败的单元测试");
        }
    }

    /** 工厂方法模式：按角色造出正确的产品类型 */
    private static void testFactoryCreatesRightType() {
        reset();
        User stu = UserFactoryProvider.create("STUDENT", "u1", "stu01", "123", "S001");
        User tea = UserFactoryProvider.create("TEACHER", "u2", "tea01", "123", "T001");
        check("工厂造出 Student", stu instanceof Student);
        check("工厂造出 Teacher", tea instanceof Teacher);
    }

    /** 发布课程后可被浏览，剩余名额初始化正确 */
    private static void testPublishAndListCourse() {
        reset();
        CourseService service = new CourseService();
        Teacher tea = new Teacher("u2", "tea01", "123", "T001");
        Course c = service.publishCourse(tea, "C001", "Java 面向对象", 30);
        check("发布课程成功", c != null);
        check("剩余名额初始化为容量", c.getRemainNum() == 30);
        check("新契约课程含授课教师", "tea01".equals(c.getTeacherName()));
        List<Course> list = service.listCourses();
        check("课程列表包含新课程", list.size() == 1 && "C001".equals(list.get(0).getCourseId()));
    }

    /** 正常选课：生成记录并扣减名额 */
    private static void testSelectCourseSuccess() {
        reset();
        CourseService service = new CourseService();
        service.publishCourse(new Teacher("u2", "tea01", "123", "T001"), "C001", "Java", 2);
        Student stu = new Student("u1", "stu01", "123", "S001");
        SelectRecord record = service.selectCourse(stu, "C001");
        check("选课生成记录", record != null);
        check("选课记录含学生与课程编号", "u1".equals(record.getUserId()) && "C001".equals(record.getCourseId()));
        check("选课后剩余名额减一", DataStore.courseList.get(0).getRemainNum() == 1);
    }

    /** 重复选课应被拒绝 */
    private static void testDuplicateSelectRejected() {
        reset();
        CourseService service = new CourseService();
        service.publishCourse(new Teacher("u2", "tea01", "123", "T001"), "C001", "Java", 5);
        Student stu = new Student("u1", "stu01", "123", "S001");
        service.selectCourse(stu, "C001");
        check("重复选课被拒绝", expectThrow(() -> service.selectCourse(stu, "C001")));
        check("重复选课不重复扣名额", DataStore.courseList.get(0).getRemainNum() == 4);
    }

    /** 名额已满应被拒绝 */
    private static void testFullCourseRejected() {
        reset();
        CourseService service = new CourseService();
        service.publishCourse(new Teacher("u2", "tea01", "123", "T001"), "C001", "Java", 1);
        service.selectCourse(new Student("u1", "stu01", "123", "S001"), "C001");
        check("名额已满被拒绝", expectThrow(
                () -> service.selectCourse(new Student("u3", "stu02", "123", "S002"), "C001")));
    }

    /** 课件上传：合法文件名成功，并按课程可查 */
    private static void testUploadCourseware() {
        reset();
        CourseService courseService = new CourseService();
        courseService.publishCourse(new Teacher("u2", "tea01", "123", "T001"), "C001", "Java", 30);
        CoursewareService wareService = new CoursewareService();
        Courseware ware = wareService.uploadCourseware(
                new Teacher("u2", "tea01", "123", "T001"), "C001", "chapter01.pdf");
        check("课件上传成功", ware != null);
        check("课件编号含课程编码", ware.getWareId().startsWith("C001::"));
        check("课件直接绑定课程编号", "C001".equals(ware.getCourseId()));
        check("上传时间符合契约格式", ware.getUploadTime().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}"));
        check("按课程查到课件", wareService.listCoursewares("C001").size() == 1);
    }

    /** 非法课件文件名应被拒绝 */
    private static void testInvalidFileNameRejected() {
        reset();
        CourseService courseService = new CourseService();
        courseService.publishCourse(new Teacher("u2", "tea01", "123", "T001"), "C001", "Java", 30);
        CoursewareService wareService = new CoursewareService();
        Teacher tea = new Teacher("u2", "tea01", "123", "T001");
        check("非法扩展名被拒绝", expectThrow(() -> wareService.uploadCourseware(tea, "C001", "virus.exe")));
        check("无扩展名被拒绝", expectThrow(() -> wareService.uploadCourseware(tea, "C001", "readme")));
    }

    /** 每个用例前清空内存存储，避免相互干扰 */
    private static void reset() {
        DataStore.userList.clear();
        DataStore.courseList.clear();
        DataStore.selectRecordList.clear();
        DataStore.coursewareList.clear();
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

    private static boolean expectThrow(Runnable action) {
        try {
            action.run();
            return false;
        } catch (RuntimeException e) {
            return true;
        }
    }
}
