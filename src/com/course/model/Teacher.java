package com.course.model;

public class Teacher extends User {
    private String teaId;

    public Teacher() {
    }

    public Teacher(String userId, String userName, String password, String teaId) {
        super(userId, userName, password);
        this.teaId = teaId;
    }

    public void publishCourse() {
    }

    public void uploadCourseware() {
    }

    @Override
    public boolean login(String inputPwd) {
        return password.equals(inputPwd);
    }

    @Override
    public void logout() {
    }

    public String getTeaId() {
        return teaId;
    }

    public void setTeaId(String teaId) {
        this.teaId = teaId;
    }
}