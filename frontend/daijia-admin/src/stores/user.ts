import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token     = ref<string>(localStorage.getItem('daijia_token') || '')
  const userInfo  = ref<any>(null)
  const permissions = ref<string[]>([])

  const isLoggedIn  = computed(() => !!token.value)
  const username    = computed(() => userInfo.value?.username || '')
  const avatar      = computed(() => userInfo.value?.avatar || '')

  async function doLogin(username: string, password: string) {
    const res = await login({ username, password })
    token.value = res.data.token
    localStorage.setItem('daijia_token', res.data.token)
    userInfo.value = res.data
    return res
  }

  async function doLogout() {
    await logout()
    token.value = ''
    userInfo.value = null
    permissions.value = []
    localStorage.removeItem('daijia_token')
  }

  async function fetchUserInfo() {
    const res = await getUserInfo()
    userInfo.value    = res.data          // 后端直接返回用户字段，无需 .user
    permissions.value = res.data.permissions || []
  }

  function hasPermission(perm: string): boolean {
    return permissions.value.includes(perm) || permissions.value.includes('*')
  }

  return {
    token, userInfo, permissions,
    isLoggedIn, username, avatar,
    doLogin, doLogout, fetchUserInfo, hasPermission
  }
})
