<script setup lang="ts">
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'
import { useAppConfig } from '@/stores/appConfig'

const appConfig = useAppConfig()

// 屏蔽微信 SDK 凭证校验报错（AppID 未注册时产生，不影响功能）
// #ifdef MP-WEIXIN
try {
  const _origError = console.error.bind(console)
  console.error = (...args: any[]) => {
    const msg = args[0]
    if (typeof msg === 'string' && msg.includes('webapi_getwxaasyncsecinfo')) return
    if (msg && msg.errMsg && String(msg.errMsg).includes('getwxaasyncsecinfo')) return
    _origError(...args)
  }
} catch (_) {}
// #endif

onLaunch((options) => {
  // 初始化全局配置（用 Pinia 替代 globalData，兼容 Vue3 SSR 模式）
  appConfig.init()

  // 延迟跳转，避免 DevTools onLaunch 阶段 frame 未就绪
  const token = uni.getStorageSync('token')
  const role  = uni.getStorageSync('role')
  if (token && role === 'driver') {
    setTimeout(() => {
      uni.reLaunch({ url: '/pages/driver/home/index' })
    }, 200)
  }
  // 乘客或未登录：保持默认 tabBar 首页
})

onShow(() => {})
onHide(() => {})
</script>

<style>
page {
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', sans-serif;
  background-color: #f5f5f5;
  color: #303133;
}
.btn-primary {
  background: linear-gradient(135deg, #409EFF, #1890ff);
  color: #fff;
  border-radius: 48rpx;
  font-size: 32rpx;
  border: none;
  padding: 0 48rpx;
  height: 88rpx;
  line-height: 88rpx;
}
.btn-danger {
  background: linear-gradient(135deg, #F56C6C, #e63946);
  color: #fff;
  border-radius: 48rpx;
  font-size: 32rpx;
  border: none;
}
.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx 32rpx;
  margin: 16rpx;
  box-shadow: 0 2rpx 12rpx rgba(0,0,0,0.08);
}
.tag { display: inline-block; padding: 4rpx 16rpx; border-radius: 8rpx; font-size: 22rpx; }
.tag-success { background: #f0f9eb; color: #67c23a; }
.tag-primary  { background: #ecf5ff; color: #409eff; }
.tag-warning  { background: #fdf6ec; color: #e6a23c; }
.tag-danger   { background: #fef0f0; color: #f56c6c; }
.tag-info     { background: #f4f4f5; color: #909399; }
</style>
