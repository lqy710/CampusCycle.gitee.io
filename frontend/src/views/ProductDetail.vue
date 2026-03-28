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
              :fallback="placeholder400"
              :unoptimized="true"
              class="main-image"
              @error="handleImageError"
              @click="() => { imageViewerVisible = true }"
            ></el-image>
            
            <!-- 左右导航按钮 -->
            <button 
              class="nav-button prev-button" 
              @click.stop="prevImage"
              v-show="images.length > 1"
            >
              <span class="arrow-icon">&lt;</span>
            </button>
            <button 
              class="nav-button next-button" 
              @click.stop="nextImage"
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
                    @click.stop="currentImageIndex = index">
              </span>
            </div>
            
            <!-- 轮播控制按钮 -->
            <button 
              class="carousel-control" 
              @click.stop="toggleAutoPlay"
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
                :fallback="placeholder100"
                :unoptimized="true"
                class="thumbnail"
                @error="handleImageError"
              ></el-image>
              <div class="thumbnail-overlay">
                <Check v-if="index === currentImageIndex" style="color: white; font-size: 16px;" />
              </div>
            </div>
          </div>
          
          <!-- 商品属性标签 -->
          <div class="product-tags">
            <el-tag v-if="product.newDegree" size="large" effect="light" class="product-tag">
              {{ product.newDegree }}
            </el-tag>
            <el-tag size="large" effect="light" class="product-tag">
              {{ product.categoryName }}
            </el-tag>
            <el-tag v-if="product.viewCount" size="large" effect="light" class="product-tag">
              {{ product.viewCount }} 浏览
            </el-tag>
            <el-tag v-if="product.favoriteCount" size="large" effect="light" class="product-tag">
              {{ product.favoriteCount }} 收藏
            </el-tag>
            <el-tag size="large" effect="light" class="product-tag">
              {{ formatDate(product.createdAt) }}发布
            </el-tag>
          </div>
        </div>
        
        <!-- 商品信息区 -->
        <div class="info-section">
          <!-- 商品标题 -->
          <div class="product-title">
            <h1>{{ product.title }}</h1>
          </div>
          
          <!-- 核心信息区 -->
          <div class="core-info">
            <!-- 商品名称 -->
            <div class="product-name">
              <h2>{{ product.name || product.title }}</h2>
            </div>
            
            <!-- 价格区域 -->
            <div class="price-section">
              <div class="price-main">
                <span class="price-symbol">¥</span>
                <span class="current-price">{{ product.price }}</span>
              </div>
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
          </div>
          
          <!-- 操作按钮区域 -->
          <div class="action-buttons">
            <div class="main-actions">
              <!-- 在售状态 -->
              <template v-if="product.status === 1">
                <el-button
                  type="primary"
                  size="large"
                  @click="handleReserve"
                  :disabled="!userStore.isLoggedIn || product.userId === userStore.userInfo?.id"
                  class="primary-btn"
                >
                  预订商品
                </el-button>
                <el-button
                  type="info"
                  size="large"
                  @click="addToCart"
                  :disabled="!userStore.isLoggedIn || product.userId === userStore.userInfo?.id"
                  class="secondary-btn"
                >
                  加入购物车
                </el-button>
              </template>
              
              <!-- 已预订状态 -->
              <template v-else-if="product.status === 2">
                <el-button
                  v-if="product.reservedBy === userStore.userInfo?.id"
                  type="danger"
                  size="large"
                  @click="handleCancelReservation"
                  class="primary-btn"
                >
                  取消预订
                </el-button>
                <el-button
                  v-else-if="product.userId === userStore.userInfo?.id"
                  type="success"
                  size="large"
                  @click="handleConfirmTransaction"
                  class="primary-btn"
                >
                  确认交易
                </el-button>
                <el-button
                  v-else
                  type="info"
                  size="large"
                  disabled
                  class="secondary-btn"
                >
                  已被预订
                </el-button>
              </template>
              
              <!-- 交易中状态 -->
              <template v-else-if="product.status === 3">
                <el-button
                  type="success"
                  size="large"
                  @click="handleCompleteTransaction"
                  :disabled="!userStore.isLoggedIn || (product.reservedBy !== userStore.userInfo?.id && product.userId !== userStore.userInfo?.id)"
                  class="primary-btn"
                >
                  完成交易
                </el-button>
              </template>
              
              <!-- 已售出状态 -->
              <template v-else-if="product.status === 4">
                <el-button
                  type="info"
                  size="large"
                  disabled
                  class="secondary-btn"
                >
                  已售出
                </el-button>
              </template>
            </div>
            <div class="action-icons">
              <el-button
                link
                @click="toggleFavorite"
                class="favorite-btn"
                :class="{ active: isFavorite }"
                :disabled="!userStore.isLoggedIn"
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
              <el-avatar 
                :size="72" 
                :src="sellerInfo?.avatar" 
                @click="goToUserProfile(product.userId)"
                class="seller-avatar"
                aria-label="卖家头像"
              >
                {{ !sellerInfo?.avatar && product.userName ? product.userName.charAt(0).toUpperCase() : 'U' }}
              </el-avatar>
              <div class="seller-info">
                <div class="seller-name" @click="goToUserProfile(product.userId)">{{ product.userName }}</div>
                <div class="seller-rating">
                  <el-rate v-model="sellerRatingValue" disabled show-score text-color="#ff9900" score-template="{{ value }}分"></el-rate>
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
          </div>
        </div>
      </div>
      
      <!-- 交易对话框 -->
      <el-dialog
        v-model="showTransactionDialog"
        title="发起交易"
        width="700px"
        :before-close="handleDialogClose"
        @open="onDialogOpen"
        custom-class="transaction-dialog"
      >
        <!-- 商品信息预览 -->
        <div class="product-preview">
          <div class="product-image">
            <el-image
              :src="currentImage"
              fit="contain"
              lazy
              :fallback="placeholder400"
              :unoptimized="true"
              class="preview-image"
              @error="handleImageError"
            ></el-image>
          </div>
          <div class="product-info">
            <div class="product-title">{{ product.name || product.title }}</div>
            <div class="product-price">¥{{ product.price }}</div>
            <div v-if="product.originalPrice && product.originalPrice > product.price" class="product-original-price">
              <span class="original-price">¥{{ product.originalPrice }}</span>
              <span class="discount">({{ Math.round((1 - product.price / product.originalPrice) * 100) }}% OFF)</span>
            </div>
          </div>
        </div>
        
        <!-- 交易表单 -->
        <el-form
          ref="transactionFormRef"
          :model="transactionForm"
          :rules="transactionRules"
          label-width="130px"
          class="transaction-form"
        >
          <div class="form-row">
            <el-form-item label="商品名称" prop="productName" class="form-item-half">
              <el-input v-model="transactionForm.productName" disabled class="disabled-input"></el-input>
            </el-form-item>
            <el-form-item label="商品价格" prop="price" class="form-item-half">
              <el-input v-model="transactionForm.price" disabled class="disabled-input"></el-input>
            </el-form-item>
          </div>
          
          <el-form-item label="交易方式" prop="deliveryMethod" required>
            <el-select v-model="transactionForm.deliveryMethod" placeholder="请选择交易方式" class="form-select">
              <el-option label="当面交易" :value="1"></el-option>
              <el-option label="快递配送" :value="2"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item label="交易地点/地址" prop="deliveryAddress" required>
            <el-input v-model="transactionForm.deliveryAddress" placeholder="请输入交易地点或地址" class="form-input"></el-input>
          </el-form-item>
          
          <el-form-item label="备注" prop="remark">
            <el-input
              v-model="transactionForm.remark"
              type="textarea"
              :rows="4"
              placeholder="请输入备注信息（可选）"
              class="form-textarea"
            ></el-input>
          </el-form-item>
        </el-form>
        
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="handleDialogClose" class="cancel-button">取消</el-button>
            <el-button type="primary" @click="submitTransaction" :loading="submitting" class="confirm-button">确认交易</el-button>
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
          </div>
        </div>
        
        <div class="tabs-content">
          <!-- 商品详情 -->
          <div v-if="activeTab === 'detail'" class="tab-detail">
            <div class="detail-content">
              <h3>商品描述</h3>
              <p>{{ product.description }}</p>
              <!-- 商品图片 -->
              <div class="detail-images">
                <el-image
                  :src="currentImage"
                  fit="contain"
                  lazy
                  :fallback="placeholder400"
                  :unoptimized="true"
                  class="detail-image"
                  @error="handleImageError"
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
            <!-- 未登录提示 -->
            <div v-if="!userStore.isLoggedIn" class="login-required">
              <div class="login-prompt">
                <el-icon class="login-icon"><User /></el-icon>
                <h3>请先登录查看评价</h3>
                <p>登录后即可查看完整的用户评价内容</p>
                <el-button type="primary" @click="goToLogin">立即登录</el-button>
              </div>
            </div>
            
            <!-- 已登录用户的评价内容 -->
            <div v-else>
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
      </div>
      
      <!-- 相关推荐 -->
      <div class="related-products">
        <RecommendationSection
          title="相似商品推荐"
          type="similar"
          :product-id="product?.id"
          :limit="8"
          :columns="4"
          :show-refresh="true"
        />
      </div>
      
      <!-- 移动端固定操作按钮 -->
      <div class="mobile-action-buttons">
        <el-button
          type="primary"
          size="large"
          @click="() => { handleDialogOpen(); showTransactionDialog = true; }"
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
    width="800px"
    :before-close="() => showShareDialog = false"
    custom-class="share-dialog"
  >
    <div class="share-product-list">
      <!-- 当前商品 -->
      <div class="share-product-item">
        <div class="product-info">
          <el-image
              :src="product.images && product.images.length > 0 ? product.images[0] : (product.image || placeholder100)"
              fit="cover"
              lazy
              :fallback="placeholder100"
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
              :src="relatedProduct.images && relatedProduct.images.length > 0 ? relatedProduct.images[0] : (relatedProduct.image || placeholder100)"
              fit="cover"
              lazy
              :fallback="placeholder100"
              :unoptimized="true"
              class="product-image"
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

  <!-- 图片查看器 -->
  <div style="position: fixed; top: 0; left: 0; z-index: 99999;">
    <el-image-viewer 
      v-if="imageViewerVisible" 
      @close="() => { imageViewerVisible = false }" 
      :url-list="images" 
      :initial-index="currentImageIndex"
      :zoom-rate="1.2"
      :min-scale="0.2"
      :max-scale="5"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElRate, ElForm, ElImageViewer, ElMessageBox } from 'element-plus'
