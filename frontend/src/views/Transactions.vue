<template>
  <div class="transactions-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <h1>交易详情</h1>
        <el-button type="primary" @click="goBack" plain>
          <el-icon><ArrowLeft /></el-icon> 返回列表
        </el-button>
      </div>
    </div>
    
    <!-- 交易详情卡片 -->
    <div v-if="transaction" class="transaction-detail">
      <!-- 交易状态卡片 -->
      <el-card shadow="hover" class="status-card">
        <div class="status-section">
          <h2 class="section-title">交易状态</h2>
          <el-tag :type="getStatusType(transaction.status)" size="large" class="status-tag">
            {{ getStatusText(transaction.status) }}
          </el-tag>
        </div>
      </el-card>
      
      <!-- 主要内容区域 -->
      <div class="main-content">
        <!-- 左侧：商品信息 -->
        <div class="left-column">
          <!-- 商品信息卡片 -->
          <el-card shadow="hover" class="product-card">
            <div class="transaction-section">
              <h2 class="section-title">商品信息</h2>
              <div class="product-container">
                <div class="product-image">
                  <el-image
                    v-if="transaction.product?.images && transaction.product.images.length > 0"
                    :src="transaction.product.images[0]"
                    fit="cover"
                    class="product-img"
                    :fallback="''"
                  >
                    <template #error>
                      <div class="image-placeholder">
                        <el-icon class="placeholder-icon"><Goods /></el-icon>
                      </div>
                    </template>
                  </el-image>
                  <div v-else class="image-placeholder">
                    <el-icon class="placeholder-icon"><Goods /></el-icon>
                  </div>
                </div>
                <div class="product-details">
                  <div class="product-title">{{ transaction.product?.name || transaction.productName || '未知商品' }}</div>
                  <div class="product-price">¥{{ transaction.price }}</div>
                  
                  <!-- 商品详细信息 -->
                  <div class="product-meta">
                    <!-- 分类 -->
                    <div class="meta-item" v-if="transaction.product?.categoryName">
                      <el-tag size="small" class="category-tag">{{ transaction.product.categoryName }}</el-tag>
                    </div>
                    <!-- 新旧程度 -->
                    <div class="meta-item" v-if="transaction.product?.condition">
                      <span class="meta-label">新旧程度：</span>
                      <span class="meta-value">{{ getConditionText(transaction.product.condition) }}</span>
                    </div>
                    <!-- 发布时间 -->
                    <div class="meta-item" v-if="transaction.product?.createdAt">
                      <span class="meta-label">发布时间：</span>
                      <span class="meta-value">{{ formatDate(transaction.product.createdAt) }}</span>
                    </div>
                  </div>
                  
                  <!-- 商品描述 -->
                  <div class="product-description" v-if="transaction.product?.description">
                    <h3 class="description-title">商品描述</h3>
                    <p class="description-content">{{ transaction.product.description }}</p>
                  </div>
                  
                  <!-- 商品标签 -->
                  <div class="product-tags" v-if="transaction.product?.tags && transaction.product.tags.length > 0">
                    <el-tag
                      v-for="tag in transaction.product.tags"
                      :key="tag"
                      size="small"
                      class="product-tag"
                    >
                      {{ tag }}
                    </el-tag>
                  </div>
                  
                  <el-button type="primary" size="small" @click="goToProductDetail(transaction.productId)" class="view-detail-btn">
                    <el-icon><InfoFilled /></el-icon> 查看商品详情
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
          
          <!-- 评价功能 (只有交易已完成、当前用户是买家且未评价过时显示) -->
          <el-card v-if="transaction.status === 2 && transaction.buyerId === userInfo.id && !hasReviewed" shadow="hover" class="review-card">
            <div class="transaction-section">
              <h2 class="section-title">商品评价</h2>
              <div class="review-form">
                <!-- 评分 -->
                <div class="review-rating">
                  <div class="review-label">评分</div>
                  <el-rate
                    v-model="reviewForm.rating"
                    :max="5"
                    show-score
                    text-color="#ff9900"
                    score-template="{value}"
                    class="rating-component"
                  ></el-rate>
                </div>
                
                <!-- 评价内容 -->
                <div class="review-content-section">
                  <div class="review-label">评价内容</div>
                  <el-input
                    v-model="reviewForm.content"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入评价内容..."
                    resize="none"
                    class="review-textarea"
                  ></el-input>
                </div>
                
                <!-- 提交按钮 -->
                <div class="review-actions">
                  <el-button
                    type="primary"
                    @click="submitReview"
                    :loading="submittingReview"
                    :disabled="!reviewForm.rating || !reviewForm.content.trim()"
                    class="submit-review-btn"
                  >
                    <el-icon><Check /></el-icon> 提交评价
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
          
          <!-- 已评价提示 -->
          <el-card v-else-if="transaction.status === 2 && transaction.buyerId === userInfo.id && hasReviewed" shadow="hover" class="reviewed-card">
            <div class="transaction-section">
              <h2 class="section-title">商品评价</h2>
              <div v-if="transactionReview" class="existing-review">
                <!-- 评分 -->
                <div class="review-item">
                  <div class="review-label">评分</div>
                  <div class="review-value">
                    <el-rate
                      v-model="transactionReview.rating"
                      :max="5"
                      show-score
                      text-color="#ff9900"
                      score-template="{value}"
                      disabled
                      class="rating-component"
                    ></el-rate>
                  </div>
                </div>
                
                <!-- 评价内容 -->
                <div class="review-item">
                  <div class="review-label">评价内容</div>
                  <div class="review-content">{{ transactionReview.content }}</div>
                </div>
                
                <!-- 评价时间 -->
                <div class="review-item">
                  <div class="review-label">评价时间</div>
                  <div class="review-value">{{ formatDate(transactionReview.createdAt) }}</div>
                </div>
              </div>
              <div v-else class="reviewed-info">
                <el-icon class="reviewed-icon"><InfoFilled /></el-icon>
                <div class="reviewed-text">您已经评价过该交易，感谢您的反馈！</div>
              </div>
            </div>
          </el-card>
        </div>
        
        <!-- 右侧：交易信息 -->
        <div class="right-column">
          <!-- 交易双方信息 -->
          <el-card shadow="hover" class="user-info-card">
            <div class="transaction-section">
              <h2 class="section-title">交易双方</h2>
              <div class="user-info-grid">
                <div class="user-info-item">
                  <div class="user-header">
                    <el-icon class="user-icon"><User /></el-icon>
                    <div class="user-label">卖家</div>
                  </div>
                  <div class="user-value" @click="goToUserProfile(transaction.sellerId)">
                    {{ transaction.seller?.username || transaction.sellerName }}
                  </div>
                </div>
                <div class="user-info-item">
                  <div class="user-header">
                    <el-icon class="user-icon"><User /></el-icon>
                    <div class="user-label">买家</div>
                  </div>
                  <div class="user-value" @click="goToUserProfile(transaction.buyerId)">
                    {{ transaction.buyer?.username || transaction.buyerName }}
                  </div>
                </div>
              </div>
            </div>
          </el-card>
          
          <!-- 交易详情 -->
          <el-card shadow="hover" class="detail-card">
            <div class="transaction-section">
              <h2 class="section-title">交易详情</h2>
              <div class="transaction-info-grid">
                <div class="transaction-info-item">
                  <div class="info-label">交易ID</div>
                  <div class="info-value">{{ transaction.id }}</div>
                </div>
                <div class="transaction-info-item">
                  <div class="info-label">创建时间</div>
                  <div class="info-value">{{ formatDate(transaction.createdAt) }}</div>
                </div>
                <div class="transaction-info-item">
                  <div class="info-label">交易方式</div>
                  <div class="info-value">{{ getDeliveryMethodText(transaction.deliveryMethod) }}</div>
                </div>
                <div class="transaction-info-item">
                  <div class="info-label">交易地址</div>
                  <div class="info-value">{{ transaction.deliveryAddress || '未填写' }}</div>
                </div>
                <div class="transaction-info-item full-width">
                  <div class="info-label">备注</div>
                  <div class="info-value">{{ transaction.remark || '无' }}</div>
                </div>
              </div>
            </div>
          </el-card>
        </div>
      </div>
      
      <!-- 操作区域 -->
      <el-card shadow="hover" class="actions-card">
        <div class="transaction-section">
          <h2 class="section-title">交易操作</h2>
          <div class="transaction-actions">
            <!-- 待确认状态 (0) -->
            <template v-if="transaction.status === 0">
              <!-- 卖家操作：确认或取消 -->
              <template v-if="transaction.sellerId === userInfo.id">
                <el-button
                  type="success"
                  @click="confirmTransaction(transaction.id)"
                  size="large"
                  class="action-btn primary-btn"
                >
                  <el-icon><Check /></el-icon> 确认交易
                </el-button>
                <el-button
                  type="danger"
                  @click="cancelTransaction(transaction.id)"
                  size="large"
                  class="action-btn"
                >
                  <el-icon><Close /></el-icon> 取消交易
                </el-button>
              </template>
              
              <!-- 买家操作：只能取消 -->
              <template v-else-if="transaction.buyerId === userInfo.id">
                <el-button
                  type="danger"
                  @click="cancelTransaction(transaction.id)"
                  size="large"
                  class="action-btn primary-btn"
                >
                  <el-icon><Close /></el-icon> 取消交易
                </el-button>
              </template>
            </template>
            
            <!-- 进行中状态 (1) -->
            <template v-else-if="transaction.status === 1">
              <!-- 卖家操作：标记已完成 -->
              <template v-if="transaction.sellerId === userInfo.id">
                <el-button
                  type="success"
                  @click="markAsCompleted(transaction.id)"
                  size="large"
                  class="action-btn primary-btn"
                >
                  <el-icon><Check /></el-icon> 标记已完成
                </el-button>
                <el-button
                  type="danger"
                  @click="cancelTransaction(transaction.id)"
                  size="large"
                  class="action-btn"
                >
                  <el-icon><Close /></el-icon> 取消交易
                </el-button>
              </template>
              
              <!-- 买家操作：标记已完成 -->
              <template v-else-if="transaction.buyerId === userInfo.id">
                <el-button
                  type="success"
                  @click="markAsCompleted(transaction.id)"
                  size="large"
                  class="action-btn primary-btn"
                >
                  <el-icon><Check /></el-icon> 确认收货
                </el-button>
                <el-button
                  type="danger"
                  @click="cancelTransaction(transaction.id)"
                  size="large"
                  class="action-btn"
                >
                  <el-icon><Close /></el-icon> 取消交易
                </el-button>
              </template>
            </template>
            
            <!-- 其他状态 -->
            <template v-else>
              <el-button
                type="info"
                @click="loadTransactionDetail"
                size="large"
                class="action-btn"
              >
                <el-icon><Refresh /></el-icon> 刷新数据
              </el-button>
            </template>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 加载状态 -->
    <div v-else-if="loading" class="loading-state">
      <el-skeleton :rows="10" animated />
    </div>
    
    <!-- 空状态 -->
    <div v-else class="empty-state">
      <el-empty description="交易不存在或已删除"></el-empty>
      <el-button type="primary" @click="goBack" class="mt-4">
        <el-icon><ArrowLeft /></el-icon> 返回列表
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import useUserStore from '../stores/user'
import useProductStore from '../stores/product'
import * as transactionApi from '../api/transactions'
import * as reviewApi from '../api/reviews'
import { 
  ArrowLeft, 
  Check, 
  Close, 
  InfoFilled, 
  Refresh, 
  User, 
  Goods 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const productStore = useProductStore()

// 数据
const loading = ref(true)
const transaction = ref(null)
const userInfo = ref({})

// 评价表单数据
const reviewForm = ref({
  rating: 0,
  content: '',
  productId: null,
  reviewerId: null,
  revieweeId: null
})
const submittingReview = ref(false)
const hasReviewed = ref(false) // 标记该交易是否已经评价过
const transactionReview = ref(null) // 存储交易的评价信息

// 获取交易ID
const transactionId = computed(() => Number(route.params.id))

// 方法
const loadTransactionDetail = async () => {
  if (!transactionId.value) return
  
  try {
    loading.value = true
    // 使用正确的方法名getTransactionDetail，而不是getTransactionById
    // 注意：响应拦截器已经将response处理为直接返回数据，所以直接使用response
    const response = await transactionApi.getTransactionDetail(transactionId.value)
    transaction.value = response
    
    // 根据productId获取商品详情，显示更多商品信息
    if (transaction.value.productId) {
      try {
        const productDetail = await productStore.getProductById(transaction.value.productId)
        if (productDetail) {
          // 将商品详情合并到交易对象中，便于模板使用
          transaction.value.product = productDetail
        }
      } catch (error) {
        console.error('加载商品详情失败:', error)
        // 加载商品详情失败不影响交易详情显示
      }
    }
    
    // 加载交易的评价
    await loadTransactionReview()
    
    // 初始化评价表单数据
    if (transaction.value.status === 2 && transaction.value.buyerId === userInfo.value.id && !hasReviewed.value) {
      reviewForm.value = {
        rating: 0,
        content: '',
        productId: transaction.value.productId,
        reviewerId: userInfo.value.id,
        revieweeId: transaction.value.sellerId
      }
    }
  } catch (error) {
    console.error('加载交易详情失败:', error)
    ElMessage.error('加载交易详情失败')
  } finally {
    loading.value = false
  }
}

// 加载交易的评价
const loadTransactionReview = async () => {
  if (!transactionId.value) return
  
  try {
    const response = await reviewApi.getTransactionReview(transactionId.value)
    transactionReview.value = response
    hasReviewed.value = !!response
  } catch (error) {
    console.error('加载交易评价失败:', error)
    // 加载评价失败不影响其他功能
  }
}

// 提交评价
const submitReview = async () => {
  if (!reviewForm.value.rating || !reviewForm.value.content.trim()) {
    ElMessage.warning('请填写评分和评价内容')
    return
  }
  
  try {
    submittingReview.value = true
    
    // 构造符合后端API要求的请求参数
    const reviewData = {
      transactionId: transactionId.value,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content.trim()
    }
    
    // 提交评价
    const response = await reviewApi.submitReview(reviewData)
    
    ElMessage.success('评价提交成功')
    
    // 标记为已评价并更新评价信息
    hasReviewed.value = true
    transactionReview.value = response
    
    // 重置评价表单
    reviewForm.value = {
      rating: 0,
      content: '',
      productId: null,
      reviewerId: null,
      revieweeId: null
    }
  } catch (error) {
    console.error('提交评价失败:', error)
    if (error.message === '该交易已经评价过') {
      ElMessage.warning(error.message)
      hasReviewed.value = true
    } else {
      ElMessage.error('提交评价失败')
    }
  } finally {
    submittingReview.value = false
  }
}

const loadUserInfo = async () => {
  try {
    const user = await userStore.getUserInfo()
    if (user) {
      userInfo.value = user
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const goBack = () => {
  // 如果是从用户中心来的，返回用户中心
  if (route.query.from === 'profile') {
    router.push('/profile?tab=my-transactions')
  } else {
    router.go(-1)
  }
}

const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const goToUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

// 确认交易 - 卖家操作，将状态从0改为1
const confirmTransaction = async (transactionId) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, 1)
    ElMessage.success('交易确认成功')
    loadTransactionDetail()
  } catch (error) {
    console.error('确认交易失败:', error)
    ElMessage.error('确认交易失败')
  }
}

// 取消交易 - 将状态改为3
const cancelTransaction = async (transactionId) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, 3)
    ElMessage.success('交易已取消')
    loadTransactionDetail()
  } catch (error) {
    console.error('取消交易失败:', error)
    ElMessage.error('取消交易失败')
  }
}

