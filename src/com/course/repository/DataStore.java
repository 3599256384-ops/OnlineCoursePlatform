package com.course.repository;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * 内存模拟持久化存储，后续组员填充增删查逻辑
 */
public class DataStore {
    //保存所有用户（学生+教师）
    public static List<User> userList = new ArrayList<>();
    //保存课程
    public static List<Course> courseList = new ArrayList<>();
    //选课记录
    public static List<SelectRecord> selectRecordList = new ArrayList<>();
    //课件
    public static List<Courseware> coursewareList = new ArrayList<>();
}