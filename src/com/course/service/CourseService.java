package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.Teacher;
import com.course.repository.DataStore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 课程与选课业务服务。
 */
public class CourseService {

    /**
     * 教师发布课程。按新契约的 6 参构造创建课程（含授课教师与简介）。
     */
    public Course publishCourse(Teacher teacher, String courseId, String courseName,
                                int maxNum, String intro) {
        if (teacher == null) {
            throw new IllegalArgumentException("发布人（教师）不能为空");
        }
        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("课程编号不能为空");
        }
        if (courseName == null || courseName.trim().isEmpty()) {
            throw new IllegalArgumentException("课程名称不能为空");
        }
        if (maxNum <= 0) {
            throw new IllegalArgumentException("课程容量必须大于 0");
        }
        if (findCourse(courseId) != null) {
            throw new IllegalStateException("课程编号已存在：" + courseId);
        }

        Course course = new Course(courseId, courseName, teacher.getUserName(),
                maxNum, maxNum, intro);
        DataStore.courseList.add(course);
        return course;
    }

    /**
     * 兼容重载：不带简介，默认简介为空。
     */
    public Course publishCourse(Teacher teacher, String courseId, String courseName, int maxNum) {
        return publishCourse(teacher, courseId, courseName, maxNum, "");
    }

    /**
     * 浏览全部课程。
     */
    public List<Course> listCourses() {
        return new ArrayList<>(DataStore.courseList);
    }

    /**
     * 按编号查询课程详情；不存在返回 null。
     */
    public Course getCourse(String courseId) {
        return findCourse(courseId);
    }

    /**
     * 学生选课：身份校验 → 课程存在 → 名额校验 → 重复选课校验
     */
    public SelectRecord selectCourse(Student student, String courseId) {
        if (student == null) {
            throw new IllegalArgumentException("选课人（学生）不能为空");
        }
        return doSelectCourse(student.getUserId(), courseId);
    }

    /**
     * 按 userId 选课的重载
     */
    public boolean selectCourse(String courseId, String userId) {
        doSelectCourse(userId, courseId);
        return true;
    }

    /**
     * 选课核心逻辑
     */
    private SelectRecord doSelectCourse(String userId, String courseId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户编号不能为空");
        }
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }

        // 打印日志，用来核对后端真实剩余名额
        System.out.println("【选课校验】课程：" + course.getCourseName()
                + " 总名额：" + course.getMaxNum()
                + " 剩余名额：" + course.getRemainNum());

        if (course.getRemainNum() <= 0) {
            throw new IllegalStateException("课程名额已满，无法选课：" + courseId);
        }
        if (isSelected(userId, courseId)) {
            throw new IllegalStateException("重复选课：学生 " + userId + " 已选课程 " + courseId);
        }

        String recordId = "SR" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + "_" + userId + "_" + courseId;
        SelectRecord record = new SelectRecord(recordId, userId, courseId, new Date());
        DataStore.selectRecordList.add(record);

        course.setRemainNum(course.getRemainNum() - 1);
        System.out.println("【选课成功】选课之后剩余：" + course.getRemainNum());
        return record;
    }

    /**
     * 查询学生是否已选某门课程
     */
    private boolean isSelected(String userId, String courseId) {
        for (SelectRecord record : DataStore.selectRecordList) {
            if (userId.equals(record.getUserId()) && courseId.equals(record.getCourseId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 按编号查课程
     */
    private Course findCourse(String courseId) {
        for (Course course : DataStore.courseList) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }

    /**
     * 根据课程编号获取课件（只返回第一条）
     */
    public Courseware getCourseware(String courseId) {
        for (Courseware cw : DataStore.coursewareList) {
            if (cw.getCourseId().equals(courseId)) {
                return cw;
            }
        }
        return null;
    }
}