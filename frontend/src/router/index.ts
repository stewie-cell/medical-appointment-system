import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import type { Role } from '@/types'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    roles?: Role[]
    icon?: string
  }
}

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/Forbidden.vue'),
    meta: { title: '无权限' },
  },
  {
    path: '/',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/dashboard',
    meta: { roles: ['admin', 'doctor'] },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '工作台', icon: 'HomeFilled' },
      },
      {
        path: 'departments',
        name: 'Departments',
        component: () => import('@/views/admin/DepartmentManage.vue'),
        meta: { title: '科室管理', icon: 'OfficeBuilding', roles: ['admin'] },
      },
      {
        path: 'doctors',
        name: 'Doctors',
        component: () => import('@/views/admin/DoctorManage.vue'),
        meta: { title: '医生管理', icon: 'User', roles: ['admin'] },
      },
      {
        path: 'schedules',
        name: 'Schedules',
        component: () => import('@/views/doctor/ScheduleManage.vue'),
        meta: { title: '排班管理', icon: 'Calendar', roles: ['admin', 'doctor'] },
      },
      {
        path: 'appointments',
        name: 'Appointments',
        component: () => import('@/views/doctor/AppointmentList.vue'),
        meta: { title: '患者预约', icon: 'Tickets', roles: ['doctor'] },
      },
      {
        path: 'records',
        name: 'Records',
        component: () => import('@/views/doctor/RecordList.vue'),
        meta: { title: '诊疗记录', icon: 'Document', roles: ['doctor'] },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  const userStore = useUserStore()

  if (to.path === '/login') {
    return userStore.isLoggedIn ? '/dashboard' : true
  }

  if (!userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  if (to.path === '/403') return true

  const roles = to.meta.roles
  if (roles && roles.length > 0) {
    const role = userStore.role
    if (!role || !roles.includes(role)) {
      return '/403'
    }
  }
  return true
})

export default router
