import { post, get } from '@/utils/request'

export interface CreateOrderDTO {
  startLocation: string
  startLng: number
  startLat: number
  endLocation: string
  endLng: number
  endLat: number
  estimateDistance?: number
  estimateMinute?: number
  estimateAmount?: number
}

/** 创建订单 */
export const createOrder = (dto: CreateOrderDTO) =>
  post<{ id: number; orderNo: string }>('/order/create', dto)

/** 获取订单详情（基础） */
export const getOrderDetail = (orderId: number | string) =>
  get<any>(`/order/${orderId}`)

/** 获取订单详情（富结构：含账单+司机位置） */
export const getOrderDetailRich = (orderId: number | string) =>
  get<any>(`/order/${orderId}/detail`)

/** 乘客订单列表 */
export const getPassengerOrders = (page = 1, pageSize = 10) =>
  get<any>('/order/passenger/list', { page, pageSize })

/** 取消订单 */
export const cancelOrder = (orderId: number | string, reason: string) =>
  post(`/order/${orderId}/cancel`, { reason })

/** 乘客评价 */
export const commentOrder = (orderId: number | string, score: number, content: string) =>
  post(`/order/${orderId}/comment`, { score, content })

/** 发起支付：先创建支付记录，获取微信JSAPI参数（或沙箱模拟参数） */
export const payOrder = (orderId: number | string) =>
  post<any>(`/order/${orderId}/pay`)

/** 沙箱支付确认：触发支付服务的沙箱回调，完成支付→分账初始化的完整流程 */
export const sandboxPayConfirm = (orderId: number | string) =>
  post(`/payment/sandbox-callback?orderId=${orderId}`)

/** 演示支付确认（旧接口，仅更新订单状态，不走支付服务） */
export const demoPayOrder = (orderId: number | string) =>
  post(`/order/${orderId}/demo-pay`)
