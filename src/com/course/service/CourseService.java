package com.course.service;

import com.course.model.Course;
import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.Teacher;
import com.course.repository.DataStore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 课程内容管理子系统 —— 课程、选课业务服务。
 *
 * <p>承载课程发布维护、浏览、学生选课业务；业务规则（名额校验、重复选课校验）
 * 全部收在 service 层，持久化统一通过 DataStore 的静态 List 完成。</p>
 *
 * <p>注释标记约定：@Pattern:xxx 标注设计模式落点，@UseCase:UC00x 对应用例编号。</p>
 */
public class CourseService {

    /**
     * 教师发布课程。
     *
     * @param teacher    发布课程的教师
     * @param courseId   课程编号（主键，不允许重复）
     * @param courseName 课程名称
     * @param maxNum     容量上限，剩余名额初始等于容量
     * @return 新建的课程对象
     */
    // @UseCase:UC005 教师发布课程信息
    public Course publishCourse(Teacher teacher, String courseId, String courseName, int maxNum) {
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

        // 初始剩余名额 = 容量上限
        Course course = new Course(courseId, courseName, maxNum, maxNum);
        DataStore.courseList.add(course);
        return course;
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
     * 学生选课：依次做身份校验、课程存在校验、名额校验、重复选课校验，
     * 全部通过才生成选课记录并扣减剩余名额。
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
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }
        if (course.getRemainNum() <= 0) {
            throw new IllegalStateException("课程名额已满，无法选课：" + courseId);
        }
        String userId = student.getUserId();
        if (isSelected(userId, courseId)) {
            throw new IllegalStateException("重复选课：学生 " + userId + " 已选课程 " + courseId);
        }

        // SelectRecord 模型不含 userId/courseId 字段（禁止改 model），
        // 故把两者编码进 recordId，既承载多对多关联，又用于重复选课校验。
        String recordId = buildRecordId(userId, courseId);
        SelectRecord record = new SelectRecord(recordId, new Date());
        DataStore.selectRecordList.add(record);

        // 扣减剩余名额
        course.setRemainNum(course.getRemainNum() - 1);
        return record;
    }

    /**
     * 查询学生是否已选某门课程。
     */
    private boolean isSelected(String userId, String courseId) {
        String target = buildRecordId(userId, courseId);
        for (SelectRecord record : DataStore.selectRecordList) {
            if (target.equals(record.getRecordId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 组装选课记录主键：userId + "::" + courseId。
     */
    private String buildRecordId(String userId, String courseId) {
        return userId + "::" + courseId;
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
