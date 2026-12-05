# 组员5（后端开发 B）交付说明

> 分支：`feature/member5-user-learning`  
> 基线：`main @ 666d5ec`（组员4课程内容管理子系统已合并）  
> 分工：开发学习测评子系统，协同完成用户权限互动子系统；实现策略、观察者、外观三种设计模式；保证项目可编译运行；补充 `@Pattern` / `@UseCase` 注释标记。

---

## 1. 完成内容一览

| 模块 | 主要类 | 说明 |
|---|---|---|
| 用户权限互动 | `service/auth/AuthService`、`LoginResult`、`AuthException`、`PermissionDeniedException` | 登录认证、token 会话、登出、学生/教师角色校验；401/403 异常区分 |
| 学习测评（进度） | `service/learning/LearningService`、`LearningProgress`、`LearningProgressContext` | 学习进度查询、记录课件完成、我的课程；作业/测验只保留扩展入口 |
| 策略模式 | `ProgressStrategy`、`CoursewareProgressStrategy`、`TimeProgressStrategy`、`ProgressStrategyFactory` | 进度算法可插拔：按课件完成度 / 按选课天数 |
| 观察者模式 | `CourseEventPublisher`、`CourseObserver`、`StudentNotificationObserver`、`CourseEvent`、`CourseNotification` | 发布课程/上传课件后，按规则给学生生成站内通知 |
| 外观模式 | `service/facade/CoursePlatformFacade`、`CourseDetail` | Web/控制台统一入口，串联登录→鉴权→业务→事件 |
| Web 集成 | `web/ApiRouter`、改造 `web/WebServer`、扩展 `util/JsonUtil` | 把骨架壳的 501 占位补成可联调 REST 接口；无第三方依赖 |
| 演示数据 | `service/DemoDataInitializer` | 启动即有账号、课程、课件、选课、50% 进度，方便答辩演示 |
| 测试 | `test/.../UserLearningModuleTest` | 54 项断言全部通过；组员4原有 19 项测试回归通过 |

---

## 2. 新增/修改文件

```text
src/com/course/
├── controller/
│   └── ConsoleDemo.java                     # 新增：控制台演示（报告截图用）
├── service/
│   ├── auth/
│   │   ├── AuthService.java                 # 新增
│   │   ├── AuthException.java               # 新增
│   │   ├── PermissionDeniedException.java   # 新增
│   │   └── LoginResult.java                 # 新增
│   ├── learning/
│   │   ├── LearningService.java             # 新增
│   │   ├── LearningProgress.java            # 新增
│   │   ├── LearningProgressContext.java     # 新增
│   │   ├── ProgressStrategy.java            # 新增（策略接口）
│   │   ├── CoursewareProgressStrategy.java  # 新增（具体策略）
│   │   ├── TimeProgressStrategy.java        # 新增（具体策略）
│   │   └── ProgressStrategyFactory.java     # 新增
│   ├── observer/
│   │   ├── CourseEvent.java                 # 新增
│   │   ├── CourseObserver.java              # 新增
│   │   ├── CourseEventPublisher.java        # 新增
│   │   ├── StudentNotificationObserver.java # 新增
│   │   └── CourseNotification.java          # 新增
│   ├── facade/
│   │   ├── CoursePlatformFacade.java        # 新增（外观）
│   │   └── CourseDetail.java                # 新增
│   └── DemoDataInitializer.java             # 新增
├── repository/
│   └── ProgressStore.java                   # 新增：学习进度内存存储
├── util/
│   └── JsonUtil.java                        # 修改：新增扁平 JSON 解析
└── web/
    ├── ApiRouter.java                       # 新增：REST 路由
    └── WebServer.java                       # 修改：委托路由 + 演示数据初始化
test/com/course/service/
└── UserLearningModuleTest.java              # 新增
docs/组员5/
├── 后端B说明.md                             # 本文件
├── ai-log.md                                # 智能体使用记录
├── 报告补充.md                              # 报告 5.2/5.3/5.4、6.3、6.4、心得素材
├── 组员5报告补充材料.docx                    # 上述报告素材的 Word 版，便于直接粘贴
├── 面向对象报告书-组员5图版.docx             # 原报告副本：5.2~5.4 已插入 UML 图
└── uml/
    ├── strategy.puml
    ├── observer.puml
    ├── facade.puml
    ├── subsystem.puml
    ├── strategy.png                         # 策略模式 UML 渲染图
    ├── observer.png                         # 观察者模式 UML 渲染图
    └── facade.png                           # 外观模式 UML 渲染图
```

