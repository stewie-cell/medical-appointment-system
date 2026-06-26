import { request } from '@/utils/request'
import type { Appointment } from '@/types'

export function createAppointment(scheduleId: number) {
  return request<Appointment>({ url: '/appointment', method: 'post', data: { scheduleId } })
}

export function getMyAppointments() {
  return request<Appointment[]>({ url: '/appointment/my', method: 'get' })
}

export function getDoctorAppointments() {
  return request<Appointment[]>({ url: '/appointment/doctor/list', method: 'get' })
}

export function cancelAppointment(id: number) {
  return request<void>({ url: `/appointment/${id}/cancel`, method: 'put' })
}
