<template>
  <div class="cart-page">
    <div class="cart-container">
      <div class="cart-header">
        <div class="header-left">
          <div class="title-section">
            <h1 class="page-title">
              <span class="title-icon">🛒</span>
              我的购物车
            </h1>
            <div class="cart-badge" v-if="cartItems.length > 0">
              <span class="badge-count">{{ cartItems.length }}</span>
              <span class="badge-text">件商品</span>
            </div>
          </div>
        </div>
        <div class="header-right" v-if="cartItems.length > 0">
          <button class="action-btn" @click="clearAllCart">
            <el-icon><Delete /></el-icon>
            清空购物车
          </button>
        </div>
      </div>

      <div class="empty-cart" v-if="cartItems.length === 0 && !loading">
        <div class="empty-content">
          <div class="empty-illustration">
            <div class="empty-icon-wrapper">
              <el-icon class="empty-icon"><ShoppingCart /></el-icon>
            </div>
            <div class="empty-dots">
              <span class="dot"></span>
              <span class="dot"></span>
              <span class="dot"></span>
            </div>
          </div>
          <h2 class="empty-title">购物车空空如也</h2>
          <p class="empty-desc">快去挑选心仪的宝贝吧～</p>
          <div class="empty-actions">
            <button class="browse-btn" @click="goToHome">
              <el-icon><Compass /></el-icon>
              去逛逛
            </button>
          </div>
        </div>
      </div>

      <div class="cart-content" v-else>
        <div class="cart-main">
          <div class="cart-toolbar">
            <div class="toolbar-left">
              <label class="select-all-wrapper">
                <el-checkbox 
                  v-model="selectAll" 
                  @change="handleSelectAll"
                  class="select-all-checkbox"
                />
                <span class="select-all-text">全选</span>
              </label>
              <div class="selected-info" v-if="selectedItems.length > 0">
                已选 <span class="selected-count">{{ selectedItems.length }}</span> 件
              </div>
            </div>
            <div class="toolbar-right">
              <button 
                class="batch-action-btn" 
                @click="batchRemove"
                :disabled="selectedItems.length === 0"
              >
                <el-icon><Delete /></el-icon>
                删除选中
              </button>
            </div>
          </div>

          <div class="cart-items">
            <TransitionGroup name="cart-item">
              <div 
                v-for="item in cartItems" 
                :key="item.id" 
                class="cart-item-card"
                :class="{ 
                  'item-disabled': item.product?.status !== 1,
                  'item-selected': item.selected 
                }"
              >
                <div class="item-checkbox-wrapper">
                  <el-checkbox 
                    v-model="item.selected" 
                    @change="handleItemSelect"
                    :disabled="item.product?.status !== 1"
                  />
                </div>

                <div class="item-image-section" @click="viewProduct(item.productId)">
                  <div class="image-container">
                    <img 
                      :src="getProductImage(item.product)" 
                      :alt="item.product?.name"
                      class="product-image"
                    >
                    <div class="image-overlay">
                      <el-icon><View /></el-icon>
                    </div>
                    <div class="status-overlay" v-if="item.product?.status !== 1">
                      <span class="status-text">
                        {{ item.product?.status === 0 ? '待审核' : item.product?.status === -1 ? '已下架' : '已售出' }}
                      </span>
                    </div>
                  </div>
                </div>

                <div class="item-content">
                  <div class="item-main-info">
                    <h3 class="item-title" @click="viewProduct(item.productId)">
                      {{ item.product?.name || '商品已下架' }}
                    </h3>
                    <div class="item-tags">
                      <span class="tag tag-condition" v-if="item.product?.newDegree">
                        {{ item.product.newDegree }}
                      </span>
                      <span class="tag tag-category" v-if="item.product?.categoryName">
                        {{ item.product.categoryName }}
                      </span>
                    </div>
                  </div>

                  <div class="item-seller" v-if="item.product?.user">
                    <div class="seller-avatar" @click.stop="goToUserProfile(item.product.user.id)">
                      <img 
                        v-if="item.product.user.avatar" 
                        :src="item.product.user.avatar" 
                        alt="卖家头像"
                      >
                      <span v-else class="avatar-placeholder">
                        {{ item.product.user.username?.charAt(0)?.toUpperCase() }}
                      </span>
                    </div>
                    <div class="seller-info">
                      <span class="seller-name">{{ item.product.user.username }}</span>
                      <span class="seller-label">卖家</span>
                    </div>
                  </div>
                </div>

                <div class="item-price-section">
                  <div class="price-display">
                    <span class="price-symbol">¥</span>
                    <span class="price-value">{{ item.product?.price || 0 }}</span>
                  </div>
                  <div class="unit-price-label">单价</div>
                </div>

                <div class="item-quantity-section">
                  <div class="quantity-control">
                    <button 
                      class="qty-btn qty-minus"
                      @click="decreaseQuantity(item)"
                      :disabled="item.quantity <= 1 || item.product?.status !== 1"
                    >
                      <el-icon><Minus /></el-icon>
                    </button>
                    <input 
                      type="text" 
                      class="qty-input"
                      :value="item.quantity"
                      @change="(e) => handleQuantityInput(item, e.target.value)"
                      :disabled="item.product?.status !== 1"
                    >
                    <button 
                      class="qty-btn qty-plus"
                      @click="increaseQuantity(item)"
                      :disabled="item.quantity >= (item.product?.stock || 99) || item.product?.status !== 1"
                    >
                      <el-icon><Plus /></el-icon>
                    </button>
                  </div>
                </div>

                <div class="item-subtotal-section">
                  <div class="subtotal-display">
                    <span class="subtotal-symbol">¥</span>
                    <span class="subtotal-value">{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</span>
                  </div>
                  <div class="subtotal-label">小计</div>
                </div>

                <div class="item-actions-section">
                  <button class="item-action-btn" @click="removeItem(item.id)">
                    <el-icon><Delete /></el-icon>
                  </button>
                </div>
              </div>
            </TransitionGroup>
          </div>
        </div>

        <div class="cart-sidebar">
          <div class="order-summary-card">
            <div class="summary-header">
              <h3 class="summary-title">订单摘要</h3>
            </div>
            
            <div class="summary-body">
              <div class="summary-row">
                <span class="summary-label">商品件数</span>
                <span class="summary-value">{{ selectedItems.length }} 件</span>
              </div>
              <div class="summary-row">
                <span class="summary-label">商品金额</span>
                <span class="summary-value">¥{{ totalPrice }}</span>
              </div>
              <div class="summary-row discount-row" v-if="selectedItems.length > 0">
                <span class="summary-label">
                  <el-icon><Discount /></el-icon>
                  校园专属优惠
                </span>
                <span class="summary-value discount-value">已享受最优价格</span>
              </div>
            </div>

            <div class="summary-divider"></div>

            <div class="summary-total">
              <div class="total-row">
                <span class="total-label">应付总额</span>
                <div class="total-price-display">
                  <span class="total-symbol">¥</span>
                  <span class="total-value">{{ totalPrice }}</span>
                </div>
              </div>
            </div>

            <button 
              class="checkout-btn"
              :class="{ 'btn-active': selectedItems.length > 0 }"
              @click="handleCheckout"
              :disabled="selectedItems.length === 0"
            >
              <span class="btn-text">去结算</span>
              <span class="btn-count" v-if="selectedItems.length > 0">({{ selectedItems.length }})</span>
            </button>
          </div>

          <div class="tips-card">
            <div class="tips-header">
              <el-icon><InfoFilled /></el-icon>
              <span>温馨提示</span>
            </div>
            <ul class="tips-list">
              <li>校园交易，当面交割更安全</li>
              <li>请确认商品成色后再交易</li>
              <li>建议使用平台聊天功能沟通</li>
            </ul>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="checkoutDialogVisible"
      title="确认订单"
      width="680px"
      class="checkout-dialog"
      :close-on-click-modal="false"
    >
      <div class="checkout-content">
        <div class="checkout-header">
          <h3 class="checkout-title">商品清单</h3>
          <span class="checkout-count">共 {{ selectedItems.length }} 件</span>
        </div>
        
        <div class="checkout-items">
          <div 
            v-for="item in selectedItems" 
            :key="item.id" 
            class="checkout-item"
          >
            <div class="checkout-item-image">
              <img :src="getProductImage(item.product)" :alt="item.product?.name">
            </div>
            <div class="checkout-item-info">
              <div class="checkout-item-name">{{ item.product?.name }}</div>
              <div class="checkout-item-meta">
                <span class="checkout-item-condition" v-if="item.product?.newDegree">
                  {{ item.product.newDegree }}
                </span>
                <span class="checkout-item-seller" v-if="item.product?.user">
                  卖家：{{ item.product.user.username }}
                </span>
              </div>
            </div>
            <div class="checkout-item-quantity">×{{ item.quantity }}</div>
            <div class="checkout-item-price">
              ¥{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}
            </div>
          </div>
        </div>
        
        <div class="checkout-summary">
          <div class="checkout-total-row">
            <span class="checkout-total-label">应付总额</span>
            <div class="checkout-total-price">
              <span class="checkout-total-symbol">¥</span>
              <span class="checkout-total-value">{{ totalPrice }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="checkout-footer">
          <button class="checkout-cancel-btn" @click="checkoutDialogVisible = false">
            取消
          </button>
          <button class="checkout-confirm-btn" @click="confirmCheckout">
            <el-icon><Check /></el-icon>
            确认购买
          </button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="purchaseRequestVisible"
      title="申请购买"
      width="680px"
      class="purchase-dialog"
      :close-on-click-modal="false"
    >
      <div class="purchase-content">
        <div class="purchase-header">
          <h3 class="purchase-title">申请购买信息</h3>
          <span class="purchase-count">共 {{ selectedItems.length }} 件商品</span>
        </div>
        
        <div class="purchase-items">
          <div 
            v-for="item in selectedItems" 
            :key="item.id" 
            class="purchase-item"
          >
            <div class="purchase-item-image">
              <img :src="getProductImage(item.product)" :alt="item.product?.name">
            </div>
            <div class="purchase-item-info">
              <div class="purchase-item-name">{{ item.product?.name }}</div>
              <div class="purchase-item-price">¥{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</div>
            </div>
          </div>
        </div>
        
        <div class="purchase-form">
          <div class="form-group">
            <label class="form-label">联系卖家方式</label>
            <div class="form-radio-group">
              <label class="radio-option">
                <input type="radio" v-model="purchaseRequest.contactMethod" value="chat">
                <span class="radio-label">平台聊天</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="purchaseRequest.contactMethod" value="phone">
                <span class="radio-label">电话联系</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="purchaseRequest.contactMethod" value="wechat">
                <span class="radio-label">微信联系</span>
              </label>
            </div>
          </div>
          
          <div class="form-group">
            <label class="form-label">交易方式</label>
            <div class="form-radio-group">
              <label class="radio-option">
                <input type="radio" v-model="purchaseRequest.transactionMethod" value="face">
                <span class="radio-label">当面交易</span>
              </label>
              <label class="radio-option">
                <input type="radio" v-model="purchaseRequest.transactionMethod" value="delivery">
                <span class="radio-label">校内配送</span>
              </label>
            </div>
          </div>
          
          <div class="form-group">
            <label class="form-label">留言信息</label>
            <textarea 
              v-model="purchaseRequest.message" 
              class="form-textarea"
              placeholder="请输入您的留言信息，例如交易时间、地点等..."
              rows="4"
            ></textarea>
          </div>
        </div>
        
        <div class="purchase-summary">
          <div class="purchase-total-row">
            <span class="purchase-total-label">应付总额</span>
            <div class="purchase-total-price">
              <span class="purchase-total-symbol">¥</span>
              <span class="purchase-total-value">{{ totalPrice }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="purchase-footer">
          <button class="purchase-cancel-btn" @click="purchaseRequestVisible = false">
            取消
          </button>
          <button class="purchase-submit-btn" @click="submitPurchaseRequest">
            <el-icon><Check /></el-icon>
            提交申请
          </button>
        </div>
      </template>
    </el-dialog>

    <el-dialog
      v-model="purchaseSuccessVisible"
      title="申请购买成功"
      width="680px"
      class="purchase-success-dialog"
      :close-on-click-modal="false"
    >
      <div class="purchase-success-content">
        <div class="success-header">
          <div class="success-icon">
            <el-icon class="success-check"><Check /></el-icon>
          </div>
          <h3 class="success-title">申请购买成功！</h3>
          <p class="success-desc">卖家会尽快与您联系，请保持通讯畅通</p>
        </div>
        
        <div class="success-info">
          <div class="info-section">
            <h4 class="info-title">商品信息</h4>
            <div class="success-items">
              <div 
                v-for="(item, index) in purchaseSuccessInfo.items" 
                :key="index" 
                class="success-item"
              >
                <div class="success-item-image">
                  <img :src="getProductImage(item.product)" :alt="item.product?.name">
                </div>
                <div class="success-item-info">
                  <div class="success-item-name">{{ item.product?.name }}</div>
                  <div class="success-item-price">¥{{ ((item.product?.price || 0) * item.quantity).toFixed(2) }}</div>
                </div>
              </div>
            </div>
          </div>
          
          <div class="info-section">
            <h4 class="info-title">申请详情</h4>
            <div class="info-details">
              <div class="info-row">
                <span class="info-label">联系方式：</span>
                <span class="info-value">{{ getContactMethodText(purchaseSuccessInfo.contactMethod) }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">交易方式：</span>
                <span class="info-value">{{ getTransactionMethodText(purchaseSuccessInfo.transactionMethod) }}</span>
              </div>
              <div class="info-row" v-if="purchaseSuccessInfo.message">
                <span class="info-label">留言信息：</span>
                <span class="info-value">{{ purchaseSuccessInfo.message }}</span>
              </div>
              <div class="info-row">
                <span class="info-label">总金额：</span>
                <span class="info-value total-price">¥{{ purchaseSuccessInfo.totalPrice }}</span>
              </div>
            </div>
          </div>
          
          <div class="info-section">
            <h4 class="info-title">温馨提示</h4>
            <ul class="tips-list">
              <li>请在24小时内保持通讯畅通</li>
              <li>交易时请选择安全的公共场所</li>
              <li>建议使用平台聊天功能沟通</li>
              <li>收到商品后请及时确认</li>
            </ul>
          </div>
        </div>
      </div>
      
      <template #footer>
        <div class="success-footer">
          <button class="success-btn" @click="goToHome">
            <el-icon><HomeFilled /></el-icon>
            去首页
          </button>
          <button class="success-btn primary" @click="viewMessages">
            <el-icon><Message /></el-icon>
            查看消息
          </button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Delete, ShoppingCart, Compass, View, Minus, Plus, 
  Discount, InfoFilled, Check, HomeFilled, Message 
} from '@element-plus/icons-vue'
import cartApi from '../api/cart'
import * as transactionApi from '../api/transactions'

const router = useRouter()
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

const loadCart = async () => {
  loading.value = true
  try {
    const response = await cartApi.getCartList()
    if (response && Array.isArray(response)) {
      cartItems.value = response.map(item => ({
        ...item,
        selected: false
      }))
    } else if (response && response.data) {
      cartItems.value = response.data.map(item => ({
        ...item,
        selected: false
      }))
    }
  } catch (error) {
    console.error('加载购物车失败:', error)
    ElMessage.error('加载购物车失败')
  } finally {
    loading.value = false
  }
}

const getProductImage = (product) => {
  if (!product) return 'https://via.placeholder.com/200x200?text=No+Image'
  if (product.images) {
    try {
      const images = JSON.parse(product.images)
      if (images && images.length > 0) {
        return images[0]
      }
    } catch (e) {
      // 不是JSON格式，直接使用
    }
  }
  if (product.image) return product.image
  return 'https://via.placeholder.com/200x200?text=No+Image'
}

const handleSelectAll = (val) => {
  cartItems.value.forEach(item => {
    if (item.product?.status === 1) {
      item.selected = val
    }
  })
}

const handleItemSelect = () => {
  // 自动更新全选状态
}

const decreaseQuantity = (item) => {
  if (item.quantity > 1) {
    updateQuantity(item.id, item.quantity - 1)
  }
}

const increaseQuantity = (item) => {
  if (item.quantity < (item.product?.stock || 99)) {
    updateQuantity(item.id, item.quantity + 1)
  }
}

const handleQuantityInput = (item, value) => {
  const num = parseInt(value) || 1
  const max = item.product?.stock || 99
  const quantity = Math.min(Math.max(num, 1), max)
  updateQuantity(item.id, quantity)
}

const updateQuantity = async (itemId, quantity) => {
  try {
    await cartApi.updateCartItemQuantity(itemId, quantity)
    const item = cartItems.value.find(i => i.id === itemId)
    if (item) {
      item.quantity = quantity
    }
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('更新数量失败')
    loadCart()
  }
}

const removeItem = async (itemId) => {
  try {
    await ElMessageBox.confirm('确定要删除这件商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartApi.removeFromCart(itemId)
    cartItems.value = cartItems.value.filter(item => item.id !== itemId)
    ElMessage.success('已删除')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const batchRemove = async () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedItems.value.length} 件商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const itemIds = selectedItems.value.map(item => item.id)
    await cartApi.batchRemoveFromCart(itemIds)
    cartItems.value = cartItems.value.filter(item => !itemIds.includes(item.id))
    ElMessage.success('已删除')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

const clearAllCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartApi.clearCart()
    cartItems.value = []
    ElMessage.success('购物车已清空')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空购物车失败:', error)
      ElMessage.error('清空购物车失败')
    }
  }
}

const viewProduct = (productId) => {
  router.push(`/product/${productId}`)
}

const goToHome = () => {
  router.push('/')
}

const goToUserProfile = (userId) => {
  router.push(`/profile/${userId}`)
}

const handleCheckout = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  checkoutDialogVisible.value = true
}

const confirmCheckout = async () => {
  if (selectedItems.value.length > 0) {
    checkoutDialogVisible.value = false
    purchaseRequestVisible.value = true
  }
}

const submitPurchaseRequest = async () => {
  try {
    // 保存申请信息
    purchaseSuccessInfo.value = {
      items: [...selectedItems.value],
      totalPrice: totalPrice.value,
      contactMethod: purchaseRequest.value.contactMethod,
      transactionMethod: purchaseRequest.value.transactionMethod,
      message: purchaseRequest.value.message
    }
    
    // 转换交易方式：face -> 1 (当面交易), delivery -> 2 (快递配送)
    const deliveryMethod = purchaseRequest.value.transactionMethod === 'face' ? 1 : 2
    const deliveryAddress = purchaseRequest.value.message || '待商议'
    
    // 为每个选中的商品创建交易
    const transactionPromises = selectedItems.value.map(item => {
      return transactionApi.createTransaction(
        item.productId,
        item.product?.price || 0,
        deliveryMethod,
        deliveryAddress,
        purchaseRequest.value.message || ''
      )
    })
    
    // 等待所有交易创建完成
    await Promise.all(transactionPromises)
    
    purchaseRequestVisible.value = false
    purchaseSuccessVisible.value = true
    
    // 不再清空购物车，等待交易完成后由后端处理
    // 标记购物车商品为"交易中"状态（前端显示用）
    const purchasedItemIds = selectedItems.value.map(item => item.id)
    cartItems.value.forEach(item => {
      if (purchasedItemIds.includes(item.id)) {
        item.transactionStatus = 'pending' // 标记为交易中
      }
    })
    
  } catch (error) {
    console.error('提交购买申请失败:', error)
    ElMessage.error('提交购买申请失败，请重试')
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
      router.push({
        path: '/messages',
        query: { sellerId, sellerName }
      })
      return
    }
  }
  // 如果没有卖家信息，直接跳转到消息页面
  router.push('/messages')
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=DM+Sans:wght@400;500;600;700;800&display=swap');

.cart-page {
  min-height: calc(100vh - 72px);
  background: linear-gradient(180deg, #FFF9F5 0%, #FFFFFF 100%);
  padding: 32px 24px 120px;
}

.cart-container {
  max-width: 1280px;
  margin: 0 auto;
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 2px solid rgba(255, 122, 0, 0.15);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24px;
}

.title-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-title {
  font-family: 'DM Sans', -apple-system, BlinkMacSystemFont, sans-serif;
  font-size: 32px;
  font-weight: 800;
  color: #1a1a1a;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.title-icon {
  font-size: 28px;
}

.cart-badge {
  display: flex;
  align-items: baseline;
  gap: 4px;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  padding: 8px 16px;
  border-radius: 24px;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.25);
  border: 2px solid white;
}

.badge-count {
  font-size: 20px;
  font-weight: 700;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

.badge-text {
  font-size: 13px;
  color: white;
  font-weight: 600;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.2);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: white;
  border: 1.5px solid #E5E5E5;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.25s ease;
}

.action-btn:hover {
  border-color: #FF7A00;
  color: #FF7A00;
  background: rgba(255, 122, 0, 0.05);
}

.empty-cart {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 500px;
}

.empty-content {
  text-align: center;
  padding: 60px;
}

.empty-illustration {
  position: relative;
  margin-bottom: 32px;
}

.empty-icon-wrapper {
  width: 140px;
  height: 140px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF5EE 0%, #FFE8D6 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.empty-icon {
  font-size: 64px;
  color: #FFB380;
}

.empty-dots {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 20px;
}

.dot {
  width: 8px;
  height: 8px;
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
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0 0 12px 0;
}

.empty-desc {
  font-size: 15px;
  color: #999;
  margin: 0 0 32px 0;
}

.empty-actions {
  display: flex;
  justify-content: center;
}

.browse-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 32px;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.3);
}

