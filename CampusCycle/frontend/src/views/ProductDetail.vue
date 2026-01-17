<template>
  <div class="product-detail">
    <el-skeleton :rows="8" animated v-if="loading"></el-skeleton>
    
    <div v-else-if="product" class="product-info">
      <!-- 面包屑导航 -->
      <div class="breadcrumb">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item><a href="/">首页</a></el-breadcrumb-item>
          <el-breadcrumb-item><a href="/search">商品分类</a></el-breadcrumb-item>
          <el-breadcrumb-item>{{ product.categoryName }}</el-breadcrumb-item>
          <el-breadcrumb-item class="current">{{ product.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      
      <!-- 主内容区域 -->
      <div class="main-content">
        <!-- 媒体展示区 -->
        <div class="media-section">
          <!-- 主图展示 -->
          <div 
            class="main-image-container"
            @mouseenter="pauseAutoPlay"
            @mouseleave="startAutoPlay"
          >
            <el-image
              :src="currentImage"
              fit="contain"
              lazy
              :fallback="''"
              :unoptimized="true"
              class="main-image"
            ></el-image>
            
            <!-- 左右导航按钮 -->
            <button 
              class="nav-button prev-button" 
              @click="prevImage"
              v-show="images.length > 1"
            >
              <span class="arrow-icon">&lt;</span>
            </button>
            <button 
              class="nav-button next-button" 
              @click="nextImage"
              v-show="images.length > 1"
            >
              <span class="arrow-icon">&gt;</span>
            </button>
            
            <!-- 图片指示器 -->
            <div class="image-indicator">
              <span class="indicator-text">{{ currentImageIndex + 1 }}/{{ images.length }}</span>
            </div>
            
            <!-- 右上角圆形指示器 -->
            <div class="top-indicator">
              <span class="indicator-dot" 
                    v-for="(image, index) in images" 
                    :key="index"
                    :class="{ active: index === currentImageIndex }"
                    @click="currentImageIndex = index">
              </span>
            </div>
            
            <!-- 轮播控制按钮 -->
            <button 
              class="carousel-control" 
              @click="toggleAutoPlay"
              v-show="images.length > 1"
            >
              <VideoPause v-if="isAutoPlaying" />
              <VideoPlay v-else />
            </button>
          </div>
          
          <!-- 缩略图导航 -->
          <div class="thumbnail-container">
            <div
              v-for="(image, index) in images"
              :key="index"
              class="thumbnail-item"
              :class="{ active: index === currentImageIndex }"
              @click="currentImageIndex = index"
            >
              <el-image
                :src="image"
                fit="cover"
                lazy
                :fallback="''"
                :unoptimized="true"
                class="thumbnail"
              ></el-image>
              <div class="thumbnail-overlay">
                <Check v-if="index === currentImageIndex" style="color: white; font-size: 16px;" />
              </div>
            </div>
          </div>
        </div>
        
        <!-- 商品信息区 -->
        <div class="info-section">
          <!-- 商品标题 -->
          <div class="product-title">
            <h1>{{ product.title }}</h1>
          </div>
          
          <!-- 价格区域 -->
          <div class="price-section">
            <div class="current-price">¥{{ product.price }}</div>
            <!-- 原价和折扣标签（如果有） -->
            <div v-if="product.originalPrice && product.originalPrice > product.price" class="price-info">
              <span class="original-price">¥{{ product.originalPrice }}</span>
              <el-tag type="danger" size="small" class="discount-tag">
                {{ Math.round((1 - product.price / product.originalPrice) * 100) }}% OFF
              </el-tag>
            </div>
          </div>
          
          <!-- 库存状态 -->
          <div class="stock-status">
            <el-tag :type="stockStatus.type" :effect="'dark'" class="stock-tag">
              <template #icon>
                <component :is="stockStatus.icon"></component>
              </template>
              {{ stockStatus.text }}
            </el-tag>
          </div>
          
          <!-- 商品描述 -->
          <div class="product-description">
            <p>{{ product.description }}</p>
          </div>
          
          <!-- 操作按钮区域 -->
          <div class="action-buttons">
            <el-button
              type="primary"
              size="large"
              @click="showTransactionDialog = true"
              :disabled="!userStore.isLoggedIn || product.status !== 1"
              class="primary-btn"
            >
              立即购买
            </el-button>
            <el-button
              type="info"
              size="large"
              @click="addToCart"
              :disabled="!userStore.isLoggedIn || product.status !== 1"
              class="secondary-btn"
            >
              加入购物车
            </el-button>
            <div class="action-icons">
              <el-button
                link
                @click="toggleFavorite"
                class="favorite-btn"
                :class="{ active: isFavorite }"
              >
                <StarFilled v-if="isFavorite" />
                <Star v-else />
              </el-button>
              <el-button
                link
                @click="shareProduct"
                class="share-btn"
              >
                <Share />
              </el-button>
            </div>
          </div>
          
          <!-- 卖家信息卡片 -->
          <div class="seller-card">
            <div class="seller-header">
              <div class="seller-avatar" @click="goToUserProfile(product.userId)">
                {{ product.userName.charAt(0).toUpperCase() }}
              </div>
              <div class="seller-info">
                <div class="seller-name" @click="goToUserProfile(product.userId)">{{ product.userName }}</div>
                <div class="seller-rating">
                  <el-rate v-model="sellerRating" disabled></el-rate>
                </div>
              </div>
            </div>
            <div class="seller-stats">
              <div class="stat-item">
                <div class="stat-number">{{ sellerInfo?.productCount || 0 }}</div>
                <div class="stat-label">商品数</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ ((sellerInfo?.averageRating || 0) * 20).toFixed(1) }}%</div>
                <div class="stat-label">好评率</div>
              </div>
              <div class="stat-item">
                <div class="stat-number">{{ sellerInfo?.fanCount || 0 }}</div>
                <div class="stat-label">粉丝</div>
              </div>
            </div>
            <el-button
              link
              @click="sendMessage"
              :disabled="!userStore.isLoggedIn"
              class="contact-seller-btn"
            >
              联系卖家
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 交易对话框 -->
      <el-dialog
        v-model="showTransactionDialog"
        title="发起交易"
        width="500px"
        :before-close="handleDialogClose"
        @open="onDialogOpen"
      >
        <el-form
          ref="transactionFormRef"
          :model="transactionForm"
          :rules="transactionRules"
          label-width="120px"
        >
          <el-form-item label="商品名称" prop="productName">
            <el-input v-model="transactionForm.productName" disabled></el-input>
          </el-form-item>
          <el-form-item label="商品价格" prop="price">
            <el-input v-model="transactionForm.price" disabled></el-input>
          </el-form-item>
          <el-form-item label="交易方式" prop="deliveryMethod">
            <el-select v-model="transactionForm.deliveryMethod" placeholder="请选择交易方式">
              <el-option label="当面交易" :value="1"></el-option>
              <el-option label="快递配送" :value="2"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="交易地点/地址" prop="deliveryAddress">
            <el-input v-model="transactionForm.deliveryAddress" placeholder="请输入交易地点或地址"></el-input>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input
                v-model="transactionForm.remark"
                type="textarea"
                :rows="3"
                placeholder="请输入备注信息（可选）"
              ></el-input>
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="handleDialogClose">取消</el-button>
            <el-button type="primary" @click="submitTransaction" :loading="submitting">确认交易</el-button>
          </span>
        </template>
      </el-dialog>
      
      <!-- 商品详情选项卡 -->
      <div class="product-tabs">
        <div class="tabs-navigation">
          <div
            v-for="tab in tabs"
            :key="tab.name"
            class="tab-item"
            :class="{ active: activeTab === tab.name }"
            @click="activeTab = tab.name"
          >
            {{ tab.label }}
            <div v-if="activeTab === tab.name" class="active-indicator"></div>
          </div>
        </div>
        
        <div class="tabs-content">
          <!-- 商品详情 -->
          <div v-if="activeTab === 'detail'" class="tab-detail">
            <div class="detail-content">
              <h3>商品描述</h3>
              <p>{{ product.description }}</p>
              <!-- 示例图片，实际应从产品数据中获取 -->
              <div class="detail-images">
                <el-image
                  :src="currentImage"
                  fit="contain"
                  lazy
                  :fallback="''"
                  :unoptimized="true"
                  class="detail-image"
                ></el-image>
              </div>
            </div>
          </div>
          
          <!-- 规格参数 -->
          <div v-else-if="activeTab === 'specs'" class="tab-specs">
            <div class="price-suggestion-section">
              <el-button 
                type="primary" 
                @click="getSuggestedPrice" 
                :loading="loading"
                class="suggest-price-btn"
              >
                查看定价推荐
              </el-button>
              
              <div v-if="showSuggestedPrice && suggestedPrice" class="suggested-price-card">
                <h3>AI定价推荐</h3>
                <div class="suggested-price">
                  <span class="label">推荐价格：</span>
                  <span class="value">¥{{ suggestedPrice.suggestedPrice }}</span>
                </div>
                <div class="price-range">
                  <span class="label">价格区间：</span>
                  <span class="value">¥{{ suggestedPrice.priceRangeMin }} - ¥{{ suggestedPrice.priceRangeMax }}</span>
                </div>
                <div class="confidence">
                  <span class="label">置信度：</span>
                  <span class="value">{{ (suggestedPrice.confidence * 100).toFixed(0) }}%</span>
                </div>
                <div class="factors">
                  <span class="label">影响因素：</span>
                  <span class="value">
                    <el-tag 
                      v-for="factor in suggestedPrice.factors" 
                      :key="factor" 
                      size="small"
                      effect="light"
                    >
                      {{ factor === 'market_demand' ? '市场需求' : factor === 'depreciation' ? '折旧率' : factor === 'condition' ? '新旧程度' : factor === 'urgency' ? '急于出手' : factor === 'scarcity' ? '稀缺性' : factor }}
                    </el-tag>
                  </span>
                </div>
                <div class="reason" v-if="suggestedPrice.reason">
                  <span class="label">定价理由：</span>
                  <span class="value">{{ suggestedPrice.reason }}</span>
                </div>
              </div>
            </div>
            
            <table class="specs-table">
              <thead>
                <tr>
                  <th>参数名称</th>
                  <th>参数值</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td>商品编号</td>
                  <td>{{ product.id }}</td>
                </tr>
                <tr>
                  <td>分类</td>
                  <td>{{ product.categoryName }}</td>
                </tr>
                <tr>
                  <td>当前价格</td>
                  <td>¥{{ product.price }}</td>
                </tr>
                <tr v-if="showSuggestedPrice && suggestedPrice">
                  <td>AI推荐价格</td>
                  <td>¥{{ suggestedPrice.suggestedPrice }}</td>
                </tr>
                <tr>
                  <td>新旧程度</td>
                  <td>{{ product.newDegree || '未设置' }}</td>
                </tr>
                <tr>
                  <td>发布时间</td>
                  <td>{{ formatDate(product.createdAt) }}</td>
                </tr>
                <tr>
                  <td>浏览量</td>
                  <td>{{ product.viewCount || 0 }}</td>
                </tr>
                <tr>
                  <td>状态</td>
                  <td>{{ product.status === 1 ? '可交易' : product.status === 0 ? '待审核' : '已售出' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          
          <!-- 用户评价 -->
          <div v-else-if="activeTab === 'reviews'" class="tab-reviews">
            <!-- 评价统计概览 -->
            <div class="reviews-overview">
              <div class="average-score">
                <div class="score-number">{{ calculateAverageRating() }}</div>
                <div class="score-label">综合评分</div>
              </div>
              <div class="rating-distribution">
                <div v-for="i in 5" :key="i" class="rating-item">
                  <span class="rating-star">{{ i }}星</span>
                  <div class="rating-bar">
                    <div class="rating-progress" :style="{ width: `${getRatingPercentage(i)}%` }"></div>
                  </div>
                  <span class="rating-count">{{ getRatingCount(i) }}</span>
                </div>
              </div>
            </div>
            
            <!-- 评价提交表单 -->
            <el-card v-if="showReviewForm" class="review-form-card">
              <div class="review-form">
                <div class="form-item">
                  <label>评分：</label>
                  <el-rate v-model="reviewRating" show-score></el-rate>
                </div>
                <div class="form-item">
                  <label>评价内容：</label>
                  <el-input
                    v-model="reviewContent"
                    type="textarea"
                    :rows="4"
                    placeholder="请填写您对该商品的评价"
                  ></el-input>
                </div>
                <div class="form-actions">
                  <el-button @click="showReviewForm = false">取消</el-button>
                  <el-button type="primary" @click="submitReview">提交评价</el-button>
                </div>
              </div>
            </el-card>
            
            <!-- 写评价按钮 -->
            <div v-else-if="canReview" class="write-review-btn-container">
              <el-button type="primary" @click="showReviewForm = true">
                写评价
              </el-button>
            </div>
            
            <!-- 评价列表 -->
            <div class="reviews-list">
              <el-skeleton :rows="3" animated v-if="reviewsLoading"></el-skeleton>
              <div v-else-if="reviews && reviews.length > 0" class="reviews">
                <div
                  v-for="review in reviews"
                  :key="review.id"
                  class="review-item"
                >
                  <div class="review-header">
                    <div class="reviewer-info">
                    <span class="reviewer-avatar" @click="goToUserProfile(review.reviewerId)">
                      {{ review.reviewerName.charAt(0).toUpperCase() }}
                    </span>
                    <span class="reviewer-name" @click="goToUserProfile(review.reviewerId)">
                      {{ review.reviewerName }}
                    </span>
                    <span class="review-date">{{ formatDate(review.createdAt) }}</span>
                  </div>
                    <el-rate
                      v-model="review.rating"
                      disabled
                    ></el-rate>
                  </div>
                  <div class="review-content">{{ review.content }}</div>
                </div>
              </div>
              <div v-else class="no-reviews">
                <el-empty description="暂无评价，快来成为第一个评价的人吧"></el-empty>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 相关推荐 -->
      <div class="related-products">
        <h2>相关推荐</h2>
        <div class="related-product-grid">
          <div
            v-for="relatedProduct in relatedProducts"
            :key="relatedProduct.id"
            class="related-product-card"
            @click="goToProductDetail(relatedProduct.id)"
          >
            <div class="related-product-image">
              <img
                :src="relatedProduct.image ? (relatedProduct.image.startsWith('http') ? relatedProduct.image : `http://localhost:8080${relatedProduct.image}`) : ''"
                alt="商品图片"
                class="related-product-img"
                @error="handleImageError"
              >
            </div>
            <div class="related-product-info">
              <div class="related-product-title">{{ relatedProduct.name || relatedProduct.title }}</div>
              <div class="related-product-price">¥{{ relatedProduct.price }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 移动端固定操作按钮 -->
      <div class="mobile-action-buttons">
        <el-button
          type="primary"
          size="large"
          @click="showTransactionDialog = true"
          :disabled="!userStore.isLoggedIn || product.status !== 1"
          class="mobile-primary-btn"
        >
          立即购买
        </el-button>
        <el-button
          type="info"
          size="large"
          @click="addToCart"
          :disabled="!userStore.isLoggedIn || product.status !== 1"
          class="mobile-secondary-btn"
        >
          加入购物车
        </el-button>
      </div>
    </div>
    
    <div v-else class="empty">
      <el-empty description="产品不存在或已删除"></el-empty>
      <el-button type="primary" @click="goToHome">返回首页</el-button>
    </div>
  </div>
  
  <!-- 商品分享选择对话框 -->
  <el-dialog
    v-model="showShareDialog"
    title="请选择要咨询的商品"
    width="90%"
    :before-close="() => showShareDialog = false"
  >
    <div class="share-product-list">
      <!-- 当前商品 -->
      <div class="share-product-item">
        <div class="product-info">
          <el-image
            :src="currentImage"
            fit="cover"
            lazy
            :fallback="''"
            :unoptimized="true"
            class="product-image"
          ></el-image>
          <div class="product-details">
            <div class="product-title">{{ product.title }}</div>
            <div class="product-price">¥{{ product.price }}</div>
          </div>
        </div>
        <div class="product-actions">
          <el-button size="small" type="info" @click="sendShareMessage(product)">
            选择规格
          </el-button>
          <el-button size="small" type="primary" @click="sendShareMessage(product)">
            发送
          </el-button>
        </div>
      </div>
      
      <!-- 相关商品 -->
      <div v-if="relatedProducts.length > 0" class="other-products">
        <h3>本店其他商品</h3>
        <div 
          v-for="relatedProduct in relatedProducts" 
          :key="relatedProduct.id" 
          class="share-product-item"
        >
          <div class="product-info">
            <el-image
              :src="relatedProduct.image ? (relatedProduct.image.startsWith('http') ? relatedProduct.image : `http://localhost:8080${relatedProduct.image}`) : ''"
              fit="cover"
              lazy
              :fallback="''"
              :unoptimized="true"
              class="product-image"
              @error="$event.target.src='https://via.placeholder.com/100x100?text=No+Image'"
            ></el-image>
            <div class="product-details">
              <div class="product-title">{{ relatedProduct.name || relatedProduct.title }}</div>
              <div class="product-price">¥{{ relatedProduct.price }}</div>
            </div>
          </div>
          <div class="product-actions">
            <el-button size="small" type="info" @click="sendShareMessage(relatedProduct)">
              选择规格
            </el-button>
            <el-button size="small" type="primary" @click="sendShareMessage(relatedProduct)">
              发送
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted, reactive, computed, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElRate, ElForm } from 'element-plus'
import { VideoPause, VideoPlay, Check, Star, StarFilled, Share, CircleCheck, CircleClose, Warning } from '@element-plus/icons-vue'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'
import * as reviewApi from '../api/reviews'
import * as transactionApi from '../api/transactions'
import * as userApi from '../api/user'
import * as messageApi from '../api/messages'

const route = useRoute()
const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()

// 数据
const productId = ref(route.params.id)
const product = ref(null)
const relatedProducts = ref([])
const loading = ref(false)
const sellerInfo = ref(null)

// 媒体展示相关
const currentImageIndex = ref(0)
const images = ref([])
const currentImage = computed(() => {
  if (images.value.length === 0) return ''
  return images.value[currentImageIndex.value]
})

// 轮播相关
const isAutoPlaying = ref(false)
const autoPlayTimer = ref(null)
const AUTO_PLAY_INTERVAL = 3000

// 轮播方法
const nextImage = () => {
  if (images.value.length <= 1) return
  currentImageIndex.value = (currentImageIndex.value + 1) % images.value.length
}

const prevImage = () => {
  if (images.value.length <= 1) return
  currentImageIndex.value = currentImageIndex.value === 0 ? images.value.length - 1 : currentImageIndex.value - 1
}

const startAutoPlay = () => {
  if (images.value.length <= 1 || isAutoPlaying.value) return
  isAutoPlaying.value = true
  autoPlayTimer.value = setInterval(() => {
    nextImage()
  }, AUTO_PLAY_INTERVAL)
}

const pauseAutoPlay = () => {
  if (autoPlayTimer.value) {
    clearInterval(autoPlayTimer.value)
    autoPlayTimer.value = null
  }
  isAutoPlaying.value = false
}

const toggleAutoPlay = () => {
  if (isAutoPlaying.value) {
    pauseAutoPlay()
  } else {
    startAutoPlay()
  }
}

// 商品状态相关
const stockStatus = computed(() => {
  if (product.value?.status === 1) {
    return {
      type: 'success',
      icon: 'CircleCheck',
      text: '有货'
    }
  } else if (product.value?.status === 2) {
    return {
      type: 'danger',
      icon: 'CircleClose',
      text: '已售出'
    }
  } else {
    return {
      type: 'warning',
      icon: 'Warning',
      text: '待审核'
    }
  }
})

// 操作相关
const isFavorite = ref(false)
const sellerRating = computed(() => {
  return sellerInfo.value?.averageRating || 0
})

// 评价相关
const reviews = ref([])
const reviewsLoading = ref(false)
const showReviewForm = ref(false)
const reviewRating = ref(5)
const reviewContent = ref('')
const canReview = ref(false)
const checkingReviewStatus = ref(false)

// 选项卡相关
const activeTab = ref('detail')

// 定价推荐相关
const suggestedPrice = ref(null)
const showSuggestedPrice = ref(false)

// 获取定价推荐
const getSuggestedPrice = async () => {
  try {
    const result = await productStore.getPriceSuggestion(productId.value)
    if (result) {
      suggestedPrice.value = result
      showSuggestedPrice.value = true
    }
  } catch (error) {
    ElMessage.error('获取定价推荐失败')
  }
}
const tabs = [
  { name: 'detail', label: '商品详情' },
  { name: 'specs', label: '规格参数' },
  { name: 'reviews', label: '用户评价' }
]

// 交易相关
const showTransactionDialog = ref(false)
const submitting = ref(false)
const transactionFormRef = ref(null)
const transactionForm = reactive({
  productName: '',
  price: '',
  deliveryMethod: '',
  deliveryAddress: '',
  remark: ''
})
const transactionRules = reactive({
  deliveryMethod: [
    { required: true, message: '请选择交易方式', trigger: 'change' }
  ],
  deliveryAddress: [
    { required: true, message: '请输入交易地点或地址', trigger: 'blur' }
  ]
})

// 方法
const loadProductDetail = async () => {
  loading.value = true
  
  try {
    const productData = await productStore.getProductById(productId.value)
    if (productData) {
      product.value = productData
      
      // 初始化图片数组
      if (productData.images && productData.images.length > 0) {
        // 支持多张图片
        images.value = productData.images.map(image => 
          image.startsWith('http') ? image : `http://localhost:8080${image}`
        )
      } else if (productData.image) {
        // 兼容单张图片
        const imageUrl = productData.image.startsWith('http') 
          ? productData.image 
          : productData.image.replace('http://localhost:8880', 'http://localhost:8080')
        images.value = [imageUrl]
      } else {
        images.value = []
      }
      
      // 加载卖家信息
      if (productData.userId) {
        try {
          const userData = await userApi.getUserById(productData.userId)
          sellerInfo.value = userData
        } catch (error) {
          console.error('加载卖家信息失败:', error)
        }
      }
      
      // 加载相关产品（这里简化处理，实际应该根据分类或其他条件获取）
      loadRelatedProducts()
      // 加载评价
      loadReviews()
      // 检查是否可以评价该商品
      checkCanReview()
    }
  } catch (error) {
    console.error('加载产品详情失败:', error)
    ElMessage.error('加载产品详情失败')
  } finally {
    loading.value = false
  }
}

const loadRelatedProducts = async () => {
  try {
    const response = await productStore.getProducts(1, 4)
    if (response) {
      // 过滤掉当前产品
      relatedProducts.value = response.list.filter(p => p.id !== product.value.id)
    }
  } catch (error) {
    console.error('加载相关产品失败:', error)
  }
}

// 交易相关方法
const handleDialogClose = () => {
  showTransactionDialog.value = false
  resetTransactionForm()
}

const resetTransactionForm = () => {
  if (transactionFormRef.value) {
    transactionFormRef.value.resetFields()
  }
  Object.assign(transactionForm, {
    productName: '',
    price: '',
    deliveryMethod: '',
    deliveryAddress: '',
    remark: ''
  })
}

const submitTransaction = async () => {
  if (!transactionFormRef.value) return
  
  await transactionFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await transactionApi.createTransaction(
          product.value.id,
          product.value.price,
          transactionForm.deliveryMethod,
          transactionForm.deliveryAddress,
          transactionForm.remark
        )
        ElMessage.success('交易发起成功')
        showTransactionDialog.value = false
        resetTransactionForm()
        // 刷新产品状态，可能已经变为不可交易
        loadProductDetail()
      } catch (error) {
        console.error('发起交易失败:', error)
        ElMessage.error('发起交易失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 监听交易对话框显示，初始化表单数据
const handleDialogOpen = () => {
  if (product.value) {
    transactionForm.productName = product.value.title
    transactionForm.price = product.value.price
  }
}

// 监听对话框显示事件
const onDialogOpen = () => {
  handleDialogOpen()
}

// 测试路由跳转功能
const testRouter = () => {
  console.log('测试路由跳转，router实例:', router)
  console.log('测试路由跳转，当前路径:', route.path)
  router.push('/product/1')
}

// 页面加载时测试
onMounted(() => {
  // 延迟测试，确保组件完全加载
  setTimeout(() => {
    console.log('组件已加载，测试相关推荐数据:', relatedProducts.value)
    if (relatedProducts.value.length > 0) {
      console.log('第一个相关推荐商品id:', relatedProducts.value[0].id)
    }
  }, 1000)
})

const sendMessage = () => {
  if (!userStore.isLoggedIn) {
    goToLogin()
    return
  }
  
  // 跳转到消息页面，使用userId和userName作为sellerId和sellerName
  router.push({
    path: '/messages',
    query: { sellerId: product.value.userId, sellerName: product.value.userName }
  })
}

const goToLogin = () => {
  router.push('/login')
}

const goToHome = () => {
  router.push('/')
}

const goToProductDetail = (id) => {
  console.log('点击了相关推荐，id:', id)
  // 使用$router确保路由实例可用
  if (router) {
    router.push(`/product/${id}`)
  } else {
    console.error('router实例不可用')
  }
}

const goToUserProfile = (userId) => {
  if (router) {
    router.push(`/user/${userId}`)
  } else {
    console.error('router实例不可用')
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString()
}

const handleImageError = (event) => {
  event.target.src = 'https://via.placeholder.com/400x400?text=No+Image'
}

// 操作相关方法
const addToCart = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  // 这里添加加入购物车的逻辑
  ElMessage.success('已加入购物车')
}

const toggleFavorite = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  isFavorite.value = !isFavorite.value
  ElMessage.success(isFavorite.value ? '已收藏' : '已取消收藏')
}

// 商品分享选择对话框
const showShareDialog = ref(false)
const shareProduct = () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  if (!product.value || !product.value.userId) {
    ElMessage.error('商品信息不完整')
    return
  }
  
  // 检查是否是自己的商品
  if (userStore.userInfo?.id === product.value.userId) {
    ElMessage.info('您不能分享自己发布的商品')
    return
  }
  
  // 显示商品分享选择对话框
  showShareDialog.value = true
}

// 发送商品分享消息
const sendShareMessage = async (selectedProduct) => {
  try {
    // 生成商品分享消息
    const productUrl = `${window.location.origin}/product/${selectedProduct.id}`
    const productImage = selectedProduct.images && selectedProduct.images.length > 0 
      ? selectedProduct.images[0] 
      : (selectedProduct.image || '')
    
    // 生成商品分享消息格式，便于消息组件识别和渲染
    // 使用 name || title 确保能正确获取商品名称
    const productName = selectedProduct.name || selectedProduct.title || '未命名商品'
    const messageContent = `商品分享:\n商品名称: ${productName}\n商品价格: ¥${selectedProduct.price}\n商品图片: ${productImage}\n商品链接: ${productUrl}`
    
    // 发送消息给商家
    await messageApi.sendMessage(product.value.userId, messageContent)
    
    ElMessage.success('商品已成功发送给商家')
    showShareDialog.value = false
  } catch (error) {
    console.error('分享商品失败:', error)
    ElMessage.error('分享商品失败，请稍后重试')
  }
}

// 检查用户是否可以评价该商品
const checkCanReview = async () => {
  if (!userStore.isLoggedIn) {
    canReview.value = false
    return
  }
  
  checkingReviewStatus.value = true
  try {
    // 获取用户的所有交易记录
    const response = await transactionApi.getTransactionList()
    const transactions = response.data || []
    
    // 检查是否有该商品的已完成交易（状态为2）
    canReview.value = transactions.some(transaction => {
      return transaction.productId === productId.value && transaction.status === 2
    })
  } catch (error) {
    console.error('检查评价权限失败:', error)
    canReview.value = false
  } finally {
    checkingReviewStatus.value = false
  }
}

// 评价相关方法
const loadReviews = async () => {
  reviewsLoading.value = true
  try {
    const response = await reviewApi.getProductReviews(productId.value)
    reviews.value = response // 响应拦截器已经直接返回数据，不需要访问response.data
  } catch (error) {
    console.error('加载评价失败:', error)
    ElMessage.error('加载评价失败')
  } finally {
    reviewsLoading.value = false
  }
}

const submitReview = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  if (!reviewContent.value.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  
  try {
    // 目前评价功能需要交易ID，但前端尚未实现交易流程
    // 因此暂时禁用评价提交功能
    ElMessage.info('评价功能需要先完成交易，交易功能正在开发中')
    showReviewForm.value = false
  } catch (error) {
    console.error('提交评价失败:', error)
    ElMessage.error('提交评价失败')
  }
}

// 评价统计相关方法
const calculateAverageRating = () => {
  if (!reviews.value || reviews.value.length === 0) return '0.0'
  const total = reviews.value.reduce((sum, review) => sum + review.rating, 0)
  return (total / reviews.value.length).toFixed(1)
}

const getRatingCount = (rating) => {
  if (!reviews.value) return 0
  return reviews.value.filter(review => Math.floor(review.rating) === rating).length
}

const getRatingPercentage = (rating) => {
  if (!reviews.value || reviews.value.length === 0) return 0
  const count = getRatingCount(rating)
  return Math.round((count / reviews.value.length) * 100)
}

// 生命周期
onMounted(() => {
  loadProductDetail()
  
  // 监听路由参数变化，重新加载数据
  const routeWatcher = watch(
    () => route.params.id,
    (newId) => {
      console.log('路由参数变化，新id:', newId)
      productId.value = newId
      loadProductDetail()
    }
  )
  
  // 清理监听器
  onBeforeUnmount(() => {
    routeWatcher()
    pauseAutoPlay()
  })
})

onBeforeUnmount(() => {
  pauseAutoPlay()
})
</script>

<style scoped>
/* 整体页面样式 */
.product-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  background-color: #FFFFFF;
  animation: fadeInRight 0.6s ease-out;
}

/* 页面过渡动画 */
@keyframes fadeInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.product-info {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 0;
  overflow: visible;
}

/* 面包屑导航 */
.breadcrumb {
  padding: 16px 24px;
  border-bottom: 1px solid #E5E7EB;
}

.breadcrumb .el-breadcrumb {
  font-size: 13px;
  color: #6B7280;
}

.breadcrumb .el-breadcrumb__item:last-child {
  color: #ff7a00;
  font-weight: 600;
}

/* 主内容区域 - 桌面端两栏布局 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 450px;
  gap: 40px;
  padding: 40px 24px;
  max-width: 1200px;
  margin: 0 auto;
}

/* 媒体展示区 */
.media-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 主图展示 */
.main-image-container {
  position: relative;
  width: 100%;
  aspect-ratio: 4/3;
  max-height: 600px;
  border-radius: 12px;
  overflow: hidden;
  background-color: #F9FAFB;
  display: flex;
  align-items: center;
  justify-content: center;
}

.main-image {
  width: 100%;
  height: auto;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.main-image-container:hover .main-image {
  transform: scale(1.05);
}

/* 导航按钮 */
.nav-button {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.3);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  transition: all 0.3s ease;
  z-index: 10;
  opacity: 0;
}

.nav-button:hover {
  opacity: 1;
  transform: translateY(-50%);
  background: rgba(0, 0, 0, 0.5);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}

.main-image-container:hover .nav-button {
  opacity: 0.6;
}

.nav-button:active {
  opacity: 1;
  transform: translateY(-50%);
  background: rgba(0, 0, 0, 0.7);
}

.prev-button {
  left: 10px;
}

.next-button {
  right: 10px;
}

.arrow-icon {
  font-size: 20px;
  font-weight: bold;
  color: white;
  line-height: 1;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

/* 轮播控制按钮 */
.carousel-control {
  position: absolute;
  top: 16px;
  left: 16px;
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.3);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  transition: all 0.3s ease;
  z-index: 10;
  opacity: 0.6;
  backdrop-filter: blur(4px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.carousel-control:hover {
  opacity: 0.9;
  transform: scale(1.05);
  background: rgba(0, 0, 0, 0.5);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.carousel-control:active {
  opacity: 1;
  transform: scale(1);
  background: rgba(0, 0, 0, 0.7);
}

.main-image-container:hover .carousel-control {
  opacity: 0.8;
}

/* 图片指示器 */
.image-indicator {
  position: absolute;
  bottom: 16px;
  right: 16px;
  background: rgba(0, 0, 0, 0.3);
  color: white;
  border: none;
  border-radius: 18px;
  padding: 6px 18px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(4px);
  opacity: 0.6;
  transition: all 0.3s ease;
}

.image-indicator:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
  opacity: 0.9;
  background: rgba(0, 0, 0, 0.5);
}

.main-image-container:hover .image-indicator {
  opacity: 0.8;
}

.indicator-text {
  color: white;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

/* 右上角圆形指示器 */
.top-indicator {
  position: absolute;
  top: 16px;
  right: 16px;
  display: flex;
  gap: 8px;
  opacity: 0.7;
  transition: all 0.3s ease;
}

.main-image-container:hover .top-indicator {
  opacity: 0.9;
}

.indicator-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.6);
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
}

.indicator-dot:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: scale(1.2);
}

.indicator-dot.active {
  background: #ff7a00;
  transform: scale(1.3);
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.3);
}

