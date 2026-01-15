<template>
  <div class="user-profile">
    <div class="profile-layout">
      <!-- 左侧边栏 -->
      <aside class="profile-sidebar">
        <!-- 用户信息卡片 -->
        <div class="user-card">
          <div class="avatar-container">
            <div class="user-avatar-wrapper" @click="handleAvatarClick">
      <el-avatar 
        :size="100" 
        class="user-avatar"
        :src="userInfo.avatar ? userInfo.avatar : null"
      >
        {{ !userInfo.avatar && userInfo.username ? userInfo.username.charAt(0).toUpperCase() : '' }}
      </el-avatar>
      <div class="avatar-overlay" v-if="isCurrentUser">
        <span class="overlay-icon"><Camera /></span>
        <span class="overlay-text">更换头像</span>
      </div>
    </div>
          </div>
          
          <h3 class="user-name">{{ userInfo.username }}</h3>
          <span class="user-role">普通用户</span>
          
          <!-- 用户统计 -->
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-number">{{ products.length }}</span>
              <span class="stat-label">发布商品</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ reviews.length }}</span>
              <span class="stat-label">评价数量</span>
            </div>
            <div class="stat-item">
              <span class="stat-number">{{ userInfo.fanCount || 0 }}</span>
              <span class="stat-label">粉丝</span>
            </div>
          </div>
          
          <!-- 操作按钮区域 -->
          <div class="action-buttons">
            <!-- 编辑资料按钮 -->
            <el-button 
              v-if="isCurrentUser" 
              link
              class="edit-profile-btn"
              @click="activeTab = 'settings'"
            >
              编辑资料
            </el-button>
            <!-- 关注/取消关注按钮 -->
            <el-button 
              v-else
              :type="isFollowing ? 'default' : 'primary'"
              :class="['follow-btn', { 'active': isFollowing }]"
              @click="toggleFollow"
            >
              {{ isFollowing ? '已关注' : '关注' }}
            </el-button>
          </div>
        </div>
        
        <!-- 导航菜单 -->
        <nav class="profile-nav">
          <a 
            class="nav-item" 
            :class="{ active: activeTab === 'my-products' }" 
            @click="activeTab = 'my-products'"
          >
            <span class="nav-icon"><Box /></span>
            {{ isCurrentUser ? '我的商品' : '商品' }}
          </a>
          <!-- 只有当前用户可以查看交易记录 -->
          <a 
            v-if="isCurrentUser"
            class="nav-item" 
            :class="{ active: activeTab === 'my-transactions' }" 
            @click="activeTab = 'my-transactions'"
          >
            <span class="nav-icon"><ShoppingCart /></span>
            我的交易
          </a>
          <a 
            class="nav-item" 
            :class="{ active: activeTab === 'my-reviews' }" 
            @click="activeTab = 'my-reviews'"
          >
            <span class="nav-icon"><Star /></span>
            {{ isCurrentUser ? '我的评价' : '评价' }}
          </a>
          <!-- 只有当前用户可以查看个人设置 -->
          <a 
            v-if="isCurrentUser" 
            class="nav-item" 
            :class="{ active: activeTab === 'settings' }" 
            @click="activeTab = 'settings'"
          >
            <span class="nav-icon"><Setting /></span>
            个人设置
          </a>
        </nav>
      </aside>
      
      <!-- 右侧主内容区 -->
      <main class="profile-main">
        <!-- 内容头部 -->
        <div class="content-header">
          <h2 class="content-title">{{ tabTitle }}</h2>
          <div class="content-actions">
            <el-button 
              v-if="activeTab === 'my-products' && isCurrentUser" 
              type="primary" 
              @click="$router.push('/publish')"
            >
              <el-icon><Plus /></el-icon>发布新商品
            </el-button>
          </div>
        </div>
        
        <!-- 内容区域 -->
        <div class="content-body">
          <!-- 我的商品 -->
          <div v-if="activeTab === 'my-products'" class="tab-panel">
            <!-- 状态筛选 -->
            <div class="status-filters">
              <span 
                v-for="filter in productStatusFilters" 
                :key="filter.value"
                class="status-filter"
                :class="{ active: productFilter === filter.value }"
                @click="productFilter = filter.value"
              >
                {{ filter.label }}
              </span>
            </div>
            
            <!-- 商品管理表格 -->
            <div class="products-table">
              <!-- 表格头部 -->
              <div class="table-header">
                <div class="header-item" style="width: 50%;">商品信息</div>
                <div class="header-item" style="width: 15%;">状态</div>
                <div class="header-item" style="width: 15%;">价格</div>
                <div class="header-item" style="width: 20%;">操作</div>
              </div>
              
              <!-- 商品列表 -->
              <div class="table-body">
                <div 
                  v-for="product in filteredProducts" 
                  :key="product.id"
                  class="product-row"
                >
                  <div class="product-info">
                    <div class="product-image">
                      <el-image
                        :src="product.image || ''"
                        fit="cover"
                        lazy
                        :fallback="''"
                      ></el-image>
                    </div>
                    <div class="product-details">
                      <h4 class="product-title">{{ product.name || '未命名商品' }}</h4>
                      <p class="product-desc">{{ product.description || '暂无描述' }}</p>
                      <div class="product-meta">
                        <span class="product-date">{{ formatDate(product.createdAt || new Date()) }}</span>
                      </div>
                    </div>
                  </div>
                  
                  <div class="product-status">
                    <span 
                      class="status-badge"
                      :class="getStatusClass(product.status)"
                    >
                      {{ product.status === 1 ? '可交易' : product.status === 0 ? '待审核' : '已售出' }}
                    </span>
                  </div>
                  
                  <div class="product-price">¥{{ product.price || 0 }}</div>
                  
                  <div class="product-actions" v-if="isCurrentUser">
                    <button 
                      class="action-btn edit"
                      @click="editProduct(product.id)"
                    >
                      <el-icon><Edit /></el-icon>编辑
                    </button>
                    <button 
                      class="action-btn delete"
                      @click="deleteProduct(product.id)"
                    >
                      <el-icon><Delete /></el-icon>删除
                    </button>
                  </div>
                </div>
                
                <!-- 空状态 -->
                <div v-if="filteredProducts.length === 0" class="empty-state">
                  <el-empty description="暂无商品"></el-empty>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 我的交易 -->
          <div v-else-if="activeTab === 'my-transactions'" class="tab-panel">
            <!-- 状态筛选 -->
            <div class="status-filters">
              <span 
                v-for="filter in transactionStatusFilters" 
                :key="filter.value"
                class="status-filter"
                :class="{ active: transactionFilter === filter.value }"
                @click="transactionFilter = filter.value"
              >
                {{ filter.label }}
              </span>
            </div>
            
            <!-- 订单列表 -->
            <div class="orders-list">
              <div 
                v-for="transaction in filteredTransactions" 
                :key="transaction.id"
                class="order-card"
              >
                <!-- 订单头部 -->
                <div class="order-header">
                  <div class="order-info">
                    <span class="order-id">订单号: {{ transaction.id }}</span>
                    <span class="order-date">{{ formatDate(transaction.createdAt) }}</span>
                  </div>
                  <span 
                    class="order-status"
                    :class="getOrderStatusClass(transaction.status)"
                  >
                    {{ getStatusText(transaction.status) }}
                  </span>
                </div>
                
                <!-- 订单商品 -->
                <div class="order-product">
                  <div class="product-image">
                      <el-image
                        :src="transaction.productImage || ''"
                        fit="cover"
                        lazy
                        :fallback="''"
                      >
                        <template #error>
                          <div class="no-image-placeholder"></div>
                        </template>
                      </el-image>
                    </div>
                    <div class="product-details">
                      <h4 class="product-title">{{ transaction.productName || '未知商品' }}</h4>
                    <div class="product-specs">
                      <span>单价: ¥{{ transaction.price }}</span>
                    </div>
                    <div class="product-meta">
                      <span class="user-info">
                        <template v-if="transaction.buyerId === userInfo.id">
                          卖家: <span class="clickable" @click="goToUserProfile(transaction.sellerId)">
                            {{ transaction.sellerName || '未知' }}
                          </span>
                        </template>
                        <template v-else>
                          买家: <span class="clickable" @click="goToUserProfile(transaction.buyerId)">
                            {{ transaction.buyerName || '未知' }}
                          </span>
                        </template>
                      </span>
                    </div>
                  </div>
                </div>
                
                <!-- 订单底部 -->
                <div class="order-footer">
                  <div class="order-total">总计: ¥{{ transaction.price }}</div>
                  <div class="order-actions">
                    <el-button size="small" type="primary" @click="viewTransaction(transaction.id)">
                      详情
                    </el-button>
                    
                    <!-- 待确认状态 (0) -->
                    <template v-if="transaction.status === 0">
                      <!-- 卖家操作：确认或取消 -->
                      <template v-if="transaction.sellerId === userInfo.id">
                        <el-button
                          size="small"
                          type="success"
                          @click="confirmTransaction(transaction.id)"
                        >
                          确认交易
                        </el-button>
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                      
                      <!-- 买家操作：只能取消 -->
                      <template v-else-if="transaction.buyerId === userInfo.id">
                        <el-button
                          size="small"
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
                          size="small"
                          type="success"
                          @click="markAsCompleted(transaction.id)"
                        >
                          标记已完成
                        </el-button>
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                      
                      <!-- 买家操作：标记已完成 -->
                      <template v-else-if="transaction.buyerId === userInfo.id">
                        <el-button
                          size="small"
                          type="success"
                          @click="markAsCompleted(transaction.id)"
                        >
                          确认收货
                        </el-button>
                        <el-button
                          size="small"
                          type="danger"
                          @click="cancelTransaction(transaction.id)"
                        >
                          取消交易
                        </el-button>
                      </template>
                    </template>
                  </div>
                </div>
              </div>
              
              <!-- 空状态 -->
              <div v-if="filteredTransactions.length === 0" class="empty-state">
                <el-empty description="暂无交易记录"></el-empty>
              </div>
            </div>
          </div>
          
          <!-- 我的评价 -->
          <div v-else-if="activeTab === 'my-reviews'" class="tab-panel">
            <!-- 评价网格 -->
            <div class="reviews-grid">
              <el-card
                v-for="review in reviews"
                :key="review.id"
                class="review-card"
                shadow="hover"
              >
                <div class="review-header">
                  <div class="review-info">
                    <span class="review-type">{{ review.reviewerId === userInfo.id ? '我评价的' : '评价我的' }}</span>
                    <span class="review-date">{{ formatDate(review.createdAt) }}</span>
                  </div>
                  <el-rate
                    v-model="review.rating"
                    disabled
                  ></el-rate>
                </div>
                <div class="review-content">{{ review.content }}</div>
                <div class="review-meta">
                  <span class="product-info">
                    商品: <a @click="$router.push(`/product/${review.productId}`)">{{ review.productTitle || '未知商品' }}</a>
                  </span>
                  <span class="user-info">
                    {{ review.reviewerId === userInfo.id ? `评价对象: ${review.revieweeName}` : `评价者: ${review.reviewerName}` }}
                  </span>
                </div>
              </el-card>
            </div>
            
            <!-- 空状态 -->
            <div v-if="reviews.length === 0" class="empty-state">
              <el-empty description="暂无评价记录"></el-empty>
            </div>
          </div>
          
          <!-- 个人设置 -->
          <div v-else-if="activeTab === 'settings'" class="tab-panel">
            <el-form :model="profileForm" label-width="100px" class="settings-form">
              <el-form-item label="用户名">
                <el-input v-model="profileForm.username" disabled></el-input>
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="profileForm.email"></el-input>
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="profileForm.phone"></el-input>
              </el-form-item>
              <el-form-item label="旧密码">
                <el-input v-model="profileForm.oldPassword" type="password"></el-input>
              </el-form-item>
              <el-form-item label="新密码">
                <el-input v-model="profileForm.newPassword" type="password"></el-input>
              </el-form-item>
              <el-form-item label="确认新密码">
                <el-input v-model="profileForm.confirmPassword" type="password"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateProfile">保存修改</el-button>
                <el-button @click="resetForm">重置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </div>
      </main>
    </div>
    
    <!-- 隐藏的文件上传input -->
    <input 
      ref="fileInput" 
      type="file" 
      accept="image/*" 
      style="display: none;" 
      @change="handleFileUpload"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useRouter } from 'vue-router'
