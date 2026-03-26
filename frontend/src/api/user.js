import axios from 'axios'

// 获取当前用户信息
export const getCurrentUser = () => {
  return axios.get('/auth/me')
}

// 更新用户信息
export const updateUserProfile = (userData) => {
  return axios.put('/users/profile', userData)
}

// 更新用户密码
export const updateUserPassword = (oldPassword, newPassword) => {
  return axios.put('/users/password', null, {
    params: {
      oldPassword,
      newPassword
    }
  })
}

// 根据用户ID获取用户信息
export const getUserById = (userId) => {
  return axios.get(`/users/${userId}`)
}

// 上传用户头像
export const uploadAvatar = (formData) => {
  return axios.post('/users/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export default {
  getCurrentUser,
  updateUserProfile,
  updateUserPassword,
  getUserById,
  uploadAvatar
}