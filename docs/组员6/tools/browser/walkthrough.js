// 组员6 浏览器走查：登录 -> 课程列表 -> 详情 -> 教师管理 -> 课件
// 安装：cd docs/组员6/tools/browser && npm install
// 运行：node walkthrough.js
// 前置：在 frontend 下用 Node 22+ 启动 Vite（默认 5173），后端可选（当前页面为静态数据）
const fs = require('fs');
const path = require('path');
const puppeteer = require('puppeteer-core');

const BASE = process.env.APP_BASE || 'http://127.0.0.1:5173';
const CHROME = process.env.CHROME_PATH || 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const OUT = path.join(__dirname, '..', '..', 'screenshots');

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const browser = await puppeteer.launch({
    executablePath: CHROME,
    headless: true,
    args: [
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--hide-scrollbars',
      '--force-device-scale-factor=1',
      '--window-size=1440,900',
    ],
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 1440, height: 900 });
  page.setDefaultTimeout(12000);

  const consoleErrors = [];
  const pageErrors = [];
  page.on('console', (msg) => {
    if (msg.type() === 'error') consoleErrors.push(msg.text());
  });
  page.on('pageerror', (err) => pageErrors.push(String(err)));

  const steps = [];
  const wait = (ms) => new Promise((r) => setTimeout(r, ms));

  async function shot(name) {
    const file = path.join(OUT, name);
    await page.screenshot({ path: file, fullPage: true });
    return file;
  }

  async function clickText(text) {
    const ok = await page.evaluate((t) => {
      const nodes = Array.from(document.querySelectorAll('button, a'));
      const el = nodes.find((n) => (n.innerText || '').trim().includes(t));
      if (!el) return false;
      el.click();
      return true;
    }, text);
    if (!ok) throw new Error('找不到可点击元素：' + text);
  }

  await page.goto(BASE + '/login', { waitUntil: 'domcontentloaded' });
  await wait(800);
  const loginText = await page.evaluate(() => document.body.innerText);
  steps.push({
    step: '1-login',
    url: page.url(),
    title: await page.title(),
    hasLoginHeading: loginText.includes('在线课程平台登录'),
    screenshot: await shot('01-login.png'),
  });

  const inputs = await page.$$('input');
  if (inputs.length >= 2) {
    await inputs[0].type('stu01');
    await inputs[1].type('123456');
  }
  await clickText('登录');
  await wait(900);
  const courseText = await page.evaluate(() => document.body.innerText);
  steps.push({
    step: '2-course-list',
    url: page.url(),
    hasCourseHeading: courseText.includes('可选课程'),
    hasJavaCourse: courseText.includes('Java面向对象'),
    screenshot: await shot('02-course-list.png'),
  });

  await clickText('查看详情');
  await wait(900);
  const detailText = await page.evaluate(() => document.body.innerText);
  steps.push({
    step: '3-course-detail',
    url: page.url(),
    hasDetailHeading: detailText.includes('Java面向对象'),
    hasSelectButton: detailText.includes('选修这门课'),
    screenshot: await shot('03-course-detail.png'),
  });

  await page.goto(BASE + '/teacher', { waitUntil: 'domcontentloaded' });
  await wait(700);
  const teacherText = await page.evaluate(() => document.body.innerText);
  steps.push({
    step: '4-teacher-manage',
    url: page.url(),
    hasTeacherHeading: teacherText.includes('教师课程管理'),
    hasUploadButton: teacherText.includes('上传课件'),
    screenshot: await shot('04-teacher-manage.png'),
  });

  await page.goto(BASE + '/ware', { waitUntil: 'domcontentloaded' });
  await wait(700);
  const wareText = await page.evaluate(() => document.body.innerText);
  steps.push({
    step: '5-courseware',
    url: page.url(),
    hasWareHeading: wareText.includes('课件查看'),
    hasPdf: wareText.includes('.pdf'),
    screenshot: await shot('05-courseware.png'),
  });

  const summary = {
    base: BASE,
    chrome: CHROME,
    viewport: '1440x900',
    steps,
    consoleErrors,
    pageErrors,
    passed: steps.every((s) => Object.entries(s).filter(([k]) => k.startsWith('has')).every(([, v]) => v === true))
      && consoleErrors.length === 0 && pageErrors.length === 0,
  };
  fs.writeFileSync(path.join(__dirname, 'walkthrough.json'), JSON.stringify(summary, null, 2), 'utf8');
  console.log(JSON.stringify(summary, null, 2));

  await browser.close();
})().catch((err) => {
  console.error('WALKTHROUGH_FAILED', err);
  process.exit(1);
});
