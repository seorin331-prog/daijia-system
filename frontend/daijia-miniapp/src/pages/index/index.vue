<template>
  <view class="home-page">
    <!-- 顶部位置栏 -->
    <view class="location-bar" @click="selectLocation('start')">
      <view class="location-icon">
        <uni-icons type="location" size="20" color="#409EFF" />
      </view>
      <view class="location-info">
        <text class="location-label">当前位置</text>
        <text class="location-addr">{{ currentAddress || '点击获取当前位置' }}</text>
      </view>
    </view>

    <!-- 地图容器 -->
    <!-- #ifdef MP-WEIXIN -->
    <map
      class="map-container"
      :latitude="mapCenter.lat"
      :longitude="mapCenter.lng"
      :markers="markers"
      :polyline="polyline"
      :show-location="true"
      enable-zoom
      enable-scroll
      @markertap="onMarkerTap"
    />
    <!-- #endif -->
    <!-- #ifdef H5 -->
    <view class="map-container map-placeholder">
      <view class="map-mock">
        <text class="map-icon">🗺️</text>
        <text class="map-tip">地图区域</text>
        <text class="map-coord">{{ mapCenter.lat.toFixed(4) }}, {{ mapCenter.lng.toFixed(4) }}</text>
      </view>
    </view>
    <!-- #endif -->

    <!-- 底部下单面板 -->
    <view class="order-panel">
      <!-- 起点/终点选择 -->
      <view class="address-box">
        <view class="address-item" @click="selectLocation('start')">
          <view class="dot dot-blue" />
          <input class="addr-input" :value="startAddress" placeholder="请输入出发地"
                 readonly @click="selectLocation('start')" />
        </view>
        <view class="divider" />
        <view class="address-item" @click="selectLocation('end')">
          <view class="dot dot-red" />
          <input class="addr-input" :value="endAddress" placeholder="请输入目的地"
                 readonly @click="selectLocation('end')" />
        </view>
      </view>

      <!-- 路线预估信息 -->
      <view class="estimate-info" v-if="estimateInfo">
        <view class="estimate-item">
          <text class="estimate-label">预估里程</text>
          <text class="estimate-value">{{ estimateInfo.distance }}km</text>
        </view>
        <view class="estimate-item">
          <text class="estimate-label">预估时间</text>
          <text class="estimate-value">{{ estimateInfo.duration }}分钟</text>
        </view>
        <view class="estimate-item">
          <text class="estimate-label">预估费用</text>
          <text class="estimate-value price">¥{{ estimateInfo.amount || '--' }}</text>
        </view>
      </view>

      <!-- 下单按钮 -->
      <button class="order-btn"
              :disabled="!canOrder || submitting"
              :loading="submitting"
              @click="submitOrder">
        {{ submitting ? '正在下单...' : '叫代驾' }}
      </button>

      <text class="tip-text">代驾服务，安全出行</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { planRoute, estimateFee, reverseGeocode } from '@/api/map'
import { createOrder } from '@/api/order'

const userStore = useUserStore()

const mapCenter      = ref({ lat: 39.9042, lng: 116.4074 })
const currentAddress = ref('')
const startAddress   = ref('')
const endAddress     = ref('')
const startPoint     = ref<{ lat: number; lng: number } | null>(null)
const endPoint       = ref<{ lat: number; lng: number } | null>(null)
const markers        = ref<any[]>([])
const polyline       = ref<any[]>([])
const estimateInfo   = ref<any>(null)
const submitting     = ref(false)

const canOrder = computed(() =>
  !!startPoint.value && !!endPoint.value && !!userStore.isLoggedIn
)

// 模拟器默认坐标（北京）
const DEFAULT_LNG = 116.4074
const DEFAULT_LAT = 39.9042

// 获取当前位置
const getCurrentLocation = () => {
  uni.getLocation({
    type: 'gcj02',
    success: async (res) => {
      // 模拟器返回 0,0 时使用默认坐标
      const lng = (res.longitude && res.longitude !== 0) ? res.longitude : DEFAULT_LNG
      const lat = (res.latitude  && res.latitude  !== 0) ? res.latitude  : DEFAULT_LAT
      mapCenter.value  = { lat, lng }
      startPoint.value = { lat, lng }

      // 逆地址解析
      try {
        const addrRes = await reverseGeocode(lng, lat)
        startAddress.value   = addrRes?.address || '当前位置'
        currentAddress.value = startAddress.value
      } catch (e) {
        startAddress.value   = '当前位置'
        currentAddress.value = '当前位置'
      }

      // 添加起点标记
      updateMarkers()
    },
    fail: () => {
      // 模拟器无位置权限时使用默认坐标，保证可以下单
      mapCenter.value  = { lat: DEFAULT_LAT, lng: DEFAULT_LNG }
      startPoint.value = { lat: DEFAULT_LAT, lng: DEFAULT_LNG }
      startAddress.value   = '当前位置（模拟）'
      currentAddress.value = '当前位置（模拟）'
      updateMarkers()
    }
  })
}

// 选择起点/终点
const selectLocation = (type: 'start' | 'end') => {
  uni.chooseLocation({
    success: async (res) => {
      if (type === 'start') {
        startAddress.value = res.name || res.address
        startPoint.value   = { lat: res.latitude, lng: res.longitude }
      } else {
        endAddress.value = res.name || res.address
        endPoint.value   = { lat: res.latitude, lng: res.longitude }
      }

      updateMarkers()

      // 两点都选好后规划路线
      if (startPoint.value && endPoint.value) {
        await planAndEstimate()
      }
    }
  })
}

