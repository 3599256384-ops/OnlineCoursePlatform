package com.course.web;

import com.course.model.Course;
import com.course.model.Courseware;
import com.course.model.SelectRecord;
import com.course.model.User;
import com.course.service.auth.AuthException;
import com.course.service.auth.AuthService;
import com.course.service.auth.LoginResult;
import com.course.service.auth.PermissionDeniedException;
import com.course.service.facade.CourseDetail;
import com.course.service.facade.CoursePlatformFacade;
import com.course.service.learning.LearningProgress;
import com.course.service.observer.CourseNotification;
import com.course.util.JsonUtil;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * REST 路由层：只负责 HTTP 解析、参数校验、调用 Facade、序列化 JSON。
 *
 * <p>业务规则不写在这里：登录/权限在 AuthService，课程业务在 CourseService，
 * 课件业务在 CoursewareService，学习进度在 LearningService，统一由
 * CoursePlatformFacade 编排。这样 Web 层可替换为 Spring Controller 而业务不变。</p>
 *
 * <p>统一异常映射：AuthException → 401，PermissionDeniedException → 403，
 * 参数/状态错误 → 400，其他 → 500。</p>
 */
public class ApiRouter {

    private final CoursePlatformFacade facade = CoursePlatformFacade.getInstance();

    /**
     * 处理所有 /api/** 请求。
     */
    public void handle(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            WebServer.sendJson(exchange, 204, "");
            return;
        }

