<template>
  <view class="product-detail-page" v-if="product">
    <!-- 商品图片轮播 -->
    <swiper 
      class="product-swiper" 
      :indicator-dots="images.length > 1" 
      :autoplay="false" 
      :circular="true"
      @change="onSwiperChange"
    >
      <swiper-item v-for="(image, index) in images" :key="index">
        <image 
          class="swiper-image" 
          :src="image" 
          mode="aspectFill"
          @click="previewImage(index)"
        />
      </swiper-item>
    </swiper>
    
    <!-- 图片指示器 -->
    <view class="image-indicator">
      <text class="indicator-text">{{ currentImageIndex + 1 }}/{{ images.length }}</text>
    </view>

    <!-- 商品信息 -->
    <view class="product-info-section">
      <!-- 商品标题 -->
      <text class="product-title">{{ product.name || product.title }}</text>
      
      <!-- 价格区域 -->
      <view class="price-section">
        <view class="price-main">
          <text class="price-symbol">¥</text>
          <text class="current-price">{{ product.price }}</text>
        </view>
        <text v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">¥{{ product.originalPrice }}</text>
        <view v-if="product.originalPrice && product.originalPrice > product.price" class="discount-tag">
          <text>{{ Math.round((1 - product.price / product.originalPrice) * 100) }}% OFF</text>
        </view>
      </view>

      <!-- 商品属性标签 -->
      <view class="product-tags">
        <view v-if="product.newDegree" class="product-tag">{{ product.newDegree }}</view>
        <view class="product-tag">{{ product.categoryName }}</view>
        <view v-if="product.viewCount" class="product-tag">{{ product.viewCount }} 浏览</view>
        <view v-if="product.favoriteCount" class="product-tag">{{ product.favoriteCount }} 收藏</view>
        <view class="product-tag">{{ formatDate(product.createdAt) }}发布</view>
      </view>

      <!-- 库存状态 -->
      <view class="stock-status">
        <view class="stock-tag" :class="stockStatusClass">
          <text>{{ stockStatusText }}</text>
        </view>
      </view>

      <!-- 操作按钮区域 -->
      <view class="action-buttons">
        <view class="main-actions">
          <!-- 在售状态 -->
          <template v-if="product.status === 1">
            <button
              type="primary"
              class="primary-btn"
              @click="handleReserve"
              :disabled="!userStore.isLoggedIn || product.userId === userStore.userInfo?.id"
            >
              预订商品
            </button>
            <button
              type="info"
              class="secondary-btn"
              @click="addToCart"
              :disabled="!userStore.isLoggedIn || product.userId === userStore.userInfo?.id"
            >
              加入购物车
            </button>
          </template>
          
          <!-- 已预订状态 -->
          <template v-else-if="product.status === 2">
            <button
              v-if="product.reservedBy === userStore.userInfo?.id"
              type="danger"
              class="primary-btn"
              @click="handleCancelReservation"
            >
              取消预订
            </button>
            <button
              v-else-if="product.userId === userStore.userInfo?.id"
              type="success"
              class="primary-btn"
              @click="handleConfirmTransaction"
            >
              确认交易
            </button>
            <button
              v-else
              type="info"
              class="secondary-btn"
              disabled
            >
              已被预订
            </button>
          </template>
          
          <!-- 交易中状态 -->
          <template v-else-if="product.status === 3">
            <button
              type="success"
              class="primary-btn"
              @click="handleCompleteTransaction"
              :disabled="!userStore.isLoggedIn || (product.reservedBy !== userStore.userInfo?.id && product.userId !== userStore.userInfo?.id)"
            >
              完成交易
            </button>
          </template>
          
          <!-- 已售出状态 -->
          <template v-else-if="product.status === 4">
            <button
              type="info"
              class="secondary-btn"
              disabled
            >
              已售出
            </button>
          </template>
        </view>
      </view>

      <!-- 卖家信息卡片 -->
      <view class="seller-card">
        <view class="seller-header">
          <view class="seller-avatar" @click="goToSellerProfile">
            <image v-if="sellerInfo?.avatar" :src="getUserAvatar(sellerInfo.avatar)" class="avatar-image" />
            <text v-else>{{ sellerInfo?.username?.charAt(0) || 'U' }}</text>
          </view>
          <view class="seller-info">
            <text class="seller-name" @click="goToSellerProfile">{{ sellerInfo?.username || '未知卖家' }}</text>
            <view class="seller-rating">
              <text class="rating-stars">
                <text v-for="i in 5" :key="i">
                  {{ i <= (sellerInfo?.rating || 5) ? '★' : '☆' }}
                </text>
              </text>
              <text class="rating-value">{{ (sellerInfo?.rating || 5).toFixed(1) }}</text>
            </view>
          </view>
          <button
            class="contact-seller-btn"
            @click="contactSeller"
            :disabled="!userStore.isLoggedIn"
          >
            联系卖家
          </button>
        </view>
        <view class="seller-stats">
          <view class="stat-item">
            <text class="stat-number">{{ sellerInfo?.productCount || 0 }}</text>
            <text class="stat-label">商品数</text>
          </view>
          <view class="stat-item">
            <text class="stat-number">{{ ((sellerInfo?.averageRating || 0) * 20).toFixed(1) }}%</text>
            <text class="stat-label">好评率</text>
          </view>
          <view class="stat-item">
            <text class="stat-number">{{ sellerInfo?.fanCount || 0 }}</text>
            <text class="stat-label">粉丝</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 商品详情选项卡 -->
    <view class="product-tabs">
      <view class="tabs-navigation">
        <view
          v-for="tab in tabs"
          :key="tab.name"
          class="tab-item"
          :class="{ active: activeTab === tab.name }"
          @click="activeTab = tab.name"
        >
          <text>{{ tab.label }}</text>
        </view>
      </view>
      
      <view class="tabs-content">
        <!-- 商品详情 -->
        <view v-if="activeTab === 'detail'" class="tab-detail">
          <view class="detail-content">
            <text class="detail-title">商品描述</text>
            <text class="description-text">{{ product.description || '暂无详细描述' }}</text>
            <!-- 商品图片 -->
            <view class="detail-images">
              <image
                v-for="(image, index) in images"
                :key="index"
                class="detail-image"
                :src="image"
                mode="aspectFit"
                @click="previewImage(index)"
              />
            </view>
          </view>
        </view>
        
        <!-- 规格参数 -->
        <view v-else-if="activeTab === 'specs'" class="tab-specs">
          <view class="price-suggestion-section">
            <button 
              class="suggest-price-btn" 
              @click="getSuggestedPrice" 
              :loading="loadingPriceSuggestion"
            >
              查看定价推荐
            </button>
            
            <view v-if="showSuggestedPrice && suggestedPrice" class="suggested-price-card">
              <text class="suggestion-title">AI定价推荐</text>
              <view class="suggested-price">
                <text class="label">推荐价格：</text>
                <text class="value">¥{{ suggestedPrice.suggestedPrice }}</text>
              </view>
              <view class="price-range">
                <text class="label">价格区间：</text>
                <text class="value">¥{{ suggestedPrice.priceRangeMin }} - ¥{{ suggestedPrice.priceRangeMax }}</text>
              </view>
              <view class="confidence">
                <text class="label">置信度：</text>
                <text class="value">{{ (suggestedPrice.confidence * 100).toFixed(0) }}%</text>
              </view>
              <view class="factors">
                <text class="label">影响因素：</text>
                <view class="factor-tags">
                  <view 
                    v-for="factor in suggestedPrice.factors" 
                    :key="factor" 
                    class="factor-tag"
                  >
                    {{ factor === 'market_demand' ? '市场需求' : factor === 'depreciation' ? '折旧率' : factor === 'condition' ? '新旧程度' : factor === 'urgency' ? '急于出手' : factor === 'scarcity' ? '稀缺性' : factor }}
                  </view>
                </view>
              </view>
              <view class="reason" v-if="suggestedPrice.reason">
                <text class="label">定价理由：</text>
                <text class="value">{{ suggestedPrice.reason }}</text>
              </view>
            </view>
          </view>
          
          <view class="specs-table">
            <view class="table-header">
              <text class="header-cell">参数名称</text>
              <text class="header-cell">参数值</text>
            </view>
            <view class="table-row">
              <text class="cell">商品编号</text>
              <text class="cell">{{ product.id }}</text>
            </view>
            <view class="table-row">
              <text class="cell">分类</text>
              <text class="cell">{{ product.categoryName }}</text>
            </view>
            <view class="table-row">
              <text class="cell">当前价格</text>
              <text class="cell">¥{{ product.price }}</text>
            </view>
            <view v-if="showSuggestedPrice && suggestedPrice" class="table-row">
              <text class="cell">AI推荐价格</text>
              <text class="cell">¥{{ suggestedPrice.suggestedPrice }}</text>
            </view>
            <view class="table-row">
              <text class="cell">新旧程度</text>
              <text class="cell">{{ product.newDegree || '未设置' }}</text>
            </view>
            <view class="table-row">
              <text class="cell">发布时间</text>
              <text class="cell">{{ formatDate(product.createdAt) }}</text>
            </view>
            <view class="table-row">
              <text class="cell">浏览量</text>
              <text class="cell">{{ product.viewCount || 0 }}</text>
            </view>
            <view class="table-row">
              <text class="cell">状态</text>
              <text class="cell">{{ product.status === 1 ? '可交易' : product.status === 0 ? '待审核' : '已售出' }}</text>
            </view>
          </view>
        </view>
        
        <!-- 用户评价 -->
        <view v-else-if="activeTab === 'reviews'" class="tab-reviews">
          <!-- 未登录提示 -->
          <view v-if="!userStore.isLoggedIn" class="login-required">
            <view class="login-prompt">
              <text class="login-icon">👤</text>
              <text class="login-title">请先登录查看评价</text>
              <text class="login-desc">登录后即可查看完整的用户评价内容</text>
              <button class="login-btn" @click="goToLogin">立即登录</button>
            </view>
          </view>
          
          <!-- 已登录用户的评价内容 -->
          <view v-else>
            <!-- 评价统计概览 -->
            <view class="reviews-overview">
              <view class="average-score">
                <text class="score-number">{{ calculateAverageRating() }}</text>
                <text class="score-label">综合评分</text>
              </view>
              <view class="rating-distribution">
                <view v-for="i in 5" :key="i" class="rating-item">
                  <text class="rating-star">{{ i }}星</text>
                  <view class="rating-bar">
                    <view class="rating-progress" :style="{ width: `${getRatingPercentage(i)}%` }"></view>
                  </view>
                  <text class="rating-count">{{ getRatingCount(i) }}</text>
                </view>
              </view>
            </view>
            
            <!-- 评价提交表单 -->
            <view v-if="showReviewForm" class="review-form-card">
              <view class="review-form">
                <view class="form-item">
                  <text class="form-label">评分：</text>
                  <view class="rating-stars">
                    <text v-for="i in 5" :key="i" class="star" @click="reviewRating = i">
                      {{ i <= reviewRating ? '★' : '☆' }}
                    </text>
                  </view>
                  <text class="rating-value">{{ reviewRating }}分</text>
                </view>
                <view class="form-item">
                  <text class="form-label">评价内容：</text>
                  <textarea
                    v-model="reviewContent"
                    placeholder="请填写您对该商品的评价"
                    class="review-textarea"
                  ></textarea>
                </view>
                <view class="form-actions">
                  <button class="cancel-btn" @click="showReviewForm = false">取消</button>
                  <button class="submit-btn" @click="submitReview">提交评价</button>
                </view>
              </view>
            </view>
            
            <!-- 写评价按钮 -->
            <view v-else-if="canReview" class="write-review-btn-container">
              <button class="write-review-btn" @click="showReviewForm = true">
                写评价
              </button>
            </view>
            
            <!-- 评价列表 -->
            <view class="reviews-list">
              <view v-if="reviewsLoading" class="loading">
                <text>加载中...</text>
              </view>
              <view v-else-if="reviews && reviews.length > 0" class="reviews">
                <view
                  v-for="review in reviews"
                  :key="review.id"
                  class="review-item"
                >
                  <view class="review-header">
                    <view class="reviewer-info">
                      <text class="reviewer-avatar" @click="goToSellerProfile(review.reviewerId)">
                        {{ review.reviewerName.charAt(0).toUpperCase() }}
                      </text>
                      <text class="reviewer-name" @click="goToSellerProfile(review.reviewerId)">
                        {{ review.reviewerName }}
                      </text>
                      <text class="review-date">{{ formatDate(review.createdAt) }}</text>
                    </view>
                    <view class="review-rating">
                      <text class="rating-stars">
                        <text v-for="i in 5" :key="i">
                          {{ i <= review.rating ? '★' : '☆' }}
                        </text>
                      </text>
                    </view>
                  </view>
                  <text class="review-content">{{ review.content }}</text>
                </view>
              </view>
              <view v-else class="no-reviews">
                <text>暂无评价，快来成为第一个评价的人吧</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 相关推荐 -->
    <view v-if="relatedProducts.length > 0" class="related-products">
      <view class="section-header">
        <text class="section-title">相似商品推荐</text>
      </view>
      <scroll-view scroll-x class="related-scroll">
        <view class="related-list">
          <view 
            v-for="item in relatedProducts" 
            :key="item.id"
            class="related-card"
            @click="goToDetail(item.id)"
          >
            <image 
              class="related-image" 
              :src="getProductImage(item)" 
              mode="aspectFill"
            />
            <view class="related-info">
              <text class="related-name">{{ item.name || item.title }}</text>
              <text class="related-price">¥{{ item.price }}</text>
            </view>
          </view>
        </view>
      </scroll-view>
    </view>

    <!-- 底部操作栏 -->
    <view class="bottom-bar">
      <view class="action-btns">
        <view class="icon-btn" @click="toggleFavorite">
          <text class="icon">{{ isFavorited ? '★' : '☆' }}</text>
          <text class="btn-text">{{ isFavorited ? '已收藏' : '收藏' }}</text>
        </view>
        <view class="icon-btn" @click="contactSeller">
          <text class="icon">💬</text>
          <text class="btn-text">联系</text>
        </view>
      </view>
      <view class="main-actions">
        <button 
          v-if="product.status === 1"
          class="buy-btn" 
          @click="handleReserve"
        >
          立即购买
        </button>
        <button 
          v-if="product.status === 1"
          class="cart-btn" 
          @click="addToCart"
        >
          加入购物车
        </button>
        <button 
          v-if="product.status === 2"
          class="reserved-btn"
          disabled
        >
          已预订
        </button>
        <button 
          v-if="product.status === 4"
          class="sold-btn"
          disabled
        >
          已售出
        </button>
      </view>
    </view>

    <!-- 加载状态 -->
    <view v-if="loading" class="loading-overlay">
      <text>加载中...</text>
    </view>

    <!-- 交易对话框 -->
    <view v-if="showTransactionDialog" class="transaction-dialog">
      <view class="dialog-content">
        <view class="dialog-header">
          <text class="dialog-title">发起交易</text>
          <text class="dialog-close" @click="handleDialogClose">×</text>
        </view>
        <view class="product-preview">
          <image 
            class="preview-image" 
            :src="images[0]" 
            mode="aspectFill"
          />
          <view class="product-info">
            <text class="product-title">{{ product.name || product.title }}</text>
            <text class="product-price">¥{{ product.price }}</text>
            <text v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
              ¥{{ product.originalPrice }}
            </text>
          </view>
        </view>
        <view class="transaction-form">
          <view class="form-item">
            <text class="form-label">交易方式 *</text>
            <view class="form-select">
              <picker :range="deliveryMethods" :value="transactionForm.deliveryMethod" @change="onDeliveryMethodChange">
                <view class="picker-display">
                  <text>{{ deliveryMethods[transactionForm.deliveryMethod] }}</text>
                  <text class="picker-arrow">▼</text>
                </view>
              </picker>
            </view>
          </view>
          <view class="form-item">
            <text class="form-label">交易地点/地址 *</text>
            <input 
              v-model="transactionForm.deliveryAddress" 
              placeholder="请输入交易地点或地址"
              class="form-input"
            />
          </view>
          <view class="form-item">
            <text class="form-label">备注</text>
            <textarea 
              v-model="transactionForm.remark" 
              placeholder="请输入备注信息（可选）"
              class="form-textarea"
            ></textarea>
          </view>
        </view>
        <view class="dialog-actions">
          <button class="cancel-button" @click="handleDialogClose">取消</button>
          <button class="confirm-button" @click="submitTransaction" :loading="submitting">
            {{ submitting ? '提交中...' : '确认交易' }}
          </button>
        </view>
      </view>
    </view>
  </view>

  <!-- 错误状态 -->
  <view v-else-if="!loading && !product" class="error-state">
    <text>商品不存在或已下架</text>
    <button class="back-btn" @click="goBack">返回首页</button>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import { useFavoriteStore } from '../../stores/favorite'
