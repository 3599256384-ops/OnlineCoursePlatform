# 组员5 智能体使用记录（AI Log）

> 记录人：组员5（后端开发 B）  
> 项目：在线课程学习平台 OnlineCoursePlatform  
> 时间：2026-12-05  
> 对应课程要求：记录智能体工具选择与注册步骤、关键 Prompt、使用技巧、关键输出、人工修改内容和修改理由。

---

## 0. 记录说明

本记录按真实开发顺序整理，保留“让 AI 做了什么、AI 给出什么、我改了什么、为什么改”的对应关系。课程要求“AI 生成、人工审核修改”，因此本模块的每个类都经过以下检查后才提交：

1. 对照群公告约束（不改 `com.course.model`、业务写在 `com.course.service`、入口 `MainController`、`DataStore` 内存存储、`@Pattern` / `@UseCase` 标记）；
2. 对照 `frontend/API_CONTRACT.md` 的字段和路径；
3. 阅读组员4已经写好的 `CourseService` / `CoursewareService` / `factory`，复用而不是重写；
4. `javac` 全量编译 + 单元测试 + 启动服务用 HTTP 实测；
5. 检查 `git diff`，确认没有误改实体类和他人业务代码。

> 说明：AI 输出只作为初稿。下文“人工修改”均为实际发生的调整，不是事后补写。

---

## 1. 工具选择与注册

### 1.1 选择的工具

| 工具 | 用途 | 选择理由 |
|---|---|---|
| DeepSeek（网页对话） | 需求梳理、类设计、代码初稿、测试用例、文档润色 | 中文理解好、能读长上下文、免费；适合课程项目 |
| DeepSeek 编码智能体（DSH） | 直接读取本地仓库、按分支改代码、跑编译和测试 | 能结合本地实际代码，不是凭空生成；可自动执行验证 |
| IntelliJ IDEA | 打开项目、配 JDK、运行 `MainController`、PlantUML 预览 | 群公告指定用 IDEA 开发 |
| Git（命令行 / IDEA 内置） | 建分支、提交、推送、发 PR | 组长要求每人 `feature/*` 分支开发 |
| JDK 21 + PowerShell | 编译、运行测试、curl 联调 | 项目 README 指定 Java 21 |
| PlantUML 源文件 + Pillow 离线渲染 | 画策略/观察者/外观结构图 | 报告 5.2~5.4 需要 UML 结构图；本机没有 PlantUML/Graphviz，先用 `.puml` 定结构，再用 Pillow 按同一结构渲染 PNG |

### 1.2 注册与登录步骤

实际使用已有 DeepSeek 账号，未重复注册；完整流程如下（便于报告截图说明）：

1. 浏览器打开 DeepSeek 官网，点击“登录/注册”；
2. 使用手机号或邮箱注册，填写验证码并设置密码；
3. 登录后新建对话，选择“通用对话/编程”场景；
4. 如需在 IDEA 内使用，可在 IDEA 的 `Settings → Plugins` 搜索 DeepSeek 插件安装，按插件提示填入 API Key（本次主要用网页版 + DSH 编码智能体，IDEA 负责运行项目，未使用付费 API）；
5. 在对话中先贴项目约束和已有代码，再提需求，避免 AI 凭空设计。

### 1.3 使用原则

- **先给约束，再给任务**：先说明“Java 21、控制台/Web 骨架、不能改 model、业务在 service、DataStore 内存存储、4 个模式”等边界；
- **先读代码，再生成**：把 `CourseService`、`CoursewareService`、`DataStore`、`API_CONTRACT.md` 的关键内容给 AI，要求沿用已有命名；
- **小步生成**：一次只做一个子系统/一个模式，生成后立刻编译，不一次性堆几千行；
- **人工把关**：AI 给的类名、异常类型、HTTP 状态码、通知范围都要按项目实际改；
- **留痕**：保留关键 Prompt、AI 输出要点、修改理由，整理成本文件。

---

## 2. 关键 Prompt 记录

### Prompt 1：读报告和仓库，确认组员5分工

