# 前后端接口契约（API Contract）

> 本文件由组长维护，是前后端协作的唯一字段约定。
> 前端调用接口、后端实现接口，字段名 / 路径 / 响应结构都以此为准，不得私自改名。
> 后端基于 JDK 内置 HttpServer 监听 **8080**；前端通过 Vite 代理把 `/api` 转发到 8080。

## 1. 通用约定

- 请求前缀：`/api`
- 请求 / 响应编码：`application/json; charset=utf-8`
- 后端开发地址：`http://localhost:8080`，前端开发地址由 Vite 提供（默认 5173）
- 鉴权：登录成功返回 `token`，受保护接口在请求头 `Authorization: Bearer <token>` 携带（演示接口也兼容 `userId` 参数）
- 错误响应结构：`{ "message": "错误说明" }`；选课等操作另带 `success: false`

## 2. 数据结构

### Course（课程）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| courseId | string | 课程编号（主键） |
| courseName | string | 课程名称 |
| teacherName | string | 授课教师姓名 |
| maxNum | number | 容量上限 |
| remainNum | number | 剩余名额 |
| intro | string | 课程简介 |

### Courseware（课件）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| wareId | string | 课件编号 |
| courseId | string | 所属课程编号 |
| fileName | string | 文件名（含扩展名） |
| uploadTime | string | 上传时间，格式 `yyyy-MM-dd HH:mm` |

### Assignment（作业，后续迭代实现）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| assignmentId | string | 作业编号 |
| courseId | string | 所属课程编号 |
| title | string | 作业标题 |
| deadline | string | 截止时间 |
| status | string | `UNSUBMITTED` / `SUBMITTED` / `GRADED` |

### User（用户，不回传密码）

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| userId | string | 用户编号 |
| username | string | 登录账号 |
| role | string | `STUDENT` / `TEACHER` |
| name | string | 显示姓名 |

## 3. 接口清单（首批接口，已实现）

### 3.1 登录

- `POST /api/auth/login`
- 请求体：

```json
{ "username": "stu01", "password": "123456" }
```

- 成功 `200`：

```json
{ "token": "mock-token", "user": { "userId": "S001", "username": "stu01", "role": "STUDENT", "name": "梁濠光" } }
```

- 失败 `401`：`{ "message": "用户名或密码错误" }`

### 3.2 课程列表

- `GET /api/courses`
- 成功 `200`：`Course[]`

### 3.3 课程详情

- `GET /api/courses/{courseId}`
- 成功 `200`：

```json
{ "course": { "Course" }, "coursewares": [ "Courseware" ], "assignments": [ "Assignment" ] }
```

### 3.4 课件列表

- `GET /api/courses/{courseId}/coursewares`
- 成功 `200`：`Courseware[]`

### 3.5 选课

- `POST /api/courses/{courseId}/select`
- 请求体：`{ "userId": "S001" }`
- 成功 `200`：`{ "success": true }`
- 失败 `400`：`{ "success": false, "message": "选课失败：名额不足、已选课或课程不存在" }`

## 4. 学习进度 / 通知接口（组员5已实现）

> 以下接口已在 `web/ApiRouter.java` 实现，业务在 `CoursePlatformFacade` / `LearningService`。
> 受保护接口的 token 放在请求头 `Authorization: Bearer <token>`（也兼容 `X-Token`）。
> 错误码：401 未登录/登录失效，403 角色越权，400 参数或业务状态错误。

### 4.1 查询学习进度

- `GET /api/progress?courseId=C001&strategy=COURSEWARE`
- 学生：带 token；演示也可加 `userId=S001` 代替 token
- `strategy`：`COURSEWARE`（默认，按课件完成度）/ `TIME`（按选课天数估算）
- 成功 `200`：

```json
{
  "userId": "S001",
  "courseId": "C001",
  "strategy": "COURSEWARE",
  "percent": 50,
  "completedCoursewares": 1,
  "totalCoursewares": 2,
  "enrolledDays": 1,
  "selected": true,
  "status": "LEARNING"
}
```

### 4.2 记录课件学习

- `POST /api/progress/complete`
- 需要学生 token
- 请求体：`{ "courseId": "C001", "wareId": "C001::第02章-类与对象.pdf" }`
- 成功 `200`：返回更新后的进度对象（结构同 4.1）
- 失败 `400`：未选课、课件不存在或不属于该课程

### 4.3 我的课程

- `GET /api/my-courses`
- 需要学生 token
- 成功 `200`：`Course[]`（只含已选课程）

### 4.4 站内通知

- `GET /api/notifications`
- 登录用户：带 token；演示也可加 `userId=S001`
- 成功 `200`：

```json
[
  {
    "userId": "S001",
    "type": "COURSEWARE_UPLOADED",
    "courseId": "C001",
    "title": "课件更新提醒",
    "content": "你选修的课程《Java 面向对象程序设计》上传了新课件：第03章-继承与多态.pdf",
    "createTime": "2026-12-05 19:00"
  }
]
```

### 4.5 教师发布课程 / 上传课件

- `POST /api/courses`，需要教师 token，body `{ "courseId": "C004", "courseName": "设计模式", "maxNum": 30, "intro": "..." }`
- `POST /api/courses/{courseId}/coursewares`，需要教师 token，body `{ "fileName": "第01章.pdf" }`
- 成功 `200`：分别返回 `Course` / `Courseware`
- 学生调用返回 `403`，未登录返回 `401`

## 5. 后续迭代接口（作业 / 测试 / 互动，待后续组员补充）

| 预留方向 | 约定路径 | 说明 |
| --- | --- | --- |
| 作业提交 | `GET /api/assignments?courseId=`、`POST /api/assignments/{id}/submit` | 作业列表与提交（当前课程详情返回空 `assignments`） |
| 在线测试 | `GET /api/quizzes?courseId=`、`POST /api/quizzes/{id}/submit` | 测验与答题记录 |
| 师生互动 | `GET /api/messages?courseId=`、`POST /api/messages` | 课程留言 / 问答 |

## 6. 前端对接说明

- 接口统一走 `src/api/request.js` 的 `request()` 封装，业务接口集中在 `src/api/course.js`。
- 页面只调用 `course.js` 导出的函数，不在组件里直接写 `fetch`。
- 后端接口未实现前，前端可在页面内先用本地 mock 数据演示；联调时切换到 `course.js` 即可。
