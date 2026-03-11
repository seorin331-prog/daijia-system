import request from './request'

export const getOrderStats = (params: any) =>
  request.get('/sys/dashboard/order-trend', { params })

export const getIncomeStats = () =>
  request.get('/sys/dashboard/income-stats')

export const exportOrderReport = (params: any) =>
  request.get('/order/export', { params, responseType: 'blob' })
