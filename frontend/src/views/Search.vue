<template>
  <div class="search-page">
    <!-- 顶部搜索输入框 -->
    <div class="search-input-container">
      <div class="search-box">
        <el-select 
          v-model="searchForm.categoryId" 
          placeholder="全部分类" 
          size="default" 
          style="width: 140px; margin-right: 12px; z-index: 999;"
        >
          <el-option label="全部分类" value=""></el-option>
          <el-option
            v-for="category in categories"
            :key="category.id"
            :label="category.name"
            :value="category.id"
          ></el-option>
        </el-select>
        <div class="search-input-wrapper" style="position: relative; flex: 1;">
          <el-icon class="search-icon" style="position: absolute; left: 24px; top: 50%; transform: translateY(-50%); color: #ff7a00; font-size: 24px; transition: transform 0.3s;">
              <Search />
            </el-icon>
          <el-input
            ref="searchInput"
            v-model="searchForm.keyword"
            placeholder="搜索闲置物品"
            style="width: 100%; padding-left: 60px; padding-right: 100px;"
            @focus="onSearchFocus"
            @blur="onSearchBlur"
            @keyup.enter="handleSearch"
            @input="onInput"
            autofocus
          ></el-input>
          <el-button 
              type="primary" 
              @click="handleSearch"
              style="position: absolute; right: 8px; top: 50%; transform: translateY(-50%); background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%); color: white; border: none; border-radius: 12px; padding: 12px 28px; font-size: 16px; font-weight: 600; cursor: pointer; transition: all 0.3s ease; box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);"
            >
              搜索
            </el-button>
            
          <!-- 搜索建议 -->
          <div 
            v-if="isSuggestionsVisible && (searchSuggestions.length > 0 || suggestionLoading)" 
            class="search-suggestions"
          >
            <div v-if="suggestionLoading" class="suggestion-loading">
              <el-skeleton :rows="3" animated />
            </div>
            <div 
              v-for="(item, index) in searchSuggestions" 
              :key="index"
              class="suggestion-item"
              @click="searchByKeyword(item.keyword)"
            >
              <el-icon class="suggestion-icon"><Search /></el-icon>
              <span class="suggestion-keyword">{{ item.keyword }}</span>
              <span class="suggestion-count">{{ item.count }} 件商品</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="search-header">
      <!-- 搜索历史 -->
      <div class="search-history" v-if="!searchForm.keyword.trim()">
        <div class="search-history-header">
          <div class="search-history-title">
            <el-icon class="history-icon"><Clock /></el-icon>
            最近搜索
          </div>
          <el-button link @click="clearSearchHistory" v-if="searchHistory.length > 0" size="small">
            <el-icon><Delete /></el-icon> 清空全部
          </el-button>
        </div>
        <div class="search-history-tags" v-if="searchHistory.length > 0">
          <div v-for="(item, index) in searchHistory.slice(0, 10)" :key="index" class="history-item">
            <div class="history-item-content" @click="searchByKeyword(item.keyword)">
              <el-icon class="item-icon"><Search /></el-icon>
              <span class="history-keyword">{{ item.keyword }}</span>
              <span class="history-time">{{ formatDate(item.createdAt) }}</span>
            </div>
            <el-button 
              link 
              size="small" 
              class="delete-btn"
              @click.stop="deleteSingleHistory(index)"
              title="删除"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>
        <div v-else class="no-history">
          <div class="empty-history">
            <el-icon class="empty-icon"><Clock /></el-icon>
            <div class="empty-text">暂无搜索历史</div>
            <div class="empty-subtext">开始搜索您感兴趣的商品吧</div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 热门搜索 -->
    <div class="hot-search-section" v-if="hotKeywords.length > 0 && !searchForm.keyword.trim()">
      <div class="hot-search">
        <div class="hot-search-header">
          <div class="hot-search-title">
            <el-icon class="hot-icon"><HotWater /></el-icon>
            大家都在搜
          </div>
        </div>
        <div class="hot-search-tags">
          <div v-for="(item, index) in hotKeywords" :key="index" class="hot-item" :data-index="index + 1">
            <div class="hot-tag-container" @click="searchByKeyword(item.keyword)">
              <div class="hot-rank" :class="{ 'top-3': index < 3 }">
                {{ index + 1 }}
              </div>
              <div class="hot-tag-content">
                <span class="hot-keyword">{{ item.keyword }}</span>
                <span class="hot-count">{{ item.count || Math.floor(Math.random() * 1000) + 100 }}人搜索</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 搜索结果 -->
    <div class="search-results" v-if="hasSearched">
      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <!-- 结果统计 -->
        <div class="filter-results">
          <span class="result-count">共 {{ total }} 件商品</span>
          <div class="view-switcher">
            <el-button 
              :type="viewMode === 'grid' ? 'primary' : 'default'"
              size="small"
              @click="handleViewChange('grid')"
              :icon="Grid"
            >
              网格
            </el-button>
            <el-button 
              :type="viewMode === 'list' ? 'primary' : 'default'"
              size="small"
              @click="handleViewChange('list')"
              :icon="List"
            >
              列表
            </el-button>
          </div>
          <button class="reset-btn" @click="resetFilters">重置筛选</button>
        </div>
        
        <!-- 下拉筛选器组 -->
        <div class="filter-selects">
          <div class="select-container">
            <el-select 
              v-model="sortBy" 
              placeholder="排序" 
              size="small"
              @change="handleFilterChange"
            >
              <el-option label="默认" value="default"></el-option>
              <el-option label="价格升序" value="price_asc"></el-option>
              <el-option label="价格降序" value="price_desc"></el-option>
              <el-option label="最新发布" value="newest"></el-option>
              <el-option label="人气最高" value="popular"></el-option>
              <el-option label="销量最高" value="sales"></el-option>
            </el-select>
          </div>
          
          <div class="select-container">
            <el-select 
              v-model="filters.status" 
              placeholder="商品状态" 
              size="small"
              @change="handleFilterChange"
            >
              <el-option 
                v-for="option in filterOptions.status" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value"
              ></el-option>
            </el-select>
          </div>
          
          <div class="select-container">
            <el-select 
              v-model="filters.location" 
              placeholder="发货地" 
              size="small"
              @change="handleFilterChange"
            >
              <el-option 
                v-for="option in filterOptions.location" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value"
              ></el-option>
            </el-select>
          </div>
          
          <div class="select-container">
            <el-select 
              v-model="filters.condition" 
              placeholder="商品成色" 
              size="small"
              @change="handleFilterChange"
            >
              <el-option 
                v-for="option in filterOptions.condition" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value"
              ></el-option>
            </el-select>
          </div>
          
          <div class="select-container">
            <el-select 
              v-model="filters.shippingMethod" 
              placeholder="配送方式" 
              size="small"
              @change="handleFilterChange"
            >
              <el-option 
                v-for="option in filterOptions.shippingMethod" 
                :key="option.value" 
                :label="option.label" 
                :value="option.value"
              ></el-option>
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
      </div>
      
      <!-- 加载状态 -->
      <el-skeleton :rows="6" animated v-if="loading"></el-skeleton>
      
      <!-- 无结果 -->
      <div v-else-if="searchResults.length === 0" class="empty">
        <div class="empty-container">
          <el-icon class="empty-main-icon"><Search /></el-icon>
          <h3 class="empty-title">没有找到相关商品</h3>
          <p class="empty-description">
            尝试调整搜索关键词或筛选条件
          </p>
          <div class="empty-actions">
            <el-button type="primary" @click="resetFilters">
              <el-icon><Refresh /></el-icon>
              重置筛选
            </el-button>
            <el-button @click="searchForm.keyword = ''; handleSearch()">
              <el-icon><Close /></el-icon>
              清空搜索
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 搜索结果列表 -->
      <div v-else :class="[viewMode === 'grid' ? 'product-grid' : 'product-list']">
        <div 
          v-for="product in searchResults" 
          :key="product.id"
          :class="[viewMode === 'grid' ? 'product-card' : 'product-list-item']"
        >
          <el-card
            shadow="hover"
            @click="goToProductDetail(product.id)"
            :class="[viewMode === 'grid' ? 'grid-card' : 'list-card']"
          >
            <div :class="[viewMode === 'grid' ? 'card-body' : 'list-body']">
              <!-- 图片区域 -->
              <div :class="[viewMode === 'grid' ? 'product-image' : 'list-product-image']">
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
              <div :class="[viewMode === 'grid' ? 'product-info' : 'list-product-info']">
                <!-- 分类标签 -->
                <div class="category-tag">{{ product.categoryName }}</div>
                
                <!-- 产品标题 -->
                <div class="product-title" v-html="highlightKeyword(product.name)"></div>
                
                <!-- 产品描述 -->
                <div class="description" v-html="highlightKeyword(product.description)"></div>
                
                <!-- 价格区域 -->
                <div class="price-area">
                  <span class="price">¥{{ product.price }}</span>
                </div>
                
                <!-- 卖家信息 -->
                <div class="seller-info">
                  <div class="seller-avatar" @click.stop="goToUserProfile(product.userId)">
                    <img v-if="product.userAvatar" :src="product.userAvatar" alt="用户头像" class="avatar-image" />
                    <span v-else>{{ product.userName?.charAt(0) || 'U' }}</span>
                  </div>
                  <div class="seller-details">
                    <div class="seller-name" @click.stop="goToUserProfile(product.userId)">
                      {{ product.userName || '未知卖家' }}
                    </div>
                    <div class="seller-meta">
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
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, StarFilled, Box, Search, Grid, List, Clock, Delete, Close, HotWater, Refresh } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const productStore = useProductStore()
const userStore = useUserStore()

