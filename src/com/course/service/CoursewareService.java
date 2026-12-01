package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.Teacher;
import com.course.repository.DataStore;
import com.course.util.FileUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 课程内容管理子系统 —— 课件上传管理服务。
 *
 * <p>负责课件文件校验、与课程绑定、按课程查询课件；业务规则收在 service 层，
 * 持久化通过 DataStore 静态 List 完成。不改动 model 包任何实体类。</p>
 */
public class CoursewareService {

    /**
     * 教师上传课件：依次校验上传人、课程是否存在、课件文件名是否合法，
     * 通过后生成课件对象并绑定到课程。
     *
     * @param teacher  上传课件的教师
     * @param courseId 目标课程编号
     * @param fileName 课件文件名（含扩展名）
     * @return 新建的课件对象
     */
    // @UseCase:UC004 教师上传课件
    public Courseware uploadCourseware(Teacher teacher, String courseId, String fileName) {
        if (teacher == null) {
            throw new IllegalArgumentException("上传人（教师）不能为空");
        }
        Course course = findCourse(courseId);
        if (course == null) {
            throw new IllegalArgumentException("课程不存在：" + courseId);
        }
        if (!FileUtil.getInstance().isValidCoursewareName(fileName)) {
            throw new IllegalArgumentException("课件文件名不合法，仅支持 pdf/ppt/pptx/doc/docx/txt/md 类型：" + fileName);
        }

        // Courseware 模型不含 courseId 字段（禁止改 model），
        // 故把 courseId 编码进 wareId，用于按课程查询课件。
        String wareId = buildWareId(courseId, fileName);
        Courseware ware = new Courseware(wareId, fileName, new Date());
        DataStore.coursewareList.add(ware);
        return ware;
    }

    /**
     * 按课程编号查询其下课件。
     */
    // @UseCase:UC006 查看课程课件列表
    public List<Courseware> listByCourse(String courseId) {
        List<Courseware> result = new ArrayList<>();
        String prefix = courseId + "::";
        for (Courseware ware : DataStore.coursewareList) {
            if (ware.getWareId().startsWith(prefix)) {
                result.add(ware);
            }
        }
        return result;
    }

    /**
     * 组装课件编号：courseId + "::" + fileName（唯一标识并携带归属课程信息）。
     */
    private String buildWareId(String courseId, String fileName) {
        return courseId + "::" + fileName;
    }

    /**
     * 按编号查课程，未找到返回 null。
     */
    private Course findCourse(String courseId) {
        for (Course course : DataStore.courseList) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }
}