/* 缩略图导航 */
.thumbnail-container {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
}

.thumbnail-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 3px solid transparent;
  transition: all 0.3s ease;
  position: relative;
}

.thumbnail-item:hover {
  border-color: #D1D5DB;
  transform: translateY(-2px);
}

.thumbnail-item.active {
  border-color: #ff7a00;
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.2);
}

.thumbnail-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.thumbnail-item:hover .thumbnail-overlay {
  opacity: 1;
}

.thumbnail-item.active .thumbnail-overlay {
  opacity: 1;
  background: rgba(255, 122, 0, 0.5);
}

.thumbnail {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 商品信息区 */
.info-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
  overflow: visible;
}

/* 商品标题 */
.product-title h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1.4;
  margin: 0;
  word-break: break-word;
  overflow-wrap: break-word;
  white-space: normal;
  padding-right: 8px;
}

/* 价格区域 */
.price-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.current-price {
  font-size: 36px;
  font-weight: 800;
  color: #ff7a00;
  line-height: 1;
}

.price-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.original-price {
  font-size: 20px;
  color: #9CA3AF;
  text-decoration: line-through;
}

.discount-tag {
  background-color: #EF4444;
  color: white;
  border-radius: 4px;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 600;
}

/* 库存状态 */
.stock-status {
  margin-bottom: 8px;
}

