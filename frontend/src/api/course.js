<<<<<<< HEAD
import axios from 'axios'

// 后端地址，后面后端做好了再改这个
const baseURL = 'http://localhost:8080/api'

const request = axios.create({
    baseURL,
    timeout: 5000
})

// 请求拦截：自动带上登录 token
request.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if (token) {
        config.headers.Authorization = `Bearer ${token}`
    }
    return config
})

// 兜底模拟数据，后端没上线时用
const mock = {
    loginRes: {
        token: 'mock-token-001',
        userId: 1,
        username: 'student01'
    },
    courseList: [
        {
            courseId: 1,
            courseName: 'Java程序设计',
            teacherName: '张老师',
            remainNum: 15,
            maxNum: 30
        },
        {
            courseId: 2,
            courseName: '数据库原理',
            teacherName: '李老师',
            remainNum: 8,
            maxNum: 25
        }
    ],
    courseDetail: {
        courseId: 1,
        courseName: 'Java程序设计',
        teacherName: '张老师',
        remainNum: 15,
        maxNum: 30,
        desc: '本课程介绍 Java 基础语法、面向对象、集合等内容。'
    },
    coursewareList: [
        { id: 1, name: '第一章课件.pdf' },
        { id: 2, name: '第二章课件.pdf' }
    ]
}

export async function login(data) {
    try {
        return await request.post('/login', data)
    } catch (err) {
        console.log('接口请求失败，使用模拟登录数据')
        return { data: mock.loginRes }
    }
}

export async function getCourseList() {
    try {
        return await request.get('/course/list')
    } catch (err) {
        console.log('接口请求失败，使用模拟课程列表')
        return { data: mock.courseList }
    }
}

export async function getCourseDetail(courseId) {
    try {
        return await request.get(`/course/${courseId}`)
    } catch (err) {
        console.log('接口请求失败，使用模拟课程详情')
        return { data: mock.courseDetail }
    }
}

export async function selectCourse(courseId, userId) {
    try {
        return await request.post('/course/select', { courseId, userId })
    } catch (err) {
        alert('演示版：选课成功（模拟）')
        return { data: { success: true } }
    }
}

export async function getCoursewares(courseId) {
    try {
        return await request.get(`/courseware/${courseId}`)
    } catch (err) {
        console.log('接口请求失败，使用模拟课件')
        return { data: mock.coursewareList }
    }
}
=======
/**
 * 课程 / 选课 / 课件相关接口函数。
 * 路径与响应字段严格对照 frontend/API_CONTRACT.md，前后端改字段必须先改契约。
 */
import { request } from './request'

/**
 * 登录
 * @param {{ username: string, password: string }} payload 账号密码
 * @returns {Promise<{ token: string, user: object }>}
 */
export const login = (payload) => request('/auth/login', { method: 'POST', body: payload })

/**
 * 课程列表
 * @returns {Promise<Array>} Course[]
 */
export const getCourseList = () => request('/courses')

/**
 * 课程详情（含课件、作业）
 * @param {string} courseId 课程编号
 * @returns {Promise<{ course: object, coursewares: Array, assignments: Array }>}
 */
export const getCourseDetail = (courseId) => request(`/courses/${courseId}`)

/**
 * 某课程下的课件列表
 * @param {string} courseId 课程编号
 * @returns {Promise<Array>} Courseware[]
 */
export const getCoursewares = (courseId) => request(`/courses/${courseId}/coursewares`)

/**
 * 选课
 * @param {string} courseId 课程编号
 * @param {string} userId 学生编号
 * @returns {Promise<{ success: boolean, message?: string }>}
 */
export const selectCourse = (courseId, userId) =>
  request(`/courses/${courseId}/select`, { method: 'POST', body: { userId } })
>>>>>>> origin/main
