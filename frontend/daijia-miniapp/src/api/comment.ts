import { post } from '@/utils/request'

export const submitComment = (orderId: number, score: number, content: string) =>
  post(`/order/${orderId}/comment`, { score, content })
