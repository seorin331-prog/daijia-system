<template>
  <div>
    <el-card>
      <template #header>
        <span>菜单管理</span>
      </template>
      <el-table :data="menus" v-loading="loading" row-key="id"
                :tree-props="{ children: 'children' }" stripe>
        <el-table-column prop="menuName" label="菜单名称" width="200" />
        <el-table-column prop="path" label="路由路径" width="180" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="visible" label="显示" width="80">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'" size="small">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getMenuTree } from '@/api/system'

const loading = ref(false)
const menus = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMenuTree()
    menus.value = res.data || []
  } catch (e) {
    menus.value = []
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
