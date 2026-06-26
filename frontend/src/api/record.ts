import { request } from '@/utils/request'
import type { MedicalRecord, MedicalRecordParams } from '@/types'

export function createRecord(data: MedicalRecordParams) {
  return request<MedicalRecord>({ url: '/record', method: 'post', data })
}

export function getMyRecords() {
  return request<MedicalRecord[]>({ url: '/record/my', method: 'get' })
}

export function getDoctorRecords() {
  return request<MedicalRecord[]>({ url: '/record/doctor/list', method: 'get' })
}
