package com.course.service.facade;

import com.course.model.Course;
import com.course.model.Courseware;

import java.util.List;

/**
 * 课程详情聚合对象：课程 + 课件列表 + 作业列表（学习测评子系统预留）。
 *
 * <p>对应接口契约 GET /api/courses/{courseId} 的响应结构。
 * 当前版本作业功能只保留空列表入口，后续扩展时在 Facade 中填充。</p>
 */
public class CourseDetail {

    private final Course course;
    private final List<Courseware> coursewares;
    private final List<Object> assignments;

    public CourseDetail(Course course, List<Courseware> coursewares, List<Object> assignments) {
        this.course = course;
        this.coursewares = coursewares;
        this.assignments = assignments;
    }

    public Course getCourse() {
        return course;
    }

    public List<Courseware> getCoursewares() {
        return coursewares;
    }

    public List<Object> getAssignments() {
        return assignments;
    }
}
