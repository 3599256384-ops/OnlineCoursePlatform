package com.course.service;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.Teacher;
import com.course.repository.DataStore;
import com.course.util.FileUtil;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 课件业务服务。
 *
 * <p>对应接口契约（frontend/API_CONTRACT.md）：
 * <pre>
 *   List&lt;Courseware&gt; listCoursewares(String courseId) → GET /api/courses/{id}/coursewares
 * </pre>
 * 负责课件文件校验、与课程绑定、按课程查询课件；业务规则收在 service 层，
 * 持久化通过 DataStore 静态 List 完成。不改动 model 包任何实体类。</p>
 */
public class CoursewareService {

    /**
     * 教师上传课件：依次校验上传人、课程是否存在、课件文件名是否合法，
     * 通过后按新契约 4 参构造生成课件（wareId/courseId/fileName/uploadTime）。
     *
     * uploadTime 格式与契约一致："yyyy-MM-dd HH:mm"。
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

        String wareId = buildWareId(courseId, fileName);
        String uploadTime = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
        // 新契约 Courseware 已有 courseId 字段，直接赋值，无需编码进 wareId
        Courseware ware = new Courseware(wareId, courseId, fileName, uploadTime);
        DataStore.coursewareList.add(ware);
        return ware;
    }

    /**
     * 按课程编号查询其下课件。对应 GET /api/courses/{id}/coursewares
     *
     * <p>同时保留 listByCourse 作为别名，方便旧调用方使用。</p>
     */
    // @UseCase:UC006 查看课程课件列表
    public List<Courseware> listCoursewares(String courseId) {
        if (courseId == null || courseId.trim().isEmpty()) {
            throw new IllegalArgumentException("课程编号不能为空");
        }
        List<Courseware> result = new ArrayList<>();
        for (Courseware ware : DataStore.coursewareList) {
            if (courseId.equals(ware.getCourseId())) {
                result.add(ware);
            }
        }
        return result;
    }

    /** listByCourse 别名，等价于 listCoursewares。 */
    public List<Courseware> listByCourse(String courseId) {
        return listCoursewares(courseId);
    }

    /**
     * 组装课件编号：courseId + "::" + fileName（唯一标识并携带课程信息）。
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
