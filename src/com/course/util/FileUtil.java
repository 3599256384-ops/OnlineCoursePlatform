package com.course.util;

import java.util.Arrays;
import java.util.List;

/**
 * 文件工具类 —— 课件文件名校验等通用辅助。
 *
 * <p>采用饿汉式单例：全系统共用一份实例，避免重复初始化。
 * 注释标记：@Pattern:Singleton（单例，属工具类基础支撑，非本报告 4 大模式之一）</p>
 */
public class FileUtil {

    /** 允许的课件扩展名白名单 */
    private static final List<String> ALLOWED_EXT = Arrays.asList(
            "pdf", "ppt", "pptx", "doc", "docx", "txt", "md");

    private static final FileUtil INSTANCE = new FileUtil();

    private FileUtil() {
    }

    /** 获取全局唯一实例 */
    public static FileUtil getInstance() {
        return INSTANCE;
    }

    /**
     * 校验课件文件名是否合法：非空、含扩展名、扩展名在白名单内。
     */
    public boolean isValidCoursewareName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return false;
        }
        int dot = fileName.lastIndexOf('.');
        if (dot <= 0 || dot == fileName.length() - 1) {
            return false;
        }
        String ext = fileName.substring(dot + 1).toLowerCase();
        return ALLOWED_EXT.contains(ext);
    }
}
