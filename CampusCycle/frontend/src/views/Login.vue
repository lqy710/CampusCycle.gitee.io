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
        
        <!-- 登录表单 -->
        <el-form 
          :model="loginForm" 
          :rules="rules" 
          ref="loginFormRef" 
          label-position="top"
          class="login-form"
        >
          <!-- 错误提示 -->
          <div v-if="errorMessage" class="error-message">
            <el-icon class="error-icon"><WarningFilled /></el-icon>
            {{ errorMessage }}
          </div>
          
          <el-form-item label="用户名/邮箱/手机号" prop="username">
            <div class="input-container">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名/邮箱/手机号"
                prefix-icon="User"
                size="large"
                class="login-input"
              >
              </el-input>
            </div>
          </el-form-item>
          
          <el-form-item label="密码" prop="password">
            <div class="input-container">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                show-password
                size="large"
                class="login-input"
              >
              </el-input>
            </div>
          </el-form-item>
          
          <!-- 记住我和忘记密码 -->
          <div class="form-footer">
            <div class="remember-me">
              <el-checkbox v-model="rememberMe" class="remember-checkbox">记住我</el-checkbox>
            </div>
            <div class="forgot-password">
              <router-link to="/forgot-password" class="forgot-link">忘记密码？</router-link>
            </div>
          </div>
          
          <el-form-item class="login-actions">
            <el-button
              type="primary"
              native-type="submit"
              size="large"
              :loading="loading"
              @click="handleLogin"
              class="login-button"
            >
              <el-icon v-if="!loading" class="login-button-icon"><ArrowRight /></el-icon>
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
          
          <!-- 分割线 -->
          <div class="divider">
            <span class="divider-line"></span>
            <span class="divider-text">其他登录方式</span>
            <span class="divider-line"></span>
          </div>
          
          <!-- 第三方登录 -->
          <div class="social-login">
            <el-button
              type="default"
              size="large"
              class="social-button wechat"
              @click="handleSocialLogin('wechat')"
            >
              <el-icon class="social-icon">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5.39 7.17c-.26-.15-1.54-.78-1.79-.84c-.25-.06-.45.11-.35.34c.1.23 1.2.81 1.44.91c.24.1.45-.1.36-.33zm-3.5 4.9c-.33.12-.8.24-1.21.32c-.41.08-.83.12-1.26.12s-.85-.04-1.26-.12c-.41-.08-.88-.2-1.21-.32c-.37-.14-.58-.53-.46-.92c.12-.37.51-.58.9-.44c.33.12.8.25 1.21.33c.41.08.83.12 1.26.12s.85-.04 1.26-.12c.41-.08.88-.2 1.21-.33c.39-.14.78.07.9.44c.12.39-.09.78-.46.92zM12 5c1.38 0 2.63.56 3.54 1.46C17.44 7.37 18 8.62 18 10c0 1.38-.56 2.63-1.46 3.54C14.63 14.44 13.38 15 12 15s-2.63-.56-3.54-1.46C6.56 12.63 6 11.38 6 10c0-1.38.56-2.63 1.46-3.54C9.37 5.56 10.62 5 12 5z"/></svg>
              </el-icon>
              微信
            </el-button>
            <el-button
              type="default"
              size="large"
              class="social-button qq"
              @click="handleSocialLogin('qq')"
            >
              <el-icon class="social-icon">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm3.78 14.94c-.27.21-.6.33-.94.39c-.35.06-.7.09-1.06.09c-.36 0-.71-.03-1.06-.09c-.34-.06-.67-.18-.94-.39c-.27-.21-.47-.47-.58-.77c-.11-.3-.12-.62-.04-.93c.08-.3.28-.57.56-.76c.28-.19.61-.31.97-.36c.36-.05.73-.07 1.1-.07c.37 0 .74.02 1.1.07c.36.05.69.17.97.36c.28.19.48.46.56.76c.08.31.07.63-.04.93c-.11.3-.31.56-.58.77zm-2.49-3.86c-.38 0-.75.03-1.11.09c-.37.06-.72.17-1.05.32c-.33.15-.61.36-.84.61c-.23.25-.41.53-.54.84c-.13.31-.2.65-.21 1.01c-.01.36.05.72.16 1.06c.11.34.28.65.51.92c.23.27.51.49.83.66c.32.17.68.32 1.06.38c.38.12.79.18 1.21.18s.83-.06 1.21-.18c.32-.17.61-.39.83-.66c.23-.27.4-.58.51-.92c.11-.34.17-.7.16-1.06c-.01-.36-.08-.7-.21-1.01c-.13-.31-.31-.59-.54-.84c-.23-.25-.51-.46-.84-.61c-.33-.15-.68-.26-1.05-.32c-.36-.06-.73-.09-1.11-.09zm0-3.59c-.37 0-.73.02-1.09.06c-.36.04-.71.11-1.04.21c-.33.1-.63.24-.91.41c-.28.17-.52.38-.71.62c-.19.24-.34.51-.45.81c-.11.3-.17.63-.19.98c-.02.35.02.7.12 1.03c.1.33.26.63.47.9c.21.27.47.5.77.68c.3.18.64.32 1.01.41c.37.09.76.14 1.16.14s.79-.05 1.16-.14c.37-.09.71-.23 1.01-.41c.3-.18.56-.41.77-.68c.21-.27.37-.57.47-.9c.1-.33.14-.68.12-1.03c-.02-.35-.08-.68-.19-.98c-.11-.3-.26-.57-.45-.81c-.19-.24-.43-.45-.71-.62c-.28-.17-.58-.31-.91-.41c-.33-.1-.68-.17-1.04-.21c-.36-.04-.72-.06-1.09-.06z"/></svg>
              </el-icon>
              QQ
            </el-button>
            <el-button
              type="default"
              size="large"
              class="social-button weibo"
              @click="handleSocialLogin('weibo')"
            >
              <el-icon class="social-icon">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24"><path fill="currentColor" d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm5.39 7.17c-.26-.15-1.54-.78-1.79-.84c-.25-.06-.45.11-.35.34c.1.23 1.2.81 1.44.91c.24.1.45-.1.36-.33zm-3.5 4.9c-.33.12-.8.24-1.21.32c-.41.08-.83.12-1.26.12s-.85-.04-1.26-.12c-.41-.08-.88-.2-1.21-.32c-.37-.14-.58-.53-.46-.92c.12-.37.51-.58.9-.44c.33.12.8.25 1.21.33c.41.08.83.12 1.26.12s.85-.04 1.26-.12c.41-.08.88-.2 1.21-.33c.39-.14.78.07.9.44c.12.39-.09.78-.46.92zM12 5c1.38 0 2.63.56 3.54 1.46C17.44 7.37 18 8.62 18 10c0 1.38-.56 2.63-1.46 3.54C14.63 14.44 13.38 15 12 15s-2.63-.56-3.54-1.46C6.56 12.63 6 11.38 6 10c0-1.38.56-2.63 1.46-3.54C9.37 5.56 10.62 5 12 5z"/></svg>
              </el-icon>
              微博
            </el-button>
          </div>
          
          <!-- 注册引导 -->
          <div class="register-section">
            <span class="register-text">还没有账号？</span>
            <router-link to="/register" class="register-btn">立即注册</router-link>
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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import useUserStore from '../stores/user'
// 导入Element Plus图标
import { Goods, ArrowRight, WarningFilled } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 表单数据
const loginForm = reactive({
  username: localStorage.getItem('rememberedUsername') || '',
  password: localStorage.getItem('rememberedPassword') || ''
})

