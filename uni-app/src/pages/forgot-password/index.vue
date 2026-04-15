<template>
  <view class="forgot-password-page">
    <view class="page-container">
      <view class="header-section">
        <view class="back-button" @click="goBack">
          <text class="back-icon">←</text>
        </view>
        <text class="page-title">找回密码</text>
      </view>
      
      <view class="form-section">
        <view class="form-card">
          <view class="form-header">
            <text class="form-title">重置密码</text>
            <text class="form-subtitle">请输入您的邮箱，我们将发送重置链接</text>
          </view>
          
          <form @submit.prevent="submitForm">
            <view class="form-group">
              <text class="form-label">邮箱</text>
              <input 
                v-model="form.email" 
                type="email" 
                class="form-input" 
                placeholder="请输入注册时的邮箱" 
                placeholder-class="placeholder"
              />
            </view>
            
            <view class="form-actions">
              <button type="primary" class="primary-btn" :disabled="!isFormValid" @click="submitForm">
                发送重置链接
              </button>
            </view>
          </form>
        </view>
        
        <view class="login-link">
          <text>记得密码了？</text>
          <text class="login-text" @click="goToLogin">立即登录</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import * as userApi from '../../api/user'

const form = ref({
  email: ''
})

const isFormValid = computed(() => {
  return form.value.email && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)
})

const submitForm = async () => {
  if (!isFormValid.value) {
    uni.showToast({ title: '请输入有效的邮箱地址', icon: 'none' })
    return
  }
  
  try {
    uni.showLoading({ title: '发送中...' })
    
    // 调用忘记密码API
    const response = await userApi.forgotPassword(form.value.email)
    
    if (response.code === 200) {
      uni.showToast({
        title: '重置链接已发送，请查收邮件',
        icon: 'success',
        duration: 2000
      })
      
      // 延迟跳转到登录页
      setTimeout(() => {
        goToLogin()
      }, 2000)
    } else {
      uni.showToast({ title: response.message || '发送失败', icon: 'none' })
    }
  } catch (error) {
    console.error('发送重置链接失败:', error)
    uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

const goBack = () => {
  uni.navigateBack()
}

const goToLogin = () => {
  uni.redirectTo({ url: '/pages/login/login' })
}
</script>

<style scoped>
.forgot-password-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #FFF9F5 0%, #FFFFFF 100%);
  padding: 32rpx 24rpx;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.page-container {
  max-width: 680rpx;
  margin: 0 auto;
}

.header-section {
  display: flex;
  align-items: center;
  margin-bottom: 64rpx;
  padding-top: 20rpx;
}

.back-button {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 32rpx;
}

.back-icon {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.page-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  flex: 1;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

.form-card {
  background: white;
  border-radius: 24rpx;
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.08);
  padding: 48rpx 32rpx;
}

.form-header {
  text-align: center;
  margin-bottom: 48rpx;
}

.form-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 16rpx;
}

.form-subtitle {
  font-size: 24rpx;
  color: #6b7280;
  line-height: 1.5;
}

.form-group {
  margin-bottom: 32rpx;
}

.form-label {
  display: block;
  font-size: 24rpx;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12rpx;
}

.form-input {
  width: 100%;
  height: 80rpx;
  padding: 0 24rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  font-size: 26rpx;
  color: #1a1a1a;
  background: #f9fafb;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.form-input:focus {
  outline: none;
  border-color: #FF7A00;
  background: white;
  box-shadow: 0 0 0 4rpx rgba(255, 122, 0, 0.1);
}

.placeholder {
  color: #9ca3af;
}

.form-actions {
  margin-top: 48rpx;
}

.primary-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 20rpx;
  font-size: 28rpx;
  font-weight: 700;
  transition: all 0.3s ease;
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.3);
}

.primary-btn:active {
  transform: translateY(-2rpx);
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.4);
}

.primary-btn:disabled {
  background: #e5e7eb;
  color: #9ca3af;
  box-shadow: none;
  cursor: not-allowed;
}

.login-link {
  text-align: center;
  font-size: 24rpx;
  color: #6b7280;
}

.login-text {
  color: #FF7A00;
  font-weight: 600;
  margin-left: 8rpx;
  text-decoration: none;
}

.login-text:active {
  opacity: 0.8;
}
</style>