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
      
      <!-- 右侧忘记密码表单区域 -->
      <div class="login-form-section">
        <div class="form-container">
          <!-- 忘记密码标题 -->
          <div class="form-header">
            <h2 class="form-title">重置密码</h2>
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
            
            <el-form-item prop="email">
              <el-input
                v-model="forgotForm.email"
                placeholder="请输入注册邮箱"
                prefix-icon="Message"
                size="large"
                class="login-input"
              >
              </el-input>
            </el-form-item>
            
            <el-form-item prop="code">
              <div class="verification-code-group">
                <el-input
                  v-model="forgotForm.code"
                  placeholder="请输入验证码"
                  prefix-icon="Key"
                  size="large"
                  class="login-input verification-input"
                >
                </el-input>
                <el-button
                  type="primary"
                  size="large"
                  :disabled="countdown > 0"
                  @click="sendCode"
                  class="get-code-btn"
                >
                  {{ countdown > 0 ? `${countdown}秒后重发` : '发送验证码' }}
                </el-button>
              </div>
            </el-form-item>
            
            <el-form-item prop="newPassword">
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
            </el-form-item>
            
            <el-form-item prop="confirmPassword">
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
                {{ loading ? '重置中...' : '重置密码' }}
              </el-button>
            </el-form-item>
            
            <!-- 返回登录 -->
            <div class="register-section">
              <router-link to="/login" class="register-btn">返回登录</router-link>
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
  border-radius: 8px;
  font-size: 14px;
  white-space: nowrap;
  transition: all 0.3s ease;
  height: auto;
  padding: 14px 20px;
  font-weight: 500;
}

.get-code-btn:hover:not(.is-disabled) {
  background: #ff9533;
}

.get-code-btn.is-disabled {
  background: #9CA3AF;
  cursor: not-allowed;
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
  
  .login-input .el-input__prefix {
    left: 14px;
    font-size: 16px;
  }
  
  .login-button {
    padding: 12px;
    font-size: 15px;
  }
  
  .verification-code-group {
    flex-direction: column;
    align-items: stretch;
  }
  
  .get-code-btn {
    margin-top: 12px;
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