// 数据
const searchForm = ref({
  keyword: '',
  categoryId: ''
})

// 搜索输入框ref
const searchInput = ref(null)
const categories = ref([])
const searchResults = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('default')
const hotKeywords = ref([]) // 热门搜索关键词
const searchHistory = ref([]) // 搜索历史
const priceRange = ref({ min: '', max: '' })
const hasSearched = ref(false) // 是否已经搜索过

// 搜索建议相关
const searchSuggestions = ref([]) // 搜索建议
const isSuggestionsVisible = ref(false) // 搜索建议是否可见
const suggestionLoading = ref(false) // 搜索建议加载状态

// 增强筛选条件
const filters = ref({
  status: '', // 商品状态：all, new, used
  location: '', // 发货地
  condition: '', // 商品成色：excellent, good, fair
  shippingMethod: '', // 配送方式
})

// 筛选选项数据
const filterOptions = ref({
  status: [
    { label: '全部状态', value: '' },
    { label: '全新', value: 'new' },
    { label: '二手', value: 'used' }
  ],
  location: [
    { label: '全部地区', value: '' },
    { label: '西校区', value: '西校区' },
    { label: '北校区', value: '北校区' }
  ],
  condition: [
    { label: '全部成色', value: '' },
    { label: '几乎全新', value: 'excellent' },
    { label: '成色良好', value: 'good' },
    { label: '正常使用', value: 'fair' }
  ],
  shippingMethod: [
    { label: '全部配送', value: '' },
    { label: '包邮', value: 'free' },
    { label: '自提', value: 'self' },
    { label: '快递', value: 'express' }
  ]
})

