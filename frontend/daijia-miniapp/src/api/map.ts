import { post, get } from '@/utils/request'

export interface PlanRouteDTO {
  fromLng: number
  fromLat: number
  toLng: number
  toLat: number
}

/** 路线规划 */
export const planRoute = (dto: PlanRouteDTO) =>
  post<{
    distance: number
    duration: number
    polyline: number[][]
  }>('/map/route/plan', dto)

/** 预估费用 */
export const estimateFee = (params: { distance: number; duration: number }) =>
  get<{
    totalAmount: number
    payAmount: number
    baseFee: number
    distanceFee: number
    nightFee: number
  }>('/rules/estimate-fee', params)

/** 逆地址解析 */
export const reverseGeocode = (lng: number, lat: number) =>
  get<{ address: string; city: string; district: string }>(
    '/map/geocode/reverse', { lng, lat }
  )
