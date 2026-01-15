<template>
  <div class="register-container">
    <!-- 背景粒子动画 -->
    <div class="background-animation">
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
      <div class="particle"></div>
    </div>
    
    <div class="register-box">
      <!-- 品牌展示区域 -->
      <div class="register-header">
        <div class="register-logo">
          <el-icon class="logo-icon"><Goods /></el-icon>
        </div>
        <h1 class="register-title">校园闲置物品交易平台</h1>
        <p class="register-subtitle">高效、安全、便捷的校园闲置交易解决方案</p>
      </div>
      
      <!-- 注册步骤指示器 -->
      <div class="steps-container">
        <div class="steps-line"></div>
        <div class="step-item">
          <div class="step-dot completed">
            <el-icon class="step-icon"><CircleCheck /></el-icon>
          </div>
          <span class="step-label completed">基本信息</span>
        </div>
        <div class="step-item">
          <div class="step-dot current">
            <el-icon class="step-icon"><CircleCheck /></el-icon>
          </div>
          <span class="step-label current">验证信息</span>
        </div>
        <div class="step-item">
          <div class="step-dot">
            <span class="step-number">3</span>
          </div>
          <span class="step-label">设置密码</span>
        </div>
      </div>
      
      <!-- 注册表单 -->
      <el-form 
        :model="registerForm" 
        :rules="rules" 
        ref="registerFormRef" 
        label-position="top"
        class="register-form"
      >
        <!-- 用户名 -->
        <el-form-item prop="username" class="form-group">
          <div class="form-label">
            <span>用户名</span>
            <span class="required-mark">*</span>
          </div>
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
            class="register-input"
          >
          </el-input>
        </el-form-item>
        
        <!-- 邮箱和手机号 -->
        <el-row :gutter="20">
          <el-col :xs="24" :sm="24" :md="12">
            <el-form-item prop="email" class="form-group">
              <div class="form-label">
                <span>邮箱</span>
                <span class="required-mark">*</span>
              </div>
              <el-input
                v-model="registerForm.email"
                placeholder="请输入邮箱"
                prefix-icon="Message"
                size="large"
                class="register-input"
              >
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="24" :md="12">
            <el-form-item prop="phone" class="form-group">
              <div class="form-label">
                <span>手机号</span>
                <span class="required-mark">*</span>
              </div>
              <el-input
                v-model="registerForm.phone"
                placeholder="请输入手机号"
                prefix-icon="Phone"
                size="large"
                class="register-input"
              >
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        
        <!-- 验证码模块 -->
        <el-form-item prop="code" class="form-group">
          <div class="form-label">
            <span>验证码</span>
            <span class="required-mark">*</span>
          </div>
          <div class="verification-code-group">
            <el-input
              v-model="registerForm.code"
              placeholder="请输入验证码"
              prefix-icon="Message"
              size="large"
              class="register-input verification-input"
            >
            </el-input>
            <el-button 
              type="primary" 
              size="large"
              :disabled="countdown > 0"
              @click="sendCode"
              class="get-code-btn"
            >
              {{ countdown > 0 ? `重新发送(${countdown}s)` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        
        <!-- 密码 -->
        <el-form-item prop="password" class="form-group">
          <div class="form-label">
            <span>密码</span>
            <span class="required-mark">*</span>
          </div>
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（6-20位）"
            prefix-icon="Lock"
            show-password
            size="large"
            class="register-input"
            @input="checkPasswordStrength"
          >
          </el-input>
          <!-- 密码强度指示器 -->
          <div class="password-strength">
            <div class="strength-bar" :style="strengthBarStyle"></div>
          </div>
          <div class="strength-text">{{ passwordStrengthText }}</div>
        </el-form-item>
        
        <!-- 确认密码 -->
        <el-form-item prop="confirmPassword" class="form-group">
          <div class="form-label">
            <span>确认密码</span>
            <span class="required-mark">*</span>
          </div>
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            prefix-icon="Lock"
            show-password
            size="large"
            class="register-input"
          >
          </el-input>
        </el-form-item>
        
        <!-- 协议条款 -->
        <div class="agreement-container">
          <el-form-item prop="agreement" class="agreement-form-item">
            <div class="agreement-checkbox">
              <el-checkbox v-model="registerForm.agreement" class="custom-checkbox">
                <span class="agreement-text">
                  我已阅读并同意<a href="#" class="agreement-link">《用户服务协议》</a>和<a href="#" class="agreement-link">《隐私政策》</a>
                </span>
              </el-checkbox>
            </div>
          </el-form-item>
        </div>
        
        <!-- 注册按钮 -->
        <el-form-item class="register-actions">
          <el-button
            type="primary"
            native-type="submit"
            size="large"
            :loading="loading"
            @click="handleRegister"
            class="register-button"
          >
            注册
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 登录链接 -->
      <div class="login-link">
        <span class="login-text">已有账号？</span>
        <router-link to="/login" class="login-btn">立即登录</router-link>
      </div>
    </div>
    
    <!-- 页脚信息 -->
    <div class="register-footer">
      <p>© 2024 CampusCycle. All rights reserved.</p>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import useUserStore from '../stores/user'
// 导入Element Plus图标
import { Goods, CircleCheck } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 表单数据
const registerForm = reactive({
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

// 密码强度相关
const passwordStrength = ref(0) // 0: 空, 1: 弱, 2: 中, 3: 强
const passwordStrengthText = ref('')

// 检测密码强度
const checkPasswordStrength = (value) => {
  if (!value) {
    passwordStrength.value = 0
    passwordStrengthText.value = ''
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
  
  // 设置强度文本
  switch (passwordStrength.value) {
    case 1:
      passwordStrengthText.value = '弱'
      break
    case 2:
      passwordStrengthText.value = '中'
      break
    case 3:
      passwordStrengthText.value = '强'
      break
    default:
      passwordStrengthText.value = ''
  }
}

// 密码强度条样式
const strengthBarStyle = computed(() => {
  let width = '0%'
  let backgroundColor = '#E5E7EB'
  
  switch (passwordStrength.value) {
    case 1:
      width = '33%'
      backgroundColor = '#EF4444'
      break
    case 2:
      width = '66%'
      backgroundColor = '#F59E0B'
      break
    case 3:
      width = '100%'
      backgroundColor = '#10B981'
      break
  }
  
  return {
    width,
    backgroundColor
  }
})

// 密码验证
const validatePassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 验证码发送
const sendCode = async () => {
  // 简单验证手机号和邮箱
  const phoneValid = /^1[3-9]\d{9}$/.test(registerForm.phone)
  const emailValid = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(registerForm.email)
  
  if (!phoneValid && !emailValid) {
    ElMessage.warning('请先填写正确的手机号或邮箱')
    return
  }
  
  try {
    // 调用后端API发送注册验证码
    await axios.post('/auth/send-register-code', { email: registerForm.email })
    ElMessage.success('验证码已发送')
    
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
    ElMessage.error(error.response?.data?.message || '验证码发送失败，请稍后重试')
  }
}

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码长度为 6 个字符', trigger: 'blur' }
  ],
  agreement: [
    { required: true, message: '请阅读并同意用户协议和隐私政策', trigger: 'change' }
  ]
}

// 表单引用
const registerFormRef = ref(null)

// 加载状态
const loading = ref(false)

// 注册处理
const handleRegister = async () => {
  // 表单验证
  if (!registerFormRef.value) return
  
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      
      try {
          // 准备注册数据（移除confirmPassword字段）
          const registerData = {
            username: registerForm.username,
            password: registerForm.password,
            email: registerForm.email,
            phone: registerForm.phone,
            code: registerForm.code // 使用用户输入的验证码
          }
          
          const success = await userStore.register(registerData)
        if (success) {
          ElMessage.success('注册成功，请登录')
          router.push('/login')
        } else {
          ElMessage.error('注册失败，请稍后重试')
        }
      } catch (error) {
        ElMessage.error('注册失败，请稍后重试')
        console.error('注册错误:', error)
      } finally {
        loading.value = false
      }
    } else {
      console.log('表单验证失败')
      return false
    }
  })
}
</script>