import * as productApi from '../../api/product'
import * as userApi from '../../api/user'
import * as reviewApi from '../../api/reviews'
import * as transactionApi from '../../api/transactions'
import * as reservationApi from '../../api/reservation'
import * as cartApi from '../../api/cart'

const userStore = useUserStore()
const favoriteStore = useFavoriteStore()

// 数据
const productId = ref(null)
const product = ref(null)
const sellerInfo = ref(null)
const loading = ref(true)
const images = ref([])
const currentImageIndex = ref(0)
const relatedProducts = ref([])
const isFavorited = ref(false)

// 选项卡相关
const activeTab = ref('detail')
const tabs = [
  { name: 'detail', label: '商品详情' },
  { name: 'specs', label: '规格参数' },
  { name: 'reviews', label: '用户评价' }
]

// 价格推荐相关
const suggestedPrice = ref(null)
const showSuggestedPrice = ref(false)
const loadingPriceSuggestion = ref(false)

// 评价相关
const reviews = ref([])
const reviewsLoading = ref(false)
const showReviewForm = ref(false)
const reviewRating = ref(5)
const reviewContent = ref('')
const canReview = ref(false)

// 交易相关
const showTransactionDialog = ref(false)
const submitting = ref(false)
const deliveryMethods = ['当面交易', '快递配送']
const transactionForm = ref({
  deliveryMethod: 0,
  deliveryAddress: '',
  remark: ''
})

