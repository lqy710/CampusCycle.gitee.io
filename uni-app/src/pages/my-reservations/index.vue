<template>
  <view class="my-reservations-page">
    <!-- 预定列表 -->
    <view class="reservations-list" v-if="reservations.length > 0">
      <view 
        v-for="reservation in reservations" 
        :key="reservation.id"
        class="reservation-card"
        @click="goToProductDetail(reservation.product.id)"
      >
        <view class="reservation-product">
          <image
            :src="getProductImage(reservation.product)"
            mode="aspectFill"
            class="product-image"
          ></image>
          <view class="product-info">
            <text class="product-title">{{ reservation.product.title || reservation.product.name || '未命名商品' }}</text>
            <text class="product-price">¥{{ reservation.product.price }}</text>
            <text class="reservation-time">预定时间: {{ formatDate(reservation.createdAt) }}</text>
          </view>
        </view>
        <view class="reservation-footer">
          <view class="reservation-status">
            <text 
              class="status-badge"
              :class="getReservationStatusClass(reservation.status)"
            >
              {{ getReservationStatusText(reservation.status) }}
            </text>
          </view>
          <view class="reservation-actions">
            <!-- 待确认状态：买家可以取消预定 -->
            <button 
              v-if="reservation.status === 0"
              class="action-btn cancel"
              @click.stop="cancelReservation(reservation.product.id)"
            >
              取消预定
            </button>
            <!-- 交易中状态：买家可以完成交易 -->
            <button 
              v-if="reservation.status === 1"
              class="action-btn complete"
              @click.stop="completeReservation(reservation.product.id)"
            >
              完成交易
            </button>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view v-else class="empty-state">
      <view class="empty-content">
        <text class="empty-icon">📋</text>
        <text class="empty-title">暂无预定</text>
        <text class="empty-desc">您还没有预定任何商品，去逛逛看吧！</text>
        <button 
          class="primary-btn"
          @click="goToHome"
        >
          去逛逛
        </button>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as reservationApi from '../../api/reservation'

const reservations = ref([])
const loading = ref(false)

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getReservationStatusClass = (status) => {
  switch (status) {
    case 0:
      return 'status-pending'
    case 1:
      return 'status-trading'
    case 2:
      return 'status-completed'
    case 3:
      return 'status-cancelled'
    default:
      return ''
  }
}

const getReservationStatusText = (status) => {
  const statusMap = {
    0: '待确认',
    1: '交易中',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || '未知状态'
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
  
  if (imageUrl) {
    if (!imageUrl.startsWith('http://') && !imageUrl.startsWith('https://')) {
      imageUrl = imageUrl.replace('http://localhost:8880', '')
      imageUrl = imageUrl.replace('http://localhost:8083', '')
      
      if (!imageUrl.startsWith('/')) {
        imageUrl = '/' + imageUrl
      }
      
      imageUrl = 'http://localhost:8083' + imageUrl
    }
  } else {
    imageUrl = '/static/images/placeholder.png'
  }
  
  return imageUrl
}

const goToProductDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const goToHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

// 取消预定
const cancelReservation = (productId) => {
  uni.showModal({
    title: '取消预定',
    content: '确定要取消预定吗？',
    confirmText: '确定',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '处理中...' })
          await reservationApi.cancelReservation(productId)
          uni.showToast({ title: '已取消预定', icon: 'success' })
          // 刷新预定列表
          await loadReservations()
        } catch (error) {
          console.error('取消预定失败:', error)
          uni.showToast({ title: error.message || '取消预定失败', icon: 'none' })
        } finally {
          uni.hideLoading()
        }
      }
    }
  })
}

// 完成交易
const completeReservation = (productId) => {
  uni.showModal({
    title: '完成交易',
    content: '确认要完成交易吗？完成后商品将标记为已售出。',
    confirmText: '确认',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '处理中...' })
          await reservationApi.completeTransaction(productId)
          uni.showToast({ title: '交易已完成', icon: 'success' })
          // 刷新预定列表
          await loadReservations()
        } catch (error) {
          console.error('完成交易失败:', error)
          uni.showToast({ title: error.message || '完成交易失败', icon: 'none' })
        } finally {
          uni.hideLoading()
        }
      }
    }
  })
}

const loadReservations = async () => {
  loading.value = true
  try {
    const result = await reservationApi.getMyReservations()
    reservations.value = result || []
  } catch (error) {
    console.error('加载预定列表失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadReservations()
})
</script>

<style scoped>
.my-reservations-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding: 24rpx;
}

/* 预定列表 */
.reservations-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 预定卡片 */
.reservation-card {
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
  padding: 24rpx;
}

.reservation-product {
  display: flex;
  gap: 20rpx;
  margin-bottom: 20rpx;
}

.product-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.product-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-price {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF7A00;
}

.reservation-time {
  font-size: 24rpx;
  color: #9ca3af;
}

.reservation-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20rpx;
  border-top: 1rpx solid #f3f4f6;
}

.reservation-status {
  flex-shrink: 0;
}

.status-badge {
  padding: 8rpx 16rpx;
  border-radius: 12rpx;
  font-size: 22rpx;
  font-weight: 500;
}

.status-pending {
  background: #FEF3C7;
  color: #D97706;
}

.status-trading {
  background: #EDE9FE;
  color: #7C3AED;
}

.status-completed {
  background: #D1FAE5;
  color: #059669;
}

.status-cancelled {
  background: #FEE2E2;
  color: #DC2626;
}

.reservation-actions {
  display: flex;
  gap: 16rpx;
}

.action-btn {
  padding: 12rpx 24rpx;
  border-radius: 12rpx;
  font-size: 24rpx;
  font-weight: 500;
  border: none;
}

.action-btn.cancel {
  background: #FEE2E2;
  color: #DC2626;
}

.action-btn.complete {
  background: #D1FAE5;
  color: #059669;
}

/* 空状态 */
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
  max-width: 500rpx;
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
  line-height: 1.6;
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
  display: flex;
  align-items: center;
  gap: 8rpx;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.3);
}
</style>
