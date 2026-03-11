import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppConfig = defineStore('appConfig', () => {
  const baseUrl  = ref('http://localhost:8800')
  const wsUrl    = ref('ws://localhost:8800')
  const mapKey   = ref('BKKBZ-H356Q-IU45R-2XG6S-6LAT5-HABNF')

  const ORDER_STATUS = {
    WAITING: 1, ACCEPTED: 2, ARRIVED: 3,
    DRIVING: 4, COMPLETED: 5, CANCELLED: 6, TIMEOUT: 7
  }

  function init() {
    // 生产环境从服务端拉取配置，演示时使用默认值
    const savedBase = uni.getStorageSync('baseUrl')
    if (savedBase) baseUrl.value = savedBase
  }

  function setBaseUrl(url: string) {
    baseUrl.value = url
    wsUrl.value   = url.replace('http', 'ws')
    uni.setStorageSync('baseUrl', url)
  }

  return { baseUrl, wsUrl, mapKey, ORDER_STATUS, init, setBaseUrl }
})