<style scoped>
/* 全局样式 */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 注册容器 - 渐变背景和动画 */
.register-container {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(rgba(255, 230, 200, 0.85), rgba(255, 230, 200, 0.85)), url('https://images.unsplash.com/photo-1542744173-8e7e53415bb0?ixlib=rb-1.2.1&auto=format&fit=crop&w=2000&q=80') center/cover no-repeat fixed;
  background-color: #ffe6c8;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  overflow: hidden;
  animation: pageFadeIn 0.6s ease-out;
}

/* 页面淡入动画 */
@keyframes pageFadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

/* 背景粒子动画 */
.background-animation {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  pointer-events: none;
}

.particle {
  position: absolute;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  animation: float 20s infinite ease-in-out;
}

.particle:nth-child(1) { width: 10px; height: 10px; top: 10%; left: 20%; animation-delay: 0s; }
.particle:nth-child(2) { width: 15px; height: 15px; top: 60%; left: 80%; animation-delay: 2s; }
.particle:nth-child(3) { width: 8px; height: 8px; top: 30%; left: 60%; animation-delay: 4s; }
.particle:nth-child(4) { width: 12px; height: 12px; top: 80%; left: 40%; animation-delay: 6s; }
.particle:nth-child(5) { width: 14px; height: 14px; top: 50%; left: 20%; animation-delay: 8s; }
.particle:nth-child(6) { width: 9px; height: 9px; top: 90%; left: 70%; animation-delay: 10s; }
.particle:nth-child(7) { width: 11px; height: 11px; top: 20%; left: 50%; animation-delay: 12s; }
.particle:nth-child(8) { width: 13px; height: 13px; top: 70%; left: 10%; animation-delay: 14s; }
.particle:nth-child(9) { width: 7px; height: 7px; top: 40%; left: 90%; animation-delay: 16s; }
.particle:nth-child(10) { width: 16px; height: 16px; top: 15%; left: 75%; animation-delay: 18s; }

