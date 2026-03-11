import request from './request'

export const getDashboardStats = () =>
  request.get('/system/dashboard/stats')

export const getRecentOrders = (limit: number) =>
  request.get('/order/list', { params: { page: 1, size: limit } })

export const getOrderTrend = () =>
  request.get('/sys/dashboard/order-trend')

export const getIncomeStats = () =>
  request.get('/sys/dashboard/income-stats')
