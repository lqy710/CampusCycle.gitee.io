<template>
  <div class="login-container">
    <!-- 背景动画效果 -->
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
    
    <div class="login-content">
      <!-- 登录卡片 -->
      <div class="login-box">
        <!-- 品牌展示区域 -->
        <div class="login-header">
          <div class="login-logo">
            <el-icon class="logo-icon"><Goods /></el-icon>
          </div>
          <h1 class="login-title">校园闲置物品交易平台</h1>
          <p class="login-subtitle">高效、安全、便捷的校园闲置交易解决方案</p>
        </div>
        
        <!-- 忘记密码表单 -->
        <el-form 
          :model="forgotForm" 
          :rules="rules" 
          ref="forgotFormRef" 
          label-position="top"
          class="login-form"
        >
          <!-- 错误提示 -->
          <div v-if="errorMessage" class="error-message">
            <el-icon class="error-icon"><WarningFilled /></el-icon>
            {{ errorMessage }}
          </div>
          
          <el-form-item label="邮箱" prop="email">
            <div class="input-container">
              <el-input
                v-model="forgotForm.email"
                placeholder="请输入注册邮箱"
                prefix-icon="Message"
                size="large"
                class="login-input"
              >
              </el-input>
            </div>
          </el-form-item>
          
          <el-form-item label="验证码" prop="code">
            <div class="input-container code-container">
              <el-input
                v-model="forgotForm.code"
                placeholder="请输入验证码"
                prefix-icon="Key"
                size="large"
                class="login-input code-input"
              >
              </el-input>
              <el-button
                type="primary"
                size="large"
                :disabled="countdown > 0"
                @click="sendCode"
                class="send-code-btn"
              >
                {{ countdown > 0 ? `${countdown}秒后重发` : '发送验证码' }}
              </el-button>
            </div>
          </el-form-item>
          
          <el-form-item label="新密码" prop="newPassword">
            <div class="input-container">
              <el-input
                v-model="forgotForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                prefix-icon="Lock"
                show-password
                size="large"
                class="login-input"
              >
              </el-input>
            </div>
          </el-form-item>
          
          <el-form-item label="确认密码" prop="confirmPassword">
            <div class="input-container">
              <el-input
                v-model="forgotForm.confirmPassword"
                type="password"
                placeholder="请确认新密码"
                prefix-icon="Lock"
                show-password
                size="large"
                class="login-input"
              >
              </el-input>
            </div>
          </el-form-item>
          
          <el-form-item class="login-actions">
            <el-button
              type="primary"
              native-type="submit"
              size="large"
              :loading="loading"
              @click="handleResetPassword"
              class="login-button"
            >
              <el-icon v-if="!loading" class="login-button-icon"><RefreshRight /></el-icon>
              {{ loading ? '重置中...' : '重置密码' }}
            </el-button>
          </el-form-item>
          
          <!-- 返回登录 -->
          <div class="register-section">
            <router-link to="/login" class="register-btn">返回登录</router-link>
          </div>
        </el-form>
      </div>
      
      <!-- 页脚信息 -->
      <div class="login-footer">
        <p>© 2024 CampusCycle. All rights reserved.</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'
// 导入Element Plus图标
import { Goods, RefreshRight, WarningFilled } from '@element-plus/icons-vue'

const router = useRouter()

