import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { TOKEN_KEY, USER_KEY } from '@/constants'
import type { LoginResponse, Role, UserInfo } from '@/types'

function loadUser(): UserInfo & { realName: string } | null {
  const raw = localStorage.getItem(USER_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref(loadUser())

  const isLoggedIn = computed(() => !!token.value)
  const role = computed<Role | ''>(() => userInfo.value?.role ?? '')
  const realName = computed(() => userInfo.value?.realName ?? '')

  function setLoginData(data: LoginResponse) {
    token.value = data.token
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      realName: data.realName,
      role: data.role,
    }
    localStorage.setItem(TOKEN_KEY, data.token)
    localStorage.setItem(USER_KEY, JSON.stringify(userInfo.value))
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, userInfo, isLoggedIn, role, realName, setLoginData, logout }
})