.browse-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.4);
}

.cart-content {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 24px;
  align-items: start;
}

.cart-main {
  background: white;
  border-radius: 20px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.cart-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: #FAFAFA;
  border-bottom: 1px solid #F0F0F0;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.select-all-wrapper {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.select-all-text {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.selected-info {
  font-size: 13px;
  color: #999;
  padding-left: 20px;
  border-left: 1px solid #E5E5E5;
}

.selected-count {
  color: #FF7A00;
  font-weight: 700;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.batch-action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: transparent;
  border: 1.5px solid #E5E5E5;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  color: #666;
  cursor: pointer;
  transition: all 0.25s ease;
}

.batch-action-btn:hover:not(:disabled) {
  border-color: #FF4444;
  color: #FF4444;
  background: rgba(255, 68, 68, 0.05);
}

.batch-action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.cart-items {
  padding: 8px 0;
}

.cart-item-card {
  display: grid;
  grid-template-columns: 50px 120px 1fr 100px 130px 120px 50px;
  align-items: center;
  gap: 20px;
  padding: 24px;
  border-bottom: 1px solid #F5F5F5;
  transition: all 0.3s ease;
  position: relative;
}

.cart-item-card:last-child {
  border-bottom: none;
}

.cart-item-card:hover {
  background: #FAFAFA;
}

