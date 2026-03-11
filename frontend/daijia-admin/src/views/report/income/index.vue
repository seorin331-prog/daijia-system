<template>
  <div>
    <el-card style="margin-bottom:16px">
      <el-form inline>
        <el-form-item label="统计周期">
          <el-select v-model="period" style="width:120px">
            <el-option label="按日" value="day" />
            <el-option label="按周" value="week" />
            <el-option label="按月" value="month" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="今日收入(元)" :value="stats.todayIncome" :precision="2" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="本月收入(元)" :value="stats.monthIncome" :precision="2" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <el-statistic title="平台服务费(元)" :value="stats.platformFee" :precision="2" />
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card>
          <template #header>收入分布</template>
          <v-chart :option="pieOption" style="height:280px" autoresize />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>近7日收入趋势</template>
          <v-chart :option="lineOption" style="height:280px" autoresize />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { LineChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getIncomeStats, getOrderStats } from '@/api/report'

use([LineChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const period = ref('day')
const stats = reactive({
  todayIncome: 0,
  monthIncome: 0,
  platformFee: 0,
  driverIncome: 0
})

const pieOption = ref({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: [
      { value: 0, name: '司机收入', itemStyle: { color: '#409EFF' } },
      { value: 0, name: '平台服务费', itemStyle: { color: '#67C23A' } }
    ]
  }]
})

const lineOption = ref({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: [] as string[] },
  yAxis: { type: 'value', name: '收入(元)' },
  series: [{
    name: '收入',
    type: 'line',
    smooth: true,
    data: [] as number[],
    itemStyle: { color: '#67C23A' },
    areaStyle: { color: 'rgba(103,194,58,0.1)' }
  }]
})

const loadData = async () => {
  try {
    const incomeRes = await getIncomeStats()
    const incomeData = incomeRes.data
    stats.todayIncome  = incomeData.todayIncome || 0
    stats.monthIncome  = incomeData.monthIncome || 0
    stats.platformFee  = incomeData.platformFee || 0
    stats.driverIncome = incomeData.driverIncome || 0

    pieOption.value.series[0].data = [
      { value: stats.driverIncome, name: '司机收入', itemStyle: { color: '#409EFF' } },
      { value: stats.platformFee,  name: '平台服务费', itemStyle: { color: '#67C23A' } }
    ]

    const trendRes = await getOrderStats({})
    const trendData = trendRes.data
    lineOption.value.xAxis.data = trendData.dates || []
    lineOption.value.series[0].data = (trendData.amounts || []).map((v: number) => v.toFixed(2))
  } catch (e) {
    console.error('加载收入统计失败', e)
  }
}

onMounted(loadData)
</script>
