import request from './request'

// 登录
export function login(data) {
    return request.post('/auth/login', data)
}
// 退出
export function logout() {
    return request.post('/auth/logout')
}
// 获取全部课程
export function getCourseList() {
    return request.get('/courses')
}
// 课程详情
export function getCourseDetail(id) {
    return request.get(`/courses/${id}`)
}
// 获取课程课件
export function getCoursewares(id) {
    return request.get(`/courses/${id}/coursewares`)
}
// 学生选课
export function selectCourse(id) {
    return request.post(`/courses/${id}/select`)
}
// 学生我的课程
export function getMyCourses() {
    return request.get('/my-courses')
}