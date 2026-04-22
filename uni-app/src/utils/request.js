// 使用localhost
const BASE_URL = 'http://localhost:8083/api'

const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    
    // 处理params参数，构建带查询参数的URL
    let url = BASE_URL + options.url
    if (options.params) {
      const paramsArray = []
      Object.keys(options.params).forEach(key => {
        const value = options.params[key]
        if (Array.isArray(value)) {
          // 对数组类型参数，转换为逗号分隔的字符串
          paramsArray.push(`${key}=${encodeURIComponent(value.join(','))}`)
        } else if (value !== undefined && value !== null && value !== '') {
          paramsArray.push(`${key}=${encodeURIComponent(value)}`)
        }
      })
      if (paramsArray.length > 0) {
        url += '?' + paramsArray.join('&')
      }
    }
    
    console.log('发起请求:', {
      url,
      method: options.method || 'GET',
      data: options.data
    })
    
    uni.request({
      url: url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        ...options.header
      },
      timeout: 120000, // 增加到2分钟，给AI充足的响应时间
      success: (res) => {
        console.log('请求成功响应:', res)
        if (res.statusCode === 200) {
          // 统一处理响应数据
          const data = res.data
          if (data.code === 200 || data.code === 0) {
            resolve(data.data)
          } else if (data.code === 401) {
            // Token过期，跳转登录
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            uni.navigateTo({
              url: '/pages/login/login'
            })
            reject(new Error('登录已过期'))
          } else {
            reject(new Error(data.message || '请求失败'))
          }
        } else if (res.statusCode === 401 || res.statusCode === 403) {
          // Token无效或无权限，跳转登录
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.navigateTo({
            url: '/pages/login/login'
          })
          reject(new Error('登录已过期或无权限'))
        } else {
          reject(new Error(`HTTP错误: ${res.statusCode}`))
        }
      },
      fail: (err) => {
        console.error('请求失败，详细信息:', {
          err,
          url: url,
          method: options.method
        })
        // 超时或网络错误处理
        if (err.errMsg && (err.errMsg.includes('timeout') || err.errMsg.includes('network'))) {
          uni.showToast({
            title: '网络连接超时，请检查网络',
            icon: 'none',
            duration: 3000
          })
        } else {
          uni.showToast({
            title: '网络连接失败: ' + (err.errMsg || '未知错误'),
            icon: 'none',
            duration: 3000
          })
        }
        reject(err)
      }
    })
  })
}

// GET请求
export const get = (url, params = {}) => {
  return request({
    url,
    method: 'GET',
    params
  })
}

// POST请求
export const post = (url, data = {}, params = {}) => {
  return request({
    url,
    method: 'POST',
    data,
    params
  })
}

// PUT请求
export const put = (url, data = {}, params = {}) => {
  return request({
    url,
    method: 'PUT',
    data,
    params
  })
}

// DELETE请求
export const del = (url, data = {}) => {
  return request({
    url,
    method: 'DELETE',
    data
  })
}

export default {
  get,
  post,
  put,
  del,
  request,
  axios: request
}
