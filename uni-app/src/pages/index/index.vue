<template>
  <view class="home">
    <!-- 英雄区域 -->
    <view class="hero-section">
      <view class="hero-content">
        <text class="hero-title">校园闲置交易平台</text>
        <text class="hero-subtitle">让闲置物品在校园内循环起来，环保又经济</text>
        <view class="hero-cta">
          <button class="btn btn-primary" @click="goToPublish">
            <text class="btn-icon">+</text>
            <text>发布闲置物品</text>
          </button>
          <button class="btn btn-secondary" @click="goToSearch">
            <text class="btn-icon">🔍</text>
            <text>浏览所有商品</text>
          </button>
        </view>
      </view>
      <view class="hero-image">
        <view class="hero-illustration">📦</view>
      </view>
    </view>

    <!-- 活动推荐区域 -->
    <view class="activity-recommendation-section">
      <view class="section-header">
        <text class="section-title">
          <text class="section-icon">📅</text>
          校园活动
        </text>
      </view>
      <view v-if="recommendedActivities.length === 0" class="no-activity">
        <text class="empty-text">暂无活动</text>
      </view>
      <scroll-view v-else scroll-x class="activity-carousel-wrapper">
        <view class="activity-grid">
          <view 
            v-for="(activity, index) in recommendedActivities" 
            :key="activity.id"
            class="activity-item"
            @click="goToActivityDetail(activity.id)"
          >
            <view class="activity-item-image">
              <image 
                :src="activity.posterUrl || '/static/images/placeholder.png'" 
                mode="aspectFill"
              />
            </view>
            <text class="activity-item-title">{{ activity.name }}</text>
            <view class="activity-item-meta">
              <view class="activity-item-status" :class="getActivityStatusClass(activity)">
                <text>{{ getActivityStatusText(activity) }}</text>
              </view>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 热门推荐区域 -->
    <view class="recommendation-section">
      <view class="section-header">
        <text class="section-title">
          <text class="section-icon">⭐</text>
          热门推荐
        </text>
      </view>
      <view v-if="hotProducts.length === 0" class="no-product">
        <text class="empty-text">暂无热门商品</text>
      </view>
      <scroll-view v-else scroll-x class="recommendation-carousel-wrapper">
        <view class="recommendation-grid">
          <view 
            v-for="(product, index) in hotProducts" 
            :key="product.id"
            class="recommendation-item"
            @click="goToDetail(product.id)"
          >
            <view class="recommendation-item-image">
              <image 
                :src="getProductImage(product)" 
                mode="aspectFill"
              />
            </view>
            <text class="recommendation-item-title">{{ product.name }}</text>
            <view class="recommendation-item-meta">
              <text class="recommendation-item-price">¥{{ product.price }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 筛选工具栏 -->
    <view class="filter-toolbar">
      <!-- 分类标签按钮组 -->
      <scroll-view scroll-x class="category-scroll">
        <view class="category-buttons">
          <button 
            v-for="category in allCategories" 
            :key="category.id"
            class="category-btn"
            :class="{ active: activeTab === category.id.toString() }"
            @click="handleCategoryChange(category.id.toString())"
          >
            {{ category.name }}
          </button>
        </view>
      </scroll-view>
      
      <!-- 下拉筛选器组 -->
      <view class="filter-selects">
        <picker :range="sortOptions" range-key="label" @change="handleSortChange">
          <view class="select-container">
            <view class="filter-select">
              <text>{{ currentSortLabel }}</text>
              <text class="arrow">▼</text>
            </view>
          </view>
        </picker>
      </view>
      
      <!-- 价格范围筛选器 -->
      <view class="price-filter">
        <view class="price-inputs">
          <input 
            v-model="priceRange.min" 
            placeholder="最低价" 
            type="number"
            class="price-input"
          />
          <text class="price-separator">-</text>
          <input 
            v-model="priceRange.max" 
            placeholder="最高价" 
            type="number"
            class="price-input"
          />
        </view>
        <button class="price-apply-btn" @click="handlePriceFilter">应用</button>
      </view>
      
      <!-- 高级筛选展开/收起 -->
      <button class="advanced-filter-toggle" @click="toggleAdvancedFilter">
        <text>{{ showAdvancedFilter ? '收起筛选' : '高级筛选' }}</text>
        <text v-if="showAdvancedFilter" class="toggle-icon">▲</text>
        <text v-else class="toggle-icon">▼</text>
      </button>
      
      <!-- 筛选结果反馈 -->
      <view class="filter-results">
        <text class="result-count">共 {{ total }} 件商品</text>
        <button class="reset-btn" @click="resetFilters">重置筛选</button>
      </view>
    </view>
    
    <!-- 高级筛选面板 -->
    <view class="advanced-filter-panel" v-if="showAdvancedFilter">
      <view class="advanced-filter-content">
        <!-- 商品状态筛选 -->
        <view class="filter-item">
          <text class="filter-label">商品状态</text>
          <view class="filter-options">
              <checkbox-group :value="advancedFilters.status" @change="handleStatusChange">
                <label class="checkbox-item">
                  <checkbox value="available" />
                  <text>在售中</text>
                </label>
                <label class="checkbox-item">
                  <checkbox value="reserved" />
                  <text>已预订</text>
                </label>
                <label class="checkbox-item">
                  <checkbox value="sold" />
                  <text>已售出</text>
                </label>
              </checkbox-group>
            </view>
        </view>
        
        <!-- 发布时间筛选 -->
        <view class="filter-item">
          <text class="filter-label">发布时间</text>
          <view class="filter-options">
              <radio-group :value="advancedFilters.publishTime" @change="handlePublishTimeChange">
                <label class="radio-item">
                  <radio value="all" />
                  <text>全部</text>
                </label>
                <label class="radio-item">
                  <radio value="today" />
                  <text>今天</text>
                </label>
                <label class="radio-item">
                  <radio value="week" />
                  <text>本周</text>
                </label>
                <label class="radio-item">
                  <radio value="month" />
                  <text>本月</text>
                </label>
              </radio-group>
            </view>
        </view>
        
        <!-- 价格区间预设 -->
        <view class="filter-item">
          <text class="filter-label">价格区间</text>
          <view class="filter-options">
              <radio-group :value="advancedFilters.pricePreset" @change="handlePricePresetChange">
                <label class="radio-item" v-for="preset in pricePresets" :key="preset.value">
                  <radio :value="preset.value" />
                  <text>{{ preset.label }}</text>
                </label>
              </radio-group>
            </view>
        </view>
        
        <!-- 应用和重置按钮 -->
        <view class="advanced-filter-actions">
          <button type="primary" class="apply-btn" @click="applyAdvancedFilters">应用筛选</button>
          <button class="reset-advanced-btn" @click="resetAdvancedFilters">重置</button>
        </view>
      </view>
    </view>

    <!-- 产品列表 -->
    <view class="product-list">
      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <view class="skeleton-card" v-for="i in 3" :key="i">
          <view class="skeleton-image"></view>
          <view class="skeleton-content">
            <view class="skeleton-title"></view>
            <view class="skeleton-text"></view>
            <view class="skeleton-price"></view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else-if="products.length === 0" class="empty-state">
        <text class="empty-text">暂无产品</text>
      </view>
      
      <!-- 产品网格 -->
      <view v-else class="product-grid">
        <view
          v-for="(product, index) in products"
          :key="product.id"
          class="product-card"
          :style="{ animationDelay: `${index * 0.1}s` }"
          @click="goToDetail(product.id)"
        >
          <view class="card-body">
            <!-- 图片区域 -->
            <view class="product-image">
              <!-- 收藏按钮 -->
              <button class="favorite-btn" :class="{ favorited: product.isFavorite }" @click.stop="toggleFavorite(product)">
                <text v-if="product.isFavorite">★</text>
                <text v-else>☆</text>
              </button>
              
              <!-- 状态标签 -->
              <view class="status-badge" v-if="product.status === 1">新品</view>
              
              <!-- 图片 -->
              <image
                :src="getProductImage(product)"
                mode="aspectFill"
                class="product-img"
              />
            </view>
            
            <!-- 内容区域 -->
            <view class="product-info">
              <!-- 分类标签 -->
              <view class="category-tag">{{ product.categoryName }}</view>
              
              <!-- 产品标题 -->
              <text class="product-title">{{ product.name }}</text>
              
              <!-- 产品描述 -->
              <text class="description">{{ product.description || '暂无描述' }}</text>
              
              <!-- 价格区域 -->
              <view class="price-area">
                <text class="price">¥{{ product.price }}</text>
              </view>
              
              <!-- 卖家信息 -->
              <view class="seller-info">
                <view class="seller-avatar" @click.stop="goToUserProfile(product.userId)">
                  <image v-if="product.userAvatar" :src="getUserAvatar(product.userAvatar)" class="avatar-image" />
                  <text v-else>{{ product.userName?.charAt(0) || 'U' }}</text>
                </view>
                <view class="seller-details">
                  <view class="seller-meta">
                    <text class="seller-name" @click.stop="goToUserProfile(product.userId)">
                      {{ product.userName || '未知卖家' }}
                    </text>
                    <text class="credit">信用良好</text>
                    <text class="publish-time">{{ formatDate(product.createdAt) }}</text>
                  </view>
                </view>
              </view>
              
              <!-- 快速操作按钮 -->
              <view class="quick-actions">
                <button size="mini" type="primary" @click.stop="goToDetail(product.id)">
                  查看详情
                </button>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 加载更多 -->
    <view v-if="!loading && products.length > 0 && hasMore" class="load-more" @click="loadMore">
      <text>加载更多...</text>
    </view>
    
    <view v-if="!loading && products.length > 0 && !hasMore" class="no-more">
      <text>没有更多了</text>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useProductStore } from '../../stores/product'
