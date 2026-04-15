<template>
  <view class="register-container">
    <!-- 左右分栏布局 -->
    <view class="register-layout">
      <!-- 左侧品牌展示区域 -->
      <view class="register-brand-section">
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
      
      <!-- 右侧注册表单区域 -->
      <view class="register-form-section">
        <view class="form-container">
          <!-- 注册标题 -->
          <view class="form-header">
            <text class="form-title">用户注册</text>
          </view>
          
          <!-- 注册表单 -->
          <view class="register-form">
            <!-- 用户名 -->
            <view class="form-group">
              <view class="input-wrapper">
                <text class="input-icon">👤</text>
                <input 
                  v-model="formData.username" 
                  type="text"
                  placeholder="请输入用户名"
                  class="register-input"
                />
              </view>
            </view>
            
            <!-- 邮箱和手机号 -->
            <view class="form-row">
              <view class="form-group half">
                <view class="input-wrapper">
                  <text class="input-icon">📧</text>
                  <input 
                    v-model="formData.email" 
                    type="text"
                    placeholder="请输入邮箱"
                    class="register-input"
                  />
                </view>
              </view>
              <view class="form-group half">
                <view class="input-wrapper">
                  <text class="input-icon">📱</text>
                  <input 
                    v-model="formData.phone" 
                    type="number"
                    placeholder="请输入手机号"
                    class="register-input"
                  />
                </view>
              </view>
            </view>
            
            <!-- 验证码模块 -->
            <view class="form-group">
              <view class="verification-code-group">
                <view class="input-wrapper verification-input">
                  <text class="input-icon">🔑</text>
                  <input 
                    v-model="formData.code" 
                    type="number"
                    placeholder="请输入验证码"
                    class="register-input"
                  />
                </view>
                <button 
                  type="primary" 
                  :disabled="countdown > 0"
                  @click="sendCode"
                  class="get-code-btn"
                >
                  {{ countdown > 0 ? `重新发送(${countdown}s)` : '获取验证码' }}
                </button>
              </view>
            </view>
            
            <!-- 密码 -->
            <view class="form-group">
              <view class="input-wrapper">
                <text class="input-icon">🔒</text>
                <input 
                  v-model="formData.password" 
                  type="password"
                  placeholder="请输入密码（6-20位）"
                  class="register-input"
                  @input="checkPasswordStrength"
                />
                <text class="toggle-password" @click="showPassword = !showPassword">
                  {{ showPassword ? '👁️' : '👁️‍🗨️' }}
                </text>
              </view>
              <!-- 密码强度指示器 -->
              <view class="password-strength-container">
                <view class="password-strength">
                  <view 
                    v-for="i in 3" 
                    :key="i"
                    class="strength-segment"
                    :class="{ active: i <= passwordStrength }"
                    :style="getSegmentStyle(i)"
                  ></view>
                </view>
                <view class="strength-info">
                  <text class="strength-text" :class="getStrengthClass()">{{ passwordStrengthText }}</text>
                  <text class="strength-hint" v-if="passwordStrength > 0">{{ passwordStrengthHint }}</text>
                </view>
              </view>
            </view>
            
            <!-- 确认密码 -->
            <view class="form-group">
              <view class="input-wrapper">
                <text class="input-icon">🔒</text>
                <input 
                  v-model="formData.confirmPassword" 
                  type="password"
                  placeholder="请再次输入密码"
                  class="register-input"
                />
                <text class="toggle-password" @click="showConfirmPassword = !showConfirmPassword">
                  {{ showConfirmPassword ? '👁️' : '👁️‍🗨️' }}
                </text>
              </view>
            </view>
            
            <!-- 协议条款 -->
            <view class="agreement-container">
              <view class="agreement-form-item">
                <view class="agreement-checkbox" @click="formData.agreement = !formData.agreement">
                  <view class="checkbox" :class="{ checked: formData.agreement }">
                    <text v-if="formData.agreement">✓</text>
                  </view>
                  <text class="agreement-text">
                    我已阅读并同意
                    <text class="agreement-link" @click="goToAgreement">《用户服务协议》</text>
                    和
                    <text class="agreement-link" @click="goToPrivacy">《隐私政策》</text>
                  </text>
                </view>
              </view>
            </view>
            
            <!-- 注册按钮 -->
            <view class="register-actions">
              <button
                type="primary"
                :loading="loading"
                :disabled="!canSubmit"
                @click="handleRegister"
                class="register-button"
              >
                注册
              </button>
            </view>
          </view>
          
          <!-- 登录链接 -->
          <view class="login-link">
            <text class="login-text">已有账号？</text>
            <text class="login-btn" @click="goToLogin">立即登录</text>
          </view>
          
          <!-- 页脚信息 -->
          <view class="register-footer">
            <text>© 2025 CampusCycle. All rights reserved.</text>
          </view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()

