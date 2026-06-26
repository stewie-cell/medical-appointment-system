export type Role = 'admin' | 'doctor' | 'patient'

export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  realName: string
  role: Role
}

export interface LoginParams {
  username: string
  password: string
}

export interface RegisterParams {
  username: string
  password: string
  realName: string
  idCard?: string
  phone?: string
  role?: Role
}

export interface UserInfo {
  userId: number
  username: string
  role: Role
}

export interface Department {
  id: number
  name: string
  description?: string
  createTime?: string
}

export interface DepartmentParams {
  name: string
  description?: string
}

export interface Doctor {
  id: number
  userId: number
  departmentId: number
  title?: string
  intro?: string
  createTime?: string
  // 关联展示字段
  username?: string
  realName?: string
  departmentName?: string
}

export interface DoctorParams {
  username: string
  password: string
  realName: string
  idCard?: string
  phone?: string
  departmentId: number
  title?: string
  intro?: string
}

export interface DoctorUpdateParams {
  realName: string
  idCard?: string
  phone?: string
  departmentId: number
  title?: string
  intro?: string
}

export interface Schedule {
  id: number
  doctorId: number
  scheduleDate: string
  startTime: string
  endTime: string
  totalNumber: number
  availableNumber: number
  version?: number
  createTime?: string
  // 关联展示字段
  doctorName?: string
  doctorTitle?: string
  departmentName?: string
}

export interface ScheduleParams {
  doctorId: number
  scheduleDate: string
  startTime: string
  endTime: string
  totalNumber: number
}

export interface Appointment {
  id: number
  patientId: number
  scheduleId: number
  status: string
  createTime?: string
  // 关联展示字段
  doctorName?: string
  departmentName?: string
  scheduleDate?: string
  startTime?: string
  endTime?: string
  patientName?: string
}

export interface MedicalRecord {
  id: number
  appointmentId: number
  diagnosis?: string
  prescription?: string
  doctorAdvice?: string
  createTime?: string
  // 关联展示字段
  patientName?: string
  doctorName?: string
  departmentName?: string
  scheduleDate?: string
}

export interface MedicalRecordParams {
  appointmentId: number
  diagnosis?: string
  prescription?: string
  doctorAdvice?: string
}