import axios from 'axios'
import useUserStore from '../stores/user'
import useProductStore from '../stores/product'
import * as userApi from '../api/user'  // 导入用户API
import * as reviewApi from '../api/reviews'  // 导入评价API
import * as transactionApi from '../api/transactions'  // 导入交易API
import { Camera, User, ChatDotRound, Phone, Calendar, Plus, Edit, Delete, Box, ShoppingCart, Star, Setting } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox, ElRate } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const productStore = useProductStore()

// 文件上传引用
const fileInput = ref(null)

// 数据
const userInfo = ref({
  id: '',
  username: '',
  email: '',
  phone: '',
  createdAt: '',
  avatar: ''
})
const activeTab = ref('my-products')
const isCurrentUser = ref(false)
const isFollowing = ref(false)

// 商品相关
const products = ref([])
const productFilter = ref('all')
const productStatusFilters = ref([
  { label: '全部商品', value: 'all' },
  { label: '可交易', value: 'available' },
  { label: '已售出', value: 'sold' }
])

// 交易相关
const transactions = ref([])
const transactionFilter = ref('all')
const transactionStatusFilters = ref([
  { label: '全部交易', value: 'all' },
  { label: '我买到的', value: 'buying' },
  { label: '我卖出的', value: 'selling' }
])