// 表单数据
const formData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  phone: '',
  code: '',
  agreement: false
})

// 验证码倒计时
const countdown = ref(0)
const timer = ref(null)

// 显示密码
const showPassword = ref(false)
const showConfirmPassword = ref(false)

// 密码强度相关
const passwordStrength = ref(0) // 0: 空, 1: 弱, 2: 中, 3: 强
const passwordStrengthText = ref('')
const passwordStrengthHint = ref('')

// 检测密码强度
const checkPasswordStrength = (value) => {
  if (!value) {
    passwordStrength.value = 0
    passwordStrengthText.value = ''
    passwordStrengthHint.value = ''
    return
  }
  
  let strength = 0
  
  // 长度检测
  if (value.length >= 8) strength++
  
  // 包含小写字母
  if (/[a-z]/.test(value)) strength++
  
  // 包含大写字母
  if (/[A-Z]/.test(value)) strength++
  
  // 包含数字
  if (/\d/.test(value)) strength++
  
  // 包含特殊字符
  if (/[^a-zA-Z\d]/.test(value)) strength++
  
  passwordStrength.value = Math.min(strength, 3)
  
  // 设置强度文本和提示
  switch (passwordStrength.value) {
    case 1:
      passwordStrengthText.value = '弱'
      passwordStrengthHint.value = '建议使用8位以上密码，包含大小写字母和数字'
      break
    case 2:
      passwordStrengthText.value = '中'
      passwordStrengthHint.value = '增加特殊字符可以提高密码强度'
      break
    case 3:
      passwordStrengthText.value = '强'
      passwordStrengthHint.value = '密码强度良好'
      break
    default:
      passwordStrengthText.value = ''
      passwordStrengthHint.value = ''
  }
}

// 获取强度段样式
const getSegmentStyle = (index) => {
  const colors = ['#EF4444', '#F59E0B', '#10B981']
  return {
    backgroundColor: index <= passwordStrength.value ? colors[index - 1] : '#E5E7EB'
  }
}

// 获取强度文本样式类
const getStrengthClass = () => {
  switch (passwordStrength.value) {
    case 1:
      return 'strength-weak'
    case 2:
      return 'strength-medium'
    case 3:
      return 'strength-strong'
    default:
      return ''
  }
}

// 验证码发送
const sendCode = async () => {
  // 简单验证手机号和邮箱
  const phoneValid = /^1[3-9]\d{9}$/.test(formData.value.phone)
  const emailValid = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.value.email)
  
  if (!phoneValid && !emailValid) {
    uni.showToast({ title: '请先填写正确的手机号或邮箱', icon: 'none' })
    return
  }
  
  try {
    // 调用后端API发送注册验证码
    // await axios.post('/auth/send-register-code', { email: formData.value.email })
    uni.showToast({ title: '验证码已发送', icon: 'success' })
    
    // 开始倒计时
    countdown.value = 60
    timer.value = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer.value)
        timer.value = null
      }
    }, 1000)
  } catch (error) {
    uni.showToast({ title: '验证码发送失败，请稍后重试', icon: 'none' })
  }
}

// 加载状态
const loading = ref(false)

// 计算属性：是否可以提交表单
const canSubmit = computed(() => {
  return !loading.value
})

