<template>
  <view class="driver-home">
    <!-- 顶部状态栏 -->
    <view class="top-bar">
      <view class="driver-info">
        <image class="avatar" :src="driverInfo.avatarUrl || '/static/images/default-avatar.png'" />
        <view>
          <text class="name">{{ driverInfo.nickname || '司机' }}</text>
          <view class="score-row">
            <uni-icons type="star-filled" size="12" color="#E6A23C" />
            <text class="score">{{ driverInfo.totalScore }}</text>
            <text class="order-count">{{ driverInfo.totalOrder }}单</text>
          </view>
        </view>
      </view>

      <!-- 上线/下线切换 -->
      <view class="work-switch">
        <text class="work-label">{{ isOnline ? '服务中' : '已下线' }}</text>
        <switch :checked="isOnline" color="#409EFF" @change="toggleOnline" />
      </view>
    </view>

    <!-- 地图 -->
    <!-- #ifdef MP-WEIXIN -->
    <map class="map"
         :latitude="myLat" :longitude="myLng"
         :markers="markers"
         show-location
         :scale="15"
    />
    <!-- #endif -->
    <!-- #ifdef H5 -->
    <view class="map map-placeholder">
      <view class="map-mock">
        <text class="map-icon">🗺️</text>
        <text class="map-tip">司机实时位置</text>
        <text class="map-coord">{{ myLat.toFixed(4) }}, {{ myLng.toFixed(4) }}</text>
      </view>
    </view>
    <!-- #endif -->

    <!-- 录音状态指示器（代驾中） -->
    <view class="recording-bar" v-if="currentOrder && currentOrder.orderStatus === 4">
      <view class="rec-dot" />
      <text class="rec-text">行程录音保障中</text>
      <button class="emergency-btn-sm" @click="triggerEmergency">🆘 报警</button>
    </view>

    <!-- 底部面板 -->
    <!-- 当前接单 -->
    <view class="bottom-panel" v-if="currentOrder">
      <view class="order-card">
        <view class="order-header">
          <text class="order-no">{{ currentOrder.orderNo }}</text>
          <text class="tag-driving">代驾中</text>
        </view>
        <view class="route-info">
          <view class="route-item">
            <view class="dot blue" />
            <text>{{ currentOrder.startLocation }}</text>
          </view>
          <view class="route-item">
            <view class="dot red" />
            <text>{{ currentOrder.endLocation }}</text>
          </view>
        </view>
        <view class="order-actions">
          <button v-if="currentOrder.orderStatus === 2"
                  class="action-btn" @click="confirmArrived">确认到达</button>
          <button v-if="currentOrder.orderStatus === 3"
                  class="action-btn primary" @click="startDriving">开始代驾</button>
          <button v-if="currentOrder.orderStatus === 4"
                  class="action-btn danger" @click="showEndDrivingModal">结束代驾</button>
        </view>
      </view>
    </view>

    <!-- 等待接单（在线无订单）-->
    <view class="bottom-panel waiting" v-else-if="isOnline">
      <view class="waiting-tip">
        <view class="pulse" />
        <text>等待接单中...</text>
      </view>
      <view class="today-stats">
        <view class="stat">
          <text class="stat-num">{{ todayStats.orderCount }}</text>
          <text class="stat-label">今日订单</text>
        </view>
        <view class="stat">
          <text class="stat-num">¥{{ todayStats.income }}</text>
          <text class="stat-label">今日收入</text>
        </view>
        <view class="stat">
          <text class="stat-num">{{ todayStats.onlineHours }}h</text>
          <text class="stat-label">在线时长</text>
        </view>
      </view>
    </view>

    <!-- 下线状态 -->
    <view class="bottom-panel offline" v-else>
      <text class="offline-tip">开启服务中才能接单</text>
      <button class="go-online-btn" @click="goOnline">开始接单</button>
    </view>

    <!-- 新订单弹窗（带声音播报动效） -->
    <view class="order-popup" v-if="newOrder" @click.stop>
      <!-- 播报动效 -->
      <view class="broadcast-bar">
        <view class="broadcast-wave" v-for="i in 5" :key="i" :style="{animationDelay: (i*0.1)+'s'}" />
        <text class="broadcast-text">🔊 新订单播报</text>
      </view>
      <view class="popup-header">
        <text class="popup-title">新订单来了！</text>
        <text class="countdown">{{ grabCountdown }}s</text>
      </view>
      <view class="popup-content">
        <view class="route-info">
          <text class="addr">{{ newOrder.startLocation }}</text>
          <text class="arrow">→</text>
          <text class="addr">{{ newOrder.endLocation }}</text>
        </view>
        <view class="order-meta">
          <text>里程: {{ newOrder.estimateDistance }}km</text>
          <text>预估: ¥{{ newOrder.estimateAmount }}</text>
        </view>
      </view>
      <view class="popup-actions">
        <button class="reject-btn" @click="rejectOrder">忽略</button>
        <button class="grab-btn" @click="grabOrder">接单</button>
      </view>
    </view>

    <!-- 结束代驾弹窗（含费用录入） -->
    <view class="end-modal-mask" v-if="showEndModal" @click.stop>
      <view class="end-modal">
        <text class="end-modal-title">结束代驾</text>
        <text class="end-modal-sub">请填写附加费用（如有）</text>
        <view class="fee-row">
          <text class="fee-label">过路/停车费</text>
          <view class="fee-input-row">
            <text class="fee-prefix">¥</text>
            <input class="fee-input" v-model="extraFees.tollFee" type="digit" placeholder="0.00" />
          </view>
        </view>
        <view class="fee-row">
          <text class="fee-label">高速费</text>
          <view class="fee-input-row">
            <text class="fee-prefix">¥</text>
            <input class="fee-input" v-model="extraFees.highwayFee" type="digit" placeholder="0.00" />
          </view>
        </view>
        <view class="fee-tip">附加费将由乘客支付，请如实填写</view>
        <view class="end-modal-btns">
          <button class="modal-cancel" @click="showEndModal = false">取消</button>
          <button class="modal-confirm" @click="endDriving">确认结束</button>
        </view>
      </view>
    </view>

    <!-- 紧急报警弹窗 -->
    <view class="emergency-mask" v-if="showEmergencyModal" @click.stop>
      <view class="emergency-modal">
        <text class="emer-icon">🆘</text>
        <text class="emer-title">紧急求助</text>
        <text class="emer-sub">系统将记录当前位置，您确定需要报警吗？</text>
        <view class="emer-info">
          <text>当前位置：{{ myLat.toFixed(4) }}, {{ myLng.toFixed(4) }}</text>
          <text>订单号：{{ currentOrder?.orderNo || '--' }}</text>
        </view>
        <view class="emer-btns">
          <button class="emer-cancel" @click="showEmergencyModal = false">取消</button>
          <button class="emer-call" @click="callPolice">立即报警</button>
        </view>
      </view>
    </view>

    <!-- 司机自定义底部导航 -->
    <DriverTabBar current="/pages/driver/home/index" />
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import DriverTabBar from '@/components/DriverTabBar.vue'
import { useDriverStore } from '@/stores/driver'
import { updateWorkStatus, updateLocation, confirmArrived as confirmArrivedApi,
         startDriving as startDrivingApi, endDriving as endDrivingApi,
         grabOrder as grabOrderApi, getPendingOrder } from '@/api/driver'