.stock-tag {
  font-size: 14px;
  padding: 6px 12px;
}

/* 商品描述 */
.product-description {
  font-size: 16px;
  line-height: 1.6;
  color: #6B7280;
}

/* 操作按钮区域 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 18px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  box-sizing: border-box;
  overflow: visible;
}

.primary-btn, .secondary-btn {
  font-size: 16px;
  font-weight: 600;
  padding: 14px 28px;
  border-radius: 8px;
  transition: all 0.3s ease;
  width: 100%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
  box-sizing: border-box;
}

.primary-btn {
  background: linear-gradient(135deg, #ff7a00 0%, #e66a00 100%);
  color: white;
  border: none;
  margin-bottom: 2px;
}

.secondary-btn {
  border: 2px solid #ff7a00;
  color: #ff7a00;
  background: white;
}

.primary-btn:hover, .secondary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(255, 122, 0, 0.2);
}

.primary-btn:active, .secondary-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 6px rgba(255, 122, 0, 0.15);
}

.action-icons {
  display: flex;
  justify-content: space-around;
  gap: 24px;
  padding: 16px 0 8px;
  border-top: 1px dashed #e2e8f0;
  margin-top: 4px;
}

.favorite-btn, .share-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: white;
  border: 2px solid #E5E7EB;
  color: #4B5563;
  font-size: 24px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.favorite-btn :deep(svg), .share-btn :deep(svg) {
  font-size: 20px !important;
  color: currentColor;
  width: 20px;
  height: 20px;
  display: block;
}

.favorite-btn:hover, .share-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-color: #ff7a00;
  color: #ff7a00;
}

.favorite-btn.active {
  color: #EF4444;
  background: rgba(239, 68, 68, 0.1);
  border-color: #EF4444;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.2);
}

.favorite-btn.active:hover {
  color: #DC2626;
  border-color: #DC2626;
  background: rgba(220, 38, 38, 0.15);
}

/* 卖家信息卡片 */
.seller-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 18px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid #e2e8f0;
  margin-top: 20px;
  box-sizing: border-box;
  overflow: visible;
  width: 100%;
}

