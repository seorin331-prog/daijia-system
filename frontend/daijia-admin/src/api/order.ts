import request from './request'

export const getOrderList = (params: any) =>
  request.get('/order/list', { params })

export const getOrderDetail = (id: number) =>
  request.get(`/order/${id}`)

export const cancelOrderById = (id: number, reason: string) =>
  request.put(`/order/${id}/cancel`, null, { params: { reason } })

export const exportOrders = (params: any) =>
  request.get('/order/export', { params, responseType: 'blob' })