// 注册处理
const handleRegister = async () => {
  // 先检查协议是否勾选
  if (!formData.value.agreement) {
    uni.showToast({ title: '请阅读并同意用户协议和隐私政策', icon: 'none' })
    return
  }
  
  // 表单验证
  if (!formData.value.username.trim()) {
    uni.showToast({ title: '请输入用户名', icon: 'none' })
    return
  }

  if (formData.value.username.trim().length < 3 || formData.value.username.trim().length > 20) {
    uni.showToast({ title: '用户名长度在 3 到 20 个字符', icon: 'none' })
    return
  }

  if (!formData.value.email.trim()) {
    uni.showToast({ title: '请输入邮箱', icon: 'none' })
    return
  }

  // 简单的邮箱格式验证
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(formData.value.email.trim())) {
    uni.showToast({ title: '请输入正确的邮箱地址', icon: 'none' })
    return
  }

  if (!formData.value.phone.trim()) {
    uni.showToast({ title: '请输入手机号', icon: 'none' })
    return
  }

  // 简单的手机号格式验证
  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(formData.value.phone.trim())) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }

  if (!formData.value.code.trim()) {
    uni.showToast({ title: '请输入验证码', icon: 'none' })
    return
  }

  if (formData.value.code.trim().length !== 6) {
    uni.showToast({ title: '验证码长度为 6 个字符', icon: 'none' })
    return
  }

  if (!formData.value.password) {
    uni.showToast({ title: '请输入密码', icon: 'none' })
    return
  }

  if (formData.value.password.length < 6 || formData.value.password.length > 20) {
    uni.showToast({ title: '密码长度在 6 到 20 个字符', icon: 'none' })
    return
  }

  if (formData.value.password !== formData.value.confirmPassword) {
    uni.showToast({ title: '两次输入密码不一致', icon: 'none' })
    return
  }

  loading.value = true
  
  try {
      // 准备注册数据（移除confirmPassword字段）
      const registerData = {
        username: formData.value.username.trim(),
        password: formData.value.password,
        email: formData.value.email.trim(),
        phone: formData.value.phone.trim(),
        code: formData.value.code // 使用用户输入的验证码
      }
      
      await userStore.registerAction(registerData)
    uni.showToast({
      title: '注册成功，请登录',
      icon: 'success'
    })
    uni.navigateTo({ url: '/pages/login/login' })
  } catch (error) {
    uni.showToast({
      title: error.message || '注册失败，请稍后重试',
      icon: 'none',
      duration: 2000
    })
  } finally {
    loading.value = false
  }
}

// 页面跳转
const goToLogin = () => {
  uni.navigateTo({ url: '/pages/login/login' })
}

const goToAgreement = () => {
  uni.navigateTo({ url: '/pages/agreement/user-agreement' })
}

const goToPrivacy = () => {
  uni.navigateTo({ url: '/pages/agreement/privacy-policy' })
}
</script>

<style scoped>
/* 全局样式 */
view, text, input, button, image {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 注册容器 */
.register-container {
  position: relative;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  overflow-x: hidden;
  display: flex;
  flex-direction: column;
}

/* 垂直布局 */
.register-layout {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

/* 顶部品牌展示区域 */
.register-brand-section {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48rpx 32rpx;
  position: relative;
  overflow: hidden;
  min-height: 20vh;
}

.brand-content {
  z-index: 10;
  text-align: center;
  width: 100%;
}

/* Logo */
.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
  margin-bottom: 20rpx;
}

.logo-icon {
  font-size: 48rpx;
  color: white;
  background: rgba(255, 255, 255, 0.2);
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10rpx);
}

.logo-icon text {
  font-size: 32rpx;
  font-weight: 700;
  color: white;
}

.logo-text {
  font-size: 40rpx;
  font-weight: 700;
  letter-spacing: 1rpx;
  color: white;
  text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

/* 品牌标题 */
.brand-title {
  font-size: 28rpx;
  font-weight: 600;
  margin-bottom: 12rpx;
  line-height: 1.4;
  color: white;
  display: block;
}

.brand-subtitle {
  font-size: 24rpx;
  opacity: 0.95;
  margin-bottom: 0;
  line-height: 1.5;
  color: white;
  display: block;
}

/* 底部注册表单区域 */
.register-form-section {
  flex: 1;
  background: #fff5eb;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding: 32rpx 24rpx;
  overflow-y: auto;
}

.form-container {
  width: 100%;
  max-width: 690rpx;
  background: white;
  padding: 40rpx 32rpx;
  border-radius: 24rpx;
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

/* 注册表单 */
.register-form {
  width: 100%;
}

/* 表单组 */
.form-group {
  margin-bottom: 24rpx;
}

/* 表单行 - 改为垂直布局 */
.form-row {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  margin-bottom: 0;
}

.form-row .form-group {
  flex: 1;
  margin-bottom: 24rpx;
}

/* 输入框样式 */
.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  height: 100rpx;
  border: 2rpx solid #E5E7EB;
  border-radius: 12rpx;
  font-size: 32rpx;
  color: #333;
  transition: all 0.3s ease;
  background: white;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.04);
  padding: 0 24rpx;
}

