<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { ROLE_LABELS } from '@/constants'
import type { Role } from '@/types'

interface MenuItem {
  path: string
  title: string
  icon: string
  roles: Role[]
}
interface MenuGroup {
  group: string
  items: MenuItem[]
}

const menuGroups: MenuGroup[] = [
  {
    group: '概览',
    items: [{ path: '/dashboard', title: '工作台', icon: 'HomeFilled', roles: ['admin', 'doctor'] }],
  },
  {
    group: '系统管理',
    items: [
      { path: '/departments', title: '科室管理', icon: 'OfficeBuilding', roles: ['admin'] },
      { path: '/doctors', title: '医生管理', icon: 'UserFilled', roles: ['admin'] },
    ],
  },
  {
    group: '排班诊疗',
    items: [
      { path: '/schedules', title: '排班管理', icon: 'Calendar', roles: ['admin', 'doctor'] },
      { path: '/appointments', title: '患者预约', icon: 'Tickets', roles: ['doctor'] },
      { path: '/records', title: '诊疗记录', icon: 'Document', roles: ['doctor'] },
    ],
  },
]

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapse = ref(false)
const activeMenu = computed(() => route.path)
const roleLabel = computed(() => ROLE_LABELS[userStore.role] ?? userStore.role)
const currentTitle = computed(() => (route.meta.title as string) || '工作台')

const visibleGroups = computed(() =>
  menuGroups
    .map((g) => ({
      group: g.group,
      items: g.items.filter((m) => userStore.role && m.roles.includes(userStore.role as Role)),
    }))
    .filter((g) => g.items.length > 0),
)

const avatarText = computed(() => {
  const n = userStore.realName || userStore.userInfo?.username || '?'
  return n.charAt(0).toUpperCase()
})

function handleLogout() {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '退出',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(() => {
      userStore.logout()
      router.replace('/login')
    })
    .catch(() => {})
}
</script>

<template>
  <el-container class="layout">
    <el-aside :width="collapse ? '72px' : '224px'" class="aside">
      <div class="logo">
        <div class="logo-badge"><el-icon :size="20"><FirstAidKit /></el-icon></div>
        <span v-show="!collapse" class="logo-text">门诊管理后台</span>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu :default-active="activeMenu" :collapse="collapse" router class="menu">
          <template v-for="g in visibleGroups" :key="g.group">
            <div v-show="!collapse" class="menu-group">{{ g.group }}</div>
            <el-menu-item v-for="m in g.items" :key="m.path" :index="m.path">
              <el-icon><component :is="m.icon" /></el-icon>
              <template #title>{{ m.title }}</template>
            </el-menu-item>
          </template>
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="collapse = !collapse">
            <Fold v-if="!collapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-tag size="small" effect="light" round>{{ roleLabel }}</el-tag>
          <el-dropdown @command="handleLogout">
            <span class="user">
              <span class="avatar">{{ avatarText }}</span>
              <span class="uname">{{ userStore.realName || userStore.userInfo?.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background: linear-gradient(180deg, #1b2138 0%, #161b2e 100%);
  transition: width 0.25s ease;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px;
  white-space: nowrap;
}
.logo-badge {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: var(--brand-grad);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.logo-text {
  color: #fff;
  font-weight: 700;
  font-size: 16px;
}
.menu-scroll {
  flex: 1;
}
.menu {
  border-right: none;
  background: transparent;
  padding: 6px 10px;
}
.menu-group {
  color: #5b6486;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 1px;
  padding: 14px 12px 6px;
  text-transform: uppercase;
}
.menu :deep(.el-menu-item) {
  color: #a8aec6;
  border-radius: 10px;
  height: 46px;
  margin: 2px 0;
}
.menu :deep(.el-menu-item:hover) {
  color: #fff;
  background: rgba(255, 255, 255, 0.06);
}
.menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: var(--brand-grad);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.4);
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #eef1f6;
  box-shadow: 0 1px 8px rgba(20, 40, 90, 0.04);
}
.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #56607a;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
}
.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--brand-grad);
  color: #fff;
  font-weight: 700;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.uname {
  font-weight: 600;
  color: var(--text-strong);
  font-size: 14px;
}
.main {
  background: var(--app-bg);
  padding: 20px;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.fade-leave-to {
  opacity: 0;
}
</style>
