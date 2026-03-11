<template>
  <view class="detail-page">
    <!-- 加载中 -->
    <view class="loading-view" v-if="loading">
      <text class="loading-text">加载中...</text>
    </view>

    <block v-else>
      <!-- 订单状态头 -->
      <view class="status-header" :class="statusColor">
        <text class="status-icon-large">{{ statusIcon }}</text>
        <text class="status-text">{{ statusText }}</text>
        <text class="order-no">订单号：{{ order.orderNo }}</text>
      </view>

      <!-- 司机信息（已完成订单才显示） -->
      <view class="section" v-if="order.driverInfo">
        <text class="section-title">代驾司机</text>
        <view class="driver-row">
          <image class="driver-avatar" :src="order.driverInfo.avatarUrl || '/static/images/default-avatar.png'" />
          <view class="driver-meta">
            <text class="driver-name">{{ order.driverInfo.nickname }}</text>
            <view class="driver-score-row">
              <text class="star-icon">⭐</text>
              <text class="score-val">{{ order.driverInfo.score || 5.0 }}</text>
              <text class="order-cnt">· 已接 {{ order.driverInfo.totalOrder || 0 }} 单</text>
            </view>
            <view class="car-tag" v-if="order.carPlate">
              <text>{{ order.carPlate }} · {{ order.carBrand }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 行程信息 -->
      <view class="section">
        <text class="section-title">行程详情</text>
        <view class="route-display">
          <view class="route-point start">
            <view class="point-dot blue-dot" />
            <view class="point-info">
              <text class="point-label">出发地</text>
              <text class="point-addr">{{ order.startLocation || '--' }}</text>
            </view>
          </view>
          <view class="route-line" />
          <view class="route-point end">
            <view class="point-dot red-dot" />
            <view class="point-info">
              <text class="point-label">目的地</text>
              <text class="point-addr">{{ order.endLocation || '--' }}</text>
            </view>
          </view>
        </view>
        <view class="trip-stats">
          <view class="trip-stat">
            <text class="trip-num">{{ order.bill?.actualDistance || order.estimateDistance || '--' }}</text>
            <text class="trip-unit">km</text>
            <text class="trip-label">行程里程</text>
          </view>
          <view class="stat-divider" />
          <view class="trip-stat">
            <text class="trip-num">{{ order.estimateMinute || '--' }}</text>
            <text class="trip-unit">分钟</text>
            <text class="trip-label">行程时长</text>
          </view>
          <view class="stat-divider" />
          <view class="trip-stat">
            <text class="trip-num price-num">{{ order.bill?.payAmount || order.estimateAmount || '--' }}</text>
            <text class="trip-unit">元</text>
            <text class="trip-label">实付费用</text>
          </view>
        </view>
      </view>

      <!-- 费用明细 -->
      <view class="section" v-if="order.bill">
        <text class="section-title">费用明细</text>
        <view class="bill-list">
          <view class="bill-row" v-if="order.bill.baseFee">
            <text class="bill-name">起步费</text>
            <text class="bill-amount">¥{{ order.bill.baseFee }}</text>
          </view>
          <view class="bill-row" v-if="order.bill.distanceFee">
            <text class="bill-name">里程费（{{ order.bill.actualDistance }}km）</text>
            <text class="bill-amount">¥{{ order.bill.distanceFee }}</text>
          </view>
          <view class="bill-row" v-if="order.bill.waitingFee > 0">
            <text class="bill-name">等候费</text>
            <text class="bill-amount">¥{{ order.bill.waitingFee }}</text>
          </view>
          <view class="bill-row" v-if="order.bill.nightFee > 0">
            <text class="bill-name">夜间服务费</text>
            <text class="bill-amount">¥{{ order.bill.nightFee }}</text>
          </view>
          <view class="bill-row" v-if="order.bill.longDistanceFee > 0">
            <text class="bill-name">远途附加费</text>
            <text class="bill-amount">¥{{ order.bill.longDistanceFee }}</text>
          </view>
          <view class="bill-row" v-if="order.bill.tollFee > 0">
            <text class="bill-name">过路/停车费</text>
            <text class="bill-amount">¥{{ order.bill.tollFee }}</text>
          </view>
          <view class="bill-divider" />
          <!-- 利润分配 -->
          <view class="bill-row profit-row" v-if="order.bill.driverProfit">
            <text class="bill-name profit-label">司机收益（{{ order.bill.profitRate || 80 }}%）</text>
            <text class="bill-amount profit-val">¥{{ order.bill.driverProfit }}</text>
          </view>
          <view class="bill-row profit-row" v-if="order.bill.platformFee">
            <text class="bill-name profit-label">平台服务费</text>
            <text class="bill-amount profit-val">¥{{ order.bill.platformFee }}</text>
          </view>
          <view class="bill-row total-row">
            <text class="bill-name total-label">合计</text>
            <text class="bill-amount total-amount">¥{{ order.bill.payAmount }}</text>
          </view>
        </view>
      </view>

      <!-- 订单信息 -->
      <view class="section">
        <text class="section-title">订单信息</text>
        <view class="info-row">
          <text class="info-key">订单号</text>
          <text class="info-val">{{ order.orderNo }}</text>
        </view>
        <view class="info-row">
          <text class="info-key">下单时间</text>
          <text class="info-val">{{ formatTime(order.createTime) }}</text>
        </view>
        <view class="info-row">
          <text class="info-key">支付方式</text>
          <text class="info-val">微信支付</text>
        </view>
        <view class="info-row" v-if="order.payTime">
          <text class="info-key">支付时间</text>
          <text class="info-val">{{ formatTime(order.payTime) }}</text>
        </view>
      </view>

      <!-- 操作按钮 -->
      <view class="action-area">
        <button class="back-btn" @click="uni.navigateBack()">返回列表</button>
      </view>
    </block>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getOrderDetailRich } from '@/api/order'

