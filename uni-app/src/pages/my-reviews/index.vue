<template>
  <view class="my-reviews-page">
    <view class="reviews-list">
      <view
        v-for="review in reviews"
        :key="review.id"
        class="review-card"
      >
        <view class="review-header">
          <view class="review-info">
            <text class="review-type">{{ review.reviewerId === userId ? '我评价的' : '评价我的' }}</text>
            <text class="review-date">{{ formatDate(review.createdAt) }}</text>
          </view>
          <view class="review-rating">
            <text v-for="i in 5" :key="i" class="star">
              {{ i <= review.rating ? '★' : '☆' }}
            </text>
          </view>
        </view>
        <text class="review-content">{{ review.content }}</text>
        <view class="review-meta">
          <text class="product-info">
            商品: <text class="product-link" @click="goToProductDetail(review.productId)">{{ review.productTitle || '未知商品' }}</text>
          </text>
        </view>
      </view>
    </view>
    
    <view v-if="reviews.length === 0" class="empty-state">
      <view class="empty-content">
        <text class="empty-icon">⭐</text>
        <text class="empty-title">暂无评价记录</text>
        <text class="empty-desc">还没有评价记录，去交易并评价商品吧！</text>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import * as reviewApi from '../../api/reviews'

const userStore = useUserStore()
const reviews = ref([])
const userId = ref('')

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const goToProductDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const loadReviews = async () => {
  try {
    uni.showLoading({ title: '加载中...' })
    userId.value = userStore.userInfo?.id
    if (userId.value) {
      const response = await reviewApi.getUserReviews(userId.value)
      reviews.value = Array.isArray(response) ? response : []
    }
  } catch (error) {
    console.error('加载评价失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

onMounted(() => {
  loadReviews()
})
</script>

<style scoped>
.my-reviews-page {
  min-height: 100vh;
  background-color: #f9fafb;
}

.reviews-list {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.review-card {
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  padding: 24rpx;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16rpx;
}

.review-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.review-type {
  font-size: 24rpx;
  font-weight: 600;
  color: #111827;
}

.review-date {
  font-size: 20rpx;
  color: #9ca3af;
}

.review-rating {
  display: flex;
  gap: 4rpx;
}

.star {
  font-size: 24rpx;
  color: #fbbf24;
}

.review-content {
  font-size: 24rpx;
  color: #374151;
  line-height: 1.6;
  margin-bottom: 16rpx;
}

.review-meta {
  padding-top: 16rpx;
  border-top: 1rpx solid #f3f4f6;
}

.product-info {
  font-size: 22rpx;
  color: #6b7280;
}

.product-link {
  color: #FF7A00;
  text-decoration: underline;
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
</style>
