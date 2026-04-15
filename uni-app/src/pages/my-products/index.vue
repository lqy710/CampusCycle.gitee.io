<template>
  <view class="my-products-page">
    <!-- 状态筛选 -->
    <view class="status-filters">
      <text 
        v-for="filter in productStatusFilters" 
        :key="filter.value"
        class="status-filter"
        :class="{ active: productFilter === filter.value }"
        @click="productFilter = filter.value"
      >
        {{ filter.label }}
      </text>
    </view>
    
    <!-- 商品列表 -->
    <view class="products-list">
      <view 
        v-for="product in filteredProducts" 
        :key="product.id"
        class="product-card"
      >
        <view class="product-card-image">
          <image
            :src="getProductImage(product)"
            mode="aspectFill"
            class="product-img"
          ></image>
        </view>
        
        <view class="product-card-content">
          <view class="product-card-header">
            <text class="product-title">{{ product.name || '未命名商品' }}</text>
            <text 
              class="status-badge"
              :class="getStatusClass(product.status)"
            >
              {{ getProductStatusText(product.status) }}
            </text>
          </view>
          
          <text class="product-desc">{{ product.description || '暂无描述' }}</text>
          
          <view class="product-card-footer">
            <view class="product-meta">
              <text class="product-price">¥{{ product.price || 0 }}</text>
              <text class="product-date">{{ formatDate(product.createdAt || new Date()) }}</text>
            </view>
            
            <view class="product-actions">
              <!-- 已预订状态：卖家可以确认交易 -->
              <button 
                v-if="product.status === 2"
                class="action-btn confirm"
                @click="confirmReservation(product.id)"
              >
                确认交易
              </button>
              <!-- 交易中状态：卖家可以完成交易 -->
              <button 
                v-if="product.status === 3"
                class="action-btn complete"
                @click="completeReservation(product.id)"
              >
                完成交易
              </button>
              <!-- 可交易状态：编辑和删除 -->
              <template v-if="product.status === 1">
                <button 
                  class="action-btn edit"
                  @click="editProduct(product.id)"
                >
                  编辑
                </button>
                <button 
                  class="action-btn delete"
                  @click="deleteProduct(product.id)"
                >
                  删除
                </button>
              </template>
            </view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-if="filteredProducts.length === 0" class="empty-state">
        <view class="empty-content">
          <text class="empty-icon">📦</text>
          <text class="empty-title">暂无商品</text>
          <text class="empty-desc">您还没有发布任何商品，点击下方按钮发布新商品吧！</text>
          <button 
            class="primary-btn"
            @click="goToPublish"
          >
            <text class="btn-icon">+</text>发布新商品
          </button>
        </view>
      </view>
    </view>
    
    <!-- 底部发布按钮 -->
    <view class="publish-btn-wrapper">
      <button class="publish-btn" @click="goToPublish">
        <text class="btn-icon">+</text>发布新商品
      </button>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import * as productApi from '../../api/product'
import * as reservationApi from '../../api/reservation'

const products = ref([])
const productFilter = ref('all')

const productStatusFilters = [
  { label: '全部', value: 'all' },
  { label: '可交易', value: '1' },
  { label: '已预订', value: '2' },
  { label: '交易中', value: '3' },
  { label: '已售出', value: '4' },
  { label: '待审核', value: '0' }
]

const filteredProducts = computed(() => {
  if (productFilter.value === 'all') {
    return products.value
  }
  return products.value.filter(product => product.status === parseInt(productFilter.value))
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getStatusClass = (status) => {
  switch (status) {
    case 0:
      return 'status-pending'
    case 1:
      return 'status-active'
    case 2:
      return 'status-reserved'
    case 3:
      return 'status-trading'
    case 4:
      return 'status-completed'
    case 5:
      return 'status-offline'
    default:
      return ''
  }
}

const getProductStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '可交易',
    2: '已预订',
    3: '交易中',
    4: '已售出',
    5: '已下架'
  }
  return statusMap[status] || '未知状态'
}

const getProductImage = (product) => {
  if (!product) return '/static/images/placeholder.png'
  
  let imageUrl = product.productImage || product.image || ''
  
  if (!imageUrl) {
    if (product.images) {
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

const editProduct = (productId) => {
  uni.navigateTo({ url: `/pages/product/publish?id=${productId}` })
}

const deleteProduct = (productId) => {
  uni.showModal({
    title: '确认删除',
    content: '确定要删除这个商品吗？',
    confirmText: '确定',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '删除中...' })
          await productApi.deleteProduct(productId)
          products.value = products.value.filter(p => p.id !== productId)
          uni.showToast({ title: '商品已删除', icon: 'success' })
        } catch (error) {
          console.error('删除商品失败:', error)
          uni.showToast({ title: '删除失败，请重试', icon: 'none' })
        } finally {
          uni.hideLoading()
        }
      }
    }
  })
}