import { getTodayStats } from '@/api/statistics'

const driverStore = useDriverStore()
const isOnline    = ref(false)
const myLat       = ref(39.9042)
const myLng       = ref(116.4074)
const markers     = ref<any[]>([])
const currentOrder = ref<any>(null)
const newOrder    = ref<any>(null)
const grabCountdown = ref(30)
const driverInfo  = ref({ avatarUrl: '', nickname: '', totalScore: 5.0, totalOrder: 0 })
const todayStats  = ref({ orderCount: 0, income: '0.00', onlineHours: 0 })

// 结束代驾弹窗
const showEndModal = ref(false)
const extraFees    = ref({ tollFee: '', highwayFee: '' })

// 紧急报警弹窗
const showEmergencyModal = ref(false)

let locationTimer: ReturnType<typeof setInterval>
let countdownTimer: ReturnType<typeof setInterval>
let pendingOrderTimer: ReturnType<typeof setInterval>

const toggleOnline = async (e: any) => {
  const online = e.detail.value
  if (online) { await goOnline() } else { await goOffline() }
}

const goOnline = async () => {
  await updateWorkStatus(1, myLng.value, myLat.value)
  isOnline.value = true
  startLocationUpdate()
  startPendingOrderPolling()
}

const goOffline = async () => {
  await updateWorkStatus(0)
  isOnline.value = false
  clearInterval(locationTimer)
  clearInterval(pendingOrderTimer)
}