.cart-item-card.item-selected {
  background: linear-gradient(90deg, rgba(255, 122, 0, 0.03) 0%, transparent 100%);
}

.cart-item-card.item-disabled {
  opacity: 0.6;
  pointer-events: none;
}

.item-checkbox-wrapper {
  display: flex;
  justify-content: center;
}

.item-image-section {
  cursor: pointer;
}

.image-container {
  position: relative;
  width: 100%;
  aspect-ratio: 1;
  border-radius: 14px;
  overflow: hidden;
  background: #F8F8F8;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.image-container:hover .product-image {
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

.image-container:hover .image-overlay {
  opacity: 1;
}

.image-overlay .el-icon {
  font-size: 24px;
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
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.item-content {
  min-width: 0;
}

.item-main-info {
  margin-bottom: 12px;
}

.item-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a1a1a;
  margin: 0 0 10px 0;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  cursor: pointer;
  transition: color 0.25s ease;
}

.item-title:hover {
  color: #FF7A00;
}

.item-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 11px;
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
  gap: 10px;
  padding: 10px 12px;
  background: #F8F8F8;
  border-radius: 10px;
}

.seller-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.25s ease;
}

.seller-avatar:hover {
  transform: scale(1.1);
}

.seller-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 14px;
  font-weight: 600;
  color: white;
}