// 评价相关
const reviews = ref([])
const reviewsLoading = ref(false)

// 个人设置表单
const profileForm = ref({
  username: '',
  email: '',
  phone: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 计算属性
const filteredProducts = computed(() => {
  if (productFilter.value === 'all') {
    return products.value
  }
  return products.value.filter(product => 
    productFilter.value === 'available' 
      ? product.status === 1 
      : product.status === 2
  )
})

const filteredTransactions = computed(() => {
  if (transactionFilter.value === 'all') {
    return transactions.value
  }
  return transactions.value.filter(transaction => 
    transactionFilter.value === 'buying' 
      ? transaction.buyerId === userInfo.value.id 
      : transaction.sellerId === userInfo.value.id
  )
})

// 标签页标题
const tabTitle = computed(() => {
  const titles = {
    'my-products': isCurrentUser.value ? '我的商品' : '商品',
    'my-transactions': '我的交易',
    'my-reviews': isCurrentUser.value ? '我的评价' : '评价',
    'settings': '个人设置'
  }
  return titles[activeTab.value] || '个人中心'
})

// 方法
// 检查关注状态
const checkFollowStatus = async () => {
  // 只有当前不是自己且用户已登录时才检查关注状态
  if (isCurrentUser.value || !userInfo.value.id) {
    return
  }
  
  // 先获取当前用户信息，确保isLoggedIn状态的准确性
  await userStore.getUserInfo()
  
  if (!userStore.isLoggedIn) {
    return
  }
  
  try {
    // 注意：axios响应拦截器已经处理了响应，直接返回data值
    const isFollowingData = await axios.get(`/follows/check/${userInfo.value.id}`)
    isFollowing.value = isFollowingData
  } catch (error) {
    // 输出错误日志以便调试
    console.error('检查关注状态失败:', error)
    // 错误处理，例如设置默认状态
    isFollowing.value = false
  }
}

// 关注/取消关注用户
const toggleFollow = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    // 跳转到登录页面
    router.push('/login')
    return
  }
  
  if (!userInfo.value.id) {
    ElMessage.error('用户ID不存在')
    return
  }
  
  try {
    // 确保userInfo.value.id是数字类型
    const followedId = parseInt(userInfo.value.id)
    if (isNaN(followedId)) {
      ElMessage.error('用户ID格式错误')
      return
    }
    
    if (isFollowing.value) {
      // 取消关注
      await axios.post(`/follows/unfollow/${followedId}`)
      isFollowing.value = false
      ElMessage.success('已取消关注')
    } else {
      // 关注
      await axios.post(`/follows/follow/${followedId}`)
      isFollowing.value = true
      ElMessage.success('关注成功')
    }
  } catch (error) {
    // 输出详细错误日志以便调试
    console.error('关注/取消关注失败:', error)
    console.error('错误配置:', error.config)
    if (error.response) {
      console.error('错误响应:', error.response)
      console.error('响应状态:', error.response.status)
      console.error('响应数据:', error.response.data)
      console.error('响应头:', error.response.headers)
    } else if (error.request) {
      console.error('错误请求:', error.request)
    } else {
      console.error('错误消息:', error.message)
    }
    // 根据错误类型显示不同的提示信息
    if (error.response) {
      // 服务器返回错误状态码
      if (error.response.status === 401) {
        ElMessage.error('请先登录')
        // 跳转到登录页面
        router.push('/login')
      } else {
        // 显示具体的错误信息
        const errorMessage = error.response.data?.message || '操作失败'
        ElMessage.error(errorMessage)
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      ElMessage.error('网络错误，请求未收到响应')
    } else {
      // 请求配置错误
      ElMessage.error('请求配置错误: ' + error.message)
    }
  }
}

const loadUserInfo = async () => {
  // 获取当前用户信息
  const currentUser = await userStore.getUserInfo()
  if (!currentUser) {
    return
  }
  
  // 获取URL中的用户ID
  const userId = route.params.id
  
  if (userId) {
    // 查看指定用户资料
    try {
      const user = await userApi.getUserById(userId)
      userInfo.value = user
      // 如果URL中的ID与当前用户ID匹配，则设置为当前用户
      isCurrentUser.value = currentUser.id === user.id
      // 更新表单数据
      profileForm.value.username = user.username
      profileForm.value.email = user.email
      profileForm.value.phone = user.phone || ''
      
      // 检查关注状态
      await checkFollowStatus()
    } catch (error) {
      console.error('获取用户信息失败:', error)
      ElMessage.error('获取用户信息失败')
    }
  } else {
    // 查看当前用户资料
    userInfo.value = currentUser
    profileForm.value.username = currentUser.username
    profileForm.value.email = currentUser.email
    profileForm.value.phone = currentUser.phone || ''
    isCurrentUser.value = true
  }
}

const loadUserProducts = async () => {
  try {
    if (userInfo.value.id) {
      if (isCurrentUser.value) {
        // 获取当前用户的商品列表
        const result = await productStore.getUserProducts()
        products.value = result
      } else {
        // 获取指定用户的商品列表，调用专门的API端点
        const response = await axios.get(`/products/user/${userInfo.value.id}`)
        // 处理响应数据
        let productList = []
        if (Array.isArray(response)) {
          productList = response
        } else if (response.list) {
          productList = response.list
        }
        products.value = productList
      }
    }
  } catch (error) {
    console.error('加载用户商品失败:', error)
  }
}

const loadTransactions = async () => {
  // 只在查看当前用户资料时加载交易列表
  if (isCurrentUser.value) {
    try {
      // 注意：响应拦截器已经将response处理为直接返回数据，所以直接使用response
      const response = await transactionApi.getTransactionList()
      const transactionsList = response.data
      
      // 为每个交易获取商品详情，包括图片信息
      for (const transaction of transactionsList) {
        try {
          // 获取商品详情
          const product = await productStore.getProductById(transaction.productId)
          if (product) {
            // 将商品图片信息添加到交易对象中
            transaction.productImage = product.images && product.images.length > 0 ? product.images[0] : ''
          }
        } catch (error) {
          console.error(`获取商品${transaction.productId}详情失败:`, error)
          transaction.productImage = ''
        }
      }
      
      transactions.value = transactionsList
    } catch (error) {
      console.error('加载交易列表失败:', error)
      ElMessage.error('加载交易列表失败')
    }
  } else {
    // 查看其他用户资料时，交易列表为空
    transactions.value = []
  }
}

// 更新交易状态
const updateTransactionStatus = async (transactionId, newStatus) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, newStatus)
    ElMessage.success('交易状态更新成功')
    // 重新加载交易列表
    loadTransactions()
  } catch (error) {
    console.error('更新交易状态失败:', error)
    ElMessage.error('更新交易状态失败')
  }
}

