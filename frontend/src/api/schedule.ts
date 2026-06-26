import { request } from '@/utils/request'
import type { Schedule, ScheduleParams } from '@/types'

export function getSchedulesByDoctor(doctorId: number) {
  return request<Schedule[]>({ url: `/schedule/doctor/${doctorId}`, method: 'get' })
}

export function querySchedules(doctorId: number, date: string) {
  return request<Schedule[]>({ url: '/schedule/query', method: 'get', params: { doctorId, date } })
}

export function getAvailableSchedules(date: string) {
  return request<Schedule[]>({ url: '/schedule/available', method: 'get', params: { date } })
}

export function createSchedule(data: ScheduleParams) {
  return request<Schedule>({ url: '/schedule', method: 'post', data })
}
