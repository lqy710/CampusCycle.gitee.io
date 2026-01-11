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
          <el-icon class="search-icon" style="position: absolute; left: 24px; top: 50%; transform: translateY(-50%); color: #4f46e5; font-size: 24px; transition: transform 0.3s;">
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
            autofocus
          ></el-input>
          <el-button 
            type="primary" 
            @click="handleSearch"
            style="position: absolute; right: 8px; top: 50%; transform: translateY(-50%); background: #4f46e5; color: white; border: none; border-radius: 12px; padding: 12px 28px; font-size: 16px; font-weight: 600; cursor: pointer; transition: all 0.3s;"
          >
            搜索
          </el-button>
        </div>
      </div>
    </div>
    
    <div class="search-header">
      <!-- 搜索历史 -->
      <div class="search-history" v-if="!searchForm.keyword.trim() || searchResults.length === 0">
        <div class="search-history-header">
          <div class="search-history-title">最近搜索</div>
          <el-button link @click="clearSearchHistory" v-if="searchHistory.length > 0">清空全部</el-button>
        </div>
        <div class="search-history-tags" v-if="searchHistory.length > 0">
          <div v-for="(item, index) in searchHistory.slice(0, 10)" :key="index" class="history-item">
            <el-tag
              class="search-history-tag"
              type="info"
              effect="plain"
              @click="searchByKeyword(item.keyword)"
            >
              {{ item.keyword }}
            </el-tag>
            <el-button 
              link 
              size="small" 
              class="delete-btn"
              @click.stop="deleteSingleHistory(index)"
            >
              ×
            </el-button>
          </div>
        </div>
        <div v-else class="no-history">
          <el-empty description="暂无搜索历史" size="small"></el-empty>
        </div>
      </div>
    </div>
    
    <!-- 热门搜索 - 移出搜索历史区域，直接显示在渐变背景上 -->
    <div class="hot-search-section" v-if="hotKeywords.length > 0 && (!searchForm.keyword.trim() || searchResults.length === 0)">
      <div class="hot-search">
        <div class="hot-search-header">
          <div class="hot-search-title">大家都在搜</div>
        </div>
        <div class="hot-search-tags">
          <div v-for="(item, index) in hotKeywords" :key="index" class="hot-item" :data-index="index + 1">
            <el-tag
              class="hot-search-tag"
              type="info"
              effect="plain"
              @click="searchByKeyword(item.keyword)"
            >
              <span class="tag-badge" v-if="index < 3" :class="{ 'hot': true, 'new': false }">{{ index === 0 ? '热' : index === 1 ? '新' : '热' }}</span>
              {{ item.keyword }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 搜索结果 -->
    <div class="search-results" v-if="searchForm.keyword.trim() && searchResults.length > 0">
      <!-- 筛选工具栏 -->
      <div class="filter-toolbar">
        <!-- 结果统计 -->
        <div class="filter-results">
          <span class="result-count">共 {{ total }} 件商品</span>
          <button class="reset-btn" @click="resetFilters">重置筛选</button>
        </div>
        
        <!-- 下拉筛选器组 -->
        <div class="filter-selects">
          <div class="select-container">
            <el-select 
              v-model="sortBy" 
              placeholder="排序" 
              size="small"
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
      </div>
      
      <!-- 加载状态 -->
      <el-skeleton :rows="6" animated v-if="loading"></el-skeleton>
      
      <!-- 无结果 -->
      <div v-else-if="searchResults.length === 0" class="empty">
        <el-empty description="没有找到相关商品"></el-empty>
      </div>
      
      <!-- 搜索结果列表 -->
      <div v-else class="product-grid">
        <el-card
          v-for="product in searchResults"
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
                <span class="price">¥{{ product.price }}</span>
              </div>
              
              <!-- 卖家信息 -->
              <div class="seller-info">
                <div class="seller-avatar" @click.stop="goToUserProfile(product.userId)">
                  {{ product.userName?.charAt(0) || 'U' }}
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, StarFilled, Box, Search } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const route = useRoute()
const productStore = useProductStore()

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

// 方法
const handleSearch = async () => {
  if (!searchForm.value.keyword.trim()) {
    return
  }
  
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

// 搜索框聚焦事件
const onSearchFocus = () => {
  const searchIcon = document.querySelector('.search-icon')
  if (searchIcon) {
    searchIcon.style.transform = 'translateY(-50%) scale(1.1)'
  }
}

// 搜索框失焦事件
const onSearchBlur = () => {
  const searchIcon = document.querySelector('.search-icon')
  if (searchIcon) {
    searchIcon.style.transform = 'translateY(-50%) scale(1)'
  }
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
      productImage = productImage.replace('http://localhost:8880', 'http://localhost:8080')
      
      // 检查是否已经有/api前缀
      if (!productImage.startsWith('/')) {
        productImage = '/' + productImage
      }
    }
  }
  
  return productImage
}

