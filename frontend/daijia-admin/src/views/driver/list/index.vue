<template>
  <div>
    <el-card class="search-card" style="margin-bottom:16px">
      <el-form :model="searchForm" inline>
        <el-form-item label="司机昵称">
          <el-input v-model="searchForm.name" placeholder="请输入司机昵称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item label="认证状态">
          <el-select v-model="searchForm.authStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="未认证" :value="0" />
            <el-option label="认证中" :value="1" />
            <el-option label="已认证" :value="2" />
            <el-option label="认证失败" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="工作状态">
          <el-select v-model="searchForm.workStatus" placeholder="全部" clearable style="width:120px">
            <el-option label="下线" :value="0" />
            <el-option label="空闲" :value="1" />
            <el-option label="接单中" :value="2" />
            <el-option label="服务中" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 查询</el-button>
          <el-button @click="handleReset"><el-icon><Refresh /></el-icon> 重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="nickname"   label="昵称"     width="120" />
        <el-table-column prop="phone"      label="手机号"   width="130" />
        <el-table-column prop="totalOrder" label="总接单"   width="90" />
        <el-table-column prop="totalScore" label="评分"     width="80" />
        <el-table-column prop="authStatus" label="认证状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getAuthTagType(row.authStatus)" size="small">
              {{ getAuthText(row.authStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workStatus" label="工作状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getWorkTagType(row.workStatus)" size="small">
              {{ getWorkText(row.workStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;display:flex;justify-content:flex-end">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDriverList } from '@/api/driver'

const loading = ref(false)
const tableData = ref([])

const searchForm = reactive({
  name: '',
  authStatus: null as number | null,
  workStatus: null as number | null
})

const pagination = reactive({ page: 1, size: 20, total: 0 })

const getAuthTagType = (s: number) =>
  ({ 0: 'info', 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info')

const getAuthText = (s: number) =>
  ({ 0: '未认证', 1: '认证中', 2: '已认证', 3: '认证失败' }[s] || '未知')

const getWorkTagType = (s: number) =>
  ({ 0: 'info', 1: 'success', 2: 'primary', 3: 'warning' }[s] || 'info')

const getWorkText = (s: number) =>
  ({ 0: '下线', 1: '空闲', 2: '接单中', 3: '服务中' }[s] || '未知')

const loadData = async () => {
  loading.value = true
  try {
    const res = await getDriverList({
      page: pagination.page,
      size: pagination.size,
      name: searchForm.name || undefined,
      authStatus: searchForm.authStatus,
      workStatus: searchForm.workStatus
    })
    tableData.value = res.data?.records || []
    pagination.total = res.data?.total || 0
  } catch (e) {
    tableData.value = []
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const handleReset = () => {
  searchForm.name = ''
  searchForm.authStatus = null
  searchForm.workStatus = null
  pagination.page = 1
  loadData()
}

const viewDetail = (row: any) => {
  ElMessage.info(`司机ID: ${row.id}，认证状态: ${getAuthText(row.authStatus)}`)
}

onMounted(loadData)
</script>

<style scoped>
.search-card { margin-bottom: 16px; }
</style>
