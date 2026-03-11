<template>
  <view class="login-page">
    <view class="logo-area">
      <text class="logo-icon">🚗</text>
      <text class="logo-title">代驾出行</text>
      <text class="logo-sub">专业代驾，安全出行</text>
    </view>

    <!-- 第一步：选择角色 -->
    <view class="role-select" v-if="step === 'role'">
      <text class="role-hint">请选择您的身份</text>
      <view class="role-cards">
        <view class="role-card" @click="selectRole('passenger')">
          <text class="role-emoji">👤</text>
          <text class="role-name">我是乘客</text>
          <text class="role-desc">叫代驾，安全回家</text>
        </view>
        <view class="role-card driver-card" @click="selectRole('driver')">
          <text class="role-emoji">🧑‍✈️</text>
          <text class="role-name">我是司机</text>
          <text class="role-desc">接单赚钱，灵活自由</text>
        </view>
      </view>
    </view>

    <!-- 第二步：微信授权登录 -->
    <view class="form-area" v-else-if="step === 'login'">
      <view class="role-badge" @click="step = 'role'">
        <text>{{ selectedRole === 'passenger' ? '👤 乘客登录' : '🧑‍✈️ 司机登录' }}</text>
        <text class="change-role">← 切换</text>
      </view>

      <button
        class="wx-login-btn"
        :loading="loading"
        @click="wxLogin"
      >
        微信一键登录
      </button>

      <text class="tip">登录即代表同意《用户协议》和《隐私政策》</text>
    </view>

    <!-- 第三步：绑定手机号（可选） -->
    <view class="phone-area" v-else-if="step === 'phone'">
      <text class="phone-title">绑定手机号（可跳过）</text>
      <input class="phone-input" v-model="phone" type="number" maxlength="11" placeholder="请输入手机号" />
      <button class="confirm-btn" @click="bindPhone">确认绑定</button>
      <button class="skip-btn" @click="goHome">跳过</button>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { post } from '@/utils/request'

const step         = ref<'role' | 'login' | 'phone'>('role')
const selectedRole = ref('')
const loading      = ref(false)
const phone        = ref('')
const token        = ref(uni.getStorageSync('token') || '')

const selectRole = (role: string) => {
  selectedRole.value = role
  step.value = 'login'
}

/** 微信授权登录 */
const wxLogin = async () => {
  loading.value = true
  const api = selectedRole.value === 'driver' ? '/auth/driver/wx-login' : '/auth/passenger/wx-login'

  // #ifdef MP-WEIXIN
  // 尝试 wx.login 获取 code；凭证无效时跳过，直接走 demo code
  let code = 'devtools_demo_code'
  try {
    const loginRes: any = await new Promise((resolve, reject) => {
      wx.login({
        success: (res: any) => res && res.code ? resolve(res) : reject(res),
        fail:    (err: any) => reject(err)
      })
    })
    if (loginRes && loginRes.code) code = loginRes.code
  } catch (_) {
    // wx.login 不可用（AppID 未注册等），使用 demo code
  }
  // #endif

  try {
    const res = await post<{ token: string; userId: number; nickName: string }>(api, { code })
    uni.setStorageSync('token', res.token)
    uni.setStorageSync('role',  selectedRole.value)
    token.value = res.token
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => goHome(), 800)
  } catch (e: any) {
    uni.showToast({ title: e?.message || '登录失败，请重试', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const bindPhone = async () => {
  if (!/^1[3-9]\d{9}$/.test(phone.value)) {
    uni.showToast({ title: '手机号格式不正确', icon: 'none' })
    return
  }
  try {
    await post('/passenger/bind-phone-manual', { phone: phone.value })
    uni.showToast({ title: '绑定成功', icon: 'success' })
    setTimeout(() => goHome(), 800)
  } catch (e) {
    goHome()
  }
}

const goHome = () => {
  if (selectedRole.value === 'driver') {
    uni.reLaunch({ url: '/pages/driver/home/index' })
  } else {
    uni.switchTab({ url: '/pages/index/index' })
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: linear-gradient(160deg, #409EFF 0%, #1890ff 100%);
  padding: 80rpx 48rpx 60rpx;
}
.logo-area { text-align: center; margin-bottom: 80rpx; }
.logo-icon  { font-size: 120rpx; display: block; }
.logo-title { font-size: 60rpx; font-weight: bold; color: #fff; display: block; margin-top: 20rpx; }
.logo-sub   { font-size: 28rpx; color: rgba(255,255,255,.8); display: block; margin-top: 10rpx; }
.role-hint  { font-size: 30rpx; color: rgba(255,255,255,.9); display: block; margin-bottom: 40rpx; text-align: center; }
.role-cards { display: flex; gap: 32rpx; width: 100%; }
.role-card  {
  flex: 1; background: rgba(255,255,255,.15); border: 2rpx solid rgba(255,255,255,.4);
  border-radius: 24rpx; padding: 40rpx 20rpx; text-align: center;
}
.driver-card { background: rgba(255,255,255,.25); }
.role-emoji { font-size: 72rpx; display: block; }
.role-name  { font-size: 34rpx; font-weight: bold; color: #fff; display: block; margin-top: 16rpx; }
.role-desc  { font-size: 22rpx; color: rgba(255,255,255,.7); display: block; margin-top: 8rpx; }
.role-badge {
  display: flex; align-items: center; justify-content: space-between;
  background: rgba(255,255,255,.2); border-radius: 16rpx; padding: 20rpx 32rpx;
  width: 100%; margin-bottom: 40rpx; color: #fff; font-size: 30rpx;
}
.change-role { font-size: 24rpx; color: rgba(255,255,255,.7); }
.form-area { width: 100%; display: flex; flex-direction: column; align-items: center; }
.wx-login-btn {
  width: 100%; height: 96rpx; background: #fff; color: #409EFF;
  border-radius: 48rpx; font-size: 32rpx; font-weight: bold; border: none; margin-bottom: 32rpx;
}
.tip { font-size: 22rpx; color: rgba(255,255,255,.6); }
.phone-area { width: 100%; display: flex; flex-direction: column; align-items: center; }
.phone-title { font-size: 32rpx; color: #fff; margin-bottom: 32rpx; }
.phone-input {
  width: 100%; height: 88rpx; background: rgba(255,255,255,.9); border-radius: 12rpx;
  padding: 0 24rpx; font-size: 32rpx; margin-bottom: 24rpx;
}
.confirm-btn {
  width: 100%; height: 88rpx; background: #fff; color: #409EFF;
  border-radius: 48rpx; font-size: 32rpx; font-weight: bold; border: none; margin-bottom: 16rpx;
}
.skip-btn {
  width: 100%; height: 88rpx; background: rgba(255,255,255,.2); color: #fff;
  border-radius: 48rpx; font-size: 32rpx; border: none;
}
</style>