// 视图切换相关
const viewMode = ref('grid') // grid 或 list
const viewOptions = ref([
  { label: '网格视图', value: 'grid', icon: 'Grid' },
  { label: '列表视图', value: 'list', icon: 'List' }
])

// 方法
const handleSearch = async () => {
  if (!searchForm.value.keyword.trim()) {
    return
  }
  
  hasSearched.value = true
  currentPage.value = 1
  await loadSearchResults()
  
  // 更新搜索历史
  await loadSearchHistory()
  
  // 更新URL参数
  router.push({
    path: '/search',
    query: {
      keyword: searchForm.value.keyword.trim(),
      categoryId: searchForm.value.categoryId
    }
  })
}

// 获取搜索建议
const getSearchSuggestions = async () => {
  if (!searchForm.value.keyword.trim()) {
    searchSuggestions.value = []
    return
  }
  
  try {
    suggestionLoading.value = true
    const result = await axios.get(`/search/suggestions?keyword=${encodeURIComponent(searchForm.value.keyword.trim())}&limit=5`)
    // 由于axios拦截器已经处理了响应，直接使用result
    searchSuggestions.value = result
  } catch (error) {
    console.error('获取搜索建议失败:', error)
    // 失败时使用模拟数据作为兜底
    const mockSuggestions = [
      { keyword: searchForm.value.keyword, count: Math.floor(Math.random() * 100) + 10 },
      { keyword: searchForm.value.keyword + ' 全新', count: Math.floor(Math.random() * 80) + 5 },
      { keyword: searchForm.value.keyword + ' 二手', count: Math.floor(Math.random() * 120) + 20 },
      { keyword: searchForm.value.keyword + ' 闲置', count: Math.floor(Math.random() * 90) + 15 },
      { keyword: searchForm.value.keyword + ' 优惠', count: Math.floor(Math.random() * 70) + 10 }
    ]
    searchSuggestions.value = mockSuggestions
  } finally {
    suggestionLoading.value = false
  }
}