**目的**：避免做错模块，先确认报告里的分工和现有代码进度。

**Prompt 摘要**：

> 我们面向对象课程需要完成小组作业。报告书在 `D:\...\面向对象报告书.docx`，我的分工是组员5后端开发B，采用 IDEA。工作区是从组长 GitHub fork 后克隆的。请先读报告、README、API 契约和现有 service/model，确认我负责什么；先在我的本地项目创建分支再做，水平不需要特别高，正常就行。

**AI 关键输出**：

- 组员5职责：学习测评子系统 + 协同用户权限互动子系统；策略/观察者/外观三种模式；保证编译运行；补注释标记；
- 报告对应章节：5.2 策略、5.3 观察者、5.4 外观、6.3 用户权限互动/学习测评、6.4 代码片段、成员心得；
- 现有代码：组员4已完成 `CourseService`、`CoursewareService`、工厂方法、19 项测试；`WebServer` 仍是 501 占位；`model` 不能改；`DataStore` 只有 4 个静态 List；
- 建议分支：`feature/member5-user-learning`。

**人工确认/修改**：

- 对照报告表 1（业务分工表）再次确认：组员5确实是“开发学习测评子系统，协同完成用户权限互动子系统；实现策略、观察者、外观三种设计模式；保证整个项目可以正常编译运行；补充代码注释标记”；
- 确认报告 6.3 标题是“用户权限互动、学习测评子系统实现（组员5）”，不是只做学习测评；
- 接受分支名，先 `git checkout -b feature/member5-user-learning` 再改代码。

---

### Prompt 2：设计用户权限互动子系统

**目的**：实现登录、会话、角色权限，并和现有 `User` / `Student` / `Teacher` 对齐。

**Prompt 摘要**：

> 在不改 `com.course.model` 的前提下，为在线课程平台设计用户权限互动子系统：登录（用户名/密码）、token 会话、登出、学生/教师角色校验；异常要能区分“未登录”和“越权”；业务放在 `com.course.service`，Web 层只做路由。

**AI 关键输出**：

- `AuthService`：`login` / `logout` / `requireUser` / `requireStudent` / `requireTeacher` / `roleOf`；
- `LoginResult`：token + user + role；
- `AuthException`（401）与 `PermissionDeniedException`（403）分开；
- 登录失败统一提示“用户名或密码错误”，不暴露账号是否存在。

**人工修改/理由**：

- AI 初稿把 token 写成固定 `"mock-token"`，改为 `mock-token-用户ID-序号`，便于演示“同一用户多次登录”和“登出失效”；
- 增加 `clearSessions()` / `onlineCount()`，用于测试隔离和演示观察登录态；
- 登录账号字段按契约用 `username`，内部仍匹配 `User.userName`；没有改实体字段；
- 角色判断用 `instanceof Student/Teacher`，不新增 role 字段，符合“不改 model”的约束。

---

### Prompt 3：用策略模式实现学习进度

**目的**：学习测评子系统当前版本先落地“学习进度”，并用策略模式体现“算法可切换”。

**Prompt 摘要**：

> 学习进度要支持两种算法：按已完成课件数/总课件数，和按选课天数估算；用策略模式，Context 是 LearningService；不要把 if-else 写进 Context；进度存内存，不要改 DataStore 已有结构。

**AI 关键输出**：

- `ProgressStrategy`、`CoursewareProgressStrategy`、`TimeProgressStrategy`、`ProgressStrategyFactory`；
- `LearningService` 作为 Context，`getProgress` 根据策略名取算法；
- `LearningProgress` 返回 percent/status/completed/total/enrolledDays；
- 建议在 `DataStore` 加 `Map` 存完成记录。

**人工修改/理由**：

- **没有在 `DataStore` 加 Map**：DataStore 是组长和组员4也在用的共享文件，直接加字段容易冲突；改为新增 `repository/ProgressStore`，只属于学习测评子系统，后续换数据库也只改它；
- 增加“未选课返回 0 / `NOT_SELECTED`”的校验，避免没选课却有进度；
- 增加“课件必须属于该课程”的校验，防止传别的课程的 wareId；
- 对百分比做 `Math.max(0, Math.min(100, ...))` 边界处理；
- `TimeProgressStrategy` 固定“每天 10%”只是演示口径，报告中明确说明“正式成绩以课件完成度为准”，避免被质疑业务合理性。

