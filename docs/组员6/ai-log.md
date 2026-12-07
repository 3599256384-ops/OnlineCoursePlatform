# 组员6 智能体使用记录（AI Log）

> 记录人：组员6（测试与质量工程师）
> 时间范围：2026-12-02 ~ 2026-12-06
> 工具：DeepSeek Harness（DSH，本地 Web GUI）＋ GitHub CLI ＋ JDK/Node/Python
> 说明：本文件记录组员6在测试、质量审查、报告整理中的真实使用过程；所有“实际结果”均来自本机命令输出，不是 AI 编造。

---

## 0. 记录说明

- 一条记录 = 一个任务（读仓库、生成测试、跑 HTTP、写报告等），不是每句聊天；
- 每条包含：时间、工具、目标、完整/摘要 Prompt、原始输出位置、人工修改、修改理由、验证结果；
- 原始输出保存在 `docs/组员6/tools/` 或本机 `test_run*.txt`/`http_results.json`；提交时保留可复现脚本；
- 本文件只代表组员6；其他组员的记录汇总状态见第 6 节。

---

## 1. 工具选择与注册

### 1.1 工具

| 工具 | 版本/入口 | 用途 |
|---|---|---|
| DeepSeek Harness（DSH） | 本地 Web GUI，2026-12 | 读仓库、生成测试/报告、执行命令 |
| GitHub CLI（gh） | 2.97.0，账号 Skye06314 | 读仓库/PR、fork、开 PR |
| JDK | javac/java 25.0.1 | 编译、单测、启动 Web |
| Node/npm | 20.20.2 / 10.8.2 | 前端构建 |
| Python | 3.13（DSH 内置） | HTTP 测试、docx/xlsx 生成 |

### 1.2 注册/登录

- DSH：使用本机已登录的 DSH Web GUI，无需额外 API Key；
- GitHub：`gh auth login` 已登录 `Skye06314`（keyring），对组仓库只有 read 权限；通过 fork `Skye06314/OnlineCoursePlatform` 提 PR；
- 未使用付费账号；未在记录中保存 token/密码明文。

### 1.3 使用原则

1. AI 只生成初稿/骨架，测试结果必须本机运行；
2. 每条测试用例都要能独立重跑；
3. 报告中不写“未执行却通过”；
4. 代码/测试改动必须编译 + 回归。

---

## 2. 关键记录

### AI-20261206-01 读取 GitHub 最新更新，判断组员6可做的工作

- 时间：2026-12-06 14:13
- 工具：DSH + `gh api` / `git clone`
- 目标：确认组员4/5是否已合并、当前 main 有哪些代码/测试/文档，组员6能否开始测试。
- Prompt（实际任务）：
  > “现在再帮我看看GitHub仓库有没有什么更新，我是组员六我得等前面的组员完成任务才能继续我的工作。如果GitHub仓库有更新，就帮我根据情况完成我这部分对应的工作任务”
- 原始输出/证据：
  - `gh api repos/.../commits`：main `905725ce`，PR #2（组员4）、#3（组员5）已合并；
  - `git clone --depth 1` 到本地临时目录；`tree` 显示 `docs/组员5`、`test`、`web` 等；
  - 运行 3 个测试类：19 + 54 + 84 = 157 项通过。
- 人工修改/判断：
  - 没有直接相信 PR 描述里的“54/54、19/19”，而是重新 clone main、重新编译运行；
  - 发现仓库没有组员1/2/3/4 的 AI 记录、没有全局设计类图、报告第 7 章为空；
  - 决定先补测试（QualityGateTest）和 HTTP 功能测试，再写报告。
- 验证：`javac rc 0`；3 个测试类全部通过；`git log` 与 PR 状态一致。

### AI-20261206-02 生成质量门禁测试 QualityGateTest

- 时间：2026-12-06 14:15
- 工具：DSH
- 目标：补齐组员4/5已有测试未覆盖的边界、权限、异常路径。
- Prompt（下发指令摘要）：
  > “基于最新 main 的 CourseService/CoursewareService/AuthService/LearningService/Observer/Facade，为组员6补充纯 JDK 测试：发布空值/重复、选课最后名额/满员、课件空文件名/非法扩展名/空课程号、未知角色/策略、双 token、门面越权、观察者退订、种子数据幂等、JSON 转义；每例 reset，不引 JUnit。”
