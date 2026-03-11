<template>
  <div>
    <el-card style="margin-bottom:16px">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon> 查询</el-button>
          <el-button type="success" @click="showCreateDialog"><el-icon><Plus /></el-icon> 新增</el-button>
          <el-button @click="handleExport"><el-icon><Download /></el-icon> 导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="username"    label="用户名"   width="120" />
        <el-table-column prop="realName"    label="真实姓名" width="120" />
        <el-table-column prop="email"       label="邮箱"     width="180" />
        <el-table-column prop="phone"       label="手机号"   width="130" />
        <el-table-column prop="status"      label="状态"     width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime"  label="创建时间" width="160" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewUser(row)">详情</el-button>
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

    <!-- 新增用户弹窗 -->
    <el-dialog v-model="createVisible" title="新增用户" width="480px">
      <el-form :model="createForm" label-width="80px">
        <el-form-item label="用户名" required>
          <el-input v-model="createForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="createForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="createForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="createForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUserList, createUser, exportUsers } from '@/api/system'

const loading = ref(false)
const tableData = ref([])
const searchForm = reactive({ username: '' })
const pagination = reactive({ page: 1, size: 20, total: 0 })
const createVisible = ref(false)
const createForm = reactive({ username: '', password: '', realName: '', email: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUserList({
      page: pagination.page,
      size: pagination.size,
      username: searchForm.username || undefined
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

const showCreateDialog = () => {
  Object.assign(createForm, { username: '', password: '', realName: '', email: '' })
  createVisible.value = true
}

const handleCreate = async () => {
  if (!createForm.username || !createForm.password) {
    ElMessage.warning('用户名和密码不能为空')
    return
  }
  await createUser(createForm)
  createVisible.value = false
  ElMessage.success('创建成功')
  loadData()
}

const handleExport = async () => {
  ElMessage.info('正在导出...')
  try {
    const blob = await exportUsers({}) as any
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `用户列表_${new Date().toLocaleDateString()}.xlsx`
    a.click()
    URL.revokeObjectURL(url)
  } catch (e) {
    ElMessage.error('导出失败')
  }
}

const viewUser = (row: any) => {
  ElMessage.info(`用户: ${row.username}`)
}

onMounted(loadData)
</script>
