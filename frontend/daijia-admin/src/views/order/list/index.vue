<template>
  <div class="order-list">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单编号" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.orderStatus" placeholder="全部" clearable style="width:120px">
            <el-option v-for="s in orderStatusOptions" :key="s.value"
                       :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker v-model="searchForm.dateRange"
                          type="daterange" range-separator="至"
                          start-placeholder="开始日期" end-placeholder="结束日期"
                          value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon> 查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
          <el-button type="success" @click="handleExport">
            <el-icon><Download /></el-icon> 导出Excel
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="orderNo"        label="订单编号"   width="200" />
        <el-table-column prop="passengerPhone" label="乘客手机"   width="120" />
        <el-table-column prop="driverName"     label="司机姓名"   width="100" />
        <el-table-column prop="startLocation"  label="起点"       show-overflow-tooltip />
        <el-table-column prop="endLocation"    label="终点"       show-overflow-tooltip />
        <el-table-column prop="actualDistance" label="里程(km)"   width="90"
                         :formatter="(row: any) => row.actualDistance?.toFixed(2) || '-'" />
        <el-table-column prop="payAmount"      label="实付(元)"   width="90"
                         :formatter="(row: any) => row.payAmount?.toFixed(2) || '-'" />
        <el-table-column prop="orderStatus"    label="状态"       width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.orderStatus)" size="small">
              {{ getStatusText(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payStatus"      label="支付"       width="80">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === 1 ? 'success' : 'warning'" size="small">
              {{ row.payStatus === 1 ? '已支付' : '未支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime"     label="创建时间"   width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">详情</el-button>
            <el-button link type="danger"
                       v-if="row.orderStatus <= 2"
                       @click="cancelOrder(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, cancelOrderById, exportOrders } from '@/api/order'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])

const searchForm = reactive({
  orderNo: '',
  orderStatus: null,
  dateRange: []
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const orderStatusOptions = [
  { value: 1, label: '待接单' },
  { value: 2, label: '已接单' },
  { value: 3, label: '司机到达' },
  { value: 4, label: '代驾中' },
  { value: 5, label: '已完成' },
  { value: 6, label: '已取消' },
  { value: 7, label: '超时取消' }
]

const getStatusType = (status: number) => {
  const map: Record<number, string> = {
    1: 'warning', 2: 'primary', 3: '',
    4: 'primary', 5: 'success', 6: 'info', 7: 'danger'
  }
  return map[status] || ''
}

const getStatusText = (status: number) => {
  const item = orderStatusOptions.find(o => o.value === status)
  return item?.label || '未知'
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page:        pagination.page,
      size:        pagination.size,
      orderNo:     searchForm.orderNo || undefined,
      orderStatus: searchForm.orderStatus,
      startDate:   searchForm.dateRange?.[0],
      endDate:     searchForm.dateRange?.[1]
    }
    const res = await getOrderList(params)
    tableData.value    = res.data.records
    pagination.total   = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadData()
}

const handleReset = () => {
  searchForm.orderNo     = ''
  searchForm.orderStatus = null
  searchForm.dateRange   = []
  pagination.page = 1
  loadData()
}

const viewDetail = (row: any) => {
  router.push(`/order/detail/${row.id}`)
}

const cancelOrder = async (row: any) => {
  await ElMessageBox.confirm(`确认取消订单 ${row.orderNo}？`, '提示',
      { type: 'warning' })
  await cancelOrderById(row.id, '管理员取消')
  ElMessage.success('取消成功')
  loadData()
}

const handleExport = async () => {
  ElMessage.info('正在生成Excel，请稍候...')
  const blob = await exportOrders(searchForm) as any
  const url  = URL.createObjectURL(blob)
  const a    = document.createElement('a')
  a.href     = url
  a.download = `订单报表_${new Date().toLocaleDateString()}.xlsx`
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(loadData)
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
.pagination  { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