> 未改动 `com.course.model` 下任何实体类的属性、构造方法和 get/set，符合群公告约束。
> 未改动组员4的 `CourseService`、`CoursewareService`，避免合并冲突；新增能力全部通过外观类组合。
> 共享文档 `frontend/API_CONTRACT.md` 补充了第 4 节“学习进度/通知接口”，原 1~3 节字段未改。

---

## 3. 三个设计模式的落点

| 模式 | 类型 | 角色 | 本系统场景 | 解决的问题 |
|---|---|---|---|---|
| 策略模式 | 行为型 | `ProgressStrategy`（抽象策略）、`CoursewareProgressStrategy` / `TimeProgressStrategy`（具体策略）、`LearningService`（Context） | 学习进度可按“课件完成度”或“选课天数”计算，运行时切换 | 避免在 Context 中堆 `if-else`；新增算法不改 Context，符合 OCP |
| 观察者模式 | 行为型 | `CourseEventPublisher`（Subject）、`CourseObserver`（Observer）、`StudentNotificationObserver`（ConcreteObserver）、`CourseEvent`（事件） | 教师发布课程/上传课件后，学生收到站内通知 | 发布方不依赖具体通知方式；新增通知渠道不改业务代码 |
| 外观模式 | 结构型 | `CoursePlatformFacade`（Facade）、Auth/Course/Courseware/Learning/Observer（子系统） | Web 和控制台通过一个门面完成登录、鉴权、选课、进度、通知 | 降低调用方与多个子系统的耦合，权限校验集中在一处 |

工厂方法模式由组员4在 `service/factory` 实现，本次直接复用其 `UserFactoryProvider` 生成演示用户，未重复造一个工厂。

---

## 4. 权限矩阵

| 操作 | 未登录 | 学生 | 教师 |
|---|---|---|---|
| 浏览课程 / 课程详情 / 课件列表 | ✅ | ✅ | ✅ |
| 登录 / 登出 | ✅ | ✅ | ✅ |
| 选课（`POST /courses/{id}/select`） | ❌ 401 | ✅ | ❌ 403 |
| 查看学习进度 / 我的课程 | ❌ 401 | ✅ | ❌ 403 |
| 记录课件学习 | ❌ 401 | ✅ | ❌ 403 |
| 发布课程 | ❌ 401 | ❌ 403 | ✅ |
| 上传课件 | ❌ 401 | ❌ 403 | ✅ |
| 查看通知 | ❌ 401 | ✅（本人） | ✅（本人，通常为空） |

权限判断不靠前端传角色，而是由服务端根据 `User` 的真实子类型（`Student` / `Teacher`）判定，防止伪造角色。

---

## 5. REST 接口

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/auth/login` | 公开 | body `{username,password}`，返回 `{token,user}` |
| POST | `/api/auth/logout` | 登录 | 使 token 失效 |
| GET | `/api/courses` | 公开 | 课程数组 |
| POST | `/api/courses` | 教师 | 发布课程，body `{courseId,courseName,maxNum,intro}` |
| GET | `/api/courses/{id}` | 公开 | `{course,coursewares,assignments}` |
| GET | `/api/courses/{id}/coursewares` | 公开 | 课件数组 |
| POST | `/api/courses/{id}/select` | 学生 | body `{userId}`，或带 token |
| POST | `/api/courses/{id}/coursewares` | 教师 | body `{fileName}` |
| GET | `/api/my-courses` | 学生 | 已选课程数组 |
| GET | `/api/progress?courseId=C001&strategy=COURSEWARE` | 学生 | 带 token，或加 `userId` |
| POST | `/api/progress/complete` | 学生 | body `{courseId,wareId}`，返回更新后的进度 |
| GET | `/api/notifications` | 登录 | 带 token，或加 `userId` |
| GET | `/api/health` | 公开 | 健康检查 |

错误码：401 未登录/登录失效；403 角色越权；400 参数或业务状态错误；404 路由不存在。

---

## 6. 运行方式

### 6.1 IDEA（推荐，和群公告一致）

1. IDEA 打开项目根目录 `OnlineCoursePlatform`，Project SDK 选 JDK 21。
2. 运行 `src/com/course/controller/MainController.java`。
3. 控制台出现“在线课程学习平台后端已启动”，监听 `8080`。
4. 演示账号：
   - 学生：`stu01 / 123456`（S001）
   - 学生：`stu02 / 123456`（S002）
   - 教师：`tea01 / 123456`（T001）
5. 想快速看业务输出，可运行 `src/com/course/controller/ConsoleDemo.java`（不替代 Web 入口）。

### 6.2 命令行编译 + 测试

在项目根目录（PowerShell）：

```powershell
$jdk = "D:\Study\IDEA\JDK21\bin"
$files = Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "$jdk\javac.exe" -encoding UTF-8 -d out $files