const orderId = ref('')
const loading = ref(true)
const order   = ref<any>({})

const STATUS_MAP: Record<number, { text: string; icon: string; color: string }> = {
  1: { text: '等待接单', icon: '⏳', color: 'status-waiting' },
  2: { text: '司机接单', icon: '🚗', color: 'status-active' },
  3: { text: '司机到达', icon: '📍', color: 'status-active' },
  4: { text: '代驾中',   icon: '🚙', color: 'status-driving' },
  5: { text: '待支付',   icon: '💳', color: 'status-pay' },
  6: { text: '已完成',   icon: '✅', color: 'status-done' },
  7: { text: '已取消',   icon: '❌', color: 'status-cancel' },
}

const statusText  = computed(() => STATUS_MAP[order.value.orderStatus]?.text || '处理中')
const statusIcon  = computed(() => STATUS_MAP[order.value.orderStatus]?.icon || '⏳')
const statusColor = computed(() => STATUS_MAP[order.value.orderStatus]?.color || 'status-waiting')

const formatTime = (t: string) => {
  if (!t) return '--'
  return t.replace('T', ' ').slice(0, 16)
}

onMounted(async () => {
  const pages = getCurrentPages()
  const page  = pages[pages.length - 1] as any
  orderId.value = page.options?.orderId || ''

  if (!orderId.value) { loading.value = false; return }

  try {
    const res = await getOrderDetailRich(orderId.value)
    order.value = res
    // 模拟利润分配（若后端未返回）
    if (order.value.bill && !order.value.bill.driverProfit) {
      const total = Number(order.value.bill.payAmount) || 0
      order.value.bill.driverProfit = (total * 0.8).toFixed(2)
      order.value.bill.platformFee  = (total * 0.2).toFixed(2)
      order.value.bill.profitRate   = 80
    }
  } catch (e) {
    // 失败时使用 page options 中的基本信息
    order.value = {
      orderNo: orderId.value,
      orderStatus: 6,
      startLocation: '--',
      endLocation: '--',
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.detail-page { background: #f5f5f5; min-height: 100vh; }

.loading-view { display: flex; justify-content: center; align-items: center; height: 300rpx; }
.loading-text { font-size: 28rpx; color: #909399; }

/* 状态头 */
.status-header { padding: 60rpx 32rpx 40rpx; text-align: center; }
.status-done   { background: linear-gradient(135deg, #67C23A, #52a31d); }
.status-active { background: linear-gradient(135deg, #409EFF, #1890ff); }
.status-driving{ background: linear-gradient(135deg, #E6A23C, #d48806); }
.status-pay    { background: linear-gradient(135deg, #F56C6C, #e63946); }
.status-waiting{ background: linear-gradient(135deg, #909399, #606266); }
.status-cancel { background: linear-gradient(135deg, #c0c4cc, #909399); }
.status-icon-large { font-size: 80rpx; display: block; }
.status-text { font-size: 36rpx; font-weight: bold; color: #fff; display: block; margin-top: 16rpx; }
.order-no { font-size: 22rpx; color: rgba(255,255,255,0.7); display: block; margin-top: 12rpx; }

/* 分区 */
.section { background: #fff; margin: 16rpx; border-radius: 16rpx; padding: 32rpx; }
.section-title { font-size: 28rpx; font-weight: bold; color: #303133; display: block; margin-bottom: 24rpx; border-left: 6rpx solid #409EFF; padding-left: 16rpx; }

/* 司机信息 */
.driver-row { display: flex; align-items: center; }
.driver-avatar { width: 100rpx; height: 100rpx; border-radius: 50%; margin-right: 24rpx; }
.driver-meta { flex: 1; }
.driver-name { font-size: 32rpx; font-weight: bold; color: #303133; display: block; }
.driver-score-row { display: flex; align-items: center; gap: 6rpx; margin-top: 6rpx; }
.star-icon { font-size: 22rpx; }
.score-val { font-size: 26rpx; color: #E6A23C; font-weight: bold; }
.order-cnt { font-size: 22rpx; color: #909399; }
.car-tag { margin-top: 8rpx; display: inline-block; background: #ecf5ff; color: #409EFF; font-size: 22rpx; padding: 4rpx 16rpx; border-radius: 8rpx; }

/* 路线显示 */
.route-display { margin-bottom: 24rpx; }
.route-point { display: flex; align-items: flex-start; }
.point-dot { width: 20rpx; height: 20rpx; border-radius: 50%; margin-top: 8rpx; margin-right: 16rpx; flex-shrink: 0; }
.blue-dot { background: #409EFF; }
.red-dot  { background: #F56C6C; }
.point-info { flex: 1; padding-bottom: 16rpx; }
.point-label { font-size: 22rpx; color: #909399; display: block; }
.point-addr  { font-size: 28rpx; color: #303133; display: block; margin-top: 4rpx; }
.route-line { width: 2rpx; height: 32rpx; background: #e4e7ed; margin-left: 9rpx; }

/* 行程统计 */
.trip-stats { display: flex; background: #f8f9fa; border-radius: 12rpx; padding: 24rpx 0; }
.trip-stat  { flex: 1; text-align: center; }
.trip-num   { font-size: 40rpx; font-weight: bold; color: #303133; display: block; }
.price-num  { color: #E6A23C; }
.trip-unit  { font-size: 22rpx; color: #909399; }
.trip-label { font-size: 22rpx; color: #909399; display: block; margin-top: 4rpx; }
.stat-divider { width: 1rpx; background: #e4e7ed; }

/* 账单 */
.bill-list {}
.bill-row { display: flex; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0; }
.bill-row:last-child { border-bottom: none; }
.bill-name   { font-size: 28rpx; color: #606266; }
.bill-amount { font-size: 28rpx; color: #303133; }
.bill-divider { height: 1rpx; background: #e4e7ed; margin: 8rpx 0; }
.profit-row .profit-label { font-size: 24rpx; color: #909399; }
.profit-row .profit-val   { font-size: 24rpx; color: #909399; }
.total-row .total-label   { font-size: 32rpx; font-weight: bold; color: #303133; }
.total-row .total-amount  { font-size: 36rpx; font-weight: bold; color: #E6A23C; }

/* 订单信息 */
.info-row { display: flex; justify-content: space-between; padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0; }
.info-row:last-child { border-bottom: none; }
.info-key { font-size: 28rpx; color: #909399; }
.info-val { font-size: 28rpx; color: #303133; }

/* 操作区 */
.action-area { padding: 24rpx 32rpx 40rpx; }
.back-btn { background: #fff; color: #409EFF; border: 2rpx solid #409EFF; border-radius: 48rpx; height: 88rpx; font-size: 32rpx; }
</style>
