<template>
  <view class="search-page">
    <!-- 顶部搜索输入框 -->
    <view class="search-input-container">
      <view class="search-box">
        <picker :range="categoryOptions" range-key="label" @change="handleCategoryChange">
          <view class="category-select">
            <text>{{ selectedCategoryName }}</text>
            <text class="arrow">▼</text>
          </view>
        </picker>
        <view class="search-input-wrapper">
          <text class="search-icon">🔍</text>
          <input
            ref="searchInput"
            v-model="keyword"
            type="text"
            placeholder="搜索闲置物品"
            class="search-input"
            confirm-type="search"
            @focus="onSearchFocus"
            @blur="onSearchBlur"
            @confirm="handleSearch"
            @input="onInput"
          />
          <text class="search-btn" @click="handleSearch">搜索</text>
          
          <!-- 搜索建议 -->
          <view 
            v-if="isSuggestionsVisible && (searchSuggestions.length > 0 || suggestionLoading)" 
            class="search-suggestions"
          >
            <view v-if="suggestionLoading" class="suggestion-loading">
              <view class="skeleton-line" v-for="i in 3" :key="i"></view>
            </view>
            <view 
              v-for="(item, index) in searchSuggestions" 
              :key="index"
              class="suggestion-item"
              @click="searchByKeyword(item.keyword)"
            >
              <text class="suggestion-icon">🔍</text>
              <text class="suggestion-keyword">{{ item.keyword }}</text>
              <text class="suggestion-count">{{ item.count }} 件商品</text>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <view class="search-header">
      <!-- 搜索历史 -->
      <view class="search-history" v-if="!keyword">
        <view class="search-history-header">
          <view class="search-history-title">
            <text class="history-icon">🕐</text>
            <text>最近搜索</text>
          </view>
          <text class="clear-btn" @click="clearSearchHistory" v-if="searchHistory.length > 0">
            清空全部
          </text>
        </view>
        <view class="search-history-tags" v-if="searchHistory.length > 0">
          <view v-for="(item, index) in searchHistory.slice(0, 10)" :key="index" class="history-item">
            <view class="history-item-content" @click="searchFromHistory(item)">
              <text class="item-icon">🔍</text>
              <text class="history-keyword">{{ item.keyword }}</text>
              <text class="history-time">{{ formatDate(item.createdAt) }}</text>
            </view>
            <text class="delete-btn" @click.stop="deleteSingleHistory(index)">
              ✕
            </text>
          </view>
        </view>
        <view v-else class="no-history">
          <view class="empty-history">
            <text class="empty-icon">🕐</text>
            <text class="empty-text">暂无搜索历史</text>
            <text class="empty-subtext">开始搜索您感兴趣的商品吧</text>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 热门搜索 -->
    <view class="hot-search-section" v-if="hotKeywords.length > 0 && !keyword">
      <view class="hot-search">
        <view class="hot-search-header">
          <view class="hot-search-title">
            <text class="hot-icon">🔥</text>
            <text>大家都在搜</text>
          </view>
        </view>
        <view class="hot-search-tags">
          <view v-for="(item, index) in hotKeywords" :key="index" class="hot-item">
            <view class="hot-tag-container" @click="searchByKeyword(item.keyword)">
              <view class="hot-rank" :class="{ 'top-3': index < 3 }">
                {{ index + 1 }}
              </view>
              <view class="hot-tag-content">
                <text class="hot-keyword">{{ item.keyword }}</text>
                <text class="hot-count">{{ item.count || Math.floor(Math.random() * 1000) + 100 }}人搜索</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <!-- 搜索结果 -->
    <view class="search-results" v-if="hasSearched">
      <!-- 筛选工具栏 -->
      <view class="filter-toolbar">
        <!-- 结果统计 -->
        <view class="filter-results">
          <text class="result-count">共 {{ total }} 件商品</text>
          <view class="view-switcher">
            <button 
              :class="[viewMode === 'grid' ? 'view-btn active' : 'view-btn']"
              @click="handleViewChange('grid')"
            >
              ☒
            </button>
            <button 
              :class="[viewMode === 'list' ? 'view-btn active' : 'view-btn']"
              @click="handleViewChange('list')"
            >
              ☰
            </button>
          </view>
          <button class="reset-btn" @click="resetFilters">重置筛选</button>
        </view>
        
        <!-- 下拉筛选器组 -->
        <view class="filter-selects">
          <picker :range="sortOptions" range-key="label" @change="handleSortChange">
            <view class="select-container">
              <text class="select-label">排序</text>
              <view class="filter-select">
                <text>{{ currentSortLabel }}</text>
                <text class="arrow">▼</text>
              </view>
            </view>
          </picker>
          
          <picker :range="statusOptions" range-key="label" @change="handleStatusChange">
            <view class="select-container">
              <text class="select-label">商品状态</text>
              <view class="filter-select">
                <text>{{ currentStatusLabel }}</text>
                <text class="arrow">▼</text>
              </view>
            </view>
          </picker>
          
          <picker :range="locationOptions" range-key="label" @change="handleLocationChange">
            <view class="select-container">
              <text class="select-label">发货地</text>
              <view class="filter-select">
                <text>{{ currentLocationLabel }}</text>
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
              type="number"
              placeholder="最低价" 
              class="price-input"
            />
            <text class="price-separator">-</text>
            <input 
              v-model="priceRange.max" 
              type="number"
              placeholder="最高价" 
              class="price-input"
            />
          </view>
          <button class="price-apply-btn" @click="handlePriceFilter">应用</button>
        </view>
      </view>
      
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
      
      <!-- 无结果 -->
      <view v-else-if="products.length === 0" class="empty">
        <view class="empty-container">
          <text class="empty-main-icon">🔍</text>
          <text class="empty-title">没有找到相关商品</text>
          <text class="empty-description">
            尝试调整搜索关键词或筛选条件
          </text>
          <view class="empty-actions">
            <button class="empty-btn primary" @click="resetFilters">
              重置筛选
            </button>
            <button class="empty-btn" @click="clearSearch">
              清空搜索
            </button>
          </view>
        </view>
      </view>
      
      <!-- 搜索结果列表 -->
      <view v-else :class="[viewMode === 'grid' ? 'product-grid' : 'product-list']">
        <view 
          v-for="(product, index) in products" 
          :key="product.id"
          :class="[viewMode === 'grid' ? 'product-card' : 'product-list-item']"
          :style="{ animationDelay: `${index * 0.1}s` }"
        >
          <view 
            :class="[viewMode === 'grid' ? 'card-body' : 'list-body']"
            @click="goToDetail(product.id)"
          >
            <!-- 图片区域 -->
            <view :class="[viewMode === 'grid' ? 'product-image' : 'list-product-image']">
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
                :class="[viewMode === 'grid' ? 'product-img' : 'list-product-img']"
              />
            </view>
            
            <!-- 内容区域 -->
            <view :class="[viewMode === 'grid' ? 'product-info' : 'list-product-info']">
              <!-- 分类标签 -->
              <view class="category-tag">{{ product.categoryName }}</view>
              
              <!-- 产品标题 -->
              <text class="product-title">{{ highlightKeyword(product.name) }}</text>
              
              <!-- 产品描述 -->
              <text class="description">{{ highlightKeyword(product.description || '暂无描述') }}</text>
              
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
                  <text class="seller-name" @click.stop="goToUserProfile(product.userId)">
                    {{ product.userName || '未知卖家' }}
                  </text>
                  <view class="seller-meta">
                    <text class="credit">信用良好</text>
                    <text class="publish-time">{{ formatDate(product.createdAt) }}</text>
                  </view>
                </view>
              </view>
              
              <!-- 快速操作按钮 -->
              <view class="quick-actions">
                <button class="quick-action-btn" @click.stop="goToDetail(product.id)">
                  查看详情
                </button>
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
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { useProductStore } from '../../stores/product'
import { useUserStore } from '../../stores/user'
import { useFavoriteStore } from '../../stores/favorite'

