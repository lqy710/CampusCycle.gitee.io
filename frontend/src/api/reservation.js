import axios from 'axios'

/**
 * 预订商品
 * @param {number} productId 商品ID
 * @returns {Promise}
 */
export function reserveProduct(productId) {
  return axios.post(`/reservations/${productId}`)
}

/**
 * 取消预订
 * @param {number} productId 商品ID
 * @returns {Promise}
 */
export function cancelReservation(productId) {
  return axios.delete(`/reservations/${productId}`)
}

/**
 * 确认交易（卖家操作）
 * @param {number} productId 商品ID
 * @returns {Promise}
 */
export function confirmTransaction(productId) {
  return axios.post(`/reservations/${productId}/confirm`)
}

/**
 * 完成交易
 * @param {number} productId 商品ID
 * @returns {Promise}
 */
export function completeTransaction(productId) {
  return axios.post(`/reservations/${productId}/complete`)
}

/**
 * 获取我的预订列表
 * @returns {Promise}
 */
export function getMyReservations() {
  return axios.get('/reservations/my')
}