.seller-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.seller-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 26px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(255, 122, 0, 0.2);
}

.seller-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.seller-name {
  font-size: 19px;
  font-weight: 600;
  color: #1F2937;
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: 6px;
}

.seller-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  padding: 18px 0;
  border-top: 1px solid #f0f0f0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 12px 8px;
  background: #fafafa;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  transition: all 0.2s ease;
}

.stat-item:hover {
  background: #f8f8f8;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.stat-number {
  font-size: 22px;
  font-weight: 700;
  color: #ff7a00;
  line-height: 1;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 13px;
  color: #6B7280;
  margin-top: 2px;
}

.contact-seller-btn {
  background: white;
  border: 2px solid #4F46E5;
  color: #4F46E5;
  border-radius: 8px;
  padding: 12px 24px;
  font-size: 15px;
  font-weight: 600;
  transition: all 0.3s ease;
  align-self: center;
  width: 100%;
}

.contact-seller-btn:hover {
  background: #4F46E5;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.2);
}

/* 商品详情选项卡 */
.product-tabs {
  margin-top: 48px;
  border-top: 1px solid #E5E7EB;
}

.tabs-navigation {
  display: flex;
  border-bottom: 1px solid #E5E7EB;
  overflow-x: auto;
  white-space: nowrap;
}

