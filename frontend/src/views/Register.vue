<template>
  <div class="register-container">
    <!-- 左右分栏布局 -->
    <div class="register-layout">
      <!-- 左侧品牌展示区域 -->
      <div class="register-brand-section">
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
      
      <!-- 右侧注册表单区域 -->
      <div class="register-form-section">
        <div class="form-container">
          <!-- 注册标题 -->
          <div class="form-header">
            <h2 class="form-title">用户注册</h2>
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
            <el-row :gutter="16">
              <el-col :xs="24" :sm="24" :md="12">
                <el-form-item prop="email" class="form-group">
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
              <div class="password-strength-container">
                <div class="password-strength">
                  <div 
                    v-for="i in 3" 
                    :key="i"
                    class="strength-segment"
                    :class="{ active: i <= passwordStrength }"
                    :style="getSegmentStyle(i)"
                  ></div>
                </div>
                <div class="strength-info">
                  <span class="strength-text" :class="getStrengthClass()">{{ passwordStrengthText }}</span>
                  <span class="strength-hint" v-if="passwordStrength > 0">{{ passwordStrengthHint }}</span>
                </div>
              </div>
            </el-form-item>
            
            <!-- 确认密码 -->
            <el-form-item prop="confirmPassword" class="form-group">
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
                      我已阅读并同意<router-link to="/user-agreement" class="agreement-link">《用户服务协议》</router-link>和<router-link to="/privacy-policy" class="agreement-link">《隐私政策》</router-link>
                    </span>
                  </el-checkbox>
                </div>
              </el-form-item>
            </div>
            
            <!-- 注册按钮 -->
            <el-form-item class="register-actions">
              <el-button
                type="primary"
                native-type="button"
                size="large"
                :loading="loading"
                :disabled="!canSubmit"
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
          
          <!-- 页脚信息 -->
          <div class="register-footer">
            <p>© 2025 CampusCycle. All rights reserved.</p>
          </div>
        </div>
      </div>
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
    { required: true, message: '请阅读并同意用户协议和隐私政策', trigger: ['change', 'blur'] }
  ]
}

// 表单引用
const registerFormRef = ref(null)

// 加载状态
const loading = ref(false)

// 计算属性：是否可以提交表单
const canSubmit = computed(() => {
  return !loading.value
})

// 注册处理
const handleRegister = async () => {
  // 表单验证
  if (!registerFormRef.value) return
  
  // 先检查协议是否勾选
  if (!registerForm.agreement) {
    ElMessage.warning('请阅读并同意用户协议和隐私政策')
    return
  }
  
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

/* 注册容器 */
.register-container {
  position: relative;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  overflow: hidden;
}

/* 左右分栏布局 */
.register-layout {
  display: flex;
  min-height: 80vh;
  max-width: 1000px;
  margin: 50px auto;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.1);
  border-radius: 16px;
  overflow: hidden;
}

/* 左侧品牌展示区域 */
.register-brand-section {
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

/* 右侧注册表单区域 */
.register-form-section {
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

/* 注册表单 */
.register-form {
  width: 100%;
}

.register-form .el-form-item {
  margin-bottom: 24px;
}

/* 表单组 */
.form-group {
  margin-bottom: 24px;
}

/* 输入框样式 */
.register-input {
  width: 100%;
  height: auto;
  border: none !important;
  box-shadow: none !important;
}

.register-input .el-input__inner {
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
.register-input .el-input__prefix {
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #999;
  font-size: 18px;
}

/* 输入框聚焦状态 */
.register-input .el-input__inner:focus {
  border-color: #ff7a00 !important;
  outline: none !important;
  box-shadow: none !important;
}

/* 移除Element Plus默认边框 */
.register-input.el-input {
  border: none !important;
  box-shadow: none !important;
  --el-input-border-color: transparent !important;
  --el-input-focus-border-color: transparent !important;
  --el-input-hover-border-color: transparent !important;
}

.register-input.el-input.is-focus {
  border: none !important;
  box-shadow: none !important;
  --el-input-border-color: transparent !important;
  --el-input-focus-border-color: transparent !important;
  --el-input-hover-border-color: transparent !important;
}

.register-input.el-input:hover {
  border: none !important;
  box-shadow: none !important;
  --el-input-border-color: transparent !important;
  --el-input-focus-border-color: transparent !important;
  --el-input-hover-border-color: transparent !important;
}

/* 移除输入框容器的边框，保留输入框的底部边框 */
.register-input.el-input .el-input__wrapper {
  border: none !important;
  box-shadow: none !important;
}

/* 确保输入框容器也没有边框 */
.register-input .el-input__wrapper {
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

/* 密码强度指示器 */
.password-strength-container {
  margin-top: 12px;
}

.password-strength {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.strength-segment {
  flex: 1;
  height: 6px;
  border-radius: 3px;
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
  font-size: 12px;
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
  color: #6B7280;
  font-size: 11px;
  margin-left: 8px;
  flex: 1;
  text-align: right;
}

/* 协议条款 */
.agreement-container {
  margin-bottom: 20px;
}

.agreement-form-item {
  margin-bottom: 0;
}

.agreement-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.custom-checkbox {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  width: 100%;
}

.agreement-text {
  font-size: 14px;
  color: #666;
  line-height: 1.5;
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

/* 注册按钮悬停状态 */
.register-button:hover {
  background: #ff9533;
}

/* 注册按钮激活状态 */
.register-button:active {
  background: #e66a00;
}

/* 注册按钮加载状态 */
.register-button.is-loading {
  background: #94A3B8;
  cursor: not-allowed;
}

/* 登录链接 */
.login-link {
  text-align: center;
  margin-top: 20px;
}

.login-text {
  font-size: 14px;
  color: #666;
}

.login-btn {
  color: #ff7a00;
  font-weight: 600;
  text-decoration: none;
  margin-left: 8px;
  transition: color 0.3s ease;
}

.login-btn:hover {
  color: #ff9533;
  text-decoration: underline;
}

/* 页脚信息 */
.register-footer {
  margin-top: 24px;
  text-align: center;
  color: #999;
  font-size: 12px;
}

.register-footer p {
  margin: 0;
}

/* 表单验证反馈 */
.el-form-item.is-error .register-input {
  border-color: #EF4444;
  box-shadow: 0 0 0 2px rgba(239, 68, 68, 0.1);
}

.el-form-item.is-success .register-input {
  border-color: #10B981;
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.1);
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
  .register-layout {
    flex-direction: column;
  }
  
  .register-brand-section {
    padding: 40px 20px;
    text-align: center;
  }
  
  .register-form-section {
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
  .register-container {
    padding: 0;
  }
  
  .register-layout {
    box-shadow: none;
  }
  
  .register-brand-section {
    padding: 30px 20px;
  }
  
  .register-form-section {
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
  
  .register-input {
    padding: 12px 14px 12px 44px;
    font-size: 15px;
  }
  
  .register-input .el-input__prefix {
    left: 14px;
    font-size: 16px;
  }
  
  .register-button {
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
  .register-brand-section {
    padding: 20px 16px;
  }
  
  .register-form-section {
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