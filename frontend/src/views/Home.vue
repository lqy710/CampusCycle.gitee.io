<template>
  <div class="home">
    <!-- 英雄区域 -->
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="hero-title">校园闲置交易平台</h1>
        <p class="hero-subtitle">让闲置物品在校园内循环起来，环保又经济</p>
        <div class="hero-cta">
          <router-link to="/publish" class="btn btn-primary">
            <el-icon><Plus /></el-icon>
            发布闲置物品
          </router-link>
          <router-link to="/search" class="btn btn-secondary">
            <el-icon><Search /></el-icon>
            浏览所有商品
          </router-link>
        </div>
      </div>
      <div class="hero-image">
        <div class="hero-illustration">
          <el-icon><Box /></el-icon>
        </div>
      </div>
    </div>

    <!-- 活动推荐区域 -->
    <div class="activity-recommendation-section">
      <h2 class="section-title">
        <el-icon><Calendar /></el-icon>
        校园活动
      </h2>
      <div class="activity-carousel-wrapper">
        <div v-if="recommendedActivities.length === 0" class="no-activity">
          <el-empty description="暂无活动" :image-size="80" />
        </div>
        <el-carousel v-else :interval="3000" height="280px" :show-arrow="true" v-model="currentActivitySlide">
          <el-carousel-item v-for="(slide, index) in totalActivitySlides" :key="index">
            <div class="activity-grid">
              <div v-for="(activity, i) in getActivitySlideItems(index)" :key="`${index}-${i}`" class="activity-item" @click="goToActivityDetail(activity.id)">
                <h3 class="activity-item-title">{{ activity.name }}</h3>
                <div class="activity-item-image">
                  <img :src="activity.posterUrl || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMTAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='" :alt="activity.name" />
                </div>
                <div class="activity-item-meta">
                  <span class="activity-item-status" :class="getActivityStatusClass(activity)">
                    {{ getActivityStatusText(activity) }}
                  </span>
                </div>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <!-- 热门推荐区域 -->
    <div class="recommendation-section">
      <h2 class="section-title">
        <el-icon><Star /></el-icon>
        热门推荐
      </h2>
      <div class="recommendation-carousel-wrapper">
        <div v-if="hotProducts.length === 0" class="no-product">
          <el-empty description="暂无热门商品" :image-size="80" />
        </div>
        <el-carousel v-else :interval="3000" height="280px" :show-arrow="true" v-model="currentHotSlide">
          <el-carousel-item v-for="(slide, index) in totalHotSlides" :key="index">
            <div class="recommendation-grid">
              <div 
                v-for="(product, i) in getHotSlideItems(index)" 
                :key="`${index}-${i}`" 
                class="recommendation-item"
                @click="goToProductDetail(product.id)"
              >
                <h3 class="recommendation-item-title">{{ product.name }}</h3>
                <div class="recommendation-item-image">
                  <img :src="getProductImage(product) || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMTAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='" :alt="product.name" />
                </div>
                <div class="recommendation-item-meta">
                  <span class="recommendation-item-price">¥{{ product.price }}</span>
                </div>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>
    </div>

    <!-- 筛选工具栏 -->
    <div class="filter-toolbar">
      <!-- 分类标签按钮组 -->
      <div class="category-buttons">
        <button 
          v-for="category in allCategories" 
          :key="category.id"
          class="category-btn"
          :class="{ active: activeTab === category.id.toString() }"
          @click="handleCategoryChange(category.id.toString())"
        >
          {{ category.name }}
        </button>
      </div>
      
      <!-- 下拉筛选器组 -->
      <div class="filter-selects">
        <div class="select-container">
          <el-select 
            v-model="sortBy" 
            placeholder="排序" 
            size="small"
            @change="handleSortChange"
          >
            <el-option label="默认" value="default"></el-option>
            <el-option label="价格升序" value="price_asc"></el-option>
            <el-option label="价格降序" value="price_desc"></el-option>
            <el-option label="最新发布" value="newest"></el-option>
          </el-select>
        </div>
      </div>
      
      <!-- 价格范围筛选器 -->
      <div class="price-filter">
        <div class="price-inputs">
          <el-input 
            v-model="priceRange.min" 
            placeholder="最低价" 
            size="small"
            style="width: 100px;"
          ></el-input>
          <span class="price-separator">-</span>
          <el-input 
            v-model="priceRange.max" 
            placeholder="最高价" 
            size="small"
            style="width: 100px;"
          ></el-input>
        </div>
        <el-button type="primary" size="small" @click="handlePriceFilter">应用</el-button>
      </div>
      
      <!-- 高级筛选展开/收起 -->
      <button class="advanced-filter-toggle" @click="toggleAdvancedFilter">
        {{ showAdvancedFilter ? '收起筛选' : '高级筛选' }}
        <el-icon v-if="showAdvancedFilter"><ArrowUp /></el-icon>
        <el-icon v-else><ArrowDown /></el-icon>
      </button>
      
      <!-- 筛选结果反馈 -->
      <div class="filter-results">
        <span class="result-count">共 {{ total }} 件商品</span>
        <button class="reset-btn" @click="resetFilters">重置筛选</button>
      </div>
    </div>
    
    <!-- 高级筛选面板 -->
    <div class="advanced-filter-panel" v-if="showAdvancedFilter">
      <!-- 高级筛选内容 -->
      <div class="advanced-filter-content">
        <!-- 商品状态筛选 -->
        <div class="filter-item">
          <label class="filter-label">商品状态</label>
          <div class="filter-options">
            <el-checkbox v-model="advancedFilters.status.available" @change="handleStatusChange">在售中</el-checkbox>
            <el-checkbox v-model="advancedFilters.status.reserved" @change="handleStatusChange">已预订</el-checkbox>
            <el-checkbox v-model="advancedFilters.status.sold" @change="handleStatusChange">已售出</el-checkbox>
          </div>
        </div>
        
        <!-- 发布时间筛选 -->
        <div class="filter-item">
          <label class="filter-label">发布时间</label>
          <div class="filter-options">
            <el-radio-group v-model="advancedFilters.publishTime">
              <el-radio-button value="all">全部</el-radio-button>
              <el-radio-button value="today">今天</el-radio-button>
              <el-radio-button value="week">本周</el-radio-button>
              <el-radio-button value="month">本月</el-radio-button>
            </el-radio-group>
          </div>
        </div>
        
        <!-- 价格区间预设 -->
        <div class="filter-item">
          <label class="filter-label">价格区间</label>
          <div class="filter-options">
            <el-radio-group v-model="advancedFilters.pricePreset" @change="handlePricePresetChange">
              <el-radio-button v-for="preset in pricePresets" :key="preset.value" :label="preset.value">
                {{ preset.label }}
              </el-radio-button>
            </el-radio-group>
          </div>
        </div>
        
        <!-- 新旧程度筛选 -->
        <div class="filter-item">
          <label class="filter-label">新旧程度</label>
          <div class="filter-options">
            <el-checkbox-group v-model="advancedFilters.condition" @change="handleConditionChange">
              <el-checkbox v-for="option in conditionOptions" :key="option.value" :label="option.value">
                {{ option.label }}
              </el-checkbox>
            </el-checkbox-group>
          </div>
        </div>
        
        <!-- 应用和重置按钮 -->
        <div class="advanced-filter-actions">
          <el-button type="primary" @click="applyAdvancedFilters">应用筛选</el-button>
          <el-button @click="resetAdvancedFilters">重置</el-button>
        </div>
      </div>
    </div>
    
    <!-- 产品列表 -->
    <div class="product-list">
      <el-skeleton :rows="6" animated v-if="loading"></el-skeleton>
      <div v-else-if="products.length === 0" class="empty">
        <el-empty description="暂无产品"></el-empty>
      </div>
      <div v-else class="product-grid">
        <el-card
          v-for="product in products"
          :key="product.id"
          class="product-card"
          shadow="hover"
          @click="goToProductDetail(product.id)"
        >
          <div class="card-body">
            <!-- 图片区域 -->
            <div class="product-image">
              <!-- 收藏按钮 -->
              <button class="favorite-btn" :class="{ favorited: product.isFavorite }" @click.stop="toggleFavorite(product)">
                <el-icon v-if="product.isFavorite"><StarFilled /></el-icon>
                <el-icon v-else><Star /></el-icon>
              </button>
              
              <!-- 状态标签 -->
              <div class="status-badge" v-if="product.status === 1">新品</div>
              
              <!-- 图片 -->
              <el-image
                :src="getProductImage(product)"
                fit="cover"
                lazy
                :fallback="''"
                :unoptimized="true"
                @error="(event) => {
                  // 图片加载失败，使用占位图
                  event.target.style.display='none'
                }"
              >
                <!-- 图片加载失败占位符 -->
                <template #error>
                  <div class="image-placeholder">
                    <el-icon><Box /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            
            <!-- 内容区域 -->
            <div class="product-info">
              <!-- 分类标签 -->
              <div class="category-tag">{{ product.categoryName }}</div>
              
              <!-- 产品标题 -->
              <div class="product-title">{{ product.name }}</div>
              
              <!-- 产品描述 -->
              <div class="description">{{ product.description }}</div>
              
              <!-- 价格区域 -->
              <div class="price-area">
                <span class="price">{{ product.price }}</span>
              </div>
              
              <!-- 卖家信息 -->
              <div class="seller-info">
                <div class="seller-avatar" @click.stop="goToUserProfile(product.userId)">
                  <img v-if="product.userAvatar" :src="product.userAvatar" alt="用户头像" class="avatar-image" />
                  <span v-else>{{ product.userName?.charAt(0) || 'U' }}</span>
                </div>
                <div class="seller-details">
                  <div class="seller-meta">
                    <span class="seller-name" @click.stop="goToUserProfile(product.userId)">
                      {{ product.userName || '未知卖家' }}
                    </span>
                    <span class="credit">信用良好</span>
                    <span class="publish-time">{{ formatDate(product.createdAt) }}</span>
                  </div>
                </div>
              </div>
              
              <!-- 快速操作按钮 -->
              <div class="quick-actions">
                <el-button size="small" type="primary" @click.stop="goToProductDetail(product.id)">
                  查看详情
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="!loading && total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled, Box, ArrowUp, ArrowDown, Plus, Search, Calendar } from '@element-plus/icons-vue'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'
import { useFavoriteStore } from '../stores/favorite'
import axios from 'axios'

