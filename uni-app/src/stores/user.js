import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref(uni.getStorageSync('token') || '')
  const userInfo = ref(uni.getStorageSync('userInfo') ? JSON.parse(uni.getStorageSync('userInfo')) : null)
  const isLoggedIn = computed(() => !!token.value)
  
  // 初始化用户信息
  const initUserInfo = async () => {
    if (isLoggedIn.value) {
      try {
        const info = await userApi.getCurrentUser()
        
        // 处理用户头像路径
        if (info.avatar) {
          let avatarUrl = info.avatar
          if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
            // 移除可能的重复前缀
            avatarUrl = avatarUrl.replace('http://localhost:8880', '')
            avatarUrl = avatarUrl.replace('http://localhost:8083', '')
            
            // 确保路径以斜杠开头
            if (!avatarUrl.startsWith('/')) {
              avatarUrl = '/' + avatarUrl
            }
            
            // 确保使用完整的 URL，添加域名前缀
            avatarUrl = 'http://localhost:8083' + avatarUrl
          }
          info.avatar = avatarUrl
        }
        
        userInfo.value = info
        uni.setStorageSync('userInfo', JSON.stringify(info))
        return info
      } catch (error) {
        console.error('获取用户信息失败:', error)
        logout()
        return null
      }
    }
    return null
  }
  
  // 登录
  const loginAction = async (loginData) => {
    try {
      const res = await userApi.login(loginData)
      token.value = res.token || res.accessToken
      const userData = res.user || res.userInfo
      
      // 处理用户头像路径
      if (userData.avatar) {
        let avatarUrl = userData.avatar
        if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
          // 移除可能的重复前缀
          avatarUrl = avatarUrl.replace('http://localhost:8880', '')
          avatarUrl = avatarUrl.replace('http://localhost:8083', '')
          
          // 确保路径以斜杠开头
          if (!avatarUrl.startsWith('/')) {
            avatarUrl = '/' + avatarUrl
          }
          
          // 确保使用完整的 URL，添加域名前缀
          avatarUrl = 'http://localhost:8083' + avatarUrl
        }
        userData.avatar = avatarUrl
      }
      
      userInfo.value = userData
      
      // 存储到本地
      uni.setStorageSync('token', token.value)
      uni.setStorageSync('userInfo', JSON.stringify(userInfo.value))
      
      return res
    } catch (error) {
      throw error
    }
  }
  
  // 微信登录
  const wxLoginAction = async () => {
    try {
      // 获取微信登录code
      const [loginErr, loginRes] = await uni.login({ provider: 'weixin' })
      if (loginErr) {
        throw new Error('微信登录失败')
      }
      
      // 调用后端接口
      const res = await userApi.wxLogin(loginRes.code)
      token.value = res.token || res.accessToken
      const userData = res.user || res.userInfo
      
      // 处理用户头像路径
      if (userData.avatar) {
        let avatarUrl = userData.avatar
        if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
          // 移除可能的重复前缀
          avatarUrl = avatarUrl.replace('http://localhost:8880', '')
          avatarUrl = avatarUrl.replace('http://localhost:8083', '')
          
          // 确保路径以斜杠开头
          if (!avatarUrl.startsWith('/')) {
            avatarUrl = '/' + avatarUrl
          }
          
          // 确保使用完整的 URL，添加域名前缀
          avatarUrl = 'http://localhost:8083' + avatarUrl
        }
        userData.avatar = avatarUrl
      }
      
      userInfo.value = userData
      
      // 存储到本地
      uni.setStorageSync('token', token.value)
      uni.setStorageSync('userInfo', JSON.stringify(userInfo.value))
      
      return res
    } catch (error) {
      throw error
    }
  }
  
  // 注册
  const registerAction = async (registerData) => {
    try {
      const res = await userApi.register(registerData)
      return res
    } catch (error) {
      throw error
    }
  }
  
  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    
    // 跳转到登录页
    uni.reLaunch({
      url: '/pages/login/login'
    })
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    initUserInfo,
    loginAction,
    wxLoginAction,
    registerAction,
    logout
  }
})