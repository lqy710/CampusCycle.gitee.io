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

// 获取交易的评价
export const getTransactionReview = (transactionId) => {
  return axios.get(`/reviews/transaction/${transactionId}`)
}

export default {
  getProductReviews,
  submitReview,
  getUserReviews,
  getTransactionReview
}