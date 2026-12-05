package com.course.model;

/**
 * 课程实体：对应契约中的 Course 结构
 * 字段命名与前端、API_CONTRACT.md 保持一致，前后端联调时不要私自改名
 */
public class Course {
    // 课程编号（主键）
    private String courseId;
    // 课程名称
    private String courseName;
    // 授课教师姓名
    private String teacherName;
    // 容量上限
    private int maxNum;
    // 剩余名额
    private int remainNum;
    // 课程简介
    private String intro;

    public Course() {
    }

    public Course(String courseId, String courseName, String teacherName,
                  int maxNum, int remainNum, String intro) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.teacherName = teacherName;
        this.maxNum = maxNum;
        this.remainNum = remainNum;
        this.intro = intro;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getMaxNum() {
        return maxNum;
    }

    public void setMaxNum(int maxNum) {
        this.maxNum = maxNum;
    }

    public int getRemainNum() {
        return remainNum;
    }

    public void setRemainNum(int remainNum) {
        this.remainNum = remainNum;
    }

    public String getIntro() {
        return intro;
    }

    public void setIntro(String intro) {
        this.intro = intro;
    }
}
