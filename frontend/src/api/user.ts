import { request } from '@/utils/request'
import type { LoginParams, LoginResponse, RegisterParams, UserInfo } from '@/types'

export function login(data: LoginParams) {
  return request<LoginResponse>({ url: '/user/login', method: 'post', data })
}

export function register(data: RegisterParams) {
  return request<LoginResponse>({ url: '/user/register', method: 'post', data })
}

export function getUserInfo() {
  return request<UserInfo>({ url: '/user/info', method: 'get' })
}
