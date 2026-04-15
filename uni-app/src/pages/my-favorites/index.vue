<template>
  <view class="my-favorites-page">
    <view class="favorites-list">
      <view
        v-for="favorite in favorites"
        :key="favorite.id"
        class="favorite-card"
      >
        <view class="favorite-card-image">
          <image
            :src="getProductImage(favorite)"
            mode="aspectFill"
            class="favorite-img"
          ></image>
        </view>
        <view class="favorite-card-content">
          <text class="favorite-title">{{ favorite.name || favorite.title }}</text>
          <view class="favorite-meta">
            <text class="category">{{ favorite.categoryName }}</text>
            <text class="time">{{ formatDate(favorite.createdAt) }}</text>
          </view>
          <view class="favorite-footer">
            <text class="favorite-price">¥{{ favorite.price }}</text>
            <view class="favorite-actions">
              <button
                class="action-btn primary"
                @click="goToProductDetail(favorite.id)"
              >
                查看详情
              </button>
              <button
                class="action-btn danger"
                @click="removeFavorite(favorite.id)"
              >
                取消收藏
              </button>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <view v-if="favorites.length === 0" class="empty-state">
      <view class="empty-content">
        <text class="empty-icon">⭐</text>
        <text class="empty-title">暂无收藏记录</text>
        <text class="empty-desc">还没有收藏商品，去浏览商品并收藏感兴趣的商品吧！</text>
        <button class="primary-btn" @click="goToHome">去浏览商品</button>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useFavoriteStore } from '../../stores/favorite'

const favoriteStore = useFavoriteStore()
const favorites = ref([])

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getProductImage = (product) => {
  if (!product) return '/static/images/placeholder.png'
  let imageUrl = product.productImage || product.image || ''
  
  if (!imageUrl && product.images) {
    try {
      if (typeof product.images === 'string') {
        const imagesArray = JSON.parse(product.images)
        if (Array.isArray(imagesArray) && imagesArray.length > 0) {
          imageUrl = imagesArray[0]
        }
      } else if (Array.isArray(product.images) && product.images.length > 0) {
        imageUrl = product.images[0]
      }
    } catch (e) {
      console.error('解析images字段失败:', e)
    }
  }
  
  if (imageUrl && !imageUrl.startsWith('http://') && !imageUrl.startsWith('https://')) {
    imageUrl = imageUrl.replace('http://localhost:8880', '').replace('http://localhost:8083', '')
    if (!imageUrl.startsWith('/')) imageUrl = '/' + imageUrl
    imageUrl = 'http://localhost:8083' + imageUrl
  }
  
  return imageUrl || '/static/images/placeholder.png'
}

const goToProductDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const removeFavorite = async (productId) => {
  uni.showModal({
    title: '确认取消',
    content: '确定要取消收藏这个商品吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '取消中...' })
          await favoriteStore.removeFavorite(productId)
          favorites.value = favoriteStore.favorites || []
          uni.showToast({ title: '已取消收藏', icon: 'success' })
        } catch (error) {
          console.error('取消收藏失败:', error)
          uni.showToast({ title: '取消失败，请重试', icon: 'none' })
        } finally {
          uni.hideLoading()
        }
      }
    }
  })
}

const goToHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

const loadFavorites = async () => {
  try {
    uni.showLoading({ title: '加载中...' })
    const favoriteList = await favoriteStore.getFavorites()
    favorites.value = Array.isArray(favoriteList) ? favoriteList : []
  } catch (error) {
    console.error('加载收藏失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.my-favorites-page {
  min-height: 100vh;
  background-color: #f9fafb;
}

.favorites-list {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.favorite-card {
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.favorite-card-image {
  width: 100%;
  height: 320rpx;
  overflow: hidden;
}

.favorite-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.favorite-card-content {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.favorite-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.favorite-meta {
  display: flex;
  justify-content: space-between;
  font-size: 20rpx;
  color: #9ca3af;
}

.favorite-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f3f4f6;
}

.favorite-price {
  font-size: 32rpx;
  font-weight: 600;
  color: #ef4444;
}

.favorite-actions {
  display: flex;
  gap: 12rpx;
}

.action-btn {
  padding: 12rpx 24rpx;
  border-radius: 12rpx;
  font-size: 24rpx;
  font-weight: 500;
  border: none;
}

.action-btn.primary {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
}

.action-btn.danger {
  background: #FEE2E2;
  color: #DC2626;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 120rpx 32rpx;
  text-align: center;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24rpx;
}

.empty-icon {
  font-size: 100rpx;
  margin-bottom: 16rpx;
}

.empty-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
}

.empty-desc {
  font-size: 24rpx;
  color: #6b7280;
}

.primary-btn {
  height: 72rpx;
  padding: 0 32rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 36rpx;
  font-size: 24rpx;
  font-weight: 500;
}
</style>