// 计算属性
const stockStatusClass = computed(() => {
  if (product.value?.status === 1) return 'status-available'
  if (product.value?.status === 2) return 'status-reserved'
  if (product.value?.status === 4) return 'status-sold'
  return 'status-unavailable'
})

const stockStatusText = computed(() => {
  if (product.value?.status === 1) return '有货'
  if (product.value?.status === 2) return '已预订'
  if (product.value?.status === 4) return '已售出'
  return '不可用'
})

// 获取产品图片
const getProductImage = (item) => {
  if (!item) return '/static/images/placeholder.png'
  
  let image = ''
  
  if (item.images) {
    if (typeof item.images === 'string') {
      try {
        const imagesArray = JSON.parse(item.images)
        if (Array.isArray(imagesArray) && imagesArray.length > 0) {
          image = imagesArray[0]
        }
      } catch (e) {}
    } else if (Array.isArray(item.images) && item.images.length > 0) {
      image = item.images[0]
    }
  }
  
  if (!image && item.image) {
    image = typeof item.image === 'string' ? item.image.split(',')[0] : ''
  }
  
  if (image) {
    if (!image.startsWith('http://') && !image.startsWith('https://')) {
      // 移除可能的重复前缀
      image = image.replace('http://localhost:8880', '')
      image = image.replace('http://localhost:8083', '')
      
      // 确保路径以斜杠开头
      if (!image.startsWith('/')) {
        image = '/' + image
      }
      
      // 确保使用完整的 URL，添加域名前缀
      image = 'http://localhost:8083' + image
    }
  } else {
    image = '/static/images/placeholder.png'
  }
  
  return image
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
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

// 轮播图切换
const onSwiperChange = (e) => {
  currentImageIndex.value = e.detail.current
}

// 预览图片
const previewImage = (index) => {
  uni.previewImage({
    urls: images.value,
    current: index
  })
}

// 加载商品详情
const loadProductDetail = async () => {
  if (!productId.value) return
  
  loading.value = true
  
  try {
    const data = await productApi.getProductById(productId.value)
    product.value = data
    
    // 处理图片
    if (data.images) {
      if (typeof data.images === 'string') {
        try {
          const imagesArray = JSON.parse(data.images)
          images.value = Array.isArray(imagesArray) ? imagesArray : [data.images]
        } catch (e) {
          images.value = [data.images]
        }
      } else if (Array.isArray(data.images)) {
        images.value = data.images
      }
    } else if (data.image) {
      const imageStr = typeof data.image === 'string' ? data.image : ''
      images.value = imageStr.split(',').filter(img => img.trim())
    }

    // 处理图片路径
    images.value = images.value.map(img => {
      if (img && !img.startsWith('http://') && !img.startsWith('https://')) {
        // 移除可能的重复前缀
        let processedImg = img.replace('http://localhost:8880', '')
        processedImg = processedImg.replace('http://localhost:8083', '')
        
        // 确保路径以斜杠开头
        if (!processedImg.startsWith('/')) {
          processedImg = '/' + processedImg
        }
        
        // 确保使用完整的 URL，添加域名前缀
        return 'http://localhost:8083' + processedImg
      }
      return img
    })

    if (images.value.length === 0) {
      images.value = ['/static/images/placeholder.png']
    }
    
    // 加载卖家信息
    if (data.userId) {
      try {
        const userData = await userApi.getUserById(data.userId)
        sellerInfo.value = userData
      } catch (error) {
        console.error('加载卖家信息失败:', error)
      }
    }
    
    // 加载相关商品
    await loadRelatedProducts()
    
    // 检查收藏状态
    if (userStore.isLoggedIn) {
      await favoriteStore.initFavorites()
      isFavorited.value = favoriteStore.isFavorited(productId.value)
      // 加载评价
      await loadReviews()
      // 检查是否可以评价
      await checkCanReview()
    }
    
  } catch (error) {
    console.error('加载商品详情失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

// 加载相关商品
const loadRelatedProducts = async () => {
  try {
    const result = await productApi.getProducts(1, 6)
    if (result && result.list) {
      relatedProducts.value = result.list.filter(p => p.id !== product.value.id).slice(0, 6)
    }
  } catch (error) {
    console.error('加载相关商品失败:', error)
  }
}

// 收藏/取消收藏
const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再收藏',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }
  
  try {
    await favoriteStore.toggleFavorite(productId.value)
    isFavorited.value = favoriteStore.isFavorited(productId.value)
    uni.showToast({
      title: isFavorited.value ? '收藏成功' : '已取消收藏',
      icon: 'success'
    })
  } catch (error) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

// 联系卖家
const contactSeller = () => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再联系卖家',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }
  
  if (!product.value || !product.value.userId) {
    uni.showToast({ title: '商品信息不完整', icon: 'none' })
    return
  }
  
  // 跳转到聊天页面（chat 不是 tabBar 页面，可以使用 navigateTo）
  uni.navigateTo({
    url: `/pages/chat/chat?userId=${product.value.userId}&username=${encodeURIComponent(product.value.userName || '卖家')}`
  })
}

// 预订商品
const handleReserve = () => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再购买',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }
  
  if (!product.value) {
    uni.showToast({ title: '商品信息不完整', icon: 'none' })
    return
  }
  
  if (product.value.userId === userStore.userInfo?.id) {
    uni.showToast({ title: '不能预订自己的商品', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '预订确认',
    content: '确定要预订此商品吗？预订有效期为24小时，请在有效期内联系卖家完成交易。',
    confirmText: '确定预订',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          await reservationApi.reserveProduct(product.value.id)
          uni.showToast({ title: '预订成功！请在24小时内联系卖家完成交易', icon: 'success' })
          loadProductDetail()
        } catch (error) {
          uni.showToast({ title: error.message || '预订失败', icon: 'none' })
        }
      }
    }
  })
}