// 卖家确认交易
const confirmReservation = (productId) => {
  uni.showModal({
    title: '确认交易',
    content: '确认要与买家进行交易吗？确认后商品将进入交易中状态。',
    confirmText: '确认',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '处理中...' })
          await reservationApi.confirmTransaction(productId)
          uni.showToast({ title: '已确认交易', icon: 'success' })
          // 刷新商品列表
          await loadProducts()
        } catch (error) {
          console.error('确认交易失败:', error)
          uni.showToast({ title: error.message || '确认交易失败', icon: 'none' })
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
          // 刷新商品列表
          await loadProducts()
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

const goToPublish = () => {
  uni.navigateTo({ url: '/pages/product/publish' })
}

const loadProducts = async () => {
  try {
    uni.showLoading({ title: '加载中...' })
    const userProducts = await productApi.getProducts(1, 100, null, null, 'latest', null)
    products.value = userProducts.list || []
  } catch (error) {
    console.error('加载商品失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

onMounted(() => {
  loadProducts()
})

// 处理URL参数，自动筛选状态
onLoad((options) => {
  if (options && options.status) {
    productFilter.value = options.status
  }
})
</script>

<style scoped>
.my-products-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding-bottom: 120rpx;
}

/* 状态筛选 */
.status-filters {
  background: white;
  padding: 24rpx;
  display: flex;
  gap: 16rpx;
  border-bottom: 1rpx solid #e5e7eb;
  position: sticky;
  top: 0;
  z-index: 10;
}

.status-filter {
  padding: 12rpx 24rpx;
  border-radius: 24rpx;
  font-size: 24rpx;
  color: #6b7280;
  background: #f3f4f6;
  transition: all 0.3s ease;
}

.status-filter.active {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-weight: 500;
}

/* 商品列表 */
.products-list {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.product-card {
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.product-card-image {
  width: 100%;
  height: 320rpx;
  overflow: hidden;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-card-content {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.product-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16rpx;
}

.product-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  flex: 1;
  display: -webkit-box;
  display: -moz-box;
  display: box;
  -webkit-line-clamp: 2;
  -moz-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  -moz-box-orient: vertical;
  box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.status-badge {
  padding: 8rpx 16rpx;
  border-radius: 12rpx;
  font-size: 20rpx;
  font-weight: 500;
  white-space: nowrap;
}

.status-pending {
  background: #FEF3C7;
  color: #D97706;
}

.status-active {
  background: #D1FAE5;
  color: #059669;
}

.status-reserved {
  background: #DBEAFE;
  color: #2563EB;
}

.status-trading {
  background: #EDE9FE;
  color: #7C3AED;
}

.status-completed {
  background: #F3F4F6;
  color: #6B7280;
}

.status-offline {
  background: #F3F4F6;
  color: #9CA3AF;
}

.product-desc {
  font-size: 24rpx;
  color: #6b7280;
  line-height: 1.6;
  display: -webkit-box;
  display: -moz-box;
  display: box;
  -webkit-line-clamp: 2;
  -moz-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  -moz-box-orient: vertical;
  box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f3f4f6;
}

.product-meta {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.product-price {
  font-size: 32rpx;
  font-weight: 600;
  color: #ef4444;
}

.product-date {
  font-size: 20rpx;
  color: #9ca3af;
}

.product-actions {
  display: flex;
  gap: 12rpx;
}

.action-btn {
  padding: 12rpx 24rpx;
  border-radius: 12rpx;
  font-size: 24rpx;
  font-weight: 500;
  border: none;
  transition: all 0.3s ease;
}

.action-btn.edit {
  background: #DBEAFE;
  color: #2563EB;
}

.action-btn.delete {
  background: #FEE2E2;
  color: #DC2626;
}

.action-btn.confirm {
  background: #DBEAFE;
  color: #2563EB;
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

.btn-icon {
  font-size: 28rpx;
  font-weight: 600;
}

/* 底部发布按钮 */
.publish-btn-wrapper {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24rpx;
  background: white;
  box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.publish-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.3);
}
</style>
