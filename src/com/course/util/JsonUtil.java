package com.course.util;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 JSON 工具：纯 Java 手拼/手解，不引第三方 JSON 库。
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

    /**
     * 解析扁平 JSON 对象（只处理一层 key/value，值支持字符串、数字、布尔、null）。
     *
     * <p>Web 骨架不引第三方库，登录、选课、发布课程这些请求体都只有一层字段，
     * 用这个最小解析器即可。嵌套对象/数组不支持，遇到时忽略。</p>
     *
     * @param json 请求体，允许为 null/空
     * @return 按出现顺序保存的字段 Map，永不返回 null
     */
    public static Map<String, String> parseFlatObject(String json) {
        Map<String, String> result = new LinkedHashMap<>();
        if (json == null || json.trim().isEmpty()) {
            return result;
        }

        int i = 0;
        int n = json.length();
        while (i < n) {
            int keyStart = json.indexOf('"', i);
            if (keyStart < 0) {
                break;
            }
            int keyEnd = findStringEnd(json, keyStart + 1);
            if (keyEnd < 0) {
                break;
            }
            String key = unescape(json.substring(keyStart + 1, keyEnd));

            int colon = json.indexOf(':', keyEnd + 1);
            if (colon < 0) {
                break;
            }

            int valueStart = skipWhitespace(json, colon + 1);
            if (valueStart >= n) {
                break;
            }

            String value;
            if (json.charAt(valueStart) == '"') {
                int valueEnd = findStringEnd(json, valueStart + 1);
                if (valueEnd < 0) {
                    break;
                }
                value = unescape(json.substring(valueStart + 1, valueEnd));
                i = valueEnd + 1;
            } else {
                int valueEnd = valueStart;
                while (valueEnd < n && json.charAt(valueEnd) != ',' && json.charAt(valueEnd) != '}') {
                    valueEnd++;
                }
                value = json.substring(valueStart, valueEnd).trim();
                i = valueEnd;
            }
            result.put(key, value);
        }
        return result;
    }

    /** 找字符串结束引号，跳过转义字符；找不到返回 -1。 */
    private static int findStringEnd(String s, int from) {
        boolean escaped = false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return i;
            }
        }
        return -1;
    }

    /** 还原常见 JSON 转义。 */
    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\' || i + 1 >= s.length()) {
                sb.append(c);
                continue;
            }
            char next = s.charAt(++i);
            switch (next) {
                case '"':
                    sb.append('"');
                    break;
                case '\\':
                    sb.append('\\');
                    break;
                case '/':
                    sb.append('/');
                    break;
                case 'n':
                    sb.append('\n');
                    break;
                case 'r':
                    sb.append('\r');
                    break;
                case 't':
                    sb.append('\t');
                    break;
                case 'b':
                    sb.append('\b');
                    break;
                case 'f':
                    sb.append('\f');
                    break;
                case 'u':
                    if (i + 4 < s.length()) {
                        String hex = s.substring(i + 1, i + 5);
                        try {
                            sb.append((char) Integer.parseInt(hex, 16));
                            i += 4;
                        } catch (NumberFormatException e) {
                            sb.append("\\u");
                        }
                    } else {
                        sb.append("\\u");
                    }
                    break;
                default:
                    sb.append(next);
            }
        }
        return sb.toString();
    }

    private static int skipWhitespace(String s, int from) {
        int i = from;
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) {
            i++;
        }
        return i;
    }
}
