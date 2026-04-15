<template>
  <view class="cart-page">
    <view class="cart-container">
      <view class="cart-header">
        <view class="header-left">
          <view class="title-section">
            <text class="page-title">
              <text class="title-icon">🛒</text>
              我的购物车
            </text>
            <view class="cart-badge" v-if="cartItems.length > 0">
              <text class="badge-count">{{ cartItems.length }}</text>
              <text class="badge-text">件商品</text>
            </view>
          </view>
        </view>
        <view class="header-right" v-if="cartItems.length > 0">
          <button class="action-btn" @click="clearAllCart">
            <text class="btn-icon">🗑️</text>
            清空购物车
          </button>
        </view>
      </view>

      <view class="empty-cart" v-if="cartItems.length === 0 && !loading">
        <view class="empty-content">
          <view class="empty-illustration">
            <view class="empty-icon-wrapper">
              <text class="empty-icon">🛒</text>
            </view>
            <view class="empty-dots">
              <view class="dot"></view>
              <view class="dot"></view>
              <view class="dot"></view>
            </view>
          </view>
          <text class="empty-title">购物车空空如也</text>
          <text class="empty-desc">快去挑选心仪的宝贝吧～</text>
          <view class="empty-actions">
            <button class="browse-btn" @click="goToHome">
              <text class="btn-icon">🔍</text>
              去逛逛
            </button>
          </view>
        </view>
      </view>

      <view class="cart-content" v-else>
        <view class="cart-main">
          <view class="cart-toolbar">
            <view class="toolbar-left">
              <view class="select-all-wrapper" @click="handleSelectAll">
                <view class="checkbox" :class="{ checked: selectAll }">
                  <text v-if="selectAll">✓</text>
                </view>
                <text class="select-all-text">全选</text>
              </view>
              <view class="selected-info" v-if="selectedItems.length > 0">
                已选 <text class="selected-count">{{ selectedItems.length }}</text> 件
              </view>
            </view>
            <view class="toolbar-right">
              <button 
                class="batch-action-btn" 
                @click="batchRemove"
                :disabled="selectedItems.length === 0"
              >
                <text class="btn-icon">🗑️</text>
                删除选中
              </button>
            </view>
          </view>

          <view class="cart-items">
            <view 
              v-for="item in cartItems" 
              :key="item.id" 
              class="cart-item-card"
              :class="{ 
                'item-disabled': item.product?.status !== 1,
                'item-selected': item.selected 
              }"
            >
              <view class="item-left">
                <view class="item-checkbox-wrapper" @click="handleItemSelect(item)">
                  <view class="checkbox" :class="{ checked: item.selected, disabled: item.product?.status !== 1 }">
                    <text v-if="item.selected">✓</text>
                  </view>
                </view>

                <view class="item-image-section" @click="viewProduct(item.productId)">
                  <view class="image-container">
                    <image 
                      :src="getProductImage(item.product)" 
                      :alt="item.product?.name"
                      class="product-image"
                    />
                    <view class="image-overlay">
                      <text class="overlay-icon">👁️</text>
                    </view>
                    <view class="status-overlay" v-if="item.product?.status !== 1">
                      <text class="status-text">
                        {{ item.product?.status === 0 ? '待审核' : item.product?.status === -1 ? '已下架' : '已售出' }}
                      </text>
                    </view>
                  </view>
                </view>
              </view>

              <view class="item-middle">
                <view class="item-content" @click="viewProduct(item.productId)">
                  <text class="item-title">{{ item.product?.name || '商品已下架' }}</text>
                  <view class="item-tags">
                    <text class="tag tag-condition" v-if="item.product?.newDegree">
                      {{ item.product.newDegree }}
                    </text>
                    <text class="tag tag-category" v-if="item.product?.categoryName">
                      {{ item.product.categoryName }}
                    </text>
                  </view>
                </view>

                <view class="item-seller" v-if="item.product?.user">
                  <view class="seller-avatar" @click.stop="goToUserProfile(item.product.user.id)">
                    <image 
                      v-if="item.product.user.avatar" 
                      :src="getUserAvatar(item.product.user.avatar)" 
                      class="seller-avatar-img"
                    />
                    <text v-else class="avatar-placeholder">
                      {{ item.product.user.username?.charAt(0)?.toUpperCase() || 'U' }}
                    </text>
                  </view>
                  <text class="seller-name">{{ item.product.user.username }}</text>
                </view>
              </view>

              <view class="item-right">
                <view class="item-price-info">
                  <view class="price-display">
                    <text class="price-symbol">¥</text>
                    <text class="price-value">{{ item.product?.price || 0 }}</text>
                  </view>
                  <view class="quantity-control">
                    <view 
                      class="qty-btn qty-minus"
                      @click="decreaseQuantity(item)"
                      :class="{ disabled: item.quantity <= 1 || item.product?.status !== 1 }"
                    >
                      <text>-</text>
                    </view>
                    <text class="qty-input">{{ item.quantity }}</text>
                    <view 
                      class="qty-btn qty-plus"
                      @click="increaseQuantity(item)"
                      :class="{ disabled: item.quantity >= (item.product?.stock || 99) || item.product?.status !== 1 }"
                    >
                      <text>+</text>
                    </view>
                  </view>
                </view>

                <view class="item-subtotal-info">
                  <view class="subtotal-display">
                    <text class="subtotal-label">小计：</text>
                    <text class="subtotal-symbol">¥</text>
                    <text class="subtotal-value">{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</text>
                  </view>
                  <view class="item-action-btn" @click="removeItem(item.id)">
                    <text>🗑️</text>
                  </view>
                </view>
              </view>
            </view>
          </view>
        </view>
      </view>

      <view class="cart-footer" v-if="cartItems.length > 0">
        <view class="footer-left">
          <view class="select-all-wrapper" @click="handleSelectAll">
            <view class="checkbox" :class="{ checked: selectAll }">
              <text v-if="selectAll">✓</text>
            </view>
            <text class="select-all-text">全选</text>
          </view>
        </view>
        
        <view class="footer-center">
          <view class="total-info">
            <text class="total-label">合计：</text>
            <text class="total-symbol">¥</text>
            <text class="total-value">{{ totalPrice }}</text>
          </view>
          <text class="selected-count-text" v-if="selectedItems.length > 0">
            已选 {{ selectedItems.length }} 件
          </text>
        </view>
        
        <view class="footer-right">
          <button 
            class="checkout-btn"
            :class="{ 'btn-active': selectedItems.length > 0 }"
            @click="handleCheckout"
            :disabled="selectedItems.length === 0"
          >
            去结算
          </button>
        </view>
      </view>
    </view>

    <!-- 确认订单弹窗 -->
    <view v-if="checkoutDialogVisible" class="dialog-overlay" @click="checkoutDialogVisible = false">
      <view class="dialog-content" @click.stop>
        <view class="dialog-header">
          <text class="dialog-title">确认订单</text>
          <text class="dialog-close" @click="checkoutDialogVisible = false">✕</text>
        </view>
        <view class="checkout-content">
          <view class="checkout-header">
            <text class="checkout-title">商品清单</text>
            <text class="checkout-count">共 {{ selectedItems.length }} 件</text>
          </view>
          
          <view class="checkout-items">
            <view 
              v-for="item in selectedItems" 
              :key="item.id" 
              class="checkout-item"
            >
              <view class="checkout-item-image">
                <image :src="getProductImage(item.product)" :alt="item.product?.name" class="checkout-item-img"></image>
              </view>
              <view class="checkout-item-info">
                <text class="checkout-item-name">{{ item.product?.name }}</text>
                <view class="checkout-item-meta">
                  <text class="checkout-item-condition" v-if="item.product?.newDegree">
                    {{ item.product.newDegree }}
                  </text>
                  <text class="checkout-item-seller" v-if="item.product?.user">
                    卖家：{{ item.product.user.username }}
                  </text>
                </view>
              </view>
              <text class="checkout-item-quantity">×{{ item.quantity }}</text>
              <text class="checkout-item-price">
                ¥{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}
              </text>
            </view>
          </view>
          
          <view class="checkout-summary">
            <view class="checkout-total-row">
              <text class="checkout-total-label">应付总额</text>
              <view class="checkout-total-price">
                <text class="checkout-total-symbol">¥</text>
                <text class="checkout-total-value">{{ totalPrice }}</text>
              </view>
            </view>
          </view>
        </view>
        
        <view class="dialog-footer">
          <button class="checkout-cancel-btn" @click="checkoutDialogVisible = false">
            取消
          </button>
          <button class="checkout-confirm-btn" @click="confirmCheckout">
            <text class="btn-icon">✓</text>
            确认购买
          </button>
        </view>
      </view>
    </view>

    <!-- 申请购买弹窗 -->
    <view v-if="purchaseRequestVisible" class="dialog-overlay" @click="purchaseRequestVisible = false">
      <view class="dialog-content" @click.stop>
        <view class="dialog-header">
          <text class="dialog-title">申请购买</text>
          <text class="dialog-close" @click="purchaseRequestVisible = false">✕</text>
        </view>
        <view class="purchase-content">
          <view class="purchase-header">
            <text class="purchase-title">申请购买信息</text>
            <text class="purchase-count">共 {{ selectedItems.length }} 件商品</text>
          </view>
          
          <view class="purchase-items">
            <view 
              v-for="item in selectedItems" 
              :key="item.id" 
              class="purchase-item"
            >
              <view class="purchase-item-image">
                <image :src="getProductImage(item.product)" :alt="item.product?.name" class="purchase-item-img"></image>
              </view>
              <view class="purchase-item-info">
                <text class="purchase-item-name">{{ item.product?.name }}</text>
                <text class="purchase-item-price">¥{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</text>
              </view>
            </view>
          </view>
          
          <view class="purchase-form">
            <view class="form-group">
              <text class="form-label">联系卖家方式</text>
              <view class="form-radio-group">
                <radio-group :value="purchaseRequest.contactMethod" @change="handleContactMethodChange">
                  <label class="radio-option">
                    <radio value="chat" />
                    <text class="radio-label">平台聊天</text>
                  </label>
                  <label class="radio-option">
                    <radio value="phone" />
                    <text class="radio-label">电话联系</text>
                  </label>
                  <label class="radio-option">
                    <radio value="wechat" />
                    <text class="radio-label">微信联系</text>
                  </label>
                </radio-group>
              </view>
            </view>
            
            <view class="form-group">
              <text class="form-label">交易方式</text>
              <view class="form-radio-group">
                <radio-group :value="purchaseRequest.transactionMethod" @change="handleTransactionMethodChange">
                  <label class="radio-option">
                    <radio value="face" />
                    <text class="radio-label">当面交易</text>
                  </label>
                  <label class="radio-option">
                    <radio value="delivery" />
                    <text class="radio-label">校内配送</text>
                  </label>
                </radio-group>
              </view>
            </view>
            
            <view class="form-group">
              <text class="form-label">留言信息</text>
              <textarea 
                v-model="purchaseRequest.message" 
                class="form-textarea"
                placeholder="请输入您的留言信息，例如交易时间、地点等..."
                rows="4"
              ></textarea>
            </view>
          </view>
          
          <view class="purchase-summary">
            <view class="purchase-total-row">
              <text class="purchase-total-label">应付总额</text>
              <view class="purchase-total-price">
                <text class="purchase-total-symbol">¥</text>
                <text class="purchase-total-value">{{ totalPrice }}</text>
              </view>
            </view>
          </view>
        </view>
        
        <view class="dialog-footer">
          <button class="purchase-cancel-btn" @click="purchaseRequestVisible = false">
            取消
          </button>
          <button class="purchase-submit-btn" @click="submitPurchaseRequest">
            <text class="btn-icon">✓</text>
            提交申请
          </button>
        </view>
      </view>
    </view>

    <!-- 购买成功弹窗 -->
    <view v-if="purchaseSuccessVisible" class="dialog-overlay" @click="purchaseSuccessVisible = false">
      <view class="dialog-content" @click.stop>
        <view class="dialog-header">
          <text class="dialog-title">申请购买成功</text>
          <text class="dialog-close" @click="purchaseSuccessVisible = false">✕</text>
        </view>
        <view class="purchase-success-content">
          <view class="success-header">
            <view class="success-icon">
              <text class="success-check">✓</text>
            </view>
            <text class="success-title">申请购买成功！</text>
            <text class="success-desc">卖家会尽快与您联系，请保持通讯畅通</text>
          </view>
          
          <view class="success-info">
            <view class="info-section">
              <text class="info-title">商品信息</text>
              <view class="success-items">
                <view 
                  v-for="(item, index) in purchaseSuccessInfo.items" 
                  :key="index" 
                  class="success-item"
                >
                  <view class="success-item-image">
                    <image :src="getProductImage(item.product)" :alt="item.product?.name" class="success-item-img"></image>
                  </view>
                  <view class="success-item-info">
                    <text class="success-item-name">{{ item.product?.name }}</text>
                    <text class="success-item-price">¥{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</text>
                  </view>
                </view>
              </view>
            </view>
            
            <view class="info-section">
              <text class="info-title">申请详情</text>
              <view class="info-details">
                <view class="info-row">
                  <text class="info-label">联系方式：</text>
                  <text class="info-value">{{ getContactMethodText(purchaseSuccessInfo.contactMethod) }}</text>
                </view>
                <view class="info-row">
                  <text class="info-label">交易方式：</text>
                  <text class="info-value">{{ getTransactionMethodText(purchaseSuccessInfo.transactionMethod) }}</text>
                </view>
                <view class="info-row" v-if="purchaseSuccessInfo.message">
                  <text class="info-label">留言信息：</text>
                  <text class="info-value">{{ purchaseSuccessInfo.message }}</text>
                </view>
                <view class="info-row">
                  <text class="info-label">总金额：</text>
                  <text class="info-value total-price">¥{{ purchaseSuccessInfo.totalPrice }}</text>
                </view>
              </view>
            </view>
            
            <view class="info-section">
              <text class="info-title">温馨提示</text>
              <view class="tips-list">
                <text class="tips-item">请在24小时内保持通讯畅通</text>
                <text class="tips-item">交易时请选择安全的公共场所</text>
                <text class="tips-item">建议使用平台聊天功能沟通</text>
                <text class="tips-item">收到商品后请及时确认</text>
              </view>
            </view>
          </view>
        </view>
        
        <view class="dialog-footer">
          <button class="success-btn" @click="goToHome">
            <text class="btn-icon">🏠</text>
            去首页
          </button>
          <button class="success-btn primary" @click="viewMessages">
            <text class="btn-icon">💬</text>
            查看消息
          </button>
        </view>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { getCartItems, updateCartItem, removeFromCart, clearCart } from '../../api/cart'
import { createTransaction } from '../../api/transactions'

const userStore = useUserStore()

// 响应式数据
const cartItems = ref([])
const loading = ref(false)
const checkoutDialogVisible = ref(false)
const purchaseRequestVisible = ref(false)
const purchaseSuccessVisible = ref(false)
const purchaseRequest = ref({
  message: '',
  contactMethod: 'chat',
  transactionMethod: 'face'
})
const purchaseSuccessInfo = ref({
  items: [],
  totalPrice: '',
  contactMethod: '',
  transactionMethod: '',
  message: ''
})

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

// 计算属性
const selectedItems = computed(() => {
  return cartItems.value.filter(item => item.selected && item.product?.status === 1)
})

const totalPrice = computed(() => {
  return selectedItems.value.reduce((total, item) => {
    return total + (item.product?.price || 0) * item.quantity
  }, 0).toFixed(2)
})

const selectAll = computed({
  get() {
    const validItems = cartItems.value.filter(item => item.product?.status === 1)
    return validItems.length > 0 && validItems.every(item => item.selected)
  },
  set(val) {
    // 由 handleSelectAll 处理
  }
})

// 加载购物车数据
const loadCartData = async () => {
  loading.value = true
  try {
    if (!userStore.isLoggedIn) {
      cartItems.value = []
      return
    }
    
    const response = await getCartItems()
    // request.js 已经处理了响应，返回的是 data.data（数组本身）
    if (Array.isArray(response)) {
      cartItems.value = response
      // 为每个商品添加 selected 属性
      cartItems.value.forEach(item => {
        if (item.product?.status === 1) {
          item.selected = false
        }
      })
    } else {
      cartItems.value = []
    }
  } catch (error) {
    console.error('加载购物车失败:', error)
    uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const getProductImage = (product) => {
  if (!product) return '/static/images/placeholder.png'
  
  let imageUrl = ''
  
  if (product.images) {
    try {
      if (typeof product.images === 'string') {
        const images = JSON.parse(product.images)
        if (images && images.length > 0) {
          imageUrl = images[0]
        }
      } else if (Array.isArray(product.images) && product.images.length > 0) {
        imageUrl = product.images[0]
      }
    } catch (e) {
      // 不是JSON格式，直接使用
    }
  }
  
  if (!imageUrl && product.image) {
    imageUrl = product.image
  }
  
  if (imageUrl) {
    if (!imageUrl.startsWith('http://') && !imageUrl.startsWith('https://')) {
      imageUrl = imageUrl.replace('http://localhost:8880', '').replace('http://localhost:8083', '')
      if (!imageUrl.startsWith('/')) {
        imageUrl = '/' + imageUrl
      }
      imageUrl = 'http://localhost:8083' + imageUrl
    }
    return imageUrl
  }
  
  return '/static/images/placeholder.png'
}

const handleSelectAll = (val) => {
  cartItems.value.forEach(item => {
    if (item.product?.status === 1) {
      item.selected = !selectAll.value
    }
  })
}

const handleItemSelect = (item) => {
  if (item.product?.status === 1) {
    item.selected = !item.selected
  }
}

const decreaseQuantity = async (item) => {
  if (item.quantity > 1) {
    try {
      await updateCartItem(item.id, item.quantity - 1)
      item.quantity--
    } catch (error) {
      console.error('更新数量失败:', error)
      uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
    }
  } else {
    uni.showModal({
      title: '提示',
      content: '确定要删除这个商品吗？',
      success: (res) => {
        if (res.confirm) {
          removeItem(item.id)
        }
      }
    })
  }
}

const increaseQuantity = async (item) => {
  if (item.quantity < (item.product?.stock || 99)) {
    try {
      await updateCartItem(item.id, item.quantity + 1)
      item.quantity++
    } catch (error) {
      console.error('更新数量失败:', error)
      uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
    }
  }
}

const removeItem = async (itemId) => {
  try {
    await removeFromCart(itemId)
    cartItems.value = cartItems.value.filter(item => item.id !== itemId)
    uni.showToast({ title: '已删除', icon: 'success' })
  } catch (error) {
    console.error('删除商品失败:', error)
    uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
  }
}

const batchRemove = async () => {
  if (selectedItems.value.length === 0) {
    uni.showToast({ title: '请先选择要删除的商品', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '确认删除',
    content: `确定要删除选中的 ${selectedItems.value.length} 件商品吗？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          const itemIds = selectedItems.value.map(item => item.id)
          for (const id of itemIds) {
            await removeFromCart(id)
          }
          // 重新加载购物车数据
          await loadCartData()
          uni.showToast({ title: '已删除', icon: 'success' })
        } catch (error) {
          console.error('批量删除失败:', error)
          uni.showToast({ title: '删除失败，请稍后重试', icon: 'none' })
        }
      }
    }
  })
}

const clearAllCart = async () => {
  uni.showModal({
    title: '确认清空',
    content: '确定要清空购物车吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await clearCart()
          cartItems.value = []
          uni.showToast({ title: '购物车已清空', icon: 'success' })
        } catch (error) {
          console.error('清空购物车失败:', error)
          uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
        }
      }
    }
  })
}

const viewProduct = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const handleContactMethodChange = (e) => {
  purchaseRequest.value.contactMethod = e.detail.value
}

const handleTransactionMethodChange = (e) => {
  purchaseRequest.value.transactionMethod = e.detail.value
}

const goToHome = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

const goToUserProfile = (userId) => {
  // TODO: 跳转到用户个人中心
  uni.showToast({ title: '功能开发中', icon: 'none' })
}

const handleCheckout = () => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再结算',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  if (selectedItems.value.length === 0) {
    uni.showToast({ title: '请选择要结算的商品', icon: 'none' })
    return
  }
  checkoutDialogVisible.value = true
}

const confirmCheckout = () => {
  if (selectedItems.value.length > 0) {
    checkoutDialogVisible.value = false
    purchaseRequestVisible.value = true
  }
}

const submitPurchaseRequest = async () => {
  try {
    // 转换交易方式：face -> 1 (当面交易), delivery -> 2 (快递配送)
    const deliveryMethod = purchaseRequest.value.transactionMethod === 'face' ? 1 : 2
    const deliveryAddress = purchaseRequest.value.message || '待商议'
    
    // 为每个选中的商品创建交易
    const transactionPromises = selectedItems.value.map(item => {
      return createTransaction(
        item.productId,
        item.product?.price || 0,
        deliveryMethod,
        deliveryAddress,
        purchaseRequest.value.message || ''
      )
    })
    
    // 等待所有交易创建完成
    await Promise.all(transactionPromises)
    
    // 保存申请信息
    purchaseSuccessInfo.value = {
      items: [...selectedItems.value],
      totalPrice: totalPrice.value,
      contactMethod: purchaseRequest.value.contactMethod,
      transactionMethod: purchaseRequest.value.transactionMethod,
      message: purchaseRequest.value.message
    }
    
    purchaseRequestVisible.value = false
    purchaseSuccessVisible.value = true
    
    // 从购物车中移除已购买的商品
    const purchasedItemIds = selectedItems.value.map(item => item.id)
    for (const id of purchasedItemIds) {
      await removeFromCart(id)
    }
    
    // 重新加载购物车数据
    await loadCartData()
    
  } catch (error) {
    console.error('提交购买申请失败:', error)
    uni.showToast({ title: '提交购买申请失败，请重试', icon: 'none' })
  }
}

const getContactMethodText = (method) => {
  const methods = {
    chat: '平台聊天',
    phone: '电话联系',
    wechat: '微信联系'
  }
  return methods[method] || method
}

const getTransactionMethodText = (method) => {
  const methods = {
    face: '当面交易',
    delivery: '校内配送'
  }
  return methods[method] || method
}

const viewMessages = () => {
  purchaseSuccessVisible.value = false
  // 获取第一个商品的卖家信息
  if (purchaseSuccessInfo.value.items && purchaseSuccessInfo.value.items.length > 0) {
    const firstItem = purchaseSuccessInfo.value.items[0]
    if (firstItem.product && firstItem.product.user) {
      const sellerId = firstItem.product.user.id
      const sellerName = firstItem.product.user.username
      // 跳转到聊天页面（chat 不是 tabBar 页面）
      uni.navigateTo({
        url: `/pages/chat/chat?userId=${sellerId}&username=${encodeURIComponent(sellerName)}`
      })
      return
    }
  }
  // 如果没有卖家信息，使用 switchTab 跳转到消息页面（tabBar 页面）
  uni.switchTab({ url: '/pages/messages/messages' })
}

// 初始化
onMounted(() => {
  loadCartData()
})
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #FFF9F5 0%, #FFFFFF 100%);
  padding: 32rpx 24rpx 160rpx;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.cart-container {
  max-width: 1280rpx;
  margin: 0 auto;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
  padding-bottom: 24rpx;
  border-bottom: 2rpx solid rgba(255, 122, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24rpx;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.page-title {
  font-size: 32rpx;
  font-weight: 800;
  color: #1a1a1a;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.title-icon {
  font-size: 28rpx;
}

.cart-badge {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  padding: 8rpx 16rpx;
  border-radius: 24rpx;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.25);
  border: 2rpx solid white;
}

.badge-count {
  font-size: 20rpx;
  font-weight: 700;
  color: white;
  text-shadow: 0 1rpx 2rpx rgba(0, 0, 0, 0.2);
}

.badge-text {
  font-size: 13rpx;
  color: white;
  font-weight: 600;
  text-shadow: 0 1rpx 2rpx rgba(0, 0, 0, 0.2);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 10rpx 20rpx;
  background: white;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 12rpx;
  font-size: 14rpx;
  font-weight: 500;
  color: #666;
  transition: all 0.25s ease;
}

.action-btn:active {
  border-color: #FF7A00;
  color: #FF7A00;
  background: rgba(255, 122, 0, 0.05);
}

.btn-icon {
  font-size: 20rpx;
}

.empty-cart {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 500rpx;
}

.empty-content {
  text-align: center;
  padding: 60rpx;
}

.empty-illustration {
  position: relative;
  margin-bottom: 32rpx;
}

.empty-icon-wrapper {
  width: 140rpx;
  height: 140rpx;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF5EE 0%, #FFE8D6 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.empty-icon {
  font-size: 64rpx;
  color: #FFB380;
}

.empty-dots {
  display: flex;
  justify-content: center;
  gap: 8rpx;
  margin-top: 20rpx;
}

.dot {
  width: 8rpx;
  height: 8rpx;
  background: #FFD4B8;
  border-radius: 50%;
  animation: bounce 1.4s ease-in-out infinite both;
}

.dot:nth-child(1) { animation-delay: -0.32s; }
.dot:nth-child(2) { animation-delay: -0.16s; }
.dot:nth-child(3) { animation-delay: 0s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0.8); opacity: 0.5; }
  40% { transform: scale(1.2); opacity: 1; }
}

.empty-title {
  font-size: 24rpx;
  font-weight: 700;
  color: #333;
  margin: 0 0 12rpx 0;
}

.empty-desc {
  font-size: 15rpx;
  color: #999;
  margin: 0 0 32rpx 0;
}

.empty-actions {
  display: flex;
  justify-content: center;
}

.browse-btn {
  display: inline-flex;
  align-items: center;
  gap: 8rpx;
  padding: 14rpx 32rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 14rpx;
  font-size: 16rpx;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.3);
}

.browse-btn:active {
  transform: translateY(-3rpx);
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.4);
}

.cart-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.cart-main {
  background: white;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 20rpx rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.cart-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 24rpx;
  background: #FAFAFA;
  border-bottom: 1rpx solid #F0F0F0;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.select-all-wrapper {
  display: flex;
  align-items: center;
  gap: 10rpx;
  cursor: pointer;
}

.checkbox {
  width: 40rpx;
  height: 40rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: white;
  transition: all 0.2s ease;
}

.checkbox.checked {
  background: #FF7A00;
  border-color: #FF7A00;
}

.checkbox.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.select-all-text {
  font-size: 14rpx;
  font-weight: 600;
  color: #333;
}

.selected-info {
  font-size: 13rpx;
  color: #999;
  padding-left: 20rpx;
  border-left: 1rpx solid #E5E5E5;
}

.selected-count {
  color: #FF7A00;
  font-weight: 700;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.batch-action-btn {
  display: flex;
  align-items: center;
  gap: 6rpx;
  padding: 8rpx 16rpx;
  background: transparent;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 10rpx;
  font-size: 13rpx;
  font-weight: 500;
  color: #666;
  transition: all 0.25s ease;
}

.batch-action-btn:active:not(:disabled) {
  border-color: #FF4444;
  color: #FF4444;
  background: rgba(255, 68, 68, 0.05);
}

.batch-action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.cart-items {
  padding: 8rpx 0;
}

.cart-item-card {
  display: flex;
  align-items: flex-start;
  gap: 20rpx;
  padding: 24rpx;
  border-bottom: 1rpx solid #F5F5F5;
  transition: all 0.3s ease;
  position: relative;
}

.cart-item-card:last-child {
  border-bottom: none;
}

.cart-item-card:active {
  background: #FAFAFA;
}

.cart-item-card.item-selected {
  background: linear-gradient(90deg, rgba(255, 122, 0, 0.03) 0%, transparent 100%);
}

.cart-item-card.item-disabled {
  opacity: 0.6;
  pointer-events: none;
}

.item-left {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  flex-shrink: 0;
}

.item-checkbox-wrapper {
  display: flex;
  justify-content: center;
  padding-top: 40rpx;
}

.item-image-section {
  cursor: pointer;
}

.image-container {
  position: relative;
  width: 160rpx;
  height: 160rpx;
  border-radius: 14rpx;
  overflow: hidden;
  background: #F8F8F8;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.image-container:active .product-image {
  transform: scale(1.08);
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-container:active .image-overlay {
  opacity: 1;
}

.overlay-icon {
  font-size: 24rpx;
  color: white;
}

.status-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-text {
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 6rpx 14rpx;
  border-radius: 20rpx;
  font-size: 12rpx;
  font-weight: 500;
}

.item-middle {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.item-content {
  cursor: pointer;
}

.item-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 12rpx 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  cursor: pointer;
  transition: color 0.25s ease;
}

.item-title:active {
  color: #FF7A00;
}

.item-tags {
  display: flex;
  gap: 8rpx;
  flex-wrap: wrap;
}

.tag {
  padding: 4rpx 10rpx;
  border-radius: 6rpx;
  font-size: 22rpx;
  font-weight: 600;
}

.tag-condition {
  background: linear-gradient(135deg, #FFF5EE 0%, #FFE8D6 100%);
  color: #FF7A00;
}

.tag-category {
  background: #F0F0F0;
  color: #666;
}

.item-seller {
  display: flex;
  align-items: center;
  gap: 10rpx;
  padding: 10rpx 12rpx;
  background: #F8F8F8;
  border-radius: 10rpx;
}

.seller-avatar {
  width: 40rpx;
  height: 40rpx;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.25s ease;
  flex-shrink: 0;
}

.seller-avatar:active {
  transform: scale(1.1);
}

.seller-avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 18rpx;
  font-weight: 600;
  color: white;
}

.seller-name {
  font-size: 24rpx;
  font-weight: 600;
  color: #333;
}

.item-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 20rpx;
  flex-shrink: 0;
}

.item-price-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12rpx;
}

.price-display {
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
  gap: 2rpx;
}

.price-symbol {
  font-size: 24rpx;
  font-weight: 600;
  color: #FF7A00;
}

.price-value {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF7A00;
}

.quantity-control {
  display: flex;
  align-items: center;
  background: #F5F5F5;
  border-radius: 10rpx;
  overflow: hidden;
}

.qty-btn {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  font-size: 28rpx;
  color: #666;
  transition: all 0.2s ease;
}

.qty-btn:active:not(.disabled) {
  background: #E8E8E8;
  color: #FF7A00;
}

.qty-btn.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.qty-input {
  width: 60rpx;
  height: 48rpx;
  text-align: center;
  border: none;
  background: transparent;
  font-size: 26rpx;
  font-weight: 600;
  color: #333;
}

.item-subtotal-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12rpx;
}

.subtotal-display {
  display: flex;
  align-items: baseline;
  justify-content: flex-end;
  gap: 4rpx;
}

.subtotal-label {
  font-size: 22rpx;
  color: #999;
}

.subtotal-symbol {
  font-size: 24rpx;
  font-weight: 600;
  color: #FF4444;
}

.subtotal-value {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF4444;
}

.item-action-btn {
  width: 48rpx;
  height: 48rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 10rpx;
  transition: all 0.25s ease;
  color: #999;
}

.item-action-btn:active {
  border-color: #FF4444;
  color: #FF4444;
  background: rgba(255, 68, 68, 0.05);
}

.cart-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120rpx;
  background: white;
  border-top: 1rpx solid #F0F0F0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24rpx;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.footer-left {
  display: flex;
  align-items: center;
}

.footer-center {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4rpx;
}

.total-info {
  display: flex;
  align-items: baseline;
  gap: 4rpx;
}

.total-label {
  font-size: 26rpx;
  font-weight: 600;
  color: #333;
}

.total-symbol {
  font-size: 26rpx;
  font-weight: 700;
  color: #FF4444;
}

.total-value {
  font-size: 36rpx;
  font-weight: 800;
  color: #FF4444;
}

.selected-count-text {
  font-size: 22rpx;
  color: #999;
}

.footer-right {
  display: flex;
  align-items: center;
}

.checkout-btn {
  padding: 20rpx 48rpx;
  background: #E0E0E0;
  border: none;
  border-radius: 14rpx;
  font-size: 28rpx;
  font-weight: 700;
  color: #999;
  cursor: not-allowed;
  transition: all 0.3s ease;
}

.checkout-btn.btn-active {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  cursor: pointer;
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.3);
}

.checkout-btn.btn-active:active {
  transform: translateY(-2rpx);
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.4);
}

/* 弹窗样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog-content {
  background: white;
  border-radius: 20rpx;
  width: 95%;
  max-width: 680rpx;
  max-height: 80vh;
  overflow-y: auto;
  position: relative;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 28rpx 0;
  border-bottom: none;
}

.dialog-title {
  font-size: 20rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.dialog-close {
  font-size: 24rpx;
  color: #999;
  cursor: pointer;
  padding: 8rpx;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12rpx;
  padding: 0 28rpx 24rpx;
  margin-top: 20rpx;
}

.checkout-content {
  max-height: 400rpx;
  overflow-y: auto;
  padding: 20rpx 28rpx;
}

.checkout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.checkout-title {
  font-size: 16rpx;
  font-weight: 600;
  color: #333;
}

.checkout-count {
  font-size: 13rpx;
  color: #999;
}

.checkout-items {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.checkout-item {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 16rpx;
  background: #F8F8F8;
  border-radius: 14rpx;
}

.checkout-item-image {
  width: 70rpx;
  height: 70rpx;
  border-radius: 10rpx;
  overflow: hidden;
  flex-shrink: 0;
}

.checkout-item-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.checkout-item-info {
  flex: 1;
  min-width: 0;
}

.checkout-item-name {
  font-size: 14rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 8rpx;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.checkout-item-meta {
  display: flex;
  gap: 12rpx;
  font-size: 12rpx;
  color: #999;
}

.checkout-item-condition {
  color: #FF7A00;
}

.checkout-item-quantity {
  font-size: 14rpx;
  color: #666;
  flex-shrink: 0;
}

.checkout-item-price {
  font-size: 16rpx;
  font-weight: 700;
  color: #FF4444;
  flex-shrink: 0;
}

.checkout-summary {
  margin-top: 24rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #F0F0F0;
}

.checkout-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkout-total-label {
  font-size: 15rpx;
  font-weight: 600;
  color: #333;
}

.checkout-total-price {
  display: flex;
  align-items: baseline;
  gap: 2rpx;
}

.checkout-total-symbol {
  font-size: 16rpx;
  font-weight: 700;
  color: #FF4444;
}

.checkout-total-value {
  font-size: 26rpx;
  font-weight: 800;
  color: #FF4444;
}

.checkout-cancel-btn {
  padding: 12rpx 28rpx;
  background: white;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 12rpx;
  font-size: 14rpx;
  font-weight: 600;
  color: #666;
  transition: all 0.25s ease;
}

.checkout-cancel-btn:active {
  border-color: #FF7A00;
  color: #FF7A00;
}

.checkout-confirm-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 32rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border: none;
  border-radius: 12rpx;
  font-size: 14rpx;
  font-weight: 600;
  color: white;
  transition: all 0.25s ease;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.25);
}

.checkout-confirm-btn:active {
  transform: translateY(-2rpx);
  box-shadow: 0 6rpx 20rpx rgba(255, 122, 0, 0.35);
}

/* 申请购买弹窗样式 */
.purchase-content {
  max-height: 500rpx;
  overflow-y: auto;
  padding: 20rpx 28rpx;
}

.purchase-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.purchase-title {
  font-size: 16rpx;
  font-weight: 600;
  color: #333;
}

.purchase-count {
  font-size: 13rpx;
  color: #999;
}

.purchase-items {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
  margin-bottom: 24rpx;
}

.purchase-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 12rpx;
  background: #F8F8F8;
  border-radius: 12rpx;
}

.purchase-item-image {
  width: 60rpx;
  height: 60rpx;
  border-radius: 8rpx;
  overflow: hidden;
  flex-shrink: 0;
}

.purchase-item-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.purchase-item-info {
  flex: 1;
  min-width: 0;
}

.purchase-item-name {
  font-size: 14rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 4rpx;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.purchase-item-price {
  font-size: 14rpx;
  font-weight: 700;
  color: #FF4444;
}

.purchase-form {
  margin-bottom: 24rpx;
}

.form-group {
  margin-bottom: 20rpx;
}

.form-label {
  display: block;
  font-size: 14rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 10rpx;
}

.form-radio-group {
  display: flex;
  gap: 20rpx;
  flex-wrap: wrap;
}

.radio-option {
  display: flex;
  align-items: center;
  gap: 6rpx;
  cursor: pointer;
  font-size: 14rpx;
  color: #666;
}

.radio-option radio {
  accent-color: #FF7A00;
}

.form-textarea {
  width: 100%;
  padding: 12rpx;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 10rpx;
  font-size: 14rpx;
  color: #333;
  resize: vertical;
  transition: border-color 0.25s ease;
  box-sizing: border-box;
  min-height: 120rpx;
}

.form-textarea:focus {
  outline: none;
  border-color: #FF7A00;
  box-shadow: 0 0 0 3rpx rgba(255, 122, 0, 0.1);
}

.purchase-summary {
  margin-top: 20rpx;
  padding-top: 20rpx;
  border-top: 1rpx solid #F0F0F0;
}

.purchase-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.purchase-total-label {
  font-size: 15rpx;
  font-weight: 600;
  color: #333;
}

.purchase-total-price {
  display: flex;
  align-items: baseline;
  gap: 2rpx;
}

.purchase-total-symbol {
  font-size: 16rpx;
  font-weight: 700;
  color: #FF4444;
}

.purchase-total-value {
  font-size: 26rpx;
  font-weight: 800;
  color: #FF4444;
}

.purchase-cancel-btn {
  padding: 12rpx 28rpx;
  background: white;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 12rpx;
  font-size: 14rpx;
  font-weight: 600;
  color: #666;
  transition: all 0.25s ease;
}

.purchase-cancel-btn:active {
  border-color: #FF7A00;
  color: #FF7A00;
}

.purchase-submit-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 32rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border: none;
  border-radius: 12rpx;
  font-size: 14rpx;
  font-weight: 600;
  color: white;
  transition: all 0.25s ease;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.25);
}

.purchase-submit-btn:active {
  transform: translateY(-2rpx);
  box-shadow: 0 6rpx 20rpx rgba(255, 122, 0, 0.35);
}

/* 购买成功弹窗样式 */
.purchase-success-content {
  max-height: 500rpx;
  overflow-y: auto;
  padding: 20rpx 28rpx;
}

.success-header {
  text-align: center;
  margin-bottom: 28rpx;
  padding: 24rpx;
  background: linear-gradient(135deg, #E8F5E8 0%, #F0FFF4 100%);
  border-radius: 16rpx;
}

.success-icon {
  width: 60rpx;
  height: 60rpx;
  margin: 0 auto 16rpx;
  background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4rpx 16rpx rgba(76, 175, 80, 0.3);
}

.success-check {
  font-size: 32rpx;
  color: white;
  font-weight: bold;
}

.success-title {
  font-size: 20rpx;
  font-weight: 700;
  color: #2E7D32;
  margin: 0 0 8rpx 0;
}

.success-desc {
  font-size: 14rpx;
  color: #666;
  margin: 0;
}

.success-info {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.info-section {
  background: #F8F9FA;
  border-radius: 12rpx;
  padding: 20rpx;
}

.info-title {
  font-size: 16rpx;
  font-weight: 600;
  color: #333;
  margin: 0 0 16rpx 0;
  padding-bottom: 12rpx;
  border-bottom: 1rpx solid #E9ECEF;
}

.success-items {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.success-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 12rpx;
  background: white;
  border-radius: 8rpx;
  border: 1rpx solid #E9ECEF;
}

.success-item-image {
  width: 50rpx;
  height: 50rpx;
  border-radius: 6rpx;
  overflow: hidden;
  flex-shrink: 0;
}

.success-item-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.success-item-info {
  flex: 1;
  min-width: 0;
}

.success-item-name {
  font-size: 14rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 4rpx;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.success-item-price {
  font-size: 14rpx;
  font-weight: 700;
  color: #FF4444;
}

.info-details {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
}

.info-label {
  font-size: 14rpx;
  font-weight: 600;
  color: #666;
  min-width: 80rpx;
  flex-shrink: 0;
}

.info-value {
  font-size: 14rpx;
  color: #333;
  flex: 1;
  line-height: 1.4;
}

.info-value.total-price {
  color: #FF4444;
  font-weight: 700;
  font-size: 16rpx;
}

.success-footer {
  display: flex;
  justify-content: center;
  gap: 16rpx;
  padding: 0 28rpx 24rpx;
  margin-top: 20rpx;
}

.success-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 28rpx;
  background: white;
  border: 1.5rpx solid #E5E5E5;
  border-radius: 12rpx;
  font-size: 14rpx;
  font-weight: 600;
  color: #666;
  transition: all 0.25s ease;
}

.success-btn:active {
  border-color: #FF7A00;
  color: #FF7A00;
}

.success-btn.primary {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border: none;
  color: white;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.25);
}

.success-btn.primary:active {
  transform: translateY(-2rpx);
  box-shadow: 0 6rpx 20rpx rgba(255, 122, 0, 0.35);
  color: white;
}

/* 响应式设计 */
@media (max-width: 768rpx) {
  .dialog-content {
    width: 95%;
    max-height: 90vh;
  }
}
</style>