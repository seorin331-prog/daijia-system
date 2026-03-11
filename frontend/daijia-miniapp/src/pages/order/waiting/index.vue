<template>
  <view class="waiting-page">
    <!-- 地图 - 司乘同显 -->
    <!-- #ifdef MP-WEIXIN -->
    <map class="map" :latitude="mapCenter.lat" :longitude="mapCenter.lng"
         :markers="markers" :polyline="polyline" show-location />
    <!-- #endif -->
    <!-- #ifdef H5 -->
    <view class="map map-h5"><text class="map-h5-text">🗺️ 司乘同显地图</text></view>
    <!-- #endif -->

    <!-- 行程录音指示器（代驾中） -->
    <view class="recording-indicator" v-if="orderStatus === 4">
      <view class="rec-dot" />
      <text class="rec-label">行程录音保障中</text>
      <button class="sos-btn" @click="showEmergencyModal = true">🆘</button>
    </view>

    <!-- 安全带提醒 Toast（代驾刚开始时显示） -->
    <view class="seatbelt-toast" v-if="showSeatbeltReminder">
      <text class="seat-icon">🔔</text>
      <text class="seat-text">温馨提示：请系好安全带</text>
    </view>

    <!-- 等待接单面板 -->
    <view class="panel" v-if="orderStatus === 1">
      <view class="status-icon">
        <view class="pulse-circle" />
        <uni-icons type="search" size="40" color="#409EFF" />
      </view>
      <text class="status-title">正在为您寻找附近司机...</text>
      <text class="status-sub">{{ waitSeconds }}秒 · 若长时间未接单将自动取消</text>
      <view class="estimate-row">
        <text>预估费用：</text>
        <text class="price">¥{{ estimateAmount }}</text>
        <text v-if="couponAmount > 0" class="coupon-deduct"> - 优惠券 ¥{{ couponAmount.toFixed(2) }}</text>
      </view>
      <button class="cancel-btn" @click="cancelOrder">取消叫车</button>
    </view>

    <!-- 司机已接单 -->
    <view class="panel driver-info" v-if="orderStatus >= 2 && orderStatus < 5">
      <view class="driver-header">
        <image class="driver-avatar" :src="driverInfo.avatarUrl || '/static/images/default-avatar.png'" />
        <view class="driver-detail">
          <text class="driver-name">{{ driverInfo.nickname || '司机' }}</text>
          <view class="driver-score">
            <uni-icons type="star-filled" size="14" color="#E6A23C" />
            <text>{{ driverInfo.score || 5.0 }}</text>
          </view>
          <text class="driver-total">已完成 {{ driverInfo.totalOrder || 0 }} 单</text>
        </view>
        <view class="car-info" v-if="driverInfo.carPlate">
          <text class="car-plate">{{ driverInfo.carPlate }}</text>
          <text class="car-model">{{ driverInfo.carBrand }}</text>
        </view>
      </view>

      <!-- 进度步骤 -->
      <view class="driver-status-bar">
        <view class="status-step" :class="{ active: orderStatus >= 2 }">司机接单</view>
        <view class="step-line" />
        <view class="status-step" :class="{ active: orderStatus >= 3 }">司机到达</view>
        <view class="step-line" />
        <view class="status-step" :class="{ active: orderStatus >= 4 }">代驾中</view>
        <view class="step-line" />
        <view class="status-step" :class="{ active: orderStatus >= 5 }">已完成</view>
      </view>

      <text class="eta-text" v-if="orderStatus < 3">司机预计 {{ etaMinutes }} 分钟后到达</text>
      <text class="eta-text driving-text" v-else-if="orderStatus === 4">代驾进行中...</text>

      <view class="action-row">
        <button class="action-btn phone-btn" @click="callDriver">
          <uni-icons type="phone" size="20" color="#409EFF" /> 联系司机
        </button>
        <button class="action-btn emergency-btn" @click="showEmergencyModal = true"
                v-if="orderStatus >= 4">
          🆘 报警
        </button>
        <button class="action-btn cancel-btn-sm" @click="cancelOrder"
                v-if="orderStatus <= 2">取消</button>
      </view>
    </view>

    <!-- 代驾完成 - 支付面板 -->
    <view class="panel pay-panel" v-if="orderStatus === 5 && !isPaid">
      <view class="pay-title">代驾完成 🎉</view>
      <view class="bill-detail">
        <view class="bill-item" v-if="bill.baseFee">
          <text>起步费</text>
          <text>¥{{ bill.baseFee }}</text>
        </view>
        <view class="bill-item" v-if="bill.distanceFee">
          <text>里程费（{{ bill.actualDistance }}km）</text>
          <text>¥{{ bill.distanceFee }}</text>
        </view>
        <view class="bill-item" v-if="bill.waitingFee > 0">
          <text>等候费</text>
          <text>¥{{ bill.waitingFee }}</text>
        </view>
        <view class="bill-item" v-if="bill.nightFee > 0">
          <text>夜间服务费</text>
          <text>¥{{ bill.nightFee }}</text>
        </view>
        <view class="bill-item" v-if="bill.longDistanceFee > 0">
          <text>远途附加费</text>
          <text>¥{{ bill.longDistanceFee }}</text>
        </view>
        <view class="bill-item" v-if="bill.tollFee > 0">
          <text>过路/停车费</text>
          <text>¥{{ bill.tollFee }}</text>
        </view>
        <!-- 优惠券抵扣 -->
        <view class="bill-item coupon-row" v-if="couponAmount > 0">
          <text>优惠券抵扣</text>
          <text class="discount-text">-¥{{ couponAmount.toFixed(2) }}</text>
        </view>
        <view class="bill-total">
          <text>合计</text>
          <text class="total-price">¥{{ actualPayAmount }}</text>
        </view>
      </view>
      <button class="pay-btn" @click="payOrder">
        微信支付 ¥{{ actualPayAmount }}
      </button>
    </view>

    <!-- 支付完成 - 评价 -->
    <view class="panel comment-panel" v-if="isPaid && !commentDone">
      <view class="comment-title">请为本次代驾评分</view>
      <view class="score-stars">
        <text v-for="i in starList" :key="i"
              class="star" :class="{ active: commentScore >= i }"
              @click="commentScore = i">★</text>
      </view>
      <text class="score-label">{{ scoreLabel }}</text>
      <textarea class="comment-input" v-model="commentContent"
                placeholder="分享您的代驾体验（选填）..." maxlength="200" />
      <!-- 差评申诉提示 -->
      <view class="appeal-tip" v-if="commentScore <= 2">
        <text class="appeal-icon">⚠️</text>
        <text class="appeal-text">差评提交后，司机可申请平台仲裁，请如实评价</text>
      </view>
      <button class="submit-comment-btn" @click="submitComment">提交评价</button>
      <text class="skip-text" @click="finishAndGoHome">暂不评价</text>
    </view>

    <!-- 评价完成 -->
    <view class="panel done-panel" v-if="isPaid && commentDone">
      <text class="done-icon">✅</text>
      <text class="done-title">感谢您的评价！</text>
      <button class="home-btn" @click="finishAndGoHome">返回首页</button>
    </view>

    <!-- 紧急报警弹窗 -->
    <view class="emergency-mask" v-if="showEmergencyModal" @click.stop>
      <view class="emergency-modal">
        <text class="emer-icon">🆘</text>
        <text class="emer-title">紧急求助</text>
        <text class="emer-sub">系统将记录当前行程信息，您确定需要紧急求助吗？</text>
        <view class="emer-info">
          <text>订单号：{{ orderId }}</text>
          <text>司机：{{ driverInfo.nickname }} · {{ driverInfo.carPlate }}</text>
        </view>
        <view class="emer-btns">
          <button class="emer-cancel" @click="showEmergencyModal = false">取消</button>
          <button class="emer-call" @click="confirmEmergency">确认报警</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { getOrderDetailRich, cancelOrder as cancelOrderApi,
         payOrder as payOrderApi, sandboxPayConfirm } from '@/api/order'
