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

// 获取用户活动数据
export const getUserActivities = (userId) => {
  return axios.get(`/admin/users/${userId}/activities`)
}

// 重置用户密码
export const resetUserPassword = (userId) => {
  return axios.put(`/admin/users/${userId}/reset-password`)
}

// 批量重置用户密码
export const batchResetUserPassword = (userIds) => {
  return axios.put('/admin/users/batch/reset-password', userIds)
}

// 批量启用用户
export const batchEnableUsers = (userIds) => {
  return axios.put('/admin/users/batch/enable', userIds)
}

// 批量禁用用户
export const batchDisableUsers = (userIds) => {
  return axios.put('/admin/users/batch/disable', userIds)
}

// 批量删除用户
export const batchDeleteUsers = (userIds) => {
  return axios.delete('/admin/users/batch', {
    data: userIds
  })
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

// 批量审核通过商品
export const batchApproveProducts = (productIds) => {
  return axios.put('/admin/products/batch/approve', productIds)
}

// 批量拒绝商品
export const batchRejectProducts = (productIds) => {
  return axios.put('/admin/products/batch/reject', productIds)
}

// 批量上架商品
export const batchPublishProducts = (productIds) => {
  return axios.put('/admin/products/batch/publish', productIds)
}

// 批量下架商品
export const batchUnpublishProducts = (productIds) => {
  return axios.put('/admin/products/batch/unpublish', productIds)
}

// 上架商品
export const publishProduct = (productId) => {
  return axios.put(`/admin/products/${productId}/publish`)
}

// 下架商品
export const unpublishProduct = (productId) => {
  return axios.put(`/admin/products/${productId}/unpublish`)
}

// 批量删除商品
export const batchDeleteProducts = (productIds) => {
  return axios.delete('/admin/products/batch', {
    data: productIds
  })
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

// 批量删除分类
export const batchDeleteCategories = (categoryIds) => {
  return axios.delete('/admin/categories/batch', {
    data: categoryIds
  })
}

// 批量更新分类状态
export const batchUpdateCategoryStatus = (categoryIds, status) => {
  return axios.put('/admin/categories/batch/status', categoryIds, {
    params: { status }
  })
}

// 获取分类统计数据
export const getCategoryStats = () => {
  return axios.get('/admin/categories/stats')
}

// 商品推荐API
// 设置商品推荐状态
export const setProductFeatured = (productId, isFeatured) => {
  return axios.put(`/admin/products/${productId}/featured`, null, {
    params: { isFeatured }
  })
}

// 批量设置商品推荐
export const batchSetProductFeatured = (productIds, isFeatured) => {
  return axios.put('/admin/products/batch/featured', productIds, {
    params: { isFeatured }
  })
}

// 获取关键指标数据
export const getMetrics = () => {
  return axios.get('/admin/metrics')
}

// 获取最近活动数据
export const getRecentActivities = () => {
  return axios.get('/admin/activities')
}

// 获取商品历史数据
export const getProductHistory = (days) => {
  return axios.get('/admin/products/history', {
    params: { days }
  })
}

// 获取用户历史数据
export const getUserHistory = (days) => {
  return axios.get('/admin/users/history', {
    params: { days }
  })
}

// 获取交易历史数据
export const getTransactionHistory = (days) => {
  return axios.get('/admin/transactions/history', {
    params: { days }
  })
}

// 获取所有交易列表
export const getAllTransactions = (search, status, deliveryMethod) => {
  return axios.get('/admin/transactions', {
    params: {
      search,
      status,
      deliveryMethod
    }
  })
}

// 批量更新交易状态
export const batchUpdateTransactionStatus = (transactionIds, status) => {
  return axios.put('/admin/transactions/batch/status', transactionIds, {
    params: { status }
  })
}

// 批量删除交易
export const batchDeleteTransactions = (transactionIds) => {
  return axios.delete('/admin/transactions/batch', {
    data: transactionIds
  })
}

// 系统日志API
// 获取系统日志
export const getSystemLogs = (params) => {
  return axios.get('/admin/logs', {
    params
  })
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

// 导出日志
export const exportLogs = (params) => {
  return axios.get('/admin/logs/export', {
    params,
    responseType: 'blob'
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

// 刷新系统设置缓存
export const refreshSystemSettingsCache = () => {
  return axios.post('/admin/config/refresh-cache')
}

// 获取系统状态信息
export const getSystemStatus = () => {
  return axios.get('/admin/config/status')
}

// 评价管理API
export const getReviews = (page = 1, size = 10, params = {}) => {
  return axios.get('/admin/reviews', {
    params: { 
      page, 
      size,
      ...params
    }
  })
}

export const deleteReview = (reviewId) => {
  return axios.delete(`/admin/reviews/${reviewId}`)
}

export const getReviewStats = () => {
  return axios.get('/admin/reviews/stats')
}

export const exportReviews = (params = {}) => {
  return axios.get('/admin/reviews/export', {
    params,
    responseType: 'blob'
  })
}

// 信用管理API
export const getCreditStats = () => {
  return axios.get('/admin/credit/stats')
}

export const getCreditRecords = (page = 1, size = 10, search = '') => {
  return axios.get('/admin/credit/records', {
    params: { page, size, search }
  })
}

export const getCreditLevelRules = () => {
  return axios.get('/admin/credit/rules')
}

export const updateCreditLevelRules = (rules) => {
  return axios.post('/admin/credit/rules', rules)
}

export const deleteCreditLevelRule = (id) => {
  return axios.delete(`/admin/credit/rules/${id}`)
}

// 活动管理API
export const getActivities = (page = 1, size = 10, status, type, keyword) => {
  return axios.get('/admin/activities/list', {
    params: { page, size, status, type, keyword }
  })
}

export const getActivityStatistics = () => {
  return axios.get('/admin/activities/statistics')
}

export const getActivityById = (activityId) => {
  return axios.get(`/activities/${activityId}`)
}

export const createActivity = (activityData) => {
  return axios.post('/admin/activities', activityData)
}

export const updateActivity = (activityId, activityData) => {
  return axios.put(`/admin/activities/${activityId}`, activityData)
}

export const updateActivityStatus = (activityId, status) => {
  return axios.put(`/admin/activities/${activityId}/status`, { status })
}

export const deleteActivity = (activityId) => {
  return axios.delete(`/admin/activities/${activityId}`)
}

// 搜索推荐API
export const getHotKeywords = () => {
  return axios.get('/admin/search/keywords')
}

export const blockKeyword = (keyword, reason = '') => {
  return axios.post('/admin/search/keywords/block', { keyword, reason })
}

export const unblockKeyword = (keyword) => {
  return axios.delete(`/admin/search/keywords/block/${encodeURIComponent(keyword)}`)
}

export const getBlockedKeywords = () => {
  return axios.get('/admin/search/keywords/blocked')
}

export const saveRecommendationRules = (rules) => {
  return axios.post('/admin/recommendation/rules', rules)
}

export const getRecommendationRules = () => {
  return axios.get('/admin/recommendation/rules')
}

// 消息管理API
export const getMessages = (page = 1, size = 10, search = '') => {
  return axios.get('/admin/messages', {
    params: { page, size, search }
  })
}

export const getMessageStats = () => {
  return axios.get('/admin/messages/stats')
}

export const deleteMessage = (messageId) => {
  return axios.delete(`/admin/messages/${messageId}`)
}



export const generateReport = () => {
  return axios.get('/admin/reports/generate', {
    responseType: 'blob'
  })
}

export const getHotProducts = (limit = 5) => {
  return axios.get('/admin/products', {
    params: { limit }
  })
}

export const getCategoryDistribution = () => {
  return axios.get('/admin/categories/stats')
}

export const getDashboardHealth = () => {
  return axios.get('/admin/config/status')
}