import { get, post } from '../utils/request'

export const getChatHistory = (params = {}) => {
  return get('/chat/history', params)
}

export const sendMessage = (data) => {
  return post('/chat', data)
}

export const saveChatHistory = (data) => {
  return post('/chat/save-history', data)
}

export const searchProducts = (params = {}) => {
  return get('/products/search', params)
}
