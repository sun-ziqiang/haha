import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/demo' },
    { path: '/demo', name: 'demo', component: () => import('@/views/DemoView.vue') }
  ]
})

export default router
