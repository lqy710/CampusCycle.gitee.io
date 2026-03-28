<template>
  <div class="product-list">
    <!-- 筛选结果头部 -->
    <div class="product-list-header">
      <h3>商品列表</h3>
      <div class="result-info">
        <span v-if="total > 0">共 {{ total }} 件商品</span>
        <span v-else>暂无商品</span>
      </div>
    </div>
    
    <!-- 商品卡片 -->
    <div class="product-cards" v-if="products.length > 0">
      <el-card
        v-for="product in products"
        :key="product.id"
        :body-style="{ padding: '0px' }"
        class="product-card"
      >
        <div class="product-image">
          <img
            :src="product.images && product.images.length > 0 ? product.images[0] : '/default-product.jpg'"
            :alt="product.name"
            @error="handleImageError"
          />
          <!-- 状态标签 -->
          <div class="status-tag" :class="getStatusClass(product.status)">
            {{ getStatusText(product.status) }}
          </div>
          <!-- 收藏按钮 -->
          <el-button
            class="favorite-button"
            :class="{ active: favoriteStore.isFavorited(product.id) }"
            @click.stop="toggleFavorite(product.id)"
            size="small"
          >
            <StarFilled v-if="favoriteStore.isFavorited(product.id)" />
            <Star v-else />
          </el-button>
        </div>
        <div class="product-info">
          <h4 class="product-name">{{ product.name }}</h4>
          <div class="product-price">￥{{ product.price }}</div>
          <div class="product-meta">
            <span class="product-degree">{{ product.newDegree }}</span>
            <span class="product-campus">{{ product.campusName || '未知校区' }}</span>
          </div>
          <div class="product-seller">
            <span class="seller-name">{{ product.userName }}</span>
            <span class="seller-type">{{ product.sellerType || '个人卖家' }}</span>
          </div>
          <el-button
            type="primary"
            size="small"
            class="view-detail-btn"
            @click="viewProductDetail(product.id)"
          >
            查看详情
          </el-button>
        </div>
      </el-card>
    </div>
    
    <!-- 空状态 -->
    <div class="empty-state" v-else>
      <el-empty description="暂无符合条件的商品" />
    </div>
    
    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import { useProductStore } from '../stores/product'
import { useFavoriteStore } from '../stores/favorite'
import useUserStore from '../stores/user'

const router = useRouter()
const productStore = useProductStore()
const favoriteStore = useFavoriteStore()
const userStore = useUserStore()

const currentPage = ref(1)
const pageSize = ref(10)

const products = computed(() => productStore.filterResults || [])
const total = computed(() => {
  return products.value.length
})

const viewProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const handleImageError = (event) => {
  event.target.src = '/default-product.jpg'
}

const handleSizeChange = (size) => {
  pageSize.value = size
  productStore.setFilterParams({ page: 1, size })
  productStore.loadFilteredProducts()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  productStore.setFilterParams({ page })
  productStore.loadFilteredProducts()
}

const toggleFavorite = async (productId) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const success = await favoriteStore.toggleFavorite(productId)
    if (success) {
      ElMessage.success(favoriteStore.isFavorited(productId) ? '已取消收藏' : '已收藏')
    }
  } catch (error) {
    ElMessage.error('操作失败，请重试')
  }
}

const getStatusClass = (status) => {
  const statusMap = {
    1: 'status-available',
    2: 'status-reserved',
    3: 'status-transacting',
    4: 'status-sold',
    5: 'status-offline'
  }
  return statusMap[status] || 'status-pending'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待审核',
    1: '在售中',
    2: '已预订',
    3: '交易中',
    4: '已售出',
    5: '已下架',
    '-1': '审核拒绝'
  }
  return statusMap[status] || '未知'
}

onMounted(() => {
  if (userStore.isLoggedIn) {
    favoriteStore.initFavorites()
  }
})

watch(
  () => productStore.filterParams,
  (newParams) => {
    currentPage.value = newParams.page || 1
    pageSize.value = newParams.size || 10
  },
  { deep: true }
)
</script>

<style scoped>
.product-list {
  background-color: #ffffff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.product-list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.product-list-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.result-info {
  font-size: 14px;
  color: #606266;
}

.product-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.product-card {
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image {
  height: 200px;
  overflow: hidden;
  position: relative;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.favorite-button {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.8);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 10;
}

.favorite-button:hover {
  background-color: rgba(255, 255, 255, 1);
  transform: scale(1.1);
}

.favorite-button.active {
  background-color: #f56c6c;
  color: white;
}

.favorite-button.active:hover {
  background-color: #f78989;
}

.status-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
  z-index: 5;
}

.status-available {
  background-color: rgba(103, 194, 58, 0.9);
  color: white;
}

.status-reserved {
  background-color: rgba(230, 162, 60, 0.9);
  color: white;
}

.status-transacting {
  background-color: rgba(64, 158, 255, 0.9);
  color: white;
}

.status-sold {
  background-color: rgba(144, 147, 153, 0.9);
  color: white;
}

.status-offline {
  background-color: rgba(144, 147, 153, 0.9);
  color: white;
}

.status-pending {
  background-color: rgba(144, 147, 153, 0.9);
  color: white;
}

.product-info {
  padding: 15px;
}

.product-name {
  margin: 0 0 10px 0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 18px;
  font-weight: 600;
  color: #f56c6c;
  margin-bottom: 10px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 12px;
  color: #909399;
}

.product-degree {
  background-color: #f0f9eb;
  color: #67c23a;
  padding: 2px 8px;
  border-radius: 10px;
}

.product-campus {
  background-color: #ecf5ff;
  color: #409eff;
  padding: 2px 8px;
  border-radius: 10px;
}

.product-seller {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 12px;
  color: #909399;
}

.seller-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.seller-type {
  background-color: #fafafa;
  padding: 2px 6px;
  border-radius: 8px;
}

.view-detail-btn {
  width: 100%;
  margin-top: 10px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

@media (max-width: 768px) {
  .product-cards {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  }
}

@media (max-width: 480px) {
  .product-cards {
    grid-template-columns: 1fr;
  }
}
</style>
