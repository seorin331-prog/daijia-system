import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import { useUserStore } from '@/stores/user'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requireAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer', requireAuth: true }
      },

      // 订单管理
      {
        path: 'order',
        name: 'Order',
        redirect: '/order/list',
        meta: { title: '订单管理', icon: 'List' },
        children: [
          {
            path: 'list',
            name: 'OrderList',
            component: () => import('@/views/order/list/index.vue'),
            meta: { title: '订单列表', requireAuth: true }
          },
          {
            path: 'detail/:id',
            name: 'OrderDetail',
            component: () => import('@/views/order/detail/index.vue'),
            meta: { title: '订单详情', hidden: true, requireAuth: true }
          }
        ]
      },

      // 司机管理
      {
        path: 'driver',
        name: 'Driver',
        redirect: '/driver/list',
        meta: { title: '司机管理', icon: 'User' },
        children: [
          {
            path: 'list',
            name: 'DriverList',
            component: () => import('@/views/driver/list/index.vue'),
            meta: { title: '司机列表', requireAuth: true }
          },
          {
            path: 'auth',
            name: 'DriverAuth',
            component: () => import('@/views/driver/auth/index.vue'),
            meta: { title: '认证审核', requireAuth: true }
          }
        ]
      },

      // 乘客管理
      {
        path: 'passenger',
        name: 'Passenger',
        component: () => import('@/views/passenger/index.vue'),
        meta: { title: '乘客管理', icon: 'Avatar', requireAuth: true }
      },

      // 统计报表
      {
        path: 'report',
        name: 'Report',
        redirect: '/report/order',
        meta: { title: '统计报表', icon: 'DataAnalysis' },
        children: [
          {
            path: 'order',
            name: 'ReportOrder',
            component: () => import('@/views/report/order/index.vue'),
            meta: { title: '订单统计', requireAuth: true }
          },
          {
            path: 'income',
            name: 'ReportIncome',
            component: () => import('@/views/report/income/index.vue'),
            meta: { title: '收入统计', requireAuth: true }
          }
        ]
      },

      // 系统管理
      {
        path: 'system',
        name: 'System',
        redirect: '/system/user',
        meta: { title: '系统管理', icon: 'Setting' },
        children: [
          {
            path: 'user',
            name: 'SystemUser',
            component: () => import('@/views/system/user/index.vue'),
            meta: { title: '用户管理', requireAuth: true, permission: 'sys:user:list' }
          },
          {
            path: 'role',
            name: 'SystemRole',
            component: () => import('@/views/system/role/index.vue'),
            meta: { title: '角色管理', requireAuth: true, permission: 'sys:role:list' }
          },
          {
            path: 'menu',
            name: 'SystemMenu',
            component: () => import('@/views/system/menu/index.vue'),
            meta: { title: '菜单管理', requireAuth: true, permission: 'sys:menu:list' }
          },
          {
            path: 'log',
            name: 'SystemLog',
            component: () => import('@/views/system/log/index.vue'),
            meta: { title: '操作日志', requireAuth: true }
          }
        ]
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  NProgress.start()
  document.title = `${to.meta.title || '代驾管理系统'} - 代驾出行系统`

  const userStore = useUserStore()
  const token = userStore.token

  if (to.meta.requireAuth && !token) {
    next({ path: '/login', query: { redirect: to.fullPath } })
  } else if (to.path === '/login' && token) {
    next('/')
  } else {
    next()
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