// 搜索框聚焦事件
const onSearchFocus = () => {
  const searchIcon = document.querySelector('.search-icon')
  if (searchIcon) {
    searchIcon.style.transform = 'translateY(-50%) scale(1.1)'
  }
  isSuggestionsVisible.value = true
}

// 搜索框失焦事件
const onSearchBlur = () => {
  const searchIcon = document.querySelector('.search-icon')
  if (searchIcon) {
    searchIcon.style.transform = 'translateY(-50%) scale(1)'
  }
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

// 收藏功能
const toggleFavorite = async (product) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    if (product.isFavorite) {
      await axios.delete(`/favorites/products/${product.id}`)
      product.isFavorite = false
      ElMessage.success('已取消收藏')
    } else {
      await axios.post(`/favorites/products/${product.id}`)
      product.isFavorite = true
      ElMessage.success('已收藏')
    }
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败，请重试')
  }
}

// 通过关键词搜索
const searchByKeyword = (keyword) => {
  searchForm.value.keyword = keyword
  handleSearch()
}

// 价格范围筛选
const handlePriceFilter = () => {
  currentPage.value = 1
  loadSearchResults()
}

// 筛选条件变化处理
const handleFilterChange = () => {
  currentPage.value = 1
  loadSearchResults()
}

// 视图切换处理
const handleViewChange = (mode) => {
  viewMode.value = mode
}

// 重置筛选
const resetFilters = () => {
  sortBy.value = 'default'
  priceRange.value = { min: '', max: '' }
  filters.value = {
    status: '',
    location: '',
    condition: '',
    shippingMethod: ''
  }
  currentPage.value = 1
  loadSearchResults()
}

// 获取热门搜索关键词
const loadHotKeywords = async () => {
  try {
    const result = await axios.get('/search/hot?limit=10')
    // 由于axios拦截器已经处理了响应，直接使用result
    hotKeywords.value = result
    
    // 如果没有热门搜索关键词，添加默认关键词
    if (hotKeywords.value.length === 0) {
      const defaultKeywords = [
        { keyword: '手机' },
        { keyword: '电脑' },
        { keyword: '自行车' },
        { keyword: '图书' },
        { keyword: '耳机' },
        { keyword: '运动鞋' },
        { keyword: '充电器' },
        { keyword: '书包' },
        { keyword: '键盘' },
        { keyword: '鼠标' }
      ]
      hotKeywords.value = defaultKeywords
    }
  } catch (error) {
    console.error('获取热门搜索关键词失败:', error)
    
    // 发生错误时，添加默认关键词
    const defaultKeywords = [
      { keyword: '手机' },
      { keyword: '电脑' },
      { keyword: '自行车' },
      { keyword: '图书' },
      { keyword: '耳机' },
      { keyword: '运动鞋' },
      { keyword: '充电器' },
      { keyword: '书包' },
      { keyword: '键盘' },
      { keyword: '鼠标' }
    ]
    hotKeywords.value = defaultKeywords
  }
}

// 获取搜索历史
const loadSearchHistory = async () => {
  try {
    const result = await axios.get('/search/history')
    // 由于axios拦截器已经处理了响应，直接使用result
    searchHistory.value = result
  } catch (error) {
    console.error('获取搜索历史失败:', error)
  }
}

// 清空搜索历史
const clearSearchHistory = () => {
  ElMessageBox.confirm('确定要清空搜索历史吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
    await axios.delete('/search/history')
    searchHistory.value = []
    ElMessage.success('搜索历史已清空')
    } catch (error) {
      console.error('清空搜索历史失败:', error)
      ElMessage.error('清空搜索历史失败')
    }
  }).catch(() => {
    // 取消操作
  })
}

// 单条删除搜索历史
const deleteSingleHistory = async (index) => {
  try {
    const historyItem = searchHistory.value[index]
    await axios.delete(`/search/history/${historyItem.id}`)
    searchHistory.value.splice(index, 1)
    ElMessage.success('删除成功')
  } catch (error) {
    console.error('删除搜索历史失败:', error)
    ElMessage.error('删除失败')
  }
}