// 确认交易 - 卖家操作，将状态从0改为1
const confirmTransaction = async (transactionId) => {
  await updateTransactionStatus(transactionId, 1)
}

// 取消交易 - 将状态改为3
const cancelTransaction = async (transactionId) => {
  await updateTransactionStatus(transactionId, 3)
}

// 标记交易已完成 - 将状态改为2
const markAsCompleted = async (transactionId) => {
  await updateTransactionStatus(transactionId, 2)
}

const updateProfile = async () => {
  // 验证表单
  if (profileForm.value.newPassword && profileForm.value.newPassword !== profileForm.value.confirmPassword) {
    ElMessage.error('两次输入的新密码不一致')
    return
  }

  try {
    // 准备要更新的数据，包含当前头像信息
    const updateData = {
      id: userInfo.value.id,
      username: profileForm.value.username,
      email: profileForm.value.email,
      phone: profileForm.value.phone,
      avatar: userInfo.value.avatar  // 保留当前头像
    }

    // 如果有新密码，则调用修改密码接口
    if (profileForm.value.newPassword && profileForm.value.oldPassword) {
      try {
        await userApi.updateUserPassword(profileForm.value.oldPassword, profileForm.value.newPassword)
        ElMessage.success('密码已更新')
        // 密码更新成功后，清除密码输入框
        profileForm.value.oldPassword = ''
        profileForm.value.newPassword = ''
        profileForm.value.confirmPassword = ''
      } catch (passwordError) {
        ElMessage.error('密码更新失败: ' + (passwordError.message || passwordError.response?.data?.message))
        return // 密码更新失败则不继续更新其他信息
      }
    }

    // 调用store中的更新方法
    await userStore.updateUserInfo(updateData)
    
    // 更新本地用户信息
    await loadUserInfo()
    
    ElMessage.success('个人信息已更新')
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新个人信息失败: ' + (error.message || error.response?.data?.message))
  }
}

