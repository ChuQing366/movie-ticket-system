import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/', component: () => import('../views/home/Index.vue') },
  { path: '/login', component: () => import('../views/user/Login.vue') },
  { path: '/register', component: () => import('../views/user/Register.vue') },
  { path: '/movies', component: () => import('../views/movie/List.vue') },
  { path: '/movies/:id', component: () => import('../views/movie/Detail.vue') },
  { path: '/schedule/:movieId', component: () => import('../views/schedule/List.vue') },
  { path: '/seat/:scheduleId', component: () => import('../views/seat/Index.vue'), meta: { requiresAuth: true } },
  { path: '/user/orders', component: () => import('../views/order/List.vue'), meta: { requiresAuth: true } },
  { path: '/user/orders/:id', component: () => import('../views/order/Detail.vue'), meta: { requiresAuth: true } },
  { path: '/user/profile', component: () => import('../views/user/Profile.vue'), meta: { requiresAuth: true } },
  { path: '/admin', component: () => import('../views/admin/Dashboard.vue'), meta: { requiresAuth: true, requiresAdmin: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else {
    next()
  }
})

export default router
