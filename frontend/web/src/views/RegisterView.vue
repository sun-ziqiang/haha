<template>
  <div class="auth-page">
    <van-nav-bar title="注册" left-text="返回" left-arrow @click-left="goBack" />
    <div class="form-wrap">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.username"
            name="username"
            label="手机号"
            placeholder="请输入手机号"
            type="tel"
            maxlength="11"
            :rules="[{ required: true, message: '请填写手机号' }]"
          />
          <van-field
            v-model="form.password"
            type="password"
            name="password"
            label="密码"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请填写密码' }]"
          />
          <van-field
            v-model="form.confirmPassword"
            type="password"
            name="confirmPassword"
            label="确认密码"
            placeholder="请再次输入密码"
            :rules="[{ required: true, message: '请再次输入密码' }]"
          />
        </van-cell-group>
        <div class="actions">
          <van-button round block type="primary" native-type="submit" :loading="loading">
            注册
          </van-button>
          <div class="switch">
            已有账号？<span class="link" @click="goLogin">去登录</span>
          </div>
        </div>
      </van-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { register } from '@/api/auth'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  confirmPassword: ''
})

function goBack() {
  router.back()
}
function goLogin() {
  router.replace('/login')
}

async function onSubmit() {
  if (form.password !== form.confirmPassword) {
    showToast('两次密码输入不一致')
    return
  }
  loading.value = true
  try {
    const user = await register({ ...form })
    showSuccessToast(`注册成功，欢迎 ${user.username}`)
    router.replace('/profile')
  } catch {
    /* 错误提示已由请求层统一弹出 */
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background: #f7f8fa;
}
.form-wrap {
  padding: 24px 0;
}
.actions {
  margin: 24px 16px 0;
}
.switch {
  margin-top: 16px;
  text-align: center;
  color: #969799;
  font-size: 14px;
}
.link {
  color: #1989fa;
  cursor: pointer;
}
</style>