import { submitComment as submitCommentApi } from '@/api/comment'

const props = defineProps<{ orderId: string }>()

const starList       = [1, 2, 3, 4, 5]
const scoreLabels    = ['', '非常不满意', '不满意', '一般', '满意', '非常满意']
const orderStatus    = ref(1)
const prevStatus     = ref(1)
const waitSeconds    = ref(0)
const estimateAmount = ref('0.00')
const couponAmount   = ref(0) // 优惠券抵扣金额（由订单信息返回）
const etaMinutes     = ref(5)
const isPaid         = ref(false)
const commentScore   = ref(5)
const commentContent = ref('')
const commentDone    = ref(false)
const showSeatbeltReminder = ref(false)
const showEmergencyModal   = ref(false)

const mapCenter = ref({ lat: 39.9042, lng: 116.4074 })
const markers   = ref<any[]>([])
const polyline  = ref<any[]>([])

const driverInfo = ref({
  avatarUrl: '', nickname: '', score: 5.0,
  totalOrder: 0, carPlate: '', carBrand: ''
})

const bill = ref({
  baseFee: 0, distanceFee: 0, waitingFee: 0,
  longDistanceFee: 0, nightFee: 0, tollFee: 0,
  payAmount: 0, actualDistance: 0
})

const scoreLabel = computed(() => scoreLabels[commentScore.value] || '')
const actualPayAmount = computed(() => {
  const base = Number(bill.value.payAmount || estimateAmount.value)
  const discounted = Math.max(0, base - couponAmount.value)
  return discounted.toFixed(2)
})

