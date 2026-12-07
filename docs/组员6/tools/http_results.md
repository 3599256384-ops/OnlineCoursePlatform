| # | 用例 | 结果 | 说明 |
|---|---|---|---|
| 1 | 健康检查返回 200 | 通过 | status=200 |
| 2 | 健康检查响应 status=ok | 通过 | {"status":"ok"} |
| 3 | 学生登录返回 200 | 通过 | status=200 |
| 4 | 学生登录返回 token | 通过 |  |
| 5 | 学生登录角色为 STUDENT | 通过 |  |
| 6 | 教师登录返回 200 | 通过 | status=200 |
| 7 | 教师登录角色为 TEACHER | 通过 |  |
| 8 | 错误密码返回 401 | 通过 | status=401 |
| 9 | 错误密码有 message | 通过 | {"message":"用户名或密码错误"} |
| 10 | 课程列表返回 200 | 通过 |  |
| 11 | 课程列表至少 3 门 | 通过 | count=3 |
| 12 | 课程字段含 courseId/remainNum | 通过 |  |
| 13 | 课程详情返回 200 | 通过 |  |
| 14 | 详情课程为 C001 | 通过 |  |
| 15 | 详情含 2 个课件 | 通过 | count=2 |
| 16 | 详情 assignments 为空数组 | 通过 |  |
| 17 | 课件列表返回 200 且 2 条 | 通过 | [{"wareId":"C001::第01章-面向对象基础.pdf","courseId":"C001","fileName":"第01章-面向对象基础.pdf","uploadTime":"2026-12-07 10:14"},{"war |
| 18 | 教师发布课程返回 200 | 通过 | status=200 body={"courseId":"C910","courseName":"质量门禁测试课","teacherName":"tea01","maxNum":10,"remainNum":10,"intro":"HTTP 功能测试"} |
| 19 | 新课程可被查询 | 通过 |  |
| 20 | 学生发布课程返回 403 | 通过 | status=403 |
| 21 | 学生选课返回 200 | 通过 | status=200 body={"success":true,"recordId":"SR20261207101448_S001_C910"} |
| 22 | 选课响应 success=true | 通过 |  |
| 23 | 重复选课返回 400 | 通过 | status=400 body={"message":"重复选课：学生 S001 已选课程 C910"} |
| 24 | 进度查询返回 200 | 通过 |  |
| 25 | 初始进度为 50% | 通过 | percent=50 |
| 26 | 进度状态为 LEARNING | 通过 |  |
| 27 | 切换 TIME 策略返回 200 | 通过 |  |
| 28 | 完成第 2 个课件返回 100% | 通过 | status=200 body={"userId":"S001","courseId":"C001","strategy":"COURSEWARE","percent":100,"completedCoursewares":2,"totalCoursewares":2,"enrolledDays":1,"selected":true,"status" |
| 29 | 学生我的课程返回 200 | 通过 |  |
| 30 | 我的课程包含 3 门（C001/C002/C910） | 通过 | count=3 |
| 31 | 教师我的课程返回 403 | 通过 | status=403 |
| 32 | 教师上传课件返回 200 | 通过 | status=200 body={"wareId":"C002::第02章-需求分析补充.pdf","courseId":"C002","fileName":"第02章-需求分析补充.pdf","uploadTime":"2026-12-07 10:14"} |
| 33 | 学生通知返回 200 | 通过 |  |
| 34 | 学生收到课件更新通知 | 通过 | count=2 |
| 35 | 学生上传课件返回 403 | 通过 | status=403 |
| 36 | 教师没有学生通知 | 通过 | body=[] |
| 37 | 登出返回 200 | 通过 | status=200 |
| 38 | 登出后 token 返回 401 | 通过 | status=401 |
| 39 | userId 演示选课返回 200 | 通过 | status=200 body={"success":true,"recordId":"SR20261207101448_S002_C003"} |
| 40 | userId 演示重复选课返回 400 | 通过 | status=400 |
| 41 | 未登录按 userId 可查通知（演示口子） | 通过 | status=200 |
| 42 | 未登录且无 userId 查进度返回 400 | 通过 | status=400 |
| 43 | 未登录且无 userId 选课返回 400 | 通过 | status=400 |
| 44 | 不存在课程详情返回 400（建议改 404） | 通过 | status=400 |
| 45 | 未知接口返回 404 | 通过 | status=404 |
| 46 | OPTIONS 预检返回 204 | 通过 | status=204 |
| 47 | 空请求体登录返回 401 | 通过 | status=401 |

合计：47，通过 47，失败 0