import { VideoPause, VideoPlay, Check, Star, StarFilled, Share, CircleCheck, CircleClose, Warning, User } from '@element-plus/icons-vue'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'
import { useFavoriteStore } from '../stores/favorite'
import RecommendationSection from '../components/RecommendationSection.vue'
import * as reviewApi from '../api/reviews'
import * as transactionApi from '../api/transactions'
import * as userApi from '../api/user'
import * as messageApi from '../api/messages'
import * as cartApi from '../api/cart'
import * as reservationApi from '../api/reservation'
import axios from 'axios'


const route = useRoute()
const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()
const favoriteStore = useFavoriteStore()

// 数据
const productId = ref(route.params.id)
const product = ref(null)
const relatedProducts = ref([])
const loading = ref(false)
const sellerInfo = ref(null)

// 媒体展示相关
const currentImageIndex = ref(0)
const images = ref([])
const imageViewerVisible = ref(false)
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
      icon: CircleCheck,
      text: '有货'
    }
  } else if (product.value?.status === 2) {
    return {
      type: 'warning',
      icon: Warning,
      text: '已预订'
    }
  } else if (product.value?.status === 3) {
    return {
      type: 'primary',
      icon: CircleCheck,
      text: '交易中'
    }
  } else if (product.value?.status === 4) {
    return {
      type: 'danger',
      icon: CircleClose,
      text: '已售出'
    }
  } else if (product.value?.status === 5) {
    return {
      type: 'info',
      icon: CircleClose,
      text: '已下架'
    }
  } else {
    return {
      type: 'warning',
      icon: Warning,
      text: '待审核'
    }
  }
})