- 原始输出：`test/com/course/service/QualityGateTest.java`（84 项断言）。
- 人工修改：
  1. 删掉与当前实现不符的“取消选课”用例（系统未实现取消）；
  2. 新增“空字符串课程号”“小写角色”“空策略默认 COURSEWARE”等用例；
  3. 首次运行 82/83，失败项是 `listCoursewares(null)` 抛 NPE；确认是代码 bug 后修 `CoursewareService` 增加空值校验；
  4. 补空字符串用例，最终 84/84。
- 修改理由：AI 默认会写“正常路径 + 少量异常”，但本项目是课程演示，边界/空值/越权才是答辩常问点；NPE 属于真实健壮性缺陷，不能改测试迁就代码。
- 验证：
  - `javac` 全量通过；
  - `CourseModuleTest` 19/19、`UserLearningModuleTest` 54/54、`QualityGateTest` 84/84；
  - 修复后回归，无失败。

### AI-20261206-03 生成 HTTP 功能测试并执行

- 时间：2026-12-06 14:17
- 工具：DSH + Python urllib + `MainController`
- 目标：对最新 main 的 REST 接口做端到端检查，覆盖登录、课程、选课、进度、通知、权限、登出、异常。
- Prompt（下发指令摘要）：
  > “启动 MainController 8080，写 Python 脚本发真实 HTTP：学生/教师登录、错误密码、课程列表/详情、教师发布、学生越权、选课/重复、进度 COURSEWARE/TIME、完成课件、我的课程、教师上传/学生通知、登出、userId 演示口子、未知接口、OPTIONS；输出状态码和 JSON，按顺序执行。”
- 原始输出：`docs/组员6/tools/http_test.py`；`http_results.json`；`http_results.md`。
- 人工修改：
  1. 初始用例默认“不存在课程返回 404”，实际是 400；读 `ApiRouter` 后改为 400，并在报告里记为 API 语义风险；
  2. 为避免污染种子数据，教师发布用独立课程 C910，上传用 C002；
  3. 增加“未登录 + 无 userId 返回 400”“OPTIONS 204”等协议用例；
  4. 第一次启动服务器时 PowerShell 把 `-Dstdout.encoding=UTF-8` 拆成两个参数，导致 ClassNotFoundException；改为引号包裹后重启。
- 修改理由：测试必须匹配真实契约；不能为了让用例“全绿”而改预期，除非确认实现语义可接受。
- 验证：47/47 通过；关键响应片段见 `http_results.md`。

### AI-20261206-04 生成测试报告与第 7 章

- 时间：2026-12-06 14:18
- 工具：DSH + python-docx
- 目标：按课程附录 A 的测试报告结构，生成可提交的 Word 报告，并给主报告第 7 章提供可粘贴内容。
- Prompt（下发指令摘要）：
  > “用真实结果生成测试报告：封面、环境、策略、汇总、单元测试、47 项 HTTP 明细、缺陷、架构一致性、模式验证、质量评估、结论；数字必须来自 157/47/1，不要写未执行项；表格用中文、A4、页脚页码。”
- 原始输出：`docs/组员6/测试报告.docx`、`报告第7章.md`。
- 人工修改：
  1. 首次渲染发现表格列宽均分，中文长列被挤成竖线；改为固定列宽 + `cantSplit`；
  2. 删除“浏览器页面走查已通过”的表述（实际只做了 build）；
  3. 补“教师归属、userId 演示口子、明文密码”等 8 项风险；
  4. 核对 157/47/1 与 xlsx/终端输出一致。
- 修改理由：报告不能把“未执行”写成“通过”；课程评分明确检查人工校验。
- 验证：`office_render` 检查 11 页，封面/目录/表格/页码正常；数字与测试输出一致。

### AI-20261206-05 架构一致性与伪模式审查

- 时间：2026-12-06 14:19
- 工具：DSH
- 目标：对照报告/README 与代码，找出设计-代码差异，判断 4 个模式是否伪模式。
- Prompt（下发指令摘要）：
  > “读 model/service/repository/web 和报告第 4/5 章，列出运行形态、类字段、子系统职责、模式角色差异；按角色齐全+真实委托+可扩展判断工厂/策略/观察者/外观，指出 DataStore 是否单例。”
- 原始输出：`docs/组员6/架构一致性与模式审查.md`。
- 人工修改/判断：
  1. 确认 `DataStore` 不是单例，README 第 4 节表述错误；
  2. 工厂 Provider 的 if-else 不是工厂方法核心，报告不能宣称“新增角色完全不用改代码”；
  3. 策略 Context 实际是 `LearningService`，`LearningProgressContext` 是数据对象；
  4. 观察者只有一个具体实现，但结构成立；
  5. 结论为“未发现严重伪模式”，但列出 10 项一致性差异、8 项风险。
