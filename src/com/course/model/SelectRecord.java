package com.course.model;

import java.util.Date;

/**
 * 选课记录：关联学生与课程，记录选课时间
 */
public class SelectRecord {
    // 记录编号
    private String recordId;
    // 选课学生编号
    private String userId;
    // 所选课程编号
    private String courseId;
    // 选课时间
    private Date selectTime;

    public SelectRecord() {
    }

    public SelectRecord(String recordId, String userId, String courseId, Date selectTime) {
        this.recordId = recordId;
        this.userId = userId;
        this.courseId = courseId;
        this.selectTime = selectTime;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public Date getSelectTime() {
        return selectTime;
    }

    public void setSelectTime(Date selectTime) {
        this.selectTime = selectTime;
    }
}
