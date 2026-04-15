import { get, post, put, del } from '../utils/request'

// 获取交易列表
export const getTransactions = (page = 1, size = 10, status, type) => {
  return get('/transactions', { page, size, status, type })
}

// 创建交易
export const createTransaction = (productId, deliveryMethod = 1, deliveryAddress = '', remark = '') => {
  return post('/transactions', { productId, deliveryMethod, deliveryAddress, remark })
}

// 更新交易状态
export const updateTransactionStatus = (id, status) => {
  return put(`/transactions/${id}/status`, { status })
}

// 获取交易详情
export const getTransactionById = (id) => {
  return get(`/transactions/${id}`)
}

// 取消交易
export const cancelTransaction = (id, reason) => {
  return put(`/transactions/${id}/cancel`, { reason })
}

// 确认收货
export const confirmReceipt = (id) => {
  return put(`/transactions/${id}/confirm`)
}

// 获取交易统计
export const getTransactionStatistics = (startDate, endDate) => {
  return get('/transactions/statistics', { startDate, endDate })
}

// 获取用户交易统计
export const getUserTransactionStatistics = (userId) => {
  return get(`/transactions/user/${userId}/statistics`)
}

// 获取交易列表（合并买家和卖家的交易记录）
export const getTransactionList = async () => {
  try {
    // 分别获取买家和卖家的交易记录
    const [buyerTransactions, sellerTransactions] = await Promise.all([
      get('/transactions/buyer'),
      get('/transactions/seller')
    ])
    
    // 合并并去重
    const allTransactions = [...(buyerTransactions || []), ...(sellerTransactions || [])]
    
    // 按创建时间降序排序
    allTransactions.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    
    return { data: allTransactions }
  } catch (error) {
    console.error('获取交易列表失败:', error)
    return { data: [] }
  }
}

export default {
  getTransactions,
  createTransaction,
  updateTransactionStatus,
  getTransactionById,
  cancelTransaction,
  confirmReceipt,
  getTransactionStatistics,
  getUserTransactionStatistics,
  getTransactionList
}