// 操作相关
const isFavorite = computed(() => {
  return favoriteStore.isFavorited(productId.value)
})
const sellerRatingValue = ref(0)

// 监听sellerInfo变化，更新评分
watch(() => sellerInfo.value?.averageRating, (newRating) => {
  sellerRatingValue.value = newRating || 0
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
      
      // 从商品数据中获取图片
      if (productData.images) {
        try {
          // 尝试解析 images 字段
          let parsedImages;
          
          // 检查是否是字符串
          if (typeof productData.images === 'string') {
            // 尝试解析为JSON
            try {
              parsedImages = JSON.parse(productData.images);
            } catch (jsonError) {
              // JSON解析失败，将其作为普通字符串处理
              parsedImages = productData.images;
            }
          } else {
            // 已经是其他类型（可能是数组）
            parsedImages = productData.images;
          }
          
          // 处理解析结果
          if (Array.isArray(parsedImages)) {
            // 是数组，直接使用
            images.value = parsedImages;
          } else if (typeof parsedImages === 'string') {
            // 是字符串，检查是否包含多个路径
            if (parsedImages.includes(',')) {
              // 逗号分隔的多个图片路径
              images.value = parsedImages.split(',').map(path => path.trim());
            } else {
              // 单个图片路径
              images.value = [parsedImages];
            }
          } else if (productData.image) {
            // 如果 images 不是有效格式但有 image 字段，使用 image 字段
            images.value = [productData.image];
          } else {
            // 如果都没有，使用占位图
            images.value = [placeholder400];
          }
        } catch (error) {
          console.error('解析图片数据失败:', error);
          // 出错时，尝试使用 image 字段或占位图
          if (productData.image) {
            images.value = [productData.image];
          } else {
            images.value = [placeholder400];
          }
        }
      } else if (productData.image) {
        // 如果没有 images 字段但有 image 字段，使用 image 字段
        images.value = [productData.image];
      } else {
        // 如果都没有，使用占位图
        images.value = [placeholder400];
      }
      
      // 清理图片URL，确保格式正确
      images.value = images.value.map(img => {
        // 确保是字符串
        let cleaned = String(img);
        // 移除可能的引号
        cleaned = cleaned.replace(/^["']|["']$/g, '');
        // 移除可能的数组符号
        cleaned = cleaned.replace(/^\[|\]$/g, '');
        // 确保路径以/upload/开头
        if (!cleaned.startsWith('/upload/') && !cleaned.startsWith('http://') && !cleaned.startsWith('https://')) {
          cleaned = '/upload/' + cleaned;
        }
        return cleaned;
      });
      
      // 过滤掉空字符串和无效路径
      images.value = images.value.filter(img => {
        const trimmed = img.trim();
        return trimmed && !trimmed.includes('[') && !trimmed.includes(']');
      });
      
      // 如果没有有效图片，使用占位图
      if (images.value.length === 0) {
        images.value = [placeholder400];
      }
      
      if (productData.userId) {
        if (userStore.isLoggedIn) {
          try {
            const userData = await userApi.getUserById(productData.userId)
            sellerInfo.value = userData
          } catch (error) {
            console.error('加载卖家信息失败:', error)
          }
        }
      }
      
      // 加载相关产品（这里简化处理，实际应该根据分类或其他条件获取）
      loadRelatedProducts()
      // 只有登录用户才加载评价
      if (userStore.isLoggedIn) {
        // 加载评价
        loadReviews()
        // 检查是否可以评价该商品
        checkCanReview()
      }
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
    const result = await axios.get(`/recommend/related?productId=${product.value.id}&limit=4`)
    relatedProducts.value = result || []
  } catch (error) {
    console.error('加载相关产品失败:', error)
    try {
      const response = await productStore.getProducts(1, 4)
      if (response) {
        relatedProducts.value = response.list.filter(p => p.id !== product.value.id)
      }
    } catch (backupError) {
      console.error('备用方法加载相关产品失败:', backupError)
    }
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
    transactionForm.productName = product.value.name || product.value.title || '未命名商品'
    transactionForm.price = product.value.price || 0
  }
}

const onDialogOpen = () => {
  handleDialogOpen()
}

onMounted(() => {
  loadProductDetail()
  
  if (userStore.isLoggedIn) {
    favoriteStore.initFavorites()
  }
  
  const routeWatcher = watch(
    () => route.params.id,
    (newId) => {
      productId.value = newId
      loadProductDetail()
    }
  )
  
  onBeforeUnmount(() => {
    routeWatcher()
    pauseAutoPlay()
  })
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
  if (router) {
    router.push(`/product/${id}`)
  }
}

const goToUserProfile = (userId) => {
  if (router) {
    router.push(`/user/${userId}`)
  }
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString()
}

// 本地base64占位图，避免依赖外部服务
const placeholder400 = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMjAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='
const placeholder200 = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjEwMCIgeT0iMTAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMTUiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='
const placeholder100 = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwIiBoZWlnaHQ9IjEwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjUwIiB5PSI1MCIgZm9udC1mYW1pbHk9IkFyaWFsIiBmb250LXNpemU9IjEwIiB0ZXh0LWFuY2hvcj0ibWlkZGxlIiBmaWxsPSIjZjRmNGY0Ij5ObyBJbWFnZTwvdGV4dD48L3N2Zz4='

const handleImageError = (event) => {
  // 防止循环加载，只有当当前src不是占位图时才设置
  if (!event.target.src.includes('data:image/svg+xml')) {
    // 使用本地base64占位图
    event.target.src = placeholder400
  }
}

// 操作相关方法
const addToCart = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  if (!product.value) {
    ElMessage.error('商品信息不完整')
    return
  }
  
  try {
    await cartApi.addToCart(product.value.id, 1)
    ElMessage({
      type: 'success',
      message: '已加入购物车',
      duration: 3000,
      showClose: true,
      grouping: true,
    })
  } catch (error) {
    ElMessage.error(error.message || '加入购物车失败，请重试')
  }
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  if (!product.value) {
    ElMessage.error('商品信息不完整')
    return
  }
  
  try {
    const success = await favoriteStore.toggleFavorite(product.value.id)
    if (success) {
      ElMessage.success(isFavorite.value ? '已取消收藏' : '已收藏')
    }
  } catch (error) {
    ElMessage.error('操作失败，请重试')
  }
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
  
  if (!reviewRating.value) {
    ElMessage.warning('请选择评分')
    return
  }
  
  if (!reviewContent.value.trim()) {
    ElMessage.warning('请填写评价内容')
    return
  }
  
  try {
    // 评价功能需要交易ID，这里需要从交易记录中获取
    // 暂时提示用户需要先完成交易
    ElMessage.info('评价功能需要先完成交易，请在交易完成后进行评价')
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

// 预订相关方法
const handleReserve = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    goToLogin()
    return
  }
  
  if (!product.value) {
    ElMessage.error('商品信息不完整')
    return
  }
  
  if (product.value.userId === userStore.userInfo?.id) {
    ElMessage.warning('不能预订自己的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要预订此商品吗？预订有效期为24小时，请在有效期内联系卖家完成交易。',
      '预订确认',
      {
        confirmButtonText: '确定预订',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    await reservationApi.reserveProduct(product.value.id)
    ElMessage.success('预订成功！请在24小时内联系卖家完成交易')
    loadProductDetail()
  } catch (error) {
    if (error !== 'cancel') {
    ElMessage.error(error.response?.data?.message || '预订失败')
    }
  }
}

const handleCancelReservation = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要取消预订吗？',
      '取消预订',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await reservationApi.cancelReservation(product.value.id)
    ElMessage.success('预订已取消')
    loadProductDetail()
  } catch (error) {
    if (error !== 'cancel') {
    ElMessage.error(error.response?.data?.message || '取消预订失败')
    }
  }
}

const handleConfirmTransaction = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要确认交易吗？确认后买家将收到通知，请等待买家完成交易。',
      '确认交易',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    
    await reservationApi.confirmTransaction(product.value.id)
    ElMessage.success('交易已确认，请等待买家完成交易')
    loadProductDetail()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '确认失败')
    }
  }
}

