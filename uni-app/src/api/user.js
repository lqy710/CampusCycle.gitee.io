import { get, post, put } from '../utils/request'

// 用户登录
export const login = (data) => {
  return post('/auth/login', data)
}

// 用户注册
export const register = (data) => {
  return post('/auth/register', data)
}

// 获取当前用户信息
export const getCurrentUser = () => {
  return get('/auth/me')
}

// 更新用户信息
export const updateUserProfile = (data) => {
  return put('/users/profile', data)
}

// 更新用户密码
export const updateUserPassword = (oldPassword, newPassword) => {
  return put('/users/password', {}, { oldPassword, newPassword })
}

// 微信小程序登录
export const wxLogin = (code) => {
  return post('/auth/wx-login', { code })
}

// 获取其他用户信息
export const getUserById = (id) => {
  return get(`/users/${id}`)
}

// 上传用户头像
export const uploadAvatar = (formData) => {
  return post('/users/avatar', formData, {
    header: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 忘记密码
export const forgotPassword = (email) => {
  return post('/auth/forgot-password', { email })
}

// 获取用户评价
export const getUserReviews = () => {
  return get('/reviews')
}

// 获取指定用户的评价
export const getUserReviewsById = (userId) => {
  return get(`/reviews/user/${userId}`)
}

// 获取用户信用信息
export const getUserCredit = () => {
  return get('/credit/me')
}

export default {
  login,
  register,
  getCurrentUser,
  updateUserProfile,
  updateUserPassword,
  wxLogin,
  getUserById,
  uploadAvatar,
  forgotPassword,
  getUserReviews,
  getUserCredit
}