// 表单数据
const forgotForm = reactive({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

// 错误信息
const errorMessage = ref('')

// 确认密码验证
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== forgotForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 6, max: 6, message: '验证码长度为6位', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 表单引用
const forgotFormRef = ref(null)

// 加载状态
const loading = ref(false)

// 倒计时
const countdown = ref(0)

// 发送验证码
const sendCode = async () => {
  // 验证邮箱格式
  if (!/^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/.test(forgotForm.email)) {
    ElMessage.error('请输入正确的邮箱格式')
    return
  }
  
  try {
    await axios.post('/auth/send-code', { email: forgotForm.email })
    ElMessage.success('验证码发送成功')
    
    // 开始倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '验证码发送失败，请稍后重试')
  }
}

// 重置密码
const handleResetPassword = async () => {
  // 重置错误信息
  errorMessage.value = ''
  
  // 表单验证
  if (!forgotFormRef.value) return
  
  await forgotFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      
      try {
        await axios.post('/auth/reset-password', forgotForm)
        ElMessage.success('密码重置成功，请登录')
        router.push('/login')
      } catch (error) {
        errorMessage.value = error.response?.data?.message || '密码重置失败，请稍后重试'
        console.error('重置密码错误:', error)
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

/* 登录容器 - 渐变背景和动画 */
.login-container {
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

/* 登录内容容器 */
.login-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 10;
  width: 100%;
  max-width: 440px;
}

/* 登录卡片 - 玻璃态效果和进入动画 */
.login-box {
  width: 100%;
  max-width: 440px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: cardSlideUp 0.8s ease-out;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

/* 卡片进入动画 */
@keyframes cardSlideUp {
  from {
    opacity: 0;
    transform: translateY(50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 品牌展示区域 */
.login-header {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  padding: 40px 40px 20px 40px;
  text-align: center;
  color: white;
}

.login-logo {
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

.login-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
  line-height: 1.2;
}

.login-subtitle {
  font-size: 16px;
  opacity: 0.9;
  font-weight: 400;
  line-height: 1.5;
  max-width: 300px;
  margin: 0 auto;
}

/* 登录表单 */
.login-form {
  padding: 40px;
}

.login-form .el-form-item {
  margin-bottom: 24px;
}

.login-form .el-form-item__label {
  font-weight: 500;
  color: #4B5563;
  font-size: 14px;
  margin-bottom: 6px;
  display: block;
  text-align: left;
}

/* 输入框容器 */
.input-container {
  position: relative;
}

/* 验证码容器 */
.code-container {
  display: flex;
  gap: 12px;
}

.code-input {
  flex: 1;
}

.send-code-btn {
  width: auto;
  padding: 0 20px;
  height: auto;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  border-radius: 12px;
}

/* 输入框样式 */
.login-input {
  width: 100%;
  padding: 16px 20px 16px 50px;
  border: 2px solid #E5E7EB;
  border-radius: 12px;
  background: #F9FAFB;
  font-size: 16px;
  color: #1F2937;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  height: auto;
}

/* 输入框前缀图标 */
.login-input .el-input__prefix {
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
  color: #9CA3AF;
  font-size: 20px;
  transition: color 0.3s ease;
}

/* 输入框聚焦状态 */
.login-input:focus {
  border-color: #ff7a00;
  background: #FFFFFF;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

.login-input:focus .el-input__prefix {
  color: #ff7a00;
}

/* 输入框悬停状态 */
.login-input:hover {
  border-color: #D1D5DB;
  background: #FFFFFF;
}

/* 输入框错误状态 */
.el-form-item.is-error .login-input {
  border-color: #EF4444;
  background: rgba(239, 68, 68, 0.02);
  box-shadow: 0 0 0 4px rgba(239, 68, 68, 0.1);
}

.el-form-item.is-error .login-input .el-input__prefix {
  color: #EF4444;
}

/* 输入框成功状态 */
.el-form-item.is-success .login-input {
  border-color: #10B981;
  background: rgba(16, 185, 129, 0.02);
  box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.1);
}

.el-form-item.is-success .login-input .el-input__prefix {
  color: #10B981;
}

/* 密码显示切换按钮 */
.login-input .el-input__suffix {
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  color: #9CA3AF;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.login-input .el-input__suffix:hover {
  background: rgba(0, 0, 0, 0.05);
  color: #6B7280;
}

/* 错误提示 */
.error-message {
  background: #FEF2F2;
  border: 1px solid #FECACA;
  color: #DC2626;
  padding: 12px 16px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  animation: errorSlideIn 0.3s ease-out;
}

@keyframes errorSlideIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.error-icon {
  color: #DC2626;
  font-size: 16px;
}

/* 重置密码按钮 */
.login-actions {
  margin-top: 0;
}

.login-button {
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
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  height: auto;
}

/* 重置密码按钮悬停状态 */
.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(255, 122, 0, 0.3);
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
}

/* 重置密码按钮激活状态 */
.login-button:active {
  transform: translateY(0);
  box-shadow: 0 4px 8px rgba(255, 122, 0, 0.3);
}

/* 重置密码按钮加载状态 */
.login-button.is-loading {
  background: linear-gradient(135deg, #94A3B8 0%, #CBD5E1 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: not-allowed;
  transform: none;
}

/* 返回登录区域 */
.register-section {
  text-align: center;
  margin-top: 20px;
  padding-top: 0;
}

.register-text {
  font-size: 14px;
  color: #6B7280;
}

.register-btn {
  color: #ff7a00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 8px;
  transition: all 0.3s ease;
  position: relative;
  display: inline-block;
}

.register-btn::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  transition: width 0.3s ease;
}

.register-btn:hover {
  color: #3730A3;
  text-decoration: none;
}

.register-btn:hover::after {
  width: 100%;
}

/* 页脚信息 */
.login-footer {
  margin-top: 30px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  opacity: 0.9;
  z-index: 10;
}

/* 响应式设计 - 平板端 */
@media (max-width: 768px) {
  .login-content {
    max-width: 400px;
  }
  
  .login-box {
    max-width: 400px;
  }
  
  .login-header {
    padding: 32px;
  }
  
  .login-form {
    padding: 32px;
  }
  
  .login-title {
    font-size: 28px;
  }
  
  .login-subtitle {
    font-size: 14px;
  }
}

/* 响应式设计 - 移动端 */
@media (max-width: 480px) {
  .login-container {
    padding: 20px 16px;
  }
  
  .login-content {
    max-width: 90%;
  }
  
  .login-box {
    max-width: 90%;
    border-radius: 16px;
    animation: none;
  }
  
  .login-header {
    padding: 32px 24px 16px 24px;
  }
  
  .login-form {
    padding: 24px;
  }
  
  .login-title {
    font-size: 24px;
  }
  
  .login-subtitle {
    font-size: 14px;
  }
  
  .logo-icon {
    font-size: 40px;
    width: 70px;
    height: 70px;
  }
  
  .login-input {
    padding: 14px 20px 14px 50px;
    font-size: 15px;
  }
  
  .login-button {
    padding: 16px;
    font-size: 15px;
  }
  
  .code-container {
    flex-direction: column;
  }
  
  .send-code-btn {
    width: 100%;
    padding: 16px;
  }
}

/* 响应式设计 - 小屏幕手机 */
@media (max-width: 320px) {
  .login-content {
    max-width: 100%;
  }
  
  .login-box {
    max-width: 100%;
    border-radius: 0;
    box-shadow: none;
  }
  
  .login-header {
    padding: 24px 16px 16px 16px;
  }
  
  .login-form {
    padding: 20px;
  }
  
  .login-title {
    font-size: 20px;
  }
  
  .login-subtitle {
    font-size: 13px;
  }
  
  .logo-icon {
    font-size: 36px;
    width: 60px;
    height: 60px;
  }
}
</style>