const handleCompleteTransaction = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要完成交易吗？完成后商品将标记为已售出。',
      '完成交易',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }
    )
    
    await reservationApi.completeTransaction(product.value.id)
    ElMessage.success('交易已完成！感谢您的使用')
    loadProductDetail()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '完成交易失败')
    }
  }
}


// 生命周期
onMounted(() => {
  loadProductDetail()
  
  // 初始化收藏状态
  if (userStore.isLoggedIn) {
    favoriteStore.initFavorites()
  }
  
  // 监听路由参数变化，重新加载数据
  const routeWatcher = watch(
    () => route.params.id,
    (newId) => {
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
  padding: var(--spacing-xxl) var(--spacing-lg);
  background-color: var(--color-background);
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
  background-color: var(--color-background);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  padding: 0;
  overflow: visible;
}

/* 面包屑导航 */
.breadcrumb {
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-dark-700);
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
}

.breadcrumb .el-breadcrumb {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.breadcrumb .el-breadcrumb__item:last-child {
  color: var(--color-primary);
  font-weight: 600;
}

/* 主内容区域 - 桌面端两栏布局 */
.main-content {
  display: grid;
  grid-template-columns: 1fr 450px;
  gap: var(--spacing-xxl);
  padding: var(--spacing-xxl) var(--spacing-lg);
  max-width: 1200px;
  margin: 0 auto;
}

/* 媒体展示区 */
.media-section {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

/* 主图展示 */
.main-image-container {
  position: relative;
  width: 100%;
  aspect-ratio: 4/3;
  max-height: 600px;
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  background-color: var(--color-dark-700);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-md);
}

.main-image {
  width: 100%;
  height: auto;
  object-fit: contain;
  transition: transform var(--transition-normal);
}

.main-image-container:hover .main-image {
  transform: scale(1.05);
}

/* 导航按钮 */
.nav-button {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 40px;
  border: none;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.3);
  color: white;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  transition: all var(--transition-normal);
  z-index: 10;
  opacity: 0;
  backdrop-filter: blur(4px);
}

.nav-button:hover {
  opacity: 1;
  transform: translateY(-50%);
  background: rgba(0, 0, 0, 0.5);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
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
  left: var(--spacing-md);
}

.next-button {
  right: var(--spacing-md);
}

.arrow-icon {
  font-size: 24px;
  font-weight: bold;
  color: white;
  line-height: 1;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

/* 轮播控制按钮 */
.carousel-control {
  position: absolute;
  top: var(--spacing-md);
  left: var(--spacing-md);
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
  transition: all var(--transition-normal);
  z-index: 10;
  opacity: 0.6;
  backdrop-filter: blur(4px);
  box-shadow: var(--shadow-sm);
}

.carousel-control:hover {
  opacity: 0.9;
  transform: scale(1.05);
  background: rgba(0, 0, 0, 0.5);
  box-shadow: var(--shadow-md);
}

.carousel-control:active {
  opacity: 1;
  transform: scale(1);
  background: rgba(0, 0, 0, 0.7);
}

.main-image-container:hover .carousel-control {
  opacity: 0.8;
}

/* 虚拟试穿按钮样式 */
:deep(.try-on-button) {
  position: absolute;
  bottom: var(--spacing-md);
  left: 50%;
  transform: translateX(-50%);
  z-index: 15;
}

/* 图片指示器 */
.image-indicator {
  position: absolute;
  bottom: var(--spacing-md);
  right: var(--spacing-md);
  background: rgba(0, 0, 0, 0.3);
  color: white;
  border: none;
  border-radius: 18px;
  padding: 6px 18px;
  font-size: 13px;
  font-weight: 600;
  box-shadow: var(--shadow-sm);
  backdrop-filter: blur(4px);
  opacity: 0.6;
  transition: all var(--transition-normal);
}

.image-indicator:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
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
  top: var(--spacing-md);
  right: var(--spacing-md);
  display: flex;
  gap: 8px;
  opacity: 0.7;
  transition: all var(--transition-normal);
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
  transition: all var(--transition-normal);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.3);
}

.indicator-dot:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: scale(1.2);
}

