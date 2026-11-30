# 前端工程（Vue 3 + Vite）

在线课程学习平台的前端页面。后端 REST 接口契约见 [`API_CONTRACT.md`](./API_CONTRACT.md)。

## 1. 环境要求

- Node.js 18 及以上（推荐 20/22）
- 包管理器：npm（本机已配 npmmirror 镜像）

## 2. 启动与打包

在本目录（`frontend/`）下执行：

```powershell
# 安装依赖（首次进入或 package.json 变更后执行）
npm install

# 开发模式启动，默认 http://localhost:5173
npm run dev

# 打包生产产物到 dist/
npm run build

# 预览打包产物
npm run preview
```

## 3. 目录结构

```
frontend/
├── index.html            # 页面入口，Vue 挂载点 #app
├── vite.config.js        # Vite 配置：Vue 插件、/api 代理到后端 8080
├── src/
│   ├── main.js           # 应用入口：创建实例、挂路由
│   ├── App.vue           # 根组件：顶部导航 + 路由出口
│   ├── router/          # 路由表：路径 → 页面组件
│   ├── api/
│   │   ├── request.js    # fetch 统一封装（错误处理、JSON 序列化）
│   │   └── course.js     # 业务接口函数，页面只调这里
│   ├── mock/             # 联调前的本地假数据
│   └── views/            # 页面：登录、课程列表、课程详情
└── API_CONTRACT.md       # 前后端接口契约
```

## 4. 开发约定

- **页面不直接写 fetch**：接口调用统一收敛到 `api/course.js`，便于联调和替换。
- **接口字段以契约为准**：新增/改字段先改 `API_CONTRACT.md`，再改前端。
- **Mock 开关**：`api/course.js` 顶部 `USE_MOCK`，后端接口就绪后切 `false`。
- **代理说明**：开发时前端 5173，后端 8080；`/api` 前缀的请求由 Vite 转发到后端，避免跨域问题。
- 课程实验不要求完整前端界面，页面以"能演示核心业务流程"为准，不引重型 UI 组件库。

## 5. 演示账号（Mock）

| 角色 | 账号 | 密码 |
|---|---|---|
| 学生 | stu01 | 123456 |
| 教师 | tea01 | 123456 |
