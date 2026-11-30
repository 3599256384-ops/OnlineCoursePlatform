package com.course.model;

public class Course {
    private String courseId;
    private String courseName;
    private int maxNum;
    private int remainNum;

    public Course() {
    }

    public Course(String courseId, String courseName, int maxNum, int remainNum) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.maxNum = maxNum;
        this.remainNum = remainNum;
    }

    public int getRemain() {
        return remainNum;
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
}