- 验证：逐个类读代码，路径/类名/方法名可在仓库中检索；报告中差异表与代码一致。

### AI-20261206-06 合并 PR #4、更新主报告第 4/5.1/7 章、浏览器走查

- 时间：2026-12-06 16:09
- 工具：DSH + gh + python-docx + PlantUML + Chrome/Puppeteer
- 目标：完成组长邀请后的三件事：① 合并 PR #4 并把第 7 章贴进主报告；② 按一致性审查更新第 4 章、5.1 节；③ 用 Node 22+ 走查 5 个页面并补进报告。
- Prompt（实际任务）：
  > “现在组长在GitHub仓库邀请了我，我接受了，你可以帮我完成第1点任务，并且帮我完成第3点和第4点任务，至于ai记录我已经告知组员1/2/3/4去完成”
- 原始输出/证据：
  - `gh pr merge 4 --merge` → PR #4 MERGED，merge commit `eadf079f`；
  - `面向对象报告书-组员6整合版.docx`（26 页，含第 4/5.1/7 章更新、5 张走查截图中的 2 张）；
  - `浏览器走查记录.md`、`tools/browser/walkthrough.js`、`screenshots/01~05.png`、`walkthrough.json`。
- 人工修改：
  1. 主报告基于组员5 图版，保留原有 8 张图；第 4 章按代码更新运行形态、包划分、4.3 字段；
  2. 第 5.1 节补角色表、应用场景、SOLID、弊端，并用 PlantUML 生成工厂方法 UML（图 5-1）；
  3. 第 7 章替换原空标题，写入 157/47/5 页走查的真实数字；
  4. 旧全局类图/包图仍是设计阶段版本，增加“以 4.3/4.2.2 文字为准”的注，完整重绘需组员1 提供设计源文件；
  5. 走查发现 5 个页面全部是静态数组、未接 `/api`，报告中如实写“只能证明页面可打开，不能证明前后端联调”。
- 修改理由：不能把“页面能打开”写成“系统联调通过”；不能用旧图冒充新代码；报告数字必须与测试输出一致。
- 验证：
  - PR #4 状态 MERGED，main `eadf079f`；
  - docx 渲染 26 页，第 4/5.1/7 章表格/图片/页码正常；
  - 浏览器走查 5/5 通过，console/pageerror 均为 0；截图已保存。

### AI-20261207-01 组员3前端复测与测试夹具修复

- 时间：2026-12-07 10:09
- 工具：DSH + Chrome/Puppeteer + gh
- 目标：检查组员3 最新的 fronted 分支有没有修好 12-06 走查发现的 UI-01~UI-04，并更新组员6的测试与报告。
- Prompt（实际任务）：
  > “现在GitHub仓库更新了，根据现有的内容，看看有没有处理好走查发现的问题，并且更新一下我所需要完成的内容”
- 原始输出/证据：
  - `walkthrough_fronted.json`：5 页均打开；登录/课程列表/课件 API 200；详情/教师管理失败；
  - `screenshots-fronted/01~05.png`；
  - `fronted_tests3.txt`：157/157；
  - `http_results.json`：fronted 47/47。
- 人工修改/判断：
  1. UI-01/UI-02 已基本修复（登录/列表/详情/课件都调 `/api`，字段按契约）；
  2. 新发现 BUG-002：`CourseDetail.vue` 把 `res.data` 当扁平 Course，后端返回 `{course,...}`，标题/教师/名额为空；
  3. 新发现 BUG-003：`TeacherManage.vue` 调学生专用 `/my-courses`，教师 403；
  4. 新发现 BUG-004：`main.css` 仍保留脚手架 `body{display:flex;place-items:center}` 和 `#app{display:grid}`；
  5. 组员3 取消自动预选后，原测试夹具失效；在 `UserLearningModuleTest`/`QualityGateTest` 的 `reset()` 中加“已选则跳过”的显式选课；
  6. HTTP 脚本先选 C001/C002 再测进度，保持 47 项断言。
- 修改理由：测试不能依赖演示种子数据；前端“能打开”不等于“数据正确”，两处 403/空数据必须记缺陷。
- 验证：
  - fronted 与 main 两种种子下 157/157 通过；
  - fronted HTTP 47/47；
  - 5 页走查 3/5 功能正常，缺陷已写入 `15_浏览器走查记录.md`、`07_测试报告.docx`、`09_架构一致性与模式审查.md`。

---

