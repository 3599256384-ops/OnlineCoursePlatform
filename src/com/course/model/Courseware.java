package com.course.model;

import java.util.Date;

public class Courseware {
    private String wareId;
    private String fileName;
    private Date uploadTime;

    public Courseware() {
    }

    public Courseware(String wareId, String fileName, Date uploadTime) {
        this.wareId = wareId;
        this.fileName = fileName;
        this.uploadTime = uploadTime;
    }

    public String getWareId() {
        return wareId;
    }

    public void setWareId(String wareId) {
        this.wareId = wareId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Date getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(Date uploadTime) {
        this.uploadTime = uploadTime;
    }
}