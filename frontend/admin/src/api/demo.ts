import axios from 'axios'

export interface DemoItem {
  id: number
  name: string
  remark: string
  createdAt: string
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

const http = axios.create({
  baseURL: '/',
  timeout: 10000
})

/** 调用 B 端 Demo 接口 */
export function fetchBeeDemo(): Promise<ApiResponse<DemoItem[]>> {
  return http.get<ApiResponse<DemoItem[]>>('/api/b/demo').then(res => res.data)
}
