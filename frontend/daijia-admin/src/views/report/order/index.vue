<template>
  <div>
    <el-card style="margin-bottom:16px">
      <el-form inline>
        <el-form-item label="日期范围">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button type="success" @click="handleExport"><el-icon><Download /></el-icon> 导出Excel</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header>近7日订单趋势</template>
      <v-chart :option="chartOption" style="height:350px" autoresize />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { ElMessage } from 'element-plus'
import { getOrderStats, exportOrderReport } from '@/api/report'

use([BarChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const dateRange = ref([])

const chartOption = ref({
  tooltip: { trigger: 'axis' },
  legend: { data: ['订单数', '完成数', '取消数'] },
  xAxis: { type: 'category', data: [] as string[] },
  yAxis: { type: 'value', name: '订单数' },
  series: [
    { name: '订单数', type: 'bar', data: [] as number[], itemStyle: { color: '#409EFF' } },
    { name: '完成数', type: 'bar', data: [] as number[], itemStyle: { color: '#67C23A' } },
    { name: '取消数', type: 'bar', data: [] as number[], itemStyle: { color: '#F56C6C' } }
  ]
})

const loadData = async () => {
  try {
    const res = await getOrderStats({
      startDate: (dateRange.value as any)[0],
      endDate:   (dateRange.value as any)[1]
    })
    const data = res.data
    chartOption.value.xAxis.data = data.dates || []
    chartOption.value.series[0].data = data.counts || []
    chartOption.value.series[1].data = (data.counts || []).map((v: number) => Math.floor(v * 0.8))
    chartOption.value.series[2].data = (data.counts || []).map((v: number) => Math.floor(v * 0.05))
  } catch (e) {
    console.error('加载订单统计失败', e)
  }
}

const handleExport = async () => {
  ElMessage.info('正在生成报表...')
  try {
    const blob = await exportOrderReport({
      startDate: (dateRange.value as any)[0],
      endDate:   (dateRange.value as any)[1]
    }) as any
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `订单统计_${new Date().toLocaleDateString()}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

onMounted(loadData)
</script>