---

### Prompt 4：用观察者模式实现课程通知

**目的**：教师发布课程/上传课件后通知学生，体现发布方与通知方解耦。

**Prompt 摘要**：

> 用观察者模式实现课程事件通知：CourseEventPublisher 作为 Subject，CourseObserver 作为 Observer，StudentNotificationObserver 作为具体观察者；教师上传课件通知已选该课的学生，发布新课程通知所有学生；通知先存内存，提供按 userId 查询。

**AI 关键输出**：

- `CourseEvent`（事件类型、课程、操作人、时间）；
- `CourseEventPublisher`（subscribe/unsubscribe/publish，单例事件总线）；
- `StudentNotificationObserver`（按选课记录找学生，生成 `CourseNotification`）；
- 建议在 `CourseService` / `CoursewareService` 内部直接 `publish`。

**人工修改/理由**：

- **没有改组员4的 `CourseService` / `CoursewareService`**：直接在里面加 `publish` 会制造合并冲突；改为在 `CoursePlatformFacade` 调用业务成功后发布事件，Web 和控制台都走门面，实际运行链路仍然触发观察者；
- 通知范围按业务区分：上传课件只通知已选该课学生，发布新课程通知所有学生；AI 初稿两种都通知所有人，改为按场景区分，减少无关打扰；
- 发布时对观察者列表做快照，并对单个观察者异常 `try/catch`，避免一个通知渠道故障影响主业务；
- `CourseEventPublisher` 单例只保留一条事件总线；门面构造时只订阅一次，测试里加了 `observerCount()==1` 的断言防止重复通知。

---

### Prompt 5：用外观模式统一入口并接 REST

**目的**：把服务层能力接到 `WebServer`，让项目真的可运行、可联调；同时保持 Web 层无业务逻辑。

**Prompt 摘要**：

> 用外观模式写 `CoursePlatformFacade`，统一登录、课程、选课、课件、进度、通知；在 `WebServer` 里补 `/api/**` 路由，按 `API_CONTRACT.md` 返回 JSON；不要引 Spring/Jackson，不改变现有 model；启动时要有演示数据。

**AI 关键输出**：

- `CoursePlatformFacade` + `CourseDetail`；
- `ApiRouter` 负责路径解析、JSON 序列化、401/403/400 映射；
- `JsonUtil.parseFlatObject` 解析一层请求体；
- `DemoDataInitializer` 启动造账号、课程、课件、选课、50% 进度；
- `WebServer` 改为委托 `ApiRouter`。

**人工修改/理由**：

- 契约里前端选课只传 `userId`，没有 token；增加 `selectCourseByUserId`，但仍校验该 userId 必须是学生，不能靠前端传角色绕过；
- 增加 `/api/progress`、`/api/progress/complete`、`/api/my-courses`、`/api/notifications`，把组员5的新能力暴露给前端；接口说明写在 `docs/组员5/后端B说明.md`；
- 增加 `GET /api/health` 便于启动自检；
- CORS 允许 `Authorization`、`X-Token`，token 支持 `Bearer` 前缀；
- 没有引第三方 JSON 库，手写最小解析器；只支持一层对象，够登录/选课/发布课程/上传课件用；
- `WebServer` 仍保留“启动 + 统一响应头”，业务判断全部在 service/facade，符合分层；
- 演示数据通过 `CourseService` / `CoursewareService` / 工厂写入，不直接 `new` 后塞 List，保证业务规则一致。

---

### Prompt 6：补测试并回归

**目的**：证明新模块可用，且没有破坏组员4的代码。

**Prompt 摘要**：

> 给组员5模块写纯 JDK 单元测试（不引 JUnit），覆盖登录、权限、策略、观察者、外观；每个用例前重置数据和会话；同时跑组员4的 `CourseModuleTest` 回归。

**AI 关键输出**：

