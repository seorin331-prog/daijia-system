<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="card in statCards" :key="card.title">
        <el-card class="stat-card" :class="card.color" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <p class="stat-title">{{ card.title }}</p>
              <p class="stat-value">{{ card.value }}</p>
              <p class="stat-change">
                <span :class="card.change >= 0 ? 'up' : 'down'">
                  {{ card.change >= 0 ? '↑' : '↓' }} {{ Math.abs(card.change) }}%
                </span>
                较昨日
              </p>
            </div>
            <el-icon class="stat-icon" :size="48">
              <component :is="card.icon" />
            </el-icon>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 订单趋势图 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>近7日订单趋势</span>
              <el-button size="small" @click="exportOrderReport">导出报表</el-button>
            </div>
          </template>
          <v-chart :option="orderTrendOption" style="height:300px" autoresize />
        </el-card>
      </el-col>

      <!-- 订单状态分布 -->
      <el-col :span="8">
        <el-card>
          <template #header>今日订单状态分布</template>
          <v-chart :option="orderStatusOption" style="height:300px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 实时在线司机地图 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>在线司机分布</span>
            <el-tag type="success" size="small" class="ml-10">
              在线: {{ onlineDriverCount }} 人
            </el-tag>
          </template>
          <div style="height:300px;background:#f5f7fa;border-radius:4px;display:flex;align-items:center;justify-content:center;color:#999">
            腾讯地图 - 司机实时位置
          </div>
        </el-card>
      </el-col>

      <!-- 最新订单 -->
      <el-col :span="12">
        <el-card>
          <template #header>最新订单</template>
          <el-table :data="recentOrders" size="small">
            <el-table-column prop="orderNo"    label="订单号"   width="150" />
            <el-table-column prop="startAddr"  label="起点"     />
            <el-table-column prop="amount"     label="金额(元)" width="90" />
            <el-table-column prop="status"     label="状态"     width="90">
              <template #default="{ row }">
                <el-tag :type="getOrderStatusType(row.status)" size="small">
                  {{ getOrderStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import {
  TitleComponent, TooltipComponent, LegendComponent,
  GridComponent
} from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getDashboardStats, getRecentOrders } from '@/api/dashboard'
import { ElMessage } from 'element-plus'

use([LineChart, PieChart, BarChart, TitleComponent, TooltipComponent,
     LegendComponent, GridComponent, CanvasRenderer])

const onlineDriverCount = ref(0)
const recentOrders = ref([])

const statCards = ref([
  { title: '今日订单', value: '0', change: 0,    icon: 'List',         color: 'blue' },
  { title: '今日收入', value: '¥0', change: 0,   icon: 'Money',        color: 'green' },
  { title: '在线司机', value: '0',  change: 0,   icon: 'User',         color: 'orange' },
  { title: '活跃乘客', value: '0',  change: 0,   icon: 'Avatar',       color: 'purple' }
])

const orderTrendOption = ref({
  tooltip: { trigger: 'axis' },
  xAxis: {
    type: 'category',
    data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  },
  yAxis: { type: 'value', name: '订单数' },
  series: [{
    name: '订单数',
    type: 'line',
    smooth: true,
    data: [0, 0, 0, 0, 0, 0, 0],
    itemStyle: { color: '#409EFF' },
    areaStyle: { color: 'rgba(64,158,255,0.1)' }
  }]
})

const orderStatusOption = ref({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: [
      { value: 0, name: '待接单',  itemStyle: { color: '#E6A23C' } },
      { value: 0, name: '代驾中',  itemStyle: { color: '#409EFF' } },
      { value: 0, name: '已完成',  itemStyle: { color: '#67C23A' } },
      { value: 0, name: '已取消',  itemStyle: { color: '#F56C6C' } }
    ]
  }]
})

const getOrderStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning', 2: 'primary', 3: 'primary',
    4: 'primary', 5: 'success', 6: 'info', 7: 'danger'
  }
  return map[status] || 'info'
}

const getOrderStatusText = (status: number) => {
  const map: Record<number, string> = {
    1: '待接单', 2: '已接单', 3: '司机到达',
    4: '代驾中', 5: '已完成', 6: '已取消', 7: '超时取消'
  }
  return map[status] || '未知'
}

const exportOrderReport = async () => {
  ElMessage.info('正在生成报表...')
  // 调用后端导出接口
}

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    const stats = res.data
    statCards.value[0].value = stats.todayOrderCount
    statCards.value[0].change = stats.orderChange
    statCards.value[1].value = `¥${stats.todayIncome}`
    statCards.value[1].change = stats.incomeChange
    statCards.value[2].value = stats.onlineDriverCount
    statCards.value[3].value = stats.activePassengerCount
    onlineDriverCount.value  = stats.onlineDriverCount

    // 更新趋势图数据
    orderTrendOption.value.series[0].data = stats.orderTrend || []
    orderTrendOption.value.xAxis.data     = stats.trendDates || []

    // 更新饼图数据
    const statusData = stats.orderStatusDist || {}
    orderStatusOption.value.series[0].data = [
      { value: statusData.waiting || 0,   name: '待接单', itemStyle: { color: '#E6A23C' } },
      { value: statusData.driving || 0,   name: '代驾中', itemStyle: { color: '#409EFF' } },
      { value: statusData.finished || 0,  name: '已完成', itemStyle: { color: '#67C23A' } },
      { value: statusData.cancelled || 0, name: '已取消', itemStyle: { color: '#F56C6C' } }
    ]

    // 加载最新订单
    const orderRes = await getRecentOrders(10)
    recentOrders.value = orderRes.data || []
  } catch (e) {
    console.error('加载仪表盘数据失败', e)
  }
})
</script>

<style scoped>
.dashboard { padding: 0; }

.stat-cards { margin-bottom: 20px; }

.stat-card { border-radius: 8px; overflow: hidden; }

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-title  { color: #606266; font-size: 14px; margin-bottom: 8px; }
.stat-value  { font-size: 28px; font-weight: bold; color: #303133; }
.stat-change { font-size: 12px; color: #909399; margin-top: 6px; }

.stat-icon   { color: #c0c4cc; }
.up   { color: #67C23A; }
.down { color: #F56C6C; }

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-row { margin-bottom: 20px; }

.ml-10 { margin-left: 10px; }
</style>
