import { request } from '@/utils/request'
import type { Doctor, DoctorParams, DoctorUpdateParams } from '@/types'

export function listDoctors() {
  return request<Doctor[]>({ url: '/doctor/list', method: 'get' })
}

export function getDoctorsByDepartment(departmentId: number) {
  return request<Doctor[]>({ url: `/doctor/department/${departmentId}`, method: 'get' })
}

export function getDoctor(id: number) {
  return request<Doctor>({ url: `/doctor/${id}`, method: 'get' })
}

export function createDoctor(data: DoctorParams) {
  return request<Doctor>({ url: '/doctor', method: 'post', data })
}

export function updateDoctor(id: number, data: DoctorUpdateParams) {
  return request<Doctor>({ url: `/doctor/${id}`, method: 'put', data })
}

export function deleteDoctor(id: number) {
  return request<void>({ url: `/doctor/${id}`, method: 'delete' })
}
