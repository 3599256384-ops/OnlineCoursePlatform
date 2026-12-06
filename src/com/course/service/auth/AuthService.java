package com.course.service.auth;

import com.course.model.Student;
import com.course.model.Teacher;
import com.course.model.User;
import com.course.repository.DataStore;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 用户权限互动子系统 —— 登录认证、会话管理与角色权限校验。
 *
 * <p>职责边界：</p>
 * <ul>
 *   <li>登录：用户名 + 密码校验，成功后生成演示用 token 并保存会话；</li>
 *   <li>会话：token → User 的映射，登出后立即失效；</li>
 *   <li>权限：按 User 的实际子类型（Student / Teacher）判断角色，
 *       在业务入口处拦截越权操作。</li>
 * </ul>
 *
 * <p>本类不直接操作课程、课件等业务 List，业务规则仍由 CourseService /
 * CoursewareService / LearningService 负责，符合单一职责原则。</p>
 *
 * <p>注释标记：@UseCase:UC001 用户登录</p>
 */
public class AuthService {

    /** token → 当前登录用户；Web 单线程演示环境足够，使用并发容器便于扩展 */
    private final Map<String, User> sessions = new ConcurrentHashMap<>();

    /** 演示用 token 自增序号，保证同一用户多次登录拿到不同 token */
    private final AtomicInteger tokenSeq = new AtomicInteger();

    /**
     * 用户登录。
     *
     * @param username 登录账号（对应 User.userName）
     * @param password 明文密码（课程演示，未接入加密）
     * @return 登录结果（token + 用户 + 角色）
     * @throws AuthException 用户名为空、密码为空、账号不存在或密码错误
     */
    // @UseCase:UC001 用户登录
    public LoginResult login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new AuthException("密码不能为空");
        }

        User user = findUserByUserName(username.trim());
        // 账号不存在与密码错误统一提示，避免暴露账号是否存在
        if (user == null || !user.login(password)) {
            throw new AuthException("用户名或密码错误");
        }

        String token = "mock-token-" + user.getUserId() + "-" + tokenSeq.incrementAndGet();
        sessions.put(token, user);
        return new LoginResult(token, user, roleOf(user));
    }

    /** 登出：移除会话，token 立即失效。 */
    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    /**
     * 根据 token 取当前用户；token 为空或已失效时抛 401。
     */
    public User requireUser(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new AuthException("未登录，请先登录");
        }
        User user = sessions.get(token.trim());
        if (user == null) {
            throw new AuthException("登录已失效，请重新登录");
        }
        return user;
    }

    /**
     * 要求当前登录用户是学生，否则抛 403。
     */
    public Student requireStudent(String token) {
        User user = requireUser(token);
        if (!(user instanceof Student)) {
            throw new PermissionDeniedException("该操作仅限学生");
        }
        return (Student) user;
    }

    /**
     * 要求当前登录用户是教师，否则抛 403。
     */
    public Teacher requireTeacher(String token) {
        User user = requireUser(token);
        if (!(user instanceof Teacher)) {
            throw new PermissionDeniedException("该操作仅限教师");
        }
        return (Teacher) user;
    }

    /**
     * 判断用户角色，取值与接口契约一致：STUDENT / TEACHER。
     */
    public static String roleOf(User user) {
        if (user instanceof Student) {
            return "STUDENT";
        }
        if (user instanceof Teacher) {
            return "TEACHER";
        }
        throw new IllegalArgumentException("未知用户类型：" + (user == null ? "null" : user.getClass().getName()));
    }

    /**
     * 清空全部会话。用于测试隔离和重新演示，不影响 DataStore 中的用户数据。
     */
    public void clearSessions() {
        sessions.clear();
    }

    /** 当前在线会话数量，便于测试/演示观察登录态。 */
    public int onlineCount() {
        return sessions.size();
    }

    /**
     * 按登录账号查找用户。账号不区分前后空格，但区分大小写，和演示数据保持一致。
     */
    private User findUserByUserName(String userName) {
        for (User user : DataStore.userList) {
            if (user.getUserName() != null && user.getUserName().equals(userName)) {
                return user;
            }
        }
        return null;
    }
}
