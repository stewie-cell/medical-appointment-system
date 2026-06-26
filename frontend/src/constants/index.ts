import type { Role } from '@/types'

export const TOKEN_KEY = 'medical_token'
export const USER_KEY = 'medical_user'

export const ROLE_LABELS: Record<string, string> = {
  admin: '管理员',
  doctor: '医生',
  patient: '患者',
}

export const DOCTOR_TITLES = ['主任医师', '副主任医师', '主治医师', '住院医师']

type TagType = 'success' | 'info' | 'warning' | 'danger' | 'primary'

export const APPOINTMENT_STATUS_MAP: Record<string, { label: string; type: TagType }> = {
  pending: { label: '待就诊', type: 'warning' },
  completed: { label: '已就诊', type: 'success' },
  cancelled: { label: '已取消', type: 'info' },
}

export function getAppointmentStatus(status: string): { label: string; type: TagType } {
  return APPOINTMENT_STATUS_MAP[status] ?? { label: status, type: 'info' }
}

// 允许进入管理后台的角色
export const BACKEND_ROLES: Role[] = ['admin', 'doctor']
