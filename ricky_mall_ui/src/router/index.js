import { createRouter, createWebHistory } from 'vue-router'

// 创建路由实例 (交通警察大队)
const router = createRouter({
    // 路由模式：使用 HTML5 的 History 模式 (网址里没有难看的 # 号)
    history: createWebHistory(import.meta.env.BASE_URL),
    // 核心：路由规则配置表 (指路手册)
    routes: [
    {
        path: '/',
        name: 'home',
        // 💡 极其关键的性能优化：路由懒加载！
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
      path: '/admin/products', // 浏览器地址栏里输入的路径
      name: 'AdminProduct', // 路由的唯一名字
      // 架构师点拨：这里千万别在文件最上面 import，要用下面这种“箭头函数”懒加载！
      // 这样只有用户点进这个页面时，才会去下载这个页面的代码，极大地提升首页加载速度！
      component: () => import('@/views/admin/AdminProduct.vue') 
    }
  ]
})
// 🚦 这里的逻辑就是：平时不查证，只有去核心区域（Order页）才查证
router.beforeEach((to, from, next) => {
  // 1. 从口袋摸 Token
  const token = localStorage.getItem('sa-token')

  // 2. 看看他要去的地方是不是贴了“必须登录”的标签（meta: { requiresAuth: true }）
  if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!token) {
      // 没证？强制扭送到登录页，顺便记住他刚才想去哪
      next({
        path: '/login',
        query: { redirect: to.fullPath } 
      })
    } else {
      next() // 有证，放行！
    }
  } else {
    next() // 普通马路，随便走
  }
})
export default router