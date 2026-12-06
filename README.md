# 在线课程学习平台（OnlineCoursePlatform）

面向对象设计与分析课程实验项目。覆盖课程管理、视频/课件播放、作业提交、在线测试、学习进度追踪、师生互动等业务。

## 1. 当前技术栈状态

- 后端语言：Java 21（本机 JDK 路径 `D:\Study\IDEA\JDK21`）
- 后端现状：领域模型 + 课程/课件业务（组员4）+ 用户权限/学习进度/课程通知（组员5）已实现；`web/WebServer.java` 基于 JDK 内置 `com.sun.net.httpserver.HttpServer` 启动 8080 端口，`web/ApiRouter.java` 按契约暴露 REST 接口
- 后端方案：纯 Java 实现，不引入 Spring Boot 等外部框架；接口路径与字段以 `frontend/API_CONTRACT.md` 为准
- 前端工程：Vue 3 + Vite + Vue Router，位于 `frontend/`；开发阶段通过 Vite 代理把 `/api` 转发到后端 8080 端口
- 数据存储：`DataStore` 内存 List 模拟（用户/课程/选课/课件），`ProgressStore` 保存学习进度，暂不接数据库

> 注意：课程要求最终交付"可编译、可运行的 Web 应用，核心业务逻辑可演示"。当前后端已可直接启动并演示登录、课程浏览、选课、课件上传、学习进度、站内通知；前端部分页面仍保留组员3的演示数据，联调时按 `frontend/API_CONTRACT.md` 切换为真实接口即可。

## 2. 目录结构与职责

```
OnlineCoursePlatform/
├── src/com/course/        # 后端骨架
│   ├── controller/      # 控制层：程序入口 MainController
│   ├── model/           # 实体层：用户、学生、教师、课程、课件、选课记录等领域对象
│   ├── repository/      # 仓储层：内存数据存取（DataStore），后续可替换为数据库实现
│   ├── service/          # 业务层：课程服务、课件服务，承载核心业务逻辑与设计模式
│   ├── web/             # Web 层：HttpServer 启动壳与路由约定，业务由后端组员填充
│   └── util/            # 工具层：JSON 转义等通用辅助类
└── frontend/              # 前端工程（Vue3 + Vite）
    ├── src/api/          # 接口封装（request.js / course.js）
    ├── src/views/        # 页面：登录、课程列表、课程详情、教师管理、课件
    └── API_CONTRACT.md   # 前后端接口契约
```

分层原理：上层只依赖下层接口，`controller`/`web` 不直接操作 `DataStore`，业务规则全部收在 `service`，这样后面把内存存储换成数据库、把骨架壳补成完整接口时，实体和业务逻辑不用动。

## 3. 领域模型清单

### 已建实体
| 实体 | 说明 |
|---|---|
| User | 用户抽象父类，含账号、姓名、密码，定义 login/logout 抽象方法 |
| Student | 学生，继承 User，含选课、浏览课程行为 |
| Teacher | 教师，继承 User，含发布课程、上传课件行为 |
| Course | 课程，含编号、名称、授课教师、容量、剩余名额、简介 |
| Courseware | 课件，含编号、所属课程、文件名、上传时间 |
| SelectRecord | 选课记录，含记录编号、学生编号、课程编号、选课时间 |

### 待补实体（选题范围内尚未建类）
| 实体 | 对应业务 |
|---|---|
| Assignment | 作业：作业标题、截止时间、所属课程 |
| Submission | 作业提交：提交人、提交时间、批改状态/成绩 |
| Quiz | 在线测试：题目、分值、限时 |
| QuizRecord | 答题记录：得分、完成时间 |
| Progress | 学习进度：学生在某课程下的章节/视频完成度 |
| Message | 师生互动：发送人、接收人、内容、时间 |

## 4. 设计模式落点（课程要求至少 3 种）

| 模式 | 类型 | 在本系统中的落点 | 状态 |
|---|---|---|---|
| 工厂模式 | 创建型 | `service/factory`：按用户类型（学生/教师）创建对应 User 对象 | 组员4已实现 |
| 策略模式 | 行为型 | `service/learning`：学习进度按课件完成度 / 选课天数计算，可运行时切换 | 组员5已实现 |
| 观察者模式 | 行为型 | `service/observer`：课程发布/课件上传后通知学生，发布方与通知方解耦 | 组员5已实现 |
| 外观模式 | 结构型 | `service/facade/CoursePlatformFacade`：统一登录、选课、发布、上传、进度、通知入口 | 组员5已实现 |
| 单例模式 | 创建型 | `DataStore` / `FileUtil` / `CourseEventPublisher` 全局唯一实例 | 基础支撑 |

> 每个模式在答辩时都要能回答：不用它会有什么弊端、体现了哪条 OO 原则（单一职责/开闭/里氏替换/接口隔离/依赖倒置）。

## 5. 本地运行

### 后端服务
1. IDEA 打开本文件夹，Project SDK 选 JDK 21
2. 运行 `src/com/course/controller/MainController.java`，启动 8080 Web 服务（启动时自动写入演示数据）
3. 演示账号：学生 `stu01 / 123456`、`stu02 / 123456`；教师 `tea01 / 123456`
4. 可选：运行 `src/com/course/controller/ConsoleDemo.java` 查看登录、进度、通知的控制台演示

### 单元测试
```powershell
$jdk = "D:\Study\IDEA\JDK21\bin"
$files = Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "$jdk\javac.exe" -encoding UTF-8 -d out $files
& "$jdk\java.exe" -cp out com.course.service.CourseModuleTest
& "$jdk\java.exe" -cp out com.course.service.UserLearningModuleTest
```

### 前后端联调
1. 后端 `MainController` 启动并监听 8080 端口，按契约暴露 `/api/**`
2. 前端：进 `frontend/`，`npm install` 后 `npm run dev`，访问 http://localhost:5173
3. 前端 `/api` 请求由 Vite 代理到后端 8080，无需处理跨域
4. 组员5新增接口（学习进度/通知）说明见 `docs/组员5/后端B说明.md`

## 6. 协作规范

### 分支
- `main`：受保护主线，只接受合并请求（PR）
- 每人在自己的 `feature/<模块名>` 分支开发，完成后提 PR 合并回 main

### commit 信息格式
- `feat: 新功能`，例：`feat: 完成学生选课接口`
- `fix: 修复缺陷`
- `docs: 文档修改`
- `refactor: 重构`
- 禁止写"更新""改一下""111"这类无法追溯的信息

### AI 使用留痕
课程明确要求人工校验智能体生成内容，禁止一键生成直接提交。每人在自己模块下维护 `ai-log.md`，记录：AI 给了什么、自己改了哪里、为什么改。
