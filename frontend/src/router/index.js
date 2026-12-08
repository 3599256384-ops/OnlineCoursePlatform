import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import CourseList from '../views/CourseList.vue'
import CourseDetail from '../views/CourseDetail.vue'
import TeacherManage from '../views/TeacherManage.vue'
import Courseware from '../views/Courseware.vue'

const routes = [
  {path:'/',redirect:'/login'},
  {path:'/login',component:Login},
  {path:'/courseList',component:CourseList},
  {path:'/detail/:courseId',component:CourseDetail},
  {path:'/teacher',component:TeacherManage},
  {path:'/courseware/:courseId',component:Courseware}
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：未登录自动跳登录
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router