// 收藏功能（模拟）
const toggleFavorite = (product) => {
  product.isFavorite = !product.isFavorite
  ElMessage.success(product.isFavorite ? '已收藏' : '已取消收藏')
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

// 重置筛选
const resetFilters = () => {
  sortBy.value = 'default'
  priceRange.value = { min: '', max: '' }
  currentPage.value = 1
  loadSearchResults()
}

// 获取热门搜索关键词
const loadHotKeywords = async () => {
  try {
    const result = await axios.get('/search/hot?limit=10')
    // 检查响应格式
    if (result && result.code === 200) {
      hotKeywords.value = result.data
    }
    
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
    // 检查响应格式
    if (result && result.code === 200) {
      searchHistory.value = result.data
    }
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
    const result = await axios.delete('/search/history')
    if (result && result.code === 200) {
      searchHistory.value = []
      ElMessage.success('搜索历史已清空')
    } else {
      ElMessage.error('清空搜索历史失败')
    }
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
    const result = await axios.delete(`/search/history/${historyItem.id}`)
    if (result && result.code === 200) {
      searchHistory.value.splice(index, 1)
      ElMessage.success('删除成功')
    } else {
      ElMessage.error('删除失败')
    }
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
          searchResults.value = result.list
          total.value = result.total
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
  // 实际项目中应该将排序参数传递给API
  console.log('排序方式:', sortBy.value)
  // loadSearchResults()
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
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
  padding: 60px 20px 40px 20px;
  border-radius: 0 0 24px 24px;
  color: white;
  text-align: center;
  margin-bottom: 0;
  position: relative;
  z-index: 20;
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
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.hot-search-header {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

.hot-search-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 0;
}

.hot-search-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: flex-start;
}

.hot-item {
  display: inline-block;
  padding: 0;
  border-bottom: none;
}

.hot-search-tag {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 20px;
  padding: 8px 16px;
  font-size: 14px;
  background: #f3f4f6;
  border: 1px solid #e5e7eb;
  color: #6b7280;
  flex: none;
  text-align: center;
  position: relative;
  overflow: hidden;
  font-weight: 500;
  box-shadow: none;
  text-shadow: none;
}

.hot-search-tag:hover {
  background: #e5e7eb !important;
  transform: translateY(-2px) !important;
  color: #4b5563 !important;
  border-color: #d1d5db !important;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1) !important;
}

.hot-item::before {
  display: none;
}

.search-history {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin: 0 auto 20px auto;
  max-width: 1200px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding-bottom: 24px;
  border-bottom: none;
}

.search-history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e5e7eb;
}

.search-history-title {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.search-history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.history-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  color: #6b7280;
  padding: 10px 16px;
  border-radius: 12px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.history-item:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  transform: translateY(-2px);
}

.history-item:active {
  background: rgba(79, 70, 229, 0.1);
  border-color: #4f46e5;
  color: #4f46e5;
}

.search-history-tag {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 0;
  padding: 0;
  font-size: 14px;
  background: transparent;
  border: none;
  color: inherit;
  margin: 0;
  font-weight: 500;
}

.search-history-tag:hover {
  background: transparent !important;
  color: inherit !important;
}

/* 单条删除按钮 */
.delete-btn {
  position: static;
  right: auto;
  top: auto;
  transform: none;
  color: #9ca3af;
  font-size: 14px;
  padding: 0;
  width: auto;
  height: auto;
  line-height: 1;
  text-align: center;
  border-radius: 50%;
  transition: all 0.3s;
  background: transparent;
}

.delete-btn:hover {
  background: transparent;
  color: #ef4444;
}

/* 标签角标 */
.tag-badge {
  display: inline-block;
  padding: 2px 5px;
  border-radius: 3px;
  font-size: 10px;
  font-weight: bold;
  margin-right: 5px;
}

.tag-badge.hot {
  background-color: #ff4d4f;
  color: #fff;
}

.tag-badge.new {
  background-color: #52c41a;
  color: #fff;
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
  color: #4f46e5;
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
  color: #4f46e5;
  font-weight: 600;
}

/* 重置按钮 */
.reset-btn {
  background: transparent;
  border: 1px solid #e5e7eb;
  color: #6b7280;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.reset-btn:hover {
  border-color: #ef4444;
  color: #ef4444;
  background: rgba(239, 68, 68, 0.05);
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
  transform: translateY(-6px);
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
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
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
  background: rgba(79, 70, 229, 0.1);
  color: #4F46E5;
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

/* 价格区域样式 */
.price-area {
  margin-bottom: 16px;
}

.price {
  color: #4F46E5;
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
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #818CF8;
  color: white;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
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
  background: #10B981;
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
  color: #4F46E5;
  border-color: #4F46E5;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(79, 70, 229, 0.1);
}

/* 当前页按钮 */
:deep(.el-pagination__item.is-current) {
  background: linear-gradient(135deg, #4F46E5 0%, #3730A3 100%);
  color: #FFFFFF;
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 6px -1px rgba(79, 70, 229, 0.2), 0 2px 4px -1px rgba(79, 70, 229, 0.1);
}

:deep(.el-pagination__item.is-current:hover) {
  background: linear-gradient(135deg, #4338CA 0%, #312E81 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 8px -1px rgba(79, 70, 229, 0.3), 0 4px 6px -1px rgba(79, 70, 229, 0.2);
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
  border-color: #4F46E5;
  color: #4F46E5;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(79, 70, 229, 0.1);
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
  border-color: #4F46E5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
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
  border-color: #4F46E5;
  box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
}

/* 统计信息 */
:deep(.el-pagination__total) {
  margin-left: auto;
  color: #6B7280;
  font-size: 14px;
}

:deep(.el-pagination__total .current-page) {
  font-weight: 600;
  color: #4F46E5;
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
}

.empty .el-empty {
  --el-empty-image-size: 80px;
  opacity: 0.5;
}

.empty .el-empty__icon {
  font-size: 80px;
  color: #d1d5db;
  margin-bottom: 24px;
}

.empty .el-empty__description {
  font-size: 24px;
  color: #6B7280;
  margin-bottom: 12px;
  font-weight: 600;
}

.empty .el-empty__description + span {
  font-size: 16px;
  color: #9ca3af;
  max-width: 500px;
  margin: 0 auto 32px auto;
  line-height: 1.6;
  display: block;
}

.empty .el-empty__primary-button {
  padding: 14px 32px;
  background: #4f46e5;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.empty .el-empty__primary-button:hover {
  background: #4338ca;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(79, 70, 229, 0.3);
}
</style>