@keyframes float {
  0%, 100% {
    transform: translateY(0) translateX(0);
    opacity: 0.8;
  }
  25% {
    transform: translateY(-20px) translateX(20px);
    opacity: 0.5;
  }
  50% {
    transform: translateY(20px) translateX(-20px);
    opacity: 0.3;
  }
  75% {
    transform: translateY(-20px) translateX(-20px);
    opacity: 0.6;
  }
}

/* 注册卡片 */
.register-box {
  width: 100%;
  max-width: 480px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: cardSlideIn 0.8s ease-out;
  border: 1px solid rgba(255, 255, 255, 0.2);
  z-index: 10;
}

/* 卡片进入动画 */
@keyframes cardSlideIn {
  from {
    opacity: 0;
    transform: translateX(50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateX(0) scale(1);
  }
}

/* 品牌展示区域 */
.register-header {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  padding: 40px 40px 20px 40px;
  text-align: center;
  color: white;
}

.register-logo {
  margin-bottom: 12px;
}

.logo-icon {
  font-size: 48px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.15);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 0 auto 12px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  animation: logoPulse 2s ease-in-out infinite;
}

/* Logo脉冲动画 */
@keyframes logoPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.register-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
  line-height: 1.2;
}

.register-subtitle {
  font-size: 16px;
  opacity: 0.9;
  font-weight: 400;
  line-height: 1.5;
  max-width: 300px;
  margin: 0 auto;
}

/* 注册步骤指示器 */
.steps-container {
  display: flex;
  justify-content: space-between;
  padding: 0 40px;
  margin-top: 40px;
  position: relative;
}