- `UserLearningModuleTest`：54 项断言；
- 覆盖：登录成功/失败/登出、学生/教师越权、两种进度策略、未选课、课件完成幂等、观察者通知范围、课程详情、我的课程、按 userId 选课、未知策略、观察者只订阅一次；
- 测试输出 `[PASS]` / `[FAIL]`，失败时抛 `AssertionError`。

**人工修改/理由**：

- AI 初稿的 TIME 策略断言写死 `10%`，但选课天数跨天会变化；改为“≥10、≤100、是 10 的倍数”，避免时间相关 flaky；
- 增加 `FACADE.resetRuntimeState()`，每个用例前清会话和通知，否则观察者通知会串用例；
- 增加 `DemoDataInitializer.resetAll()`，清 DataStore + ProgressStore，保证测试独立；
- 组员4的 `CourseModuleTest` 一行没改，直接跑回归，19 项全部通过。

---

## 3. 关键输出与人工修改对照表

| AI 初稿/建议 | 人工修改 | 修改理由 |
|---|---|---|
| 在 `DataStore` 加 `Map` 存学习进度 | 新增 `ProgressStore` | 避免和组长/组员4同时改共享仓储文件；学习进度是组员5新增数据 |
| 在 `CourseService` / `CoursewareService` 内直接发布事件 | 在 `CoursePlatformFacade` 发布 | 不改组员4代码，减少合并冲突；门面是统一入口，实际运行会触发 |
| 观察者对所有课程事件都通知所有学生 | 上传课件→已选学生；发布课程→所有学生 | 业务上更合理，避免无关通知 |
| 登录失败区分“账号不存在/密码错误” | 统一为“用户名或密码错误” | 避免暴露账号是否存在，基本安全习惯 |
| token 固定为 `mock-token` | `mock-token-用户ID-序号` | 演示多次登录/登出失效更直观 |
| Web 层直接调多个 Service | 统一走 `CoursePlatformFacade` | 外观模式落点；权限校验集中，Web 层无业务 |
| 引入 Jackson 解析 JSON | 扩展 `JsonUtil.parseFlatObject` | 课程要求不引外部框架；请求体只有一层字段 |
| 直接 `new` 用户/课程塞进 List | 通过工厂/`CourseService` 写入 | 复用组员4的工厂与业务校验，演示数据也走统一入口 |
| 学习进度不校验选课 | 未选课返回 0/`NOT_SELECTED`；记录学习必须已选课 | 防止脏数据，符合业务 |
| 测试 TIME 策略写死 10% | 改为范围+10 的倍数 | 避免跨天运行失败 |

---

## 4. 人工校验记录

### 4.1 编译

在项目根目录执行（JDK 21）：

```powershell
$jdk = "D:\Study\IDEA\JDK21\bin"
$files = Get-ChildItem -Path src,test -Recurse -Filter *.java | ForEach-Object { $_.FullName }
& "$jdk\javac.exe" -encoding UTF-8 -d out $files
```

结果：`COMPILE OK: 41 files`（含原有代码与新增测试）。

### 4.2 单元测试

```powershell
& "$jdk\java.exe" -cp out com.course.service.CourseModuleTest
& "$jdk\java.exe" -cp out com.course.service.UserLearningModuleTest
```

结果：

```text
===== 测试结果：通过 19 / 失败 0 =====          （组员4回归）
===== 组员5测试结果：通过 54 / 失败 0 =====      （组员5新增）
```

### 4.3 HTTP 联调（启动 `MainController` 后）

| 请求 | 结果 |
|---|---|
| `GET /api/health` | `{"status":"ok"}` |
| `POST /api/auth/login`（stu01/123456） | 返回 token 和 `role=STUDENT` |
| `GET /api/courses` | 返回 C001/C002/C003 三门演示课程 |
| `GET /api/progress?courseId=C001`（带学生 token） | `percent=50`，`completed=1/2`，`status=LEARNING` |
| 同数据 `strategy=TIME` | `percent=10`，证明策略可切换 |
| `GET /api/courses/C001` | 返回课程 + 2 个课件 + 空 `assignments` |
| `POST /api/courses/C001/coursewares`（教师 token） | 上传成功，学生收到“课件更新提醒” |
| `POST /api/courses`（学生 token） | 403 `该操作仅限教师` |
| `POST /api/courses`（无 token） | 401 `未登录，请先登录` |
| 重复选同一门课 | 400 `重复选课：...` |
| `POST /api/progress/complete` | 返回更新后的进度 |