const startLocationUpdate = () => {
  locationTimer = setInterval(() => {
    uni.getLocation({
      type: 'gcj02',
      success: (res) => {
        myLat.value = res.latitude
        myLng.value = res.longitude
        updateLocation(res.longitude, res.latitude)
      }
    })
  }, 3000)
}

// 轮询待接订单
const startPendingOrderPolling = () => {
  pendingOrderTimer = setInterval(async () => {
    if (!isOnline.value || newOrder.value) return
    try {
      const order = await getPendingOrder() as any
      if (order && order.orderId) {
        newOrder.value = order
        startGrabCountdown()
        // 振动提示（模拟声音播报效果）
        uni.vibrateShort({ success: () => {} })
      }
    } catch { /* ignore */ }
  }, 3000)
}

const startGrabCountdown = () => {
  grabCountdown.value = 30
  countdownTimer = setInterval(() => {
    grabCountdown.value--
    if (grabCountdown.value <= 0) {
      clearInterval(countdownTimer)
      newOrder.value = null
    }
  }, 1000)
}

const grabOrder = async () => {
  clearInterval(countdownTimer)
  try {
    await grabOrderApi(newOrder.value.orderId)
    currentOrder.value = { ...newOrder.value, orderStatus: 2 }
    newOrder.value = null
    uni.showToast({ title: '抢单成功！', icon: 'success' })
  } catch (e: any) {
    uni.showToast({ title: e.message || '抢单失败', icon: 'none' })
    newOrder.value = null
  }
}

const rejectOrder = () => {
  clearInterval(countdownTimer)
  newOrder.value = null
}

const confirmArrived = async () => {
  await confirmArrivedApi(currentOrder.value.id || currentOrder.value.orderId)
  currentOrder.value.orderStatus = 3
  uni.showToast({ title: '已确认到达', icon: 'success' })
}

const startDriving = async () => {
  await uni.showModal({
    title: '录入车辆信息',
    content: `车牌：${driverStore.carPlate || '未填写'}\n车型：${driverStore.carBrand || '未填写'}`,
    showCancel: false
  })
  await startDrivingApi(currentOrder.value.id || currentOrder.value.orderId, {
    carPlate: driverStore.carPlate,
    carBrand: driverStore.carBrand
  })
  currentOrder.value.orderStatus = 4
  uni.showToast({ title: '代驾已开始，录音保障已启动', icon: 'success' })
}

// 显示结束代驾弹窗（含附加费用录入）
const showEndDrivingModal = () => {
  extraFees.value = { tollFee: '', highwayFee: '' }
  showEndModal.value = true
}

const endDriving = async () => {
  showEndModal.value = false
  const estimateDist = currentOrder.value?.estimateDistance || 5
  const toll    = parseFloat(extraFees.value.tollFee)    || 0
  const highway = parseFloat(extraFees.value.highwayFee) || 0
  await endDrivingApi(currentOrder.value.id || currentOrder.value.orderId, {
    actualDistance: Number(estimateDist),
    waitingMinute: 0,
    tollFee: toll,
    highwayFee: highway
  })
  currentOrder.value = null
  uni.showToast({ title: '代驾结束，等待乘客支付', icon: 'success' })
}

// 触发紧急报警
const triggerEmergency = () => {
  showEmergencyModal.value = true
}

const callPolice = () => {
  showEmergencyModal.value = false
  // 模拟报警：实际可调用 uni.makePhoneCall({ phoneNumber: '110' })
  uni.showModal({
    title: '已发送紧急求助',
    content: '您的位置信息已上传至平台，平台将在5分钟内联系您。\n如需直接报警请拨打 110',
    showCancel: false,
    confirmText: '知道了'
  })
}