const productStore = useProductStore()
const userStore = useUserStore()
const favoriteStore = useFavoriteStore()

// 数据
const keyword = ref('')
const products = ref([])
const categories = ref([])
const selectedCategoryId = ref('')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('default')
const hasMore = ref(true)
const hasSearched = ref(false)
const searchHistory = ref([])
const hotKeywords = ref([])

// 搜索建议相关
const searchSuggestions = ref([]) // 搜索建议
const isSuggestionsVisible = ref(false) // 搜索建议是否可见
const suggestionLoading = ref(false) // 搜索建议加载状态

// 视图切换相关
const viewMode = ref('grid') // grid 或 list

// 价格范围
const priceRange = ref({ min: '', max: '' })

// 筛选条件
const filters = ref({
  status: '', // 商品状态
  location: '' // 发货地
})

// 分类选项
const categoryOptions = computed(() => {
  const level1Categories = categories.value.filter(category => !category.parentId || category.parentId === 0)
  return [{ id: '', label: '全部分类' }, ...level1Categories.map(cat => ({ id: cat.id.toString(), label: cat.name }))]
})

const selectedCategoryName = computed(() => {
  const option = categoryOptions.value.find(opt => opt.id === selectedCategoryId.value)
  return option ? option.label : '全部分类'
})

// 排序选项
const sortOptions = [
  { label: '默认', value: 'default' },
  { label: '价格升序', value: 'price_asc' },
  { label: '价格降序', value: 'price_desc' },
  { label: '最新发布', value: 'newest' },
  { label: '人气最高', value: 'popular' },
  { label: '销量最高', value: 'sales' }
]

const currentSortLabel = computed(() => {
  const option = sortOptions.find(opt => opt.value === sortBy.value)
  return option ? option.label : '默认'
})

// 状态选项
const statusOptions = [
  { label: '全部状态', value: '' },
  { label: '全新', value: 'new' },
  { label: '二手', value: 'used' }
]

const currentStatusLabel = computed(() => {
  const option = statusOptions.find(opt => opt.value === filters.value.status)
  return option ? option.label : '全部状态'
})

// 位置选项
const locationOptions = [
  { label: '全部地区', value: '' },
  { label: '西校区', value: '西校区' },
  { label: '北校区', value: '北校区' }
]

