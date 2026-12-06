import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import CourseList from '../views/CourseList.vue'
import CourseDetail from '../views/CourseDetail.vue'
import TeacherManage from '../views/TeacherManage.vue'
import CourseWare from '../views/CourseWare.vue'

const routes = [
    { path: '/login', component: Login },
    { path: '/course', component: CourseList },
    { path: '/detail/:courseId', component: CourseDetail },
    { path: '/teacher', component: TeacherManage },
    { path: '/ware', component: CourseWare },
    { path: '/', redirect: '/login' }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.path !== '/login' && !token) {
        next('/login')
    } else {
        next()
    }
})

export default router