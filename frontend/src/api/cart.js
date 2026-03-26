import axios from 'axios'

// 获取购物车列表
export const getCartList = () => {
  return axios.get('/cart/list')
}

// 添加商品到购物车
export const addToCart = (productId, quantity = 1) => {
  return axios.post('/cart/add', {
    productId,
    quantity
  })
}

// 更新购物车商品数量
export const updateCartItemQuantity = (itemId, quantity) => {
  return axios.put(`/cart/update/${itemId}`, null, {
    params: { quantity }
  })
}

// 从购物车移除商品
export const removeFromCart = (itemId) => {
  return axios.delete(`/cart/remove/${itemId}`)
}

// 批量移除购物车商品
export const batchRemoveFromCart = (itemIds) => {
  return axios.delete('/cart/batch-remove', {
    data: itemIds
  })
}

// 清空购物车
export const clearCart = () => {
  return axios.delete('/cart/clear')
}

// 获取购物车商品数量
export const getCartCount = () => {
  return axios.get('/cart/count')
}

// 获取购物车总价
export const getCartTotal = () => {
  return axios.get('/cart/total')
}

export default {
  getCartList,
  addToCart,
  updateCartItemQuantity,
  removeFromCart,
  batchRemoveFromCart,
  clearCart,
  getCartCount,
  getCartTotal
}
