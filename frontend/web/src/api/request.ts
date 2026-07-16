import axios from 'axios'
import { showToast } from 'vant'
import { getToken } from '@/utils/storage'

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

const http = axios.create({
  baseURL: '/',
  timeout: 10000
})

// 请求拦截：自动注入 Bearer Token
http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers = config.headers || {}
    ;(config.headers as Record<string, string>).Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截：统一按 code 判定业务成败（本项目约定 HTTP 200 + body.code）
http.interceptors.response.use(
  (resp) => {
    const body = resp.data as ApiResponse<unknown>
    if (body && typeof body.code === 'number' && body.code !== 0) {
      showToast(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '业务错误'))
    }
    return resp
  },
  (err) => {
    const body = err?.response?.data
    const msg = (body && body.message) || err?.message || '网络异常'
    showToast(msg)
    return Promise.reject(err)
  }
)

export default http