import { useUserStore } from '../../stores/user'
import { useFavoriteStore } from '../../stores/favorite'
import requestUtils from '../../utils/request'

const productStore = useProductStore()
const userStore = useUserStore()
const favoriteStore = useFavoriteStore()

// 数据
const activeTab = ref('all')
const loading = ref(false)
const products = ref([])
const hotProducts = ref([])
const recommendedActivities = ref([])
const categories = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('default')
const priceRange = ref({ min: '', max: '' })
const hasMore = ref(true)
const showAdvancedFilter = ref(false)

// 高级筛选
const advancedFilters = ref({
  status: ['available'],
  publishTime: 'all',
  pricePreset: 'all'
})

// 价格区间预设选项
const pricePresets = [
  { label: '全部', value: 'all' },
  { label: '0-50元', value: '0-50' },
  { label: '50-100元', value: '50-100' },
  { label: '100-200元', value: '100-200' },
  { label: '200-500元', value: '200-500' },
  { label: '500元以上', value: '500+' }
]

// 排序选项
const sortOptions = [
  { label: '默认', value: 'default' },
  { label: '价格升序', value: 'price_asc' },
  { label: '价格降序', value: 'price_desc' },
  { label: '最新发布', value: 'newest' }
]

const currentSortLabel = computed(() => {
  const option = sortOptions.find(opt => opt.value === sortBy.value)
  return option ? option.label : '默认'
})