.indicator-dot.active {
  background: var(--color-primary);
  transform: scale(1.3);
  box-shadow: 0 0 0 3px var(--color-primary-transparent);
}

/* 缩略图导航 */
.thumbnail-container {
  display: flex;
  gap: var(--spacing-md);
  overflow-x: auto;
  padding-bottom: 8px;
}

/* 商品属性标签 */
.product-tags {
  display: flex;
  flex-wrap: wrap;
  gap: var(--spacing-md);
  margin-top: var(--spacing-lg);
  padding: var(--spacing-lg);
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  border: 1px solid var(--color-dark-700);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(10px);
}

.product-tag {
  font-size: 14px;
  padding: 8px 16px;
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-primary);
  color: var(--color-primary);
  background: rgba(255, 255, 255, 0.85);
  transition: all 0.3s ease;
}

.product-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px var(--color-primary-transparent);
  border-color: var(--color-primary-dark);
  color: var(--color-primary-dark);
}

.thumbnail-item {
  width: 80px;
  height: 80px;
  border-radius: var(--border-radius-md);
  overflow: hidden;
  cursor: pointer;
  border: 3px solid transparent;
  transition: all var(--transition-normal);
  position: relative;
  background: var(--color-dark-700);
}

.thumbnail-item:hover {
  border-color: var(--color-dark-500);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.thumbnail-item.active {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-transparent);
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
  transition: opacity var(--transition-normal);
}

.thumbnail-item:hover .thumbnail-overlay {
  opacity: 1;
}

.thumbnail-item.active .thumbnail-overlay {
  opacity: 1;
  background: var(--color-primary-transparent);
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
  gap: var(--spacing-lg);
  overflow: visible;
}

/* 商品标题 */
.product-title h1 {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.4;
  margin: 0;
  word-break: break-word;
  overflow-wrap: break-word;
  white-space: normal;
  padding-right: 8px;
}

