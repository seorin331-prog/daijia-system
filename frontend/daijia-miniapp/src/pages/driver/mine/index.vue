<template>
  <view class="page">
    <view class="user-card">
      <image class="avatar" :src="driverInfo.avatarUrl || '/static/images/default-avatar.png'" />
      <view class="info">
        <text class="name">{{ driverInfo.nickname || '司机用户' }}</text>
        <view class="score-row">
          <text class="score">⭐ {{ driverInfo.totalScore }}</text>
          <text class="order-cnt">{{ driverInfo.totalOrder }} 单</text>
        </view>
        <view class="auth-tag" :class="authClass">{{ authText }}</view>
      </view>
    </view>

    <view class="stats-row">
      <view class="stat"><text class="snum">{{ todayStats.orderCount }}</text><text class="slabel">今日接单</text></view>
      <view class="stat"><text class="snum">¥{{ todayStats.income }}</text><text class="slabel">今日收入</text></view>
      <view class="stat"><text class="snum">{{ todayStats.onlineHours }}h</text><text class="slabel">在线时长</text></view>
    </view>

    <view class="menu-group">
      <view class="menu-item" @click="uni.navigateTo({url:'/pages/driver/auth/index'})">
        <text class="mico">🪪</text><text class="mlabel">司机认证</text><text class="marr">›</text>
      </view>
      <view class="menu-item" @click="uni.navigateTo({url:'/pages/driver/orders/index'})">
        <text class="mico">📋</text><text class="mlabel">接单记录</text><text class="marr">›</text>
      </view>
      <view class="menu-item">
        <text class="mico">💰</text><text class="mlabel">我的钱包</text><text class="marr">›</text>
      </view>
      <view class="menu-item">
        <text class="mico">⚙️</text><text class="mlabel">设置</text><text class="marr">›</text>
      </view>
    </view>

    <button class="logout-btn" @click="logout">退出登录</button>
  </view>
  <DriverTabBar current="/pages/driver/mine/index" />
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import DriverTabBar from '@/components/DriverTabBar.vue'

const userStore = useUserStore()
const driverInfo = ref({ avatarUrl: '', nickname: '代驾司机', totalScore: 5.0, totalOrder: 12, authStatus: 2 })
const todayStats  = ref({ orderCount: 3, income: '174.00', onlineHours: 5 })

const authText  = computed(() => ['待认证','认证中','已认证','认证失败'][driverInfo.value.authStatus] || '待认证')
const authClass = computed(() => ['pending','pending','success','fail'][driverInfo.value.authStatus] || 'pending')

const logout = () => {
  uni.showModal({ title:'提示', content:'确认退出登录？', success: (res) => {
    if (res.confirm) {
      userStore.logout()
      uni.reLaunch({ url: '/pages/login/index' })
    }
  }})
}
</script>

<style scoped>
.page { background:#f5f5f5; min-height:100vh; padding-bottom:120rpx; }
.user-card { background:#409EFF; padding:60rpx 32rpx 48rpx; display:flex; align-items:center; }
.avatar { width:120rpx; height:120rpx; border-radius:50%; margin-right:32rpx; background:rgba(255,255,255,.3); }
.info { flex:1; }
.name { font-size:36rpx; font-weight:bold; color:#fff; display:block; }
.score-row { display:flex; align-items:center; gap:16rpx; margin-top:8rpx; }
.score { font-size:26rpx; color:#FFD700; }
.order-cnt { font-size:24rpx; color:rgba(255,255,255,.8); }
.auth-tag { display:inline-block; font-size:22rpx; padding:4rpx 14rpx; border-radius:20rpx; margin-top:10rpx; }
.success { background:rgba(103,194,58,.3); color:#fff; }
.pending { background:rgba(255,255,255,.2); color:#fff; }
.fail    { background:rgba(245,108,108,.3); color:#fff; }
.stats-row { display:flex; background:#fff; margin:24rpx; border-radius:16rpx; padding:32rpx 0; }
.stat { flex:1; text-align:center; }
.snum { display:block; font-size:36rpx; font-weight:bold; color:#303133; }
.slabel { display:block; font-size:22rpx; color:#909399; margin-top:6rpx; }
.menu-group { background:#fff; margin:0 24rpx; border-radius:16rpx; overflow:hidden; }
.menu-item { display:flex; align-items:center; padding:32rpx; border-bottom:1rpx solid #f0f0f0; }
.menu-item:last-child { border-bottom:none; }
.mico { font-size:36rpx; margin-right:24rpx; }
.mlabel { flex:1; font-size:30rpx; color:#303133; }
.marr { font-size:36rpx; color:#c0c4cc; }
.logout-btn { margin:40rpx 24rpx 0; background:#F56C6C; color:#fff; border-radius:48rpx; border:none; height:88rpx; font-size:32rpx; }
</style>
