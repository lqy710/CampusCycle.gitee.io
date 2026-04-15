<template>
  <view class="profile-page">
    <!-- 顶部用户信息卡片 -->
    <view class="user-header-card">
      <view class="user-info-section">
        <view class="avatar-container">
          <view class="user-avatar-wrapper" @click="handleAvatarClick">
            <image 
              class="user-avatar" 
              :src="getUserAvatar(userInfo.avatar)" 
              mode="aspectFill"
            />
            <view class="avatar-overlay" v-if="isCurrentUser">
              <text class="overlay-icon">📷</text>
              <text class="overlay-text">更换头像</text>
            </view>
          </view>
        </view>
        
        <view class="user-details">
          <text class="user-name">{{ userInfo.username }}</text>
          <text class="user-role">普通用户</text>
          
          <view class="credit-level" v-if="creditInfo.currentLevel">
            <view class="credit-avatar" :class="getCreditLevelClass(creditInfo.currentLevel)">
              {{ creditInfo.currentLevel.charAt(0) }}
            </view>
            <text class="credit-level-text">{{ creditInfo.currentLevel }} ({{ creditInfo.currentScore }}分)</text>
          </view>
        </view>
      </view>
      
      <view class="user-stats">
        <view class="stat-item">
          <text class="stat-number">{{ products.length }}</text>
          <text class="stat-label">发布商品</text>
        </view>
        <view class="stat-item">
          <text class="stat-number">{{ reviews.length }}</text>
          <text class="stat-label">评价数量</text>
        </view>
        <view class="stat-item">
          <text class="stat-number">{{ userInfo.fanCount || 0 }}</text>
          <text class="stat-label">粉丝</text>
        </view>
      </view>
      
      <view class="action-buttons">
        <button 
          v-if="!isCurrentUser && isLoggedIn"
          :class="['follow-btn', { 'active': isFollowing }]"
          @click="toggleFollow"
        >
          {{ isFollowing ? '已关注' : '关注' }}
        </button>
        <button 
          v-if="!isLoggedIn"
          class="login-btn"
          @click="goToLogin"
        >
          登录
        </button>
      </view>
    </view>
    
    <!-- 订单状态快捷入口 -->
    <view class="order-shortcuts" v-if="isCurrentUser">
      <view class="section-header">
        <text class="section-title">我的订单</text>
        <text class="section-more" @click="goToMyTransactions">全部订单 ></text>
      </view>
      <view class="order-shortcuts-grid">
        <view class="order-shortcut-item" @click="goToMyTransactionsWithFilter(0)">
          <view class="shortcut-icon-wrapper">
            <text class="shortcut-icon">⏳</text>
            <view class="shortcut-badge" v-if="orderCounts.pending > 0">{{ orderCounts.pending }}</view>
          </view>
          <text class="shortcut-label">待确认</text>
        </view>
        <view class="order-shortcut-item" @click="goToMyTransactionsWithFilter(1)">
          <view class="shortcut-icon-wrapper">
            <text class="shortcut-icon">🚚</text>
            <view class="shortcut-badge" v-if="orderCounts.processing > 0">{{ orderCounts.processing }}</view>
          </view>
          <text class="shortcut-label">进行中</text>
        </view>
        <view class="order-shortcut-item" @click="goToMyTransactionsWithFilter(2)">
          <view class="shortcut-icon-wrapper">
            <text class="shortcut-icon">✅</text>
          </view>
          <text class="shortcut-label">已完成</text>
        </view>
        <view class="order-shortcut-item" @click="goToMyTransactionsWithFilter(3)">
          <view class="shortcut-icon-wrapper">
            <text class="shortcut-icon">❌</text>
          </view>
          <text class="shortcut-label">已取消</text>
        </view>
      </view>
    </view>
    
    <!-- 功能宫格模块 -->
    <view class="function-grid">
      <view class="section-header">
        <text class="section-title">我的服务</text>
      </view>
      <view class="grid-container">
        <view class="grid-item" @click="goToMyProducts">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">📦</text>
          </view>
          <text class="grid-label">{{ isCurrentUser ? '我的商品' : '商品' }}</text>
          <text class="grid-count">{{ products.length }}</text>
        </view>
        <view class="grid-item" @click="goToMyReservations" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">📋</text>
          </view>
          <text class="grid-label">我的预定</text>
        </view>
        <view class="grid-item" @click="goToCart" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">🛒</text>
          </view>
          <text class="grid-label">购物车</text>
          <text class="grid-count">{{ cartCount }}</text>
        </view>
        <view class="grid-item" @click="goToMyFavorites" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">⭐</text>
          </view>
          <text class="grid-label">我的收藏</text>
          <text class="grid-count">{{ favorites.length }}</text>
        </view>
        <view class="grid-item" @click="goToMyActivities" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">📅</text>
          </view>
          <text class="grid-label">我的活动</text>
          <text class="grid-count">{{ userActivities.length }}</text>
        </view>
        <view class="grid-item" @click="goToMyReviews">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">🌟</text>
          </view>
          <text class="grid-label">{{ isCurrentUser ? '我的评价' : '评价' }}</text>
          <text class="grid-count">{{ reviews.length }}</text>
        </view>
        <view class="grid-item" @click="goToCredit" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">🏆</text>
          </view>
          <text class="grid-label">信用管理</text>
          <text class="grid-count">{{ creditInfo.currentScore }}分</text>
        </view>
        <view class="grid-item" @click="goToNotifications" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">🔔</text>
            <view class="notification-dot" v-if="hasUnreadNotifications"></view>
          </view>
          <text class="grid-label">通知中心</text>
        </view>
        <view class="grid-item" @click="goToSettings" v-if="isCurrentUser">
          <view class="grid-icon-wrapper">
            <text class="grid-icon">⚙️</text>
          </view>
          <text class="grid-label">个人设置</text>
        </view>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { useFavoriteStore } from '../../stores/favorite'
