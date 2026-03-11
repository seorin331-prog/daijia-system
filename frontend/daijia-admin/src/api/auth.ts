import request from './request'

export const login = (data: { username: string; password: string }) =>
  request.post('/system/auth/login', data)

export const logout = () =>
  request.post('/system/auth/logout')

export const getUserInfo = () =>
  request.get('/system/auth/info')