.seller-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.seller-name {
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

.seller-label {
  font-size: 11px;
  color: #999;
}

.item-price-section {
  text-align: center;
}

.price-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.price-symbol {
  font-size: 14px;
  font-weight: 600;
  color: #FF7A00;
}

.price-value {
  font-size: 20px;
  font-weight: 700;
  color: #FF7A00;
}

.unit-price-label {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}

.item-quantity-section {
  display: flex;
  justify-content: center;
}

.quantity-control {
  display: flex;
  align-items: center;
  background: #F5F5F5;
  border-radius: 10px;
  overflow: hidden;
}

.qty-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #666;
}

.qty-btn:hover:not(:disabled) {
  background: #E8E8E8;
  color: #FF7A00;
}

.qty-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.qty-input {
  width: 48px;
  height: 36px;
  text-align: center;
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.qty-input:focus {
  outline: none;
}

.qty-input:disabled {
  opacity: 0.5;
}

.item-subtotal-section {
  text-align: center;
}

.subtotal-display {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 2px;
}

.subtotal-symbol {
  font-size: 14px;
  font-weight: 600;
  color: #FF4444;
}

.subtotal-value {
  font-size: 20px;
  font-weight: 700;
  color: #FF4444;
}

.subtotal-label {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
}

.item-actions-section {
  display: flex;
  justify-content: center;
}

.item-action-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1.5px solid #E5E5E5;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.25s ease;
  color: #999;
}

