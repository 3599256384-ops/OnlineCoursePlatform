import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import CourseList from '../views/CourseList.vue'
import CourseDetail from '../views/CourseDetail.vue'
import Courseware from '../views/Courseware.vue'
import TeacherManage from '../views/TeacherManage.vue'

const routes = [
    { path: '/', redirect: '/login' },
    { path: '/login', component: Login },
    { path: '/courseList', component: CourseList },
    { path: '/detail/:id', component: CourseDetail },
    { path: '/courseware/:id', component: Courseware },
    { path: '/teacherManage', component: TeacherManage }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 全局路由守卫：未登录跳转到登录页
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.path !== '/login' && !token) {
        next('/login')
    } else {
        next()
    }
})

export default router