import * as userApi from '../../api/user'
import * as productApi from '../../api/product'
import * as transactionApi from '../../api/transactions'
import * as activityApi from '../../api/activity'
import * as cartApi from '../../api/cart'

const userStore = useUserStore()
const favoriteStore = useFavoriteStore()

const products = ref([])
const transactions = ref([])
const reviews = ref([])
const favorites = ref([])
const userActivities = ref([])
const creditInfo = ref({
  currentLevel: '普通',
  currentScore: 0,
  totalEvaluations: 0,
  positiveEvaluations: 0,
  negativeEvaluations: 0,
  positiveRate: 0
})
const isFollowing = ref(false)
const hasUnreadNotifications = ref(false)
const cartCount = ref(0)

const isLoggedIn = computed(() => userStore.isLoggedIn)
const isCurrentUser = computed(() => {
  return isLoggedIn.value
})

const userInfo = computed(() => userStore.userInfo || {
  id: '',
  username: '未登录用户',
  avatar: '',
  email: '',
  phone: '',
  fanCount: 0
})

const orderCounts = computed(() => {
  const counts = {
    pending: 0,
    processing: 0,
    completed: 0,
    cancelled: 0
  }
  
  transactions.value.forEach(transaction => {
    switch (transaction.status) {
      case 0:
        counts.pending++
        break
      case 1:
        counts.processing++
        break
      case 2:
        counts.completed++
        break
      case 3:
        counts.cancelled++
        break
    }
  })
  
  return counts
})

const getCreditLevelClass = (level) => {
  switch (level) {
    case '普通':
      return 'credit-normal'
    case '良好':
      return 'credit-good'
    case '优秀':
      return 'credit-excellent'
    case '精英':
      return 'credit-elite'
    case '大师':
      return 'credit-master'
    default:
      return ''
  }
}

const getUserAvatar = (avatar) => {
  if (!avatar) return '/static/images/default-avatar.svg'
  
  let avatarUrl = avatar
  
  if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
    avatarUrl = avatarUrl.replace('http://localhost:8880', '')
    avatarUrl = avatarUrl.replace('http://localhost:8083', '')
    
    if (!avatarUrl.startsWith('/')) {
      avatarUrl = '/' + avatarUrl
    }
    
    avatarUrl = 'http://localhost:8083' + avatarUrl
  }
  
  return avatarUrl
}

const handleAvatarClick = () => {
  if (!isCurrentUser.value) return
  
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      try {
        const tempFilePath = res.tempFilePaths[0]
        const formData = new FormData()
        formData.append('avatar', tempFilePath)
        
        uni.showLoading({ title: '上传中...' })
        const response = await userApi.uploadAvatar(formData)
        
        if (response) {
          userStore.updateUserInfo({ avatar: response.avatar })
          uni.showToast({ title: '头像上传成功', icon: 'success' })
        }
      } catch (error) {
        console.error('上传头像失败:', error)
        uni.showToast({ title: '上传失败，请重试', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    }
  })
}

const toggleFollow = () => {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  
  isFollowing.value = !isFollowing.value
  uni.showToast({
    title: isFollowing.value ? '已关注' : '已取消关注',
    icon: 'success'
  })
}

const goToHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

const goToProductDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const goToUserProfile = (targetUserId) => {
  uni.navigateTo({ url: `/pages/user-profile/index?userId=${targetUserId}` })
}

