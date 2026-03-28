import { createRouter, createWebHistory } from 'vue-router'

// 导入组件
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import ForgotPassword from '../views/ForgotPassword.vue'
import ProductDetail from '../views/ProductDetail.vue'
import Search from '../views/Search.vue'
import UserProfile from '../views/UserProfile.vue'
import Message from '../views/Message.vue'
import Transactions from '../views/Transactions.vue'
import PostProduct from '../views/PostProduct.vue'
import EditProduct from '../views/EditProduct.vue'
import Admin from '../views/Admin.vue'
import Chat from '../views/Chat.vue'

import Activities from '../views/Activities.vue'
import ActivityDetail from '../views/ActivityDetail.vue'
import UserAgreement from '../views/UserAgreement.vue'
import PrivacyPolicy from '../views/PrivacyPolicy.vue'
import Cart from '../views/Cart.vue'
import Statistics from '../views/Statistics.vue'
import NotificationCenter from '../views/NotificationCenter.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  {
    path: '/recommend',
    name: 'Recommend',
    component: Home
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: ForgotPassword
  },
  {
    path: '/product/:id',
    name: 'ProductDetail',
    component: ProductDetail
  },
  {
    path: '/search',
    name: 'Search',
    component: Search
  },
  {
    path: '/profile',
    name: 'UserProfile',
    component: UserProfile
  },
  {
    path: '/user/:id',
    name: 'OtherUserProfile',
    component: UserProfile
  },
  {
    path: '/messages',
    name: 'Message',
    component: Message
  },
  {
    path: '/transaction/:id',
    name: 'TransactionDetail',
    component: Transactions
  },
  {
    path: '/transactions',
    name: 'Transactions',
    component: Transactions
  },
  {
    path: '/publish',
    name: 'PostProduct',
    component: PostProduct
  },
  {
    path: '/edit-product/:id',
    name: 'EditProduct',
    component: EditProduct
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin,
    meta: { requiresAuth: true, role: 'ADMIN' }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: Chat
  },
  {
    path: '/filter',
    name: 'Filter',
    component: () => import('../views/FilterPage.vue')
  },

  {
    path: '/activities',
    name: 'Activities',
    component: Activities
  },
  {
    path: '/activity/:id',
    name: 'ActivityDetail',
    component: ActivityDetail
  },
  {
    path: '/user-agreement',
    name: 'UserAgreement',
    component: UserAgreement
  },
  {
    path: '/privacy-policy',
    name: 'PrivacyPolicy',
    component: PrivacyPolicy
  },
  {
    path: '/cart',
    name: 'Cart',
    component: Cart
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: Statistics,
    meta: { requiresAuth: true, role: 'ADMIN' }
  },
  {
    path: '/notifications',
    name: 'NotificationCenter',
    component: NotificationCenter,
    meta: { requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 获取token
  const token = localStorage.getItem('token')
  
  // 不需要登录的页面
  const publicPages = ['/login', '/register', '/forgot-password', '/', '/search', '/filter', '/user-agreement', '/privacy-policy']
  
  // 检查是否为公开页面（支持动态路由）
  const isPublic = publicPages.some(page => {
    // 精确匹配
    if (to.path === page) {
      return true
    }
    return false
  })
  
  // 动态路由匹配
  const isProductDetail = to.path.match(/^\/product\/\d+$/)  
  const isEditProduct = to.path.match(/^\/edit-product\/\d+$/)  
  
  // 检查是否需要特定角色
  const requiresAdmin = to.meta.role === 'ADMIN'
  
  // 获取用户信息
  const userInfo = localStorage.getItem('userInfo')
  const isAdmin = userInfo ? JSON.parse(userInfo).role && JSON.parse(userInfo).role.toUpperCase() === 'ADMIN' : false
  
  // 允许访问的情况：
  // 1. 公开页面
  // 2. 产品详情页
  // 3. 编辑产品页
  // 4. 已登录用户访问需要登录的页面
  // 5. 管理员访问需要管理员权限的页面
  const canAccess = 
    isPublic || 
    isProductDetail || 
    isEditProduct ||
    (token && !requiresAdmin) || 
    (token && isAdmin)
  
  if (requiresAdmin && !isAdmin) {
    // 需要管理员权限，普通用户跳转到首页
    next('/')
  } else if (!canAccess) {
    // 没有权限访问，跳转到登录页
    next('/login')
  } else {
    // 允许访问
    next()
  }
})

export default router