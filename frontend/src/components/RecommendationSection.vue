<template>
  <div class="recommendation-section">
    <div class="section-header">
      <h3 class="section-title">
        <el-icon><component :is="iconComponent" /></el-icon>
        {{ title }}
      </h3>
      <div class="section-actions">
        <el-button 
          v-if="showRefresh" 
          text 
          type="primary" 
          @click="loadRecommendations"
          :loading="loading"
        >
          <el-icon><Refresh /></el-icon>
          换一批
        </el-button>
        <router-link v-if="showMore" :to="moreLink" class="more-link">
          查看更多
          <el-icon><ArrowRight /></el-icon>
        </router-link>
      </div>
    </div>
    
    <div class="recommendation-content">
      <el-skeleton :rows="3" animated v-if="loading && products.length === 0">
        <template #template>
          <div class="skeleton-grid">
            <div v-for="i in skeletonCount" :key="i" class="skeleton-item">
              <el-skeleton-item variant="image" style="width: 100%; height: 120px;" />
              <el-skeleton-item variant="h3" style="width: 80%; margin-top: 12px;" />
              <el-skeleton-item variant="text" style="width: 60%; margin-top: 8px;" />
            </div>
          </div>
        </template>
      </el-skeleton>
      
      <el-empty v-else-if="products.length === 0" :description="emptyText" :image-size="60" />
      
      <div v-else class="products-grid" :class="gridClass">
        <div 
          v-for="product in products" 
          :key="product.id" 
          class="product-card"
          @click="goToProduct(product.id)"
        >
          <div class="product-image">
            <img :src="getProductImage(product)" :alt="product.name" />
            <div class="product-badge" v-if="product.originalPrice && product.originalPrice > product.price">
              降价
            </div>
            <div class="product-badge new" v-else-if="isNewProduct(product.createdAt)">
              新品
            </div>
          </div>
          <div class="product-info">
            <h4 class="product-name">{{ product.name }}</h4>
            <div class="product-price">
              <span class="current-price">¥{{ product.price }}</span>
              <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
                ¥{{ product.originalPrice }}
              </span>
            </div>
            <div class="product-meta">
              <span class="category">{{ product.categoryName }}</span>
              <span class="views">
                <el-icon><View /></el-icon>
                {{ product.viewCount || 0 }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Star, Refresh, ArrowRight, View, 
  Sunny, Timer, TrendCharts, Goods 
} from '@element-plus/icons-vue'
import axios from 'axios'

const props = defineProps({
  title: {
    type: String,
    default: '为你推荐'
  },
  type: {
    type: String,
    default: 'home',
    validator: (value) => [
      'home', 'personalized', 'hot', 'new', 'similar', 
      'price-drop', 'collaborative', 'view-history', 
      'favorite-history', 'purchase-history'
    ].includes(value)
  },
  productId: {
    type: Number,
    default: null
  },
  limit: {
    type: Number,
    default: 8
  },
  showRefresh: {
    type: Boolean,
    default: true
  },
  showMore: {
    type: Boolean,
    default: false
  },
  moreLink: {
    type: String,
    default: '/products'
  },
  columns: {
    type: Number,
    default: 4
  }
})

const router = useRouter()
const products = ref([])
const loading = ref(false)

const skeletonCount = computed(() => props.limit > 4 ? 4 : props.limit)

const gridClass = computed(() => `columns-${props.columns}`)

const iconComponent = computed(() => {
  const iconMap = {
    'home': Star,
    'personalized': Star,
    'hot': Sunny,
    'new': Timer,
    'similar': Goods,
    'price-drop': TrendCharts,
    'collaborative': TrendCharts,
    'view-history': View,
    'favorite-history': Star,
    'purchase-history': Goods
  }
  return iconMap[props.type] || Star
})

const emptyText = computed(() => {
  const textMap = {
    'home': '暂无推荐商品',
    'personalized': '暂无个性化推荐',
    'hot': '暂无热门商品',
    'new': '暂无新品上架',
    'similar': '暂无相似商品',
    'price-drop': '暂无降价商品',
    'collaborative': '暂无协同推荐',
    'view-history': '暂无浏览历史推荐',
    'favorite-history': '暂无收藏历史推荐',
    'purchase-history': '暂无购买历史推荐'
  }
  return textMap[props.type] || '暂无推荐商品'
})

