// 业务接口模块：页面只调用这里导出的函数，不直接写 fetch。
// 每个函数对应后端一个 REST 接口，路径与 API_CONTRACT.md 一致。
import { request } from './request'
import { mockUsers, mockCourses, mockCoursewares, mockAssignments } from '../mock/data'

// 联调开关：
//  true  = 用本地假数据（后端接口未就绪时，前端可独立开发和演示）
//  false = 请求真实后端（后端接口落地后切过来）
const USE_MOCK = true

/**
 * 登录
 * POST /api/auth/login
 * @param {{username:string, password:string}} payload
 * @returns {Promise<{token:string, user:object}>}
 */
export function login(payload) {
  if (USE_MOCK) {
    const found = mockUsers.find(
      (u) => u.username === payload.username && u.password === payload.password,
    )
    if (!found) return Promise.reject(new Error('用户名或密码错误'))
    // 返回前剔除密码字段，不往页面上带敏感信息
    const { password, ...user } = found
    return Promise.resolve({ token: 'mock-token', user })
  }
  return request('/auth/login', { method: 'POST', body: payload })
}

/**
 * 课程列表
 * GET /api/courses
 * @returns {Promise<Array>} Course[]
 */
export function listCourses() {
  if (USE_MOCK) return Promise.resolve(mockCourses)
  return request('/courses')
}

/**
 * 课程详情（含课件、作业）
 * GET /api/courses/{id}
 * @param {string} courseId
 * @returns {Promise<{course:object, coursewares:Array, assignments:Array}>}
 */
export function getCourseDetail(courseId) {
  if (USE_MOCK) {
    const course = mockCourses.find((c) => c.courseId === courseId)
    return Promise.resolve({
      course,
      coursewares: mockCoursewares.filter((w) => w.courseId === courseId),
      assignments: mockAssignments.filter((a) => a.courseId === courseId),
    })
  }
  return request(`/courses/${courseId}`)
}

/**
 * 选课
 * POST /api/courses/{id}/select
 * @param {string} courseId
 */
export function selectCourse(courseId) {
  if (USE_MOCK) return Promise.resolve({ success: true })
  return request(`/courses/${courseId}/select`, { method: 'POST' })
}

/**
 * 提交作业
 * POST /api/assignments/{id}/submit
 * @param {string} assignmentId
 * @param {{content:string}} payload
 */
export function submitAssignment(assignmentId, payload) {
  if (USE_MOCK) return Promise.resolve({ success: true })
  return request(`/assignments/${assignmentId}/submit`, { method: 'POST', body: payload })
}
