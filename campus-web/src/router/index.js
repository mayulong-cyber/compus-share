import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: '登录',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    redirect: '/首页',
    children: [
      {
        path: '首页',
        name: '首页',
        component: () => import('../views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: '资源/上传',
        name: '资源上传',
        component: () => import('../views/ResourceUpload.vue'),
        meta: { title: '上传资源' }
      },
      {
        path: '资源/浏览',
        name: '资源浏览',
        component: () => import('../views/ResourceList.vue'),
        meta: { title: '资源浏览' }
      },
      {
        path: '资源/:id',
        name: '资源详情',
        component: () => import('../views/ResourceDetail.vue'),
        meta: { title: '资源详情' }
      },
      {
        path: '讨论区',
        name: '讨论区',
        component: () => import('../views/DiscussionList.vue'),
        meta: { title: '讨论区' }
      },
      {
        path: '讨论区/:id',
        name: '讨论详情',
        component: () => import('../views/DiscussionDetail.vue'),
        meta: { title: '讨论详情' }
      },
      {
        path: '消息',
        name: '消息',
        component: () => import('../views/MessageList.vue'),
        meta: { title: '私信' }
      },
      {
        path: '用户/:id',
        name: '用户主页',
        component: () => import('../views/UserHome.vue'),
        meta: { title: '用户主页' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/首页'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 页面标题
router.afterEach((to) => {
  document.title = to.meta.title || '校内资源分享平台'
})

// 路由守卫：未登录跳转登录页，已登录禁止回登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('访问令牌')
  // 未登录且目标不是登录页 → 跳登录
  if (!token && to.path !== '/login') {
    next('/login')
    return
  }
  // 已登录却去登录页 → 回首页
  if (token && to.path === '/login') {
    next('/首页')
    return
  }
  next()
})

export default router
