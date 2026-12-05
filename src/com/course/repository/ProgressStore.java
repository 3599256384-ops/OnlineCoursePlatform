package com.course.repository;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 学习进度内存存储（学习测评子系统的持久化边界）。
 *
 * <p>课程、用户、选课记录仍统一放在 {@link DataStore}；学习进度属于组员5新增的
 * 子系统数据，单独放在本类，避免改动 DataStore 已有结构、减少与其他组员的合并冲突。
 * 后续接入数据库时，只需替换本类实现，LearningService 不用改。</p>
 *
 * <p>数据结构：Map&lt;"userId::courseId", Set&lt;wareId&gt;&gt;，
 * 记录“某学生在某课程下已完成哪些课件”。</p>
 */
public final class ProgressStore {

    private static final Map<String, Set<String>> COMPLETED_WARE_MAP = new HashMap<>();

    private ProgressStore() {
    }

    /**
     * 标记某学生已完成某课件；重复标记幂等。
     */
    public static synchronized void markCompleted(String userId, String courseId, String wareId) {
        COMPLETED_WARE_MAP
                .computeIfAbsent(key(userId, courseId), k -> new HashSet<>())
                .add(wareId);
    }

    /**
     * 查询某学生在某课程下已完成的课件编号集合（返回副本，防止外部直接改动存储）。
     */
    public static synchronized Set<String> getCompletedWareIds(String userId, String courseId) {
        Set<String> set = COMPLETED_WARE_MAP.get(key(userId, courseId));
        return set == null ? Collections.emptySet() : new HashSet<>(set);
    }

    /**
     * 已完成课件数量。
     */
    public static synchronized int completedCount(String userId, String courseId) {
        Set<String> set = COMPLETED_WARE_MAP.get(key(userId, courseId));
        return set == null ? 0 : set.size();
    }

    /** 存储是否为空（演示数据初始化时用）。 */
    public static synchronized boolean isEmpty() {
        return COMPLETED_WARE_MAP.isEmpty();
    }

    /** 清空全部学习进度（测试隔离 / 重新演示）。 */
    public static synchronized void clearAll() {
        COMPLETED_WARE_MAP.clear();
    }

    private static String key(String userId, String courseId) {
        return userId + "::" + courseId;
    }
}
