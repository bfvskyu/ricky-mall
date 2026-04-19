import { createRouter, createWebHistory } from 'vue-router'

// 创建路由实例 (交通警察大队)
const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
    {
        path: '/',
        name: 'home',
        component: () => import('@/views/Home.vue')
    },
    {
        path: '/login',
        name: 'login',
        component: () => import('@/views/Login.vue')
    },
    {
        // 🎯 动态路由
        path: '/order/:id',
        name: 'order',
        component: () => import('@/views/Order.vue'),
        meta: { requiresAuth: true }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/Register.vue')
    },
    {
      path: '/admin/products', 
      name: 'AdminProduct', 
      component: () => import('@/views/admin/AdminProduct.vue') 
    }
  ]
})

// 🚦 这里的逻辑就是：平时不查证，只有去核心区域（Order页）才查证
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('sa-token')

  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      next({
        path: '/login',
        query: { redirect: to.fullPath } 
      })
    } else {
      next() 
    }
  } else {
    next() 
  }
})

export default router