const loadSearchResults = async () => {
      loading.value = true
      
      try {
        const result = await productStore.searchProducts(
          searchForm.value.keyword,
          searchForm.value.categoryId || null,
          currentPage.value,
          pageSize.value
        )
        
        if (result) {
          let filteredList = result.list || []
          
          // 前端筛选
          if (filters.value.status) {
            filteredList = filteredList.filter(item => item.status === filters.value.status)
          }
          if (filters.value.location) {
            filteredList = filteredList.filter(item => item.campusName && item.campusName.includes(filters.value.location))
          }
          if (filters.value.condition) {
            filteredList = filteredList.filter(item => item.condition === filters.value.condition)
          }
          if (filters.value.shippingMethod) {
            filteredList = filteredList.filter(item => item.shippingMethod === filters.value.shippingMethod)
          }
          
          // 价格范围筛选
          if (priceRange.value.min) {
            filteredList = filteredList.filter(item => item.price >= parseFloat(priceRange.value.min))
          }
          if (priceRange.value.max) {
            filteredList = filteredList.filter(item => item.price <= parseFloat(priceRange.value.max))
          }
          
          // 排序
          if (sortBy.value === 'price-asc') {
            filteredList.sort((a, b) => a.price - b.price)
          } else if (sortBy.value === 'price-desc') {
            filteredList.sort((a, b) => b.price - a.price)
          } else if (sortBy.value === 'time-desc') {
            filteredList.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
          } else if (sortBy.value === 'time-asc') {
            filteredList.sort((a, b) => new Date(a.createTime) - new Date(b.createTime))
          }
          
          searchResults.value = filteredList
          total.value = filteredList.length
        }
      } catch (error) {
        console.error('搜索产品失败:', error)
      } finally {
        loading.value = false
      }
    }

const loadCategories = async () => {
  categories.value = await productStore.getCategories()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadSearchResults()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadSearchResults()
}

