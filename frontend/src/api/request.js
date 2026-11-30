// 统一请求封装：基于浏览器原生 fetch，不引第三方 HTTP 库。
// 开发阶段 /api 由 vite.config.js 代理到后端 8080；
// 生产阶段若前端静态资源由后端托管，保持相对路径 /api 即可。

const BASE_URL = '/api'

/**
 * 发请求并解析 JSON
 * @param {string} url 接口路径，以 / 开头，例如 /courses
 * @param {object} options fetch 配置：method、body（普通对象，会自动序列化）、headers
 * @returns {Promise<any>} 后端响应 JSON
 * @throws {Error} HTTP 非 2xx，或后端返回的错误 message
 */
export async function request(url, options = {}) {
  const { body, headers, ...rest } = options

  const init = {
    headers: { 'Content-Type': 'application/json', ...(headers || {}) },
    ...rest,
  }
  // body 是普通对象时序列化成 JSON 字符串；undefined 不发 body
  if (body !== undefined) {
    init.body = JSON.stringify(body)
  }

  const resp = await fetch(BASE_URL + url, init)

  // 后端约定：业务成功返回 2xx；失败响应体形如 { "message": "错误原因" }
  if (!resp.ok) {
    let message = `请求失败：HTTP ${resp.status}`
    try {
      const err = await resp.json()
      if (err && err.message) message = err.message
    } catch {
      // 响应体不是 JSON 时保留默认提示
    }
    throw new Error(message)
  }

  return resp.json()
}
