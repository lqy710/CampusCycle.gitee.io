import { createApp } from 'vue'
import './style.css'
import './element-plus-theme.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import { createPinia } from 'pinia'
import axios from 'axios'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

// 创建应用实例
const app = createApp(App)

// 创建Pinia实例
const pinia = createPinia()

// 配置axios
axios.defaults.baseURL = 'http://localhost:8083/api'
axios.defaults.timeout = 120000

// 添加请求拦截器
axios.interceptors.request.use(
  (config) => {
    // 在发送请求之前做些什么
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    // 对请求错误做些什么
    return Promise.reject(error)
  }
)

// 添加响应拦截器
axios.interceptors.response.use(
  (response) => {
    // 对响应数据做点什么
    
    // 检查是否是标准ResponseResult格式
    if (response.data && response.data.code !== undefined) {
      if (response.data.code === 200) {
        // 如果有data属性，返回data属性的值
        // 如果没有data属性，返回response.data本身
        const result = response.data.data !== undefined ? response.data.data : response.data
        return result
      } else {
        // 非200状态码，抛出错误
        return Promise.reject(new Error(response.data.message || '请求失败'))
      }
    } else {
      // 如果不是标准ResponseResult格式，直接返回响应数据
      return response.data
    }
  },
  (error) => {
    // 对响应错误做点什么
    if (error.response) {
      // 服务器返回错误状态码
      if (error.response.status === 401) {
        // 未授权，清除token
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 跳转到登录页 - 使用window.location.href避免router未挂载时的错误
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  }
)

// 挂载实例
app.use(ElementPlus)
app.use(pinia)
app.use(router)

// 注册所有图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 全局注册axios
app.config.globalProperties.$axios = axios

// 挂载应用
app.mount('#app')