const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()
const favoriteStore = useFavoriteStore()

// 数据
const searchKeyword = ref('')
const activeTab = ref('all')
const loading = ref(false)
const products = ref([])
const hotProducts = ref([]) // 热门商品
const recommendedActivities = ref([]) // 推荐活动
const categories = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('default')
const priceRange = ref({ min: '', max: '' })
const showAdvancedFilter = ref(false)
const currentHotSlide = ref(0) // 热门推荐轮播索引
const currentActivitySlide = ref(0) // 活动轮播索引
const advancedFilters = ref({
  status: {
    available: true,
    reserved: false,
    sold: false
  },
  publishTime: 'all',
  condition: [],
  pricePreset: 'all'
})

// 计算热门推荐轮播总页数（和活动一样）
const totalHotSlides = computed(() => {
  return hotProducts.value.length
})

// 计算活动轮播总页数
const totalActivitySlides = computed(() => {
  return recommendedActivities.value.length
})

// 获取指定热门推荐幻灯片的商品（每页3个，和活动一样）
const getHotSlideItems = (slideIndex) => {
  const products = hotProducts.value
  if (products.length === 0) return []
  
  const result = []
  for (let i = 0; i < 3; i++) {
    const index = (slideIndex + i) % products.length
    result.push(products[index])
  }
  
  return result
}

