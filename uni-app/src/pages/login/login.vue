<template>
  <view class="login-container">
    <!-- 左右分栏布局 -->
    <view class="login-layout">
      <!-- 左侧品牌展示区域 -->
      <view class="login-brand-section">
        <view class="brand-content">
          <!-- Logo -->
          <view class="brand-logo">
            <view class="logo-icon">
              <text>CC</text>
            </view>
            <text class="logo-text">CampusCycle</text>
          </view>
          
          <!-- 品牌标语 -->
          <text class="brand-title">校园闲置物品交易平台</text>
          <text class="brand-subtitle">高效、安全、便捷的校园闲置交易解决方案</text>
        </view>
      </view>
      
      <!-- 右侧登录表单区域 -->
      <view class="login-form-section">
        <view class="form-container">
          <!-- 登录标题 -->
          <view class="form-header">
            <text class="form-title">用户登录</text>
          </view>
          
          <!-- 登录表单 -->
          <view class="login-form">
            <!-- 错误提示 -->
            <view v-if="errorMessage" class="error-message">
              <text class="error-icon">⚠️</text>
              <text>{{ errorMessage }}</text>
            </view>
            
            <!-- 用户名输入 -->
            <view class="form-item">
              <view class="input-wrapper">
                <text class="input-icon">👤</text>
                <input 
                  v-model="formData.username" 
                  type="text"
                  placeholder="请输入用户名/邮箱/手机号"
                  class="login-input"
                />
              </view>
            </view>
            
            <!-- 密码输入 -->
            <view class="form-item">
              <view class="input-wrapper">
                <text class="input-icon">🔒</text>
                <input 
                  v-model="formData.password" 
                  type="password"
                  placeholder="请输入密码"
                  class="login-input"
                  :password="!showPassword"
                />
                <text class="toggle-password" @click="showPassword = !showPassword">
                  {{ showPassword ? '👁️' : '👁️‍🗨️' }}
                </text>
              </view>
            </view>
            
            <!-- 记住我和忘记密码 -->
            <view class="form-footer">
              <view class="remember-me" @click="rememberMe = !rememberMe">
                <view class="checkbox" :class="{ checked: rememberMe }">
                  <text v-if="rememberMe">✓</text>
                </view>
                <text class="remember-text">记住我</text>
              </view>
              <text class="forgot-password" @click="goToForgotPassword">忘记密码？</text>
            </view>
            
            <!-- 登录按钮 -->
            <view class="login-actions">
              <button 
                class="login-button" 
                :loading="loading" 
                @click="handleLogin"
                :disabled="loading"
              >
                {{ loading ? '登录中...' : '登录' }}
              </button>
            </view>
            
            <!-- 注册引导 -->
            <view class="register-section">
              <text class="register-text">还没有账号？</text>
              <text class="register-btn" @click="goToRegister">立即注册</text>
            </view>
          </view>
          
          <!-- 页脚信息 -->
          <view class="login-footer">
            <text>© 2025 CampusCycle. All rights reserved.</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()

// 表单数据
const formData = ref({
  username: uni.getStorageSync('rememberedUsername') || '',
  password: uni.getStorageSync('rememberedPassword') || ''
})

// 错误信息
const errorMessage = ref('')

// 记住我功能
const rememberMe = ref(!!uni.getStorageSync('rememberedUsername'))

// 显示密码
const showPassword = ref(false)

// 加载状态
const loading = ref(false)

// 登录处理
const handleLogin = async () => {
  // 重置错误信息
  errorMessage.value = ''
  
  // 表单验证
  if (!formData.value.username.trim()) {
    errorMessage.value = '请输入用户名/邮箱/手机号'
    return
  }
  
  if (!formData.value.password) {
    errorMessage.value = '请输入密码'
    return
  }
  
  if (formData.value.password.length < 6 || formData.value.password.length > 20) {
    errorMessage.value = '密码长度在 6 到 20 个字符'
    return
  }
  
  loading.value = true
  
  try {
    const result = await userStore.loginAction({
      username: formData.value.username.trim(),
      password: formData.value.password
    })
    
    // 记住我功能
    if (rememberMe.value) {
      uni.setStorageSync('rememberedUsername', formData.value.username.trim())
      uni.setStorageSync('rememberedPassword', formData.value.password)
    } else {
      uni.removeStorageSync('rememberedUsername')
      uni.removeStorageSync('rememberedPassword')
    }
    
    uni.showToast({
      title: '登录成功',
      icon: 'success'
    })
    
    // 延迟跳转
    setTimeout(() => {
      uni.switchTab({
        url: '/pages/index/index'
      })
    }, 1500)
  } catch (error) {
    errorMessage.value = error.message || '登录失败，请检查用户名和密码'
    uni.showToast({
      title: error.message || '登录失败',
      icon: 'none',
      duration: 2000
    })
  } finally {
    loading.value = false
  }
}

// 页面跳转
const goToRegister = () => {
  uni.navigateTo({ url: '/pages/register/register' })
}

const goToForgotPassword = () => {
  uni.navigateTo({ url: '/pages/forgot-password/index' })
}
</script>

<style scoped>
/* 全局样式 */
view, text, input, button, image {
  box-sizing: border-box;
}

/* 登录容器 */
.login-container {
  position: relative;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  overflow: hidden;
}

/* 垂直布局 */
.login-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  width: 100%;
}

/* 顶部品牌展示区域 */
.login-brand-section {
  height: 30vh;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 40rpx;
  position: relative;
  overflow: hidden;
}