// 包含"全部"类别的完整分类列表
const allCategories = computed(() => {
  const level1Categories = categories.value.filter(category => !category.parentId || category.parentId === 0)
  return [{ id: 'all', name: '全部' }, ...level1Categories]
})

// 处理产品图片的方法
const getProductImage = (product) => {
  if (!product) return '/static/images/placeholder.png'
  
  let productImage = ''
  
  if (product.images) {
    if (typeof product.images === 'string') {
      try {
        const imagesArray = JSON.parse(product.images)
        if (Array.isArray(imagesArray) && imagesArray.length > 0) {
          productImage = imagesArray[0]
        }
      } catch (e) {
        console.error('解析images字段失败:', e)
      }
    } else if (Array.isArray(product.images) && product.images.length > 0) {
      productImage = product.images[0]
    }
  }
  
  if (!productImage && product.image) {
    if (typeof product.image === 'string') {
      if (product.image.includes(',')) {
        productImage = product.image.split(',')[0].trim()
      } else {
        productImage = product.image
      }
    } else if (Array.isArray(product.image) && product.image.length > 0) {
      productImage = product.image[0]
    }
  }
  
  if (productImage) {
    if (!productImage.startsWith('http://') && !productImage.startsWith('https://')) {
      // 移除可能的重复前缀
      productImage = productImage.replace('http://localhost:8880', '')
      productImage = productImage.replace('http://localhost:8083', '')
      
      // 确保路径以斜杠开头
      if (!productImage.startsWith('/')) {
        productImage = '/' + productImage
      }
      
      // 确保使用完整的 URL，添加域名前缀
      productImage = 'http://localhost:8083' + productImage
    }
  }
  
  return productImage || '/static/images/placeholder.png'
}

