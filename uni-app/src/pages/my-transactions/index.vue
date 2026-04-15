<template>
  <view class="my-transactions-page">
    <view class="status-filters">
      <text 
        v-for="filter in transactionStatusFilters" 
        :key="filter.value"
        class="status-filter"
        :class="{ active: transactionFilter === filter.value }"
        @click="transactionFilter = filter.value"
      >
        {{ filter.label }}
      </text>
    </view>
    
    <view class="orders-list">
      <view 
        v-for="transaction in filteredTransactions" 
        :key="transaction.id"
        class="order-card"
      >
        <view class="order-header">
          <view class="order-info">
            <text class="order-id">订单号: {{ transaction.id }}</text>
            <text class="order-date">{{ formatDate(transaction.createdAt) }}</text>
          </view>
          <text 
            class="order-status"
            :class="getOrderStatusClass(transaction.status)"
          >
            {{ getStatusText(transaction.status) }}
          </text>
        </view>
        
        <view class="order-product">
          <view class="product-image">
            <image
              :src="getProductImage(transaction) || '/static/images/placeholder.png'"
              mode="aspectFill"
            ></image>
          </view>
          <view class="product-details">
            <text class="product-title">{{ transaction.productName || '未知商品' }}</text>
            <view class="product-specs">
              <text>单价: ¥{{ transaction.price }}</text>
            </view>
          </view>
        </view>
        
        <view class="order-footer">
          <view class="order-total">总计: ¥{{ transaction.price }}</view>
          <view class="order-actions">
            <button size="small" class="action-btn primary" @click="viewTransaction(transaction.id)">
              详情
            </button>
          </view>
        </view>
      </view>
      
      <view v-if="filteredTransactions.length === 0" class="empty-state">
        <view class="empty-content">
          <text class="empty-icon">📋</text>
          <text class="empty-title">暂无交易记录</text>
          <text class="empty-desc">还没有交易记录，去浏览商品吧！</text>
        </view>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import * as transactionApi from '../../api/transactions'

const transactions = ref([])
const transactionFilter = ref('all')

const transactionStatusFilters = [
  { label: '全部', value: 'all' },
  { label: '待确认', value: '0' },
  { label: '进行中', value: '1' },
  { label: '已完成', value: '2' },
  { label: '已取消', value: '3' }
]

const filteredTransactions = computed(() => {
  if (transactionFilter.value === 'all') {
    return transactions.value
  }
  return transactions.value.filter(transaction => transaction.status === parseInt(transactionFilter.value))
})

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const getStatusText = (status) => {
  const textMap = {
    0: '待确认',
    1: '进行中',
    2: '已完成',
    3: '已取消'
  }
  return textMap[status] || '未知状态'
}

const getOrderStatusClass = (status) => {
  switch (status) {
    case 0:
      return 'status-pending'
    case 1:
      return 'status-processing'
    case 2:
      return 'status-completed'
    case 3:
      return 'status-cancelled'
    default:
      return ''
  }
}

const getProductImage = (transaction) => {
  let imageUrl = transaction.productImage || ''
  
  if (!imageUrl) return '/static/images/placeholder.png'
  
  if (!imageUrl.startsWith('http://') && !imageUrl.startsWith('https://')) {
    imageUrl = imageUrl.replace('http://localhost:8880', '').replace('http://localhost:8083', '')
    if (!imageUrl.startsWith('/')) {
      imageUrl = '/' + imageUrl
    }
    imageUrl = 'http://localhost:8083' + imageUrl
  }
  
  return imageUrl
}

const viewTransaction = (transactionId) => {
  uni.navigateTo({
    url: `/pages/transaction/detail?id=${transactionId}`
  })
}

const loadTransactions = async () => {
  try {
    uni.showLoading({ title: '加载中...' })
    const response = await transactionApi.getTransactionList()
    transactions.value = response.data || []
  } catch (error) {
    console.error('加载交易失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

onMounted(() => {
  loadTransactions()
})
</script>

<style scoped>
.my-transactions-page {
  min-height: 100vh;
  background-color: #f9fafb;
}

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

.orders-list {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.order-card {
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
  padding: 24rpx;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f3f4f6;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.order-id {
  font-size: 24rpx;
  color: #6b7280;
  font-weight: 500;
}

.order-date {
  font-size: 20rpx;
  color: #9ca3af;
}

.order-status {
  padding: 8rpx 16rpx;
  border-radius: 12rpx;
  font-size: 20rpx;
  font-weight: 500;
}

.status-pending {
  background: #FEF3C7;
  color: #D97706;
}

.status-processing {
  background: #DBEAFE;
  color: #2563EB;
}

.status-completed {
  background: #D1FAE5;
  color: #059669;
}

.status-cancelled {
  background: #FEE2E2;
  color: #DC2626;
}

.order-product {
  display: flex;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.product-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  overflow: hidden;
  flex-shrink: 0;
}

.product-image image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.product-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
}

.product-specs {
  font-size: 24rpx;
  color: #6b7280;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f3f4f6;
}

.order-total {
  font-size: 28rpx;
  font-weight: 600;
  color: #ef4444;
}

.order-actions {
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
