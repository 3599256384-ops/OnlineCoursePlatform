package com.course.model;

public class Student extends User {
    private String stuId;

    public Student() {
    }

    public Student(String userId, String userName, String password, String stuId) {
        super(userId, userName, password);
        this.stuId = stuId;
    }

    public void selectCourse() {
    }

    public void viewCourse() {
    }

    @Override
    public boolean login(String inputPwd) {
        return password.equals(inputPwd);
    }

    @Override
    public void logout() {
    }

    public String getStuId() {
        return stuId;
    }

    public void setStuId(String stuId) {
        this.stuId = stuId;
    }
}