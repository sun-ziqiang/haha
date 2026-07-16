<template>
  <div class="demo-page">
    <el-card class="header-card">
      <h2>连通性 Demo（B 端后台）</h2>
      <p>调用 GET /api/b/demo 验证 后台 → 后端 → 数据库 全链路连通</p>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <span>t_demo 数据列表</span>
        <el-button style="float: right" :loading="loading" @click="loadData">刷新</el-button>
      </template>

      <el-alert v-if="error" :title="error" type="error" :closable="false" />

      <el-table v-else v-loading="loading" :data="list" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="名称" width="200" />
        <el-table-column prop="remark" label="备注" />
        <el-table-column prop="createdAt" label="创建时间" width="240" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchBeeDemo, type DemoItem } from '@/api/demo'

const list = ref<DemoItem[]>([])
const loading = ref(true)
const error = ref('')

async function loadData() {
  loading.value = true
  error.value = ''
  try {
    const res = await fetchBeeDemo()
    list.value = res.data
  } catch (e: any) {
    error.value = '接口调用失败：' + (e?.message || e)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.demo-page {
  padding: 24px;
  background: #f0f2f5;
  min-height: 100vh;
  box-sizing: border-box;
}
.header-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
</style>
