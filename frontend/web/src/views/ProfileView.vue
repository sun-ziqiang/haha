<template>
  <div class="profile-page">
    <van-nav-bar title="我的" />
    <div class="content">
      <van-loading v-if="loading" type="spinner" class="loading" />
      <template v-else-if="user">
        <van-cell-group inset title="账户信息">
          <van-cell title="用户 ID" :value="String(user.id)" />
          <van-cell title="账号" :value="user.username" />
          <van-cell title="昵称" :value="user.nickname || '未设置'" />
          <van-cell title="手机号" :value="user.phone || user.username" />
          <van-cell title="余额" :value="`¥ ${user.balance}`" />
        </van-cell-group>
        <div class="logout">
          <van-button round block type="danger" @click="onLogout">退出登录</van-button>
        </div>
      </template>
      <van-empty v-else description="未登录" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getProfile, clearToken, type UserInfo } from '@/api/auth'

const router = useRouter()
const user = ref<UserInfo | null>(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await getProfile()
    user.value = res.data
  } catch {
    /* 未登录或 Token 失效：请求层已提示，停留在空态 */
    user.value = null
  } finally {
    loading.value = false
  }
})

function onLogout() {
  clearToken()
  user.value = null
  showToast('已退出登录')
  router.replace('/login')
}
</script>

<style scoped>
.profile-page {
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
.logout {
  margin: 24px 16px 0;
}
</style>