// 错误信息
const errorMessage = ref('')

// 记住我功能
const rememberMe = ref(!!localStorage.getItem('rememberedUsername'))

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名/邮箱/手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

// 表单引用
const loginFormRef = ref(null)

// 加载状态
const loading = ref(false)

// 登录处理
const handleLogin = async () => {
  // 重置错误信息
  errorMessage.value = ''
  
  // 表单验证
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      
      try {
        const result = await userStore.login(loginForm)
        if (result.success) {
          ElMessage.success('登录成功')
          
          // 处理记住密码
          if (rememberMe.value) {
            localStorage.setItem('rememberedUsername', loginForm.username)
            localStorage.setItem('rememberedPassword', loginForm.password)
          } else {
            localStorage.removeItem('rememberedUsername')
            localStorage.removeItem('rememberedPassword')
          }
          
          // 根据用户角色决定跳转页面
          const userInfo = JSON.parse(localStorage.getItem('userInfo'))
          if (userInfo && userInfo.role === 'ADMIN') {
            // 管理员跳转到管理后台
            router.push('/admin')
          } else {
            // 普通用户跳转到首页
            router.push('/')
          }
        } else {
          errorMessage.value = result.message || '登录失败，请检查用户名和密码'
        }
      } catch (error) {
        errorMessage.value = '登录失败，请稍后重试'
        console.error('登录错误:', error)
      } finally {
        loading.value = false
      }
    } else {
      console.log('表单验证失败')
      return false
    }
  })
}

