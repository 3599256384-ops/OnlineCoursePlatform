package com.course.service.observer;

import com.course.model.SelectRecord;
import com.course.model.Student;
import com.course.model.User;
import com.course.repository.DataStore;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 具体观察者：把课程事件转换成“站内通知”。
 *
 * <p>通知规则：</p>
 * <ul>
 *   <li>COURSE_PUBLISHED：通知全部学生“新课程上线”；</li>
 *   <li>COURSEWARE_UPLOADED：只通知已选修该课程的学生“课件更新”。</li>
 * </ul>
 *
 * <p>学生范围通过 DataStore.selectRecordList 查询，通知内容保存在本观察者内存中，
 * 由 Web 接口按 userId 过滤返回。</p>
 *
 * <p>注释标记：@Pattern:Observer</p>
 */
public class StudentNotificationObserver implements CourseObserver {

    private final List<CourseNotification> notifications = new ArrayList<>();

    @Override
    public void onCourseEvent(CourseEvent event) {
        if (event == null) {
            return;
        }
        if (CourseEvent.COURSE_PUBLISHED.equals(event.getType())) {
            notifyAllStudents(event);
        } else if (CourseEvent.COURSEWARE_UPLOADED.equals(event.getType())) {
            notifyEnrolledStudents(event);
        }
    }

    /** 新课程上线：所有学生都收到一条通知。 */
    private void notifyAllStudents(CourseEvent event) {
        for (User user : DataStore.userList) {
            if (user instanceof Student) {
                addNotification(user.getUserId(), event, "新课程上线",
                        "教师 " + event.getOperator() + " 发布了课程《"
                                + event.getCourseName() + "》，欢迎选课。");
            }
        }
    }

    /** 课件更新：只通知已选该课程的学生，避免无关打扰。 */
    private void notifyEnrolledStudents(CourseEvent event) {
        Set<String> studentIds = new LinkedHashSet<>();
        for (SelectRecord record : DataStore.selectRecordList) {
            if (event.getCourseId().equals(record.getCourseId())) {
                studentIds.add(record.getUserId());
            }
        }
        for (String userId : studentIds) {
            User user = findUser(userId);
            if (user instanceof Student) {
                addNotification(userId, event, "课件更新提醒",
                        "你选修的课程《" + event.getCourseName() + "》上传了新课件："
                                + event.getMessage());
            }
        }
    }

    /** 查询某用户的全部通知（按产生顺序）。 */
    public List<CourseNotification> listByUser(String userId) {
        List<CourseNotification> result = new ArrayList<>();
        for (CourseNotification notification : notifications) {
            if (notification.getUserId().equals(userId)) {
                result.add(notification);
            }
        }
        return result;
    }

    /** 通知总数，测试用。 */
    public int size() {
        return notifications.size();
    }

    /** 清空通知（测试隔离 / 重新演示）。 */
    public void clear() {
        notifications.clear();
    }

    private void addNotification(String userId, CourseEvent event, String title, String content) {
        notifications.add(new CourseNotification(
                userId, event.getType(), event.getCourseId(), title, content, event.getCreateTime()));
    }

    private User findUser(String userId) {
        for (User user : DataStore.userList) {
            if (user.getUserId().equals(userId)) {
                return user;
            }
        }
        return null;
    }
}
