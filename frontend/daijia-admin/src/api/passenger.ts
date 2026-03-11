import request from './request'

export const getPassengerList = (params: any) =>
  request.get('/passenger/admin/page', { params })

export const updatePassengerStatus = (passengerId: number, status: number) =>
  request.post(`/passenger/admin/${passengerId}/status`, null, { params: { status } })