const resetForm = () => {
  profileForm.value.email = userInfo.value.email
  profileForm.value.phone = userInfo.value.phone || ''
  profileForm.value.oldPassword = ''
  profileForm.value.newPassword = ''
  profileForm.value.confirmPassword = ''
}

const editProduct = (productId) => {
  router.push(`/edit-product/${productId}`)
}

const deleteProduct = async (productId) => {
  ElMessageBox.confirm('确定要删除这个商品吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 获取用户token
      const token = localStorage.getItem('token')
      if (!token) {
        ElMessage.error('请先登录')
        return
      }
      
      // 调用store中的删除方法
      await productStore.deleteProduct(productId, token)
      ElMessage.success('商品已删除')
      loadUserProducts() // 重新加载商品列表
    } catch (error) {
      ElMessage.error('删除商品失败: ' + error.message)
    }
  }).catch(() => {})
}

const viewTransaction = (transactionId) => {
  router.push({
    path: `/transaction/${transactionId}`,
    query: { from: 'profile' }
  })
}

const goToUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

const confirmPayment = (transactionId) => {
  console.log('确认付款:', transactionId)
  ElMessage.success('付款成功')
  loadTransactions()
}

const confirmDelivery = (transactionId) => {
  console.log('确认发货:', transactionId)
  ElMessage.success('发货成功')
  loadTransactions()
}

