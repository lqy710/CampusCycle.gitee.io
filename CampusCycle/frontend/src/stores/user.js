import { defineStore } from 'pinia'
import axios from 'axios'
import userApi from '../api/user'
import { useWebSocketStore } from './websocket'

// 创建用户状态管理
const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    token: localStorage.getItem('token') || null,
    isLoggedIn: !!localStorage.getItem('token')
  }),
  
  actions: {
    // 登录
    async login(loginForm) {
      try {
        console.log('Login form:', loginForm)
        // 由于axios拦截器已经处理了响应，直接返回response.data.data
        const data = await axios.post('/auth/login', loginForm)
        
        console.log('Login response data:', data)
        
        // 检查data是否存在
        if (!data) {
          throw new Error('登录响应数据为空')
        }
        
        // 直接使用返回的数据，不需要检查code
        const { token, user } = data
        
        console.log('Token:', token)
        console.log('User:', user)
        
        // 保存token和用户信息
        this.token = token
        this.userInfo = user
        this.isLoggedIn = true
        
        // 存储到localStorage
        localStorage.setItem('token', token)
        localStorage.setItem('userInfo', JSON.stringify(user))
        
        // 连接WebSocket
        const webSocketStore = useWebSocketStore()
        webSocketStore.connect(token)
        
        return { success: true }
      } catch (error) {
        console.error('登录失败:', error)
        console.error('错误详情:', JSON.stringify(error, null, 2))
        // 返回错误信息
        let errorMessage = '登录失败，请稍后重试'
        if (error.message) {
          errorMessage = error.message
        } else if (error.response && error.response.data) {
          errorMessage = error.response.data.message || errorMessage
        }
        return { success: false, message: errorMessage }
      }
    },
    
    // 注册
    async register(registerForm) {
      try {
        // 由于axios拦截器已经处理了响应，直接返回response.data.data
        await axios.post('/auth/register', registerForm)
        return true
      } catch (error) {
        console.error('注册失败:', error)
        return false
      }
    },
    
    // 登出
    logout() {
      // 断开WebSocket连接
      const webSocketStore = useWebSocketStore()
      webSocketStore.disconnect()
      
      this.token = null
      this.userInfo = null
      this.isLoggedIn = false
      
      // 清除localStorage
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    },
    
    // 获取用户信息
    async getUserInfo() {
      if (!this.token) {
        this.isLoggedIn = false
        return
      }
      
      try {
        const response = await userApi.getCurrentUser()
        this.userInfo = response
        localStorage.setItem('userInfo', JSON.stringify(response))
        this.isLoggedIn = true
        return response
      } catch (error) {
        console.error('获取用户信息失败:', error)
        // 如果API调用失败，说明token无效，更新isLoggedIn状态
        this.isLoggedIn = false
        // 清除无效的token和用户信息
        this.token = null
        this.userInfo = null
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 不要直接调用logout()方法，让axios响应拦截器统一处理401错误
        // 只需要返回null表示获取失败
        return null
      }
    },
    
    // 更新用户信息
    async updateUserInfo(userData) {
      try {
        const response = await userApi.updateUserProfile(userData)
        this.userInfo = response
        localStorage.setItem('userInfo', JSON.stringify(response))
        return response
      } catch (error) {
        console.error('更新用户信息失败:', error)
        throw error
      }
    },
    
    // 上传用户头像
    async uploadUserAvatar(formData) {
      try {
        const response = await userApi.uploadAvatar(formData)
        this.userInfo = response
        localStorage.setItem('userInfo', JSON.stringify(response))
        return response
      } catch (error) {
        console.error('上传用户头像失败:', error)
        throw error
      }
    },
    
    // 初始化用户信息
    async initUserInfo() {
      // 检查是否有token
      if (this.token) {
        // 调用getUserInfo方法验证token有效性
        await this.getUserInfo()
      } else {
        // 没有token，确保用户状态为未登录
        this.userInfo = null
        this.isLoggedIn = false
      }
    }
  }
})

export default useUserStore