// 取消预订
const handleCancelReservation = async () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '取消预订',
    content: '确定要取消预订吗？',
    confirmText: '确定',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          await reservationApi.cancelReservation(product.value.id)
          uni.showToast({ title: '预订已取消', icon: 'success' })
          loadProductDetail()
        } catch (error) {
          uni.showToast({ title: error.message || '取消预订失败', icon: 'none' })
        }
      }
    }
  })
}

// 确认交易
const handleConfirmTransaction = async () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '确认交易',
    content: '确定要确认交易吗？确认后买家将收到通知，请等待买家完成交易。',
    confirmText: '确定',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          await reservationApi.confirmTransaction(product.value.id)
          uni.showToast({ title: '交易已确认，请等待买家完成交易', icon: 'success' })
          loadProductDetail()
        } catch (error) {
          uni.showToast({ title: error.message || '确认失败', icon: 'none' })
        }
      }
    }
  })
}

// 完成交易
const handleCompleteTransaction = async () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '完成交易',
    content: '确定要完成交易吗？完成后商品将标记为已售出。',
    confirmText: '确定',
    cancelText: '取消',
    success: async (res) => {
      if (res.confirm) {
        try {
          await reservationApi.completeTransaction(product.value.id)
          uni.showToast({ title: '交易已完成！感谢您的使用', icon: 'success' })
          loadProductDetail()
        } catch (error) {
          uni.showToast({ title: error.message || '完成交易失败', icon: 'none' })
        }
      }
    }
  })
}

