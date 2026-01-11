<template>
  <div class="transactions-container">
    <!-- 标题 -->
    <div class="page-header">
      <h1>交易详情</h1>
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </div>
    
    <!-- 交易详情卡片 -->
    <div v-if="transaction" class="transaction-detail">
      <el-card shadow="hover">
        <!-- 交易头部 -->
        <div class="transaction-header">
          <h2>交易信息</h2>
          <el-tag :type="getStatusType(transaction.status)">
            {{ getStatusText(transaction.status) }}
          </el-tag>
        </div>
        
        <!-- 商品信息 -->
        <div class="transaction-section">
          <h3>商品信息</h3>
          <div class="product-info">
            <div class="product-title">{{ transaction.product?.name || transaction.productName }}</div>
            <div class="product-price">¥{{ transaction.price }}</div>
          </div>
          <el-button type="primary" size="small" @click="goToProductDetail(transaction.productId)">
            查看商品详情
          </el-button>
        </div>
        
        <!-- 交易双方信息 -->
        <div class="transaction-section">
          <h3>交易双方</h3>
          <div class="user-info-grid">
            <div class="user-info-item">
              <div class="user-label">卖家</div>
              <div class="user-value" @click="goToUserProfile(transaction.sellerId)">
                {{ transaction.seller?.username || transaction.sellerName }}
              </div>
            </div>
            <div class="user-info-item">
              <div class="user-label">买家</div>
              <div class="user-value" @click="goToUserProfile(transaction.buyerId)">
                {{ transaction.buyer?.username || transaction.buyerName }}
              </div>
            </div>
          </div>
        </div>
        
        <!-- 交易详情 -->
        <div class="transaction-section">
          <h3>交易详情</h3>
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
        
        <!-- 操作按钮 -->
        <div class="transaction-actions">
          <el-button type="primary" @click="goBack">返回</el-button>
          
          <!-- 调试信息 - 便于开发查看状态 -->
          <div class="debug-info">
            当前状态: {{ transaction.status }}
            用户ID: {{ userInfo.id }}
            卖家ID: {{ transaction.sellerId || '未知' }}
            买家ID: {{ transaction.buyerId || '未知' }}
            卖家: {{ transaction.sellerName || '未知' }}
            买家: {{ transaction.buyerName || '未知' }}
          </div>
          
          <!-- 待确认状态 (0) -->
          <template v-if="transaction.status === 0">
            <!-- 卖家操作：确认或取消 -->
            <template v-if="transaction.sellerId === userInfo.id">
              <el-button
                type="success"
                @click="confirmTransaction(transaction.id)"
              >
                确认交易
              </el-button>
              <el-button
                type="danger"
                @click="cancelTransaction(transaction.id)"
              >
                取消交易
              </el-button>
            </template>
            
            <!-- 买家操作：只能取消 -->
            <template v-else-if="transaction.buyerId === userInfo.id">
              <el-button
                type="danger"
                @click="cancelTransaction(transaction.id)"
              >
                取消交易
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
              >
                标记已完成
              </el-button>
              <el-button
                type="danger"
                @click="cancelTransaction(transaction.id)"
              >
                取消交易
              </el-button>
            </template>
            
            <!-- 买家操作：标记已完成 -->
            <template v-else-if="transaction.buyerId === userInfo.id">
              <el-button
                type="success"
                @click="markAsCompleted(transaction.id)"
              >
                确认收货
              </el-button>
              <el-button
                type="danger"
                @click="cancelTransaction(transaction.id)"
              >
                取消交易
              </el-button>
            </template>
          </template>
          
          <!-- 其他状态 -->
          <template v-else>
            <el-button
              type="info"
              @click="loadTransactionDetail"
            >
              刷新数据
            </el-button>
          </template>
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
      <el-button type="primary" @click="goBack">返回列表</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import useUserStore from '../stores/user'
import * as transactionApi from '../api/transactions'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 数据
const loading = ref(true)
const transaction = ref(null)
const userInfo = ref({})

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
  } catch (error) {
    console.error('加载交易详情失败:', error)
    ElMessage.error('加载交易详情失败')
  } finally {
    loading.value = false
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
.transactions-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
}

.transaction-detail {
  margin-bottom: 24px;
}

.transaction-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.transaction-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
}

.transaction-section {
  margin-bottom: 24px;
}

.transaction-section h3 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.product-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.product-title {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.product-price {
  font-size: 20px;
  font-weight: 700;
  color: #ef4444;
}

.user-info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.user-info-item {
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.user-label {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 4px;
}

.user-value {
  font-size: 16px;
  font-weight: 500;
  color: #1f2937;
}

.transaction-info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.transaction-info-item {
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.transaction-info-item.full-width {
  grid-column: 1 / -1;
}

.info-label {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 4px;
}

.info-value {
  font-size: 16px;
  color: #1f2937;
  word-break: break-all;
}

.transaction-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-start;
  margin-top: 24px;
  flex-wrap: wrap;
}

/* 调试信息样式 */
.debug-info {
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  padding: 12px;
  margin: 12px 0;
  font-family: monospace;
  font-size: 14px;
  color: #1e40af;
  flex: 1;
  min-width: 300px;
  max-width: 100%;
  overflow-x: auto;
}

.loading-state {
  margin-bottom: 24px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}
</style>