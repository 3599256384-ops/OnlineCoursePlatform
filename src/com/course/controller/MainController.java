package com.course.controller;

import com.course.web.WebServer;

/**
 * 程序入口。
 * 启动后在 8080 端口提供 Web 接口，供 Vue 前端联调；
 * 领域模型与业务逻辑见 model / service / repository 层。
 */
public class MainController {

    public static void main(String[] args) throws Exception {
        System.out.println("===== 在线课程学习平台 =====");
        System.out.println("正在启动后端 Web 服务（端口 8080）...");
        WebServer.main(args);
    }
}