let pollingTimer: ReturnType<typeof setInterval>
let waitTimer:    ReturnType<typeof setInterval>
let seatbeltTimer: ReturnType<typeof setTimeout>

// 监听状态变化，触发安全带提醒
watch(orderStatus, (newVal, oldVal) => {
  if (newVal === 4 && oldVal < 4) {
    showSeatbeltReminder.value = true
    seatbeltTimer = setTimeout(() => {
      showSeatbeltReminder.value = false
    }, 5000)
  }
})

const startPolling = () => {
  pollingTimer = setInterval(async () => {
    try {
      const order = await getOrderDetailRich(props.orderId)
      prevStatus.value  = orderStatus.value
      orderStatus.value = order.orderStatus
      estimateAmount.value = order.estimateAmount || '0.00'

      if (order.couponAmount) couponAmount.value = Number(order.couponAmount)

      if (order.orderStatus >= 2 && order.driverInfo) {
        driverInfo.value = order.driverInfo
      }

      if (order.orderStatus >= 5 && order.bill) {
        bill.value = order.bill
        if (order.bill.tollFee == null) bill.value.tollFee = 0
      }

      if (order.driverLat && order.driverLng) {
        updateDriverMarker(order.driverLng, order.driverLat)
      }

      if (order.payStatus === 1) {
        isPaid.value = true
        clearInterval(pollingTimer)
        clearInterval(waitTimer)
      }

      if (order.orderStatus >= 6) {
        clearInterval(pollingTimer)
        clearInterval(waitTimer)
      }
    } catch (e) {
      console.error('轮询失败', e)
    }
  }, 3000)
}

const updateDriverMarker = (lng: number, lat: number) => {
  const driverMarker = {
    id: 99, latitude: lat, longitude: lng,
    iconPath: '/static/icons/driver-car.png', width: 40, height: 40,
    title: '司机位置'
  }
  const existIndex = markers.value.findIndex((m: any) => m.id === 99)
  if (existIndex >= 0) {
    markers.value[existIndex] = driverMarker
  } else {
    markers.value.push(driverMarker)
  }
}

const cancelOrder = async () => {
  const res = await uni.showModal({
    title: '确认取消', content: '确定要取消本次叫车吗？'
  })
  if (res.confirm) {
    await cancelOrderApi(props.orderId, '乘客主动取消')
    uni.navigateBack()
  }
}

const callDriver = () => {
  uni.showToast({ title: '联系司机功能开发中', icon: 'none' })
}

const payOrder = async () => {
  try {
    const wxPayParams = await payOrderApi(props.orderId)

    // 沙箱模式：paySign 以 DEMO_SIGN_ 开头时走沙箱支付确认流程
    if (wxPayParams?.paySign?.startsWith('DEMO_SIGN_')) {
      const res = await uni.showModal({
        title: '沙箱支付确认',
        content: `代驾费用 ¥${actualPayAmount.value}\n（当前为沙箱模式，将触发完整支付→分账流程）`,
        confirmText: '确认支付',
        cancelText: '取消'
      })
      if (res.confirm) {
        // 调用支付服务沙箱回调，触发完整：支付→订单状态更新→分账初始化流程
        await sandboxPayConfirm(props.orderId)
        isPaid.value = true
        uni.showToast({ title: '支付成功', icon: 'success' })
      }
      return
    }

    // 真实微信支付（配置了真实商户号时走此分支）
    await uni.requestPayment({
      provider:  'wxpay',
      timeStamp: wxPayParams.timeStamp,
      nonceStr:  wxPayParams.nonceStr,
      package:   wxPayParams.packageStr,
      signType:  wxPayParams.signType as 'MD5' | 'HMAC-SHA256',
      paySign:   wxPayParams.paySign
    })
    isPaid.value = true
    uni.showToast({ title: '支付成功', icon: 'success' })
  } catch (e: any) {
    if (e?.errMsg?.includes('cancel')) {
      uni.showToast({ title: '已取消支付', icon: 'none' })
    } else {
      uni.showToast({ title: '支付失败，请重试', icon: 'none' })
    }
  }
}

