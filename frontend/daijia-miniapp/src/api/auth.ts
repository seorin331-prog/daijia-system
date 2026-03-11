import { post } from '@/utils/request'

/** 乘客微信登录 */
export const passengerLogin = (code: string) =>
  post<{ token: string; openid: string; nickname: string }>('/auth/passenger/wx-login', { code })

/** 司机微信登录 */
export const driverLogin = (code: string) =>
  post<{ token: string; openid: string; nickname: string }>('/auth/driver/wx-login', { code })
