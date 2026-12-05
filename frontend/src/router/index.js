import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import CourseList from '../views/CourseList.vue'
import CourseDetail from '../views/CourseDetail.vue'
import TeacherManage from '../views/TeacherManage.vue'
import Courseware from '../views/Courseware.vue'

const routes = [
  {path:'/',redirect:'/login'},
  {path:'/login',component:Login},
  {path:'/course',component:CourseList},
  {path:'/detail/:id',component:CourseDetail},
  {path:'/teacher',component:TeacherManage},
  {path:'/ware',component:Courseware}
]

const router = createRouter({
  history: createWebHistory(),
  routes
})
export default router