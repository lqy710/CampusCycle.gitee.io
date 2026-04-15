import { get, post, put, del } from '../utils/request'

// 获取评价列表
export const getReviews = (page = 1, size = 10, productId, userId) => {
  return get('/reviews', { page, size, productId, userId })
}

// 获取当前用户的评价列表
export const getUserReviews = (userId) => {
  if (userId) {
    return get('/reviews', { userId })
  }
  return get('/reviews')
}

// 创建评价
export const createReview = (transactionId, rating, content, images = '') => {
  return post('/reviews', { transactionId, rating, content, images })
}

// 更新评价
export const updateReview = (id, rating, content, images = []) => {
  return put(`/reviews/${id}`, { rating, content, images })
}

// 删除评价
export const deleteReview = (id) => {
  return del(`/reviews/${id}`)
}

// 获取评价详情
export const getReviewById = (id) => {
  return get(`/reviews/${id}`)
}

// 获取商品的平均评分
export const getProductAverageRating = (productId) => {
  return get(`/reviews/product/${productId}/average-rating`)
}

// 获取用户的评价统计
export const getUserReviewStatistics = (userId) => {
  return get(`/reviews/user/${userId}/statistics`)
}

// 获取商品评价
export const getProductReviews = (productId) => {
  return get('/reviews', { productId })
}

export default {
  getReviews,
  getUserReviews,
  createReview,
  updateReview,
  deleteReview,
  getReviewById,
  getProductAverageRating,
  getUserReviewStatistics,
  getProductReviews
}