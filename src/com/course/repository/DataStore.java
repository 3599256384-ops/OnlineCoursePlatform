package com.course.repository;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.User;

import java.util.ArrayList;
import java.util.List;

public class DataStore {
    // 保存所有用户（学生+教师）
    public static List<User> userList = new ArrayList<>();
    // 保存课程
    public static List<Course> courseList = new ArrayList<>();
    // 选课记录
    public static List<SelectRecord> selectRecordList = new ArrayList<>();
    // 课件
    public static List<Courseware> coursewareList = new ArrayList<>();

    // 根据 courseId 获取课件
    public static Courseware getCoursewareByCourseId(String courseId) {
        return coursewareList.stream()
                .filter(cw -> cw.getCourseId().equals(courseId))
                .findFirst()
                .orElse(null);
    }
}