// 加入购物车
const addToCart = async () => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再加入购物车',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }
  
  if (!product.value) {
    uni.showToast({ title: '商品信息不完整', icon: 'none' })
    return
  }
  
  try {
    await cartApi.addToCart(product.value.id, 1)
    uni.showToast({ title: '已加入购物车', icon: 'success' })
  } catch (error) {
    uni.showToast({ title: error.message || '加入购物车失败', icon: 'none' })
  }
}

// 跳转到卖家主页
const goToSellerProfile = (userId) => {
  const targetUserId = userId || product.value?.userId
  if (targetUserId) {
    uni.navigateTo({ url: `/pages/user-profile/index?userId=${targetUserId}` })
  }
}

// 跳转到商品详情
const goToDetail = (id) => {
  uni.redirectTo({ url: `/pages/product/detail?id=${id}` })
}

// 返回
const goBack = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

// 跳转到登录页面
const goToLogin = () => {
  uni.navigateTo({ url: '/pages/login/login' })
}

// 获取价格推荐
const getSuggestedPrice = async () => {
  loadingPriceSuggestion.value = true
  try {
    const result = await productApi.getPriceSuggestion(productId.value)
    if (result) {
      suggestedPrice.value = result
      showSuggestedPrice.value = true
    }
  } catch (error) {
    uni.showToast({ title: '获取定价推荐失败', icon: 'none' })
  } finally {
    loadingPriceSuggestion.value = false
  }
}

// 加载评价
const loadReviews = async () => {
  reviewsLoading.value = true
  try {
    const response = await reviewApi.getProductReviews(productId.value)
    reviews.value = response || []
  } catch (error) {
    console.error('加载评价失败:', error)
    uni.showToast({ title: '加载评价失败', icon: 'none' })
  } finally {
    reviewsLoading.value = false
  }
}

// 检查是否可以评价
const checkCanReview = async () => {
  if (!userStore.isLoggedIn) {
    canReview.value = false
    return
  }
  
  try {
    const response = await transactionApi.getTransactionList()
    const transactions = response.data || []
    canReview.value = transactions.some(transaction => {
      return transaction.productId === productId.value && transaction.status === 2
    })
  } catch (error) {
    console.error('检查评价权限失败:', error)
    canReview.value = false
  }
}

