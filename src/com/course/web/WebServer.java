package com.course.web;

import com.course.service.DemoDataInitializer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * 后端 Web 入口。
 * 基于 JDK 内置 HttpServer，不引 Spring 等外部框架；端口、编码、CORS 约定在此固定。
 *
 * <p>启动时先初始化演示数据，再把所有 /api/** 请求交给 {@link ApiRouter}。
 * 业务规则在 service 层，本类只负责服务生命周期与统一响应头。</p>
 */
public class WebServer {

    /** 后端端口，与前端 vite 代理配置一致 */
    private static final int PORT = 8080;

    private final ApiRouter apiRouter = new ApiRouter();

    public static void main(String[] args) throws IOException {
        new WebServer().start();
    }

    /**
     * 启动 HTTP 服务并阻塞运行
     */
    public void start() throws IOException {
        // 骨架阶段内存库为空，先写入组员5的演示账号/课程/进度，保证启动即可演示
        DemoDataInitializer.ensureSeedData();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        // 所有 /api/ 开头的请求统一交给路由层
        server.createContext("/api/", apiRouter::handle);
        server.setExecutor(null);
        server.start();

        System.out.println("===== 在线课程学习平台后端已启动 =====");
        System.out.println("地址：http://localhost:" + PORT);
        System.out.println("演示账号：学生 stu01 / 123456，教师 tea01 / 123456");
        System.out.println("接口清单：");
        System.out.println("  POST /api/auth/login");
        System.out.println("  POST /api/auth/logout");
        System.out.println("  GET  /api/courses");
        System.out.println("  POST /api/courses                     （教师，需 token）");
        System.out.println("  GET  /api/courses/{id}");
        System.out.println("  GET  /api/courses/{id}/coursewares");
        System.out.println("  POST /api/courses/{id}/coursewares    （教师，需 token）");
        System.out.println("  POST /api/courses/{id}/select");
        System.out.println("  GET  /api/my-courses                  （学生，需 token）");
        System.out.println("  GET  /api/progress?courseId=C001");
        System.out.println("  POST /api/progress/complete           （学生，需 token）");
        System.out.println("  GET  /api/notifications");
    }

    /**
     * 统一返回 JSON：补 CORS 头、设置 UTF-8 编码。
     * 供 ApiRouter 复用，避免每个路由重复设置响应头。
     */
    static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        exchange.getResponseHeaders().set(
                "Access-Control-Allow-Headers", "Content-Type, Authorization, X-Token");
        // 无响应体时长度传 -1
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
