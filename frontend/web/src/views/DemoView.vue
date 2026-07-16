<template>
  <div class="demo-page">
    <van-nav-bar title="连通性 Demo（C 端）" />
    <div class="content">
      <van-loading v-if="loading" type="spinner" class="loading" />
      <van-empty v-else-if="error" :description="error" />
      <van-cell-group v-else inset>
        <van-cell
          v-for="item in list"
          :key="item.id"
          :title="item.name"
          :label="item.remark"
        >
          <template #value>
            <span class="id">#{{ item.id }}</span>
          </template>
        </van-cell>
      </van-cell-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { showToast } from 'vant'
import { fetchCeeDemo, type DemoItem } from '@/api/demo'

const list = ref<DemoItem[]>([])
const loading = ref(true)
const error = ref('')

onMounted(async () => {
  try {
    const res = await fetchCeeDemo()
    list.value = res.data
  } catch (e: any) {
    error.value = '接口调用失败：' + (e?.message || e)
    showToast('加载失败')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.demo-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.content {
  padding: 16px 0;
}
.loading {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}
.id {
  color: #969799;
  font-size: 12px;
}
</style>
