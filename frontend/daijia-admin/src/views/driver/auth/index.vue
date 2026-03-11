<template>
  <div>
    <el-card style="margin-bottom:16px">
      <el-form :model="searchForm" inline>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.authStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="审核中" :value="1" />
            <el-option label="已通过" :value="2" />
            <el-option label="已拒绝" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="driverId"     label="司机ID"   width="100" />
        <el-table-column prop="idCardNo"     label="身份证号" width="180" />
        <el-table-column prop="vehiclePlate" label="车牌号"   width="120" />
        <el-table-column prop="vehicleBrand" label="车辆品牌" width="120" />
        <el-table-column prop="vehicleModel" label="车型"     width="120" />
        <el-table-column prop="authStatus"   label="状态"     width="100">
          <template #default="{ row }">
            <el-tag :type="getTagType(row.authStatus)" size="small">
              {{ getStatusText(row.authStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <template v-if="row.authStatus === 1">
              <el-button link type="success" @click="handleAudit(row, 2)">通过</el-button>
              <el-button link type="danger"  @click="handleReject(row)">拒绝</el-button>
            </template>
            <span v-else class="reviewed">已审核</span>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;display:flex;justify-content:flex-end">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 拒绝弹窗 -->
    <el-dialog v-model="rejectDialog.visible" title="拒绝原因" width="400px">
      <el-input v-model="rejectDialog.reason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectDialog.visible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPendingAuthList, auditDriver } from '@/api/driver'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ authStatus: 1 as number | null })
const pagination = reactive({ page: 1, size: 20, total: 0 })
const rejectDialog = reactive({ visible: false, driverId: 0, reason: '' })

const getTagType = (s: number) => ({ 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info')
const getStatusText = (s: number) => ({ 1: '审核中', 2: '已通过', 3: '已拒绝' }[s] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getPendingAuthList({
      page: pagination.page,
      size: pagination.size,
      authStatus: searchForm.authStatus ?? 1
    })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row: any, result: number) => {
  await ElMessageBox.confirm('确认通过该司机认证？', '提示', { type: 'warning' })
  await auditDriver(row.driverId, result)
  ElMessage.success('审核通过')
  loadData()
}

const handleReject = (row: any) => {
  rejectDialog.driverId = row.driverId
  rejectDialog.reason = ''
  rejectDialog.visible = true
}

const confirmReject = async () => {
  if (!rejectDialog.reason) { ElMessage.warning('请输入拒绝原因'); return }
  await auditDriver(rejectDialog.driverId, 3, rejectDialog.reason)
  rejectDialog.visible = false
  ElMessage.success('已拒绝')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.reviewed { color: #909399; font-size: 13px; }
</style>
