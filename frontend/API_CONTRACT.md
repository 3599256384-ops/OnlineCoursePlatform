# 前后端接口契约（API Contract）

> 本文件由组长维护，是前后端协作的唯一字段约定。
> 前端调用接口、后端实现接口，字段名 / 路径 / 响应结构都以此为准，不得私自改名。
> 后端基于 JDK 内置 HttpServer 监听 **8080**；前端通过 Vite 代理把 `/api` 转发到 8080。

## 1. 通用约定

- 请求前缀：`/api`
- 请求 / 响应编码：`application/json; charset=utf-8`
- 后端开发地址：`http://localhost:8080`，前端开发地址由 Vite 提供（默认 5173）
- 鉴权：当前阶段返回 `token`（演示用固定值），后续接入登录态校验时再统一在请求头携带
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

## 3. 接口清单（首批已在后端骨架预留路由）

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

## 4. 后续迭代接口（作业 / 测试 / 进度 / 互动，待后端组员补充后回填本文件）

| 预留方向 | 约定路径 | 说明 |
| --- | --- | --- |
| 作业提交 | `GET /api/assignments?courseId=`、`POST /api/assignments/{id}/submit` | 作业列表与提交 |
| 在线测试 | `GET /api/quizzes?courseId=`、`POST /api/quizzes/{id}/submit` | 测验与答题记录 |
| 学习进度 | `GET /api/progress?courseId=` | 课程学习进度追踪 |
| 师生互动 | `GET /api/messages?courseId=`、`POST /api/messages` | 课程留言 / 问答 |

## 5. 前端对接说明

- 接口统一走 `src/api/request.js` 的 `request()` 封装，业务接口集中在 `src/api/course.js`。
- 页面只调用 `course.js` 导出的函数，不在组件里直接写 `fetch`。
- 后端接口未实现前，前端可在页面内先用本地 mock 数据演示；联调时切换到 `course.js` 即可。
