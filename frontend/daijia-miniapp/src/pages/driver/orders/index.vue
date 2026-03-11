<template>
  <view class="page">
    <view class="header"><text class="title">接单记录</text></view>
    <view class="empty" v-if="orders.length === 0">
      <text class="empty-icon">📋</text>
      <text class="empty-text">暂无接单记录</text>
    </view>
    <view class="card" v-for="o in orders" :key="o.id" @click="goDetail(o.id)">
      <view class="card-top">
        <text class="no">订单 #{{ o.id }}</text>
        <text class="status" :class="'s'+o.status">{{ o.statusText }}</text>
      </view>
      <view class="route">
        <view class="pt"><view class="dot blue"/><text>{{ o.start }}</text></view>
        <view class="pt"><view class="dot red"/><text>{{ o.end }}</text></view>
      </view>
      <view class="foot">
        <text class="amount">¥{{ o.amount }}</text>
        <text class="time">{{ o.time }}</text>
      </view>
    </view>
  </view>
  <DriverTabBar current="/pages/driver/orders/index" />
</template>

<script setup lang="ts">
import { ref } from 'vue'
import DriverTabBar from '@/components/DriverTabBar.vue'
const orders = ref([
  { id:'D20240001', status:5, statusText:'已完成', start:'北京西站', end:'国贸', amount:'58.00', time:'2024-01-15 20:30' },
  { id:'D20240002', status:5, statusText:'已完成', start:'三里屯',   end:'回龙观', amount:'72.00', time:'2024-01-14 22:10' },
])
const goDetail = (id: string) => uni.showToast({ title: '订单详情', icon: 'none' })
</script>

<style scoped>
.page { background:#f5f5f5; min-height:100vh; padding-bottom:120rpx; }
.header { background:#409EFF; padding:48rpx 32rpx 32rpx; }
.title { color:#fff; font-size:40rpx; font-weight:bold; }
.empty { text-align:center; padding:120rpx 0; }
.empty-icon { font-size:80rpx; display:block; }
.empty-text { font-size:28rpx; color:#909399; display:block; margin-top:24rpx; }
.card { background:#fff; margin:24rpx 24rpx 0; border-radius:16rpx; padding:32rpx; }
.card-top { display:flex; justify-content:space-between; margin-bottom:20rpx; }
.no { font-size:26rpx; color:#909399; }
.status { font-size:24rpx; padding:4rpx 16rpx; border-radius:8rpx; }
.s5 { background:#f0f9eb; color:#67c23a; }
.pt { display:flex; align-items:center; padding:6rpx 0; font-size:28rpx; }
.dot { width:14rpx; height:14rpx; border-radius:50%; margin-right:14rpx; flex-shrink:0; }
.blue { background:#409EFF; } .red { background:#F56C6C; }
.foot { display:flex; justify-content:space-between; margin-top:20rpx; padding-top:16rpx; border-top:1rpx solid #f0f0f0; }
.amount { font-size:32rpx; font-weight:bold; color:#E6A23C; }
.time { font-size:24rpx; color:#c0c4cc; }
</style>