// 处理用户头像的方法
const getUserAvatar = (avatar) => {
  if (!avatar) return ''
  
  let avatarUrl = avatar
  
  if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
    avatarUrl = avatarUrl.replace('http://localhost:8880', 'http://localhost:8083')
    if (!avatarUrl.startsWith('/')) {
      avatarUrl = '/' + avatarUrl
    }
    // 确保使用完整的 URL，添加域名前缀
    if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
      avatarUrl = 'http://localhost:8083' + avatarUrl
    }
  }
  
  return avatarUrl
}

// 收藏功能
const toggleFavorite = async (product) => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.navigateTo({ url: '/pages/login/login' })
    return
  }
  
  try {
    const success = await favoriteStore.toggleFavorite(product.id)
    if (success) {
      product.isFavorite = favoriteStore.isFavorited(product.id)
      uni.showToast({
        title: product.isFavorite ? '已收藏' : '已取消收藏',
        icon: 'success'
      })
    }
  } catch (error) {
    uni.showToast({ title: '操作失败，请重试', icon: 'none' })
  }
}

const handleCategoryChange = (tabName) => {
  activeTab.value = tabName
  currentPage.value = 1
  loadProducts()
}

const handleSortChange = (e) => {
  sortBy.value = sortOptions[e.detail.value].value
  currentPage.value = 1
  loadProducts()
}

// 价格范围筛选
const handlePriceFilter = () => {
  currentPage.value = 1
  loadProducts()
}

// 处理价格预设选择
const handlePricePresetChange = (e) => {
  const value = e.detail.value
  if (value === 'all') {
    priceRange.value = { min: '', max: '' }
  } else if (value === '500+') {
    priceRange.value = { min: '500', max: '' }
  } else {
    const [min, max] = value.split('-')
    priceRange.value = { min, max }
  }
  advancedFilters.value.pricePreset = value
  handlePriceFilter()
}

// 处理状态选择变化
const handleStatusChange = (e) => {
  advancedFilters.value.status = e.detail.value
}

// 处理发布时间选择变化
const handlePublishTimeChange = (e) => {
  advancedFilters.value.publishTime = e.detail.value
}

// 高级筛选展开/收起
const toggleAdvancedFilter = () => {
  showAdvancedFilter.value = !showAdvancedFilter.value
}

// 应用高级筛选
const applyAdvancedFilters = () => {
  currentPage.value = 1
  loadProducts()
}

// 重置高级筛选
const resetAdvancedFilters = () => {
  advancedFilters.value = {
    status: ['available'],
    publishTime: 'all',
    pricePreset: 'all'
  }
  priceRange.value = { min: '', max: '' }
}

// 重置筛选
const resetFilters = () => {
  activeTab.value = 'all'
  sortBy.value = 'default'
  priceRange.value = { min: '', max: '' }
  advancedFilters.value = {
    status: ['available'],
    publishTime: 'all',
    pricePreset: 'all'
  }
  currentPage.value = 1
  loadProducts()
}

