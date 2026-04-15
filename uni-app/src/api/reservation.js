import { get, post, del } from '../utils/request'

export const getMyReservations = () => {
  return get('/reservations/my')
}

export const reserveProduct = (productId) => {
  return post(`/reservations/${productId}`)
}

export const cancelReservation = (productId) => {
  return del(`/reservations/${productId}`)
}

export const confirmTransaction = (productId) => {
  return post(`/reservations/${productId}/confirm`)
}

export const completeTransaction = (productId) => {
  return post(`/reservations/${productId}/complete`)
}

export default {
  getMyReservations,
  reserveProduct,
  cancelReservation,
  confirmTransaction,
  completeTransaction
}