.steps-line {
  position: absolute;
  top: 16px;
  left: 60px;
  right: 60px;
  height: 2px;
  background: #E5E7EB;
  z-index: 1;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 2;
  flex: 1;
}

.step-dot {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #F3F4F6;
  border: 2px solid #E5E7EB;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #6B7280;
  font-weight: 600;
  margin-bottom: 8px;
  transition: all 0.3s ease;
  position: relative;
}

/* 步骤状态 */
.step-dot.completed {
  background: #10B981;
  border-color: #10B981;
  color: white;
}

.step-dot.current {
  background: #ff7a00;
  border-color: #ff7a00;
  color: white;
}

.step-icon {
  font-size: 16px;
  font-weight: normal;
}

.step-number {
  font-size: 14px;
  font-weight: 600;
}

.step-label {
  font-size: 12px;
  color: #6B7280;
  transition: all 0.3s ease;
}

.step-label.completed {
  color: #10B981;
}

.step-label.current {
  color: #ff7a00;
  font-weight: 600;
}

/* 注册表单 */
.register-form {
  padding: 40px;
}

/* 表单组 */
.form-group {
  margin-bottom: 24px;
}

/* 表单标签 */
.form-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.form-label span {
  font-size: 14px;
  color: #4B5563;
  font-weight: 500;
}

.required-mark {
  color: #EF4444;
  font-size: 12px;
}

/* 输入框样式 */
.register-input {
  width: 100%;
  padding: 16px 20px;
  border: 2px solid #E5E7EB;
  border-radius: 12px;
  background: #F9FAFB;
  font-size: 16px;
  color: #1F2937;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  height: auto;
}

/* 输入框前缀图标 */
.register-input .el-input__prefix {
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
  color: #9CA3AF;
  font-size: 20px;
  transition: color 0.3s ease;
}

/* 输入框聚焦状态 */
.register-input:focus {
  border-color: #ff7a00;
  background: #FFFFFF;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

.register-input:focus .el-input__prefix {
  color: #ff7a00;
}

/* 输入框悬停状态 */
.register-input:hover {
  border-color: #D1D5DB;
  background: #FFFFFF;
}

/* 验证码输入组 */
.verification-code-group {
  display: flex;
  gap: 12px;
  align-items: center;
}

.verification-input {
  flex: 1;
}

/* 获取验证码按钮 */
.get-code-btn {
  padding: 0 20px;
  background: #ff7a00;
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  white-space: nowrap;
  transition: all 0.3s ease;
  height: auto;
  padding: 16px 24px;
  font-weight: 500;
}

.get-code-btn:hover:not(.is-disabled) {
  background: #e66a00;
  transform: translateY(-2px);
  box-shadow: 0 8px 16px rgba(255, 122, 0, 0.2);
}

.get-code-btn.is-disabled {
  background: #9CA3AF;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 密码强度指示器 */
.password-strength {
  height: 4px;
  background: #E5E7EB;
  border-radius: 2px;
  margin-top: 8px;
  overflow: hidden;
}

.strength-bar {
  height: 100%;
  width: 0%;
  transition: width 0.3s ease, background-color 0.3s ease;
}

.strength-text {
  font-size: 12px;
  color: #6B7280;
  margin-top: 4px;
  font-weight: 500;
}

/* 协议条款 */
.agreement-container {
  background: #F9FAFB;
  padding: 16px;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #E5E7EB;
}

.agreement-form-item {
  margin-bottom: 0;
}

.agreement-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.custom-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  width: 100%;
}

.agreement-text {
  font-size: 14px;
  color: #6B7280;
  line-height: 1.5;
  flex: 1;
}

.agreement-link {
  color: #ff7a00;
  text-decoration: none;
  transition: all 0.3s ease;
  font-weight: 500;
}

.agreement-link:hover {
  text-decoration: underline;
  color: #e66a00;
}

/* 注册按钮 */
.register-actions {
  margin-top: 32px;
}

.register-button {
  width: 100%;
  padding: 18px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.2);
  height: auto;
}

