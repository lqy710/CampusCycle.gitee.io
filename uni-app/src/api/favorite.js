import { get, post, del } from '../utils/request'

export const getFavorites = (page = 1, size = 10) => {
  return get('/favorites', { page, size })
}

export const addFavorite = (productId) => {
  return post(`/favorites/products/${productId}`)
}

export const removeFavorite = (productId) => {
  return del(`/favorites/products/${productId}`)
}

export const checkFavorite = (productId) => {
  return get(`/favorites/check/${productId}`)
}

export const getFavoriteProductIds = () => {
  return get('/favorites/product-ids')
}

export default {
  getFavorites,
  addFavorite,
  removeFavorite,
  checkFavorite,
  getFavoriteProductIds
}