// 提交评价
const submitReview = async () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    goToLogin()
    return
  }
  
  if (!reviewRating.value) {
    uni.showToast({ title: '请选择评分', icon: 'none' })
    return
  }
  
  if (!reviewContent.value.trim()) {
    uni.showToast({ title: '请填写评价内容', icon: 'none' })
    return
  }
  
  try {
    // 评价功能需要交易ID，这里暂时提示用户
    uni.showToast({ title: '评价功能需要先完成交易，请在交易完成后进行评价', icon: 'none' })
    showReviewForm.value = false
  } catch (error) {
    console.error('提交评价失败:', error)
    uni.showToast({ title: '提交评价失败', icon: 'none' })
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

// 交易对话框相关
const handleDialogClose = () => {
  showTransactionDialog.value = false
  resetTransactionForm()
}

const resetTransactionForm = () => {
  transactionForm.value = {
    deliveryMethod: 0,
    deliveryAddress: '',
    remark: ''
  }
}

const onDeliveryMethodChange = (e) => {
  transactionForm.value.deliveryMethod = e.detail.value
}

const submitTransaction = async () => {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    goToLogin()
    return
  }
  
  if (!transactionForm.value.deliveryAddress.trim()) {
    uni.showToast({ title: '请输入交易地点或地址', icon: 'none' })
    return
  }
  
  submitting.value = true
  try {
    await transactionApi.createTransaction(
      product.value.id,
      product.value.price,
      transactionForm.value.deliveryMethod + 1,
      transactionForm.value.deliveryAddress,
      transactionForm.value.remark
    )
    uni.showToast({ title: '交易发起成功', icon: 'success' })
    showTransactionDialog.value = false
    resetTransactionForm()
    loadProductDetail()
  } catch (error) {
    console.error('发起交易失败:', error)
    uni.showToast({ title: '发起交易失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

// 页面加载时获取参数
onLoad((options) => {
  if (options.id) {
    productId.value = options.id
    loadProductDetail()
  }
})

onMounted(() => {
  if (!productId.value) {
    loading.value = false
  }
})
</script>

<style scoped>
.product-detail-page {
  min-height: 100vh;
  background: #f9fafb;
  padding-bottom: 140rpx;
}

/* 图片轮播 */
.product-swiper {
  width: 100%;
  height: 600rpx;
  background: white;
}

.swiper-image {
  width: 100%;
  height: 100%;
  background: #f5f5f5;
}

.image-indicator {
  position: absolute;
  top: 30rpx;
  right: 30rpx;
  background: rgba(0, 0, 0, 0.3);
  color: white;
  padding: 8rpx 20rpx;
  border-radius: 20rpx;
  font-size: 24rpx;
  backdrop-filter: blur(8rpx);
}

/* 商品信息区域 */
.product-info-section {
  background: white;
  padding: 28rpx 24rpx;
  margin-bottom: 16rpx;
}

.product-title {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: #111827;
  line-height: 1.5;
  margin-bottom: 20rpx;
}

/* 价格区域 */
.price-section {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.price-main {
  display: flex;
  align-items: baseline;
}

.price-symbol {
  font-size: 28rpx;
  font-weight: 700;
  color: #FF7A00;
  margin-right: 4rpx;
}

.current-price {
  font-size: 48rpx;
  font-weight: 800;
  color: #FF7A00;
  letter-spacing: -1rpx;
}

.original-price {
  font-size: 28rpx;
  color: #9ca3af;
  text-decoration: line-through;
}

.discount-tag {
  background: #EF4444;
  color: white;
  font-size: 24rpx;
  padding: 4rpx 12rpx;
  border-radius: 16rpx;
  font-weight: 600;
}

/* 商品标签 */
.product-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10rpx;
  margin-bottom: 20rpx;
}

.product-tag {
  padding: 6rpx 16rpx;
  background: rgba(255, 122, 0, 0.08);
  color: #FF7A00;
  font-size: 22rpx;
  border-radius: 16rpx;
  font-weight: 500;
}

/* 库存状态 */
.stock-status {
  margin-bottom: 20rpx;
}

.stock-tag {
  display: inline-block;
  padding: 10rpx 24rpx;
  border-radius: 24rpx;
  font-size: 26rpx;
  font-weight: 600;
}

.status-available {
  background: rgba(16, 185, 129, 0.1);
  color: #10B981;
}

.status-reserved {
  background: rgba(245, 158, 11, 0.1);
  color: #F59E0B;
}

.status-sold {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
}

.status-unavailable {
  background: rgba(156, 163, 175, 0.1);
  color: #9CA3AF;
}

/* 操作按钮区域 */
.action-buttons {
  margin-bottom: 20rpx;
}

.action-buttons .main-actions {
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.primary-btn,
.secondary-btn {
  flex: 1;
  height: 80rpx;
  font-size: 28rpx;
  font-weight: bold;
  border: none;
  border-radius: 40rpx;
}

.primary-btn {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.3);
}

.secondary-btn {
  background: white;
  color: #FF7A00;
  border: 4rpx solid #FF7A00;
}

/* 卖家信息卡片 */
.seller-card {
  background: #f9fafb;
  border-radius: 16rpx;
  padding: 20rpx;
}

.seller-card .seller-header {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 16rpx;
}

.seller-card .seller-avatar {
  width: 88rpx;
  height: 88rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-size: 36rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.seller-card .seller-info {
  flex: 1;
}

.seller-card .seller-name {
  display: block;
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  margin-bottom: 8rpx;
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.rating-stars {
  color: #FFB020;
  font-size: 24rpx;
}

.rating-value {
  font-size: 24rpx;
  font-weight: 600;
  color: #FF7A00;
}

.contact-seller-btn {
  padding: 12rpx 24rpx;
  background: rgba(255, 122, 0, 0.1);
  color: #FF7A00;
  border: none;
  border-radius: 24rpx;
  font-size: 24rpx;
  font-weight: 500;
}

.seller-card .seller-stats {
  display: flex;
  gap: 24rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #e5e7eb;
}

.seller-card .stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.seller-card .stat-number {
  font-size: 26rpx;
  font-weight: 700;
  color: #111827;
}

.seller-card .stat-label {
  font-size: 20rpx;
  color: #6b7280;
}

/* 商品详情选项卡 */
.product-tabs {
  background: white;
  margin-bottom: 20rpx;
}

.tabs-navigation {
  display: flex;
  border-bottom: 1rpx solid #e5e7eb;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  font-size: 28rpx;
  color: #6b7280;
  position: relative;
}

.tab-item.active {
  color: #FF7A00;
  font-weight: 600;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 20%;
  width: 60%;
  height: 4rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 2rpx;
}

.tabs-content {
  padding: 32rpx;
}

/* 商品详情标签页 */
.tab-detail .detail-content {
  margin-bottom: 20rpx;
}

.detail-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 20rpx;
}

.description-text {
  font-size: 28rpx;
  color: #6b7280;
  line-height: 1.8;
  margin-bottom: 24rpx;
}

.detail-images {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.detail-image {
  width: 100%;
  height: auto;
  border-radius: 16rpx;
  background: #f5f5f5;
}

/* 规格参数标签页 */
.tab-specs {
  padding-bottom: 20rpx;
}

.price-suggestion-section {
  background: #f9fafb;
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 32rpx;
}

.suggest-price-btn {
  width: 100%;
  padding: 16rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  font-weight: 600;
  margin-bottom: 20rpx;
}

.suggested-price-card {
  background: white;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
}

.suggestion-title {
  display: block;
  font-size: 28rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 20rpx;
}

.suggested-price,
.price-range,
.confidence,
.factors,
.reason {
  margin-bottom: 16rpx;
}

.suggested-price .label,
.price-range .label,
.confidence .label,
.factors .label,
.reason .label {
  font-size: 24rpx;
  color: #6b7280;
  margin-right: 12rpx;
}

.suggested-price .value,
.price-range .value,
.confidence .value,
.reason .value {
  font-size: 24rpx;
  color: #111827;
  font-weight: 500;
}

.factor-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 8rpx;
}

.factor-tag {
  padding: 8rpx 16rpx;
  background: rgba(255, 122, 0, 0.08);
  color: #FF7A00;
  font-size: 22rpx;
  border-radius: 16rpx;
}

.specs-table {
  background: #f9fafb;
  border-radius: 20rpx;
  overflow: hidden;
}

.table-header {
  display: flex;
  background: #f3f4f6;
  padding: 16rpx 24rpx;
  border-bottom: 1rpx solid #e5e7eb;
}

.header-cell {
  flex: 1;
  font-size: 26rpx;
  font-weight: 600;
  color: #111827;
}

.table-row {
  display: flex;
  padding: 16rpx 24rpx;
  border-bottom: 1rpx solid #e5e7eb;
}

.table-row:last-child {
  border-bottom: none;
}

.cell {
  flex: 1;
  font-size: 24rpx;
  color: #6b7280;
}

/* 用户评价标签页 */
.tab-reviews {
  padding-bottom: 20rpx;
}

.login-required {
  background: #f9fafb;
  border-radius: 20rpx;
  padding: 48rpx 32rpx;
  text-align: center;
  margin-bottom: 32rpx;
}

.login-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
  display: block;
}

.login-title {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 12rpx;
}

.login-desc {
  display: block;
  font-size: 24rpx;
  color: #6b7280;
  margin-bottom: 32rpx;
}

.login-btn {
  padding: 16rpx 48rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 600;
}

.reviews-overview {
  background: #f9fafb;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 24rpx;
}

.average-score {
  text-align: center;
  margin-bottom: 20rpx;
}

.score-number {
  display: block;
  font-size: 56rpx;
  font-weight: 800;
  color: #FF7A00;
  margin-bottom: 6rpx;
}

.score-label {
  display: block;
  font-size: 22rpx;
  color: #6b7280;
}

.rating-distribution {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.rating-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.rating-star {
  width: 60rpx;
  font-size: 24rpx;
  color: #6b7280;
}

.rating-bar {
  flex: 1;
  height: 12rpx;
  background: #e5e7eb;
  border-radius: 6rpx;
  overflow: hidden;
}

.rating-progress {
  height: 100%;
  background: linear-gradient(90deg, #FFB020 0%, #FF7A00 100%);
  border-radius: 6rpx;
}

.rating-count {
  width: 60rpx;
  text-align: right;
  font-size: 24rpx;
  color: #6b7280;
}

.review-form-card {
  background: #f9fafb;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 24rpx;
}

.review-form {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.review-form .form-item {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.form-label {
  font-size: 24rpx;
  font-weight: 600;
  color: #111827;
}

.review-textarea {
  width: 100%;
  min-height: 140rpx;
  padding: 14rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 12rpx;
  font-size: 22rpx;
  background: white;
}

.form-actions {
  display: flex;
  gap: 12rpx;
  margin-top: 10rpx;
}

.cancel-btn,
.submit-btn {
  flex: 1;
  height: 68rpx;
  font-size: 24rpx;
  font-weight: 600;
  border: none;
  border-radius: 34rpx;
}

.cancel-btn {
  background: #e5e7eb;
  color: #6b7280;
}

.submit-btn {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
}

.write-review-btn-container {
  margin-bottom: 24rpx;
  text-align: center;
}

.write-review-btn {
  padding: 14rpx 40rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 40rpx;
  font-size: 26rpx;
  font-weight: 600;
}

.reviews-list {
  margin-top: 16rpx;
}

.loading {
  text-align: center;
  padding: 40rpx;
  color: #6b7280;
}

.reviews {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.review-item {
  background: #f9fafb;
  border-radius: 16rpx;
  padding: 20rpx;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.reviewer-info {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.reviewer-avatar {
  width: 48rpx;
  height: 48rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-size: 20rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.reviewer-name {
  font-size: 24rpx;
  font-weight: 600;
  color: #111827;
}

.review-date {
  font-size: 20rpx;
  color: #9ca3af;
}

.review-rating {
  display: flex;
  align-items: center;
}

.review-content {
  font-size: 22rpx;
  color: #6b7280;
  line-height: 1.6;
}

.no-reviews {
  text-align: center;
  padding: 40rpx;
  color: #9ca3af;
  font-size: 22rpx;
}

/* 相关推荐 */
.related-products {
  background: white;
  padding: 24rpx;
  margin-bottom: 16rpx;
}

.related-scroll {
  white-space: nowrap;
  margin-top: 16rpx;
}

.related-list {
  display: inline-flex;
  gap: 16rpx;
}

.related-card {
  width: 240rpx;
  background: #f9fafb;
  border-radius: 12rpx;
  overflow: hidden;
  display: inline-block;
}

.related-image {
  width: 100%;
  height: 240rpx;
  background: #f5f5f5;
}

.related-info {
  padding: 12rpx;
}

.related-name {
  display: block;
  font-size: 22rpx;
  color: #333;
  margin-bottom: 6rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.related-price {
  display: block;
  font-size: 26rpx;
  font-weight: 700;
  color: #FF7A00;
}

/* 底部操作栏 */
.bottom-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  padding: 16rpx 24rpx;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  display: flex;
  align-items: center;
  gap: 16rpx;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.08);
  z-index: 100;
}

.action-btns {
  display: flex;
  gap: 24rpx;
}

.icon-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4rpx;
}

.icon-btn .icon {
  font-size: 36rpx;
}

.btn-text {
  font-size: 20rpx;
  color: #666;
}

.main-actions {
  flex: 1;
  display: flex;
  gap: 16rpx;
}

.buy-btn,
.cart-btn,
.reserved-btn,
.sold-btn {
  flex: 1;
  height: 84rpx;
  font-size: 28rpx;
  font-weight: 600;
  border: none;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
}

.buy-btn:active,
.cart-btn:active,
.reserved-btn:active,
.sold-btn:active {
  transform: scale(0.95);
  opacity: 0.9;
}

.buy-btn {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.3);
}

.cart-btn {
  background: white;
  color: #FF7A00;
  border: 4rpx solid #FF7A00;
}

.reserved-btn,
.sold-btn {
  background: #e5e7eb;
  color: #9ca3af;
}

/* 交易对话框 */
.transaction-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 300;
}

.dialog-content {
  background: white;
  border-radius: 20rpx;
  width: 95%;
  max-width: 600rpx;
  max-height: 85vh;
  overflow-y: auto;
  padding: 24rpx;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.dialog-title {
  font-size: 30rpx;
  font-weight: 700;
  color: #111827;
}

.dialog-close {
  font-size: 36rpx;
  color: #9ca3af;
  line-height: 1;
}

.product-preview {
  display: flex;
  gap: 12rpx;
  margin-bottom: 20rpx;
  padding: 16rpx;
  background: #f9fafb;
  border-radius: 12rpx;
}

.preview-image {
  width: 100rpx;
  height: 100rpx;
  border-radius: 10rpx;
  background: #f5f5f5;
}

.product-preview .product-info {
  flex: 1;
}

.product-preview .product-title {
  font-size: 24rpx;
  font-weight: 600;
  color: #111827;
  margin-bottom: 6rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-preview .product-price {
  font-size: 26rpx;
  font-weight: 700;
  color: #FF7A00;
  margin-bottom: 4rpx;
}

.product-preview .original-price {
  font-size: 20rpx;
  color: #9ca3af;
  text-decoration: line-through;
}

.transaction-form {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.transaction-form .form-item {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.form-select {
  position: relative;
}

.picker-display {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14rpx 16rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 10rpx;
  background: white;
}

.picker-arrow {
  color: #9ca3af;
  font-size: 18rpx;
}

.form-input {
  padding: 14rpx 16rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 10rpx;
  font-size: 22rpx;
  background: white;
}

.form-textarea {
  width: 100%;
  min-height: 100rpx;
  padding: 14rpx 16rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 10rpx;
  font-size: 22rpx;
  background: white;
  resize: none;
}

.dialog-actions {
  display: flex;
  gap: 12rpx;
}

.cancel-button,
.confirm-button {
  flex: 1;
  height: 68rpx;
  font-size: 24rpx;
  font-weight: 600;
  border: none;
  border-radius: 34rpx;
}

.cancel-button {
  background: #e5e7eb;
  color: #6b7280;
}

.confirm-button {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
}

/* 加载和错误状态 */
.loading-overlay,
.error-state {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.95);
  z-index: 200;
}

.error-state text {
  font-size: 32rpx;
  color: #666;
  margin-bottom: 30rpx;
}

.back-btn {
  padding: 20rpx 60rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-size: 30rpx;
  border: none;
  border-radius: 44rpx;
}
</style>