## 3. 关键输出与人工修改对照（汇总）

| 编号 | AI 输出 | 人工修改 | 修改理由 | 验证 |
|---|---|---|---|---|
| M-01 | QualityGateTest 84 项 | 删“取消选课”；补空字符串/未知角色；修 NPE | 当前实现不支持取消；边界/健壮性优先 | 84/84 通过 |
| M-02 | HTTP 47 项 | 404→400；独立课程 C910；补 OPTIONS/未登录 | 匹配真实实现，避免污染种子数据 | 47/47 通过 |
| M-03 | 测试报告初稿 | 固定列宽；删“页面走查通过”；补风险 | 报告不能写未执行项 | 11 页渲染检查 |
| M-04 | 一致性差异表 | 确认 DataStore 非单例、Provider if-else、策略 Context | 避免伪模式/夸大 | 代码逐项核对 |
| M-05 | 第一次 Python urllib 访问 GitHub 失败 | 改用 `gh api` | 当前网络对 Python SSL 不友好 | 成功读取仓库 |

---

## 4. 人工校验记录

### 4.1 编译

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Path src,test -Recurse -Filter *.java).FullName
```

结果：`javac rc 0`。

### 4.2 单元测试

```powershell
java -Dstdout.encoding=UTF-8 -cp out com.course.service.CourseModuleTest
java -Dstdout.encoding=UTF-8 -cp out com.course.service.UserLearningModuleTest
java -Dstdout.encoding=UTF-8 -cp out com.course.service.QualityGateTest
```

结果：19/19、54/54、84/84。

### 4.3 HTTP 功能测试

```powershell
java -cp out com.course.controller.MainController   # 8080
python docs/组员6/tools/http_test.py
```

结果：47/47。

### 4.4 前端构建

```powershell
cd frontend
npm ci
npm run build
```

结果：154 个包、0 漏洞、Vite 8.4.1 构建成功；有 EBADENGINE 警告（建议 Node 22+）。

### 4.5 代码审查清单

- [x] `CoursewareService.listCoursewares(null)` 空值校验（BUG-001）
- [x] 4 个模式角色逐项核对
- [x] DataStore 非单例确认
- [x] 报告/代码字段差异 10 项
- [x] 8 项风险清单
- [ ] 全局设计类图（缺，待组员1）
- [ ] 浏览器点击走查（未做）

---

## 5. 使用技巧总结

1. 先给项目约束，再让 AI 写代码；
2. 先列测试点，人工删改，再生成断言；
3. 要求 AI 覆盖失败路径，不只成功路径；
4. 测试失败时把异常贴回去，让 AI 判断“测试错还是代码错”；
5. 报告数字从文件/终端回填，不让 AI 估；
6. 文档生成后必须渲染检查表格/分页。

---

## 6. 组员6遇到的问题与反思

1. **AI 会默认“正常路径”**：第一次生成的用例成功路径多、异常少；人工补了 84 项才覆盖边界；
2. **AI 会“迁就实现”**：NPE 用例失败时，AI 可能建议改预期；我坚持先判断是否是代码 bug，最终修代码；
3. **网络/环境影响执行**：GitHub 443 不稳定、Python SSL 失败；换 `gh api` 后解决；
4. **报告不能“看起来完整”**：表格好看不等于数据真实；所有数字都从运行输出回填；
5. **AI 记录要当天写**：本次记录按时间线整理，仍有人说“事后补”；后续应每周五收一次。

---

## 7. 全组 AI 记录汇总状态

| 成员 | 记录文件 | 状态 | 备注 |
|---|---|---|---|
| 组员1（组长/架构师） | `docs/组员1/ai-log.md` | **缺失** | 需补架构/模式/整合相关 Prompt |
| 组员2（需求） | `docs/组员2/ai-log.md` | **缺失** | 需补用例/需求规格相关 Prompt |
| 组员3（UI） | `docs/组员3/ai-log.md` | **缺失** | 需补原型/前端相关 Prompt |
| 组员4（后端A） | `docs/组员4/ai-log.md` | **缺失** | 需补工厂/课程/课件/单测相关 Prompt |
| 组员5（后端B） | `docs/组员5/ai-log.md` | **已有** | 约 18KB，含 6 条 Prompt |
| 组员6（测试） | `docs/组员6/ai-log.md` | **已有** | 本文件 |

> 提交材料第 5 项要求“全组智能体使用记录”，目前只有组员5/6。组员6已把模板发给全组，需在第 6 周前收齐；否则报告“智能体使用”15 分和答辩 8 分会受影响。