        String method = exchange.getRequestMethod().toUpperCase();
        String path = exchange.getRequestURI().getPath();
        try {
            dispatch(method, path, exchange);
        } catch (PermissionDeniedException e) {
            WebServer.sendJson(exchange, 403, messageJson(e.getMessage()));
        } catch (AuthException e) {
            WebServer.sendJson(exchange, 401, messageJson(e.getMessage()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            WebServer.sendJson(exchange, 400, messageJson(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            WebServer.sendJson(exchange, 500, messageJson("服务器内部错误：" + e.getMessage()));
        }
    }

    private void dispatch(String method, String path, HttpExchange exchange) throws IOException {
        String[] seg = segments(path);
        if (seg.length == 0) {
            WebServer.sendJson(exchange, 200, "{\"name\":\"在线课程学习平台\",\"api\":\"v1\"}");
            return;
        }

        switch (seg[0]) {
            case "health":
                WebServer.sendJson(exchange, 200, "{\"status\":\"ok\"}");
                return;
            case "auth":
                handleAuth(method, seg, exchange);
                return;
            case "courses":
                handleCourses(method, seg, exchange);
                return;
            case "progress":
                handleProgress(method, seg, exchange);
                return;
            case "my-courses":
                handleMyCourses(method, exchange);
                return;
            case "notifications":
                handleNotifications(method, exchange);
                return;
            default:
                sendNotFound(exchange);
        }
    }

    // ==================== 认证 ====================

    private void handleAuth(String method, String[] seg, HttpExchange exchange) throws IOException {
        if (seg.length == 2 && "login".equals(seg[1]) && "POST".equals(method)) {
            Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
            String username = body.containsKey("username") ? body.get("username") : body.get("userName");
            LoginResult result = facade.login(username, body.get("password"));
            WebServer.sendJson(exchange, 200, loginJson(result));
            return;
        }
        if (seg.length == 2 && "logout".equals(seg[1]) && "POST".equals(method)) {
            facade.logout(token(exchange));
            WebServer.sendJson(exchange, 200, "{\"success\":true}");
            return;
        }
        sendNotFound(exchange);
    }

    // ==================== 课程 / 课件 / 选课 ====================

    private void handleCourses(String method, String[] seg, HttpExchange exchange) throws IOException {
        // GET /api/courses
        if (seg.length == 1 && "GET".equals(method)) {
            WebServer.sendJson(exchange, 200, courseArray(facade.listCourses()));
            return;
        }
        // POST /api/courses —— 教师发布课程
        if (seg.length == 1 && "POST".equals(method)) {
            Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
            int maxNum = parseInt(body.get("maxNum"), 0, "maxNum");
            Course course = facade.publishCourse(token(exchange),
                    body.get("courseId"), body.get("courseName"), maxNum,
                    body.getOrDefault("intro", ""));
            WebServer.sendJson(exchange, 200, courseJson(course));
            return;
        }
        // GET /api/courses/{id}
        if (seg.length == 2 && "GET".equals(method)) {
            WebServer.sendJson(exchange, 200, detailJson(facade.getCourseDetail(seg[1])));
            return;
        }
        if (seg.length == 3) {
            String courseId = seg[1];
            // GET /api/courses/{id}/coursewares
            if ("coursewares".equals(seg[2]) && "GET".equals(method)) {
                WebServer.sendJson(exchange, 200, coursewareArray(facade.listCoursewares(courseId)));
                return;
            }
            // POST /api/courses/{id}/coursewares —— 教师上传课件
            if ("coursewares".equals(seg[2]) && "POST".equals(method)) {
                Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
                Courseware ware = facade.uploadCourseware(token(exchange), courseId, body.get("fileName"));
                WebServer.sendJson(exchange, 200, coursewareJson(ware));
                return;
            }
            // POST /api/courses/{id}/select —— 学生选课
            if ("select".equals(seg[2]) && "POST".equals(method)) {
                Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
                String authToken = token(exchange);
                SelectRecord record = (authToken != null && !authToken.isEmpty())
                        ? facade.selectCourse(authToken, courseId)
                        : facade.selectCourseByUserId(body.get("userId"), courseId);
                WebServer.sendJson(exchange, 200,
                        "{\"success\":true,\"recordId\":" + JsonUtil.str(record.getRecordId()) + "}");
                return;
            }
        }
        sendNotFound(exchange);
    }

    // ==================== 学习进度 ====================

    private void handleProgress(String method, String[] seg, HttpExchange exchange) throws IOException {
        // GET /api/progress?courseId=C001&strategy=COURSEWARE
        if (seg.length == 1 && "GET".equals(method)) {
            String courseId = queryParam(exchange, "courseId");
            String strategy = queryParam(exchange, "strategy");
            String authToken = token(exchange);
            String userId = queryParam(exchange, "userId");
            LearningProgress progress = (authToken != null && !authToken.isEmpty())
                    ? facade.getProgress(authToken, courseId, strategy)
                    : facade.getProgressByUserId(userId, courseId, strategy);
            WebServer.sendJson(exchange, 200, progressJson(progress));
            return;
        }
        // POST /api/progress/complete —— 标记课件已学习
        if (seg.length == 2 && "complete".equals(seg[1]) && "POST".equals(method)) {
            Map<String, String> body = JsonUtil.parseFlatObject(readBody(exchange));
            LearningProgress progress = facade.markCoursewareCompleted(
                    token(exchange), body.get("courseId"), body.get("wareId"));
            WebServer.sendJson(exchange, 200, progressJson(progress));
            return;
        }
        sendNotFound(exchange);
    }

    private void handleMyCourses(String method, HttpExchange exchange) throws IOException {
        if (!"GET".equals(method)) {
            sendNotFound(exchange);
            return;
        }
        // 门面内部会校验必须是学生
        WebServer.sendJson(exchange, 200, courseArray(facade.listMyCourses(token(exchange))));
    }

    private void handleNotifications(String method, HttpExchange exchange) throws IOException {
        if (!"GET".equals(method)) {
            sendNotFound(exchange);
            return;
        }
        String authToken = token(exchange);
        String userId = queryParam(exchange, "userId");
        List<CourseNotification> notifications = (authToken != null && !authToken.isEmpty())
                ? facade.notifications(authToken)
                : facade.notificationsByUserId(userId);
        WebServer.sendJson(exchange, 200, notificationArray(notifications));
    }

    // ==================== JSON 序列化 ====================

    private String loginJson(LoginResult result) {
        return "{\"token\":" + JsonUtil.str(result.getToken())
                + ",\"user\":" + userJson(result.getUser()) + "}";
    }

    private String userJson(User user) {
        return "{\"userId\":" + JsonUtil.str(user.getUserId())
                + ",\"username\":" + JsonUtil.str(user.getUserName())
                + ",\"role\":" + JsonUtil.str(AuthService.roleOf(user))
                + ",\"name\":" + JsonUtil.str(user.getUserName()) + "}";
    }

    private String courseJson(Course course) {
        return "{\"courseId\":" + JsonUtil.str(course.getCourseId())
                + ",\"courseName\":" + JsonUtil.str(course.getCourseName())
                + ",\"teacherName\":" + JsonUtil.str(course.getTeacherName())
                + ",\"maxNum\":" + course.getMaxNum()
                + ",\"remainNum\":" + course.getRemainNum()
                + ",\"intro\":" + JsonUtil.str(course.getIntro()) + "}";
    }

    private String courseArray(List<Course> courses) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < courses.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(courseJson(courses.get(i)));
        }
        return sb.append(']').toString();
    }

    private String coursewareJson(Courseware ware) {
        return "{\"wareId\":" + JsonUtil.str(ware.getWareId())
                + ",\"courseId\":" + JsonUtil.str(ware.getCourseId())
                + ",\"fileName\":" + JsonUtil.str(ware.getFileName())
                + ",\"uploadTime\":" + JsonUtil.str(ware.getUploadTime()) + "}";
    }

    private String coursewareArray(List<Courseware> coursewares) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < coursewares.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(coursewareJson(coursewares.get(i)));
        }
        return sb.append(']').toString();
    }

    private String detailJson(CourseDetail detail) {
        return "{\"course\":" + courseJson(detail.getCourse())
                + ",\"coursewares\":" + coursewareArray(detail.getCoursewares())
                // 学习测评子系统预留：当前版本作业列表为空
                + ",\"assignments\":[]}";
    }

    private String progressJson(LearningProgress progress) {
        return "{\"userId\":" + JsonUtil.str(progress.getUserId())
                + ",\"courseId\":" + JsonUtil.str(progress.getCourseId())
                + ",\"strategy\":" + JsonUtil.str(progress.getStrategy())
                + ",\"percent\":" + progress.getPercent()
                + ",\"completedCoursewares\":" + progress.getCompletedCoursewares()
                + ",\"totalCoursewares\":" + progress.getTotalCoursewares()
                + ",\"enrolledDays\":" + progress.getEnrolledDays()
                + ",\"selected\":" + progress.isSelected()
                + ",\"status\":" + JsonUtil.str(progress.getStatus()) + "}";
    }

    private String notificationArray(List<CourseNotification> notifications) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < notifications.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            CourseNotification n = notifications.get(i);
            sb.append("{\"userId\":").append(JsonUtil.str(n.getUserId()))
                    .append(",\"type\":").append(JsonUtil.str(n.getType()))
                    .append(",\"courseId\":").append(JsonUtil.str(n.getCourseId()))
                    .append(",\"title\":").append(JsonUtil.str(n.getTitle()))
                    .append(",\"content\":").append(JsonUtil.str(n.getContent()))
                    .append(",\"createTime\":").append(JsonUtil.str(n.getCreateTime()))
                    .append('}');
        }
        return sb.append(']').toString();
    }

    private String messageJson(String message) {
        return "{\"message\":" + JsonUtil.str(message) + "}";
    }

    // ==================== HTTP 辅助 ====================

    /** 取路径段：/api/courses/C001 → ["courses","C001"] */
    private String[] segments(String path) {
        String p = path;
        if (p.startsWith("/api")) {
            p = p.substring(4);
        }
        if (p.startsWith("/")) {
            p = p.substring(1);
        }
        if (p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        if (p.isEmpty()) {
            return new String[0];
        }
        return p.split("/");
    }

    /** 读取 token：支持 Authorization: Bearer xxx、Authorization: xxx、X-Token。 */
    private String token(HttpExchange exchange) {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization != null && !authorization.trim().isEmpty()) {
            String value = authorization.trim();
            if (value.regionMatches(true, 0, "Bearer ", 0, 7)) {
                return value.substring(7).trim();
            }
            return value;
        }
        String xToken = exchange.getRequestHeaders().getFirst("X-Token");
        return xToken == null ? null : xToken.trim();
    }

    private String queryParam(HttpExchange exchange, String name) {
        String raw = exchange.getRequestURI().getRawQuery();
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        for (String pair : raw.split("&")) {
            int eq = pair.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String key = URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8);
            if (name.equals(key)) {
                return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream in = exchange.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private int parseInt(String value, int defaultValue, String field) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(field + " 必须是整数：" + value);
        }
    }

    private void sendNotFound(HttpExchange exchange) throws IOException {
        WebServer.sendJson(exchange, 404, messageJson("接口不存在：" + exchange.getRequestURI().getPath()));
    }
}