// 标记交易已完成 - 将状态改为2
const markAsCompleted = async (transactionId) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, 2)
    ElMessage.success('交易已完成')
    loadTransactionDetail()
  } catch (error) {
    console.error('标记完成失败:', error)
    ElMessage.error('标记完成失败')
  }
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info', // 待确认
    1: 'warning', // 进行中
    2: 'success', // 已完成
    3: 'danger' // 已取消
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待确认',
    1: '进行中',
    2: '已完成',
    3: '已取消'
  }
  return statusMap[status] || status
}

const getDeliveryMethodText = (method) => {
  const methodMap = {
    1: '当面交易',
    2: '快递配送'
  }
  return methodMap[method] || '未知'
}

// 获取商品新旧程度文本
const getConditionText = (condition) => {
  const conditionMap = {
    1: '全新',
    2: '九成新',
    3: '八成新',
    4: '七成新',
    5: '六成新',
    6: '五成新及以下'
  }
  return conditionMap[condition] || '未知'
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

// 生命周期
onMounted(async () => {
  await loadUserInfo()
  await loadTransactionDetail()
})
</script>

<style scoped>
/* 全局样式 */
.transactions-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 页面头部 */
.page-header {
  margin-bottom: 24px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.header-content h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
}

/* 交易详情容器 */
.transaction-detail {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 状态卡片 */
.status-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
}

.status-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-title {
  margin: 0 0 16px 0;
  font-size: 18px;
  font-weight: 600;
  color: #374151;
}

.status-card .section-title {
  color: white;
  margin: 0;
}

.status-tag {
  font-size: 16px;
  font-weight: 600;
}

/* 主要内容区域 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 380px;
  gap: 20px;
}

/* 左侧列 */
.left-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 商品卡片 */
.product-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  border: none;
}