const currentLocationLabel = computed(() => {
  const option = locationOptions.find(opt => opt.value === filters.value.location)
  return option ? option.label : '全部地区'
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
      } catch (e) {}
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
  } else {
    productImage = '/static/images/placeholder.png'
  }
  
  return productImage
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

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getMonth() + 1}/${date.getDate()}`
}

// 搜索
const handleSearch = async () => {
  if (!keyword.value.trim()) {
    uni.showToast({ title: '请输入搜索关键词', icon: 'none' })
    return
  }

  // 保存到搜索历史
  const history = uni.getStorageSync('searchHistory') || []
  const historyItem = {
    keyword: keyword.value.trim(),
    createdAt: new Date().toISOString()
  }
  const newHistory = [historyItem, ...history.filter(item => item.keyword !== keyword.value.trim())].slice(0, 10)
  uni.setStorageSync('searchHistory', newHistory)
  searchHistory.value = newHistory

  currentPage.value = 1
  hasSearched.value = true
  await loadProducts()
}

// 从历史记录搜索
const searchFromHistory = (item) => {
  keyword.value = item.keyword
  handleSearch()
}

// 按关键词搜索
const searchByKeyword = (keywordText) => {
  keyword.value = keywordText
  handleSearch()
}

// 清空搜索历史
const clearSearchHistory = () => {
  uni.showModal({
    title: '提示',
    content: '确定要清空搜索历史吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.removeStorageSync('searchHistory')
          searchHistory.value = []
          uni.showToast({ title: '搜索历史已清空', icon: 'success' })
        } catch (error) {
          console.error('清空搜索历史失败:', error)
          uni.showToast({ title: '清空搜索历史失败', icon: 'none' })
        }
      }
    }
  })
}

// 单条删除搜索历史
const deleteSingleHistory = async (index) => {
  try {
    const history = uni.getStorageSync('searchHistory') || []
    history.splice(index, 1)
    uni.setStorageSync('searchHistory', history)
    searchHistory.value = history
    uni.showToast({ title: '删除成功', icon: 'success' })
  } catch (error) {
    console.error('删除搜索历史失败:', error)
    uni.showToast({ title: '删除失败', icon: 'none' })
  }
}

// 分类切换
const handleCategoryChange = (e) => {
  selectedCategoryId.value = categoryOptions.value[e.detail.value].id
  currentPage.value = 1
  loadProducts()
}

// 排序切换
const handleSortChange = (e) => {
  sortBy.value = sortOptions[e.detail.value].value
  currentPage.value = 1
  loadProducts()
}

// 状态切换
const handleStatusChange = (e) => {
  filters.value.status = statusOptions[e.detail.value].value
  currentPage.value = 1
  loadProducts()
}

// 位置切换
const handleLocationChange = (e) => {
  filters.value.location = locationOptions[e.detail.value].value
  currentPage.value = 1
  loadProducts()
}

// 价格范围筛选
const handlePriceFilter = () => {
  currentPage.value = 1
  loadProducts()
}

// 视图切换
const handleViewChange = (mode) => {
  viewMode.value = mode
}

// 重置筛选
const resetFilters = () => {
  sortBy.value = 'default'
  priceRange.value = { min: '', max: '' }
  filters.value = {
    status: '',
    location: ''
  }
  currentPage.value = 1
  loadProducts()
}

// 清空搜索
const clearSearch = () => {
  keyword.value = ''
  hasSearched.value = false
}

// 搜索框聚焦事件
const onSearchFocus = () => {
  isSuggestionsVisible.value = true
}

// 搜索框失焦事件
const onSearchBlur = () => {
  // 延迟隐藏建议列表，以便点击建议项时能触发事件
  setTimeout(() => {
    isSuggestionsVisible.value = false
  }, 200)
}

// 输入事件，获取搜索建议
const onInput = () => {
  getSearchSuggestions()
  isSuggestionsVisible.value = true
}

// 获取搜索建议
const getSearchSuggestions = async () => {
  if (!keyword.value.trim()) {
    searchSuggestions.value = []
    return
  }
  
  try {
    suggestionLoading.value = true
    // 调用后端API获取搜索建议
    const response = await uni.request({
      url: `http://localhost:8083/api/products/search/suggestions?keyword=${encodeURIComponent(keyword.value.trim())}`,
      timeout: 10000 // 10秒超时
    })
    
    if (response.statusCode === 200) {
      const data = response.data
      if (data && data.code === 200 && Array.isArray(data.data)) {
        searchSuggestions.value = data.data
      } else {
        searchSuggestions.value = []
      }
    } else {
      // 如果API调用失败，使用模拟数据作为后备
      const mockSuggestions = [
        { keyword: keyword.value, count: Math.floor(Math.random() * 100) + 10 },
        { keyword: keyword.value + ' 全新', count: Math.floor(Math.random() * 80) + 5 },
        { keyword: keyword.value + ' 二手', count: Math.floor(Math.random() * 120) + 20 },
        { keyword: keyword.value + ' 闲置', count: Math.floor(Math.random() * 90) + 15 },
        { keyword: keyword.value + ' 优惠', count: Math.floor(Math.random() * 70) + 10 }
      ]
      searchSuggestions.value = mockSuggestions
    }
  } catch (error) {
    console.error('获取搜索建议失败:', error)
    // 超时或网络错误处理
    if (error.errMsg && (error.errMsg.includes('timeout') || error.errMsg.includes('network'))) {
      uni.showToast({
        title: '网络连接超时，请检查网络',
        icon: 'none',
        duration: 2000
      })
    }
    // 出错时使用模拟数据
    const mockSuggestions = [
      { keyword: keyword.value, count: Math.floor(Math.random() * 100) + 10 },
      { keyword: keyword.value + ' 全新', count: Math.floor(Math.random() * 80) + 5 },
      { keyword: keyword.value + ' 二手', count: Math.floor(Math.random() * 120) + 20 },
      { keyword: keyword.value + ' 闲置', count: Math.floor(Math.random() * 90) + 15 },
      { keyword: keyword.value + ' 优惠', count: Math.floor(Math.random() * 70) + 10 }
    ]
    searchSuggestions.value = mockSuggestions
  } finally {
    suggestionLoading.value = false
  }
}

