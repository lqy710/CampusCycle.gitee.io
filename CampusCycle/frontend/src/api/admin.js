import axios from 'axios'

// 获取所有用户
export const getAllUsers = (search, status, role) => {
  return axios.get('/admin/users', {
    params: {
      search,
      status,
      role
    },
    timeout: 10000 // 添加10秒超时
  })
}

// 获取用户统计数据
export const getUserStats = () => {
  return axios.get('/admin/users/stats')
}

// 禁用用户
export const disableUser = (userId) => {
  return axios.put(`/admin/users/${userId}/disable`)
}

// 启用用户
export const enableUser = (userId) => {
  return axios.put(`/admin/users/${userId}/enable`)
}

// 更新用户信息
export const updateUser = (userId, userData) => {
  return axios.put(`/admin/users/${userId}`, userData)
}

// 新增用户
export const createUser = (userData) => {
  return axios.post('/admin/users', userData)
}

// 删除用户
export const deleteUser = (userId) => {
  return axios.delete(`/admin/users/${userId}`)
}

// 获取单个用户详情
export const getUserDetail = (userId) => {
  return axios.get(`/admin/users/${userId}`)
}

// 重置用户密码
export const resetUserPassword = (userId) => {
  return axios.put(`/admin/users/${userId}/reset-password`)
}

// 获取待审核的商品
export const getPendingProducts = () => {
  return axios.get('/admin/products/pending')
}

// 获取已通过的商品
export const getApprovedProducts = () => {
  return axios.get('/admin/products/approved')
}

// 获取已拒绝的商品
export const getRejectedProducts = () => {
  return axios.get('/admin/products/rejected')
}

// 获取所有商品
export const getAllProducts = () => {
  return axios.get('/admin/products')
}

// 审核通过商品
export const approveProduct = (productId) => {
  return axios.put(`/admin/products/${productId}/approve`)
}

// 拒绝商品
export const rejectProduct = (productId) => {
  return axios.put(`/admin/products/${productId}/reject`)
}

// 管理员创建商品
export const createProduct = (productData, imageFiles) => {
  const formData = new FormData()
  formData.append('name', productData.name)
  formData.append('description', productData.description)
  formData.append('price', productData.price)
  formData.append('categoryId', productData.categoryId)
  if (productData.newDegree) {
    formData.append('newDegree', productData.newDegree)
  }
  if (productData.originalPrice) {
    formData.append('originalPrice', productData.originalPrice)
  }
  if (productData.status) {
    formData.append('status', productData.status)
  }
  if (imageFiles && imageFiles.length > 0) {
    // 上传多张图片，使用相同的字段名，后端接收数组
    imageFiles.forEach(file => {
      formData.append('imageFiles', file)
    })
  }
  return axios.post('/admin/products', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 管理员更新商品
export const updateProduct = (productId, productData, imageFiles, deleteImage) => {
  const formData = new FormData()
  if (productData.name) {
    formData.append('name', productData.name)
  }
  if (productData.description) {
    formData.append('description', productData.description)
  }
  if (productData.price) {
    formData.append('price', productData.price)
  }
  if (productData.categoryId) {
    formData.append('categoryId', productData.categoryId)
  }
  if (productData.newDegree) {
    formData.append('newDegree', productData.newDegree)
  }
  if (productData.originalPrice) {
    formData.append('originalPrice', productData.originalPrice)
  }
  if (productData.status !== undefined) {
    formData.append('status', productData.status)
  }
  if (deleteImage) {
    formData.append('deleteImage', 'true')
  }
  if (imageFiles && imageFiles.length > 0) {
    // 上传多张图片，使用相同的字段名，后端接收数组
    imageFiles.forEach(file => {
      formData.append('imageFiles', file)
    })
  }
  return axios.put(`/admin/products/${productId}`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 管理员删除商品
export const deleteProduct = (productId) => {
  return axios.delete(`/admin/products/${productId}`)
}

// 分类管理API
// 获取所有分类
export const getAllCategories = () => {
  return axios.get('/admin/categories')
}

// 创建分类
export const createCategory = (categoryData) => {
  return axios.post('/admin/categories', categoryData)
}

// 更新分类
export const updateCategory = (categoryId, categoryData) => {
  return axios.put(`/admin/categories/${categoryId}`, categoryData)
}

// 删除分类
export const deleteCategory = (categoryId) => {
  return axios.delete(`/admin/categories/${categoryId}`)
}

// 获取关键指标数据
export const getMetrics = () => {
  return axios.get('/admin/metrics')
}

// 获取最近活动数据
export const getRecentActivities = () => {
  return axios.get('/admin/activities')
}

// 系统日志API
// 获取系统日志
export const getSystemLogs = (params) => {
  return axios.get('/admin/logs', {
    params
  })
}

// 获取日志类型统计
export const getLogStats = () => {
  return axios.get('/admin/logs/stats')
}

// 删除日志
export const deleteLog = (logId) => {
  return axios.delete(`/admin/logs/${logId}`)
}

// 批量删除日志
export const batchDeleteLogs = (logIds) => {
  return axios.delete('/admin/logs/batch', {
    data: logIds
  })
}

// 清理日志
export const cleanLogs = (beforeDate) => {
  return axios.delete('/admin/logs/clean', {
    params: {
      beforeDate
    }
  })
}

// 系统设置API
// 批量保存系统设置
export const batchSaveSystemSettings = (settings) => {
  return axios.post('/admin/config/batch-save', settings)
}

// 获取所有系统设置
export const getAllSystemSettings = () => {
  return axios.get('/admin/config/all')
}

// 获取启用的系统设置
export const getEnabledSystemSettings = () => {
  return axios.get('/admin/config/enabled')
}

// 初始化系统默认设置
export const initSystemSettings = () => {
  return axios.post('/admin/config/init-defaults')
}

// 刷新系统设置缓存
export const refreshSystemSettingsCache = () => {
  return axios.post('/admin/config/refresh-cache')
}