const goToNotifications = () => {
  uni.navigateTo({ url: '/pages/notifications/index' })
}

const goToMyProducts = () => {
  uni.navigateTo({ url: '/pages/my-products/index' })
}

const goToMyReservations = () => {
  uni.navigateTo({ url: '/pages/my-reservations/index' })
}

const goToCart = () => {
  uni.navigateTo({ url: '/pages/cart/cart' })
}

const goToMyTransactions = () => {
  uni.navigateTo({ url: '/pages/my-transactions/index' })
}

const goToMyTransactionsWithFilter = (status) => {
  uni.navigateTo({ url: `/pages/my-transactions/index?status=${status}` })
}

const goToMyFavorites = () => {
  uni.navigateTo({ url: '/pages/my-favorites/index' })
}

const goToMyReviews = () => {
  uni.navigateTo({ url: '/pages/my-reviews/index' })
}

const goToCredit = () => {
  uni.navigateTo({ url: '/pages/credit/index' })
}

const goToSettings = () => {
  uni.navigateTo({ url: '/pages/settings/index' })
}

const goToMyActivities = () => {
  uni.navigateTo({ url: '/pages/activities/activities?tab=my' })
}

const goToLogin = () => {
  uni.navigateTo({ url: '/pages/login/login' })
}

const loadUserData = async () => {
  if (!isLoggedIn.value) {
    return
  }
  
  if (!userStore.userInfo) {
    try {
      await userStore.initUserInfo()
    } catch (error) {
      console.error('初始化用户信息失败:', error)
    }
  }
  
  try {
    try {
      const currentUser = await userApi.getCurrentUser()
      
      if (currentUser.avatar) {
        let avatarUrl = currentUser.avatar
        if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
          avatarUrl = avatarUrl.replace('http://localhost:8880', '')
          avatarUrl = avatarUrl.replace('http://localhost:8083', '')
          
          if (!avatarUrl.startsWith('/')) {
            avatarUrl = '/' + avatarUrl
          }
          
          avatarUrl = 'http://localhost:8083' + avatarUrl
        }
        currentUser.avatar = avatarUrl
      }
      
      userStore.userInfo = {
        ...currentUser,
        fanCount: currentUser.fanCount || 0
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
    
    try {
      const userProducts = await productApi.getProducts(1, 100, null, null, 'latest', null)
      const productList = userProducts.list || []
      products.value = productList.map(product => {
        if (product.images) {
          if (Array.isArray(product.images)) {
            product.images = product.images.map(image => {
              if (!image.startsWith('http://') && !image.startsWith('https://')) {
                image = image.replace('http://localhost:8880', '')
                image = image.replace('http://localhost:8083', '')
                if (!image.startsWith('/')) {
                  image = '/' + image
                }
                return 'http://localhost:8083' + image
              }
              return image
            })
          } else if (typeof product.images === 'string') {
            try {
              const imagesArray = JSON.parse(product.images)
              if (Array.isArray(imagesArray)) {
                product.images = imagesArray.map(image => {
                  if (!image.startsWith('http://') && !image.startsWith('https://')) {
                    image = image.replace('http://localhost:8880', '')
                    image = image.replace('http://localhost:8083', '')
                    if (!image.startsWith('/')) {
                      image = '/' + image
                    }
                    return 'http://localhost:8083' + image
                  }
                  return image
                })
              }
            } catch (e) {
              console.error('解析images字段失败:', e)
            }
          }
        }
        if (product.image) {
          if (!product.image.startsWith('http://') && !product.image.startsWith('https://')) {
            product.image = product.image.replace('http://localhost:8880', '')
            product.image = product.image.replace('http://localhost:8083', '')
            if (!product.image.startsWith('/')) {
              product.image = '/' + product.image
            }
            product.image = 'http://localhost:8083' + product.image
          }
        }
        return product
      })
    } catch (error) {
      console.error('加载用户商品失败:', error)
      products.value = []
    }
    
    try {
      const userTransactions = await transactionApi.getTransactionList()
      const transactionList = userTransactions.data || []
      transactions.value = transactionList.map(transaction => {
        if (transaction.productImage) {
          if (!transaction.productImage.startsWith('http://') && !transaction.productImage.startsWith('https://')) {
            transaction.productImage = transaction.productImage.replace('http://localhost:8880', '')
            transaction.productImage = transaction.productImage.replace('http://localhost:8083', '')
            if (!transaction.productImage.startsWith('/')) {
              transaction.productImage = '/' + transaction.productImage
            }
            transaction.productImage = 'http://localhost:8083' + transaction.productImage
          }
        }
        return transaction
      })
    } catch (error) {
      console.error('加载用户交易失败:', error)
      transactions.value = []
    }
    
    try {
      const userReviews = await userApi.getUserReviews()
      const reviewList = userReviews || []
      reviews.value = reviewList.map(review => {
        if (review.images) {
          if (Array.isArray(review.images)) {
            review.images = review.images.map(image => {
              if (!image.startsWith('http://') && !image.startsWith('https://')) {
                image = image.replace('http://localhost:8880', '')
                image = image.replace('http://localhost:8083', '')
                if (!image.startsWith('/')) {
                  image = '/' + image
                }
                return 'http://localhost:8083' + image
              }
              return image
            })
          } else if (typeof review.images === 'string') {
            if (!review.images.startsWith('http://') && !review.images.startsWith('https://')) {
              review.images = review.images.replace('http://localhost:8880', '')
              review.images = review.images.replace('http://localhost:8083', '')
              if (!review.images.startsWith('/')) {
                review.images = '/' + review.images
              }
              review.images = 'http://localhost:8083' + review.images
            }
          }
        }
        return review
      })
    } catch (error) {
      console.error('加载用户评价失败:', error)
      reviews.value = []
    }
    
    try {
      const userCredit = await userApi.getUserCredit()
      if (userCredit) {
        creditInfo.value = userCredit
      }
    } catch (error) {
      console.error('加载用户信用信息失败:', error)
    }
    
    try {
      const favoriteList = await favoriteStore.getFavorites()
      favorites.value = (Array.isArray(favoriteList) ? favoriteList : []).map(favorite => {
        const product = favorite.product || favorite
        if (product) {
          if (product.images) {
            if (Array.isArray(product.images)) {
              product.images = product.images.map(image => {
                if (!image.startsWith('http://') && !image.startsWith('https://')) {
                  image = image.replace('http://localhost:8880', '')
                  image = image.replace('http://localhost:8083', '')
                  if (!image.startsWith('/')) {
                    image = '/' + image
                  }
                  return 'http://localhost:8083' + image
                }
                return image
              })
            } else if (typeof product.images === 'string') {
              try {
                const imagesArray = JSON.parse(product.images)
                if (Array.isArray(imagesArray)) {
                  product.images = imagesArray.map(image => {
                    if (!image.startsWith('http://') && !image.startsWith('https://')) {
                      image = image.replace('http://localhost:8880', '')
                      image = image.replace('http://localhost:8083', '')
                      if (!image.startsWith('/')) {
                        image = '/' + image
                      }
                      return 'http://localhost:8083' + image
                    }
                    return image
                  })
                }
              } catch (e) {
                console.error('解析收藏商品images字段失败:', e)
              }
            }
          }
          if (product.image) {
            if (!product.image.startsWith('http://') && !product.image.startsWith('https://')) {
              product.image = product.image.replace('http://localhost:8880', '')
              product.image = product.image.replace('http://localhost:8083', '')
              if (!product.image.startsWith('/')) {
                product.image = '/' + product.image
              }
              product.image = 'http://localhost:8083' + product.image
            }
          }
          if (product.productImage) {
            if (!product.productImage.startsWith('http://') && !product.productImage.startsWith('https://')) {
              product.productImage = product.productImage.replace('http://localhost:8880', '')
              product.productImage = product.productImage.replace('http://localhost:8083', '')
              if (!product.productImage.startsWith('/')) {
                product.productImage = '/' + product.productImage
              }
              product.productImage = 'http://localhost:8083' + product.productImage
            }
          }
        }
        return favorite
      })
    } catch (error) {
      console.error('加载用户收藏失败:', error)
      favorites.value = []
    }
    
    try {
      const userActivitiesData = await activityApi.getUserActivities()
      const activityList = userActivitiesData || []
      userActivities.value = activityList.map(activity => {
        if (activity.posterUrl) {
          if (!activity.posterUrl.startsWith('http://') && !activity.posterUrl.startsWith('https://')) {
            activity.posterUrl = activity.posterUrl.replace('http://localhost:8880', '')
            activity.posterUrl = activity.posterUrl.replace('http://localhost:8083', '')
            if (!activity.posterUrl.startsWith('/')) {
              activity.posterUrl = '/' + activity.posterUrl
            }
            activity.posterUrl = 'http://localhost:8083' + activity.posterUrl
          }
        }
        return activity
      })
    } catch (error) {
      console.error('加载用户活动失败:', error)
      userActivities.value = []
    }
    
    try {
      const cartData = await cartApi.getCartItems()
      if (Array.isArray(cartData)) {
        cartCount.value = cartData.length || 0
      } else {
        cartCount.value = 0
      }
    } catch (error) {
      console.error('加载购物车数量失败:', error)
      cartCount.value = 0
    }
    
  } catch (error) {
    console.error('加载用户数据失败:', error)
  }
}

onMounted(() => {
  loadUserData()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding-bottom: 24rpx;
}

.user-header-card {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border-radius: 0 0 32rpx 32rpx;
  padding: 48rpx 32rpx 32rpx;
  margin-bottom: 32rpx;
}

.user-info-section {
  display: flex;
  align-items: center;
  gap: 24rpx;
  margin-bottom: 32rpx;
}

.avatar-container {
  flex-shrink: 0;
}

.user-avatar-wrapper {
  position: relative;
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  overflow: hidden;
  border: 4rpx solid rgba(255, 255, 255, 0.3);
  cursor: pointer;
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
  padding: 8rpx;
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.overlay-icon {
  font-size: 20rpx;
}

.overlay-text {
  font-size: 16rpx;
}

.user-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.user-name {
  font-size: 32rpx;
  font-weight: 700;
  line-height: 1.2;
}

.user-role {
  font-size: 24rpx;
  opacity: 0.9;
}

.credit-level {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 8rpx;
}

.credit-avatar {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 600;
  color: white;
}

.credit-normal {
  background: rgba(255, 255, 255, 0.3);
}

.credit-good {
  background: rgba(16, 185, 129, 0.8);
}

.credit-excellent {
  background: rgba(59, 130, 246, 0.8);
}

.credit-elite {
  background: rgba(139, 92, 246, 0.8);
}

.credit-master {
  background: rgba(245, 158, 11, 0.8);
}

.credit-level-text {
  font-size: 20rpx;
  opacity: 0.9;
}

.user-stats {
  display: flex;
  justify-content: space-around;
  padding: 24rpx 0;
  border-top: 1rpx solid rgba(255, 255, 255, 0.2);
  border-bottom: 1rpx solid rgba(255, 255, 255, 0.2);
  margin-bottom: 24rpx;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  display: block;
  font-size: 20rpx;
  opacity: 0.9;
  margin-top: 4rpx;
}

.action-buttons {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
}

.follow-btn {
  flex: 1;
  height: 72rpx;
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border: 2rpx solid rgba(255, 255, 255, 0.4);
  border-radius: 36rpx;
  font-size: 24rpx;
  font-weight: 600;
}

.follow-btn.active {
  background: white;
  color: #FF7A00;
}

.login-btn {
  flex: 1;
  height: 72rpx;
  background: white;
  color: #FF7A00;
  border: 2rpx solid rgba(255, 255, 255, 0.4);
  border-radius: 36rpx;
  font-size: 24rpx;
  font-weight: 600;
}

.order-shortcuts {
  background: white;
  border-radius: 24rpx;
  padding: 24rpx;
  margin: 0 24rpx 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
}

.section-more {
  font-size: 20rpx;
  color: #6b7280;
  display: flex;
  align-items: center;
  gap: 4rpx;
}

.order-shortcuts-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
}

.order-shortcut-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 0;
  border-radius: 16rpx;
  transition: all 0.3s ease;
}

.order-shortcut-item:active {
  background: #f3f4f6;
}

.shortcut-icon-wrapper {
  position: relative;
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #f3f4f6;
  display: flex;
  align-items: center;
  justify-content: center;
}

.shortcut-icon {
  font-size: 40rpx;
}

.shortcut-badge {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  background: #ef4444;
  color: white;
  font-size: 16rpx;
  font-weight: 600;
  min-width: 32rpx;
  height: 32rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.shortcut-label {
  font-size: 20rpx;
  color: #6b7280;
  text-align: center;
}

.function-grid {
  background: white;
  border-radius: 24rpx;
  padding: 24rpx;
  margin: 0 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24rpx;
}

.grid-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx 0;
  border-radius: 16rpx;
  transition: all 0.3s ease;
}

.grid-item:active {
  background: #f3f4f6;
}

.grid-icon-wrapper {
  position: relative;
  width: 80rpx;
  height: 80rpx;
  border-radius: 16rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.grid-icon {
  font-size: 40rpx;
  color: white;
}

.notification-dot {
  position: absolute;
  top: -4rpx;
  right: -4rpx;
  width: 16rpx;
  height: 16rpx;
  border-radius: 8rpx;
  background: #ef4444;
}

.grid-label {
  font-size: 20rpx;
  color: #111827;
  text-align: center;
  font-weight: 500;
}

.grid-count {
  font-size: 18rpx;
  color: #9ca3af;
  font-weight: 600;
}
</style>