// 搜索关键词高亮
const highlightKeyword = (text) => {
  if (!text || !keyword.value.trim()) return text
  
  const keywordText = keyword.value.trim()
  return text.replace(new RegExp(keywordText, 'gi'), (match) => match)
}

// 加载商品
const loadProducts = async () => {
  loading.value = true
  
  try {
    let result
    
    if (keyword.value.trim()) {
      result = await productStore.searchProducts(keyword.value.trim(), currentPage.value, pageSize.value, sortBy.value)
    } else if (!selectedCategoryId.value) {
      result = await productStore.getProducts(currentPage.value, pageSize.value, undefined, undefined, sortBy.value)
    } else {
      result = await productStore.getProductsByCategory(selectedCategoryId.value, currentPage.value, pageSize.value, undefined, undefined, sortBy.value)
    }
    
    if (result) {
      let filteredList = result.list || []
      
      // 前端筛选
      if (filters.value.status) {
        filteredList = filteredList.filter(item => item.status === filters.value.status)
      }
      if (filters.value.location) {
        filteredList = filteredList.filter(item => item.campusName && item.campusName.includes(filters.value.location))
      }
      
      // 价格范围筛选
      if (priceRange.value.min) {
        filteredList = filteredList.filter(item => item.price >= parseFloat(priceRange.value.min))
      }
      if (priceRange.value.max) {
        filteredList = filteredList.filter(item => item.price <= parseFloat(priceRange.value.max))
      }
      
      // 排序
      if (sortBy.value === 'price_asc') {
        filteredList.sort((a, b) => a.price - b.price)
      } else if (sortBy.value === 'price_desc') {
        filteredList.sort((a, b) => b.price - a.price)
      } else if (sortBy.value === 'newest') {
        filteredList.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      }
      
      if (currentPage.value === 1) {
        products.value = filteredList
      } else {
        products.value = [...products.value, ...filteredList]
      }
      total.value = filteredList.length
      hasMore.value = products.value.length < total.value
    }
  } catch (error) {
    console.error('搜索失败:', error)
    uni.showToast({ title: '搜索失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = () => {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  loadProducts()
}

// 跳转详情
const goToDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

// 跳转用户主页
const goToUserProfile = (userId) => {
  if (userId) {
    uni.navigateTo({ url: `/pages/user-profile/index?userId=${userId}` })
  }
}

// 加载热门搜索
const loadHotKeywords = async () => {
  try {
    // 调用后端API获取热门搜索
    const response = await uni.request({
      url: 'http://localhost:8083/api/products/search/hot',
      timeout: 10000 // 10秒超时
    })
    
    if (response.statusCode === 200) {
      const data = response.data
      if (data && data.code === 200 && Array.isArray(data.data)) {
        hotKeywords.value = data.data
      } else {
        // 如果API调用失败，使用模拟数据作为后备
        hotKeywords.value = [
          { keyword: '二手教材', count: 1234 },
          { keyword: '自行车', count: 987 },
          { keyword: '电脑配件', count: 876 },
          { keyword: '运动装备', count: 765 },
          { keyword: '生活用品', count: 654 },
          { keyword: '电子产品', count: 543 }
        ]
      }
    } else {
      // 如果API调用失败，使用模拟数据作为后备
      hotKeywords.value = [
        { keyword: '二手教材', count: 1234 },
        { keyword: '自行车', count: 987 },
        { keyword: '电脑配件', count: 876 },
        { keyword: '运动装备', count: 765 },
        { keyword: '生活用品', count: 654 },
        { keyword: '电子产品', count: 543 }
      ]
    }
  } catch (error) {
    console.error('加载热门搜索失败:', error)
    // 超时或网络错误处理
    if (error.errMsg && (error.errMsg.includes('timeout') || error.errMsg.includes('network'))) {
      uni.showToast({
        title: '网络连接超时，请检查网络',
        icon: 'none',
        duration: 2000
      })
    }
    // 出错时使用模拟数据
    hotKeywords.value = [
      { keyword: '二手教材', count: 1234 },
      { keyword: '自行车', count: 987 },
      { keyword: '电脑配件', count: 876 },
      { keyword: '运动装备', count: 765 },
      { keyword: '生活用品', count: 654 },
      { keyword: '电子产品', count: 543 }
    ]
  }
}

// 初始化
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
    categories.value = []
  }
  
  // 加载搜索历史
  searchHistory.value = uni.getStorageSync('searchHistory') || []
  
  // 加载热门搜索
  await loadHotKeywords()
  
  // 初始化收藏状态
  if (userStore.isLoggedIn) {
    await favoriteStore.initFavorites()
  }
  
  // 确保搜索输入框获得焦点
  nextTick(() => {
    // 微信小程序中获取焦点
  })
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

.search-page {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 搜索输入容器 - 头部区域 */
.search-input-container {
  background: linear-gradient(135deg, #fff5e6 0%, #ffe8cc 50%, #ffd6a8 100%);
  background-size: 200% 200%;
  animation: gradientShift 8s ease infinite;
  padding: 60rpx 20rpx 40rpx 20rpx;
  border-radius: 0 0 32rpx 32rpx;
  color: #ff7a00;
  text-align: center;
  margin-bottom: 0;
  position: relative;
  z-index: 20;
  box-shadow: 0 8rpx 32rpx rgba(255, 122, 0, 0.1);
}

/* 渐变动画 */
@keyframes gradientShift {
  0% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
  100% {
    background-position: 0% 50%;
  }
}

.search-header {
  background: transparent;
  padding: 0;
  border-radius: 0;
  box-shadow: none;
  margin-bottom: 20rpx;
  position: relative;
  z-index: 10;
}

/* 热门搜索区域 */
.hot-search-section {
  background: transparent;
  padding: 20rpx 0;
  position: relative;
  z-index: 10;
  margin-bottom: 20rpx;
}

.hot-search {
  margin-bottom: 0;
  max-width: 1200rpx;
  margin: 0 auto;
  padding: 24rpx;
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(8rpx);
}

.hot-search-header {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 16rpx;
  border-bottom: 2rpx solid #f3f4f6;
}

.hot-search-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 0;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.hot-icon {
  color: #ff4d4f;
  font-size: 24rpx;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

.hot-search-tags {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.hot-item {
  display: block;
  padding: 0;
  border-bottom: none;
}

.hot-tag-container {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 12rpx 16rpx;
  border-radius: 12rpx;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f9fafb;
  border: 1rpx solid #e5e7eb;
}

.hot-tag-container:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  transform: translateX(4rpx);
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.hot-rank {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: #e5e7eb;
  color: #6b7280;
  font-size: 24rpx;
  font-weight: 700;
  flex-shrink: 0;
}

.hot-rank.top-3 {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  box-shadow: 0 2rpx 8rpx rgba(255, 122, 0, 0.3);
}

.hot-tag-content {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.hot-keyword {
  font-size: 28rpx;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4rpx;
}

.hot-count {
  font-size: 24rpx;
  color: #9ca3af;
}

/* 搜索历史 */
.search-history {
  background: white;
  border-radius: 16rpx;
  padding: 24rpx;
  margin: 0 auto 20rpx auto;
  max-width: 1200rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(8rpx);
}

.search-history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 16rpx;
  border-bottom: 2rpx solid #f3f4f6;
}

.search-history-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 8rpx;
}

.history-icon {
  color: #ff7a00;
  font-size: 24rpx;
}

.search-history-tags {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.history-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: #f9fafb;
  border: 1rpx solid #e5e7eb;
  border-radius: 12rpx;
  font-size: 28rpx;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.history-item-content {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 12rpx 16rpx;
  flex: 1;
  cursor: pointer;
}

.history-item:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  transform: translateY(-2rpx);
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
}

.item-icon {
  color: #6b7280;
  font-size: 24rpx;
  flex-shrink: 0;
}

.history-keyword {
  font-size: 28rpx;
  font-weight: 500;
  color: #1f2937;
  flex: 1;
}

.history-time {
  font-size: 24rpx;
  color: #9ca3af;
  white-space: nowrap;
}

/* 单条删除按钮 */
.delete-btn {
  position: static;
  right: auto;
  top: auto;
  transform: none;
  color: #9ca3af;
  font-size: 24rpx;
  padding: 8rpx;
  width: auto;
  height: auto;
  line-height: 1;
  text-align: center;
  border-radius: 8rpx;
  transition: all 0.3s;
  background: transparent;
  flex-shrink: 0;
}

.delete-btn:hover {
  background: #fee2e2;
  color: #ef4444;
}

.no-history {
  text-align: center;
  padding: 40rpx 20rpx;
}

.empty-history {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 40rpx 20rpx;
  color: #9ca3af;
}

.empty-icon {
  font-size: 60rpx;
  opacity: 0.5;
}

.empty-text {
  font-size: 28rpx;
  font-weight: 500;
  color: #6b7280;
}

.empty-subtext {
  font-size: 24rpx;
  color: #9ca3af;
}

.search-box {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  overflow: visible;
  width: 100%;
  max-width: 700rpx;
  margin: 0 auto 24rpx auto;
  position: relative;
  gap: 16rpx;
}

.category-select {
  width: 100%;
  height: 80rpx;
  padding: 0 24rpx;
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #1f2937;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.search-input-wrapper {
  position: relative;
  width: 100%;
  height: 80rpx;
}

.search-icon {
  position: absolute;
  left: 24rpx;
  top: 50%;
  transform: translateY(-50%);
  color: #ff7a00;
  font-size: 32rpx;
  transition: transform 0.3s;
  z-index: 10;
}

.search-input {
  width: 100%;
  height: 80rpx;
  padding: 0 160rpx 0 60rpx;
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  color: #1f2937;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1rpx solid transparent;
  line-height: 80rpx;
}

.search-input:focus {
  box-shadow: 0 6rpx 20rpx rgba(0, 0, 0, 0.15);
  background: white;
  border-color: #ff7a00;
}

.search-btn {
  position: absolute;
  right: 8rpx;
  top: 50%;
  transform: translateY(-50%);
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 12rpx;
  padding: 0 32rpx;
  height: 64rpx;
  font-size: 28rpx;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.3);
  line-height: 64rpx;
}

.search-btn:hover {
  transform: translateY(-50%) !important;
  box-shadow: 0 6rpx 16rpx rgba(255, 122, 0, 0.4);
  filter: brightness(1.1);
}

/* 搜索建议样式 */
.search-suggestions {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  border-radius: 12rpx;
  box-shadow: 0 12rpx 48rpx rgba(0, 0, 0, 0.15);
  z-index: 1000;
  margin-top: 8rpx;
  max-height: 300rpx;
  overflow-y: auto;
  border: 1rpx solid #e5e7eb;
}

.suggestion-item {
  display: flex;
  align-items: center;
  padding: 12rpx 20rpx;
  cursor: pointer;
  transition: all 0.2s ease;
  border-bottom: 1rpx solid #f3f4f6;
}

.suggestion-item:last-child {
  border-bottom: none;
}

.suggestion-item:hover {
  background: #f9fafb;
}

.suggestion-item:hover .suggestion-keyword {
  color: #ff7a00;
}

.suggestion-icon {
  color: #6b7280;
  margin-right: 12rpx;
  font-size: 24rpx;
}

.suggestion-keyword {
  flex: 1;
  font-size: 26rpx;
  color: #1f2937;
  font-weight: 500;
}

.suggestion-count {
  font-size: 24rpx;
  color: #9ca3af;
  font-weight: 400;
}

.suggestion-loading {
  padding: 16rpx 20rpx;
}

.skeleton-line {
  height: 40rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 12rpx;
  border-radius: 8rpx;
}

/* 响应式设计 - 移动端 */
@media (max-width: 767px) {
  .search-input-container {
    padding: 40rpx 16rpx 30rpx 16rpx;
  }
  
  .search-box {
    max-width: 100%;
    padding: 0;
    gap: 12rpx;
  }
  
  .category-select {
    width: 100%;
    height: 80rpx;
    font-size: 28rpx;
  }
  
  .search-input-wrapper {
    width: 100%;
    height: 80rpx;
  }
  
  .search-input {
    height: 80rpx;
    padding: 0 160rpx 0 60rpx;
    font-size: 28rpx;
    line-height: 80rpx;
  }
  
  .search-btn {
    height: 64rpx;
    padding: 0 32rpx;
    font-size: 28rpx;
    line-height: 64rpx;
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12rpx;
    padding: 0 16rpx;
  }
  
  .product-card {
    min-height: 300rpx;
  }
  
  .product-image {
    height: 160rpx;
  }
  
  .product-info {
    padding: 12rpx;
  }
  
  .product-title {
    font-size: 22rpx;
    margin-bottom: 4rpx;
  }
  
  .price {
    font-size: 26rpx;
  }
  
  .description {
    font-size: 20rpx;
    margin-bottom: 8rpx;
    min-height: 40rpx;
  }
  
  .seller-info {
    margin-bottom: 8rpx;
  }
  
  .seller-avatar {
    width: 28rpx !important;
    height: 28rpx !important;
    font-size: 11rpx;
    margin-right: 6rpx;
  }
  
  .seller-name {
    font-size: 20rpx;
  }
  
  .seller-meta {
    font-size: 16rpx;
    gap: 6rpx;
  }
  
  .quick-action-btn {
    font-size: 18rpx;
    padding: 4rpx 8rpx;
  }
  
  .filter-toolbar {
    padding: 16rpx;
    margin: 0 16rpx 20rpx 16rpx;
  }
  
  .filter-selects {
    gap: 8rpx;
  }
  
  .filter-select {
    padding: 12rpx 16rpx;
    font-size: 24rpx;
    min-width: 120rpx;
  }
  
  .price-filter {
    padding: 12rpx;
    gap: 8rpx;
  }
  
  .price-input {
    padding: 8rpx 12rpx;
    font-size: 24rpx;
  }
  
  .price-apply-btn {
    padding: 8rpx 16rpx;
    font-size: 24rpx;
  }
  
  .list-body {
    flex-direction: column;
  }
  
  .list-product-image {
    width: 100%;
    height: 180rpx;
  }
  
  .list-product-info {
    padding: 12rpx;
  }
  
  .list-product-info .product-title {
    font-size: 24rpx;
  }
  
  .list-product-info .price {
    font-size: 28rpx;
  }
  
  .empty {
    padding: 80rpx 16rpx;
  }
}

.search-results {
  background-color: transparent;
  padding: 0;
  border-radius: 0;
  box-shadow: none;
}

/* 结果统计 */
.filter-results {
  margin-bottom: 24rpx;
  display: flex;
  align-items: center;
  gap: 16rpx;
  justify-content: center;
}

/* 筛选工具栏样式 */
.filter-toolbar {
  background: white;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
  margin: 0 auto 24rpx auto;
  max-width: 1200rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

/* 下拉筛选器组 */
.filter-selects {
  display: flex;
  gap: 12rpx;
  overflow-x: auto;
  overflow-y: hidden;
  padding-bottom: 8rpx;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
}

.filter-selects::-webkit-scrollbar {
  display: none;
}

/* 单个筛选器容器 */
.select-container {
  position: relative;
  flex-shrink: 0;
}

/* 筛选器标签 */
.select-label {
  display: none;
}

/* 筛选器 */
.filter-select {
  padding: 16rpx 24rpx;
  background: #f9fafb;
  border: 2rpx solid #e5e7eb;
  border-radius: 24rpx;
  font-size: 26rpx;
  color: #374151;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8rpx;
  min-width: 140rpx;
}

.filter-select .arrow {
  font-size: 20rpx;
  color: #9ca3af;
}

/* 价格范围筛选器 */
.price-filter {
  display: flex;
  align-items: center;
  gap: 12rpx;
  background: #f9fafb;
  padding: 16rpx;
  border-radius: 12rpx;
  border: 2rpx solid #e5e7eb;
}

/* 输入框组 */
.price-inputs {
  display: flex;
  align-items: center;
  gap: 12rpx;
  flex: 1;
}

.price-input {
  flex: 1;
  padding: 12rpx 16rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 8rpx;
  font-size: 26rpx;
  color: #374151;
  background: white;
  min-width: 0;
}

/* 连接符 */
.price-separator {
  color: #6B7280;
  font-size: 24rpx;
  font-weight: 500;
}

.price-apply-btn {
  padding: 12rpx 24rpx;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 8rpx;
  font-size: 26rpx;
  font-weight: 500;
  white-space: nowrap;
}

/* 结果统计 */
.result-count {
  color: #6B7280;
  font-size: 26rpx;
  margin-bottom: 0;
}

/* 重置按钮 */
.reset-btn {
  background: transparent;
  border: 1rpx solid #ffd9b3;
  color: #ff7a00;
  padding: 6rpx 16rpx;
  border-radius: 8rpx;
  font-size: 24rpx;
  cursor: pointer;
  transition: all 0.3s;
}

.reset-btn:hover {
  border-color: #ff7a00;
  color: #ffffff;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

/* 视图切换器样式 */
.view-switcher {
  display: flex;
  gap: 8rpx;
  margin: 0 16rpx;
}

.view-btn {
  padding: 8rpx 16rpx;
  border: 2rpx solid #e5e7eb;
  background: white;
  border-radius: 8rpx;
  font-size: 24rpx;
  transition: all 0.3s;
}

.view-btn.active {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-color: #ff7a00;
}

/* 骨架屏样式 */
.skeleton-card {
  background: white;
  border-radius: 32rpx;
  overflow: hidden;
  margin-bottom: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.skeleton-image {
  height: 520rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-content {
  padding: 32rpx;
}

.skeleton-title {
  height: 64rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 16rpx;
  border-radius: 8rpx;
}

.skeleton-text {
  height: 32rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 16rpx;
  border-radius: 8rpx;
  width: 80%;
}

.skeleton-price {
  height: 48rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  width: 40%;
  border-radius: 8rpx;
}

/* 产品网格布局 */
.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
  padding: 0 20rpx;
}

/* 产品列表布局 */
.product-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 0 20rpx;
}

/* 产品卡片样式 */
.product-card {
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12rpx;
  overflow: hidden;
  background: #FFFFFF;
  border: 1rpx solid #E5E7EB;
  box-shadow: 0 1rpx 3rpx rgba(0, 0, 0, 0.1), 0 1rpx 2rpx rgba(0, 0, 0, 0.06);
  min-height: 320rpx;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
  width: 100%;
}

/* 产品列表项样式 */
.product-list-item {
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12rpx;
  overflow: hidden;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
  width: 100%;
}

/* 列表视图卡片主体 */
.list-body {
  display: flex;
  flex-direction: row;
  padding: 0;
  gap: 20rpx;
  background: #FFFFFF;
  border: 1rpx solid #E5E7EB;
  border-radius: 12rpx;
  overflow: hidden;
}

/* 列表视图图片区域 */
.list-product-image {
  width: 160rpx;
  height: 160rpx;
  overflow: hidden;
  position: relative;
  flex-shrink: 0;
}

/* 列表视图图片 */
.list-product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 列表视图内容区域 */
.list-product-info {
  flex: 1;
  padding: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

/* 列表视图标题 */
.list-product-info .product-title {
  font-size: 28rpx;
  margin-bottom: 8rpx;
}

/* 列表视图价格 */
.list-product-info .price {
  font-size: 32rpx;
  margin-bottom: 12rpx;
}

/* 列表视图描述 */
.list-product-info .description {
  margin-bottom: 16rpx;
}

/* 列表视图卖家信息 */
.list-product-info .seller-info {
  margin-bottom: 16rpx;
}

/* 列表视图快速操作 */
.list-product-info .quick-actions {
  margin-top: auto;
}

.product-card:nth-child(1),
.product-list-item:nth-child(1) { animation-delay: 0.1s; }
.product-card:nth-child(2),
.product-list-item:nth-child(2) { animation-delay: 0.2s; }
.product-card:nth-child(3),
.product-list-item:nth-child(3) { animation-delay: 0.3s; }
.product-card:nth-child(4),
.product-list-item:nth-child(4) { animation-delay: 0.4s; }
.product-card:nth-child(5),
.product-list-item:nth-child(5) { animation-delay: 0.5s; }

.product-card:hover {
  transform: translateY(-8rpx) scale(1.02);
  box-shadow: 0 25rpx 50rpx -12rpx rgba(0, 0, 0, 0.25), 0 15rpx 30rpx -10rpx rgba(0, 0, 0, 0.12);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 列表视图卡片悬停效果 */
.product-list-item:hover {
  transform: translateY(-4rpx);
  box-shadow: 0 20rpx 25rpx -5rpx rgba(0, 0, 0, 0.1), 0 10rpx 10rpx -5rpx rgba(0, 0, 0, 0.04);
}

.card-body {
  padding: 0;
  position: relative;
  display: flex;
  flex-direction: column;
  flex: 1;
}

/* 图片区域样式 */
.product-image {
  height: 180rpx;
  overflow: hidden;
  position: relative;
  margin-bottom: 0;
  background: #f3f4f6;
  border-radius: 12rpx 12rpx 0 0;
}

.product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-card:hover .product-img {
  transform: scale(1.08);
}

/* 收藏按钮样式 */
.favorite-btn {
  position: absolute;
  top: 12rpx;
  left: 12rpx;
  width: 36rpx;
  height: 36rpx;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4rpx);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 10;
  font-size: 24rpx;
}

.favorite-btn:hover {
  transform: scale(1.1);
  background: rgba(255, 255, 255, 0.95);
}

.favorite-btn:active {
  transform: scale(0.9);
}

.favorite-btn.favorited {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
  animation: shake 0.3s ease-in-out;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-3rpx); }
  75% { transform: translateX(3rpx); }
}

/* 状态标签样式 */
.status-badge {
  position: absolute;
  top: 0;
  right: 0;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 11rpx;
  font-weight: bold;
  padding: 4rpx 12rpx;
  border-radius: 0 0 0 12rpx;
  z-index: 10;
}

/* 内容区域样式 */
.product-info {
  padding: 16rpx;
  flex: 1;
  display: flex;
  flex-direction: column;
}

/* 分类标签样式 */
.category-tag {
  display: inline-block;
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  font-size: 20rpx;
  padding: 2rpx 8rpx;
  border-radius: 8rpx;
  margin-bottom: 8rpx;
  font-weight: 500;
}

/* 产品标题样式 */
.product-title {
  font-size: 24rpx;
  font-weight: 600;
  color: #1F2937;
  line-height: 1.4;
  margin-bottom: 6rpx;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 描述样式 */
.description {
  font-size: 22rpx;
  color: #6B7280;
  margin-bottom: 12rpx;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 44rpx;
}

/* 价格区域样式 */
.price-area {
  margin-bottom: 12rpx;
}

.price {
  color: #ff7a00;
  font-size: 28rpx;
  font-weight: 800;
}

/* 卖家信息样式 */
.seller-info {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.seller-avatar {
  width: 32rpx !important;
  height: 32rpx !important;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 12rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 8rpx;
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
}

.seller-name {
  font-size: 22rpx;
  color: #1F2937;
  font-weight: 500;
  margin-bottom: 2rpx;
  display: block;
}

.seller-meta {
  display: flex;
  gap: 8rpx;
  font-size: 18rpx;
  color: #9CA3AF;
}

/* 信用等级标签 */
.credit {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  padding: 2rpx 6rpx;
  border-radius: 8rpx;
  font-weight: 600;
  white-space: nowrap;
  font-size: 18rpx;
}

.publish-time {
  display: flex;
  align-items: center;
  gap: 4rpx;
  font-size: 18rpx;
}

.publish-time::before {
  content: '';
  width: 4rpx;
  height: 4rpx;
  border-radius: 50%;
  background: #ff7a00;
}

/* 快速操作按钮样式 */
.quick-actions {
  display: flex;
  gap: 8rpx;
  opacity: 0;
  transform: translateY(10rpx);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-card:hover .quick-actions {
  opacity: 1;
  transform: translateY(0);
}

.quick-action-btn {
  flex: 1;
  font-size: 20rpx;
  border-radius: 6rpx;
  padding: 6rpx 10rpx;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  font-weight: 500;
}

/* 响应式调整 */
@media (max-width: 767px) {
  .product-info {
    padding: 16rpx;
  }
  
  .product-title {
    font-size: 24rpx;
  }
  
  .price {
    font-size: 30rpx;
  }
  
  .list-body {
    flex-direction: column;
  }
  
  .list-product-image {
    width: 100%;
    height: 200rpx;
  }
  
  .list-product-info {
    padding: 16rpx;
  }
  
  .list-product-info .product-title {
    font-size: 26rpx;
  }
  
  .list-product-info .price {
    font-size: 32rpx;
  }
}

/* 无结果 */
.empty {
  text-align: center;
  padding: 120rpx 32rpx;
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24rpx;
}

.empty-main-icon {
  font-size: 80rpx;
  color: #9ca3af;
  opacity: 0.5;
}

.empty-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #6b7280;
}

.empty-description {
  font-size: 26rpx;
  color: #9ca3af;
  text-align: center;
  line-height: 1.5;
}

.empty-actions {
  display: flex;
  gap: 16rpx;
  margin-top: 16rpx;
}

.empty-btn {
  padding: 16rpx 32rpx;
  border: 2rpx solid #e5e7eb;
  background: white;
  border-radius: 12rpx;
  font-size: 26rpx;
  color: #6b7280;
  transition: all 0.3s;
}

.empty-btn.primary {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-color: #ff7a00;
}

/* 加载更多 */
.load-more {
  text-align: center;
  padding: 48rpx;
  color: #6b7280;
  font-size: 28rpx;
}

.no-more {
  text-align: center;
  padding: 48rpx;
  color: #9ca3af;
  font-size: 26rpx;
}
</style>