const loadProducts = async () => {
  loading.value = true

  try {
    let result
    const minPrice = priceRange.value.min
    const maxPrice = priceRange.value.max

    const statusList = []
    if (advancedFilters.value.status.includes('available')) {
      statusList.push(1) // 在售中
    }
    if (advancedFilters.value.status.includes('reserved')) {
      statusList.push(2) // 已预订
    }
    if (advancedFilters.value.status.includes('sold')) {
      statusList.push(4) // 已售出
    }

    if (activeTab.value === 'all') {
      result = await productStore.getProducts(currentPage.value, pageSize.value, minPrice, maxPrice, sortBy.value, statusList)
    } else {
      result = await productStore.getProductsByCategory(activeTab.value, currentPage.value, pageSize.value, minPrice, maxPrice, sortBy.value, statusList)
    }

    if (result) {
      if (currentPage.value === 1) {
        products.value = result.list || []
      } else {
        products.value = [...products.value, ...(result.list || [])]
      }
      total.value = result.total || 0
      hasMore.value = products.value.length < total.value
    }
  } catch (error) {
    console.error('加载产品失败:', error)
    uni.showToast({ title: '获取产品列表失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  loadProducts()
}

const goToDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const goToUserProfile = (userId) => {
  if (userId) {
    uni.navigateTo({ url: `/pages/user-profile/index?userId=${userId}` })
  }
}

const goToPublish = () => {
  uni.switchTab({ url: '/pages/product/publish' })
}

const goToSearch = () => {
  uni.switchTab({ url: '/pages/search/search' })
}

const goToActivities = () => {
  uni.navigateTo({ url: '/pages/activities/activities' })
}

const goToActivityDetail = (activityId) => {
  uni.navigateTo({ url: `/pages/activity/detail?id=${activityId}` })
}

// 活动相关方法
const getActivityStatusClass = (activity) => {
  const now = new Date()
  const startTime = activity.startTime ? new Date(activity.startTime) : null
  const endTime = activity.endTime ? new Date(activity.endTime) : null
  
  if (!startTime) return 'status-upcoming'
  if (now < startTime) return 'status-upcoming'
  if (now >= startTime && (!endTime || now <= endTime)) return 'status-ongoing'
  return 'status-ended'
}

const getActivityStatusText = (activity) => {
  const now = new Date()
  const startTime = activity.startTime ? new Date(activity.startTime) : null
  const endTime = activity.endTime ? new Date(activity.endTime) : null
  
  if (!startTime) return '即将开始'
  if (now < startTime) return '即将开始'
  if (now >= startTime && (!endTime || now <= endTime)) return '进行中'
  return '已结束'
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString()
}

// 加载热门商品
const loadHotProducts = async () => {
  try {
    await productStore.loadHotProducts(12)
    hotProducts.value = productStore.hotProducts
  } catch (error) {
    console.error('加载热门商品失败:', error)
    hotProducts.value = []
  }
}

// 加载推荐活动
const loadRecommendedActivities = async () => {
  try {
    const data = await requestUtils.request({
      url: '/activities/popular/list',
      method: 'GET',
      params: { limit: 5 }
    })
    
    if (Array.isArray(data)) {
      recommendedActivities.value = data
    } else if (data && Array.isArray(data.data)) {
      recommendedActivities.value = data.data
    } else if (data && data.list) {
      recommendedActivities.value = data.list
    } else {
      recommendedActivities.value = []
    }
  } catch (error) {
    console.error('加载推荐活动失败:', error)
    recommendedActivities.value = []
  }
}

// 生命周期
onMounted(async () => {
  // 加载分类
  try {
    const categoryList = await productStore.getCategories()
    categories.value = Array.isArray(categoryList) ? categoryList : []
  } catch (error) {
    console.error('加载分类失败:', error)
    categories.value = []
  }
  
  // 加载产品
  try {
    await loadProducts()
  } catch (error) {
    console.error('加载产品失败:', error)
    products.value = []
  }
  
  // 加载热门商品
  try {
    await loadHotProducts()
  } catch (error) {
    console.error('加载热门商品失败:', error)
    hotProducts.value = []
  }
  
  // 加载推荐活动
  try {
    await loadRecommendedActivities()
  } catch (error) {
    console.error('加载推荐活动失败:', error)
    recommendedActivities.value = []
  }
  
  // 初始化收藏状态
  if (userStore.isLoggedIn) {
    try {
      await favoriteStore.initFavorites()
      products.value.forEach(product => {
        product.isFavorite = favoriteStore.isFavorited(product.id)
      })
    } catch (error) {
      console.error('初始化收藏状态失败:', error)
    }
  }
})
</script>

<style scoped>
/* 动画定义 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(40rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50rpx);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50rpx);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

.home {
  background-color: #f9fafb;
  min-height: 100vh;
  padding: 0 24rpx;
}

/* 英雄区域样式 - 小程序垂直布局 */
.hero-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 32rpx;
  padding: 48rpx 32rpx;
  margin-bottom: 32rpx;
  margin-top: 24rpx;
  box-shadow: 0 8rpx 32rpx rgba(255, 122, 0, 0.3);
  overflow: hidden;
  animation: fadeInUp 0.8s ease-out forwards;
  text-align: center;
}

.hero-content {
  width: 100%;
  animation: fadeInUp 0.6s ease-out forwards;
  animation-delay: 0.2s;
  opacity: 0;
}

.hero-title {
  display: block;
  font-size: 36rpx;
  font-weight: 800;
  color: white;
  margin-bottom: 16rpx;
  line-height: 1.3;
  letter-spacing: -1rpx;
}

.hero-subtitle {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 32rpx;
  line-height: 1.5;
}

.hero-cta {
  display: flex;
  flex-direction: row;
  gap: 16rpx;
  justify-content: center;
}

.hero-cta .btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx 28rpx;
  border-radius: 32rpx;
  font-size: 26rpx;
  font-weight: 700;
  border: none;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.15);
  flex: 1;
  max-width: 300rpx;
}

