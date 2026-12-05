package com.course.model;

/**
 * 课件实体：对应契约中的 Courseware 结构
 * uploadTime 用字符串 "yyyy-MM-dd HH:mm"，与前端展示一致，避免日期格式化分歧
 */
public class Courseware {
    // 课件编号
    private String wareId;
    // 所属课程编号
    private String courseId;
    // 文件名（含扩展名）
    private String fileName;
    // 上传时间
    private String uploadTime;

    public Courseware() {
    }

    public Courseware(String wareId, String courseId, String fileName, String uploadTime) {
        this.wareId = wareId;
        this.courseId = courseId;
        this.fileName = fileName;
        this.uploadTime = uploadTime;
    }

    public String getWareId() {
        return wareId;
    }

    public void setWareId(String wareId) {
        this.wareId = wareId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(String uploadTime) {
        this.uploadTime = uploadTime;
    }
}
