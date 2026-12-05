/**
 * 统一请求封装（基于浏览器原生 fetch）。
 * - 接口前缀 /api，开发阶段由 Vite 代理转发到后端 8080（见 vite.config.js）
 * - 统一处理 JSON 解析、Content-Type、错误抛出
 * 业务页面不要直接写 fetch，统一从这里调。
 */

// 接口前缀；Vite 代理会把 /api 开头的请求转发给后端
const BASE_URL = '/api'

/**
 * 通用请求方法
 * @param {string} url 接口路径，不含 /api 前缀（如 /courses）
 * @param {object} options
 * @param {string} [options.method='GET'] 请求方法
 * @param {object} [options.body] 请求体对象，内部自动 JSON.stringify
 * @param {object} [options.headers] 额外请求头
 * @returns {Promise<any>} 解析后的 JSON 数据；失败时抛出 Error
 */
export async function request(url, options = {}) {
  const { method = 'GET', body, headers = {} } = options

  const config = {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...headers,
    },
  }
  // 有请求体才序列化，GET 请求不带 body
  if (body) {
    config.body = JSON.stringify(body)
  }

  const resp = await fetch(`${BASE_URL}${url}`, config)

  // 先读成文本再尝试解析 JSON，兼容后端返回纯文本或空响应
  const text = await resp.text()
  let data = null
  if (text) {
    try {
      data = JSON.parse(text)
    } catch {
      data = text
    }
  }

  // 非 2xx 视为失败，抛出带 message 的错误供页面捕获提示
  if (!resp.ok) {
    const message = (data && data.message) || `请求失败（${resp.status}）`
    throw new Error(message)
  }
  return data
}
