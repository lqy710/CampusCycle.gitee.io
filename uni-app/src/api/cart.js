import { get, post, put, del } from '../utils/request'

export const getCartItems = () => {
  return get('/cart/list')
}

export const addToCart = (productId, quantity = 1) => {
  return post('/cart/add', { productId, quantity })
}

export const updateCartItem = (cartItemId, quantity) => {
  return put(`/cart/update/${cartItemId}?quantity=${quantity}`)
}

export const removeFromCart = (cartItemId) => {
  return del(`/cart/remove/${cartItemId}`)
}

export const clearCart = () => {
  return del('/cart/clear')
}

export const getCartCount = () => {
  return get('/cart/count')
}

export default {
  getCartItems,
  addToCart,
  updateCartItem,
  removeFromCart,
  clearCart,
  getCartCount
}