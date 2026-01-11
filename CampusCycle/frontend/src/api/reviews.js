import axios from 'axios'

// 获取商品的所有评价
export const getProductReviews = (productId) => {
  return axios.get(`/reviews/product/${productId}`)
}

// 提交评价
export const submitReview = (reviewData) => {
  return axios.post('/reviews', reviewData)
}

// 获取用户的评价记录
export const getUserReviews = (userId) => {
  return axios.get(`/reviews/reviewer/${userId}`)
}

// 获取用户的平均评分
export const getUserAverageRating = (userId) => {
  return axios.get(`/reviews/average/${userId}`)
}

export default {
  getProductReviews,
  submitReview,
  getUserReviews,
  getUserAverageRating
}