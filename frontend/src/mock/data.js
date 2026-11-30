// 前端联调前的本地假数据。
// 字段名必须与 API_CONTRACT.md 里的响应结构保持一致；
// 后端接口就绪后，只需把 api/course.js 里的 USE_MOCK 改成 false，页面代码不用动。

// 登录账号：前端演示可直接用 stu01 / 123456（学生）或 tea01 / 123456（教师）
export const mockUsers = [
  { userId: 'S001', username: 'stu01', password: '123456', role: 'STUDENT', name: '梁濠光' },
  { userId: 'T001', username: 'tea01', password: '123456', role: 'TEACHER', name: '王老师' },
]

// 课程列表
export const mockCourses = [
  {
    courseId: 'C1001',
    courseName: '面向对象设计与分析',
    teacherName: '王老师',
    maxNum: 40,
    remainNum: 12,
    intro: '用例分析、4+1 视图、设计模式实战',
  },
  {
    courseId: 'C1002',
    courseName: '软件测试',
    teacherName: '李老师',
    maxNum: 35,
    remainNum: 5,
    intro: '黑盒/白盒测试、测试用例设计',
  },
]

// 课件
export const mockCoursewares = [
  { wareId: 'W1', courseId: 'C1001', fileName: '第1讲-用例建模.pdf', uploadTime: '2026-11-20 10:00' },
  { wareId: 'W2', courseId: 'C1001', fileName: '第2讲-类图与顺序图.pptx', uploadTime: '2026-11-25 14:00' },
]

// 作业：status 取值 UNSUBMITTED（未提交）/ SUBMITTED（已提交）/ GRADED（已批改）
export const mockAssignments = [
  {
    assignmentId: 'A1',
    courseId: 'C1001',
    title: '实验一：用例分析',
    deadline: '2026-12-05 23:59',
    status: 'UNSUBMITTED',
  },
]
