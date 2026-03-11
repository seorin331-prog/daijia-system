<template>
  <view class="profile-page">
    <view class="user-card">
      <view class="avatar">👤</view>
      <view class="user-info">
        <text class="nickname">未登录用户</text>
        <text class="phone">点击登录</text>
      </view>
    </view>

    <view class="menu-group">
      <view class="menu-item" @click="uni.navigateTo({url:'/pages/order/list/index'})">
        <text class="menu-icon">📋</text>
        <text class="menu-label">我的订单</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="uni.navigateTo({url:'/pages/driver/auth/index'})">
        <text class="menu-icon">🪪</text>
        <text class="menu-label">司机认证</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="menu-icon">🔔</text>
        <text class="menu-label">消息通知</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item">
        <text class="menu-icon">⚙️</text>
        <text class="menu-label">设置</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <button class="login-btn" @click="uni.navigateTo({url:'/pages/login/index'})">
      立即登录 / 切换角色
    </button>
  </view>
</template>

<script setup lang="ts">
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()
</script>

<style scoped>
.profile-page { background: #f5f5f5; min-height: 100vh; }
.user-card { background: #409EFF; padding: 60rpx 32rpx 48rpx; display: flex; align-items: center; }
.avatar { font-size: 80rpx; width: 120rpx; height: 120rpx; background: rgba(255,255,255,0.2); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin-right: 32rpx; }
.user-info { flex: 1; }
.nickname { font-size: 36rpx; font-weight: bold; color: #fff; display: block; }
.phone { font-size: 26rpx; color: rgba(255,255,255,0.7); display: block; margin-top: 8rpx; }
.menu-group { background: #fff; margin: 24rpx; border-radius: 16rpx; overflow: hidden; }
.menu-item { display: flex; align-items: center; padding: 32rpx; border-bottom: 1rpx solid #f0f0f0; }
.menu-item:last-child { border-bottom: none; }
.menu-icon { font-size: 36rpx; margin-right: 24rpx; }
.menu-label { flex: 1; font-size: 30rpx; color: #303133; }
.menu-arrow { font-size: 36rpx; color: #c0c4cc; }
.login-btn { margin: 0 24rpx; background: #409EFF; color: #fff; border-radius: 48rpx; border: none; height: 96rpx; font-size: 34rpx; font-weight: bold; }
</style>
