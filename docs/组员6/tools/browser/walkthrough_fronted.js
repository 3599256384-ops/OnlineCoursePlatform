// 缁勫憳6 澶嶆祴缁勫憳3鏈€鏂板墠绔紙fronted 鍒嗘敮锛?const fs = require('fs');
const path = require('path');
const puppeteer = require('puppeteer-core');

const BASE = 'http://127.0.0.1:5173';
const CHROME = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
const OUT = 'D:\\pit-temp\\ocp-main\\docs\\缁勫憳6\\screenshots-fronted';

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  const browser = await puppeteer.launch({
    executablePath: CHROME,
    headless: true,
    args: ['--no-sandbox', '--disable-dev-shm-usage', '--hide-scrollbars', '--force-device-scale-factor=1', '--window-size=1440,900'],
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 1440, height: 900 });
  page.setDefaultTimeout(15000);

  const dialogs = [];
  const consoleErrors = [];
  const pageErrors = [];
  const apiCalls = [];
  page.on('dialog', async (d) => { dialogs.push(d.message()); await d.accept(); });
  page.on('console', (m) => { if (m.type() === 'error') consoleErrors.push(m.text()); });
  page.on('pageerror', (e) => pageErrors.push(String(e)));
  page.on('response', async (r) => {
    if (r.url().includes('/api/')) apiCalls.push({ method: r.request().method(), url: r.url().replace(BASE, ''), status: r.status() });
  });

  const wait = (ms) => new Promise((r) => setTimeout(r, ms));
  const shot = async (name) => { const f = path.join(OUT, name); await page.screenshot({ path: f, fullPage: true }); return f; };
  const text = () => page.evaluate(() => document.body.innerText);
  const clickText = async (t) => {
    const ok = await page.evaluate((s) => {
      const el = Array.from(document.querySelectorAll('button, a')).find((n) => (n.innerText || '').trim().includes(s));
      if (!el) return false; el.click(); return true;
    }, t);
    if (!ok) throw new Error('鎵句笉鍒板彲鐐瑰嚮鍏冪礌锛? + t);
  };
  const fill = async (selector, value) => {
    const el = await page.$(selector);
    if (!el) throw new Error('鎵句笉鍒拌緭鍏ユ锛? + selector);
    await el.click({ clickCount: 3 });
    await el.type(value);
  };

  const steps = [];

  // 1. 鐧诲綍椤?  await page.goto(BASE + '/login', { waitUntil: 'domcontentloaded' });
  await wait(800);
  let body = await text();
  steps.push({ step: 'login-page', url: page.url(), heading: body.includes('鐧诲綍'), fields: (await page.$$('input')).length, screenshot: await shot('01-login.png') });

  // 2. 瀛︾敓鐧诲綍 -> 璇剧▼鍒楄〃
  await fill('input[placeholder="杈撳叆璐﹀彿"]', 'stu01');
  await fill('input[type="password"]', '123456');
  await clickText('鐧诲綍');
  await wait(1800);
  body = await text();
  const courseHeadings = await page.$$eval('.course-item h3', (els) => els.map((e) => e.innerText));
  steps.push({
    step: 'student-login-course-list', url: page.url(),
    hasCourseHeading: body.includes('鍙€夎绋?),
    courseCount: courseHeadings.length,
    courseHeadings,
    hasRemainField: body.includes('鍚嶉锛?),
    screenshot: await shot('02-course-list.png'),
  });

  // 3. 璇剧▼璇︽儏
  const detailBtn = await page.$('.course-item button');
  if (detailBtn) { await detailBtn.click(); } else { await clickText('鏌ョ湅璇︽儏'); }
  await wait(1800);
  body = await text();
  const detailH2 = await page.$$eval('h2', (els) => els.map((e) => e.innerText));
  steps.push({
    step: 'course-detail', url: page.url(),
    h2: detailH2,
    hasCourseName: detailH2.some((t) => t && t.includes('Java')),
    hasTeacher: body.includes('鎺堣鏁欏笀'),
    hasRemain: body.includes('鍚嶉锛?),
    screenshot: await shot('03-course-detail.png'),
  });

  // 4. 璇句欢椤碉紙鐩存帴鎸?courseId 璁块棶锛?  await page.goto(BASE + '/courseware/C001', { waitUntil: 'domcontentloaded' });
  await wait(1500);
  body = await text();
  steps.push({
    step: 'courseware', url: page.url(),
    hasPdf: body.includes('.pdf'),
    hasUploadTime: body.includes('涓婁紶鏃堕棿'),
    screenshot: await shot('04-courseware.png'),
  });

  // 5. 鏁欏笀鐧诲綍 -> 鏁欏笀绠＄悊
  await page.evaluate(() => localStorage.clear());
  await page.goto(BASE + '/login', { waitUntil: 'domcontentloaded' });
  await wait(600);
  await fill('input[placeholder="杈撳叆璐﹀彿"]', 'tea01');
  await fill('input[type="password"]', '123456');
  await clickText('鐧诲綍');
  await wait(1500);
  await page.goto(BASE + '/teacher', { waitUntil: 'domcontentloaded' });
  await wait(1800);
  body = await text();
  steps.push({
    step: 'teacher-manage', url: page.url(),
    hasHeading: body.includes('鏁欏笀璇剧▼绠＄悊'),
    hasCourseData: body.includes('鎺堣鏁欏笀锛?) && !body.includes('鑾峰彇鏁欏笀璇剧▼澶辫触'),
    showsError: body.includes('鑾峰彇鏁欏笀璇剧▼澶辫触'),
    screenshot: await shot('05-teacher-manage.png'),
  });

  const summary = {
    base: BASE,
    viewport: '1440x900',
    steps,
    dialogs,
    apiCalls,
    consoleErrors,
    pageErrors,
  };
  fs.writeFileSync(path.join(__dirname, 'walkthrough_fronted.json'), JSON.stringify(summary, null, 2), 'utf8');
  console.log(JSON.stringify(summary, null, 2));
  await browser.close();
})().catch((e) => { console.error('FAILED', e); process.exit(1); });

