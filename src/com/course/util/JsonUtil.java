package com.course.util;

/**
 * 轻量 JSON 工具：纯 Java 手拼，不引第三方 JSON 库。
 * 数据量小，课程实验阶段够用；后续接 Jackson/Gson 时，Web 层替换序列化实现即可。
 */
public final class JsonUtil {

    private JsonUtil() {
    }

    /**
     * 转义 JSON 字符串内容：处理引号、反斜杠、换行和其他控制字符
     * @param s 原始字符串，允许为 null
     * @return 转义后的字符串内容（不含外层引号）
     */
    public static String escape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    /**
     * 包上 JSON 字符串外层引号
     */
    public static String str(String value) {
        return "\"" + escape(value) + "\"";
    }
}