// 处理头像点击
const handleAvatarClick = () => {
  console.log('Avatar clicked')
  console.log('isCurrentUser:', isCurrentUser.value)
  console.log('fileInput:', fileInput.value)
  
  // 不管isCurrentUser是什么值，都尝试触发文件上传
  if (fileInput.value) {
    fileInput.value.click()
    console.log('File input clicked')
  } else {
    console.error('File input not found')
  }
}

// 触发文件上传
const triggerFileUpload = () => {
  console.log('triggerFileUpload called')
  if (fileInput.value) {
    fileInput.value.click()
  } else {
    console.error('File input not found')
  }
}

// 处理文件上传
const handleFileUpload = async (event) => {
  console.log('File upload triggered')
  const file = event.target.files[0]
  if (!file) {
    console.log('No file selected')
    return
  }

  console.log('Selected file:', file.name, file.type, file.size)

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    console.error('File type error:', file.type)
    ElMessage.error('请选择图片文件')
    return
  }

  // 验证文件大小 (最大5MB)
  if (file.size > 5 * 1024 * 1024) {
    console.error('File size error:', file.size)
    ElMessage.error('图片大小不能超过5MB')
    return
  }

  try {
    // 创建FormData对象
    const formData = new FormData()
    formData.append('avatar', file)
    console.log('FormData created, has file:', formData.has('avatar'))

    // 调用store中的上传头像方法
    console.log('Calling userStore.uploadUserAvatar...')
    const response = await userStore.uploadUserAvatar(formData)
    console.log('Store response:', response)
    
    // 更新本地用户信息
    await loadUserInfo()
    
    ElMessage.success('头像上传成功')
    
    // 清空文件输入框
    event.target.value = ''
  } catch (error) {
    console.error('上传头像失败:', error)
    console.error('Error config:', error.config)
    console.error('Error response:', error.response)
    console.error('Error message:', error.message)
    ElMessage.error('上传头像失败: ' + (error.response?.data?.message || error.message))
  }
}

const getStatusType = (status) => {
  const typeMap = {
    'WAITING_PAYMENT': 'warning',
    'WAITING_CONFIRMATION': 'info',
    'IN_TRANSIT': 'primary',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    'WAITING_PAYMENT': '待付款',
    'WAITING_CONFIRMATION': '待确认',
    'IN_TRANSIT': '运输中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return textMap[status] || status
}

// 获取商品状态类名
const getStatusClass = (status) => {
  switch (status) {
    case 1: return 'status-available' // 可交易
    case 0: return 'status-pending' // 待审核
    case 2: return 'status-sold' // 已售出
    default: return ''
  }
}

// 获取订单状态类名
const getOrderStatusClass = (status) => {
  switch (status) {
    case 'WAITING_PAYMENT': return 'status-waiting-payment' // 待付款
    case 'WAITING_CONFIRMATION': return 'status-waiting-confirmation' // 待确认
    case 'IN_TRANSIT': return 'status-in-transit' // 运输中
    case 'COMPLETED': return 'status-completed' // 已完成
    case 'CANCELLED': return 'status-cancelled' // 已取消
    default: return ''
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString()
}

// 评价相关方法
const loadUserReviews = async () => {
  reviewsLoading.value = true
  try {
    if (userInfo.value.id) {
      // 根据用户ID获取评价列表
      const response = await reviewApi.getUserReviews(userInfo.value.id)
      // 由于axios响应拦截器已经直接返回了response.data，所以response已经是评价列表本身
      reviews.value = Array.isArray(response) ? response : []
    } else {
      reviews.value = []
    }
  } catch (error) {
    console.error('加载用户评价失败:', error)
    ElMessage.error('加载用户评价失败')
  } finally {
    reviewsLoading.value = false
  }
}

// 生命周期
onMounted(async () => {
  await loadUserInfo()
  // 只有在用户信息加载成功后才加载其他数据
  if (userInfo.value.id) {
    // 加载商品和评价
    await Promise.all([
      loadUserProducts(),
      loadUserReviews()
    ])
    // 只有当前用户才加载交易记录
    if (isCurrentUser.value) {
      await loadTransactions()
    }
    // 如果是查看其他用户，确保当前标签页是商品页
    if (!isCurrentUser.value && activeTab.value === 'my-transactions') {
      activeTab.value = 'my-products'
    }
  }
})
</script>

<style scoped>
.clickable {
  color: #ff7a00;
  cursor: pointer;
  text-decoration: underline;
}

.clickable:hover {
  color: #e66a00;
}
/* 全局样式 */
.user-profile {
  background-color: #F9FAFB;
  min-height: calc(100vh - 140px);
  padding: 40px 20px;
}

/* 页面布局 */
.profile-layout {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  gap: 40px;
  align-items: flex-start;
}

/* 左侧导航栏 */
.profile-sidebar {
  width: 280px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}

/* 用户信息卡片 */
.user-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 30px;
  text-align: center;
  margin-bottom: 20px;
}

/* 头像容器 */
.avatar-container {
  position: relative;
  margin-bottom: 20px;
}

/* 头像包装 */
.user-avatar-wrapper {
  position: relative;
  display: inline-block;
  cursor: pointer;
}

.user-avatar {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  font-size: 48px;
  color: white;
  transition: transform 0.3s ease;
}

.user-avatar-wrapper:hover .user-avatar {
  transform: scale(1.05);
}

/* 头像悬停遮罩 */
.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  color: white;
}

