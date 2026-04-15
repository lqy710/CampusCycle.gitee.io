<template>
  <view class="settings-page">
    <view class="settings-section">
      <text class="section-title">基本信息</text>
      <view class="settings-form">
        <view class="form-item">
          <text class="form-label">用户名</text>
          <text class="form-value">{{ profileForm.username }}</text>
        </view>
        <view class="form-item">
          <text class="form-label">邮箱</text>
          <input v-model="profileForm.email" class="form-input" placeholder="请输入邮箱" />
        </view>
        <view class="form-item">
          <text class="form-label">手机号</text>
          <input v-model="profileForm.phone" class="form-input" placeholder="请输入手机号" />
        </view>
      </view>
    </view>
    
    <view class="settings-section">
      <text class="section-title">修改密码</text>
      <view class="settings-form">
        <view class="form-item">
          <text class="form-label">旧密码</text>
          <input v-model="profileForm.oldPassword" type="password" class="form-input" placeholder="请输入旧密码" />
        </view>
        <view class="form-item">
          <text class="form-label">新密码</text>
          <input v-model="profileForm.newPassword" type="password" class="form-input" placeholder="请输入新密码" />
        </view>
        <view class="form-item">
          <text class="form-label">确认新密码</text>
          <input v-model="profileForm.confirmPassword" type="password" class="form-input" placeholder="请确认新密码" />
        </view>
      </view>
    </view>
    
    <view class="settings-section">
      <text class="section-title">法律信息</text>
      <view class="settings-links">
        <view class="link-item" @click="goToPrivacyPolicy">
          <text class="link-text">隐私政策</text>
          <text class="link-arrow">→</text>
        </view>
        <view class="link-item" @click="goToUserTerms">
          <text class="link-text">用户协议</text>
          <text class="link-arrow">→</text>
        </view>
      </view>
    </view>
    
    <view class="form-actions">
      <button class="primary-btn" @click="updateProfile">保存修改</button>
      <button class="secondary-btn" @click="resetForm">重置</button>
      <button class="danger-btn" @click="handleLogout">退出登录</button>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import * as userApi from '../../api/user'

const userStore = useUserStore()

const profileForm = ref({
  username: '',
  email: '',
  phone: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const goToPrivacyPolicy = () => {
  uni.navigateTo({ url: '/pages/privacy/index' })
}

const goToUserTerms = () => {
  uni.navigateTo({ url: '/pages/terms/index' })
}

const updateProfile = async () => {
  try {
    uni.showLoading({ title: '更新中...' })
    
    if (profileForm.value.email || profileForm.value.phone) {
      await userApi.updateUserProfile({
        email: profileForm.value.email,
        phone: profileForm.value.phone
      })
    }
    
    if (profileForm.value.oldPassword && profileForm.value.newPassword) {
      if (profileForm.value.newPassword !== profileForm.value.confirmPassword) {
        uni.showToast({ title: '两次输入的密码不一致', icon: 'none' })
        return
      }
      await userApi.updateUserPassword(profileForm.value.oldPassword, profileForm.value.newPassword)
    }
    
    uni.showToast({ title: '资料已更新', icon: 'success' })
  } catch (error) {
    console.error('更新个人资料失败:', error)
    uni.showToast({ title: '更新失败，请重试', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

const resetForm = () => {
  const userInfo = userStore.userInfo
  profileForm.value = {
    username: userInfo.username,
    email: userInfo.email || '',
    phone: userInfo.phone || '',
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
}

const handleLogout = () => {
  uni.showModal({
    title: '确认退出',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}

onMounted(() => {
  resetForm()
})
</script>

<style scoped>
.settings-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding: 24rpx;
  padding-bottom: 120rpx;
}

.settings-section {
  background: white;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  margin-bottom: 24rpx;
  display: block;
}

.settings-form {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.form-label {
  font-size: 24rpx;
  color: #6b7280;
  font-weight: 500;
}

.form-value {
  font-size: 24rpx;
  color: #111827;
  padding: 16rpx;
  background: #f9fafb;
  border-radius: 12rpx;
}

.form-input {
  padding: 16rpx;
  background: #f9fafb;
  border-radius: 12rpx;
  border: 1rpx solid #e5e7eb;
  font-size: 24rpx;
}

.settings-links {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.link-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx;
  background: #f9fafb;
  border-radius: 12rpx;
}

.link-text {
  font-size: 24rpx;
  color: #111827;
}

.link-arrow {
  font-size: 24rpx;
  color: #9ca3af;
}

.form-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24rpx;
  background: white;
  box-shadow: 0 -2rpx 8rpx rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.primary-btn {
  width: 100%;
  height: 88rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 600;
}

.secondary-btn {
  width: 100%;
  height: 88rpx;
  background: #f3f4f6;
  color: #6b7280;
  border: none;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 600;
}

.danger-btn {
  width: 100%;
  height: 88rpx;
  background: #FEE2E2;
  color: #DC2626;
  border: none;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 600;
}
</style>