.item-action-btn:hover {
  border-color: #FF4444;
  color: #FF4444;
  background: rgba(255, 68, 68, 0.05);
}

.cart-sidebar {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 96px;
}

.order-summary-card {
  background: white;
  border-radius: 20px;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.04);
  overflow: hidden;
}

.summary-header {
  padding: 20px 24px;
  border-bottom: 1px solid #F0F0F0;
}

.summary-title {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
}

.summary-body {
  padding: 20px 24px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.summary-row:last-child {
  margin-bottom: 0;
}

.summary-label {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 6px;
}

.summary-value {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.discount-row .summary-label {
  color: #FF7A00;
}

.discount-value {
  color: #FF7A00;
  font-size: 12px;
}

.summary-divider {
  height: 1px;
  background: #F0F0F0;
  margin: 0 24px;
}

.summary-total {
  padding: 20px 24px;
}

.total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total-label {
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

.total-price-display {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.total-symbol {
  font-size: 16px;
  font-weight: 700;
  color: #FF4444;
}

.total-value {
  font-size: 28px;
  font-weight: 800;
  color: #FF4444;
}

.checkout-btn {
  width: calc(100% - 48px);
  margin: 0 24px 24px;
  padding: 16px;
  background: #E0E0E0;
  border: none;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 700;
  color: #999;
  cursor: not-allowed;
  transition: all 0.3s ease;
}

.checkout-btn.btn-active {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.3);
}

.checkout-btn.btn-active:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.4);
}

.tips-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.tips-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 14px;
  font-size: 14px;
  font-weight: 600;
  color: #666;
}

