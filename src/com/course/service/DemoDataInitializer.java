package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.Student;
import com.course.model.Teacher;
import com.course.model.User;
import com.course.repository.DataStore;
import com.course.repository.ProgressStore;
import com.course.service.factory.UserFactoryProvider;

/**
 * 演示数据初始化器（组员5模块配套）。
 *
 * <p>骨架阶段 DataStore 为空，直接启动 Web 后前端看不到课程、也无法登录。
 * 本类在程序入口调用一次，写入可演示的账号、课程、课件、选课记录和学习进度；
 * 数据全部通过 Service / 工厂写入，不直接篡改业务规则。</p>
 *
 * <p>演示账号：</p>
 * <ul>
 *   <li>学生：stu01 / 123456（S001），stu02 / 123456（S002）</li>
 *   <li>教师：tea01 / 123456（T001）</li>
 * </ul>
 *
 * <p>初始化按“列表为空才写入”判断，可重复调用，不会产生重复数据；测试可调用
 * {@link #resetAll()} 清空后重新初始化。</p>
 */
public final class DemoDataInitializer {

    private DemoDataInitializer() {
    }

    /**
     * 确保演示数据存在。可重复调用。
     */
    public static synchronized void ensureSeedData() {
        seedDemoUsersIfEmpty();

        Teacher teacher = findTeacher();
        if (teacher == null) {
            // 没有教师账号就无法继续造课程；保留已有数据，避免写入半套脏数据
            return;
        }

        seedCoursesIfEmpty(teacher);
        seedCoursewaresIfEmpty(teacher);
        seedSelectionsIfEmpty();
        seedProgressIfEmpty();
    }

    /**
     * 清空内存存储（用户、课程、选课、课件、学习进度）。
     * 测试隔离或重新演示时使用；会话/通知由 facade.resetRuntimeState() 清理。
     */
    public static synchronized void resetAll() {
        DataStore.userList.clear();
        DataStore.courseList.clear();
        DataStore.selectRecordList.clear();
        DataStore.coursewareList.clear();
        ProgressStore.clearAll();
    }

    private static void seedDemoUsersIfEmpty() {
        if (!DataStore.userList.isEmpty()) {
            return;
        }
        // 使用组员4实现的工厂方法创建用户，保证演示数据也走统一创建入口
        DataStore.userList.add(UserFactoryProvider.create(
                UserFactoryProvider.ROLE_STUDENT, "S001", "stu01", "123456", "2024001"));
        DataStore.userList.add(UserFactoryProvider.create(
                UserFactoryProvider.ROLE_STUDENT, "S002", "stu02", "123456", "2024002"));
        DataStore.userList.add(UserFactoryProvider.create(
                UserFactoryProvider.ROLE_TEACHER, "T001", "tea01", "123456", "T2024001"));
    }

    private static void seedCoursesIfEmpty(Teacher teacher) {
        if (!DataStore.courseList.isEmpty()) {
            return;
        }
        CourseService courseService = new CourseService();
        courseService.publishCourse(teacher, "C001", "Java 面向对象程序设计", 30,
                "类、继承、多态、接口与集合框架，配套课件与学习进度演示。");
        courseService.publishCourse(teacher, "C002", "软件工程", 25,
                "需求分析、UML 建模、软件测试与项目管理。");
        courseService.publishCourse(teacher, "C003", "数据结构", 40,
                "线性表、栈、队列、树、图与经典算法。");
    }

    private static void seedCoursewaresIfEmpty(Teacher teacher) {
        if (!DataStore.coursewareList.isEmpty() || findCourse("C001") == null) {
            return;
        }
        CoursewareService coursewareService = new CoursewareService();
        coursewareService.uploadCourseware(teacher, "C001", "第01章-面向对象基础.pdf");
        coursewareService.uploadCourseware(teacher, "C001", "第02章-类与对象.pdf");
        coursewareService.uploadCourseware(teacher, "C002", "第01章-需求分析.pdf");
    }

    private static void seedSelectionsIfEmpty() {
        // 注释掉自动预选课，启动后所有课程空白，自己手动选课测试
        if (!DataStore.selectRecordList.isEmpty()) {
            return;
        }
        Student stu01 = findStudent("S001");
        Student stu02 = findStudent("S002");
        if (stu01 == null || stu02 == null
                || findCourse("C001") == null || findCourse("C002") == null) {
            return;
        }
        CourseService courseService = new CourseService();
        // courseService.selectCourse(stu01, "C001");
        // courseService.selectCourse(stu01, "C002");
        // courseService.selectCourse(stu02, "C002");
    }

    private static void seedProgressIfEmpty() {
        if (!ProgressStore.isEmpty()) {
            return;
        }
        Courseware firstWare = findCourseware("C001", "第01章-面向对象基础.pdf");
        if (firstWare != null) {
            // S001 在 C001 完成 1/2 个课件，进度 50%，便于前端/答辩演示
            ProgressStore.markCompleted("S001", "C001", firstWare.getWareId());
        }
    }

    private static User findUser(String userId) {
        for (User user : DataStore.userList) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }

    private static Teacher findTeacher() {
        for (User user : DataStore.userList) {
            if (user instanceof Teacher) {
                return (Teacher) user;
            }
        }
        return null;
    }

    private static Student findStudent(String userId) {
        User user = findUser(userId);
        return user instanceof Student ? (Student) user : null;
    }

    private static Course findCourse(String courseId) {
        for (Course course : DataStore.courseList) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }

    private static Courseware findCourseware(String courseId, String fileName) {
        for (Courseware ware : DataStore.coursewareList) {
            if (courseId.equals(ware.getCourseId()) && fileName.equals(ware.getFileName())) {
                return ware;
            }
        }
        return null;
    }
}