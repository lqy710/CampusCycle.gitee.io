<template>
  <div class="home">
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
      <!-- 高级筛选内容（根据实际需求添加） -->
      <div class="advanced-filter-content">
        <!-- 示例：状态筛选 -->
        <div class="filter-item">
          <label class="filter-label">商品状态</label>
          <div class="filter-options">
            <el-checkbox v-model="advancedFilters.status.available" @change="handleStatusChange">可交易</el-checkbox>
            <el-checkbox v-model="advancedFilters.status.sold" @change="handleStatusChange">已售出</el-checkbox>
          </div>
        </div>
        
        <!-- 示例：发布时间筛选 -->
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
import { Star, StarFilled, Box, ArrowUp, ArrowDown } from '@element-plus/icons-vue'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'

const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()

// 数据
const searchKeyword = ref('')
const activeTab = ref('all')
const loading = ref(false)
const products = ref([])
const categories = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('default')
const priceRange = ref({ min: '', max: '' })
const showAdvancedFilter = ref(false)
const advancedFilters = ref({
  status: {
    available: false,
    sold: false
  },
  publishTime: 'all'
})

// 包含"全部"类别的完整分类列表
const allCategories = computed(() => {
  return [{ id: 'all', name: '全部' }, ...categories.value]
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
      productImage = productImage.replace('http://localhost:8880', 'http://localhost:8080')
      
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

// 收藏功能（模拟）
const toggleFavorite = (product) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  product.isFavorite = !product.isFavorite
  ElMessage.success(product.isFavorite ? '已收藏' : '已取消收藏')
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
  currentPage.value = 1
  loadProducts()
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
  console.log('状态复选框变化，advancedFilters:', JSON.stringify(advancedFilters.value))
  applyAdvancedFilters()
}

// 重置高级筛选
const resetAdvancedFilters = () => {
  advancedFilters.value = {
    status: {
      available: false,
      sold: false
    },
    publishTime: 'all'
  }
}

const loadProducts = async () => {
  loading.value = true
  console.log('开始加载产品，当前页:', currentPage.value, '每页大小:', pageSize.value, '当前分类:', activeTab.value, '排序方式:', sortBy.value)
  console.log('advancedFilters:', JSON.stringify(advancedFilters.value))
  
  try {
    let result
    const minPrice = priceRange.value.min
    const maxPrice = priceRange.value.max
    
    // 生成状态列表
    const statusList = []
    if (advancedFilters.value.status.available) {
      statusList.push(1) // 可交易状态值
    }
    if (advancedFilters.value.status.sold) {
      statusList.push(2) // 已售出状态值
    }
    console.log('生成的statusList:', statusList)
    
    if (activeTab.value === 'all') {
      console.log('调用productStore.getProducts')
      result = await productStore.getProducts(currentPage.value, pageSize.value, minPrice, maxPrice, sortBy.value, statusList)
    } else {
      console.log('调用productStore.getProductsByCategory，分类ID:', activeTab.value)
      result = await productStore.getProductsByCategory(activeTab.value, currentPage.value, pageSize.value, minPrice, maxPrice, sortBy.value, statusList)
    }
    
    console.log('API Response:', result)
    console.log('API Response structure:', JSON.stringify(result))
    
    if (result) {
      console.log('设置products.value:', result.list || [])
      console.log('设置total.value:', result.total || 0)
      // 打印第一个产品的image字段值
      if (result.list && result.list.length > 0) {
        console.log('第一个产品的image值:', result.list[0].image)
      }
      products.value = result.list || []
      total.value = result.total || 0
    }
  } catch (error) {
    console.error('加载产品失败:', error)
    console.error('错误详情:', error.response || error.message)
    ElMessage.error('获取产品列表失败')
  } finally {
    loading.value = false
    console.log('加载产品完成，最终products.length:', products.value.length, 'total:', total.value)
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

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString()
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
  padding: 20px;
  background-color: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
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
  margin-bottom: 30px;
  background: rgba(255, 255, 255, 0.85);
  border-radius: 12px;
  border: 1px solid #E5E7EB;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  padding: 20px;
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  align-items: center;
  backdrop-filter: blur(10px);
}

/* 分类标签按钮组 */
.category-buttons {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 单个分类按钮 */
.category-btn {
  padding: 10px 20px;
  border-radius: 30px;
  border: 2px solid #E5E7EB;
  background: #FFFFFF;
  color: #6B7280;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.category-btn:hover {
  border-color: #ff7a00;
  color: #ff7a00;
  transform: translateY(-2px);
  box-shadow: 0 4px 6px -1px rgba(255, 122, 0, 0.1);
}

.category-btn.active {
  border-color: #ff7a00;
  background: #ff7a00;
  color: #FFFFFF;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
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
  gap: 12px;
  background: #F9FAFB;
  padding: 16px;
  border-radius: 8px;
}

/* 输入框组 */
.price-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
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
  margin-left: auto;
}

/* 结果统计 */
.result-count {
  color: #6B7280;
  font-size: 14px;
}

/* 重置按钮 */
.reset-btn {
  padding: 10px 20px;
  border: 1px solid #ffd9b3;
  background: rgba(255, 255, 255, 0.9);
  color: #ff7a00;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.reset-btn:hover {
  border-color: #ff7a00;
  color: #ffffff;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

/* 高级筛选展开/收起按钮 */
.advanced-filter-toggle {
  display: flex;
  align-items: center;
  gap: 6px;
  background: none;
  border: none;
  color: #ff7a00;
  font-size: 14px;
  cursor: pointer;
  padding: 8px;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.advanced-filter-toggle:hover {
  background: rgba(255, 122, 0, 0.05);
}

/* 高级筛选面板 */
.advanced-filter-panel {
  background: rgba(255, 255, 255, 0.85);
  border-radius: 12px;
  margin-bottom: 30px;
  overflow: hidden;
  border: 1px solid #E5E7EB;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
}

.advanced-filter-content {
  padding: 20px;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  display: grid;
}

/* 筛选项 */
.filter-item {
  margin-bottom: 20px;
}

.filter-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  margin-bottom: 12px;
}

.filter-options {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

/* 复选框和单选框样式 */
:deep(.el-checkbox),
:deep(.el-radio-button) {
  margin-right: 12px;
}

/* 高级筛选操作按钮 */
.advanced-filter-actions {
  grid-column: 1 / -1;
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #E5E7EB;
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
  background: rgba(255, 255, 255, 0.85);
  border: 1px solid #E5E7EB;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1), 0 1px 2px rgba(0, 0, 0, 0.06);
  min-height: 400px;
  opacity: 0;
  animation: fadeInUp 0.6s ease-out forwards;
  backdrop-filter: blur(10px);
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
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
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

/* 信用等级标签 */
.credit {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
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
</style>