.btn-icon {
  font-size: 28rpx;
}

.hero-cta .btn-primary {
  background: rgba(255, 255, 255, 0.95);
  color: #FF7A00;
}

.hero-cta .btn-secondary {
  background: transparent;
  color: white;
  border: 2rpx solid rgba(255, 255, 255, 0.9);
}

.hero-image {
  display: none;
}

.hero-illustration {
  display: none;
}

/* 区块标题 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0 16rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.section-icon {
  font-size: 28rpx;
}

/* 活动推荐区域 */
.activity-recommendation-section {
  margin-bottom: 24rpx;
}

.activity-carousel-wrapper {
  white-space: nowrap;
}

.activity-grid {
  display: inline-flex;
  gap: 16rpx;
  padding-bottom: 8rpx;
}

.activity-item {
  width: 280rpx;
  background: white;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.06);
  display: inline-block;
}

.activity-item-image {
  width: 100%;
  height: 160rpx;
  background: #f5f5f5;
  overflow: hidden;
}

.activity-item-image image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.activity-item-title {
  display: block;
  font-size: 24rpx;
  font-weight: 600;
  color: #333;
  margin: 12rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.activity-item-meta {
  padding: 0 12rpx 12rpx;
}

.activity-item-status {
  display: inline-block;
  padding: 4rpx 12rpx;
  border-radius: 16rpx;
  font-size: 18rpx;
  font-weight: 500;
}

.status-upcoming {
  background: rgba(59, 130, 246, 0.1);
  color: #3B82F6;
}

.status-ongoing {
  background: rgba(16, 185, 129, 0.1);
  color: #10B981;
}

.status-ended {
  background: rgba(156, 163, 175, 0.1);
  color: #9CA3AF;
}

/* 热门推荐区域 */
.recommendation-section {
  margin-bottom: 24rpx;
}

.recommendation-carousel-wrapper {
  white-space: nowrap;
}

.recommendation-grid {
  display: inline-flex;
  gap: 16rpx;
  padding-bottom: 8rpx;
}

.recommendation-item {
  width: 240rpx;
  background: white;
  border-radius: 20rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.06);
  display: inline-block;
}

.recommendation-item-image {
  width: 100%;
  height: 240rpx;
  background: #f5f5f5;
  overflow: hidden;
}

.recommendation-item-image image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.recommendation-item-title {
  display: block;
  font-size: 22rpx;
  font-weight: 500;
  color: #333;
  margin: 12rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.recommendation-item-meta {
  padding: 0 12rpx 12rpx;
}

.recommendation-item-price {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: #FF7A00;
}

/* 筛选工具栏样式 - 小程序优化 */
.filter-toolbar {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24rpx;
  border: 2rpx solid #e5e7eb;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  padding: 20rpx;
  margin-bottom: 24rpx;
  position: relative;
  animation: slideDown 0.5s ease-out forwards;
  opacity: 0;
}

.filter-toolbar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 24rpx 24rpx 0 0;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 分类标签按钮组 */
.category-scroll {
  white-space: nowrap;
  margin-bottom: 16rpx;
}

.category-buttons {
  display: inline-flex;
  gap: 12rpx;
}

.category-btn {
  padding: 12rpx 24rpx;
  border-radius: 40rpx;
  border: 2rpx solid #d1d5db;
  background: white;
  color: #6b7280;
  font-size: 24rpx;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  transition: all 0.3s;
}

.category-btn.active {
  border-color: #FF7A00;
  background: #FF7A00;
  color: white;
  transform: translateY(-2rpx);
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.2);
}