.transaction-section {
  margin-bottom: 0;
}

/* 商品容器 */
.product-container {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 16px 0;
}

/* 商品图片 */
.product-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 48px;
  color: #909399;
}

/* 商品详情 */
.product-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.product-title {
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
  margin: 0;
}

.product-price {
  font-size: 28px;
  font-weight: 700;
  color: #ef4444;
  margin: 0;
}

/* 商品图片 */
.product-img {
  width: 100%;
  height: 100%;
  border-radius: 8px;
}

/* 商品元信息 */
.product-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
}

.meta-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
  min-width: 80px;
}

.meta-value {
  font-size: 14px;
  color: #1f2937;
  font-weight: 500;
}

/* 商品描述 */
.product-description {
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border-left: 4px solid #667eea;
}

.description-title {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 12px 0;
}

.description-content {
  font-size: 14px;
  color: #6b7280;
  line-height: 1.6;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

/* 商品标签 */
.product-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.product-tag {
  background: #f0f9ff;
  color: #0284c7;
  border: 1px solid #bae6fd;
  font-size: 12px;
}

.view-detail-btn {
  align-self: flex-start;
  margin-top: 8px;
}

/* 右侧列 */
.right-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 用户信息卡片 */
.user-info-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  border: none;
}

/* 用户信息网格 */
.user-info-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 用户信息项 */
.user-info-item {
  padding: 16px;
  background: #f9fafb;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.user-info-item:hover {
  background: #f0f2f5;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.user-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.user-icon {
  font-size: 16px;
  color: #606266;
}

