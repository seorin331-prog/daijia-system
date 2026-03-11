<template>
  <div>
    <el-page-header @back="$router.back()" content="订单详情" />
    <el-card style="margin-top:16px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ id }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="primary">暂无数据</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <el-empty description="后端服务未启动，暂无数据" style="margin-top:40px" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'
const route = useRoute()
const id = route.params.id
</script>