// 获取指定幻灯片的活动
const getActivitySlideItems = (slideIndex) => {
  const activities = recommendedActivities.value
  if (activities.length === 0) return []
  
  const result = []
  for (let i = 0; i < 3; i++) {
    const index = (slideIndex + i) % activities.length
    result.push(activities[index])
  }
  
  return result
}

// 价格区间预设选项
const pricePresets = [
  { label: '全部', value: 'all' },
  { label: '0-50元', value: '0-50' },
  { label: '50-100元', value: '50-100' },
  { label: '100-200元', value: '100-200' },
  { label: '200-500元', value: '200-500' },
  { label: '500元以上', value: '500+' }
]

// 新旧程度选项
const conditionOptions = [
  { label: '全新', value: 'new' },
  { label: '九成新', value: 'like_new' },
  { label: '八成新', value: 'good' },
  { label: '七成新', value: 'fair' },
  { label: '七成新以下', value: 'poor' }
]

// 包含"全部"类别的完整分类列表
const allCategories = computed(() => {
  // 只显示一级分类（parentId为null或0）
  const level1Categories = categories.value.filter(category => !category.parentId || category.parentId === 0)
  return [{ id: 'all', name: '全部' }, ...level1Categories]
})

// 处理产品图片的方法
const getProductImage = (product) => {
  if (!product) return ''
  
  let productImage = ''
  
  // 优先使用images字段（JSON格式存储的多张图片）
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
  
  // 如果images字段为空，使用image字段
  if (!productImage && product.image) {
    if (typeof product.image === 'string') {
      // 如果是字符串，检查是否包含多个图片地址（以逗号分隔）
      if (product.image.includes(',')) {
        // 多个图片，取第一张
        productImage = product.image.split(',')[0].trim()
      } else {
        // 单个图片
        productImage = product.image
      }
    } else if (Array.isArray(product.image) && product.image.length > 0) {
      // 如果是数组，取第一张
      productImage = product.image[0]
    }
  }
  
  // 处理图片URL，替换域名并确保格式正确
  if (productImage) {
    // 如果是完整URL（http或https开头），直接使用
    if (!productImage.startsWith('http://') && !productImage.startsWith('https://')) {
      // 替换旧域名到新域名
      productImage = productImage.replace('http://localhost:8880', 'http://localhost:8083')
      
      // 检查是否已经有/api前缀
      if (!productImage.startsWith('/')) {
        productImage = '/' + productImage
      }
    }
  }
  
  return productImage
}

// 方法
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/search',
      query: { keyword: searchKeyword.value.trim() }
    })
  }
}

// 收藏功能
const toggleFavorite = async (product) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const success = await favoriteStore.toggleFavorite(product.id)
    if (success) {
      product.isFavorite = favoriteStore.isFavorited(product.id)
      ElMessage.success(product.isFavorite ? '已收藏' : '已取消收藏')
    }
  } catch (error) {
    ElMessage.error('操作失败，请重试')
  }
}

const handleCategoryChange = (tabName) => {
  activeTab.value = tabName
  currentPage.value = 1
  loadProducts()
}

// 排序方式改变
const handleSortChange = () => {
  currentPage.value = 1
  loadProducts()
}