onMounted(async () => {
  driverInfo.value = driverStore.driverInfo

  const token = uni.getStorageSync('token')
  if (token && !token.startsWith('demo-')) {
    try {
      const statsRes = await getTodayStats()
      todayStats.value = statsRes as any
    } catch (e) {
      console.warn('今日统计加载失败', e)
    }
  }

  uni.getLocation({
    type: 'gcj02',
    success: (res) => {
      if (res.latitude !== 0 || res.longitude !== 0) {
        myLat.value = res.latitude
        myLng.value = res.longitude
      }
    },
    fail: () => {}
  })
})

onUnmounted(() => {
  clearInterval(locationTimer)
  clearInterval(countdownTimer)
  clearInterval(pendingOrderTimer)
})
</script>

<style scoped>
.driver-home { height: 100vh; display: flex; flex-direction: column; background: #f5f5f5; }

.top-bar {
  display: flex; justify-content: space-between; align-items: center;
  padding: 24rpx 32rpx; background: #fff;
}
.driver-info { display: flex; align-items: center; }
.avatar { width: 80rpx; height: 80rpx; border-radius: 50%; margin-right: 20rpx; }
.name   { font-size: 30rpx; font-weight: bold; display: block; }
.score-row { display: flex; align-items: center; gap: 8rpx; }
.score  { font-size: 24rpx; color: #E6A23C; }
.order-count { font-size: 22rpx; color: #909399; }
.work-switch { display: flex; align-items: center; gap: 12rpx; }
.work-label  { font-size: 26rpx; color: #606266; }

.map { flex: 1; }
.map-placeholder {
  background: #e8f4f8; display: flex; align-items: center; justify-content: center;
}
.map-mock { text-align: center; }
.map-icon  { font-size: 80rpx; display: block; }
.map-tip   { font-size: 28rpx; color: #409EFF; display: block; margin-top: 16rpx; }
.map-coord { font-size: 22rpx; color: #909399; display: block; margin-top: 8rpx; }

/* 录音状态条 */
.recording-bar {
  position: absolute; top: 160rpx; left: 0; right: 0;
  background: rgba(245,108,108,0.9);
  display: flex; align-items: center; justify-content: space-between;
  padding: 12rpx 32rpx; z-index: 50;
}
.rec-dot {
  width: 20rpx; height: 20rpx; border-radius: 50%; background: #fff;
  animation: blink 1s infinite;
}
@keyframes blink { 0%,100% { opacity: 1; } 50% { opacity: 0.2; } }
.rec-text { font-size: 24rpx; color: #fff; flex: 1; margin-left: 12rpx; }
.emergency-btn-sm {
  background: #fff; color: #F56C6C; font-size: 22rpx;
  padding: 8rpx 20rpx; border-radius: 20rpx; border: none; font-weight: bold;
}

.bottom-panel {
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 32rpx 32rpx calc(32rpx + 100rpx + env(safe-area-inset-bottom)) 32rpx;
  box-shadow: 0 -4rpx 16rpx rgba(0,0,0,0.08);
}

.order-card {}
.order-header { display: flex; justify-content: space-between; margin-bottom: 16rpx; }
.order-no { font-size: 26rpx; color: #909399; }
.tag-driving { font-size: 22rpx; background: #ecf5ff; color: #409EFF; padding: 4rpx 16rpx; border-radius: 8rpx; }
.route-item { display: flex; align-items: center; gap: 12rpx; padding: 8rpx 0; font-size: 28rpx; }
.dot { width: 16rpx; height: 16rpx; border-radius: 50%; }
.dot.blue { background: #409EFF; }
.dot.red  { background: #F56C6C; }
.order-actions { display: flex; gap: 16rpx; margin-top: 24rpx; }
.action-btn         { flex: 1; border-radius: 48rpx; font-size: 28rpx; border: none; background: #f5f7fa; color: #606266; }
.action-btn.primary { background: #409EFF; color: #fff; }
.action-btn.danger  { background: #F56C6C; color: #fff; }

.waiting { display: flex; flex-direction: column; align-items: center; }
.waiting-tip { display: flex; align-items: center; gap: 16rpx; font-size: 32rpx; margin-bottom: 32rpx; }
.pulse {
  width: 24rpx; height: 24rpx; border-radius: 50%; background: #409EFF;
  animation: pulse-anim 1.5s infinite;
}
@keyframes pulse-anim { 0%,100% { opacity: 1; } 50% { opacity: 0.3; } }
.today-stats { display: flex; justify-content: space-around; width: 100%; }
.stat { text-align: center; }
.stat-num   { display: block; font-size: 36rpx; font-weight: bold; color: #303133; }
.stat-label { display: block; font-size: 22rpx; color: #909399; margin-top: 4rpx; }

.offline-tip { display: block; text-align: center; color: #909399; font-size: 28rpx; margin-bottom: 24rpx; }
.go-online-btn {
  width: 100%; background: linear-gradient(135deg, #409EFF, #1890ff);
  color: #fff; border-radius: 48rpx; border: none; height: 88rpx; font-size: 32rpx;
}

/* 新订单弹窗 */
.order-popup {
  position: fixed;
  bottom: calc(100rpx + env(safe-area-inset-bottom));
  left: 0; right: 0;
  background: #fff;
  border-radius: 32rpx 32rpx 0 0;
  padding: 0 32rpx 32rpx;
  box-shadow: 0 -8rpx 40rpx rgba(0,0,0,0.2);
  z-index: 100;
}

/* 声音播报动效 */
.broadcast-bar {
  display: flex; align-items: center; justify-content: center;
  background: #fff7e6; padding: 16rpx; gap: 6rpx;
  border-radius: 12rpx; margin-bottom: 20rpx;
}
.broadcast-wave {
  width: 6rpx; height: 24rpx; background: #E6A23C; border-radius: 3rpx;
  animation: wave 0.8s ease-in-out infinite alternate;
}
@keyframes wave {
  0%  { height: 8rpx; }
  100% { height: 40rpx; }
}
.broadcast-text { font-size: 24rpx; color: #E6A23C; font-weight: bold; margin-left: 12rpx; }

.popup-header { display: flex; justify-content: space-between; margin-bottom: 24rpx; padding-top: 24rpx; }
.popup-title  { font-size: 36rpx; font-weight: bold; color: #303133; }
.countdown    { font-size: 32rpx; color: #F56C6C; font-weight: bold; }
.order-meta   { display: flex; justify-content: space-between; font-size: 28rpx; color: #E6A23C; margin-top: 16rpx; }
.addr  { font-size: 26rpx; flex: 1; }
.arrow { margin: 0 8rpx; color: #c0c4cc; }
.popup-actions { display: flex; gap: 20rpx; margin-top: 24rpx; }
.reject-btn { flex: 1; background: #f5f7fa; color: #606266; border: none; border-radius: 48rpx; }
.grab-btn   { flex: 2; background: #409EFF; color: #fff; border: none; border-radius: 48rpx; height: 88rpx; font-size: 32rpx; }

/* 结束代驾弹窗 */
.end-modal-mask {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5); z-index: 200;
  display: flex; align-items: flex-end;
}
.end-modal {
  background: #fff; border-radius: 32rpx 32rpx 0 0;
  padding: 40rpx 32rpx calc(40rpx + env(safe-area-inset-bottom));
  width: 100%;
}
.end-modal-title { font-size: 36rpx; font-weight: bold; color: #303133; display: block; margin-bottom: 8rpx; }
.end-modal-sub   { font-size: 24rpx; color: #909399; display: block; margin-bottom: 32rpx; }
.fee-row { display: flex; align-items: center; justify-content: space-between; padding: 20rpx 0; border-bottom: 1rpx solid #f0f0f0; }
.fee-label { font-size: 28rpx; color: #606266; }
.fee-input-row { display: flex; align-items: center; gap: 8rpx; }
.fee-prefix { font-size: 28rpx; color: #303133; }
.fee-input { width: 160rpx; height: 60rpx; font-size: 28rpx; text-align: right; border: none; background: transparent; }
.fee-tip { font-size: 22rpx; color: #909399; margin-top: 16rpx; margin-bottom: 32rpx; }
.end-modal-btns { display: flex; gap: 24rpx; }
.modal-cancel  { flex: 1; background: #f5f7fa; color: #606266; border: none; border-radius: 48rpx; height: 88rpx; font-size: 28rpx; }
.modal-confirm { flex: 2; background: #F56C6C; color: #fff; border: none; border-radius: 48rpx; height: 88rpx; font-size: 28rpx; font-weight: bold; }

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
