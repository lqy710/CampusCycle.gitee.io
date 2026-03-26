import axios from 'axios'

// 添加收藏
export const addFavorite = (productId) => {
  return axios.post(`/favorites/products/${productId}`)
}

// 取消收藏
export const removeFavorite = (productId) => {
  return axios.delete(`/favorites/products/${productId}`)
}

// 获取收藏列表
export const getFavorites = () => {
  return axios.get('/favorites')
}

// 获取收藏的商品ID列表
export const getFavoriteProductIds = () => {
  return axios.get('/favorites/product-ids')
}

export default {
  addFavorite,
  removeFavorite,
  getFavorites,
  getFavoriteProductIds
}
