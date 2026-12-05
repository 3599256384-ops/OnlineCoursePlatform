package com.course.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * 后端 Web 入口（骨架壳）。
 * 基于 JDK 内置 HttpServer，不引 Spring 等外部框架；端口、编码、CORS 约定在此固定。
 *
 * 当前所有 /api/** 接口返回 501 占位；具体业务由后端组员按
 * frontend/API_CONTRACT.md 在对应路由填充，组长只保证通道和约定就位。
 */
public class WebServer {

    /** 后端端口，与前端 vite 代理配置一致 */
    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        new WebServer().start();
    }

    /**
     * 启动 HTTP 服务并阻塞运行
     */
    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        // 所有 /api/ 开头的请求统一交给 handle
        server.createContext("/api/", this::handle);
        server.setExecutor(null);
        server.start();
        System.out.println("后端 Web 骨架已启动：http://localhost:" + PORT);
        System.out.println("已预留接口（待后端组员实现）：");
        System.out.println("  POST /api/auth/login");
        System.out.println("  GET  /api/courses");
        System.out.println("  GET  /api/courses/{id}");
        System.out.println("  GET  /api/courses/{id}/coursewares");
        System.out.println("  POST /api/courses/{id}/select");
    }

    /**
     * 统一入口：预检请求放行；其余业务接口骨架阶段返回 501 占位
     */
    private void handle(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            sendJson(exchange, 204, "");
            return;
        }
        sendJson(exchange, 501,
                "{\"message\":\"接口待后端组员实现：" + exchange.getRequestURI().getPath() + "\"}");
    }

    /**
     * 统一返回 JSON：补 CORS 头、设置 UTF-8 编码
     */
    private void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        // 无响应体时长度传 -1
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
