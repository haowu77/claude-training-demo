import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Dashboard',
    component: () => import('@/views/DashboardView.vue'),
    meta: {
      title: '经理人看板',
    },
  },
  {
    path: '/dashboard/:id',
    name: 'DashboardDetail',
    component: () => import('@/views/DashboardView.vue'),
    meta: {
      title: '看板详情',
    },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// Navigation guard
router.beforeEach((to, _from, next) => {
  // Set page title
  const title = to.meta.title as string
  if (title) {
    document.title = `${title} - 经理人看板`
  }
  next()
})

export default router
