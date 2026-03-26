import axios from 'axios'

// 获取所有商品（分页）
export const getAllProducts = (page = 1, size = 10, sortBy = 'latest') => {
  return axios.get('/products/all', {
    params: { page, size, sortBy }
  })
}

// 获取商品（分页）
export const getProducts = (page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
  return axios.get('/products', {
    params: { page, size, minPrice, maxPrice, sortBy, status }
  })
}

// 根据分类获取商品（分页）
export const getProductsByCategory = (categoryId, page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
  return axios.get(`/products/category/${categoryId}`, {
    params: { page, size, minPrice, maxPrice, sortBy, status }
  })
}

// 多维度商品筛选（分页）
export const filterProducts = (params) => {
  return axios.get('/products/filter', {
    params: {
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
    }
  })
}

// 根据ID获取商品
export const getProductById = (id) => {
  return axios.get(`/products/${id}`)
}

// 搜索商品
export const searchProducts = (keyword, page = 1, size = 10, sortBy = 'latest') => {
  return axios.get('/products/search', {
    params: { keyword, page, size, sortBy }
  })
}

// 创建商品
export const createProduct = (formData) => {
  return axios.post('/products', formData)
}

// 更新商品
export const updateProduct = (id, formData) => {
  return axios.put(`/products/${id}`, formData)
}

// 删除商品
export const deleteProduct = (id) => {
  return axios.delete(`/products/${id}`)
}

// 识别商品图片
export const recognizeProductImage = (formData) => {
  return axios.post('/products/recognize-image', formData)
}

// 生成商品描述
export const generateProductDescription = (category, condition, basicDesc) => {
  return axios.get('/products/generate-description', {
    params: { category, condition, basicDesc }
  })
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
  generateProductDescription
}
