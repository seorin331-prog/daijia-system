import request from './request'

// 用户管理
export const getUserList = (params: any) =>
  request.get('/sys/user/page', { params })

export const createUser = (data: any) =>
  request.post('/sys/user', data)

export const assignUserRoles = (userId: number, roleIds: number[]) =>
  request.post(`/sys/user/${userId}/roles`, roleIds)

export const exportUsers = (params: any) =>
  request.get('/sys/user/export', { params, responseType: 'blob' })

// 角色管理
export const getRoleList = () =>
  request.get('/sys/role/list')

// 菜单管理
export const getMenuTree = () =>
  request.get('/sys/menu/tree')

// 操作日志
export const getOperationLogs = (params: any) =>
  request.get('/sys/log/page', { params })