.tips-list {
  margin: 0;
  padding-left: 18px;
}

.tips-list li {
  font-size: 12px;
  color: #999;
  line-height: 1.8;
}

.checkout-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

.checkout-dialog :deep(.el-dialog__header) {
  padding: 24px 28px 0;
  border-bottom: none;
}

.checkout-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
}

.checkout-dialog :deep(.el-dialog__body) {
  padding: 20px 28px;
}

.checkout-content {
  max-height: 400px;
  overflow-y: auto;
}

.checkout-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.checkout-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.checkout-count {
  font-size: 13px;
  color: #999;
}

.checkout-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.checkout-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #F8F8F8;
  border-radius: 14px;
}

.checkout-item-image {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  overflow: hidden;
  flex-shrink: 0;
}

.checkout-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.checkout-item-info {
  flex: 1;
  min-width: 0;
}

.checkout-item-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.checkout-item-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.checkout-item-condition {
  color: #FF7A00;
}

.checkout-item-quantity {
  font-size: 14px;
  color: #666;
  flex-shrink: 0;
}

.checkout-item-price {
  font-size: 16px;
  font-weight: 700;
  color: #FF4444;
  flex-shrink: 0;
}

.checkout-summary {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid #F0F0F0;
}

.checkout-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkout-total-label {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.checkout-total-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.checkout-total-symbol {
  font-size: 16px;
  font-weight: 700;
  color: #FF4444;
}

.checkout-total-value {
  font-size: 26px;
  font-weight: 800;
  color: #FF4444;
}

.checkout-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 28px 24px;
}

