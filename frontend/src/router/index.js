// 路由表：把 URL 路径映射到对应页面组件
import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import CourseListView from '../views/CourseListView.vue'
import CourseDetailView from '../views/CourseDetailView.vue'

const routes = [
  { path: '/', redirect: '/courses' },            // 根路径默认跳课程列表
  { path: '/login', component: LoginView, name: 'login' },
  { path: '/courses', component: CourseListView, name: 'courses' },
  { path: '/courses/:id', component: CourseDetailView, name: 'course-detail' },
]

// createWebHistory 使用 HTML5 history 模式（URL 不带 #），
// 后端部署时需配合把所有非 /api 路径回退到 index.html。
export default createRouter({
  history: createWebHistory(),
  routes,
})
