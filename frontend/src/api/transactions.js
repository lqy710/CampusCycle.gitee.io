import axios from 'axios'

// 发起交易
export const createTransaction = (productId, price, deliveryMethod, deliveryAddress, remark) => {
  return axios.post('/transactions', {
    productId,
    price,
    deliveryMethod,
    deliveryAddress,
    remark
  })
}

// 获取交易列表
export const getTransactionList = () => {
  // 从后端控制器看到，获取交易列表的API路径是/buyer和/seller，不是根路径
  // 这里需要根据当前用户的角色获取相应的交易列表
  // 由于前端不知道当前用户是买家还是卖家，我们需要获取所有相关交易
  // 这里使用Promise.all获取买家和卖家的交易列表
  return Promise.all([
    axios.get('/transactions/buyer'),
    axios.get('/transactions/seller')
  ]).then(([buyerResponse, sellerResponse]) => {
    // 合并买家和卖家的交易列表
    // 由于axios响应拦截器已经直接返回了response.data，所以buyerResponse和sellerResponse已经是交易列表本身
    // 而不是包含data属性的对象
    return {
      data: [...buyerResponse, ...sellerResponse]
    }
  })
}

// 获取交易详情
export const getTransactionDetail = (transactionId) => {
  return axios.get(`/transactions/${transactionId}`)
}

// 更新交易状态
export const updateTransactionStatus = (transactionId, status) => {
  return axios.put(`/transactions/${transactionId}/status`, null, {
    params: {
      status
    }
  })
}

export default {
  createTransaction,
  getTransactionList,
  getTransactionDetail,
  updateTransactionStatus
}
