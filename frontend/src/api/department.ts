import { request } from '@/utils/request'
import type { Department, DepartmentParams } from '@/types'

export function listDepartments() {
  return request<Department[]>({ url: '/department/list', method: 'get' })
}

export function getDepartment(id: number) {
  return request<Department>({ url: `/department/${id}`, method: 'get' })
}

export function createDepartment(data: DepartmentParams) {
  return request<Department>({ url: '/department', method: 'post', data })
}

export function updateDepartment(id: number, data: DepartmentParams) {
  return request<Department>({ url: `/department/${id}`, method: 'put', data })
}

export function deleteDepartment(id: number) {
  return request<void>({ url: `/department/${id}`, method: 'delete' })
}