.user-avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.overlay-icon {
  font-size: 20px;
  margin-bottom: 4px;
}

.overlay-text {
  font-size: 12px;
  font-weight: 500;
}

/* 用户名称 */
.user-name {
  font-size: 22px;
  font-weight: 700;
  color: #1F2937;
  margin-bottom: 8px;
  margin-top: 0;
}

/* 用户身份 */
.user-role {
  display: inline-block;
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 20px;
}

/* 用户统计 */
.user-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 30px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 20px;
  font-weight: 700;
  color: #ff7a00;
  display: block;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: #6B7280;
  display: block;
}

/* 操作按钮区域 */
.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}

/* 编辑资料按钮 */
.edit-profile-btn {
  width: 100%;
  padding: 12px;
  background: transparent;
  border: 2px solid #ff7a00;
  color: #ff7a00;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.edit-profile-btn:hover {
  background: #ff7a00;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 关注按钮 */
.follow-btn {
  width: 100%;
  padding: 12px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.follow-btn.active {
  background: #67c23a;
  border-color: #67c23a;
}

.follow-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 导航菜单 */
.profile-nav {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 菜单项 */
.nav-item {
  display: flex;
  align-items: center;
  padding: 18px 24px;
  color: #6B7280;
  text-decoration: none;
  border-left: 4px solid transparent;
  transition: all 0.3s ease;
  position: relative;
  font-weight: 500;
  font-size: 15px;
}

.nav-item:hover {
  background: #F9FAFB;
  color: #ff7a00;
  border-left-color: #ff7a00;
}

.nav-item.active {
  background: linear-gradient(90deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 122, 0, 0.05) 100%);
  color: #ff7a00;
  border-left-color: #ff7a00;
  font-weight: 600;
}

/* 菜单图标 */
.nav-icon {
  width: 20px;
  text-align: center;
  margin-right: 16px;
  font-size: 18px;
}

/* 右侧主内容区 */
.profile-main {
  flex: 1;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 40px;
}

/* 内容头部 */
.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #E5E7EB;
}

/* 内容标题 */
.content-title {
  font-size: 24px;
  font-weight: 700;
  color: #1F2937;
  margin: 0;
}

/* 内容操作按钮 */
.content-actions .el-button {
  padding: 10px 20px;
  background: #ff7a00;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.content-actions .el-button:hover {
  background: #e66a00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
}

/* 标签面板 */
.tab-panel {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 状态筛选器 */
.status-filters {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.status-filter {
  padding: 8px 20px;
  background: #F3F4F6;
  color: #6B7280;
  border-radius: 20px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  user-select: none;
}

.status-filter:hover {
  background: #E5E7EB;
}

.status-filter.active {
  background: #ff7a00;
  color: white;
}

/* 商品管理表格 */
.products-table {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 表格头部 */
.table-header {
  display: flex;
  background: #F9FAFB;
  padding: 16px 24px;
  font-weight: 600;
  color: #374151;
  border-bottom: 1px solid #E5E7EB;
}

/* 表格头部项目 */
.header-item {
  display: flex;
  align-items: center;
  font-size: 14px;
}

/* 商品行 */
.product-row {
  display: flex;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #E5E7EB;
  transition: background-color 0.3s ease;
}

.product-row:last-child {
  border-bottom: none;
}

.product-row:hover {
  background: #F9FAFB;
}

/* 商品信息 */
.product-info {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

/* 商品图片 */
.product-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 商品详情 */
.product-details {
  flex: 1;
  min-width: 0;
}

/* 商品标题 */
.product-title {
  font-size: 16px;
  font-weight: 500;
  color: #1F2937;
  margin: 0 0 4px 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 商品描述 */
.product-desc {
  font-size: 13px;
  color: #6B7280;
  margin: 0 0 8px 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 商品元数据 */
.product-meta {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 商品价格 */
.product-price {
  font-size: 18px;
  font-weight: 600;
  color: #ff7a00;
}

/* 商品日期 */
.product-date {
  font-size: 13px;
  color: #9CA3AF;
}

/* 商品状态 */
.product-status {
  margin: 0 24px;
}

/* 状态徽章 */
.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-available {
  background: rgba(16, 185, 129, 0.1);
  color: #10B981;
}

.status-pending {
  background: rgba(245, 158, 11, 0.1);
  color: #F59E0B;
}

.status-sold {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
}

/* 商品操作按钮组 */
.product-actions {
  display: flex;
  gap: 8px;
}

/* 操作按钮 */
.action-btn {
  width: 80px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.action-btn.edit {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  border: 1px solid rgba(255, 122, 0, 0.2);
}

.action-btn.delete {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
  border: 1px solid rgba(239, 68, 68, 0.2);
}

/* 订单列表 */
.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 订单卡片 */
.order-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  border: 1px solid #E5E7EB;
}

/* 订单头部 */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #E5E7EB;
}

/* 订单信息 */
.order-info {
  display: flex;
  gap: 24px;
}

.order-id {
  font-weight: 600;
  color: #1F2937;
}

.order-date {
  font-size: 14px;
  color: #6B7280;
}

/* 订单状态 */
.order-status {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.status-waiting-payment {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
}

.status-waiting-confirmation {
  background: rgba(245, 158, 11, 0.1);
  color: #F59E0B;
}

.status-in-transit {
  background: rgba(59, 130, 246, 0.1);
  color: #3B82F6;
}

.status-completed {
  background: rgba(16, 185, 129, 0.1);
  color: #10B981;
}

.status-cancelled {
  background: rgba(107, 114, 128, 0.1);
  color: #6B7280;
}

/* 订单商品 */
.order-product {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  align-items: center;
}

/* 订单商品图片 */
.order-product .product-image {
  width: 80px;
  height: 80px;
}

/* 无图片占位符样式 */
.no-image-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  font-size: 24px;
}

/* 订单商品详情 */
.order-product .product-details {
  flex: 1;
}

/* 商品规格 */
.product-specs {
  font-size: 14px;
  color: #6B7280;
  margin-bottom: 8px;
  display: flex;
  gap: 16px;
}

/* 订单底部 */
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20px;
  border-top: 1px solid #E5E7EB;
}

/* 订单总价 */
.order-total {
  font-size: 20px;
  font-weight: 700;
  color: #1F2937;
}

/* 订单操作 */
.order-actions {
  display: flex;
  gap: 12px;
}

/* 评价网格 */
.reviews-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  margin-top: 24px;
}

/* 评价卡片 */
.review-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.review-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

/* 评价头部 */
.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

/* 评价信息 */
.review-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

/* 评价类型 */
.review-type {
  font-weight: 500;
  color: #303133;
}

/* 评价日期 */
.review-date {
  color: #909399;
  font-size: 12px;
}

/* 评价内容 */
.review-content {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
}

/* 评价元数据 */
.review-meta {
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: #909399;
  font-size: 14px;
  padding-top: 12px;
  border-top: 1px solid #eee;
}

/* 评价链接 */
.review-meta a {
  color: #ff7a00;
  text-decoration: none;
}

.review-meta a:hover {
  text-decoration: underline;
}

/* 设置表单 */
.settings-form {
  max-width: 600px;
  background: white;
  padding: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 响应式设计 - 平板端 */
@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
    gap: 20px;
  }
  
  .profile-sidebar {
    width: 100%;
    flex-direction: row;
    gap: 20px;
    align-items: stretch;
  }
  
  .user-card {
    flex: 1;
    margin-bottom: 0;
  }
  
  .profile-nav {
    flex: 1;
  }
  
  .profile-main {
    padding: 32px;
  }
  
  .reviews-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .product-row {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
    padding: 20px;
  }
  
  .product-status {
    margin: 0;
    align-self: flex-start;
  }
  
  .product-actions {
    justify-content: flex-start;
  }
}

/* 响应式设计 - 移动端 */
@media (max-width: 480px) {
  .user-profile {
    padding: 20px 16px;
    min-height: calc(100vh - 120px);
  }
  
  .profile-sidebar {
    flex-direction: column;
  }
  
  .profile-main {
    padding: 24px;
  }
  
  .content-header {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
    text-align: center;
  }
  
  .content-actions {
    justify-content: center;
  }
  
  .reviews-grid {
    grid-template-columns: 1fr;
  }
  
  .status-filters {
    justify-content: center;
  }
  
  .order-header {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
    text-align: center;
  }
  
  .order-info {
    justify-content: center;
  }
  
  .order-product {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .order-footer {
    flex-direction: column;
    gap: 16px;
    align-items: center;
  }
  
  .order-actions {
    justify-content: center;
    flex-wrap: wrap;
  }
}

/* 响应式设计 - 小屏幕手机 */
@media (max-width: 320px) {
  .user-profile {
    padding: 16px 12px;
  }
  
  .profile-main {
    padding: 20px;
  }
  
  .profile-nav {
    overflow-x: auto;
  }
  
  .nav-item {
    white-space: nowrap;
  }
  
  .content-title {
    font-size: 20px;
  }
  
  .settings-form {
    padding: 16px;
  }
  
  .action-btn {
    width: 70px;
    font-size: 13px;
  }
}
</style>