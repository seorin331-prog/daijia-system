<template>
  <view class="order-list-page">
    <view class="header">
      <text class="title">我的订单</text>
    </view>
    <view class="empty" v-if="orders.length === 0">
      <text class="empty-icon">📋</text>
      <text class="empty-text">暂无订单记录</text>
    </view>
    <view class="order-card" v-for="order in orders" :key="order.id"
          @click="goDetail(order.id)">
      <view class="card-header">
        <text class="order-no">订单 #{{ order.id }}</text>
        <text class="status" :class="'status-' + order.status">{{ order.statusText }}</text>
      </view>
      <view class="route">
        <view class="point">
          <view class="dot blue" /><text>{{ order.startLocation }}</text>
        </view>
        <view class="point">
          <view class="dot red" /><text>{{ order.endLocation }}</text>
        </view>
      </view>
      <view class="card-footer">
        <text class="amount">¥{{ order.amount }}</text>
        <text class="time">{{ order.createTime }}</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const orders = ref([
  { id: '20240001', status: 5, statusText: '已完成', startLocation: '北京西站', endLocation: '国贸', amount: '58.00', createTime: '2024-01-15 20:30' },
  { id: '20240002', status: 6, statusText: '已取消', startLocation: '三里屯', endLocation: '回龙观', amount: '0.00', createTime: '2024-01-14 18:00' },
])

const goDetail = (id: string) => {
  uni.navigateTo({ url: `/pages/order/detail/index?orderId=${id}` })
}
</script>

<style scoped>
.order-list-page { background: #f5f5f5; min-height: 100vh; padding-bottom: 40rpx; }
.header { background: #409EFF; padding: 48rpx 32rpx 32rpx; }
.title { color: #fff; font-size: 40rpx; font-weight: bold; }
.empty { text-align: center; padding: 120rpx 0; }
.empty-icon { font-size: 80rpx; display: block; }
.empty-text { font-size: 28rpx; color: #909399; display: block; margin-top: 24rpx; }
.order-card { background: #fff; margin: 24rpx 24rpx 0; border-radius: 16rpx; padding: 32rpx; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24rpx; }
.order-no { font-size: 26rpx; color: #909399; }
.status { font-size: 24rpx; padding: 6rpx 16rpx; border-radius: 8rpx; }
.status-5 { background: #f0f9eb; color: #67c23a; }
.status-6 { background: #f4f4f5; color: #909399; }
.route { margin-bottom: 24rpx; }
.point { display: flex; align-items: center; padding: 8rpx 0; font-size: 28rpx; color: #303133; }
.dot { width: 16rpx; height: 16rpx; border-radius: 50%; margin-right: 16rpx; flex-shrink: 0; }
.blue { background: #409EFF; }
.red { background: #F56C6C; }
.card-footer { display: flex; justify-content: space-between; border-top: 1rpx solid #f0f0f0; padding-top: 20rpx; }
.amount { font-size: 32rpx; font-weight: bold; color: #E6A23C; }
.time { font-size: 24rpx; color: #c0c4cc; }
</style>