### 4.4 代码审查清单

- [x] 没有修改 `com.course.model` 任何实体类；
- [x] 业务逻辑在 `com.course.service`，Web 层只做路由/序列化；
- [x] `MainController` 仍是程序入口；
- [x] `DataStore` 原 4 个静态 List 未改；
- [x] 组员4的 `CourseService` / `CoursewareService` / 工厂 / 原测试未改；
- [x] `@Pattern` / `@UseCase` 注释标记齐全；
- [x] `git diff` 无 `out/`、`.idea/` 等构建产物；
- [x] 中文源码统一 UTF-8，`javac -encoding UTF-8` 通过。

---

## 5. 使用技巧总结

1. **先把“不能做什么”说清楚**：例如“不能改 model”“不要引第三方库”“不要动组员4的 service”，AI 就不会乱改共享代码。
2. **把已有代码贴给 AI**：只贴需求，AI 会重新发明一套命名；贴了 `CourseService`、`DataStore`、契约后，生成的代码能直接融入项目。
3. **按模式逐个生成**：先策略、再观察者、再外观，每步编译测试；一次生成太多，出错后很难定位。
4. **让 AI 解释“为什么”**：要求它说明模式角色、SOLID、不用该模式的弊端，报告 5.2~5.4 可以直接用这些分析，但必须自己核对是否贴合项目。
5. **测试要人工设计边界**：AI 容易只测“正常流程”，要补未登录、越权、未选课、重复选课、未知策略、观察者重复订阅等边界。
6. **时间相关断言不要写死**：例如 TIME 策略按天数变化，用范围断言，避免第二天跑失败。
7. **保留 Prompt 和修改记录**：课程明确要求 AI 使用留痕，开发过程中就记录，不要最后编。

---

## 6. 遇到的问题与反思

| 问题 | 现象 | 解决 |
|---|---|---|
| `git` 不在 PowerShell PATH | 直接 `git` 报“无法识别” | 使用完整路径 `D:\Study\Git\Git\cmd\git.exe`，或 IDEA 内置 Git |
| 报告是控制台架构，仓库已演进为 Web | 报告 4.2.3 写“单机控制台”，README 写 Web 8080 | 保留 `MainController` Web 入口，另加 `ConsoleDemo` 供报告截图；报告文字按“Web 骨架 + 控制台演示”说明 |
| `WebServer` 原来所有接口 501 | 前端无法联调 | 新增 `ApiRouter` 补齐当前契约接口；业务仍在 service |
| PowerShell 发中文 JSON 变 `?` | 上传课件文件名乱码 | 客户端改用 UTF-8 字节发送；服务端统一 `StandardCharsets.UTF_8` 读取，前端 `fetch` 默认 UTF-8 不受影响 |
| 观察者可能重复通知 | 门面单例多次构造会重复订阅 | 单例 + `subscribe` 去重 + 测试断言 `observerCount()==1` |
| 测试相互污染 | 通知/会话/进度串用例 | `DemoDataInitializer.resetAll()` + `FACADE.resetRuntimeState()` |
| 本机没有 PlantUML/Graphviz，外网下载被拦截 | `.puml` 无法直接渲染 PNG | 先用 `.puml` 固定结构，再用 Python Pillow 按相同类、关系、角色绘制 PNG；共 3 张，插入报告 5.2~5.4 |

**反思**：AI 对“写一个能跑的类”很强，但对“这个类应该放在哪个包、会不会和组员4冲突、报告里怎么解释”需要人判断。本次最大的收获是学会先读现有代码和契约，再让 AI 在边界内生成；AI 给的代码必须编译、测试、HTTP 实测后才算完成。
