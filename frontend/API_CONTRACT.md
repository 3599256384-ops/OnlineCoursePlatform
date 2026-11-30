# 前后端接口契约（API Contract）

> 本文件是前后端并行开发的共同约定：后端按此表实现 REST 接口，前端按此表调用。
> 字段名、路径、状态码取值前后端必须一致；任何一方要改字段，先在群里同步并更新本文件。

## 1. 通用约定

- 基础路径：`/api`（开发阶段由 Vite 代理到后端 `http://localhost:8080`）
- 请求/响应格式：`application/json; charset=utf-8`
- 成功状态码：`200`（查询/更新）、`201`（新建）
- 失败响应体：`{ "message": "错误原因" }`，HTTP 状态码 4xx/5xx
- 时间格式：`yyyy-MM-dd HH:mm`
- 分页（如后续需要）：请求参数 `page`、`size`；响应 `{ "list": [], "total": 0 }`

## 2. 接口清单

### 2.1 认证

| 方法 | 路径 | 说明 | 请求体 | 成功响应 |
|---|---|---|---|---|
| POST | `/api/auth/login` | 登录 | `{ "username": "stu01", "password": "123456" }` | `{ "token": "xxx", "user": { "userId": "S001", "username": "stu01", "role": "STUDENT", "name": "梁濠光" } }` |

### 2.2 课程

| 方法 | 路径 | 说明 | 请求体/参数 | 成功响应 |
|---|---|---|---|---|
| GET | `/api/courses` | 课程列表 | - | `Course[]` |
| GET | `/api/courses/{courseId}` | 课程详情（含课件、作业） | 路径参数 `courseId` | `{ "course": Course, "coursewares": Courseware[], "assignments": Assignment[] }` |
| POST | `/api/courses/{courseId}/select` | 学生选课 | 路径参数 `courseId` | `{ "success": true }` |

### 2.3 课件

| 方法 | 路径 | 说明 | 成功响应 |
|---|---|---|---|
| GET | `/api/courses/{courseId}/coursewares` | 某课程的课件列表 | `Courseware[]` |

### 2.4 作业与提交

| 方法 | 路径 | 说明 | 请求体 | 成功响应 |
|---|---|---|---|---|
| GET | `/api/assignments?courseId=` | 按课程查作业列表 | 查询参数 `courseId` | `Assignment[]` |
| POST | `/api/assignments/{assignmentId}/submit` | 提交作业 | `{ "content": "作业内容/文件链接" }` | `{ "success": true }` |

### 2.5 学习进度与互动（待补模块）

| 方法 | 路径 | 说明 | 成功响应 |
|---|---|---|---|
| GET | `/api/progress?courseId=` | 学生在某课程的学习进度 | `Progress[]` |
| GET | `/api/messages?courseId=` | 课程下师生互动消息 | `Message[]` |
| POST | `/api/messages` | 发送消息 | `{ "success": true }` |

## 3. 数据结构

### Course（课程）
| 字段 | 类型 | 说明 |
|---|---|---|
| courseId | string | 课程编号，主键 |
| courseName | string | 课程名称 |
| teacherName | string | 授课教师姓名 |
| maxNum | int | 容量上限 |
| remainNum | int | 剩余名额 |
| intro | string | 课程简介 |

### Courseware（课件）
| 字段 | 类型 | 说明 |
|---|---|---|
| wareId | string | 课件编号 |
| courseId | string | 所属课程编号 |
| fileName | string | 文件名（含扩展名） |
| uploadTime | string | 上传时间 |

### Assignment（作业）
| 字段 | 类型 | 说明 |
|---|---|---|
| assignmentId | string | 作业编号 |
| courseId | string | 所属课程编号 |
| title | string | 作业标题 |
| deadline | string | 截止时间 |
| status | enum | `UNSUBMITTED` 未提交 / `SUBMITTED` 已提交 / `GRADED` 已批改 |

### User（用户）
| 字段 | 类型 | 说明 |
|---|---|---|
| userId | string | 用户编号 |
| username | string | 登录账号 |
| role | enum | `STUDENT` 学生 / `TEACHER` 教师 |
| name | string | 姓名 |

### Progress（学习进度，待补）
| 字段 | 类型 | 说明 |
|---|---|---|
| progressId | string | 进度记录编号 |
| userId | string | 学生编号 |
| courseId | string | 课程编号 |
| finishedRatio | int | 完成百分比 0-100 |

### Message（互动消息，待补）
| 字段 | 类型 | 说明 |
|---|---|---|
| messageId | string | 消息编号 |
| courseId | string | 所属课程 |
| senderId | string | 发送人编号 |
| content | string | 消息内容 |
| sendTime | string | 发送时间 |

## 4. Mock 切换方式

前端 `src/api/course.js` 顶部有开关 `USE_MOCK`：

- `true`：走 `src/mock/data.js` 本地假数据，后端接口没就绪也能开发和演示；
- `false`：通过 `request.js` 请求真实后端接口。

后端接口每落地一个，就把对应函数里的 mock 分支删掉，逐步切到真实联调。
