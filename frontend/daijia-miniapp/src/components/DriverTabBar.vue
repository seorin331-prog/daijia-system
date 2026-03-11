<template>
  <view class="driver-tabbar">
    <view
      v-for="item in tabs"
      :key="item.path"
      class="tab-item"
      :class="{ active: current === item.path }"
      @click="switchTab(item.path)"
    >
      <image class="tab-icon" :src="current === item.path ? item.activeIcon : item.icon" />
      <text class="tab-label">{{ item.text }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

const props = defineProps<{ current: string }>()

const tabs = [
  {
    text: '接单',
    path: '/pages/driver/home/index',
    icon: '/static/icons/tab-accept.png',
    activeIcon: '/static/icons/tab-accept-active.png'
  },
  {
    text: '记录',
    path: '/pages/driver/orders/index',
    icon: '/static/icons/tab-dorder.png',
    activeIcon: '/static/icons/tab-dorder-active.png'
  },
  {
    text: '我的',
    path: '/pages/driver/mine/index',
    icon: '/static/icons/tab-dmine.png',
    activeIcon: '/static/icons/tab-dmine-active.png'
  }
]

const switchTab = (path: string) => {
  if (path === props.current) return
  uni.redirectTo({ url: path })
}
</script>

<style scoped>
.driver-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #fff;
  display: flex;
  border-top: 1rpx solid #e4e7ed;
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 999;
}
.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10rpx 0;
}
.tab-icon {
  width: 48rpx;
  height: 48rpx;
}
.tab-label {
  font-size: 20rpx;
  color: #7a7e83;
  margin-top: 4rpx;
}
.tab-item.active .tab-label {
  color: #409EFF;
}
</style>