.input-wrapper:focus-within {
  border-color: #ff7a00;
  outline: none;
  box-shadow: 0 0 0 3rpx rgba(255, 122, 0, 0.1);
}

/* 输入框前缀图标 */
.input-icon {
  color: #9CA3AF;
  font-size: 36rpx;
  margin-right: 16rpx;
}

/* 输入框 */
.register-input {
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
  font-size: 32rpx;
  padding: 16rpx;
  color: #9CA3AF;
}

/* 验证码输入组 - 水平布局，与 PC 端一致 */
.verification-code-group {
  display: flex;
  gap: 16rpx;
  align-items: center;
}

.verification-input {
  flex: 1;
}

/* 获取验证码按钮 */
.get-code-btn {
  background: #ff7a00;
  color: white;
  border: none;
  border-radius: 12rpx;
  font-size: 28rpx;
  white-space: nowrap;
  transition: all 0.3s ease;
  height: 100rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 32rpx;
  min-width: 240rpx;
}

.get-code-btn:hover:not([disabled]) {
  background: #ff9533;
  transform: translateY(-2rpx);
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.3);
}

.get-code-btn[disabled] {
  background: #D1D5DB;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 密码强度指示器 */
.password-strength-container {
  margin-top: 16rpx;
  width: 100%;
}

.password-strength {
  display: flex;
  gap: 8rpx;
  margin-bottom: 12rpx;
  width: 100%;
}

.strength-segment {
  flex: 1;
  height: 8rpx;
  border-radius: 4rpx;
  background: #E5E7EB;
  transition: all 0.3s ease;
}

.strength-segment.active {
  transition: all 0.3s ease;
}

.strength-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 24rpx;
  width: 100%;
}

.strength-text {
  font-weight: 500;
}

.strength-weak {
  color: #EF4444;
}

.strength-medium {
  color: #F59E0B;
}

.strength-strong {
  color: #10B981;
}

.strength-hint {
  color: #9CA3AF;
  font-size: 22rpx;
  flex: 1;
  text-align: right;
  margin-left: 16rpx;
}

/* 协议条款 */
.agreement-container {
  margin-bottom: 32rpx;
}

.agreement-form-item {
  margin-bottom: 0;
}

.agreement-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  width: 100%;
  padding: 16rpx 0;
}

.checkbox {
  width: 40rpx;
  height: 40rpx;
  border: 2rpx solid #D1D5DB;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  color: white;
  transition: all 0.3s;
  margin-top: 2rpx;
  flex-shrink: 0;
}

.checkbox.checked {
  background-color: #ff7a00;
  border-color: #ff7a00;
}

.agreement-text {
  font-size: 28rpx;
  color: #6B7280;
  line-height: 1.6;
  flex: 1;
}

.agreement-link {
  color: #ff7a00;
  text-decoration: none;
  font-weight: 500;
}

.agreement-link:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 注册按钮 */
.register-actions {
  margin-top: 0;
}

.register-button {
  width: 100%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 12rpx;
  font-size: 32rpx;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100rpx;
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.3);
}

/* 注册按钮悬停状态 */
.register-button:hover {
  transform: translateY(-2rpx);
  box-shadow: 0 6rpx 20rpx rgba(255, 122, 0, 0.4);
}

/* 注册按钮激活状态 */
.register-button:active {
  background: #e66a00;
  transform: translateY(0);
}

/* 注册按钮加载状态 */
.register-button[loading] {
  background: #D1D5DB;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 登录链接 */
.login-link {
  text-align: center;
  margin-top: 32rpx;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 12rpx;
}

.login-text {
  font-size: 28rpx;
  color: #6B7280;
}

.login-btn {
  color: #ff7a00;
  font-weight: 600;
  text-decoration: none;
  font-size: 28rpx;
  transition: color 0.3s ease;
}

.login-btn:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 页脚信息 */
.register-footer {
  margin-top: 32rpx;
  text-align: center;
  color: #9CA3AF;
  font-size: 24rpx;
}

.register-footer text {
  margin: 0;
}
</style>