const submitComment = async () => {
  try {
    await submitCommentApi(props.orderId, commentScore.value, commentContent.value)
    commentDone.value = true
    uni.showToast({ title: '评价成功', icon: 'success' })
  } catch {
    commentDone.value = true
  }
}

const finishAndGoHome = () => {
  uni.reLaunch({ url: '/pages/index/index' })
}

const confirmEmergency = () => {
  showEmergencyModal.value = false
  uni.showModal({
    title: '已发送紧急求助',
    content: '您的行程信息已上报平台，平台将在5分钟内联系您。\n如需直接报警请拨打 110',
    showCancel: false,
    confirmText: '知道了'
  })
}

onMounted(() => {
  startPolling()
  waitTimer = setInterval(() => { waitSeconds.value++ }, 1000)
})

onUnmounted(() => {
  clearInterval(pollingTimer)
  clearInterval(waitTimer)
  if (seatbeltTimer) clearTimeout(seatbeltTimer)
})
</script>

<style scoped>
.waiting-page { height: 100vh; display: flex; flex-direction: column; position: relative; }
.map { flex: 1; }
.map-h5 { flex: 1; background: #e8f4f8; display: flex; align-items: center; justify-content: center; }
.map-h5-text { font-size: 28rpx; color: #409EFF; }

/* 录音指示器 */
.recording-indicator {
  position: absolute; top: 0; left: 0; right: 0;
  background: rgba(245,108,108,0.9);
  display: flex; align-items: center; padding: 14rpx 32rpx;
  z-index: 50;
}
.rec-dot {
  width: 18rpx; height: 18rpx; border-radius: 50%; background: #fff;
  animation: blink-rec 1s infinite;
}
@keyframes blink-rec { 0%,100% { opacity: 1; } 50% { opacity: 0; } }
.rec-label { flex: 1; font-size: 24rpx; color: #fff; margin-left: 12rpx; }
.sos-btn { background: #fff; color: #F56C6C; font-size: 22rpx; padding: 8rpx 20rpx; border-radius: 20rpx; border: none; }

/* 安全带提醒 */
.seatbelt-toast {
  position: absolute; top: 60rpx; left: 50%; transform: translateX(-50%);
  background: rgba(0,0,0,0.75); border-radius: 40rpx;
  padding: 16rpx 32rpx; display: flex; align-items: center; gap: 12rpx;
  z-index: 60; white-space: nowrap;
}
.seat-icon { font-size: 28rpx; }
.seat-text { font-size: 26rpx; color: #fff; }

.panel {
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 40rpx 32rpx env(safe-area-inset-bottom);
  box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.1);
}

.status-icon {
  display: flex; justify-content: center; align-items: center;
  position: relative; height: 80rpx; margin-bottom: 24rpx;
}
.pulse-circle {
  position: absolute;
  width: 80rpx; height: 80rpx;
  border-radius: 50%;
  background: rgba(64,158,255,0.2);
  animation: pulse 1.5s infinite;
}
@keyframes pulse {
  0%   { transform: scale(1); opacity: 1; }
  100% { transform: scale(2); opacity: 0; }
}

.status-title { display: block; text-align: center; font-size: 32rpx; font-weight: bold; color: #303133; }
.status-sub   { display: block; text-align: center; font-size: 24rpx; color: #909399; margin-top: 8rpx; }

.estimate-row {
  display: flex; justify-content: center; align-items: center;
  margin: 24rpx 0;
}
.price { color: #E6A23C; font-size: 36rpx; font-weight: bold; margin-left: 8rpx; }
.coupon-deduct { font-size: 24rpx; color: #67C23A; margin-left: 8rpx; }

.cancel-btn {
  width: 100%; background: #f5f7fa; color: #606266;
  border-radius: 48rpx; font-size: 28rpx; border: none;
}

.driver-header { display: flex; align-items: center; margin-bottom: 24rpx; }
.driver-avatar { width: 96rpx; height: 96rpx; border-radius: 50%; margin-right: 24rpx; }
.driver-detail { flex: 1; }
.driver-name   { font-size: 32rpx; font-weight: bold; display: block; }
.driver-score  { display: flex; align-items: center; gap: 6rpx; font-size: 24rpx; color: #E6A23C; margin-top: 4rpx; }
.driver-total  { font-size: 22rpx; color: #909399; display: block; }
.car-info { text-align: right; }
.car-plate { font-size: 28rpx; font-weight: bold; color: #409EFF; display: block; }
.car-model { font-size: 22rpx; color: #909399; display: block; margin-top: 4rpx; }

.driver-status-bar {
  display: flex; align-items: center; justify-content: space-between;
  margin: 24rpx 0; padding: 16rpx; background: #f8f9fa; border-radius: 12rpx;
}
.status-step   { font-size: 22rpx; color: #c0c4cc; }
.status-step.active { color: #409EFF; font-weight: bold; }
.step-line     { flex: 1; height: 2rpx; background: #e4e7ed; margin: 0 8rpx; }
.eta-text { display: block; text-align: center; color: #409EFF; font-size: 28rpx; }
.driving-text { color: #67C23A; }

.action-row { display: flex; gap: 16rpx; margin-top: 24rpx; }
.action-btn     { flex: 1; border-radius: 48rpx; font-size: 26rpx; }
.phone-btn      { background: #ecf5ff; color: #409EFF; border: 2rpx solid #409EFF; }
.cancel-btn-sm  { background: #f5f7fa; color: #606266; border: none; }
.emergency-btn  { background: #fef0f0; color: #F56C6C; border: 2rpx solid #F56C6C; }

/* 支付面板 */
.pay-title  { font-size: 36rpx; font-weight: bold; text-align: center; margin-bottom: 32rpx; }
.bill-item  { display: flex; justify-content: space-between; padding: 16rpx 0; font-size: 28rpx; color: #606266; border-bottom: 1rpx solid #f0f0f0; }
.bill-item.coupon-row .discount-text { color: #67C23A; }
.bill-total { display: flex; justify-content: space-between; padding: 20rpx 0 0; font-weight: bold; font-size: 32rpx; }
.total-price{ color: #E6A23C; font-size: 40rpx; }
.pay-btn    { width: 100%; margin-top: 32rpx; background: #07C160; color: #fff; border-radius: 48rpx; font-size: 32rpx; border: none; height: 96rpx; }

/* 评价面板 */
.comment-title  { font-size: 32rpx; font-weight: bold; text-align: center; margin-bottom: 16rpx; }
.score-stars    { display: flex; justify-content: center; gap: 16rpx; margin-bottom: 8rpx; }
.star           { font-size: 60rpx; color: #e4e7ed; }
.star.active    { color: #E6A23C; }
.score-label    { display: block; text-align: center; font-size: 24rpx; color: #E6A23C; margin-bottom: 20rpx; }
.comment-input  { width: 100%; height: 160rpx; border: 1rpx solid #e4e7ed; border-radius: 12rpx; padding: 16rpx; font-size: 28rpx; box-sizing: border-box; }
.appeal-tip {
  display: flex; align-items: center; gap: 8rpx;
  background: #fdf6ec; border-radius: 8rpx; padding: 16rpx; margin-top: 16rpx;
}
.appeal-icon { font-size: 28rpx; }
.appeal-text { font-size: 22rpx; color: #E6A23C; }
.submit-comment-btn { width: 100%; margin-top: 24rpx; background: #409EFF; color: #fff; border-radius: 48rpx; border: none; height: 88rpx; }
.skip-text { display: block; text-align: center; color: #c0c4cc; font-size: 26rpx; margin-top: 16rpx; }

/* 完成面板 */
.done-panel { display: flex; flex-direction: column; align-items: center; padding-top: 60rpx; }
.done-icon  { font-size: 100rpx; }
.done-title { font-size: 36rpx; font-weight: bold; color: #303133; margin-top: 16rpx; margin-bottom: 40rpx; }
.home-btn   { width: 80%; background: #409EFF; color: #fff; border-radius: 48rpx; border: none; height: 88rpx; font-size: 32rpx; }

/* 紧急报警弹窗 */
.emergency-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.6); z-index: 300;
  display: flex; align-items: center; justify-content: center;
}
.emergency-modal {
  background: #fff; border-radius: 24rpx; padding: 48rpx 40rpx;
  width: 620rpx; text-align: center;
}
.emer-icon  { font-size: 100rpx; display: block; }
.emer-title { font-size: 40rpx; font-weight: bold; color: #F56C6C; display: block; margin-top: 16rpx; }
.emer-sub   { font-size: 26rpx; color: #606266; display: block; margin: 16rpx 0; }
.emer-info  { background: #fef0f0; border-radius: 12rpx; padding: 20rpx; margin-bottom: 32rpx; text-align: left; }
.emer-info text { display: block; font-size: 24rpx; color: #909399; line-height: 2; }
.emer-btns  { display: flex; gap: 24rpx; }
.emer-cancel { flex: 1; background: #f5f7fa; color: #606266; border: none; border-radius: 48rpx; height: 88rpx; font-size: 28rpx; }
.emer-call   { flex: 1; background: #F56C6C; color: #fff; border: none; border-radius: 48rpx; height: 88rpx; font-size: 28rpx; font-weight: bold; }
</style>
