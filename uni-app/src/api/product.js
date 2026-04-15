import { get, post, put, del } from '../utils/request'

// 获取所有商品（分页）
export const getAllProducts = (page = 1, size = 10, sortBy = 'latest') => {
  return get('/products/all', { page, size, sortBy })
}

// 获取商品（分页）
export const getProducts = (page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
  return get('/products', { page, size, minPrice, maxPrice, sortBy, status })
}

// 根据分类获取商品（分页）
export const getProductsByCategory = (categoryId, page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
  return get(`/products/category/${categoryId}`, { page, size, minPrice, maxPrice, sortBy, status })
}

// 多维度商品筛选（分页）
export const filterProducts = (params) => {
  return get('/products/filter', {
    categoryId: params.categoryId,
    page: params.page || 1,
    size: params.size || 10,
    minPrice: params.minPrice,
    maxPrice: params.maxPrice,
    campusId: params.campusId,
    transactionMethod: params.transactionMethod,
    newDegree: params.newDegree,
    brand: params.brand,
    sellerType: params.sellerType,
    sortBy: params.sortBy || 'latest',
    status: params.status
  })
}

// 根据ID获取商品
export const getProductById = (id) => {
  return get(`/products/${id}`)
}

// 搜索商品
export const searchProducts = (keyword, page = 1, size = 10, sortBy = 'latest') => {
  return get('/products/search', { keyword, page, size, sortBy })
}

// 创建商品
export const createProduct = (formData) => {
  return post('/products', formData)
}

// 更新商品
export const updateProduct = (id, formData) => {
  return put(`/products/${id}`, formData)
}

// 删除商品
export const deleteProduct = (id) => {
  return del(`/products/${id}`)
}

// 识别商品图片
export const recognizeProductImage = (formData) => {
  return post('/products/recognize-image', formData)
}

// 生成商品描述
export const generateProductDescription = (category, condition, basicDesc) => {
  return get('/products/generate-description', { category, condition, basicDesc })
}

// 获取热门商品
export const getHotProducts = (limit = 12) => {
  return get('/recommend/hot', { limit })
}

// 获取分类列表
export const getCategories = () => {
  return get('/categories')
}

// 获取价格推荐
export const getPriceSuggestion = (productId) => {
  return get(`/products/${productId}/price-suggestion`)
}

// 创建分类
export const createCategory = (categoryData) => {
  return post('/categories', categoryData)
}

// AI优化描述
export const optimizeDescription = (data) => {
  return post('/products/optimize-description', data)
}

// 识别商品
export const recognizeProduct = (formData) => {
  return post('/products/recognize-image', formData)
}

export default {
  getAllProducts,
  getProducts,
  getProductsByCategory,
  filterProducts,
  getProductById,
  searchProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  recognizeProductImage,
  generateProductDescription,
  getHotProducts,
  getCategories,
  getPriceSuggestion,
  createCategory,
  optimizeDescription,
  recognizeProduct
}