// 处理价格预设选择
const handlePricePresetChange = (value) => {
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

// 价格范围筛选
const handlePriceFilter = () => {
  currentPage.value = 1
  loadProducts()
}

// 重置筛选
const resetFilters = () => {
  activeTab.value = 'all'
  sortBy.value = 'default'
  priceRange.value = { min: '', max: '' }
  advancedFilters.value = {
    status: {
      available: true,
      sold: false
    },
    publishTime: 'all',
    condition: [],
    pricePreset: 'all'
  }
  currentPage.value = 1
  loadProducts()
}

// 处理新旧程度筛选变化
const handleConditionChange = () => {
  applyAdvancedFilters()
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

// 处理状态变化
const handleStatusChange = () => {
  applyAdvancedFilters()
}

// 重置高级筛选
const resetAdvancedFilters = () => {
  advancedFilters.value = {
    status: {
      available: true,
      reserved: false,
      sold: false
    },
    publishTime: 'all',
    condition: [],
    pricePreset: 'all'
  }
}

const loadProducts = async () => {
  loading.value = true

  try {
    let result
    const minPrice = priceRange.value.min
    const maxPrice = priceRange.value.max

    const statusList = []
    if (advancedFilters.value.status.available) {
      statusList.push(1) // 在售中
    }
    if (advancedFilters.value.status.reserved) {
      statusList.push(2) // 已预订
    }
    if (advancedFilters.value.status.sold) {
      statusList.push(4) // 已售出
    }

    if (activeTab.value === 'all') {
      result = await productStore.getProducts(currentPage.value, pageSize.value, minPrice, maxPrice, sortBy.value, statusList)
    } else {
      result = await productStore.getProductsByCategory(activeTab.value, currentPage.value, pageSize.value, minPrice, maxPrice, sortBy.value, statusList)
    }

    if (result) {
      products.value = result.list || []
      total.value = result.total || 0
    }
  } catch (error) {
    console.error('加载产品失败:', error)
    ElMessage.error('获取产品列表失败')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadProducts()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadProducts()
}

const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const goToUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

// 活动相关方法
const goToActivityDetail = (activityId) => {
  router.push(`/activity/${activityId}`)
}

const loadRecommendedActivities = async () => {
  try {
    const response = await axios.get('/activities/popular/list?limit=5')
    
    if (Array.isArray(response)) {
      recommendedActivities.value = response
    } else if (response && Array.isArray(response.data)) {
      recommendedActivities.value = response.data
    } else if (response && response.list) {
      recommendedActivities.value = response.list
    } else {
      recommendedActivities.value = []
    }
  } catch (error) {
    console.error('加载推荐活动失败:', error)
    recommendedActivities.value = []
  }
}

const formatActivityTime = (startTime, endTime) => {
  if (!startTime) return ''
  
  const start = new Date(startTime)
  const end = endTime ? new Date(endTime) : null
  
  if (end && start.toDateString() === end.toDateString()) {
    return `${start.toLocaleDateString()} ${start.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })} - ${end.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else if (end) {
    return `${start.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })} - ${end.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })}`
  } else {
    return start.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
  }
}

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
    const result = await axios.get('/recommend/hot?limit=12')
    // 由于axios拦截器已经处理了响应，直接使用result
    if (Array.isArray(result)) {
      hotProducts.value = result
    } else if (result && Array.isArray(result.data)) {
      hotProducts.value = result.data
    } else if (result && result.list) {
      hotProducts.value = result.list
    } else {
      hotProducts.value = []
    }
  } catch (error) {
    console.error('加载热门商品失败:', error)
    hotProducts.value = []
  }
}

// 生命周期
onMounted(async () => {
  // 加载分类
  try {
    const categoryList = await productStore.getCategories()
    if (Array.isArray(categoryList)) {
      categories.value = categoryList
    } else {
      categories.value = []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    ElMessage.error('获取分类列表失败')
    categories.value = []
  }
  
  // 加载产品
  try {
    await loadProducts()
  } catch (error) {
    console.error('加载产品失败:', error)
    ElMessage.error('获取产品列表失败')
  }
  
  // 加载热门商品
  await loadHotProducts()
  
  // 加载推荐活动
  await loadRecommendedActivities()
  
  // 初始化收藏状态
  if (userStore.isLoggedIn) {
    await favoriteStore.initFavorites()
    // 更新产品的收藏状态
    products.value.forEach(product => {
      product.isFavorite = favoriteStore.isFavorited(product.id)
    })
  }
})
</script>

<style scoped>
/* 动画定义 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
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
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  background-color: transparent;
}

/* 英雄区域样式 */
.hero-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-primary-gradient);
  background-size: 100% 100%;
  border-radius: var(--border-radius-2xl);
  padding: var(--spacing-3xl) var(--spacing-2xl);
  margin-bottom: var(--spacing-3xl);
  margin-top: var(--spacing-xl);
  box-shadow: var(--shadow-2xl);
  overflow: hidden;
  animation: fadeInUp 0.8s ease-out forwards;
}

.hero-content {
  max-width: 600px;
  animation: slideInLeft 0.6s ease-out forwards;
  animation-delay: 0.2s;
  opacity: 0;
}

.hero-title {
  font-size: 48px;
  font-weight: 800;
  color: var(--color-text-inverse);
  margin-bottom: var(--spacing-lg);
  line-height: 1.1;
  letter-spacing: -1px;
  background: linear-gradient(135deg, white 0%, rgba(255, 255, 255, 0.9) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.hero-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: var(--spacing-2xl);
  line-height: 1.6;
  letter-spacing: 0.1px;
}

.hero-cta {
  display: flex;
  gap: var(--spacing-lg);
  flex-wrap: wrap;
}

.hero-cta .btn {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  padding: var(--spacing-md) var(--spacing-2xl);
  border-radius: var(--border-radius-xl);
  font-size: 16px;
  font-weight: 700;
  text-decoration: none;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-lg);
  cursor: pointer;
}

.hero-cta .btn-primary {
  background: rgba(255, 255, 255, 0.95);
  color: var(--color-primary);
  border: 2px solid rgba(255, 255, 255, 0.95);
}

.hero-cta .btn-primary:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
}

.hero-cta .btn-secondary {
  background: transparent;
  color: rgba(255, 255, 255, 0.95);
  border: 2px solid rgba(255, 255, 255, 0.95);
}

.hero-cta .btn-secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
}

.hero-image {
  flex: 1;
  display: flex;
  justify-content: flex-end;
  animation: slideInRight 0.6s ease-out forwards;
  animation-delay: 0.4s;
  opacity: 0;
}

.hero-illustration {
  font-size: 120px;
  color: rgba(255, 255, 255, 0.9);
  opacity: 0.3;
}

/* 动画定义 */
@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 响应式设计 */
@media (max-width: 992px) {
  .hero-section {
    flex-direction: column;
    text-align: center;
    padding: var(--spacing-2xl) var(--spacing-xl);
  }
  
  .hero-content {
    max-width: 100%;
    margin-bottom: var(--spacing-2xl);
  }
  
  .hero-title {
    font-size: 36px;
  }
  
  .hero-cta {
    justify-content: center;
  }
  
  .hero-illustration {
    font-size: 80px;
  }
}

@media (max-width: 768px) {
  .hero-title {
    font-size: 28px;
  }
  
  .hero-subtitle {
    font-size: 16px;
  }
  
  .hero-cta {
    flex-direction: column;
    align-items: center;
  }
  
  .hero-cta .btn {
    width: 100%;
    justify-content: center;
  }
  
  .hero-illustration {
    font-size: 60px;
  }
}

.search-bar {
  margin-bottom: 30px;
  display: flex;
  justify-content: center;
  padding: 0 20px;
}

.search-bar .el-input {
  width: 100%;
  max-width: 500px;
}

/* 筛选工具栏样式 */
.filter-toolbar {
  margin-bottom: var(--spacing-2xl);
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  border: 1px solid var(--color-dark-600);
  box-shadow: var(--shadow-xl);
  padding: var(--spacing-lg) var(--spacing-xl);
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
  align-items: center;
  backdrop-filter: blur(15px);
  animation: slideDown 0.5s ease-out forwards;
  opacity: 0;
  position: relative;
}

.filter-toolbar::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--color-primary-gradient);
  border-radius: var(--border-radius-xl) var(--border-radius-xl) 0 0;
}

/* 下滑进入动画 */
@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 分类标签按钮组 */
.category-buttons {
  display: flex;
  gap: var(--spacing-xs);
  flex-wrap: wrap;
}

/* 单个分类按钮 */
.category-btn {
  padding: var(--spacing-sm) var(--spacing-lg);
  border-radius: 30px;
  border: 2px solid var(--color-dark-700);
  background: var(--color-background);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  cursor: pointer;
  transition: all var(--transition-normal);
}

.category-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
  transform: translateY(-2px);
  box-shadow: 0 4px 6px -1px var(--color-primary-transparent);
}

.category-btn.active {
  border-color: var(--color-primary);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px var(--color-primary-transparent);
}

/* 下拉筛选器组 */
.filter-selects {
  display: flex;
  gap: 12px;
}

/* 单个筛选器容器 */
.select-container {
  position: relative;
  min-width: 150px;
}

/* 价格范围筛选器 */
.price-filter {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  background: var(--color-dark-800);
  padding: var(--spacing-md);
  border-radius: var(--border-radius-md);
}

/* 输入框组 */
.price-inputs {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

/* 连接符 */
.price-separator {
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
}

/* 筛选结果反馈 */
.filter-results {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  flex-shrink: 0;
}

/* 结果统计 */
.result-count {
  color: var(--color-text-secondary);
  font-size: 14px;
}

/* 重置按钮 */
.reset-btn {
  padding: var(--spacing-sm) var(--spacing-lg);
  border: 1px solid #ffd9b3;
  background: rgba(255, 255, 255, 0.9);
  color: var(--color-primary);
  border-radius: var(--border-radius-md);
  font-size: 14px;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.reset-btn:hover {
  border-color: var(--color-primary);
  color: var(--color-text-inverse);
  background: var(--color-primary-gradient);
}

/* 高级筛选展开/收起按钮 */
.advanced-filter-toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  color: var(--color-primary);
  font-size: 14px;
  cursor: pointer;
  padding: var(--spacing-xs);
  border-radius: var(--border-radius-sm);
  transition: all var(--transition-normal);
}

.advanced-filter-toggle:hover {
  background: var(--color-primary-transparent);
}

/* 高级筛选面板 */
.advanced-filter-panel {
  background: rgba(255, 255, 255, 0.85);
  border-radius: var(--border-radius-lg);
  margin-bottom: var(--spacing-xl);
  overflow: hidden;
  border: 1px solid var(--color-dark-700);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(10px);
  animation: expand 0.3s ease-out;
}

/* 展开动画 */
@keyframes expand {
  from {
    opacity: 0;
    max-height: 0;
    padding: 0;
  }
  to {
    opacity: 1;
    max-height: 500px;
    padding: 0;
  }
}

.advanced-filter-content {
  padding: var(--spacing-lg);
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-md);
  display: grid;
}

/* 筛选项 */
.filter-item {
  margin-bottom: var(--spacing-lg);
}

.filter-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-sm);
}

.filter-options {
  display: flex;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

/* 复选框和单选框样式 */
:deep(.el-checkbox),
:deep(.el-radio-button) {
  margin-right: var(--spacing-md);
}

/* 高级筛选操作按钮 */
.advanced-filter-actions {
  grid-column: 1 / -1;
  display: flex;
  gap: var(--spacing-md);
  justify-content: flex-end;
  margin-top: var(--spacing-lg);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-dark-700);
}

/* 状态标签样式 */
.status-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 11px;
  font-weight: bold;
  padding: 4px 12px;
  border-radius: 0 0 0 12px;
  z-index: 10;
}

/* 移动端响应式 */
@media (max-width: 768px) {
  .filter-toolbar {
    padding: 16px;
    overflow-x: auto;
  }
  
  .category-buttons {
    overflow-x: auto;
    white-space: nowrap;
    padding-bottom: 8px;
  }
  
  .filter-selects {
    flex-direction: column;
    width: 100%;
  }
  
  .select-container {
    width: 100%;
  }
  
  .price-filter {
    flex-direction: column;
    align-items: stretch;
    width: 100%;
  }
  
  .price-inputs {
    justify-content: space-between;
  }
  
  .price-inputs .el-input {
    flex: 1;
  }
  
  .filter-results {
    margin-left: 0;
    width: 100%;
    justify-content: center;
  }
  
  .advanced-filter-content {
    grid-template-columns: 1fr;
    padding: 16px;
  }
  
  .filter-options {
    flex-direction: column;
    gap: 8px;
  }
  
  .advanced-filter-actions {
    flex-direction: column;
  }
}

.product-list {
  margin-bottom: 20px;
}

/* 骨架屏样式 */
:deep(.el-skeleton__item) {
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 0.8s infinite;
}

/* 产品网格布局 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--spacing-xl);
  padding: 0 var(--spacing-lg);
}

/* 桌面端 */
@media (min-width: 1201px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

/* 平板端 */
@media (min-width: 768px) and (max-width: 1200px) {
  .product-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: var(--spacing-lg);
  }
}

/* 手机端 */
@media (max-width: 767px) {
  .product-grid {
    grid-template-columns: 1fr;
    gap: var(--spacing-lg);
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  
  .product-card {
    max-width: 400px;
    width: 100%;
  }
}

/* 产品卡片样式 */
.product-card {
  cursor: pointer;
  transition: all var(--transition-normal);
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid var(--color-dark-600);
  box-shadow: var(--shadow-md);
  min-height: 480px;
  display: flex;
  flex-direction: column;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
  backdrop-filter: blur(15px);
  position: relative;
}

.card-body {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-card:nth-child(1) { animation-delay: 0.1s; }
.product-card:nth-child(2) { animation-delay: 0.2s; }
.product-card:nth-child(3) { animation-delay: 0.3s; }
.product-card:nth-child(4) { animation-delay: 0.4s; }
.product-card:nth-child(5) { animation-delay: 0.5s; }
.product-card:nth-child(6) { animation-delay: 0.6s; }
.product-card:nth-child(7) { animation-delay: 0.7s; }
.product-card:nth-child(8) { animation-delay: 0.8s; }
.product-card:nth-child(9) { animation-delay: 0.9s; }
.product-card:nth-child(10) { animation-delay: 1.0s; }

.product-card:hover {
  transform: translateY(-10px) scale(1.03);
  box-shadow: var(--shadow-2xl);
  border-color: var(--color-primary-transparent);
}

.product-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--color-primary-gradient);
  transform: scaleX(0);
  transition: transform var(--transition-normal);
}

.product-card:hover::before {
  transform: scaleX(1);
}

.card-header {
  display: none;
}

.card-body {
  padding: 0;
  position: relative;
  overflow: hidden;
}

/* 图片区域样式 */
.product-image {
  height: 260px;
  overflow: hidden;
  position: relative;
  margin-bottom: 0;
  border-radius: var(--border-radius-xl) var(--border-radius-xl) 0 0;
  background: var(--color-dark-900);
  transition: all var(--transition-normal);
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow), filter var(--transition-normal);
  filter: brightness(0.98) saturate(0.95);
}

.product-card:hover .product-image img {
  transform: scale(1.12);
  filter: brightness(1.05) saturate(1.05);
}

.product-card:hover .product-image {
  border-bottom-left-radius: var(--border-radius-md);
  border-bottom-right-radius: var(--border-radius-md);
}

/* 快速操作按钮样式 */
.quick-actions {
  display: flex;
  gap: var(--spacing-xs);
  opacity: 0;
  transform: translateY(10px);
  transition: all var(--transition-normal);
  animation: fadeInUp 0.5s ease-out;
  animation-delay: 0.2s;
  animation-fill-mode: backwards;
}

/* 淡入上移动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 收藏按钮样式 */
.favorite-btn {
  position: absolute;
  top: var(--spacing-md);
  left: var(--spacing-md);
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-normal);
  z-index: 10;
  box-shadow: var(--shadow-sm);
  border: 2px solid transparent;
}

.favorite-btn:hover {
  transform: scale(1.15);
  background: rgba(255, 255, 255, 0.98);
  box-shadow: var(--shadow-md);
}

.favorite-btn:active {
  transform: scale(0.95);
  animation: pulse 0.3s ease-out;
}

.favorite-btn .el-icon {
  font-size: 20px;
  color: var(--color-text-secondary);
  transition: color var(--transition-normal), transform var(--transition-normal);
}

.favorite-btn:hover .el-icon {
  transform: scale(1.2) rotate(5deg);
}

.favorite-btn.favorited {
  background: var(--color-error-transparent);
  border-color: var(--color-error);
}

.favorite-btn.favorited .el-icon {
  color: var(--color-error);
  animation: heartBeat 0.5s ease-in-out;
  transform: scale(1.3);
}

/* 心跳动画 */
@keyframes heartBeat {
  0% { transform: scale(1); }
  14% { transform: scale(1.3); }
  28% { transform: scale(1); }
  42% { transform: scale(1.3); }
  70% { transform: scale(1); }
}

/* 脉冲动画 */
@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(255, 122, 0, 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(255, 122, 0, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(255, 122, 0, 0);
  }
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-3px); }
  75% { transform: translateX(3px); }
}

/* 状态标签样式 */
.status-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: var(--color-success-gradient);
  color: white;
  font-size: 11px;
  font-weight: 700;
  padding: 6px 14px;
  border-radius: 0 0 0 16px;
  z-index: 10;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 8px rgba(79, 70, 229, 0.3);
  transform: translateY(-4px);
  opacity: 0;
  animation: slideDown 0.4s ease-out forwards;
  animation-delay: 0.3s;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 图片占位符样式 */
.image-placeholder {
  width: 100%;
  height: 100%;
  background: var(--color-dark-700);
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-placeholder .el-icon {
  font-size: 40px;
  color: var(--color-text-secondary);
}

/* 内容区域样式 */
.product-info {
  padding: var(--spacing-lg);
}

/* 分类标签样式 */
.category-tag {
  display: inline-block;
  background: var(--color-primary-transparent);
  color: var(--color-primary);
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 12px;
  margin-bottom: var(--spacing-sm);
  font-weight: 500;
}

/* 产品标题样式 */
.product-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.4;
  margin-bottom: var(--spacing-sm);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  letter-spacing: -0.2px;
  transition: color var(--transition-normal);
  height: 48px;
}

.product-card:hover .product-title {
  color: var(--color-primary);
}

/* 描述样式 */
.description {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-lg);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 54px;
  letter-spacing: 0.1px;
}

/* 价格区域样式 */
.price-area {
  margin-bottom: var(--spacing-lg);
  display: flex;
  align-items: baseline;
  gap: var(--spacing-xs);
  height: 36px;
  align-items: center;
}

.price {
  color: var(--color-primary);
  font-size: 24px;
  font-weight: 800;
  letter-spacing: -0.5px;
  transition: color var(--transition-normal);
}

.product-card:hover .price {
  color: var(--color-primary-dark);
  transform: translateX(2px);
}

.price::before {
  content: '¥';
  font-size: 16px;
  margin-right: 2px;
}

/* 价格装饰元素 */
.price-area::after {
  content: '';
  display: block;
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, var(--color-dark-700), transparent);
  margin-top: var(--spacing-sm);
  opacity: 0.6;
}

/* 卖家信息样式 */
.seller-info {
  display: flex;
  align-items: center;
  margin-bottom: var(--spacing-lg);
  height: 36px;
}

.seller-avatar {
  width: 36px !important;
  height: 36px !important;
  border-radius: 50%;
  background: var(--color-primary-gradient);
  color: white;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: var(--spacing-md);
  flex-shrink: 0;
  overflow: hidden;
}

.seller-avatar .avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.seller-details {
  flex: 1;
  min-width: 0;
}

.seller-meta {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 12px;
  color: var(--color-text-secondary);
  width: 100%;
}

.seller-name {
  font-size: 12px;
  color: var(--color-text-primary);
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
  min-width: 0;
}

/* 信用等级标签 */
.credit {
  background: var(--color-primary-transparent);
  color: var(--color-primary);
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
  white-space: nowrap;
  font-size: 11px;
}

.publish-time {
  display: flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
  font-size: 11px;
}

.publish-time::before {
  content: '';
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--color-primary);
}

/* 快速操作按钮样式 */
.quick-actions {
  display: flex;
  gap: var(--spacing-xs);
  opacity: 0;
  transform: translateY(10px);
  transition: all var(--transition-normal);
}

.product-card:hover .quick-actions {
  opacity: 1;
  transform: translateY(0);
}

.quick-actions .el-button {
  flex: 1;
  font-size: 12px;
  border-radius: var(--border-radius-sm);
  padding: var(--spacing-sm) var(--spacing-md);
}

/* 响应式调整 */
@media (max-width: 767px) {
  .product-info {
    padding: 16px;
  }
  
  .product-title {
    font-size: 14px;
  }
  
  .price {
    font-size: 20px;
  }
}

@media (min-width: 768px) and (max-width: 1200px) {
  .product-title {
    font-size: 14px;
  }
  
  .price {
    font-size: 20px;
  }
}

@media (min-width: 1400px) {
  .product-grid {
    grid-template-columns: repeat(5, 1fr);
  }
  
  .product-card {
    max-width: 280px;
  }
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 48px;
  margin-bottom: 32px;
}

/* 分页主容器 */
:deep(.el-pagination) {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #FFFFFF;
  padding: 8px;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  border: 1px solid #F3F4F6;
}

/* 页码按钮设计 */
:deep(.el-pagination__btn) {
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  user-select: none;
  background: #FFFFFF;
  color: #6B7280;
  border: 1px solid #E5E7EB;
}

:deep(.el-pagination__btn:hover:not(.is-disabled)) {
  background: #F9FAFB;
  color: #ff7a00;
  border-color: #ff7a00;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(255, 122, 0, 0.1);
}

/* 当前页按钮 */
:deep(.el-pagination__item.is-current) {
  background: linear-gradient(135deg, #ff7a00 0%, #e66a00 100%);
  color: #FFFFFF;
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 6px -1px rgba(255, 122, 0, 0.2), 0 2px 4px -1px rgba(255, 122, 0, 0.1);
}

:deep(.el-pagination__item.is-current:hover) {
  background: linear-gradient(135deg, #e66a00 0%, #cc5f00 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 8px -1px rgba(255, 122, 0, 0.3), 0 4px 6px -1px rgba(255, 122, 0, 0.2);
}

/* 禁用按钮 */
:deep(.el-pagination__btn.is-disabled) {
  background: #F9FAFB;
  color: #D1D5DB;
  border-color: #E5E7EB;
  cursor: not-allowed;
}

:deep(.el-pagination__btn.is-disabled:hover) {
  background: #F9FAFB;
  color: #D1D5DB;
  border-color: #E5E7EB;
  transform: none;
  box-shadow: none;
}

/* 导航按钮设计 */
:deep(.el-pagination__prev),
:deep(.el-pagination__next) {
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 8px;
  background: #FFFFFF;
  border: 1px solid #E5E7EB;
  color: #6B7280;
  cursor: pointer;
  transition: all 0.2s ease;
}

:deep(.el-pagination__prev:hover:not(.is-disabled)),
:deep(.el-pagination__next:hover:not(.is-disabled)) {
  background: #F9FAFB;
  border-color: #ff7a00;
  color: #ff7a00;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(255, 122, 0, 0.1);
}

:deep(.el-pagination__prev:active:not(.is-disabled)),
:deep(.el-pagination__next:active:not(.is-disabled)) {
  transform: translateY(0);
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.06);
}

/* 图标样式 */
:deep(.el-icon) {
  font-size: 16px;
  transition: transform 0.2s ease;
}

:deep(.el-pagination__prev:hover:not(.is-disabled) .el-icon),
:deep(.el-pagination__next:hover:not(.is-disabled) .el-icon) {
  transform: scale(1.1);
}

/* 省略号设计 */
:deep(.el-pagination__ellipsis) {
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #9CA3AF;
  font-size: 16px;
  font-weight: 600;
}

/* 跳转输入框 */
:deep(.el-pagination__jump) {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 16px;
  color: #6B7280;
  font-size: 14px;
}

:deep(.el-pagination__jump .el-input__wrapper) {
  width: 60px;
  padding: 8px 12px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  background: #FFFFFF;
  color: #1F2937;
  font-size: 14px;
  text-align: center;
  transition: all 0.2s ease;
}

:deep(.el-pagination__jump .el-input__wrapper.is-focus) {
  border-color: #ff7a00;
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1);
}

/* 页面大小选择器 */
:deep(.el-pagination__sizes) {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: 16px;
  color: #6B7280;
  font-size: 14px;
}

:deep(.el-pagination__sizes .el-input__wrapper) {
  padding: 8px 32px 8px 12px;
  border: 1px solid #E5E7EB;
  border-radius: 6px;
  background: #FFFFFF;
  color: #1F2937;
  font-size: 14px;
  cursor: pointer;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='16' height='16' fill='currentColor' viewBox='0 0 16 16'%3E%3Cpath d='M8 12a1 1 0 0 0 .646-.236l3-3a1 1 0 1 0-1.292-1.464L8 9.828 5.646 7.536a1 1 0 0 0-1.292 1.464l3 3A1 1 0 0 0 8 12z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
  transition: all 0.2s ease;
}

:deep(.el-pagination__sizes .el-input__wrapper.is-focus) {
  border-color: #ff7a00;
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1);
}

/* 统计信息 */
:deep(.el-pagination__total) {
  margin-left: auto;
  color: #6B7280;
  font-size: 14px;
}

:deep(.el-pagination__total .current-page) {
  font-weight: 600;
  color: #ff7a00;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .pagination {
    margin-top: 32px;
    margin-bottom: 24px;
    flex-direction: column;
    gap: 12px;
  }
  
  :deep(.el-pagination) {
    padding: 6px;
    border-radius: 10px;
    gap: 4px;
  }
  
  :deep(.el-pagination__btn),
  :deep(.el-pagination__prev),
  :deep(.el-pagination__next),
  :deep(.el-pagination__ellipsis) {
    width: 36px;
    height: 36px;
    font-size: 13px;
  }
  
  :deep(.el-icon) {
    font-size: 14px;
  }
  
  :deep(.el-pagination__jump) {
    margin-left: 0;
    margin-top: 12px;
    width: 100%;
    justify-content: center;
  }
  
  :deep(.el-pagination__sizes) {
    margin-left: 0;
    margin-top: 12px;
  }
  
  :deep(.el-pagination__total) {
    margin-left: 0;
    width: 100%;
    text-align: center;
    margin-top: 12px;
  }
}

/* 加载状态 */
:deep(.el-pagination.loading) {
  opacity: 0.7;
  pointer-events: none;
}

:deep(.el-pagination.loading::after) {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 20px;
  height: 20px;
  margin: -10px 0 0 -10px;
  border: 2px solid #ff7a00;
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 空状态样式 */
.empty {
  text-align: center;
  padding: 80px 20px;
}

.empty .el-empty {
  --el-empty-image-size: 60px;
}

.empty .el-empty__description {
  color: #6B7280;
}

/* 活动推荐区域样式 */
.activity-recommendation-section {
  margin-bottom: var(--spacing-3xl);
  animation: fadeInUp 0.8s ease-out forwards;
}

.section-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-2xl);
  text-align: center;
  justify-content: center;
}

.section-title .el-icon {
  color: var(--color-primary);
  font-size: 20px;
}

.activity-carousel-wrapper {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-xl);
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
}

.no-activity {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
}

.activity-grid {
  display: flex;
  justify-content: space-around;
  align-items: center;
  width: 100%;
  padding: 0;
}

.activity-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 32%;
  cursor: pointer;
  padding: var(--spacing-sm);
  border-radius: var(--border-radius-lg);
  transition: all var(--transition-normal);
  text-align: center;
  min-height: 220px;
  box-sizing: border-box;
}

.activity-item:hover {
  background: var(--color-dark-800);
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.activity-item-image {
  width: 100%;
  max-width: 120px;
  height: 100px;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  background: var(--color-dark-700);
  margin: var(--spacing-xs) 0;
  position: relative;
}

.activity-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.activity-item:hover .activity-item-image img {
  transform: scale(1.1);
}

.activity-item-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.activity-item-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-xs);
}

.activity-item-status {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
}

.activity-item-status.status-ongoing {
  background: var(--color-success-transparent);
  color: var(--color-success);
}

.activity-item-status.status-upcoming {
  background: var(--color-warning-transparent);
  color: var(--color-warning);
}

.activity-item-status.status-ended {
  background: var(--color-error-transparent);
  color: var(--color-error);
}

/* 热门推荐区域样式 - 和校园活动完全一样 */
.recommendation-section {
  margin-bottom: var(--spacing-3xl);
  animation: fadeInUp 0.8s ease-out forwards;
}

.recommendation-carousel-wrapper {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  padding: var(--spacing-xl);
  box-shadow: var(--shadow-xl);
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
}

.no-product {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 200px;
}

.recommendation-grid {
  display: flex;
  justify-content: space-around;
  align-items: center;
  width: 100%;
  padding: 0;
}

.recommendation-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 32%;
  cursor: pointer;
  padding: var(--spacing-sm);
  border-radius: var(--border-radius-lg);
  transition: all var(--transition-normal);
  text-align: center;
  min-height: 220px;
  box-sizing: border-box;
}

.recommendation-item:hover {
  background: var(--color-dark-800);
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.recommendation-item-image {
  width: 100%;
  max-width: 120px;
  height: 100px;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  background: var(--color-dark-700);
  margin: var(--spacing-xs) 0;
  position: relative;
}

.recommendation-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-normal);
}

.recommendation-item:hover .recommendation-item-image img {
  transform: scale(1.1);
}

.recommendation-item-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.recommendation-item-meta {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-xs);
}

.recommendation-item-price {
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 12px;
  font-weight: 600;
  background: var(--color-primary-transparent);
  color: var(--color-primary);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .recommendation-section {
    margin-bottom: var(--spacing-2xl);
  }
  
  .recommendation-carousel-wrapper {
    padding: var(--spacing-lg);
  }
  
  .recommendation-item {
    flex-direction: column;
    text-align: center;
    gap: var(--spacing-md);
  }
  
  .recommendation-item-image {
    width: 100%;
    max-width: 150px;
    margin: 0 auto;
  }
  
  .recommendation-item-title {
    font-size: 14px;
  }
}
</style>