.user-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.user-value {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

/* 详情卡片 */
.detail-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  border: none;
}

/* 交易信息网格 */
.transaction-info-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 交易信息项 */
.transaction-info-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px 16px;
  background: #f9fafb;
  border-radius: 8px;
}

.transaction-info-item.full-width {
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.info-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
  min-width: 80px;
}

.transaction-info-item.full-width .info-label {
  min-width: auto;
}

.info-value {
  font-size: 14px;
  color: #1f2937;
  font-weight: 500;
  text-align: right;
  flex: 1;
  margin-left: 16px;
}

.transaction-info-item.full-width .info-value {
  text-align: left;
  margin-left: 0;
  word-break: break-word;
  line-height: 1.5;
}

/* 操作卡片 */
.actions-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  border: none;
}

/* 操作按钮区域 */
.transaction-actions {
  display: flex;
  gap: 16px;
  justify-content: flex-start;
  flex-wrap: wrap;
  padding: 8px 0;
}

.action-btn {
  padding: 12px 24px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 160px;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.action-btn.primary-btn {
  min-width: 200px;
}

/* 加载状态 */
.loading-state {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.mt-4 {
  margin-top: 16px;
}

/* 评价卡片样式 */
.review-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  border: none;
}

/* 评价表单样式 */
.review-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 评分区域样式 */
.review-rating {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 评价标签样式 */
.review-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

/* 评分组件样式 */
.rating-component {
  font-size: 24px;
}

/* 评价内容区域样式 */
.review-content-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 评价文本框样式 */
.review-textarea {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 12px;
  font-size: 14px;
  resize: none;
  transition: all 0.3s ease;
}

.review-textarea:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* 评价操作按钮样式 */
.review-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid #e5e7eb;
}

/* 提交评价按钮样式 */
.submit-review-btn {
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 600;
  border-radius: 8px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.submit-review-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.submit-review-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 已评价卡片样式 */
.reviewed-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  border: none;
}

/* 已评价信息样式 */
.reviewed-info {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  background-color: #f0f9eb;
  border-radius: 8px;
  gap: 16px;
}

/* 已评价图标样式 */
.reviewed-icon {
  font-size: 32px;
  color: #67c23a;
}

/* 已评价文本样式 */
.reviewed-text {
  font-size: 16px;
  color: #67c23a;
  font-weight: 500;
}

/* 已存在评价样式 */
.existing-review {
  padding: 20px;
  background-color: #f9fafb;
  border-radius: 8px;
  border-left: 4px solid #67c23a;
}

/* 评价项样式 */
.review-item {
  margin-bottom: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

/* 评价标签样式 */
.review-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

/* 评价值样式 */
.review-value {
  font-size: 14px;
  color: #1f2937;
  font-weight: 500;
}

/* 评价内容样式 */
.review-content {
  font-size: 14px;
  color: #1f2937;
  line-height: 1.5;
  padding: 12px;
  background-color: #ffffff;
  border-radius: 4px;
  border: 1px solid #e5e7eb;
  word-break: break-word;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
  }
  
  .right-column {
    order: -1;
  }
}

@media (max-width: 768px) {
  .transactions-container {
    padding: 16px;
  }
  
  .header-content {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }
  
  .header-content h1 {
    font-size: 24px;
  }
  
  .product-container {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .product-image {
    width: 100%;
    height: 200px;
  }
  
  .transaction-actions {
    flex-direction: column;
    width: 100%;
  }
  
  .action-btn {
    width: 100%;
    justify-content: center;
  }
  
  .action-btn.primary-btn {
    min-width: auto;
  }
}

@media (max-width: 480px) {
  .header-content h1 {
    font-size: 20px;
  }
  
  .product-title {
    font-size: 16px;
  }
  
  .product-price {
    font-size: 24px;
  }
}
</style>