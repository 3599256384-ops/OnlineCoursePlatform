# -*- coding: utf-8 -*-
"""组员6 功能测试：对最新 main 的 REST 接口做端到端验证。

用法：
    1. 启动后端：java -cp out com.course.controller.MainController
    2. 运行：python docs/组员6/tools/http_test.py
    3. 结果写入同目录 http_results.json / http_results.md
"""

import json
import os
import urllib.error
import urllib.request
from pathlib import Path

BASE = os.environ.get("API_BASE", "http://127.0.0.1:8080")
OUT_DIR = Path(__file__).resolve().parent
results = []


def call(method, path, body=None, token=None):
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
    headers = {"Content-Type": "application/json; charset=utf-8"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(BASE + path, data=data, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            return resp.status, resp.read().decode("utf-8"), dict(resp.headers)
    except urllib.error.HTTPError as exc:
        return exc.code, exc.read().decode("utf-8", "replace"), dict(exc.headers)


def check(name, condition, detail=""):
    results.append({"name": name, "pass": bool(condition), "detail": detail})
    print(("[PASS] " if condition else "[FAIL] ") + name + ((" | " + detail) if detail else ""))


def body_json(body):
    try:
        return json.loads(body)
    except Exception:
        return None


# 1. 健康检查
status, body, _ = call("GET", "/api/health")
check("健康检查返回 200", status == 200, f"status={status}")
check("健康检查响应 status=ok", (body_json(body) or {}).get("status") == "ok", body[:120])

# 2. 登录：学生/教师/错误密码
s_stu, body, _ = call("POST", "/api/auth/login", {"username": "stu01", "password": "123456"})
stu = body_json(body) or {}
check("学生登录返回 200", s_stu == 200, f"status={s_stu}")
check("学生登录返回 token", bool(stu.get("token")))
check("学生登录角色为 STUDENT", (stu.get("user") or {}).get("role") == "STUDENT")

s_tea, body, _ = call("POST", "/api/auth/login", {"username": "tea01", "password": "123456"})
tea = body_json(body) or {}
check("教师登录返回 200", s_tea == 200, f"status={s_tea}")
check("教师登录角色为 TEACHER", (tea.get("user") or {}).get("role") == "TEACHER")

s_bad, body, _ = call("POST", "/api/auth/login", {"username": "stu01", "password": "wrong"})
check("错误密码返回 401", s_bad == 401, f"status={s_bad}")
check("错误密码有 message", bool((body_json(body) or {}).get("message")), body[:120])

# 3. 课程浏览
s, body, _ = call("GET", "/api/courses")
courses = body_json(body) or []
check("课程列表返回 200", s == 200)
check("课程列表至少 3 门", isinstance(courses, list) and len(courses) >= 3, f"count={len(courses)}")
check("课程字段含 courseId/remainNum", bool(courses) and "courseId" in courses[0] and "remainNum" in courses[0])

s, body, _ = call("GET", "/api/courses/C001")
detail = body_json(body) or {}
check("课程详情返回 200", s == 200)
check("详情课程为 C001", (detail.get("course") or {}).get("courseId") == "C001")
check("详情含 2 个课件", len(detail.get("coursewares") or []) == 2, f"count={len(detail.get('coursewares') or [])}")
check("详情 assignments 为空数组", detail.get("assignments") == [])

s, body, _ = call("GET", "/api/courses/C001/coursewares")
check("课件列表返回 200 且 2 条", s == 200 and len(body_json(body) or []) == 2, body[:120])

# 4. 教师发布课程 + 学生越权
new_course = {"courseId": "C910", "courseName": "质量门禁测试课", "maxNum": 10, "intro": "HTTP 功能测试"}
s, body, _ = call("POST", "/api/courses", new_course, tea.get("token"))
check("教师发布课程返回 200", s == 200, f"status={s} body={body[:120]}")
s, body, _ = call("GET", "/api/courses/C910")
check("新课程可被查询", s == 200 and (body_json(body) or {}).get("course", {}).get("courseId") == "C910")

s, body, _ = call("POST", "/api/courses", {"courseId": "C911", "courseName": "越权", "maxNum": 10}, stu.get("token"))
check("学生发布课程返回 403", s == 403, f"status={s}")

# 5. 选课 + 重复选课
s, body, _ = call("POST", "/api/courses/C910/select", {}, stu.get("token"))
check("学生选课返回 200", s == 200, f"status={s} body={body[:120]}")
check("选课响应 success=true", (body_json(body) or {}).get("success") is True)
s, body, _ = call("POST", "/api/courses/C910/select", {}, stu.get("token"))
check("重复选课返回 400", s == 400, f"status={s} body={body[:120]}")

# 6. 学习进度 + 策略切换
# 组员3取消启动自动预选，先选 C001/C002 作为测试夹具（不新增断言，保持 47 项）
call("POST", "/api/courses/C001/select", {}, stu.get("token"))
call("POST", "/api/courses/C002/select", {}, stu.get("token"))

s, body, _ = call("GET", "/api/progress?courseId=C001", token=stu.get("token"))
progress = body_json(body) or {}
check("进度查询返回 200", s == 200)
check("初始进度为 50%", progress.get("percent") == 50, f"percent={progress.get('percent')}")
check("进度状态为 LEARNING", progress.get("status") == "LEARNING")
s, body, _ = call("GET", "/api/progress?courseId=C001&strategy=TIME", token=stu.get("token"))
check("切换 TIME 策略返回 200", s == 200 and (body_json(body) or {}).get("strategy") == "TIME")

# 先完成第 1 个课件（50%），再完成第 2 个（100%）
call("POST", "/api/progress/complete",
     {"courseId": "C001", "wareId": "C001::第01章-面向对象基础.pdf"}, stu.get("token"))
s, body, _ = call("POST", "/api/progress/complete",
                  {"courseId": "C001", "wareId": "C001::第02章-类与对象.pdf"}, stu.get("token"))
check("完成第 2 个课件返回 100%", s == 200 and (body_json(body) or {}).get("percent") == 100,
      f"status={s} body={body[:160]}")

# 7. 我的课程 + 权限
s, body, _ = call("GET", "/api/my-courses", token=stu.get("token"))
check("学生我的课程返回 200", s == 200)
check("我的课程包含 3 门（C001/C002/C910）", len(body_json(body) or []) == 3,
      f"count={len(body_json(body) or [])}")
s, body, _ = call("GET", "/api/my-courses", token=tea.get("token"))
check("教师我的课程返回 403", s == 403, f"status={s}")

# 8. 课件上传 + 观察者通知
s, body, _ = call("POST", "/api/courses/C002/coursewares",
                  {"fileName": "第02章-需求分析补充.pdf"}, tea.get("token"))
check("教师上传课件返回 200", s == 200, f"status={s} body={body[:120]}")
s, body, _ = call("GET", "/api/notifications", token=stu.get("token"))
notifications = body_json(body) or []
check("学生通知返回 200", s == 200)
check("学生收到课件更新通知", any("课件" in (n.get("title") or "") for n in notifications),
      f"count={len(notifications)}")
s, body, _ = call("POST", "/api/courses/C001/coursewares",
                  {"fileName": "x.pdf"}, stu.get("token"))
check("学生上传课件返回 403", s == 403, f"status={s}")
s, body, _ = call("GET", "/api/notifications", token=tea.get("token"))
check("教师没有学生通知", s == 200 and (body_json(body) or []) == [], f"body={body[:120]}")

# 9. 登出 + 会话失效
s, body, _ = call("POST", "/api/auth/logout", {}, stu.get("token"))
check("登出返回 200", s == 200, f"status={s}")
s, body, _ = call("GET", "/api/my-courses", token=stu.get("token"))
check("登出后 token 返回 401", s == 401, f"status={s}")

# 10. 演示 userId 入口 + 未登录保护
s, body, _ = call("POST", "/api/courses/C003/select", {"userId": "S002"})
check("userId 演示选课返回 200", s == 200, f"status={s} body={body[:120]}")
s, body, _ = call("POST", "/api/courses/C003/select", {"userId": "S002"})
check("userId 演示重复选课返回 400", s == 400, f"status={s}")
s, body, _ = call("GET", "/api/notifications?userId=S001")
check("未登录按 userId 可查通知（演示口子）", s == 200, f"status={s}")
s, body, _ = call("GET", "/api/progress?courseId=C001")
check("未登录且无 userId 查进度返回 400", s == 400, f"status={s}")
s, body, _ = call("POST", "/api/courses/C001/select", {})
check("未登录且无 userId 选课返回 400", s == 400, f"status={s}")

# 11. 异常路径
s, body, _ = call("GET", "/api/courses/NOPE")
check("不存在课程详情返回 400（建议改 404）", s == 400, f"status={s}")
s, body, _ = call("GET", "/api/nope")
check("未知接口返回 404", s == 404, f"status={s}")
status, body, _ = call("OPTIONS", "/api/courses")
check("OPTIONS 预检返回 204", status == 204, f"status={status}")
s, body, _ = call("POST", "/api/auth/login", None)
check("空请求体登录返回 401", s == 401, f"status={s}")

passed = sum(1 for r in results if r["pass"])
failed = len(results) - passed
summary = {"total": len(results), "passed": passed, "failed": failed, "results": results}
with open(OUT_DIR / "http_results.json", "w", encoding="utf-8") as f:
    json.dump(summary, f, ensure_ascii=False, indent=2)

with open(OUT_DIR / "http_results.md", "w", encoding="utf-8") as f:
    f.write("| # | 用例 | 结果 | 说明 |\n|---|---|---|---|\n")
    for i, r in enumerate(results, 1):
        f.write(f"| {i} | {r['name']} | {'通过' if r['pass'] else '失败'} | {r['detail']} |\n")
    f.write(f"\n合计：{len(results)}，通过 {passed}，失败 {failed}\n")

print(f"\n===== HTTP 功能测试：通过 {passed} / 失败 {failed} / 共 {len(results)} =====")
if failed:
    raise SystemExit(1)