// 规划路线和预估费用
const planAndEstimate = async () => {
  if (!startPoint.value || !endPoint.value) return

  try {
    uni.showLoading({ title: '路线规划中...' })

    const route = await planRoute({
      fromLng: startPoint.value.lng, fromLat: startPoint.value.lat,
      toLng:   endPoint.value.lng,   toLat:   endPoint.value.lat
    })

    const pts = Array.isArray(route?.polyline) ? route.polyline : []
    polyline.value = pts.length ? [{
      points: pts
        .filter((p: any) => Array.isArray(p) && p.length >= 2)
        .map((p: number[]) => ({ longitude: p[0], latitude: p[1] })),
      color: '#409EFF',
      width: 4
    }] : []

    // 预估费用（调用Drools规则引擎）
    const feeRes = await estimateFee({
      distance: route?.distance || 0,
      duration: route?.duration || 0
    })

    estimateInfo.value = {
      distance: route?.distance || 0,
      duration: route?.duration || 0,
      amount:   feeRes?.payAmount != null ? Number(feeRes.payAmount).toFixed(2) : null
    }
  } catch (e) {
    uni.showToast({ title: '路线规划失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

// 下单
const submitOrder = async () => {
  if (!userStore.isLoggedIn) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  if (!startPoint.value || !endPoint.value) return

  submitting.value = true
  try {
    const res = await createOrder({
      startLocation:    startAddress.value,
      startLng:         startPoint.value.lng,
      startLat:         startPoint.value.lat,
      endLocation:      endAddress.value,
      endLng:           endPoint.value.lng,
      endLat:           endPoint.value.lat,
      estimateDistance: estimateInfo.value?.distance || null,
      estimateMinute:   estimateInfo.value?.duration || null,
      estimateAmount:   estimateInfo.value?.amount || null
    })

    const orderId = res?.id
    uni.navigateTo({
      url: `/pages/order/waiting/index?orderId=${orderId}`
    })
  } catch (e: any) {
    uni.showToast({ title: e.message || '下单失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

const isValidCoord = (lng: number, lat: number) =>
  lng != null && lat != null && lng >= -180 && lng <= 180 && lat >= -90 && lat <= 90

const updateMarkers = () => {
  markers.value = []
  if (startPoint.value && isValidCoord(startPoint.value.lng, startPoint.value.lat)) {
    markers.value.push({
      id: 1, latitude: startPoint.value.lat, longitude: startPoint.value.lng,
      title: '出发地', width: 32, height: 32
    })
  }
  if (endPoint.value && isValidCoord(endPoint.value.lng, endPoint.value.lat)) {
    markers.value.push({
      id: 2, latitude: endPoint.value.lat, longitude: endPoint.value.lng,
      title: '目的地', width: 32, height: 32
    })
  }
}

const onMarkerTap = (e: any) => {
  console.log('点击标记:', e)
}

onMounted(() => {
  // 登录页直接写 storage，Pinia store 初始化时可能还没有 token，这里同步一下
  const storedToken = uni.getStorageSync('token')
  if (storedToken) userStore.token = storedToken
  getCurrentLocation()
})
</script>

<style scoped>
.home-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}

.location-bar {
  display: flex;
  align-items: center;
  padding: 24rpx 32rpx;
  background: #fff;
  z-index: 10;
}

.location-icon { margin-right: 16rpx; }

.location-label { font-size: 22rpx; color: #909399; }
.location-addr  { font-size: 28rpx; color: #303133; margin-top: 4rpx; }

.map-container {
  flex: 1;
  width: 100%;
}
.map-placeholder {
  background: #e8f4f8;
  display: flex;
  align-items: center;
  justify-content: center;
}
.map-mock {
  text-align: center;
}
.map-icon { font-size: 80rpx; display: block; }
.map-tip  { font-size: 28rpx; color: #409EFF; display: block; margin-top: 16rpx; }
.map-coord { font-size: 22rpx; color: #909399; display: block; margin-top: 8rpx; }

.order-panel {
  background: #fff;
  border-radius: 24rpx 24rpx 0 0;
  padding: 32rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0,0,0,0.1);
}

.address-box {
  background: #f8f9fa;
  border-radius: 16rpx;
  padding: 16rpx 24rpx;
  margin-bottom: 24rpx;
}

.address-item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
}

.dot {
  width: 20rpx; height: 20rpx;
  border-radius: 50%;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.dot-blue { background: #409EFF; }
.dot-red  { background: #F56C6C; }

.addr-input {
  flex: 1;
  font-size: 28rpx;
  color: #303133;
  background: transparent;
}

.divider {
  height: 1rpx;
  background: #e4e7ed;
  margin: 0 0 0 40rpx;
}

.estimate-info {
  display: flex;
  justify-content: space-around;
  background: #ecf5ff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 24rpx;
}

.estimate-label { font-size: 22rpx; color: #909399; display: block; text-align: center; }
.estimate-value { font-size: 32rpx; font-weight: bold; color: #303133; display: block; text-align: center; }
.estimate-value.price { color: #E6A23C; }

.order-btn {
  width: 100%;
  height: 96rpx;
  background: linear-gradient(135deg, #409EFF, #1890ff);
  color: #fff;
  border-radius: 48rpx;
  font-size: 36rpx;
  font-weight: bold;
  border: none;
  margin-bottom: 16rpx;
}

.order-btn[disabled] {
  background: #c0c4cc;
}

.tip-text {
  display: block;
  text-align: center;
  font-size: 22rpx;
  color: #c0c4cc;
}
</style>