/* 下拉筛选器组 */
.filter-selects {
  margin-bottom: 16rpx;
}

.select-container {
  position: relative;
  min-width: 140rpx;
}

.filter-select {
  padding: 16rpx 20rpx;
  background: #f9fafb;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  font-size: 24rpx;
  color: #374151;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-select .arrow {
  font-size: 18rpx;
  color: #9ca3af;
}

/* 价格范围筛选器 */
.price-filter {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: #f9fafb;
  padding: 16rpx;
  border-radius: 16rpx;
  margin-bottom: 16rpx;
}

.price-inputs {
  display: flex;
  align-items: center;
  gap: 8rpx;
  flex: 1;
}

.price-input {
  flex: 1;
  padding: 12rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 12rpx;
  font-size: 22rpx;
  text-align: center;
}

.price-separator {
  color: #6b7280;
  font-size: 22rpx;
  font-weight: 500;
}

.price-apply-btn {
  padding: 12rpx 20rpx;
  background: #FF7A00;
  color: white;
  border: none;
  border-radius: 12rpx;
  font-size: 22rpx;
  font-weight: 500;
}

/* 高级筛选展开/收起按钮 */
.advanced-filter-toggle {
  display: flex;
  align-items: center;
  gap: 8rpx;
  background: none;
  border: none;
  color: #FF7A00;
  font-size: 22rpx;
  cursor: pointer;
  padding: 12rpx;
  border-radius: 12rpx;
  margin-bottom: 12rpx;
}

.toggle-icon {
  font-size: 18rpx;
}

/* 筛选结果反馈 */
.filter-results {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.result-count {
  color: #6b7280;
  font-size: 22rpx;
}

.reset-btn {
  padding: 12rpx 20rpx;
  background: white;
  border: 2rpx solid #ffd9b3;
  color: #FF7A00;
  border-radius: 12rpx;
  font-size: 22rpx;
  font-weight: 500;
}

/* 高级筛选面板 */
.advanced-filter-panel {
  background: rgba(255, 255, 255, 0.85);
  border-radius: 20rpx;
  margin-bottom: 24rpx;
  overflow: hidden;
  border: 2rpx solid #e5e7eb;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  animation: expand 0.3s ease-out;
}

@keyframes expand {
  from {
    opacity: 0;
    max-height: 0;
    padding: 0;
  }
  to {
    opacity: 1;
    max-height: 800rpx;
    padding: 0;
  }
}

.advanced-filter-content {
  padding: 24rpx;
}

.filter-item {
  margin-bottom: 24rpx;
}

.filter-label {
  display: block;
  font-size: 24rpx;
  font-weight: 500;
  color: #111827;
  margin-bottom: 12rpx;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: 22rpx;
  color: #374151;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 6rpx;
  font-size: 22rpx;
  color: #374151;
}

.advanced-filter-actions {
  display: flex;
  gap: 12rpx;
  justify-content: flex-end;
  margin-top: 24rpx;
  padding-top: 16rpx;
  border-top: 2rpx solid #e5e7eb;
}

.apply-btn {
  padding: 16rpx 24rpx;
  background: #FF7A00;
  color: white;
  border: none;
  border-radius: 16rpx;
  font-size: 24rpx;
  font-weight: 500;
}

.reset-advanced-btn {
  padding: 16rpx 24rpx;
  background: white;
  border: 2rpx solid #e5e7eb;
  color: #6b7280;
  border-radius: 16rpx;
  font-size: 24rpx;
}

/* 产品网格布局 - 2列网格 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
}

/* 产品卡片样式 - 紧凑型 */
.product-card {
  background: rgba(255, 255, 255, 0.9);
  border: 2rpx solid #e5e7eb;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
  opacity: 0;
  animation: fadeInUp 0.5s ease-out forwards;
  position: relative;
}

.card-body {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.product-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 6rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  transform: scaleX(0);
  transition: transform 0.3s;
}

.product-card:active::before {
  transform: scaleX(1);
}

/* 图片区域样式 */
.product-image {
  height: 320rpx;
  overflow: hidden;
  position: relative;
  background: #f3f4f6;
  border-radius: 24rpx 24rpx 0 0;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:active .product-img {
  transform: scale(1.05);
}

/* 收藏按钮样式 */
.favorite-btn {
  position: absolute;
  top: 16rpx;
  left: 16rpx;
  width: 56rpx;
  height: 56rpx;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16rpx);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
  border: 2rpx solid transparent;
  font-size: 28rpx;
}

.favorite-btn.favorited {
  background: rgba(239, 68, 68, 0.1);
  border-color: #EF4444;
  color: #EF4444;
}

/* 状态标签样式 */
.status-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-size: 18rpx;
  font-weight: bold;
  padding: 8rpx 16rpx;
  border-radius: 0 0 0 16rpx;
  z-index: 10;
}