.brand-content {
  z-index: 10;
  width: 100%;
  text-align: center;
}

/* Logo */
.brand-logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 20rpx;
  margin-bottom: 32rpx;
}

.logo-icon {
  font-size: 48rpx;
  color: white;
  background: rgba(255, 255, 255, 0.25);
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);
}

.logo-icon text {
  font-size: 48rpx;
  font-weight: 700;
  color: white;
}

.logo-text {
  font-size: 48rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
  color: white;
}

/* 品牌标题 */
.brand-title {
  font-size: 28rpx;
  font-weight: 600;
  margin-bottom: 16rpx;
  line-height: 1.4;
  color: white;
}

.brand-subtitle {
  font-size: 28rpx;
  opacity: 0.95;
  margin-bottom: 0;
  line-height: 1.6;
  color: white;
}

/* 底部登录表单区域 */
.login-form-section {
  flex: 1;
  background: #f9fafb;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60rpx 5%;
}

.form-container {
  width: 90%;
  max-width: 650rpx;
  background: white;
  padding: 48rpx 40rpx;
  border-radius: 20rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  margin: 0;
}

/* 表单标题 */
.form-header {
  margin-bottom: 40rpx;
  text-align: center;
}

.form-title {
  font-size: 36rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 0;
}

/* 登录表单 */
.login-form {
  width: 100%;
}

.form-item {
  margin-bottom: 32rpx;
}

/* 错误提示 */
.error-message {
  background: #FEF2F2;
  border: 2rpx solid #FECACA;
  color: #DC2626;
  padding: 20rpx 24rpx;
  border-radius: 12rpx;
  margin-bottom: 24rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 28rpx;
}

.error-icon {
  color: #DC2626;
  font-size: 32rpx;
  flex-shrink: 0;
}

/* 输入框样式 */
.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  height: 100rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 12rpx;
  font-size: 32rpx;
  color: #333;
  transition: border-color 0.3s ease;
  background: white;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
  padding: 0 24rpx;
}

.input-wrapper:focus-within {
  border-color: #ff7a00;
  outline: none;
  box-shadow: 0 0 0 3rpx rgba(255, 122, 0, 0.1);
}

/* 输入框前缀图标 */
.input-icon {
  color: #999;
  font-size: 36rpx;
  margin-right: 20rpx;
}

/* 输入框 */
.login-input {
  flex: 1;
  height: 100%;
  font-size: 32rpx;
  color: #333;
  background: transparent;
  border: none;
  outline: none;
}

/* 密码切换 */
.toggle-password {
  font-size: 36rpx;
  padding: 16rpx;
  color: #999;
}

/* 表单底部 - 记住我和忘记密码 */
.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.remember-text {
  font-size: 28rpx;
  color: #666;
  display: flex;
  align-items: center;
  gap: 12rpx;
  cursor: pointer;
}

.remember-text:hover {
  color: #ff7a00;
}

/* 自定义复选框样式 */
.checkbox {
  width: 32rpx;
  height: 32rpx;
  margin-right: 8rpx;
  border: 2rpx solid #d1d5db;
  border-radius: 6rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: white;
  transition: all 0.3s;
}

.checkbox.checked {
  background-color: #ff7a00;
  border-color: #ff7a00;
  width: 32rpx;
  height: 32rpx;
}

.forgot-password {
  font-size: 28rpx;
  color: #ff7a00;
  text-decoration: none;
  font-weight: 500;
}

.forgot-password:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 登录按钮 */
.login-actions {
  margin-top: 0;
}

.login-button {
  width: 100%;
  height: 100rpx;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 16rpx;
  font-size: 32rpx;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: center;
  align-items: center;
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.2);
}

/* 登录按钮悬停状态 */
.login-button:hover {
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
}

/* 登录按钮激活状态 */
.login-button:active {
  transform: scale(0.98);
  opacity: 0.9;
  box-shadow: 0 2rpx 8rpx rgba(255, 122, 0, 0.15);
}

/* 登录按钮加载状态 */
.login-button[loading] {
  background: #94A3B8;
  cursor: not-allowed;
  box-shadow: none;
}

/* 注册引导区域 */
.register-section {
  text-align: center;
  margin-top: 32rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12rpx;
}

.register-text {
  font-size: 28rpx;
  color: #666;
}

.register-btn {
  color: #ff7a00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 12rpx;
  transition: color 0.3s ease;
  font-size: 28rpx;
}

.register-btn:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 页脚信息 */
.login-footer {
  margin-top: 32rpx;
  text-align: center;
  color: #999;
  font-size: 24rpx;
}

.login-footer text {
  margin: 0;
}

/* 响应式设计 - 小屏幕手机 */
@media (max-width: 320rpx) {
  .login-brand-section {
    padding: 40rpx 32rpx;
  }
  
  .login-form-section {
    padding: 40rpx 32rpx;
  }
  
  .logo-icon {
    width: 100rpx;
    height: 100rpx;
    font-size: 40rpx;
  }
  
  .logo-icon text {
    font-size: 40rpx;
  }
  
  .logo-text {
    font-size: 40rpx;
  }
  
  .brand-title {
    font-size: 24rpx;
  }
  
  .brand-subtitle {
    font-size: 24rpx;
  }
  
  .form-title {
    font-size: 32rpx;
  }
  
  .login-input {
    font-size: 28rpx;
  }
  
  .input-icon {
    font-size: 32rpx;
  }
  
  .toggle-password {
    font-size: 32rpx;
  }
}
</style>