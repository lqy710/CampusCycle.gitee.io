<template>
  <div class="cart-container">
    <!-- 页面标题 -->
    <div class="cart-header">
      <h1>我的购物车</h1>
      <div class="cart-count-info" v-if="cartItems.length > 0">
        共 <span class="highlight">{{ cartItems.length }}</span> 件商品
      </div>
    </div>

    <!-- 空购物车状态 -->
    <div class="empty-cart" v-if="cartItems.length === 0 && !loading">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="goToHome">去逛逛</el-button>
      </el-empty>
    </div>

    <!-- 购物车内容 -->
    <div class="cart-content" v-else>
      <!-- 购物车列表 -->
      <div class="cart-list">
        <!-- 全选栏 -->
        <div class="select-all-bar">
          <el-checkbox 
            v-model="selectAll" 
            @change="handleSelectAll"
          >
            全选
          </el-checkbox>
          <el-button 
            link 
            type="danger" 
            @click="batchRemove"
            :disabled="selectedItems.length === 0"
          >
            删除选中
          </el-button>
        </div>

        <!-- 商品列表 -->
        <div class="cart-items">
          <div 
            v-for="item in cartItems" 
            :key="item.id" 
            class="cart-item"
            :class="{ 'item-disabled': item.product?.status !== 1 }"
          >
            <!-- 选择框 -->
            <el-checkbox 
              v-model="item.selected" 
              @change="handleItemSelect"
              :disabled="item.product?.status !== 1"
            />

            <!-- 商品图片 -->
            <div class="item-image" @click="viewProduct(item.productId)">
              <img 
                :src="getProductImage(item.product)" 
                :alt="item.product?.name"
              >
              <div class="item-status-tag" v-if="item.product?.status !== 1">
                <el-tag type="info" size="small">
                  {{ item.product?.status === 0 ? '待审核' : item.product?.status === -1 ? '已下架' : '已售出' }}
                </el-tag>
              </div>
            </div>

            <!-- 商品信息 -->
            <div class="item-info">
              <h3 class="item-name" @click="viewProduct(item.productId)">
                {{ item.product?.name || '商品已下架' }}
              </h3>
              <div class="item-meta">
                <span class="item-degree" v-if="item.product?.newDegree">
                  {{ item.product.newDegree }}
                </span>
                <span class="item-seller" v-if="item.product?.user">
                  卖家：{{ item.product.user.username }}
                </span>
              </div>
              <div class="item-price">¥{{ item.product?.price || 0 }}</div>
            </div>

            <!-- 数量控制 -->
            <div class="item-quantity">
              <el-input-number
                v-model="item.quantity"
                :min="1"
                :max="item.product?.stock || 99"
                size="small"
                @change="(val) => updateQuantity(item.id, val)"
                :disabled="item.product?.status !== 1"
              />
            </div>

            <!-- 小计 -->
            <div class="item-subtotal">
              <span class="subtotal-label">小计：</span>
              <span class="subtotal-price">¥{{ (item.product?.price || 0) * item.quantity }}</span>
            </div>

            <!-- 操作按钮 -->
            <div class="item-actions">
              <el-button 
                link 
                type="danger" 
                @click="removeItem(item.id)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 结算栏 -->
      <div class="cart-footer">
        <div class="footer-left">
          <el-checkbox 
            v-model="selectAll" 
            @change="handleSelectAll"
          >
            全选
          </el-checkbox>
          <el-button 
            link 
            type="danger" 
            @click="clearAllCart"
          >
            清空购物车
          </el-button>
        </div>
        <div class="footer-right">
          <div class="total-info">
            <span>已选 <span class="highlight">{{ selectedItems.length }}</span> 件</span>
            <span class="total-price">
              合计：<span class="price">¥{{ totalPrice }}</span>
            </span>
          </div>
          <el-button 
            type="primary" 
            size="large"
            @click="handleCheckout"
            :disabled="selectedItems.length === 0"
          >
            去结算
          </el-button>
        </div>
      </div>
    </div>

    <!-- 结算对话框 -->
    <el-dialog
      v-model="checkoutDialogVisible"
      title="确认订单"
      width="600px"
    >
      <div class="checkout-content">
        <div class="checkout-items">
          <h4>商品清单</h4>
          <div 
            v-for="item in selectedItems" 
            :key="item.id" 
            class="checkout-item"
          >
            <img :src="getProductImage(item.product)" class="checkout-item-image">
            <div class="checkout-item-info">
              <div class="checkout-item-name">{{ item.product?.name }}</div>
              <div class="checkout-item-meta">
                <span>数量：{{ item.quantity }}</span>
                <span class="checkout-item-price">¥{{ (item.product?.price || 0) * item.quantity }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <el-divider />
        
        <div class="checkout-total">
          <span>总计：</span>
          <span class="total-amount">¥{{ totalPrice }}</span>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="checkoutDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckout">确认购买</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import cartApi from '../api/cart'

const router = useRouter()
const cartItems = ref([])
const loading = ref(false)
const checkoutDialogVisible = ref(false)

// 计算选中的商品
const selectedItems = computed(() => {
  return cartItems.value.filter(item => item.selected && item.product?.status === 1)
})

// 计算总价
const totalPrice = computed(() => {
  return selectedItems.value.reduce((total, item) => {
    return total + (item.product?.price || 0) * item.quantity
  }, 0).toFixed(2)
})

// 全选状态
const selectAll = computed({
  get() {
    const validItems = cartItems.value.filter(item => item.product?.status === 1)
    return validItems.length > 0 && validItems.every(item => item.selected)
  },
  set(val) {
    // 由 handleSelectAll 处理
  }
})

// 加载购物车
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

// 获取商品图片
const getProductImage = (product) => {
  if (!product) return 'https://via.placeholder.com/100'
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
  return 'https://via.placeholder.com/100'
}

// 全选/取消全选
const handleSelectAll = (val) => {
  cartItems.value.forEach(item => {
    if (item.product?.status === 1) {
      item.selected = val
    }
  })
}

// 单项选择
const handleItemSelect = () => {
  // 自动更新全选状态
}

// 更新数量
const updateQuantity = async (itemId, quantity) => {
  try {
    await cartApi.updateCartItemQuantity(itemId, quantity)
    ElMessage.success('数量已更新')
  } catch (error) {
    console.error('更新数量失败:', error)
    ElMessage.error('更新数量失败')
    loadCart() // 重新加载恢复原状态
  }
}

// 删除单个商品
const removeItem = async (itemId) => {
  try {
    await ElMessageBox.confirm('确定要删除这件商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartApi.removeFromCart(itemId)
    ElMessage.success('已删除')
    loadCart()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 批量删除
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
    ElMessage.success('已删除')
    loadCart()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 清空购物车
const clearAllCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartApi.clearCart()
    ElMessage.success('购物车已清空')
    cartItems.value = []
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空购物车失败:', error)
      ElMessage.error('清空购物车失败')
    }
  }
}

// 查看商品详情
const viewProduct = (productId) => {
  router.push(`/product/${productId}`)
}

// 去首页
const goToHome = () => {
  router.push('/')
}

// 去结算
const handleCheckout = () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  checkoutDialogVisible.value = true
}

