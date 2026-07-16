import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/storage'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/demo' },
    { path: '/demo', name: 'demo', component: () => import('@/views/DemoView.vue') },
    { path: '/register', name: 'register', component: () => import('@/views/RegisterView.vue') },
    { path: '/login', name: 'login', component: () => import('@/views/LoginView.vue') },
    { path: '/profile', name: 'profile', component: () => import('@/views/ProfileView.vue') }
  ]
})

// 路由守卫：需要登录态的页面若无 Token 则跳登录
const AUTH_REQUIRED = ['/profile']
router.beforeEach((to) => {
  if (AUTH_REQUIRED.includes(to.path) && !getToken()) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

export default router
