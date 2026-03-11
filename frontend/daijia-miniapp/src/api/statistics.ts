import { get } from '@/utils/request'

export const getTodayStats = () =>
  get<{ orderCount: number; income: string; onlineHours: number }>('/driver/stats/today')