// 确认结算
const confirmCheckout = async () => {
  // 这里可以跳转到订单确认页面或直接创建交易
  // 目前简单实现：跳转到第一个选中商品的详情页发起交易
  if (selectedItems.value.length > 0) {
    const firstItem = selectedItems.value[0]
    checkoutDialogVisible.value = false
    ElMessage.success('请与卖家联系完成交易')
    router.push(`/product/${firstItem.productId}`)
  }
}

onMounted(() => {
  loadCart()
})
</script>

<style scoped>
.cart-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 20px;
  min-height: calc(100vh - 200px);
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 2px solid #ff7a00;
}

.cart-header h1 {
  font-size: 24px;
  color: #333;
  margin: 0;
}

.cart-count-info {
  color: #666;
}

.cart-count-info .highlight {
  color: #ff7a00;
  font-weight: bold;
  font-size: 18px;
}

.empty-cart {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.cart-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.cart-list {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.select-all-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f8f9fa;
  border-bottom: 1px solid #eee;
}

.cart-items {
  padding: 10px 0;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: background-color 0.3s;
}

.cart-item:hover {
  background-color: #fafafa;
}

.cart-item.item-disabled {
  opacity: 0.6;
}

.item-image {
  width: 100px;
  height: 100px;
  margin: 0 20px;
  border-radius: 8px;
  overflow: hidden;
  position: relative;
  cursor: pointer;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-status-tag {
  position: absolute;
  top: 5px;
  left: 5px;
}

.item-info {
  flex: 1;
  min-width: 200px;
}

.item-name {
  font-size: 16px;
  color: #333;
  margin: 0 0 8px 0;
  cursor: pointer;
  transition: color 0.3s;
}

.item-name:hover {
  color: #ff7a00;
}

.item-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 8px;
  font-size: 13px;
  color: #999;
}

.item-degree {
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 4px;
}

.item-price {
  font-size: 18px;
  color: #ff7a00;
  font-weight: bold;
}

.item-quantity {
  margin: 0 20px;
}

.item-subtotal {
  min-width: 120px;
  text-align: right;
  margin-right: 20px;
}

.subtotal-label {
  color: #999;
  font-size: 13px;
}

.subtotal-price {
  font-size: 18px;
  color: #ff7a00;
  font-weight: bold;
}

.item-actions {
  min-width: 60px;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: sticky;
  bottom: 20px;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.total-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 5px;
}

.total-price {
  font-size: 14px;
}

.total-price .price {
  font-size: 24px;
  color: #ff7a00;
  font-weight: bold;
}

.highlight {
  color: #ff7a00;
  font-weight: bold;
}

/* 结算对话框样式 */
.checkout-content {
  max-height: 400px;
  overflow-y: auto;
}

.checkout-items h4 {
  margin: 0 0 15px 0;
  color: #333;
}

.checkout-item {
  display: flex;
  gap: 15px;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.checkout-item-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  object-fit: cover;
}

.checkout-item-info {
  flex: 1;
}

.checkout-item-name {
  font-size: 14px;
  color: #333;
  margin-bottom: 8px;
}

.checkout-item-meta {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #666;
}

.checkout-item-price {
  color: #ff7a00;
  font-weight: bold;
}

.checkout-total {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 10px;
  font-size: 16px;
}

.total-amount {
  font-size: 24px;
  color: #ff7a00;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .cart-container {
    padding: 10px;
  }

  .cart-item {
    flex-wrap: wrap;
    padding: 15px;
  }

  .item-image {
    width: 80px;
    height: 80px;
    margin: 0 10px;
  }

  .item-info {
    min-width: 150px;
  }

  .item-quantity,
  .item-subtotal,
  .item-actions {
    margin: 10px 0 0 0;
  }

  .cart-footer {
    flex-direction: column;
    gap: 15px;
  }

  .footer-left,
  .footer-right {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