/* 核心信息区 */
.core-info {
  background: rgba(255, 255, 255, 0.95);
  padding: var(--spacing-xl);
  border-radius: var(--border-radius-xl);
  border: 1px solid var(--color-dark-700);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(10px);
  margin-bottom: var(--spacing-xl);
}

/* 商品名称 */
.product-name {
  margin-bottom: var(--spacing-lg);
}

.product-name h2 {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  line-height: 1.4;
}

/* 价格区域 */
.price-section {
  margin-bottom: var(--spacing-lg);
}

.price-main {
  display: flex;
  align-items: baseline;
  gap: var(--spacing-xs);
  margin-bottom: var(--spacing-xs);
}

.price-symbol {
  font-size: 24px;
  font-weight: 700;
  color: var(--color-primary);
  line-height: 1;
}

.current-price {
  font-size: 48px;
  font-weight: 800;
  color: var(--color-primary);
  line-height: 1;
}

.price-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.original-price {
  font-size: 20px;
  color: var(--color-text-secondary);
  text-decoration: line-through;
}

.discount-tag {
  background-color: var(--color-error);
  color: var(--color-text-inverse);
  border-radius: var(--border-radius-sm);
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 600;
}

/* 库存状态 */
.stock-status {
  margin-bottom: var(--spacing-xs);
}

.stock-tag {
  font-size: 14px;
  padding: 6px 12px;
  border-radius: var(--border-radius-sm);
}

/* 商品描述 */
.product-description {
  font-size: 16px;
  line-height: 1.8;
  color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.95);
  padding: var(--spacing-xl);
  border-radius: var(--border-radius-xl);
  border: 1px solid var(--color-dark-700);
  box-shadow: var(--shadow-md);
  backdrop-filter: blur(10px);
  margin-bottom: var(--spacing-xl);
}

.product-description h3 {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-md);
}

/* 操作按钮区域 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 24px;
  background: linear-gradient(135deg, #FFFFFF 0%, #FFFBF7 100%);
  border-radius: 20px;
  border: 1px solid rgba(255, 122, 0, 0.1);
  box-sizing: border-box;
  overflow: visible;
  box-shadow: 0 4px 24px rgba(255, 122, 0, 0.08);
  margin-bottom: var(--spacing-xl);
}

.main-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.primary-btn, .secondary-btn {
  font-size: 16px;
  font-weight: 700;
  padding: 16px 24px;
  border-radius: 14px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  width: 100%;
  box-sizing: border-box;
  position: relative;
  overflow: hidden;
}

.primary-btn {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.35);
}

.primary-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2) 0%, transparent 100%);
  transform: translateX(-100%);
  transition: transform 0.3s ease;
}

.primary-btn:hover::before {
  transform: translateX(0);
}

.secondary-btn {
  border: 2px solid #FF7A00;
  color: #FF7A00;
  background: rgba(255, 122, 0, 0.05);
}

.secondary-btn:hover {
  background: rgba(255, 122, 0, 0.1);
}

.primary-btn:hover, .secondary-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.3);
}

.primary-btn:active, .secondary-btn:active {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.25);
}

.action-icons {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding: 16px 0 0;
  border-top: 1px dashed rgba(255, 122, 0, 0.2);
  margin-top: 4px;
}

.favorite-btn, .share-btn {
  width: 52px;
  height: 52px;
  border-radius: 16px;
  background: linear-gradient(135deg, #FFF5EE 0%, #FFFFFF 100%);
  border: 2px solid rgba(255, 122, 0, 0.15);
  color: #FF7A00;
  font-size: 24px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(255, 122, 0, 0.1);
}

.favorite-btn :deep(svg), .share-btn :deep(svg) {
  font-size: 22px !important;
  color: currentColor;
  width: 22px;
  height: 22px;
  display: block;
}

.favorite-btn:hover, .share-btn:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 122, 0, 0.2);
  border-color: #FF7A00;
  background: linear-gradient(135deg, #FFE8D6 0%, #FFF5EE 100%);
}

.favorite-btn.active {
  color: #FF4444;
  background: linear-gradient(135deg, rgba(255, 68, 68, 0.1) 0%, rgba(255, 68, 68, 0.05) 100%);
  border-color: #FF4444;
  box-shadow: 0 4px 16px rgba(255, 68, 68, 0.2);
}

.favorite-btn.active:hover {
  color: #E53935;
  border-color: #E53935;
  background: linear-gradient(135deg, rgba(255, 68, 68, 0.15) 0%, rgba(255, 68, 68, 0.08) 100%);
}

/* 卖家信息卡片 */
.seller-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(249, 250, 251, 0.95) 100%);
  border-radius: var(--border-radius-xl);
  padding: var(--spacing-xl);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-lg);
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--color-dark-700);
  box-sizing: border-box;
  overflow: visible;
  width: 100%;
  backdrop-filter: blur(10px);
}

.seller-header {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  justify-content: space-between;
}

.seller-avatar {
  cursor: pointer;
  transition: all 0.3s ease;
}

.seller-avatar:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.seller-info {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
  flex: 1;
}

.seller-name {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
  transition: color 0.3s ease;
  cursor: pointer;
}

.seller-name:hover {
  color: var(--color-primary);
}

