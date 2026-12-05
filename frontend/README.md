# 前端工程（Vue 3 + Vite + Vue Router）

在线课程学习平台前端，对接后端 `/api/**` 接口，接口约定见根目录 `API_CONTRACT.md`。

## 目录

- `src/api/request.js`：统一请求封装（fetch）
- `src/api/course.js`：课程 / 选课 / 课件接口函数
- `src/views/`：登录、课程列表、课程详情、教师管理、课件页面
- `vite.config.js`：`/api` 代理到后端 `http://localhost:8080`

## 常用命令

```sh
npm install      # 安装依赖（首次或 lockfile 变更后）
npm run dev      # 本地开发，默认 http://localhost:5173
npm run build    # 生产打包，产物在 dist/
```

## 对接约定

- 页面只调用 `src/api/course.js` 导出的函数，不在组件里直接写 `fetch`。
- 字段名以 `API_CONTRACT.md` 为准（如 `courseId` / `courseName` / `teacherName`），不要沿用原型里的 `id` / `name` / `teacher`。
- 后端接口未实现前，页面可先用本地 mock 数据演示；联调时切换到 `course.js`。
