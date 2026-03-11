import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useDriverStore = defineStore('driver', () => {
  const driverId = ref<number>(0)
  const driverInfo = ref({
    avatarUrl: '',
    nickname: '司机',
    totalScore: 5.0,
    totalOrder: 0
  })
  const carPlate = ref('')
  const carBrand = ref('')

  return { driverId, driverInfo, carPlate, carBrand }
})