.checkout-cancel-btn {
  padding: 12px 28px;
  background: white;
  border: 1.5px solid #E5E5E5;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #666;
  cursor: pointer;
  transition: all 0.25s ease;
}

.checkout-cancel-btn:hover {
  border-color: #FF7A00;
  color: #FF7A00;
}

.checkout-confirm-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 32px;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: white;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.25);
}

.checkout-confirm-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 122, 0, 0.35);
}

/* 申请购买对话框样式 */
.purchase-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

.purchase-dialog :deep(.el-dialog__header) {
  padding: 24px 28px 0;
  border-bottom: none;
}

.purchase-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
}

.purchase-dialog :deep(.el-dialog__body) {
  padding: 20px 28px;
}

.purchase-content {
  max-height: 500px;
  overflow-y: auto;
}

.purchase-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.purchase-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.purchase-count {
  font-size: 13px;
  color: #999;
}

.purchase-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.purchase-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #F8F8F8;
  border-radius: 12px;
}

.purchase-item-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.purchase-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.purchase-item-info {
  flex: 1;
  min-width: 0;
}

.purchase-item-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.purchase-item-price {
  font-size: 14px;
  font-weight: 700;
  color: #FF4444;
}

.purchase-form {
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
}

.form-radio-group {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.radio-option {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
}

.radio-option input[type="radio"] {
  accent-color: #FF7A00;
}

.form-textarea {
  width: 100%;
  padding: 12px;
  border: 1.5px solid #E5E5E5;
  border-radius: 10px;
  font-size: 14px;
  color: #333;
  resize: vertical;
  transition: border-color 0.25s ease;
  box-sizing: border-box;
}

.form-textarea:focus {
  outline: none;
  border-color: #FF7A00;
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.1);
}

.purchase-summary {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #F0F0F0;
}