/* 内容区域样式 */
.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20rpx;
}

/* 分类标签样式 */
.category-tag {
  display: inline-block;
  background: rgba(255, 122, 0, 0.08);
  color: #FF7A00;
  font-size: 18rpx;
  padding: 4rpx 12rpx;
  border-radius: 16rpx;
  margin-bottom: 8rpx;
  font-weight: 500;
  align-self: flex-start;
}

/* 产品标题样式 */
.product-title {
  font-size: 26rpx;
  font-weight: 600;
  color: #111827;
  line-height: 1.3;
  margin-bottom: 8rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 描述样式 */
.description {
  display: none;
}

/* 价格区域样式 */
.price-area {
  margin-bottom: 12rpx;
  display: flex;
  align-items: baseline;
  gap: 4rpx;
  height: 48rpx;
  align-items: center;
}

.price {
  color: #FF7A00;
  font-size: 32rpx;
  font-weight: 700;
}

/* 卖家信息样式 */
.seller-info {
  display: flex;
  align-items: center;
  margin-top: auto;
  padding-top: 12rpx;
  border-top: 1rpx solid #f3f4f6;
}

.seller-avatar {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-size: 22rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12rpx;
  flex-shrink: 0;
  overflow: hidden;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.seller-details {
  flex: 1;
  min-width: 0;
}

.seller-meta {
  display: flex;
  align-items: center;
  gap: 8rpx;
  flex-wrap: wrap;
}

.seller-name {
  font-size: 22rpx;
  color: #374151;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
  min-width: 0;
}

.credit {
  display: none;
}

.publish-time {
  display: none;
}

/* 快速操作按钮样式 */
.quick-actions {
  display: none;
}

/* 加载状态 */
.loading-state {
  padding: 24rpx 0;
}

.skeleton-card {
  background: white;
  border-radius: 24rpx;
  overflow: hidden;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.06);
}

.skeleton-image {
  height: 320rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-content {
  padding: 20rpx;
}

.skeleton-title {
  height: 48rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 12rpx;
  border-radius: 6rpx;
}

.skeleton-text {
  height: 24rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 12rpx;
  border-radius: 6rpx;
  width: 80%;
}

.skeleton-price {
  height: 36rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  width: 40%;
  border-radius: 6rpx;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80rpx 24rpx;
}

.empty-text {
  display: block;
  margin-top: 24rpx;
  color: #9ca3af;
  font-size: 26rpx;
}

.no-activity,
.no-product {
  text-align: center;
  padding: 40rpx 24rpx;
  color: #9ca3af;
  font-size: 24rpx;
}

/* 加载更多 */
.load-more {
  text-align: center;
  padding: 32rpx;
  color: #6b7280;
  font-size: 26rpx;
}

.no-more {
  text-align: center;
  padding: 32rpx;
  color: #9ca3af;
  font-size: 24rpx;
}

/* 响应式设计 - 小程序默认使用移动端布局 */
@media (max-width: 768rpx) {
  .hero-section {
    padding: 40rpx 24rpx;
  }
  
  .hero-title {
    font-size: 32rpx;
  }
  
  .hero-cta {
    flex-direction: column;
  }
  
  .hero-cta .btn {
    max-width: 100%;
  }
}
</style>