& "$jdk\java.exe" -cp out com.course.service.CourseModuleTest
& "$jdk\java.exe" -cp out com.course.service.UserLearningModuleTest
```

### 6.3 启动 Web

```powershell
& "$jdk\java.exe" -cp out com.course.controller.MainController
```

前端（组员3的 Vue 工程）：

```powershell
cd frontend
npm install
npm run dev
```

Vite 已把 `/api` 代理到 `localhost:8080`；登录页当前还是组员3的演示逻辑，联调时把 `Login.vue` 的点击事件改为调用 `src/api/course.js` 的 `login()` 即可。

---

## 7. 测试结果

本次新增测试 `UserLearningModuleTest`，覆盖登录、登出、角色权限、两种进度策略、未选课、课件完成幂等、观察者通知范围、课程详情、我的课程、按 userId 选课、未知策略、观察者订阅次数等。

| 测试类 | 结果 |
|---|---|
| `CourseModuleTest`（组员4，回归） | 19 / 19 通过 |
| `UserLearningModuleTest`（组员5） | 54 / 54 通过 |

实际运行输出见 `docs/组员5/ai-log.md` 的“人工校验记录”。

---

## 8. 协作与合并注意事项

1. **没有改 model 包**：如果后续有人给 `Course` / `Courseware` 加字段，只需在 `ApiRouter` 的序列化方法补字段，不影响本模块。
2. **没有改 `DataStore`**：学习进度放在新增的 `ProgressStore`，避免和组长/组员4同时改同一个仓储文件。
3. **共享文件只有 `WebServer.java` 和 `JsonUtil.java`**：
   - `WebServer` 只保留“启动 + 委托 `ApiRouter` + 统一响应头”；
   - `JsonUtil` 只新增 `parseFlatObject`，原 `escape` / `str` 未动。
   如果合并时冲突，保留两边内容即可。
4. **建议 PR 标题**：`feat: 组员5用户权限/学习测评子系统（策略/观察者/外观）`
5. **建议 commit 拆分**：
   - `feat: 用户权限互动子系统（登录/会话/角色校验）@UseCase:UC001`
   - `feat: 学习进度与策略模式 @Pattern:Strategy @UseCase:UC007`
   - `feat: 课程事件观察者与站内通知 @Pattern:Observer`
   - `feat: 课程平台统一门面与 REST 接口 @Pattern:Facade`
   - `test: 组员5模块单元测试（54项通过）`
   - `docs: 组员5交付说明、AI记录、报告素材与UML源文件`

---

## 9. 交付材料对照（报告第八章清单）

| 序号 | 提交物 | 本分支对应内容 |
|---|---|---|
| 2 | 项目源代码 | `src/` 新增代码，可编译运行 |
| 3 | UML 源文件 | `docs/组员5/uml/*.puml`（策略/观察者/外观/子系统） |
| 4 | UML 渲染图 | `docs/组员5/uml/*.png` 已生成；`面向对象报告书-组员5图版.docx` 的 5.2~5.4 已插入图片和图注 |
| 5 | 智能体使用记录 | `docs/组员5/ai-log.md` |
| 6 | 测试报告 | `UserLearningModuleTest` 输出 + 本文件第 7 节，可交给组员6汇总 |
| 1 | 综合项目报告 | `docs/组员5/报告补充.md` 与 `组员5报告补充材料.docx` 提供 5.2/5.3/5.4、6.3、6.4、心得文字 |
