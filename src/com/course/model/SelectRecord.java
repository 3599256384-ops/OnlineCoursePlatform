package com.course.model;

import java.util.Date;

public class SelectRecord {
    private String recordId;
    private Date selectTime;

    public SelectRecord() {
    }

    public SelectRecord(String recordId, Date selectTime) {
        this.recordId = recordId;
        this.selectTime = selectTime;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public Date getSelectTime() {
        return selectTime;
    }

    public void setSelectTime(Date selectTime) {
        this.selectTime = selectTime;
    }
}