package com.course.service;

import com.course.model.Course;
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
 *
 * <p>对应接口契约（frontend/API_CONTRACT.md）：
 * <pre>
 *   List&lt;Course&gt; listCourses()                        → GET  /api/courses
 *   Course getCourse(String courseId)                  → GET  /api/courses/{id}
 *   boolean selectCourse(String courseId, String userId) → POST /api/courses/{id}/select
 * </pre>
 * 课程内容管理子系统的工厂方法模式在 service/factory 包落地。</p>
 *
 * <p>注释标记：@Pattern:xxx 标注设计模式，@UseCase:UC00x 对应用例编号。</p>
 */
public class CourseService {

    /**
     * 教师发布课程。按新契约的 6 参构造创建课程（含授课教师与简介）。
     *
     * @param teacher    发布课程的教师
     * @param courseId   课程编号（主键，不允许重复）
     * @param courseName 课程名称
     * @param maxNum     容量上限，剩余名额初始等于容量
     * @param intro      课程简介（可为 null）
     * @return 新建的课程对象
     */
    // @UseCase:UC005 教师发布课程信息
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
     *
     * @return 课程列表（返回副本，避免调用方直接改动存储）
     */
    // @UseCase:UC003 学生浏览课程列表
    public List<Course> listCourses() {
        return new ArrayList<>(DataStore.courseList);
    }

    /**
     * 按编号查询课程详情；不存在返回 null。对应 GET /api/courses/{id}
     */
    public Course getCourse(String courseId) {
        return findCourse(courseId);
    }

    /**
     * 学生选课：身份校验 → 课程存在 → 名额校验 → 重复选课校验，
     * 全部通过才生成记录并扣减名额。
     *
     * @param student  选课的学生
     * @param courseId 目标课程编号
     * @return 生成的选课记录
     */
    // @UseCase:UC002 学生选课
    public SelectRecord selectCourse(Student student, String courseId) {
        if (student == null) {
            throw new IllegalArgumentException("选课人（学生）不能为空");
        }
        return doSelectCourse(student.getUserId(), courseId);
    }

    /**
     * 按 userId 选课的重载，对应契约 boolean selectCourse(String courseId, String userId)。
     *
     * @return 选课成功返回 true
     */
    // @UseCase:UC002 学生选课
    public boolean selectCourse(String courseId, String userId) {
        doSelectCourse(userId, courseId);
        return true;
    }

    /**
     * 选课核心逻辑（两种重载共用），返回生成的记录。
     */
    private SelectRecord doSelectCourse(String userId, String courseId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户编号不能为空");
        }
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }
        if (course.getRemainNum() <= 0) {
            throw new IllegalStateException("课程名额已满，无法选课：" + courseId);
        }
        if (isSelected(userId, courseId)) {
            throw new IllegalStateException("重复选课：学生 " + userId + " 已选课程 " + courseId);
        }

        // 新契约 SelectRecord 已有 userId/courseId 字段，直接赋值，无需编码进 recordId
        String recordId = "SR" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + "_" + userId + "_" + courseId;
        SelectRecord record = new SelectRecord(recordId, userId, courseId, new Date());
        DataStore.selectRecordList.add(record);

        course.setRemainNum(course.getRemainNum() - 1);
        return record;
    }

    /**
     * 查询学生是否已选某门课程（直接用新契约字段判断）。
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
     * 按编号查课程，未找到返回 null。
     */
    private Course findCourse(String courseId) {
        for (Course course : DataStore.courseList) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }
}
