import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { passengerLogin, driverLogin } from '@/api/auth'

interface UserInfo {
  id: number
  openid: string
  nickname: string
  avatarUrl: string
  phone: string
  role: 'passenger' | 'driver'
}

export const useUserStore = defineStore('user', () => {
  const token    = ref<string>(uni.getStorageSync('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  const isLoggedIn = computed(() => !!token.value)
  const isDriver   = computed(() => userInfo.value?.role === 'driver')

  const loginAsPassenger = async (code: string) => {
    const res = await passengerLogin(code)
    token.value = res.token
    uni.setStorageSync('token', res.token)
    uni.setStorageSync('role', 'passenger')
  }

  const loginAsDriver = async (code: string) => {
    const res = await driverLogin(code)
    token.value = res.token
    uni.setStorageSync('token', res.token)
    uni.setStorageSync('role', 'driver')
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('role')
  }

  return { token, userInfo, isLoggedIn, isDriver, loginAsPassenger, loginAsDriver, logout }
})