const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const goToUserProfile = (userId) => {
  if (userId) {
    router.push(`/user/${userId}`)
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString()
}

// 搜索关键词高亮
const highlightKeyword = (text) => {
  if (!text || !searchForm.value.keyword.trim()) return text
  
  const keyword = searchForm.value.keyword.trim()
  const regex = new RegExp(`(${escapeRegExp(keyword)})`, 'gi')
  return text.replace(regex, '<span class="highlight">$1</span>')
}

// 转义正则表达式特殊字符
const escapeRegExp = (string) => {
  return string.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')
}

// 监听URL参数变化
watch(() => route.query, (newQuery) => {
  if (newQuery.keyword) {
    searchForm.value.keyword = newQuery.keyword
    searchForm.value.categoryId = newQuery.categoryId || ''
    loadSearchResults()
  }
}, { immediate: true })

// 监听排序变化
watch(sortBy, () => {
})

// 生命周期
onMounted(async () => {
  // 加载热门搜索关键词
  await loadHotKeywords()
  
  // 加载搜索历史
  await loadSearchHistory()
  
  // 加载分类
  await loadCategories()
  
  // 如果URL中有搜索参数，自动搜索
  if (route.query.keyword) {
    searchForm.value.keyword = route.query.keyword
    searchForm.value.categoryId = route.query.categoryId || ''
    hasSearched.value = true
    await loadSearchResults()
  }
  
  // 确保搜索输入框获得焦点
  nextTick(() => {
    if (searchInput.value) {
      searchInput.value.focus()
    }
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
  max-width: 1200px;
  margin: 0 auto;
  padding: 0;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 搜索输入容器 - 头部区域 */
.search-input-container {
  background: linear-gradient(135deg, #fff5e6 0%, #ffe8cc 50%, #ffd6a8 100%);
  background-size: 200% 200%;
  animation: gradientShift 8s ease infinite;
  padding: 60px 20px 40px 20px;
  border-radius: 0 0 32px 32px;
  color: #ff7a00;
  text-align: center;
  margin-bottom: 0;
  position: relative;
  z-index: 20;
  box-shadow: 0 8px 32px rgba(255, 122, 0, 0.1);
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
  margin-bottom: 20px;
  position: relative;
  z-index: 10;
}

/* 热门搜索区域 */
.hot-search-section {
  background: transparent;
  padding: 20px 0;
  position: relative;
  z-index: 10;
  margin-bottom: 20px;
}

.hot-search {
  margin-bottom: 0;
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(8px);
}

.hot-search-header {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f3f4f6;
}

.hot-search-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.hot-icon {
  color: #ff4d4f;
  font-size: 20px;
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
  gap: 12px;
}

.hot-item {
  display: block;
  padding: 0;
  border-bottom: none;
}

.hot-tag-container {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
}

.hot-tag-container:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.hot-rank {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: #e5e7eb;
  color: #6b7280;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.hot-rank.top-3 {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(255, 122, 0, 0.3);
}

.hot-tag-content {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.hot-keyword {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.hot-count {
  font-size: 12px;
  color: #9ca3af;
}

/* 搜索历史 */
.search-history {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin: 0 auto 20px auto;
  max-width: 1200px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(8px);
}

.search-history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f3f4f6;
}

.search-history-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 8px;
}

.history-icon {
  color: #ff7a00;
  font-size: 20px;
}

.search-history-tags {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.history-item-content {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  flex: 1;
  cursor: pointer;
}

.history-item:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.item-icon {
  color: #6b7280;
  font-size: 16px;
  flex-shrink: 0;
}

.history-keyword {
  font-size: 15px;
  font-weight: 500;
  color: #1f2937;
  flex: 1;
}

.history-time {
  font-size: 12px;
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
  font-size: 16px;
  padding: 8px;
  width: auto;
  height: auto;
  line-height: 1;
  text-align: center;
  border-radius: 8px;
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
  padding: 40px 20px;
}

.empty-history {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 40px 20px;
  color: #9ca3af;
}

.empty-icon {
  font-size: 48px;
  opacity: 0.5;
}

.empty-text {
  font-size: 16px;
  font-weight: 500;
  color: #6b7280;
}

.empty-subtext {
  font-size: 14px;
  color: #9ca3af;
}

.search-box {
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: visible;
  width: 100%;
  max-width: 700px;
  margin: 0 auto 24px auto;
  position: relative;
}

.search-input-wrapper {
  position: relative;
  flex: 1;
}

.search-icon {
  position: absolute;
  left: 24px;
  top: 50%;
  transform: translateY(-50%);
  color: #ff7a00;
  font-size: 24px;
  transition: transform 0.3s;
  z-index: 10;
}

.search-input-wrapper .el-input__wrapper {
  width: 100%;
  padding: 20px 24px 20px 60px;
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 16px;
  font-size: 18px;
  color: #1f2937;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;
}

.search-input-wrapper .el-input__wrapper:focus-within {
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.3);
  transform: translateY(-2px);
  background: white;
  border-color: transparent;
}

.search-input-wrapper .el-input__input {
  font-size: 18px;
  color: #1f2937;
}

.search-input-wrapper .el-input__placeholder {
  font-size: 18px;
  color: #9ca3af;
}

/* 搜索按钮悬停效果 */
.search-input-wrapper .el-button:hover {
  transform: translateY(-50%) !important;
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.4);
  filter: brightness(1.1);
}

.search-input-wrapper .el-button:active {
  transform: translateY(-50%) !important;
  filter: brightness(0.95);
}

/* 搜索建议样式 */
.search-suggestions {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  border-radius: 12px;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  margin-top: 8px;
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid #e5e7eb;
}

.suggestion-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  border-bottom: 1px solid #f3f4f6;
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
  margin-right: 12px;
  font-size: 18px;
}

.suggestion-keyword {
  flex: 1;
  font-size: 16px;
  color: #1f2937;
  font-weight: 500;
}

.suggestion-count {
  font-size: 14px;
  color: #9ca3af;
  font-weight: 400;
}

.suggestion-loading {
  padding: 16px 20px;
}

/* 响应式设计 - 移动端 */
@media (max-width: 767px) {
  .search-input-container {
    padding: 40px 16px 30px 16px;
  }
  
  .search-box {
    max-width: 100%;
    padding: 0 10px;
    flex-wrap: wrap;
    gap: 12px;
  }
  
  .search-box .el-select, .search-box .el-button {
    width: 100%;
    min-width: auto;
  }
  
  .search-box .el-input {
    width: 100%;
    margin-right: 0;
  }
  
  .search-box .el-input__wrapper {
    padding: 16px 20px 16px 50px;
    font-size: 16px;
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
  margin-bottom: 24px;
}

/* 筛选工具栏样式 */
.filter-toolbar {
  background: white;
  border-radius: 16px;
  padding: 20px;
  margin: 0 auto 24px auto;
  max-width: 1200px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 下拉筛选器组 */
.filter-selects {
  display: flex;
  gap: 16px;
  overflow-x: auto;
  padding-bottom: 8px;
}

/* 单个筛选器容器 */
.select-container {
  position: relative;
  min-width: 160px;
  flex-shrink: 0;
}

/* 筛选器标签 */
.select-container::before {
  content: attr(data-label);
  display: block;
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 6px;
  font-weight: 500;
}

/* 价格范围筛选器 */
.price-filter {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f9fafb;
  padding: 16px;
  border-radius: 12px;
  margin-top: 16px;
}

/* 输入框组 */
.price-inputs {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

/* 连接符 */
.price-separator {
  color: #6B7280;
  font-size: 14px;
  font-weight: 500;
}

/* 筛选结果反馈 */
.filter-results {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: 0;
  justify-content: center;
}

/* 结果统计 */
.result-count {
  color: #6B7280;
  font-size: 16px;
  margin-bottom: 0;
}

.result-count .highlight {
  color: #ff7a00;
  font-weight: 600;
}

/* 重置按钮 */
.reset-btn {
  background: transparent;
  border: 1px solid #ffd9b3;
  color: #ff7a00;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.reset-btn:hover {
  border-color: #ff7a00;
  color: #ffffff;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

/* 移动端响应式 */
@media (max-width: 767px) {
  .filter-toolbar {
    padding: 16px;
  }
  
  .filter-selects {
    flex-direction: column;
    width: 100%;
    overflow-x: visible;
  }
  
  .select-container {
    width: 100%;
    min-width: auto;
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
  
  .empty {
    padding: 40px 16px;
  }
}

/* 平板端响应式 */
@media (min-width: 768px) and (max-width: 1024px) {
  .search-input-container {
    padding: 50px 20px 35px 20px;
  }
  
  .product-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
  
  .filter-selects {
    overflow-x: auto;
  }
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
  gap: 24px;
  padding: 0 20px;
}

/* 产品列表布局 */
.product-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 0 20px;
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
    gap: 20px;
  }
}

/* 手机端 */
@media (max-width: 767px) {
  .product-grid {
    grid-template-columns: 1fr;
    gap: 20px;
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
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12px;
  overflow: hidden;
  background: #FFFFFF;
  border: 1px solid #E5E7EB;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1), 0 1px 2px rgba(0, 0, 0, 0.06);
  min-height: 400px;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

/* 产品列表项样式 */
.product-list-item {
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12px;
  overflow: hidden;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
}

/* 列表视图卡片样式 */
.list-card {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1), 0 1px 2px rgba(0, 0, 0, 0.06);
}

/* 列表视图卡片主体 */
.list-body {
  display: flex;
  flex-direction: row;
  padding: 0;
  gap: 20px;
}

/* 列表视图图片区域 */
.list-product-image {
  width: 160px;
  height: 160px;
  overflow: hidden;
  position: relative;
  flex-shrink: 0;
}

/* 列表视图内容区域 */
.list-product-info {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

/* 列表视图标题 */
.list-product-info .product-title {
  font-size: 18px;
  margin-bottom: 8px;
}

/* 列表视图价格 */
.list-product-info .price {
  font-size: 24px;
  margin-bottom: 12px;
}

/* 列表视图描述 */
.list-product-info .description {
  margin-bottom: 16px;
}

/* 列表视图卖家信息 */
.list-product-info .seller-info {
  margin-bottom: 16px;
}

/* 列表视图快速操作 */
.list-product-info .quick-actions {
  margin-top: auto;
}

/* 视图切换器样式 */
.view-switcher {
  display: flex;
  gap: 8px;
  margin: 0 16px;
}

/* 网格视图卡片 */
.grid-card {
  height: 100%;
}

/* 响应式设计 - 列表视图 */
@media (max-width: 767px) {
  .list-body {
    flex-direction: column;
  }
  
  .list-product-image {
    width: 100%;
    height: 200px;
  }
  
  .list-product-info {
    padding: 16px;
  }
  
  .list-product-info .product-title {
    font-size: 16px;
  }
  
  .list-product-info .price {
    font-size: 22px;
  }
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
.product-card:nth-child(6),
.product-list-item:nth-child(6) { animation-delay: 0.6s; }
.product-card:nth-child(7),
.product-list-item:nth-child(7) { animation-delay: 0.7s; }
.product-card:nth-child(8),
.product-list-item:nth-child(8) { animation-delay: 0.8s; }
.product-card:nth-child(9),
.product-list-item:nth-child(9) { animation-delay: 0.9s; }
.product-card:nth-child(10),
.product-list-item:nth-child(10) { animation-delay: 1.0s; }

.product-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25), 0 15px 30px -10px rgba(0, 0, 0, 0.12);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 列表视图卡片悬停效果 */
.product-list-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: none;
}

.card-body {
  padding: 0;
  position: relative;
}

/* 图片区域样式 */
.product-image {
  height: 220px;
  overflow: hidden;
  position: relative;
  margin-bottom: 0;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.7s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-card:hover .product-image img {
  transform: scale(1.08);
}

/* 收藏按钮样式 */
.favorite-btn {
  position: absolute;
  top: 12px;
  left: 12px;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 10;
}

.favorite-btn:hover {
  transform: scale(1.1);
  background: rgba(255, 255, 255, 0.95);
}

.favorite-btn:active {
  transform: scale(0.9);
}

.favorite-btn .el-icon {
  font-size: 18px;
  color: #9CA3AF;
  transition: color 0.3s ease;
}

.favorite-btn.favorited .el-icon {
  color: #EF4444;
  animation: shake 0.3s ease-in-out;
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
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 11px;
  font-weight: bold;
  padding: 4px 12px;
  border-radius: 0 0 0 12px;
  z-index: 10;
}

/* 图片占位符样式 */
.image-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #F3F4F6 0%, #E5E7EB 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-placeholder .el-icon {
  font-size: 40px;
  color: #9CA3AF;
}

/* 内容区域样式 */
.product-info {
  padding: 20px;
}

/* 分类标签样式 */
.category-tag {
  display: inline-block;
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 12px;
  margin-bottom: 10px;
  font-weight: 500;
}

/* 产品标题样式 */
.product-title {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  line-height: 1.4;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 描述样式 */
.description {
  font-size: 13px;
  color: #6B7280;
  margin-bottom: 16px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 54px;
}

/* 搜索关键词高亮样式 */
:deep(.highlight) {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.2) 0%, rgba(255, 149, 51, 0.2) 100%);
  color: #ff7a00;
  padding: 0 4px;
  border-radius: 4px;
  font-weight: 600;
}

/* 价格区域样式 */
.price-area {
  margin-bottom: 16px;
}

.price {
  color: #ff7a00;
  font-size: 22px;
  font-weight: 800;
}

/* 卖家信息样式 */
.seller-info {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}

.seller-avatar {
  width: 36px !important;
  height: 36px !important;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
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
  font-size: 13px;
  color: #1F2937;
  font-weight: 500;
  margin-bottom: 2px;
}

.seller-meta {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #9CA3AF;
}

/* 信用等级标签 */
.credit {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
  white-space: nowrap;
}

.publish-time {
  display: flex;
  align-items: center;
  gap: 4px;
}

.publish-time::before {
  content: '';
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: #ff7a00;
}

/* 快速操作按钮样式 */
.quick-actions {
  display: flex;
  gap: 8px;
  opacity: 0;
  transform: translateY(10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-card:hover .quick-actions {
  opacity: 1;
  transform: translateY(0);
}

.quick-actions .el-button {
  flex: 1;
  font-size: 12px;
  border-radius: 6px;
  padding: 8px 12px;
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
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: #FFFFFF;
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 6px -1px rgba(255, 122, 0, 0.2), 0 2px 4px -1px rgba(255, 122, 0, 0.1);
}

:deep(.el-pagination__item.is-current:hover) {
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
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
  border: 2px solid #4F46E5;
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
  display: flex;
  justify-content: center;
  align-items: center;
}

.empty-container {
  max-width: 500px;
  width: 100%;
}

.empty-main-icon {
  font-size: 96px;
  color: #ffe0b2;
  margin-bottom: 32px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.empty-title {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 16px;
}

.empty-description {
  font-size: 16px;
  color: #6b7280;
  line-height: 1.6;
  margin-bottom: 32px;
}

.empty-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
}

.empty-actions .el-button {
  padding: 12px 24px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.empty-actions .el-button:nth-child(1) {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  color: white;
}

.empty-actions .el-button:nth-child(1):hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.3);
}

.empty-actions .el-button:nth-child(2):hover {
  background: #f3f4f6;
}

/* 加载状态优化 */
.el-skeleton {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.el-skeleton__item {
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 12px;
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}
</style>