package com.course.controller;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.service.DemoDataInitializer;
import com.course.service.auth.AuthException;
import com.course.service.auth.LoginResult;
import com.course.service.facade.CoursePlatformFacade;
import com.course.service.learning.LearningProgress;
import com.course.service.observer.CourseNotification;

import java.util.List;

/**
 * 组员5功能控制台演示（可选运行，不替代 Web 入口）。
 *
 * <p>用途：答辩/报告需要“控制台运行截图”时，直接运行本类即可看到
 * 登录鉴权 → 浏览课程 → 学习进度 → 记录学习 → 教师上传课件 → 学生收到通知
 * 的完整链路。Web 入口仍然是 {@link MainController}。</p>
 */
public class ConsoleDemo {

    public static void main(String[] args) {
        DemoDataInitializer.ensureSeedData();
        CoursePlatformFacade facade = CoursePlatformFacade.getInstance();

        System.out.println("==================================================");
        System.out.println(" 组员5 后端B 功能演示：用户权限 + 学习测评 + 设计模式");
        System.out.println("==================================================");

        // 1. 学生登录
        System.out.println("\n[1] 学生登录（UC001）");
        LoginResult studentLogin = facade.login("stu01", "123456");
        System.out.println("    登录成功，角色：" + studentLogin.getRole()
                + "，token：" + studentLogin.getToken());
        String studentToken = studentLogin.getToken();

        // 2. 浏览课程
        System.out.println("\n[2] 浏览课程列表（UC003）");
        List<Course> courses = facade.listCourses();
        for (Course course : courses) {
            System.out.printf("    %s  %-24s 教师：%s  剩余名额：%d/%d%n",
                    course.getCourseId(), course.getCourseName(),
                    course.getTeacherName(), course.getRemainNum(), course.getMaxNum());
        }

        // 3. 学习进度（策略模式：课件完成度）
        System.out.println("\n[3] 查询学习进度（UC007，策略=COURSEWARE）");
        LearningProgress progress = facade.getProgress(studentToken, "C001", "COURSEWARE");
        printProgress(progress);

        // 4. 按学习天数估算进度（策略模式：切换算法）
        System.out.println("\n[4] 同一份数据切换策略（策略=TIME）");
        LearningProgress timeProgress = facade.getProgress(studentToken, "C001", "TIME");
        printProgress(timeProgress);

        // 5. 记录课件学习，进度应变为 100%
        System.out.println("\n[5] 完成第02章课件（UC008）");
        Courseware secondWare = findCourseware(facade.listCoursewares("C001"), "第02章-类与对象.pdf");
        if (secondWare != null) {
            LearningProgress updated = facade.markCoursewareCompleted(
                    studentToken, "C001", secondWare.getWareId());
            printProgress(updated);
        }

        // 6. 教师登录并上传课件，观察者模式触发学生通知
        System.out.println("\n[6] 教师登录并上传课件（UC004 + 观察者模式）");
        LoginResult teacherLogin = facade.login("tea01", "123456");
        System.out.println("    教师登录成功，角色：" + teacherLogin.getRole());
        Courseware newWare = facade.uploadCourseware(
                teacherLogin.getToken(), "C001", "第03章-继承与多态.pdf");
        System.out.println("    上传成功：" + newWare.getFileName());

        // 7. 学生查看站内通知
        System.out.println("\n[7] 学生查看站内通知（UC010）");
        List<CourseNotification> notifications = facade.notifications(studentToken);
        if (notifications.isEmpty()) {
            System.out.println("    （无通知）");
        }
        for (CourseNotification notification : notifications) {
            System.out.println("    [" + notification.getCreateTime() + "] "
                    + notification.getTitle() + "：" + notification.getContent());
        }

        // 8. 登出后 token 失效
        System.out.println("\n[8] 登出后 token 失效（权限控制）");
        facade.logout(studentToken);
        try {
            facade.currentUser(studentToken);
            System.out.println("    [FAIL] 登出后仍能访问");
        } catch (AuthException e) {
            System.out.println("    [PASS] " + e.getMessage());
        }

        System.out.println("\n演示结束。Web 入口请运行 com.course.controller.MainController。");
    }

    private static void printProgress(LearningProgress progress) {
        System.out.printf("    课程 %s：%d%%（已完成 %d/%d 个课件，选课 %d 天，状态 %s）%n",
                progress.getCourseId(), progress.getPercent(),
                progress.getCompletedCoursewares(), progress.getTotalCoursewares(),
                progress.getEnrolledDays(), progress.getStatus());
    }

    private static Courseware findCourseware(List<Courseware> coursewares, String fileName) {
        for (Courseware ware : coursewares) {
            if (fileName.equals(ware.getFileName())) {
                return ware;
            }
        }
        return null;
    }
}
