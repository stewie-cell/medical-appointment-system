import axios, { type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { TOKEN_KEY } from '@/constants'
import type { ApiResult } from '@/types'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截：注入 JWT
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(TOKEN_KEY)
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error),
)

// 响应拦截：以业务 code 为准（后端 token 失效时 HTTP 仍为 200）
service.interceptors.response.use(
  (response) => {
    const res = response.data as ApiResult
    if (res.code === 200) {
      return response
    }
    if (res.code === 401) {
      handleUnauthorized(res.message)
      return Promise.reject(new Error(res.message || '未登录'))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    const res = error?.response?.data as ApiResult | undefined
    if (res?.code === 401) {
      handleUnauthorized(res.message)
    } else {
      ElMessage.error(res?.message || error.message || '网络错误，请稍后重试')
    }
    return Promise.reject(error)
  },
)

let redirecting = false
function handleUnauthorized(message?: string) {
  if (redirecting) return
  redirecting = true
  ElMessage.error(message || '登录已过期，请重新登录')
  const userStore = useUserStore()
  userStore.logout()
  window.location.href = '/login'
}

export async function request<T = unknown>(config: AxiosRequestConfig): Promise<T> {
  const response = await service.request<unknown, AxiosResponse<ApiResult<T>>>(config)
  return response.data.data
}

export default service
