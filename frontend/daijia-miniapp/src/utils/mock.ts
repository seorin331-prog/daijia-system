/**
 * 演示模式 Mock 数据
 * 后端不可用时自动返回模拟数据，保证演示流程完整跑通
 */

// 共享演示状态（通过 storage 在乘客/司机两端共享）
const getState = (): any => {
  try { return JSON.parse(uni.getStorageSync('_demo') || '{}') } catch { return {} }
}
const setState = (u: any) => {
  try { uni.setStorageSync('_demo', JSON.stringify({ ...getState(), ...u })) } catch {}
}

export const resetDemo = () => {
  try { uni.removeStorageSync('_demo') } catch {}
}

const DEMO_ORDER_ID   = 10001
const DEMO_ORDER_NO   = 'DJ20260308' + DEMO_ORDER_ID
const DEMO_DRIVER_ID  = 2
const DEMO_PASSENGER_ID = 1

/** 根据 URL + method 返回 mock 数据，返回 undefined 表示无 mock */
export const mockResponse = (method: string, url: string, data?: any): any => {
  const p = url.split('?')[0]   // 去掉 query string

  // ── 认证 ──────────────────────────────────────────
  if (p.includes('/auth/passenger/wx-login') || p.includes('/auth/passenger/login')) {
    setState({ orderStatus: 0, payStatus: 0 })
    return { token: 'demo-p-' + Date.now(), userId: DEMO_PASSENGER_ID, nickName: '演示乘客', userType: 'passenger' }
  }
  if (p.includes('/auth/driver/wx-login') || p.includes('/auth/driver/login')) {
    return { token: 'demo-d-' + Date.now(), userId: DEMO_DRIVER_ID, nickName: '张师傅', authStatus: 1, workStatus: 0, userType: 'driver' }
  }

  // ── 地图 ──────────────────────────────────────────
  if (p.includes('/map/geocode/reverse') || p.includes('/geocode/reverse')) {
    const addr = ['深圳市南山区科技园南路', '深圳市福田区华强北', '深圳市罗湖区东门步行街', '深圳市宝安区西乡街道']
    return { address: addr[Math.floor(Math.random() * addr.length)], city: '深圳市', district: '南山区' }
  }
  if (p.includes('/map/route/plan') || p.includes('/route/plan')) {
    const s = data || {}
    const fromLng = s.fromLng || 114.165
    const fromLat = s.fromLat || 22.275
    const toLng   = s.toLng   || (fromLng + 0.08)
    const toLat   = s.toLat   || (fromLat + 0.05)
    return {
      distance: +(Math.random() * 8 + 3).toFixed(1),
      duration: Math.floor(Math.random() * 20 + 15),
      polyline: [
        [fromLng, fromLat],
        [fromLng + 0.02, fromLat + 0.015],
        [fromLng + 0.05, fromLat + 0.03],
        [toLng, toLat]
      ]
    }
  }
  if (p.includes('/rules/estimate') || p.includes('/estimate-fee')) {
    const dist = (data?.distance || 8)
    const fee = Math.max(30, +(dist * 3 + 5).toFixed(2))
    return { totalAmount: fee, payAmount: fee, baseFee: 30, distanceFee: +(fee - 30).toFixed(2), nightFee: 0 }
  }

  // ── 订单 ──────────────────────────────────────────
  if (p.includes('/order/create')) {
    setState({ orderStatus: 1, payStatus: 0, endLocation: data?.endLocation || '演示目的地',
               startLocation: data?.startLocation || '当前位置' })
    // 自动推进状态（模拟司机接单流程）
    setTimeout(() => setState({ orderStatus: 2 }), 6000)   // 6s 后司机接单
    setTimeout(() => setState({ orderStatus: 3 }), 14000)  // 14s 后司机到达
    setTimeout(() => setState({ orderStatus: 4 }), 20000)  // 20s 后开始代驾
    setTimeout(() => setState({ orderStatus: 5 }), 32000)  // 32s 后代驾完成
    return { id: DEMO_ORDER_ID, orderNo: DEMO_ORDER_NO }
  }

  // 富结构详情（等待页轮询）
  if (p.match(/\/order\/\d+\/detail$/)) {
    const s = getState()
    const st = s.orderStatus || 1
    const vo: any = {
      id: DEMO_ORDER_ID, orderNo: DEMO_ORDER_NO,
      orderStatus: st, payStatus: s.payStatus || 0,
      startLocation: s.startLocation || '深圳市南山区科技园南路',
      endLocation: s.endLocation || '深圳市福田区华强北',
      estimateAmount: 45.00, estimateDistance: 8.5
    }
    if (st >= 2) {
      vo.driverId  = DEMO_DRIVER_ID
      vo.driverLng = 114.175
      vo.driverLat = 22.285
      vo.driverInfo = { nickname: '张师傅', score: 4.9, totalOrder: 358,
                        carPlate: '粤B·88888', carBrand: '丰田凯美瑞', avatarUrl: '' }
    }
    if (st >= 4) { vo.carPlate = '粤B·88888'; vo.carBrand = '丰田凯美瑞' }
    if (st >= 5) {
      vo.actualAmount = 45.00; vo.actualDistance = 8.3
      vo.bill = { baseFee: 30, distanceFee: 13.50, waitingFee: 0,
                  longDistanceFee: 0, nightFee: 0, payAmount: 45.00, actualDistance: 8.3 }
    }
    return vo
  }

  // 基础详情
  if (p.match(/\/order\/\d+$/) && method === 'GET') {
    const s = getState()
    return { id: DEMO_ORDER_ID, orderNo: DEMO_ORDER_NO, orderStatus: s.orderStatus || 1,
             payStatus: s.payStatus || 0, startLocation: s.startLocation || '起点',
             endLocation: s.endLocation || '终点', estimateAmount: 45.00 }
  }

  // 发起支付
  if (p.match(/\/order\/\d+\/pay$/) && method === 'POST') {
    return { paySign: 'DEMO_SIGN_' + Date.now(), timeStamp: String(Date.now() / 1000 | 0),
             nonceStr: 'demo', packageStr: 'prepay_id=demo_' + Date.now(), signType: 'RSA' }
  }
  // 演示支付确认
  if (p.match(/\/order\/\d+\/demo-pay/)) {
    setState({ payStatus: 1 })
    return null
  }
  // 取消订单
  if (p.match(/\/order\/\d+\/cancel/)) {
    setState({ orderStatus: 6 })
    return null
  }
  // 乘客订单列表
  if (p.includes('/order/passenger/list')) {
    const s = getState()
    return { records: s.orderStatus ? [{ id: DEMO_ORDER_ID, orderNo: DEMO_ORDER_NO,
      orderStatus: s.orderStatus, startLocation: s.startLocation, endLocation: s.endLocation,
      estimateAmount: 45.00, createTime: new Date().toISOString() }] : [], total: s.orderStatus ? 1 : 0, current: 1, size: 10 }
  }

  // ── 司机端 ────────────────────────────────────────
  if (p.includes('/driver/status')) {
    const online = data?.workStatus === 1
    setState({ driverOnline: online })
    if (online) {
      // 4s 后推送演示订单
      setTimeout(() => {
        setState({ pendingOrder: {
          orderId: DEMO_ORDER_ID, orderNo: DEMO_ORDER_NO, id: DEMO_ORDER_ID,
          startLocation: '深圳市南山区科技园南路', endLocation: '深圳市福田区华强北',
          estimateDistance: 8.5, estimateAmount: 45.00
        }})
      }, 4000)
    } else {
      setState({ pendingOrder: null })
    }
    return null
  }
  if (p.includes('/driver/location')) { return null }
  if (p.includes('/driver/stats/today') || p.includes('/stats/today')) {
    return { orderCount: 5, income: '245.00', onlineHours: 3 }
  }

  // 轮询待接单
  if (p.includes('/dispatch/pending-order')) {
    const s = getState()
    if (s.pendingOrder && !s.demoOrderGrabbed) {
      const order = s.pendingOrder
      setState({ pendingOrder: null })
      return order
    }
    return null
  }

  // 司机抢单
  if (p.match(/\/order\/\d+\/grab/)) {
    setState({ demoOrderGrabbed: true, orderStatus: 2 })
    return true
  }
  // 确认到达
  if (p.match(/\/order\/\d+\/arrived/)) {
    setState({ orderStatus: 3 })
    return null
  }
  // 开始代驾
  if (p.match(/\/order\/\d+\/start-driving/)) {
    setState({ orderStatus: 4 })
    return null
  }
  // 结束代驾
  if (p.match(/\/order\/\d+\/end-driving/)) {
    setState({ orderStatus: 5 })
    return { baseFee: 30, distanceFee: 13.50, waitingFee: 0,
             longDistanceFee: 0, nightFee: 0, payAmount: 45.00, actualDistance: 8.3 }
  }
  // 司机订单列表
  if (p.includes('/order/driver/list')) {
    return { records: [], total: 0, current: 1, size: 10 }
  }

  // ── 评价 / 其他 ───────────────────────────────────
  if (p.includes('/comment') || p.includes('/bind-phone') || p.includes('/passenger/info')) {
    return null
  }

  return undefined  // 无 mock → 正常走网络
}
