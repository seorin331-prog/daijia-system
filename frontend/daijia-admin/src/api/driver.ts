import request from './request'

export const getDriverList = (params: any) =>
  request.get('/driver/admin/page', { params })

export const getDriverDetail = (id: number) =>
  request.get(`/driver/admin/${id}`)

export const getPendingAuthList = (params: any) =>
  request.get('/driver/admin/auth/pending', { params })

export const auditDriver = (driverId: number, auditResult: number, rejectReason?: string) =>
  request.post(`/driver/admin/${driverId}/audit`, null, {
    params: { auditResult, rejectReason }
  })

export const updateDriverStatus = (driverId: number, status: number) =>
  request.post(`/driver/admin/${driverId}/status`, null, { params: { status } })