// 第三方登录处理
const handleSocialLogin = (type) => {
  ElMessage.info(`${type}登录功能正在开发中`)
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

/* 表单底部 - 记住我和忘记密码 */
.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 0 4px;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
}

.remember-checkbox {
  font-size: 14px;
  color: #6B7280;
  font-weight: 400;
}

/* 自定义复选框样式 */
.remember-checkbox .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #ff7a00;
  border-color: #ff7a00;
}

.remember-checkbox .el-checkbox__input.is-checked+.el-checkbox__label {
  color: #ff7a00;
}

.forgot-password {
  font-size: 14px;
}

.forgot-link {
  color: #ff7a00;
  text-decoration: none;
  transition: all 0.3s ease;
  font-weight: 500;
}

.forgot-link:hover {
  text-decoration: underline;
  color: #ff9533;
}

/* 登录按钮 */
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

/* 登录按钮悬停状态 */
.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(255, 122, 0, 0.3);
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
}

/* 登录按钮激活状态 */
.login-button:active {
  transform: translateY(0);
  box-shadow: 0 4px 8px rgba(255, 122, 0, 0.3);
}

/* 登录按钮加载状态 */
.login-button.is-loading {
  background: linear-gradient(135deg, #94A3B8 0%, #CBD5E1 100%);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  cursor: not-allowed;
  transform: none;
}

/* 登录按钮图标 */
.login-button-icon {
  font-size: 18px;
  transition: all 0.3s ease;
}

.login-button:hover .login-button-icon {
  transform: translateX(2px);
}

/* 分割线 */
.divider {
  display: flex;
  align-items: center;
  margin: 32px 0;
}

.divider-line {
  flex-grow: 1;
  height: 1px;
  background: #E5E7EB;
}

.divider-text {
  margin: 0 16px;
  color: #6B7280;
  font-size: 14px;
  white-space: nowrap;
}

/* 第三方登录 */
.social-login {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  margin-bottom: 32px;
}

.social-button {
  padding: 12px;
  border: 1px solid #E5E7EB;
  background: white;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: #4B5563;
  gap: 8px;
}

/* 第三方按钮悬停状态 */
.social-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #D1D5DB;
}

/* 第三方图标 */
.social-icon {
  font-size: 24px;
}

.social-button.wechat .social-icon {
  color: #07C160;
}

.social-button.qq .social-icon {
  color: #12B7F5;
}

.social-button.weibo .social-icon {
  color: #E6162D;
}

/* 注册引导区域 */
.register-section {
  text-align: center;
  margin-top: 0;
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
  color: #ff9533;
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
  
  .social-login {
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
  }
  
  .social-button {
    padding: 10px;
    font-size: 13px;
  }
  
  .social-icon {
    font-size: 20px;
  }
  
  .form-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .remember-me {
    width: 100%;
  }
  
  .forgot-password {
    width: 100%;
    text-align: right;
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
  
  .social-login {
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }
  
  .social-button {
    padding: 8px;
    font-size: 12px;
  }
  
  .social-icon {
    font-size: 18px;
  }
}
</style>