.seller-rating {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.seller-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-md);
  padding: var(--spacing-lg) 0;
  border-top: 1px solid var(--color-dark-700);
  border-bottom: 1px solid var(--color-dark-700);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg) var(--spacing-md);
  background: rgba(255, 255, 255, 0.8);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--color-dark-600);
  transition: all 0.3s ease;
  box-shadow: var(--shadow-sm);
}

.stat-item:hover {
  background: rgba(255, 255, 255, 0.95);
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}

.stat-number {
  font-size: 24px;
  font-weight: 800;
  color: var(--color-primary);
  line-height: 1;
  margin-bottom: var(--spacing-xs);
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-top: var(--spacing-xs);
  font-weight: 500;
}

.contact-seller-btn {
  background: transparent;
  border: 2px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-md) var(--spacing-xl);
  font-size: 15px;
  font-weight: 600;
  transition: all 0.3s ease;
  align-self: center;
  min-width: 140px;
}

.contact-seller-btn:hover {
  background: var(--color-primary);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px var(--color-primary-transparent);
}

/* 商品详情选项卡 */
.product-tabs {
  margin-top: 64px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-xl);
  overflow: hidden;
  border: 1px solid var(--color-dark-700);
  backdrop-filter: blur(10px);
}

.tabs-navigation {
  display: flex;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  overflow-x: auto;
  white-space: nowrap;
}

.tab-item {
  padding: 20px 32px;
  font-size: 18px;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
  font-weight: 600;
  flex-shrink: 0;
}

.tab-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.tab-item.active {
  color: white;
  background: rgba(255, 255, 255, 0.2);
  box-shadow: inset 0 -4px 0 0 white;
}

.tabs-content {
  padding: 40px 32px;
  background: white;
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
  margin-top: 80px;
  padding: 0 24px;
}

.related-products h2 {
  font-size: 32px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin-bottom: 40px;
  text-align: center;
  position: relative;
  padding-bottom: 16px;
}

.related-products h2::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: linear-gradient(135deg, var(--color-primary) 0%, var(--color-primary-dark) 100%);
  border-radius: 2px;
}

.related-product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 32px;
}

.related-product-card {
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
  box-shadow: var(--shadow-lg);
  width: 100%;
  height: 100%;
  background: white;
  border: 1px solid var(--color-dark-700);
}

.related-product-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-xl);
}

.related-product-image {
  width: 100%;
  aspect-ratio: 1/1;
  overflow: hidden;
  position: relative;
  background: var(--color-dark-800);
}

.related-product-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.related-product-card:hover .related-product-image .related-product-img {
  transform: scale(1.1);
}

.related-product-info {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.related-product-title {
  font-size: 16px;
  color: var(--color-text-primary);
  font-weight: 600;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 48px;
  line-height: 1.5;
}

.related-product-price {
  font-size: 20px;
  color: var(--color-primary);
  font-weight: 800;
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

/* 响应式设计 */
/* 平板设备 */
@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
    gap: var(--spacing-xl);
  }
  
  .related-product-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 24px;
  }
  
  .seller-stats {
    grid-template-columns: repeat(3, 1fr);
  }
}

/* 移动设备 */
@media (max-width: 768px) {
  .product-detail {
    padding: 20px 16px;
    animation: none;
  }
  
  .main-content {
    padding: 24px 16px;
  }
  
  .product-title h1 {
    font-size: 24px;
  }
  
  .price-symbol {
    font-size: 20px;
  }
  
  .current-price {
    font-size: 36px;
  }
  
  /* 核心信息区 */
  .core-info {
    padding: var(--spacing-lg);
  }
  
  /* 商品描述 */
  .product-description {
    padding: var(--spacing-lg);
  }
  
  /* 操作按钮 */
  .main-actions {
    grid-template-columns: 1fr;
    gap: var(--spacing-sm);
  }
  
  /* 卖家信息 */
  .seller-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-md);
  }
  
  .seller-stats {
    grid-template-columns: repeat(3, 1fr);
    gap: var(--spacing-sm);
    padding: var(--spacing-md) 0;
  }
  
  .stat-item {
    padding: var(--spacing-md) var(--spacing-xs);
  }
  
  .stat-number {
    font-size: 20px;
  }
  
  .stat-label {
    font-size: 12px;
  }
  
  /* 选项卡 */
  .product-tabs {
    margin-top: 40px;
  }
  
  .tab-item {
    padding: 16px 24px;
    font-size: 16px;
  }
  
  .tabs-content {
    padding: 24px 16px;
  }
  
  /* 相关推荐 */
  .related-products {
    margin-top: 48px;
    padding: 0 16px;
  }
  
  .related-products h2 {
    font-size: 24px;
  }
  
  .related-product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  
  .related-product-info {
    padding: 16px;
  }
  
  /* 移动端固定操作按钮 */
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

/* 小屏移动设备 */
@media (max-width: 480px) {
  .main-content {
    padding: 16px 8px;
  }
  
  .related-product-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .seller-stats {
    grid-template-columns: 1fr 1fr;
  }
}

/* 空状态样式 */
.empty {
  text-align: center;
  padding: 50px 0;
}

/* 交易对话框样式 */
.transaction-dialog {
  border-radius: var(--border-radius-xl);
  overflow: hidden;
}

