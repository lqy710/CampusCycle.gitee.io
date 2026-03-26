import axios from 'axios'

export const startTryOn = (tryOnData) => {
  return axios.post('/try-on/start', tryOnData)
}

export const saveTryOn = (tryOnId, name) => {
  return axios.post('/try-on/save', null, {
    params: { tryOnId, name }
  })
}

export const getTryOnHistory = (page = 1, size = 10) => {
  return axios.get('/try-on/history', {
    params: { page, size }
  })
}

export const deleteTryOn = (tryOnId) => {
  return axios.delete(`/try-on/${tryOnId}`)
}

export const getRecommendations = (productId, style) => {
  return axios.get('/try-on/recommendations', {
    params: { productId, style }
  })
}

export const getSettings = () => {
  return axios.get('/try-on/settings')
}

export const generateAiImage = (userDescription, clothDescription) => {
  return axios.post('/try-on/ai-generate', {
    userDescription,
    clothDescription
  })
}

export default {
  startTryOn,
  saveTryOn,
  getTryOnHistory,
  deleteTryOn,
  getRecommendations,
  getSettings,
  generateAiImage
}
