<template>
  <view class="user-profile-page">
    <!-- 顶部用户信息卡片 -->
    <view class="user-header-card">
      <view class="user-info-section">
        <view class="avatar-container">
          <view class="user-avatar-wrapper">
            <image 
              class="user-avatar" 
              :src="getUserAvatar(userInfo.avatar)" 
              mode="aspectFill"
            />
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
          v-if="isLoggedIn"
          :class="['follow-btn', { 'active': isFollowing }]"
          @click="toggleFollow"
        >
          {{ isFollowing ? '已关注' : '关注' }}
        </button>
        <button 
          v-if="isLoggedIn"
          class="contact-btn"
          @click="contactUser"
        >
          联系TA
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
    
    <!-- 用户商品列表 -->
    <view class="section-card">
      <view class="section-header">
        <text class="section-title">TA的商品</text>
        <text class="section-count">共{{ products.length }}件</text>
      </view>
      <view v-if="products.length > 0" class="products-grid">
        <view 
          v-for="product in products" 
          :key="product.id"
          class="product-item"
          @click="goToProductDetail(product.id)"
        >
          <image 
            class="product-image" 
            :src="getProductImage(product)" 
            mode="aspectFill"
          />
          <view class="product-info">
            <text class="product-name">{{ product.name || product.title }}</text>
            <text class="product-price">¥{{ product.price }}</text>
          </view>
        </view>
      </view>
      <view v-else class="empty-state">
        <text class="empty-text">暂无商品</text>
      </view>
    </view>
    
    <!-- 用户评价列表 -->
    <view class="section-card">
      <view class="section-header">
        <text class="section-title">TA的评价</text>
        <text class="section-count">共{{ reviews.length }}条</text>
      </view>
      <view v-if="reviews.length > 0" class="reviews-list">
        <view 
          v-for="review in reviews" 
          :key="review.id"
          class="review-item"
        >
          <view class="review-header">
            <view class="review-rating">
              <text v-for="i in 5" :key="i" class="star">
                {{ i <= review.rating ? '★' : '☆' }}
              </text>
            </view>
            <text class="review-date">{{ formatDate(review.createdAt) }}</text>
          </view>
          <text class="review-content">{{ review.content }}</text>
        </view>
      </view>
      <view v-else class="empty-state">
        <text class="empty-text">暂无评价</text>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import * as userApi from '../../api/user'
import * as productApi from '../../api/product'

const userStore = useUserStore()

const targetUserId = ref('')
const userInfo = ref({
  id: '',
  username: '加载中...',
  avatar: '',
  fanCount: 0
})
const products = ref([])
const reviews = ref([])
const creditInfo = ref({
  currentLevel: '普通',
  currentScore: 0
})
const isFollowing = ref(false)
const loading = ref(true)

const isLoggedIn = computed(() => userStore.isLoggedIn)

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getCreditLevelClass = (level) => {
  const classes = {
    '普通': 'credit-normal',
    '良好': 'credit-good',
    '优秀': 'credit-excellent',
    '精英': 'credit-elite',
    '大师': 'credit-master'
  }
  return classes[level] || 'credit-normal'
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

const getProductImage = (product) => {
  if (!product) return '/static/images/placeholder.png'
  
  let image = ''
  
  if (product.images) {
    if (typeof product.images === 'string') {
      try {
        const imagesArray = JSON.parse(product.images)
        if (Array.isArray(imagesArray) && imagesArray.length > 0) {
          image = imagesArray[0]
        }
      } catch (e) {}
    } else if (Array.isArray(product.images) && product.images.length > 0) {
      image = product.images[0]
    }
  }
  
  if (!image && product.image) {
    image = typeof product.image === 'string' ? product.image.split(',')[0] : ''
  }
  
  if (image) {
    if (!image.startsWith('http://') && !image.startsWith('https://')) {
      image = image.replace('http://localhost:8880', '')
      image = image.replace('http://localhost:8083', '')
      
      if (!image.startsWith('/')) {
        image = '/' + image
      }
      
      image = 'http://localhost:8083' + image
    }
  } else {
    image = '/static/images/placeholder.png'
  }
  
  return image
}

const loadUserData = async () => {
  if (!targetUserId.value) return
  
  loading.value = true
  
  try {
    // 加载用户基本信息
    const userData = await userApi.getUserById(targetUserId.value)
    if (userData) {
      userInfo.value = {
        id: userData.id,
        username: userData.username,
        avatar: userData.avatar,
        fanCount: userData.fanCount || 0
      }
    }
    
    // 加载用户商品
    try {
      const productsData = await productApi.getProducts(1, 100, null, targetUserId.value, 'latest', null)
      products.value = (productsData.list || []).filter(p => p.userId === parseInt(targetUserId.value))
    } catch (e) {
      console.error('加载用户商品失败:', e)
      products.value = []
    }
    
    // 加载用户评价
    try {
      const reviewsData = await userApi.getUserReviewsById(targetUserId.value)
      reviews.value = reviewsData || []
    } catch (e) {
      console.error('加载用户评价失败:', e)
      reviews.value = []
    }
    
  } catch (error) {
    console.error('加载用户数据失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const toggleFollow = () => {
  isFollowing.value = !isFollowing.value
  uni.showToast({
    title: isFollowing.value ? '关注成功' : '已取消关注',
    icon: 'success'
  })
}

const contactUser = () => {
  uni.navigateTo({
    url: `/pages/chat/chat?userId=${targetUserId.value}&username=${encodeURIComponent(userInfo.value.username)}`
  })
}

const goToProductDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const goToLogin = () => {
  uni.navigateTo({ url: '/pages/login/login' })
}

onLoad((options) => {
  if (options.userId) {
    targetUserId.value = options.userId
    loadUserData()
  } else {
    uni.showToast({ title: '用户不存在', icon: 'none' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  }
})
</script>

<style scoped>
.user-profile-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding-bottom: 24rpx;
}

/* 用户头部卡片 */
.user-header-card {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border-radius: 0 0 32rpx 32rpx;
  padding: 48rpx 32rpx 32rpx;
  margin-bottom: 24rpx;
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
}

.user-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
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

.contact-btn {
  flex: 1;
  height: 72rpx;
  background: white;
  color: #FF7A00;
  border: none;
  border-radius: 36rpx;
  font-size: 24rpx;
  font-weight: 600;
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

/* 区块卡片 */
.section-card {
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
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
}

.section-count {
  font-size: 22rpx;
  color: #6b7280;
}

/* 商品网格 */
.products-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.product-item {
  background: #f9fafb;
  border-radius: 16rpx;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 200rpx;
  background: #f5f5f5;
}

.product-info {
  padding: 16rpx;
}

.product-name {
  display: block;
  font-size: 24rpx;
  color: #111827;
  margin-bottom: 8rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #FF7A00;
}

/* 评价列表 */
.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.review-item {
  background: #f9fafb;
  border-radius: 16rpx;
  padding: 16rpx;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.review-rating {
  color: #FFB020;
  font-size: 24rpx;
}

.review-rating .star {
  margin-right: 4rpx;
}

.review-date {
  font-size: 22rpx;
  color: #9ca3af;
}

.review-content {
  font-size: 24rpx;
  color: #4b5563;
  line-height: 1.5;
}

/* 空状态 */
.empty-state {
  padding: 40rpx 0;
  text-align: center;
}

.empty-text {
  font-size: 26rpx;
  color: #9ca3af;
}
</style>