/* 注册按钮悬停状态 */
.register-button:hover:not(.is-loading) {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(255, 122, 0, 0.3);
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
}

/* 注册按钮激活状态 */
.register-button:active:not(.is-loading) {
  transform: translateY(0);
  box-shadow: 0 4px 8px rgba(255, 122, 0, 0.3);
}

/* 注册按钮加载状态 */
.register-button.is-loading {
  background: linear-gradient(135deg, #9CA3AF 0%, #D1D5DB 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: not-allowed;
  transform: none;
}

/* 登录链接 */
.login-link {
  text-align: center;
  margin-top: 32px;
  padding: 0 40px 40px;
}

.login-text {
  font-size: 14px;
  color: #6B7280;
}

.login-btn {
  color: #ff7a00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 8px;
  transition: all 0.3s ease;
  position: relative;
}

.login-btn::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  transition: width 0.3s ease;
}

.login-btn:hover {
  color: #e66a00;
  text-decoration: none;
}

.login-btn:hover::after {
  width: 100%;
}

/* 页脚信息 */
.register-footer {
  margin-top: 30px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  opacity: 0.9;
  z-index: 10;
}

/* 表单验证反馈 */
.el-form-item.is-error .register-input {
  border-color: #EF4444;
  background: rgba(239, 68, 68, 0.02);
  box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.1);
}

.el-form-item.is-error .register-input:focus {
  border-color: #EF4444;
  box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.2);
}

.el-form-item.is-success .register-input {
  border-color: #10B981;
  background: rgba(16, 185, 129, 0.02);
  box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.1);
}

/* 表单错误提示 */
.el-form-item__error {
  font-size: 12px;
  color: #EF4444;
  margin-top: 4px;
  padding-left: 4px;
}

/* 响应式设计 - 平板端 */
@media (max-width: 768px) {
  .register-box {
    max-width: 440px;
  }
  
  .register-header {
    padding: 32px;
  }
  
  .register-form {
    padding: 32px;
  }
  
  .steps-container {
    padding: 0 32px;
  }
  
  .login-link {
    padding: 0 32px 32px;
  }
  
  .register-title {
    font-size: 28px;
  }
  
  .register-subtitle {
    font-size: 14px;
  }
}

/* 响应式设计 - 移动端 */
@media (max-width: 480px) {
  .register-container {
    padding: 20px 16px;
  }
  
  .register-box {
    max-width: 90%;
    animation: none;
  }
  
  .register-header {
    padding: 32px 24px 16px 24px;
  }
  
  .register-form {
    padding: 24px;
  }
  
  .steps-container {
    padding: 0 20px;
    margin-top: 32px;
  }
  
  .steps-line {
    left: 50px;
    right: 50px;
  }
  
  .login-link {
    padding: 0 24px 24px;
  }
  
  .register-title {
    font-size: 24px;
  }
  
  .register-subtitle {
    font-size: 14px;
  }
  
  .logo-icon {
    font-size: 40px;
    width: 70px;
    height: 70px;
  }
  
  .form-group {
    margin-bottom: 20px;
  }
  
  .register-input {
    padding: 14px 16px;
    font-size: 15px;
  }
  
  .register-button {
    padding: 16px;
    font-size: 15px;
  }
}

/* 响应式设计 - 小屏幕手机 */
@media (max-width: 320px) {
  .register-box {
    max-width: 100%;
    border-radius: 16px;
    box-shadow: none;
  }
  
  .register-header {
    padding: 24px 16px 16px 16px;
  }
  
  .register-form {
    padding: 20px;
  }
  
  .verification-code-group {
    flex-direction: column;
  }
  
  .get-code-btn {
    width: 100%;
    margin-top: 12px;
    padding: 14px 20px;
  }
  
  .register-title {
    font-size: 20px;
  }
  
  .register-subtitle {
    font-size: 13px;
  }
  
  .logo-icon {
    font-size: 36px;
    width: 60px;
    height: 60px;
  }
}
</style>