.purchase-total-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.purchase-total-label {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.purchase-total-price {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.purchase-total-symbol {
  font-size: 16px;
  font-weight: 700;
  color: #FF4444;
}

.purchase-total-value {
  font-size: 26px;
  font-weight: 800;
  color: #FF4444;
}

.purchase-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 28px 24px;
}

.purchase-cancel-btn {
  padding: 12px 28px;
  background: white;
  border: 1.5px solid #E5E5E5;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #666;
  cursor: pointer;
  transition: all 0.25s ease;
}

.purchase-cancel-btn:hover {
  border-color: #FF7A00;
  color: #FF7A00;
}

.purchase-submit-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 32px;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: white;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.25);
}

.purchase-submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 122, 0, 0.35);
}

/* 购买成功对话框样式 */
.purchase-success-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
}

.purchase-success-dialog :deep(.el-dialog__header) {
  padding: 24px 28px 0;
  border-bottom: none;
}

.purchase-success-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  text-align: center;
  width: 100%;
}

.purchase-success-dialog :deep(.el-dialog__body) {
  padding: 20px 28px;
}

.purchase-success-content {
  max-height: 500px;
  overflow-y: auto;
}

.success-header {
  text-align: center;
  margin-bottom: 28px;
  padding: 24px;
  background: linear-gradient(135deg, #E8F5E8 0%, #F0FFF4 100%);
  border-radius: 16px;
}

.success-icon {
  width: 60px;
  height: 60px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.3);
}

.success-check {
  font-size: 32px;
  color: white;
}

.success-title {
  font-size: 20px;
  font-weight: 700;
  color: #2E7D32;
  margin: 0 0 8px 0;
}

.success-desc {
  font-size: 14px;
  color: #666;
  margin: 0;
}

.success-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-section {
  background: #F8F9FA;
  border-radius: 12px;
  padding: 20px;
}

.info-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid #E9ECEF;
}

.success-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.success-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: white;
  border-radius: 8px;
  border: 1px solid #E9ECEF;
}

.success-item-image {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.success-item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.success-item-info {
  flex: 1;
  min-width: 0;
}

.success-item-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.success-item-price {
  font-size: 14px;
  font-weight: 700;
  color: #FF4444;
}

.info-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.info-label {
  font-size: 14px;
  font-weight: 600;
  color: #666;
  min-width: 80px;
  flex-shrink: 0;
}

.info-value {
  font-size: 14px;
  color: #333;
  flex: 1;
  line-height: 1.4;
}

.info-value.total-price {
  color: #FF4444;
  font-weight: 700;
  font-size: 16px;
}

.tips-list {
  margin: 0;
  padding-left: 18px;
}

.tips-list li {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 8px;
}

.tips-list li:last-child {
  margin-bottom: 0;
}

.success-footer {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 0 28px 24px;
}

.success-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 28px;
  background: white;
  border: 1.5px solid #E5E5E5;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #666;
  cursor: pointer;
  transition: all 0.25s ease;
}

.success-btn:hover {
  border-color: #FF7A00;
  color: #FF7A00;
}

.success-btn.primary {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border: none;
  color: white;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.25);
}

.success-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 122, 0, 0.35);
  color: white;
}

.cart-item-enter-active,
.cart-item-leave-active {
  transition: all 0.4s ease;
}

.cart-item-enter-from,
.cart-item-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.cart-item-move {
  transition: transform 0.4s ease;
}

@media (max-width: 1200px) {
  .cart-content {
    grid-template-columns: 1fr;
  }
  
  .cart-sidebar {
    position: static;
  }
}

@media (max-width: 900px) {
  .cart-item-card {
    grid-template-columns: 40px 100px 1fr;
    grid-template-rows: auto auto;
    gap: 16px;
  }
  
  .item-price-section,
  .item-quantity-section,
  .item-subtotal-section,
  .item-actions-section {
    display: none;
  }
  
  .item-content {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .item-content::after {
    content: '';
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

@media (max-width: 640px) {
  .cart-page {
    padding: 20px 16px 100px;
  }
  
  .cart-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .page-title {
    font-size: 24px;
  }
  
  .cart-toolbar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .toolbar-left,
  .toolbar-right {
    justify-content: space-between;
  }
  
  .cart-item-card {
    grid-template-columns: 36px 80px 1fr;
    padding: 16px;
    gap: 12px;
  }
  
  .image-container {
    border-radius: 10px;
  }
  
  .item-title {
    font-size: 14px;
  }
  
  .item-seller {
    padding: 8px 10px;
  }
}
</style>
