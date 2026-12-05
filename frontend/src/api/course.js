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