.tab-item {
  padding: 16px 24px;
  font-size: 16px;
  color: #6B7280;
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
  font-weight: 500;
}

.tab-item:hover {
  color: #4F46E5;
}

.tab-item.active {
  color: #4F46E5;
  font-weight: 600;
}

.active-indicator {
  height: 3px;
  background: #4F46E5;
  border-radius: 3px;
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  transition: all 0.3s ease;
}

.tabs-content {
  padding: 32px 24px;
}

/* 商品详情选项卡内容 */
.tab-detail .detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.tab-detail h3 {
  font-size: 20px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.tab-detail p {
  font-size: 16px;
  line-height: 1.8;
  color: #374151;
  margin: 0;
}

/* 商品详情图片样式 */
.detail-images {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin: 24px 0;
}

.detail-image {
  width: 100%;
  max-width: 600px;
  height: 400px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin: 0 auto;
  object-fit: cover;
  background-color: #f5f5f5;
}

/* 定价推荐样式 */
.price-suggestion-section {
  margin-bottom: 32px;
  padding: 20px;
  background: #f8fafc;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.suggest-price-btn {
  margin-bottom: 16px;
}

.suggested-price-card {
  margin-top: 16px;
  padding: 24px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid #e2e8f0;
}

.suggested-price-card h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.suggested-price, .confidence, .factors {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.suggested-price .label, .confidence .label, .factors .label {
  width: 100px;
  font-weight: 500;
  color: #64748b;
}

.suggested-price .value {
  font-size: 24px;
  font-weight: 700;
  color: #ef4444;
}

.confidence .value {
  font-size: 18px;
  font-weight: 600;
  color: #10b981;
}

.factors .value {
  display: flex;
  gap: 8px;
}

.factors .value .el-tag {
  margin-right: 8px;
}

.price-range {
  margin-bottom: 16px;
  display: flex;
  align-items: center;
}

.price-range .label {
  width: 100px;
  font-weight: 500;
  color: #64748b;
}

.price-range .value {
  font-size: 16px;
  font-weight: 600;
  color: #6366f1;
}

.reason {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e2e8f0;
  display: flex;
  align-items: flex-start;
}

.reason .label {
  width: 100px;
  font-weight: 500;
  color: #64748b;
  flex-shrink: 0;
}

.reason .value {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
}

/* 规格参数表格 */
.specs-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.specs-table thead {
  background: #F9FAFB;
}

.specs-table th {
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  color: #1F2937;
  border: 1px solid #E5E7EB;
}

.specs-table td {
  padding: 12px 16px;
  border: 1px solid #E5E7EB;
  color: #374151;
}

.specs-table tbody tr:nth-child(odd) {
  background: #F9FAFB;
}

.specs-table tbody tr:nth-child(even) {
  background: #FFFFFF;
}

/* 评价选项卡内容 */
.tab-reviews {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.reviews-overview {
  display: flex;
  align-items: center;
  gap: 24px;
  background: #F9FAFB;
  padding: 20px;
  border-radius: 12px;
}

.average-score {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.score-number {
  font-size: 48px;
  font-weight: 700;
  color: #1F2937;
}

.score-label {
  font-size: 14px;
  color: #6B7280;
}

.rating-distribution {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rating-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.rating-star {
  font-size: 14px;
  color: #6B7280;
  width: 40px;
}

.rating-bar {
  flex: 1;
  height: 8px;
  background: #E5E7EB;
  border-radius: 4px;
  overflow: hidden;
}

.rating-progress {
  height: 100%;
  background: #4F46E5;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.rating-count {
  font-size: 14px;
  color: #6B7280;
  width: 30px;
  text-align: right;
}

.write-review-btn-container {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 24px;
}

.review-form-card {
  margin-bottom: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.review-form {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.review-form .form-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.review-form label {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.review-form .form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 10px;
}

.reviews-list {
  margin-top: 20px;
}

.review-item {
  border-bottom: 1px solid #E5E7EB;
  padding: 24px 0;
}

.review-item:last-child {
  border-bottom: none;
}

.reviewer-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #818CF8;
  color: white;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.reviewer-name {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
}

.review-date {
  color: #909399;
  font-size: 12px;
}

.review-content {
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
  margin-top: 8px;
}

.no-reviews {
  text-align: center;
  padding: 60px 0;
}

/* 相关推荐 */
.related-products {
  margin-top: 64px;
  padding: 0 24px;
}

.related-products h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1F2937;
  margin-bottom: 32px;
}

.related-product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.related-product-card {
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  width: 100%;
  height: 100%;
}

.related-product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.12);
}

.related-product-image {
  width: 100%;
  aspect-ratio: 1/1;
  overflow: hidden;
}

.related-product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.related-product-card:hover .related-product-image .related-product-img {
  transform: scale(1.05);
}

.related-product-info {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.related-product-title {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 40px;
}

.related-product-price {
  font-size: 16px;
  color: #4F46E5;
  font-weight: 700;
}

/* 移动端固定操作按钮 */
.mobile-action-buttons {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  width: 100%;
  background: white;
  padding: 16px;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.1);
  z-index: 100;
  gap: 12px;
}

.mobile-primary-btn, .mobile-secondary-btn {
  flex: 1;
  font-size: 16px;
  font-weight: 600;
  padding: 16px 32px;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.mobile-primary-btn {
  background: linear-gradient(135deg, #4F46E5 0%, #3730A3 100%);
  color: white;
  border: none;
}

.mobile-secondary-btn {
  border: 2px solid #4F46E5;
  color: #4F46E5;
  background: transparent;
}

/* 移动端响应式设计 */
@media (max-width: 768px) {
  .product-detail {
    padding: 20px 16px;
    animation: none;
  }
  
  .main-content {
    grid-template-columns: 1fr;
    gap: 24px;
    padding: 24px 16px;
  }
  
  .product-title h1 {
    font-size: 24px;
  }
  
  .current-price {
    font-size: 32px;
  }
  
  .related-product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  .mobile-action-buttons {
    display: flex;
  }
  
  /* 隐藏桌面端操作按钮，显示移动端固定按钮 */
  .action-buttons {
    display: none;
  }
  
  .reviews-overview {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }
  
  .average-score {
    align-items: flex-start;
  }
}

/* 空状态样式 */
.empty {
  text-align: center;
  padding: 50px 0;
}

/* 商品分享选择对话框样式 */
.share-product-list {
  padding: 16px 0;
}

.share-product-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  margin-bottom: 16px;
  background: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
}

.share-product-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

.share-product-item .product-info {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.share-product-item .product-image {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  object-fit: cover;
  border: 1px solid #e5e7eb;
  background: white;
}

.share-product-item .product-details {
  flex: 1;
  min-width: 0;
}

.share-product-item .product-title {
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 8px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.share-product-item .product-price {
  font-size: 16px;
  font-weight: 700;
  color: #ef4444;
}

.share-product-item .product-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.share-product-item .product-actions .el-button {
  padding: 8px 16px;
  font-size: 13px;
  border-radius: 6px;
}

.other-products {
  margin-top: 24px;
}

.other-products h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e5e7eb;
}
</style>