import http from '@/api/request'
import type { ApiResponse } from '@/api/request'
import { setToken, clearToken } from '@/utils/storage'

export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar: string
  gender: number | null
  realName: string
  phone: string
  balance: number
}

export interface AuthResult {
  token: string
  userInfo: UserInfo
}

export interface RegisterPayload {
  username: string
  password: string
  confirmPassword: string
}

export interface LoginPayload {
  username: string
  password: string
}

/** C 端注册，成功自动落盘 token */
export async function register(payload: RegisterPayload): Promise<UserInfo> {
  const res = await http.post<ApiResponse<AuthResult>>('/api/c/auth/register', payload)
  const data = res.data.data
  setToken(data.token)
  return data.userInfo
}

/** C 端登录，成功自动落盘 token */
export async function login(payload: LoginPayload): Promise<UserInfo> {
  const res = await http.post<ApiResponse<AuthResult>>('/api/c/auth/login', payload)
  const data = res.data.data
  setToken(data.token)
  return data.userInfo
}

/** 获取当前登录用户资料（需 Token） */
export function getProfile(): Promise<ApiResponse<UserInfo>> {
  return http.get<ApiResponse<UserInfo>>('/api/c/user/profile').then((r) => r.data)
}

export { setToken, clearToken }
