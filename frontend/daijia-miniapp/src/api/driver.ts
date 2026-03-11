import { post, get, uploadFile } from '@/utils/request'

// 上/下线 —— 路径 /driver/status，发 JSON body
export const updateWorkStatus = (status: number, lng?: number, lat?: number) =>
  post('/driver/status', { workStatus: status, longitude: lng, latitude: lat })

// 位置上报 —— 发 JSON body（字段名对齐后端）
export const updateLocation = (lng: number, lat: number) =>
  post('/driver/location', { longitude: lng, latitude: lat })

// 以下改为 /order/* 前缀，对应 OrderController
export const confirmArrived = (orderId: number) =>
  post(`/order/${orderId}/arrived`)

export const startDriving = (orderId: number, data: { carPlate: string; carBrand: string }) =>
  post(`/order/${orderId}/start-driving`, data)

export const endDriving = (orderId: number, data: { actualDistance?: number; waitingMinute?: number }) =>
  post(`/order/${orderId}/end-driving`, data)

export const grabOrder = (orderId: number) =>
  post(`/order/${orderId}/grab`)

// 轮询待接单（替代 WebSocket）
export const getPendingOrder = () =>
  get('/dispatch/pending-order')

/** 上传认证文件（身份证/驾驶证/行驶证），返回可访问URL */
export const uploadAuthFile = (filePath: string, type: string) =>
  uploadFile<string>('/driver/upload', filePath, 'file', { type })

/** 提交司机认证资料 */
export const submitDriverAuth = (data: {
  idCardFrontUrl: string
  idCardBackUrl: string
  driverLicenseUrl: string
  vehicleLicenseUrl: string
  idCardNo: string
  drivingLicenseNo: string
  vehiclePlate: string
  vehicleBrand?: string
  vehicleModel?: string
  vehicleColor?: string
  vehicleYear?: number
}) => post('/driver/auth/submit', data)

/** 上报GPS轨迹点（行程中） */
export const addTrackPoint = (orderId: number, lng: number, lat: number, totalDistance = 0) =>
  post('/monitor/track/point', null, { params: { orderId, driverId: 0, lng, lat, totalDistance } })