.product-preview {
  display: flex;
  align-items: center;
  gap: var(--spacing-xl);
  padding: var(--spacing-xl);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(249, 250, 251, 0.95) 100%);
  border-radius: var(--border-radius-xl);
  border: 1px solid var(--color-dark-700);
  box-shadow: var(--shadow-md);
  margin-bottom: var(--spacing-xl);
  backdrop-filter: blur(10px);
}

.product-preview .product-image {
  width: 120px;
  height: 120px;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  background: var(--color-dark-800);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-lg);
}

.product-preview .preview-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.product-preview .product-info {
  flex: 1;
}

.product-preview .product-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-sm);
  line-height: 1.4;
}

.product-preview .product-price {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-primary);
  margin-bottom: var(--spacing-xs);
}

.product-preview .product-original-price {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
}

.product-preview .original-price {
  font-size: 16px;
  color: var(--color-text-secondary);
  text-decoration: line-through;
}

.product-preview .discount {
  font-size: 14px;
  color: var(--color-error);
  font-weight: 600;
}

.transaction-form {
  background: white;
  padding: 0 var(--spacing-xl) var(--spacing-xl);
}

.form-row {
  display: flex;
  gap: var(--spacing-xl);
  margin-bottom: var(--spacing-lg);
}

.form-item-half {
  flex: 1;
  margin-bottom: 0 !important;
}

.form-input, .form-select, .form-textarea {
  font-size: 16px;
  padding: 10px 14px;
  border-radius: var(--border-radius-lg);
  border: 2px solid var(--color-dark-600);
  transition: all 0.3s ease;
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-transparent);
}

.disabled-input {
  background: rgba(243, 244, 246, 0.8);
  border-color: var(--color-dark-500);
  color: var(--color-text-secondary);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-lg);
  padding: var(--spacing-lg) var(--spacing-xl);
  background: rgba(255, 255, 255, 0.95);
  border-top: 1px solid var(--color-dark-700);
}

.cancel-button, .confirm-button {
  font-size: 16px;
  font-weight: 600;
  padding: 10px 24px;
  border-radius: var(--border-radius-lg);
  transition: all 0.3s ease;
  min-width: 120px;
}

.confirm-button {
  background: var(--color-primary-gradient);
  border: none;
  color: white;
  box-shadow: var(--shadow-md);
}

.confirm-button:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-xl);
  background: var(--color-primary-gradient);
  color: white;
}

.cancel-button:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* 商品分享选择对话框样式 */
.share-dialog .el-dialog__body {
  padding: 20px;
  overflow-y: auto;
  max-height: 600px;
}

.share-dialog .el-dialog__header {
  border-bottom: 1px solid #e8e8e8;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.share-dialog .el-dialog__title {
  color: white;
  font-size: 18px;
  font-weight: 600;
}

.share-dialog .el-dialog__headerbtn .el-dialog__close {
  color: white;
  font-size: 20px;
}

.share-product-list {
  padding: 8px 0;
}

.share-product-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  margin-bottom: 12px;
  background: white;
  border-radius: 12px;
  border: 1px solid #e8e8e8;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.02);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.share-product-item:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
  border-color: #d0d5dd;
}

.share-product-item .product-info {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.share-product-item .product-image {
  width: 120px;
  height: 120px;
  border-radius: 12px;
  object-fit: cover;
  background: #f5f5f5;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.share-product-item:hover .product-image {
  transform: scale(1.02);
}

.share-product-item .product-details {
  flex: 1;
  min-width: 0;
  padding: 8px 0;
}

.share-product-item .product-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 12px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  transition: color 0.3s ease;
}

.share-product-item:hover .product-title {
  color: #667eea;
}

.share-product-item .product-price {
  font-size: 22px;
  font-weight: 800;
  color: #ff4d4f;
  line-height: 1.3;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.share-product-item .product-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: flex-end;
  padding-left: 24px;
}

.share-product-item .product-actions .el-button {
  padding: 10px 24px;
  font-size: 14px;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.share-product-item .product-actions .el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.share-product-item .product-actions .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
}

.share-product-item .product-actions .el-button--info {
  background: white;
  border: 1px solid #d9d9d9;
  color: #666;
}

.share-product-item .product-actions .el-button--info:hover {
  background: #f5f5f5;
  border-color: #b3b3b3;
  color: #333;
}

.other-products {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 2px solid #f0f0f0;
}

.other-products h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 16px;
  padding-left: 4px;
}

/* 响应式设计 */
@media (max-width: 900px) {
  .share-dialog {
    width: 95% !important;
  }
  
  .share-product-item {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .share-product-item .product-info {
    width: 100%;
  }
  
  .share-product-item .product-actions {
    flex-direction: row;
    align-items: center;
    padding-left: 0;
    margin-top: 16px;
    width: 100%;
    justify-content: flex-end;
  }
}

@media (max-width: 600px) {
  .share-product-item .product-image {
    width: 100px;
    height: 100px;
  }
  
  .share-product-item .product-title {
    font-size: 14px;
  }
  
  .share-product-item .product-price {
    font-size: 18px;
  }
  
  .share-product-item .product-actions {
    flex-direction: column;
    align-items: stretch;
  }
  
  .share-product-item .product-actions .el-button {
    width: 100%;
  }
}
</style>