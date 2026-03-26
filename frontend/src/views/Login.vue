<template>
  <div class="login-container">
    <!-- 左右分栏布局 -->
    <div class="login-layout">
      <!-- 左侧品牌展示区域 -->
      <div class="login-brand-section">
        <div class="brand-content">
          <!-- Logo -->
          <div class="brand-logo">
            <el-icon class="logo-icon"><Goods /></el-icon>
            <h1 class="logo-text">CampusCycle</h1>
          </div>
          
          <!-- 品牌标语 -->
          <h2 class="brand-title">校园闲置物品交易平台</h2>
          <p class="brand-subtitle">高效、安全、便捷的校园闲置交易解决方案</p>
        </div>
      </div>
      
      <!-- 右侧登录表单区域 -->
      <div class="login-form-section">
        <div class="form-container">
          <!-- 登录标题 -->
          <div class="form-header">
            <h2 class="form-title">用户登录</h2>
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
            
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="请输入用户名/邮箱/手机号"
                prefix-icon="User"
                size="large"
                class="login-input"
              >
              </el-input>
            </el-form-item>
            
            <el-form-item prop="password">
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
                {{ loading ? '登录中...' : '登录' }}
              </el-button>
            </el-form-item>
            
            <!-- 注册引导 -->
            <div class="register-section">
              <span class="register-text">还没有账号？</span>
              <router-link to="/register" class="register-btn">立即注册</router-link>
            </div>
          </el-form>
          
          <!-- 页脚信息 -->
          <div class="login-footer">
            <p>© 2025 CampusCycle. All rights reserved.</p>
          </div>
        </div>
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
import { Goods, ArrowRight, WarningFilled, Check, Clock, Star } from '@element-plus/icons-vue'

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
          if (userInfo && userInfo.role && userInfo.role.toUpperCase() === 'ADMIN') {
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

/* 登录容器 */
.login-container {
  position: relative;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  overflow: hidden;
}

/* 左右分栏布局 */
.login-layout {
  display: flex;
  min-height: 80vh;
  max-width: 1000px;
  margin: 50px auto;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.1);
  border-radius: 16px;
  overflow: hidden;
}

/* 左侧品牌展示区域 */
.login-brand-section {
  flex: 1;
  background: #ff7a00;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  position: relative;
  overflow: hidden;
}

.brand-content {
  z-index: 10;
  max-width: 300px;
  text-align: center;
}

/* Logo */
.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 24px;
}

.logo-icon {
  font-size: 36px;
  color: white;
  background: rgba(255, 255, 255, 0.2);
  width: 64px;
  height: 64px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.logo-text {
  font-size: 24px;
  font-weight: 700;
  letter-spacing: -0.5px;
}

/* 品牌标题 */
.brand-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 12px;
  line-height: 1.3;
}

.brand-subtitle {
  font-size: 14px;
  opacity: 0.9;
  margin-bottom: 0;
  line-height: 1.5;
}

/* 右侧登录表单区域 */
.login-form-section {
  flex: 1;
  background: #fff5eb;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.form-container {
  width: 100%;
  max-width: 380px;
  background: white;
  padding: 40px;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  margin: 0;
}

/* 表单标题 */
.form-header {
  margin-bottom: 32px;
  text-align: center;
}

.form-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 0;
}

/* 登录表单 */
.login-form {
  width: 100%;
}

.login-form .el-form-item {
  margin-bottom: 24px;
}

/* 输入框样式 */
.login-input {
  width: 100%;
  height: auto;
  border: none !important;
  box-shadow: none !important;
}