const apiEndpoint = computed(() => {
  const endpointMap = {
    'home': '/recommend/home',
    'personalized': '/recommend/personalized',
    'hot': '/recommend/hot',
    'new': '/recommend/new',
    'similar': `/recommend/similar/${props.productId}`,
    'price-drop': '/recommend/price-drop',
    'collaborative': '/recommend/collaborative',
    'view-history': '/recommend/view-history',
    'favorite-history': '/recommend/favorite-history',
    'purchase-history': '/recommend/purchase-history'
  }
  return endpointMap[props.type] || '/recommend/home'
})

const getProductImage = (product) => {
  if (!product) return ''
  
  let productImage = ''
  
  if (product.images) {
    if (typeof product.images === 'string') {
      try {
        const imagesArray = JSON.parse(product.images)
        if (Array.isArray(imagesArray) && imagesArray.length > 0) {
          productImage = imagesArray[0]
        }
      } catch (e) {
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
      productImage = productImage.replace('http://localhost:8880', 'http://localhost:8083')
      if (!productImage.startsWith('/')) {
        productImage = '/' + productImage
      }
    }
  }
  
  return productImage
}

const isNewProduct = (createdAt) => {
  if (!createdAt) return false
  const now = new Date()
  const created = new Date(createdAt)
  const diffDays = (now - created) / (1000 * 60 * 60 * 24)
  return diffDays <= 7
}

const loadRecommendations = async () => {
  loading.value = true
  try {
    const params = { limit: props.limit }
    const response = await axios.get(apiEndpoint.value, { params })
    
    // 由于axios拦截器已经解包了数据，response直接就是数据
    if (response) {
      if (Array.isArray(response)) {
        // 热门、新品、降价等返回List的API
        products.value = response
      } else if (response.list) {
        // 分页数据格式
        products.value = response.list
      } else if (response.data) {
        // 兼容其他格式
        if (Array.isArray(response.data)) {
          products.value = response.data
        } else if (response.data.list) {
          products.value = response.data.list
        }
      }
    }
  } catch (error) {
    console.error('加载推荐商品失败:', error)
    products.value = []
  } finally {
    loading.value = false
  }
}

const goToProduct = (productId) => {
  router.push(`/product/${productId}`)
}

watch(() => props.productId, () => {
  if (props.type === 'similar' && props.productId) {
    loadRecommendations()
  }
})

watch(() => props.type, () => {
  loadRecommendations()
})

onMounted(() => {
  loadRecommendations()
})
</script>

<style scoped>
.recommendation-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 122, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(255, 122, 0, 0.15);
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.section-title .el-icon {
  color: #ff7a00;
  font-size: 20px;
}

.section-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.more-link {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #ff7a00;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.more-link:hover {
  color: #e66a00;
}

.skeleton-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.skeleton-item {
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.products-grid {
  display: grid;
  gap: 16px;
}

.products-grid.columns-4 {
  grid-template-columns: repeat(4, 1fr);
}

.products-grid.columns-3 {
  grid-template-columns: repeat(3, 1fr);
}

.products-grid.columns-2 {
  grid-template-columns: repeat(2, 1fr);
}

.products-grid.columns-5 {
  grid-template-columns: repeat(5, 1fr);
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #ebeef5;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.15);
  border-color: rgba(255, 122, 0, 0.3);
}

.product-image {
  position: relative;
  width: 100%;
  height: 140px;
  overflow: hidden;
  background: #f5f7fa;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.08);
}

.product-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 11px;
  font-weight: 600;
  padding: 3px 8px;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(255, 122, 0, 0.3);
}

.product-badge.new {
  background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
  box-shadow: 0 2px 6px rgba(103, 194, 58, 0.3);
}

.product-info {
  padding: 12px;
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 8px;
}

.current-price {
  font-size: 18px;
  font-weight: 700;
  color: #ff7a00;
}

.original-price {
  font-size: 12px;
  color: #909399;
  text-decoration: line-through;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
}

.category {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
  padding: 2px 8px;
  border-radius: 10px;
}

.views {
  display: flex;
  align-items: center;
  gap: 4px;
}

@media (max-width: 1200px) {
  .products-grid.columns-4,
  .products-grid.columns-5 {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .products-grid.columns-4,
  .products-grid.columns-5,
  .products-grid.columns-3 {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
}

@media (max-width: 480px) {
  .products-grid.columns-4,
  .products-grid.columns-5,
  .products-grid.columns-3,
  .products-grid.columns-2 {
    grid-template-columns: 1fr;
  }
}
</style>
