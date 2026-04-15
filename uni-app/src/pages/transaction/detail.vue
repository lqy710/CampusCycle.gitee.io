<template>
  <view class="transaction-detail-page">
    <!-- 页面头部 -->
    <view class="page-header">
      <view class="header-left" @click="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-title">交易详情</view>
      <view class="header-right"></view>
    </view>
    
    <!-- 加载状态 -->
    <view v-if="loading" class="loading-state">
      <text class="loading-text">加载中...</text>
    </view>
    
    <!-- 交易详情内容 -->
    <view v-else-if="transaction" class="content">
      <!-- 交易状态卡片 -->
      <view class="status-card" :class="getOrderStatusClass(transaction.status)">
        <view class="status-content">
          <text class="status-text">{{ getStatusText(transaction.status) }}</text>
        </view>
      </view>
      
      <!-- 商品信息卡片 -->
      <view class="card">
        <view class="card-header">
          <text class="card-title">商品信息</text>
        </view>
        <view class="product-info">
          <view class="product-image">
            <image 
              :src="getProductImage(transaction)" 
              mode="aspectFill"
            ></image>
          </view>
          <view class="product-details">
            <text class="product-title">{{ transaction.productName || '未知商品' }}</text>
            <text class="product-price">¥{{ transaction.price }}</text>
          </view>
        </view>
      </view>
      
      <!-- 交易双方信息 -->
      <view class="card">
        <view class="card-header">
          <text class="card-title">交易双方</text>
        </view>
        <view class="user-info">
          <view class="user-item">
            <text class="user-label">卖家</text>
            <text class="user-value">{{ transaction.sellerName }}</text>
          </view>
          <view class="user-item">
            <text class="user-label">买家</text>
            <text class="user-value">{{ transaction.buyerName }}</text>
          </view>
        </view>
      </view>
      
      <!-- 交易详情 -->
      <view class="card">
        <view class="card-header">
          <text class="card-title">交易详情</text>
        </view>
        <view class="transaction-info">
          <view class="info-item">
            <text class="info-label">交易ID</text>
            <text class="info-value">{{ transaction.id }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">创建时间</text>
            <text class="info-value">{{ formatDate(transaction.createdAt) }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">交易方式</text>
            <text class="info-value">{{ getDeliveryMethodText(transaction.deliveryMethod) }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">交易地址</text>
            <text class="info-value">{{ transaction.deliveryAddress || '未填写' }}</text>
          </view>
          <view class="info-item">
            <text class="info-label">备注</text>
            <text class="info-value">{{ transaction.remark || '无' }}</text>
          </view>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="actions">
        <!-- 待确认状态 (0) -->
        <template v-if="transaction.status === 0">
          <!-- 卖家操作：确认或取消 -->
          <template v-if="isSeller">
            <button class="action-btn primary" @click="confirmTransaction">
              确认交易
            </button>
            <button class="action-btn danger" @click="cancelTransaction">
              取消交易
            </button>
          </template>
          
          <!-- 买家操作：只能取消 -->
          <template v-else-if="isBuyer">
            <button class="action-btn danger" @click="cancelTransaction">
              取消交易
            </button>
          </template>
        </template>
        
        <!-- 进行中状态 (1) -->
        <template v-else-if="transaction.status === 1">
          <!-- 卖家操作：标记已完成 -->
          <template v-if="isSeller">
            <button class="action-btn primary" @click="markAsCompleted">
              标记已完成
            </button>
            <button class="action-btn danger" @click="cancelTransaction">
              取消交易
            </button>
          </template>
          
          <!-- 买家操作：确认收货 -->
          <template v-else-if="isBuyer">
            <button class="action-btn primary" @click="markAsCompleted">
              确认收货
            </button>
            <button class="action-btn danger" @click="cancelTransaction">
              取消交易
            </button>
          </template>
        </template>
        
        <!-- 其他状态 -->
        <template v-else>
          <button class="action-btn info" @click="loadTransactionDetail">
            刷新
          </button>
        </template>
      </view>
    </view>
    
    <!-- 空状态 -->
    <view v-else class="empty-state">
      <text class="empty-icon">📋</text>
      <text class="empty-text">交易不存在或已删除</text>
      <button class="action-btn primary" @click="goBack">
        返回
      </button>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import * as transactionApi from '../../api/transactions'
import { getCurrentUserInfo } from '../../utils/auth'

// 数据
const loading = ref(true)
const transaction = ref(null)
const userInfo = ref({})

// 计算属性
const isSeller = computed(() => {
  return userInfo.value.id && transaction.value && transaction.value.sellerId === userInfo.value.id
})

const isBuyer = computed(() => {
  return userInfo.value.id && transaction.value && transaction.value.buyerId === userInfo.value.id
})

// 方法
const loadTransactionDetail = async () => {
  try {
    loading.value = true
    const transactionId = getCurrentTransactionId()
    if (!transactionId) {
      uni.showToast({ title: '交易ID不存在', icon: 'none' })
      return
    }
    
    const response = await transactionApi.getTransactionById(transactionId)
    transaction.value = response.data
  } catch (error) {
    console.error('加载交易详情失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const loadUserInfo = async () => {
  try {
    const user = await getCurrentUserInfo()
    if (user) {
      userInfo.value = user
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const getCurrentTransactionId = () => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  return currentPage.options.id
}

const goBack = () => {
  uni.navigateBack()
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

const getDeliveryMethodText = (method) => {
  const methodMap = {
    1: '当面交易',
    2: '快递配送'
  }
  return methodMap[method] || '未知'
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const confirmTransaction = async () => {
  try {
    const transactionId = getCurrentTransactionId()
    await transactionApi.updateTransactionStatus(transactionId, 1)
    uni.showToast({ title: '交易确认成功', icon: 'success' })
    loadTransactionDetail()
  } catch (error) {
    console.error('确认交易失败:', error)
    uni.showToast({ title: '确认失败', icon: 'none' })
  }
}

const cancelTransaction = async () => {
  try {
    const transactionId = getCurrentTransactionId()
    await transactionApi.updateTransactionStatus(transactionId, 3)
    uni.showToast({ title: '交易已取消', icon: 'success' })
    loadTransactionDetail()
  } catch (error) {
    console.error('取消交易失败:', error)
    uni.showToast({ title: '取消失败', icon: 'none' })
  }
}

const markAsCompleted = async () => {
  try {
    const transactionId = getCurrentTransactionId()
    await transactionApi.updateTransactionStatus(transactionId, 2)
    uni.showToast({ title: '交易已完成', icon: 'success' })
    loadTransactionDetail()
  } catch (error) {
    console.error('标记完成失败:', error)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

// 生命周期
onMounted(async () => {
  await loadUserInfo()
  await loadTransactionDetail()
})
</script>

<style scoped>
.transaction-detail-page {
  min-height: 100vh;
  background-color: #f5f7fa;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 32rpx 24rpx;
  background-color: #ffffff;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  position: sticky;
  top: 0;
  z-index: 10;
}

.header-left {
  width: 60rpx;
}

.back-icon {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
}

.header-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #333;
  flex: 1;
  text-align: center;
}

.header-right {
  width: 60rpx;
}

/* 加载状态 */
.loading-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 200rpx 0;
}

.loading-text {
  font-size: 28rpx;
  color: #666;
}

/* 内容区域 */
.content {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

/* 状态卡片 */
.status-card {
  border-radius: 16rpx;
  padding: 32rpx;
  text-align: center;
  color: white;
}

.status-pending {
  background: linear-gradient(135deg, #FEF3C7 0%, #FBBF24 100%);
  color: #D97706;
}

.status-processing {
  background: linear-gradient(135deg, #DBEAFE 0%, #3B82F6 100%);
  color: white;
}

.status-completed {
  background: linear-gradient(135deg, #D1FAE5 0%, #10B981 100%);
  color: white;
}

.status-cancelled {
  background: linear-gradient(135deg, #FEE2E2 0%, #EF4444 100%);
  color: white;
}

.status-text {
  font-size: 32rpx;
  font-weight: 600;
}

/* 卡片样式 */
.card {
  background-color: #ffffff;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.card-header {
  padding: 24rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.card-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
}

/* 商品信息 */
.product-info {
  display: flex;
  padding: 24rpx;
  gap: 20rpx;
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
  justify-content: space-between;
}

.product-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
}

.product-price {
  font-size: 32rpx;
  font-weight: 700;
  color: #ef4444;
}

/* 用户信息 */
.user-info {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.user-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-label {
  font-size: 24rpx;
  color: #666;
}

.user-value {
  font-size: 24rpx;
  font-weight: 500;
  color: #333;
}

/* 交易信息 */
.transaction-info {
  padding: 24rpx;
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.info-label {
  font-size: 24rpx;
  color: #666;
  min-width: 120rpx;
}

.info-value {
  font-size: 24rpx;
  color: #333;
  flex: 1;
  text-align: right;
  word-break: break-word;
}

/* 操作按钮 */
.actions {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 24rpx;
  background-color: #ffffff;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
}

.action-btn {
  padding: 24rpx;
  border-radius: 12rpx;
  font-size: 28rpx;
  font-weight: 600;
  border: none;
  transition: all 0.3s ease;
}

.action-btn.primary {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
}

.action-btn.danger {
  background: #ffffff;
  color: #ef4444;
  border: 2rpx solid #ef4444;
}

.action-btn.info {
  background: #f3f4f6;
  color: #6b7280;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 24rpx;
  gap: 32rpx;
}

.empty-icon {
  font-size: 100rpx;
}

.empty-text {
  font-size: 28rpx;
  color: #666;
  text-align: center;
}
</style>