.login-input .el-input__inner {
  width: 100%;
  padding: 14px 16px 14px 48px;
  border: 2px solid #999 !important;
  border-radius: 8px !important;
  font-size: 16px;
  color: #333;
  transition: border-color 0.3s ease;
  height: auto;
  background: white;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 输入框前缀图标 */
.login-input .el-input__prefix {
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  font-size: 18px;
}

/* 输入框聚焦状态 */
.login-input .el-input__inner:focus {
  border-color: #ff7a00 !important;
  outline: none !important;
  box-shadow: none !important;
}

/* 移除Element Plus默认边框 */
.login-input.el-input {
  border: none !important;
  box-shadow: none !important;
  --el-input-border-color: transparent !important;
  --el-input-focus-border-color: transparent !important;
  --el-input-hover-border-color: transparent !important;
}

.login-input.el-input.is-focus {
  border: none !important;
  box-shadow: none !important;
  --el-input-border-color: transparent !important;
  --el-input-focus-border-color: transparent !important;
  --el-input-hover-border-color: transparent !important;
}

.login-input.el-input:hover {
  border: none !important;
  box-shadow: none !important;
  --el-input-border-color: transparent !important;
  --el-input-focus-border-color: transparent !important;
  --el-input-hover-border-color: transparent !important;
}

/* 移除输入框容器的边框，保留输入框的底部边框 */
.login-input.el-input .el-input__wrapper {
  border: none !important;
  box-shadow: none !important;
}

/* 确保输入框容器也没有边框 */
.login-input .el-input__wrapper {
  border: none !important;
  box-shadow: none !important;
  background-color: transparent !important;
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
}

.error-icon {
  color: #DC2626;
  font-size: 16px;
  flex-shrink: 0;
}

/* 表单底部 - 记住我和忘记密码 */
.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.remember-me {
  display: flex;
  align-items: center;
}

.remember-checkbox {
  font-size: 14px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.remember-checkbox:hover {
  color: #ff7a00;
}

/* 自定义复选框样式 */
.remember-checkbox .el-checkbox__input {
  width: 16px;
  height: 16px;
  margin-right: 4px;
}

.remember-checkbox .el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: #ff7a00;
  border-color: #ff7a00;
  width: 16px;
  height: 16px;
}

.forgot-password {
  font-size: 14px;
}

.forgot-link {
  color: #ff7a00;
  text-decoration: none;
  font-weight: 500;
}

.forgot-link:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 登录按钮 */
.login-actions {
  margin-top: 0;
}

.login-button {
  width: 100%;
  padding: 14px;
  background: #ff7a00;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s ease;
  display: flex;
  justify-content: center;
  align-items: center;
  height: auto;
}

/* 登录按钮悬停状态 */
.login-button:hover {
  background: #ff9533;
}

/* 登录按钮激活状态 */
.login-button:active {
  background: #e66a00;
}

/* 登录按钮加载状态 */
.login-button.is-loading {
  background: #94A3B8;
  cursor: not-allowed;
}

/* 注册引导区域 */
.register-section {
  text-align: center;
  margin-top: 20px;
}

.register-text {
  font-size: 14px;
  color: #666;
}

.register-btn {
  color: #ff7a00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 8px;
  transition: color 0.3s ease;
}

.register-btn:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 页脚信息 */
.login-footer {
  margin-top: 24px;
  text-align: center;
  color: #999;
  font-size: 12px;
}

.login-footer p {
  margin: 0;
}

/* 响应式设计调整 */
@media (max-width: 768px) {
  .login-form-section {
    padding: 40px;
  }
  
  .form-container {
    padding: 32px;
    max-width: 100%;
  }
  
  .form-title {
    font-size: 20px;
  }
  
  .login-input {
    padding: 14px 16px 14px 48px;
  }
  
  .login-button {
    padding: 14px;
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .login-form-section {
    padding: 30px 20px;
  }
  
  .form-container {
    padding: 24px;
    border-radius: 8px;
  }
  
  .form-title {
    font-size: 18px;
  }
  
  .login-input {
    padding: 12px 14px 12px 44px;
    font-size: 15px;
  }
  
  .login-input .el-input__prefix {
    left: 14px;
    font-size: 16px;
  }
  
  .login-button {
    padding: 12px;
    font-size: 15px;
  }
}

/* 响应式设计 - 平板端 */
@media (max-width: 768px) {
  .login-layout {
    flex-direction: column;
  }
  
  .login-brand-section {
    padding: 40px 20px;
    text-align: center;
  }
  
  .login-form-section {
    padding: 40px 20px;
  }
  
  .form-container {
    max-width: 400px;
  }
  
  .brand-title {
    font-size: 24px;
  }
  
  .brand-subtitle {
    font-size: 14px;
  }
}

/* 响应式设计 - 移动端 */
@media (max-width: 480px) {
  .login-container {
    padding: 0;
  }
  
  .login-layout {
    box-shadow: none;
  }
  
  .login-brand-section {
    padding: 30px 20px;
  }
  
  .login-form-section {
    padding: 30px 20px;
  }
  
  .form-container {
    max-width: 100%;
  }
  
  .brand-logo {
    flex-direction: column;
    gap: 12px;
  }
  
  .logo-icon {
    font-size: 40px;
    width: 70px;
    height: 70px;
  }
  
  .logo-text {
    font-size: 28px;
  }
  
  .brand-title {
    font-size: 20px;
  }
  
  .brand-subtitle {
    font-size: 13px;
  }
  
  .login-input {
    padding: 12px 14px 12px 44px;
    font-size: 15px;
  }
  
  .login-button {
    padding: 12px;
    font-size: 15px;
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
  .login-brand-section {
    padding: 20px 16px;
  }
  
  .login-form-section {
    padding: 20px 16px;
  }
  
  .logo-text {
    font-size: 24px;
  }
  
  .brand-title {
    font-size: 18px;
  }
  
  .brand-subtitle {
    font-size: 12px;
  }
}
</style>