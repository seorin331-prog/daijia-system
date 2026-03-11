<template>
  <div>
    <el-card style="margin-bottom:16px">
      <el-form inline>
        <el-form-item label="角色名称">
          <el-input v-model="searchName" placeholder="请输入角色名称" clearable style="width:180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon> 查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="filteredRoles" v-loading="loading" stripe>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="roleName" label="角色名称" width="150" />
        <el-table-column prop="roleCode" label="角色标识" width="150" />
        <el-table-column prop="description" label="备注" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getRoleList } from '@/api/system'

const loading = ref(false)
const roles = ref([])
const searchName = ref('')

const filteredRoles = computed(() =>
  searchName.value
    ? roles.value.filter((r: any) => r.roleName?.includes(searchName.value))
    : roles.value
)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getRoleList()
    roles.value = res.data || []
  } catch (e) {
    roles.value = []
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
