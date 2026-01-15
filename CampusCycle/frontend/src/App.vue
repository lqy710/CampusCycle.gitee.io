<script setup>
import { ref, computed, onMounted, watch, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from './stores/user'
import { useMessageStore } from './stores/message'
import { House, Search, ShoppingBag, User, Message, SwitchButton, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 数据
const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const messageStore = useMessageStore()
let pollTimer = null
const searchKeyword = ref('')
const headerRef = ref(null)

// 处理搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value } })
  }
}

// 处理下拉菜单显示/隐藏
const handleDropdownVisible = (visible) => {
  // 可以在这里添加下拉菜单显示/隐藏的处理逻辑
}

// 监听滚动事件，改变导航栏样式
const handleScroll = () => {
  const header = headerRef.value
  if (header) {
    if (window.scrollY > 50) {
      header.classList.add('scrolled')
    } else {
      header.classList.remove('scrolled')
    }
  }
}

// 获取未读消息数量
const fetchUnreadMessageCount = async () => {
  if (isLoggedIn.value) {
    await messageStore.fetchUnreadCount()
  } else {
    messageStore.unreadMessageCount = 0
  }
}

// 定时轮询获取未读消息数量
const startPolling = () => {
  // 清除现有定时器
  if (pollTimer) {
    clearInterval(pollTimer)
  }
  // 每30秒获取一次未读消息数量
  pollTimer = setInterval(fetchUnreadMessageCount, 30000)
}

// 停止轮询
const stopPolling = () => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

// 判断是否为管理员页面
const isAdminPage = computed(() => {
  return router.currentRoute.value.path.startsWith('/admin')
})

// 方法
const handleLogout = async () => {
  try {
    await userStore.logout()
    ElMessage.success('退出登录成功')
    router.push('/login')
  } catch (error) {
    console.error('退出登录失败:', error)
    ElMessage.error('退出登录失败')
  }
}

// 生命周期
onMounted(async () => {
  // 检查用户是否已登录
  await userStore.initUserInfo()
  // 获取未读消息数量
  fetchUnreadMessageCount()
  // 开始定时轮询
  startPolling()
  // 添加滚动事件监听
  window.addEventListener('scroll', handleScroll)
  // 初始调用一次，设置正确的样式
  handleScroll()
})

onBeforeUnmount(() => {
  // 停止轮询
  stopPolling()
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleScroll)
})

// 监听登录状态变化
watch(isLoggedIn, (newValue) => {
  if (newValue) {
    // 登录后获取未读消息数量
    fetchUnreadMessageCount()
    // 开始定时轮询
    startPolling()
  } else {
    // 登出后重置未读消息数量
    unreadMessageCount.value = 0
    // 停止轮询
    stopPolling()
  }
})

// 监听路由变化，当进入或离开消息页面时更新未读消息数量
watch(
  () => router.currentRoute.value.path,
  (newPath, oldPath) => {
    if (newPath === '/messages' || oldPath === '/messages') {
      // 进入或离开消息页面时重新获取未读消息数量
      fetchUnreadMessageCount()
    }
  }
)
</script>

<template>
  <div class="app-container">
    <!-- 导航栏 -->
    <header :class="['app-header', { 'admin-header': isAdminPage }]" ref="headerRef">
      <div class="header-content">
        <!-- Logo区域 -->
        <div v-if="!isAdminPage" class="logo" @click="$router.push('/')">
          <div class="logo-icon">CC</div>
          <span class="logo-text">CampusCycle</span>
        </div>
        <div v-else class="logo">
          <div class="logo-icon admin-logo">AD</div>
          <span class="logo-text">后台管理者</span>
        </div>
        
        <!-- 搜索框 (普通用户页面) -->
        <div v-if="!isAdminPage" class="search-container">
          <div class="search-wrapper">
            <el-icon class="search-icon"><Search /></el-icon>
            <el-input 
              v-model="searchKeyword" 
              placeholder="搜索闲置物品" 
              class="search-input"
              @keyup.enter="handleSearch"
            />
          </div>
        </div>
        
        <!-- 普通用户显示前台导航项，管理员页面不显示 -->
        <nav v-if="!isAdminPage" class="nav-menu">
          <router-link to="/" class="nav-item" active-class="active">
            <el-icon><House /></el-icon>
            <span>首页</span>
            <div class="active-indicator"></div>
          </router-link>
          <router-link to="/search" class="nav-item" active-class="active">
            <el-icon><Search /></el-icon>
            <span>搜索</span>
            <div class="active-indicator"></div>
          </router-link>
          <router-link to="/publish" class="nav-item publish-btn" active-class="active">
            <el-icon><ShoppingBag /></el-icon>
            <span>发布</span>
            <div class="active-indicator"></div>
          </router-link>
        </nav>
        
        <!-- 用户区域 -->
        <div class="user-menu">
          <!-- 未登录用户显示登录注册按钮 -->
          <div v-if="!isLoggedIn && !isAdminPage" class="auth-buttons">
            <el-button
              type="default"
              class="login-btn"
              @click="$router.push('/login')"
            >
              登录
            </el-button>
            <el-button
              type="primary"
              class="register-btn"
              @click="$router.push('/register')"
            >
              注册
            </el-button>
          </div>
          
          <!-- 已登录用户 -->
          <template v-else>
            <!-- 所有用户（包括管理员）显示完整用户菜单 -->
            <div class="user-area">
              <!-- 管理员不显示消息通知 -->
              <el-tooltip v-if="!isAdminPage" content="消息" placement="bottom" effect="light">
                <div class="notification-icon" @click="$router.push('/messages')">
                  <el-icon><Message /></el-icon>
                  <div v-if="messageStore.unreadMessageCount > 0" class="notification-badge">
                    {{ messageStore.unreadMessageCount }}
                  </div>
                </div>
              </el-tooltip>
              
              <!-- 用户头像下拉菜单 -->
              <el-dropdown trigger="click" @visible-change="handleDropdownVisible">
                <div class="user-avatar-wrapper">
                  <el-avatar :size="44" :class="{ 'user-avatar': true, 'admin-avatar': userInfo?.role === 'admin' }" :src="userInfo?.avatar">
                    {{ !userInfo?.avatar && userInfo?.username ? userInfo.username.charAt(0).toUpperCase() : 'U' }}
                  </el-avatar>
                  <div class="online-indicator"></div>
                </div>
                <template #dropdown>
                  <el-dropdown-menu class="user-dropdown-menu">
                    <div class="dropdown-header">
                      <div class="user-name">{{ userInfo?.username || '用户' }}</div>
                      <div class="user-email">{{ userInfo?.email || '' }}</div>
                    </div>
                    <!-- 管理员不显示个人中心，因为没有对应的页面 -->
                    <el-dropdown-item v-if="!isAdminPage" @click="$router.push('/profile')">
                      <el-icon><User /></el-icon>
                      <span>个人中心</span>
                    </el-dropdown-item>
                    <el-dropdown-item @click="$router.push('/chat')">
                      <el-icon><ChatDotRound /></el-icon>
                      <span>AI客服</span>
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="handleLogout">
                      <el-icon><SwitchButton /></el-icon>
                      <span>退出登录</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主要内容 -->
    <main class="app-main">
      <router-view />
    </main>
    
    <!-- 底部信息 -->
    <!-- 管理员页面不显示底部 -->
    <footer v-if="!isAdminPage" class="app-footer">
      <div class="footer-content">
        <div class="footer-info">
          <h3>CampusCycle 校园闲置物品交易平台</h3>
          <p>让闲置物品在校园内循环起来，环保又经济</p>
        </div>
        <!-- <div class="footer-links">
          <router-link to="/about">关于我们</router-link>
          <router-link to="/contact">联系我们</router-link>
          <router-link to="/terms">服务条款</router-link>
          <router-link to="/privacy">隐私政策</router-link>
        </div> -->
        <div class="footer-copyright">
          <p>© 2023 CampusCycle. All rights reserved.</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
/* 全局动画 */
@keyframes pulse {
  0% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.7); }
  70% { transform: scale(1); box-shadow: 0 0 0 6px rgba(239, 68, 68, 0); }
  100% { transform: scale(0.95); box-shadow: 0 0 0 0 rgba(239, 68, 68, 0); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 应用容器 */
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(rgba(255, 230, 200, 0.85), rgba(255, 230, 200, 0.85)), url('https://images.unsplash.com/photo-1542744173-8e7e53415bb0?ixlib=rb-1.2.1&auto=format&fit=crop&w=2000&q=80') center/cover no-repeat fixed;
  background-color: #ffe6c8;
}

/* 导航栏基础样式 */
.app-header {
  height: 72px;
  background: transparent;
  backdrop-filter: blur(10px);
  border-bottom: 1px solid #f3f4f6;
  box-shadow: none;
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 导航栏滚动样式 */
.app-header.scrolled {
  background: white;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* 管理员导航栏样式 */
.admin-header {
  background: rgba(255, 122, 0, 0.9); /* 深橙色背景，增加不透明度 */
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  color: white;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 管理员导航栏滚动样式 */
.admin-header.scrolled {
  background: rgba(255, 122, 0, 0.95); /* 滚动时背景更深 */
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  color: white;
}

.admin-header.scrolled .logo-text {
  color: white;
  -webkit-text-fill-color: white;
  background: linear-gradient(135deg, white 0%, rgba(255, 255, 255, 0.8) 100%);
  -webkit-background-clip: text;
  background-clip: text;
}

/* 导航栏内容容器 */
.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  gap: 24px;
}

/* Logo区域 */
.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
}

.logo:hover {
  transform: scale(1.05);
}

/* Logo图标 */
.logo-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: 700;
}

.admin-logo {
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
}

/* Logo文字 */
.logo-text {
  font-size: 22px;
  font-weight: 800;
  color: #1f2937;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #1f2937 0%, #ff7a00 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.admin-header .logo-text {
  color: white;
  -webkit-text-fill-color: white;
  background: linear-gradient(135deg, white 0%, rgba(255, 255, 255, 0.9) 100%);
  -webkit-background-clip: text;
  background-clip: text;
  font-weight: 800;
}

/* 搜索框容器 */
.search-container {
  flex-grow: 1;
  max-width: 400px;
  position: relative;
}

.search-wrapper {
  position: relative;
  width: 100%;
}

.search-icon {
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
  font-size: 18px;
  transition: all 0.3s;
}

.search-input {
  width: 100%;
  padding: 12px 20px 12px 48px;
  background: #f9fafb;
  border: 2px solid #f3f4f6;
  border-radius: 12px;
  font-size: 15px;
  color: #1f2937;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.search-input:focus {
  background: white;
  border-color: #ff7a00;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

.search-input:focus + .search-icon {
  color: #ff7a00;
  transform: translateY(-50%) scale(1.1);
}

/* 导航菜单 */
.nav-menu {
  display: flex;
  align-items: center;
  gap: 2px;
  margin: 0 40px;
  flex-grow: 1;
  justify-content: center;
}

/* 导航项 */
.nav-item {
  position: relative;
  padding: 12px 20px;
  color: #6b7280;
  font-size: 15px;
  font-weight: 500;
  text-decoration: none;
  border-radius: 10px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  gap: 8px;
  animation: slideIn 0.3s ease-out forwards;
}

.nav-item:nth-child(1) { animation-delay: 0.1s; }
.nav-item:nth-child(2) { animation-delay: 0.2s; }
.nav-item:nth-child(3) { animation-delay: 0.3s; }

/* 导航项图标 */
.nav-item .el-icon {
  font-size: 18px;
  transition: transform 0.3s;
}

/* 导航项悬停效果 */
.nav-item:hover {
  color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
  transform: translateY(-2px);
}

.nav-item:hover .el-icon {
  transform: scale(1.1);
}

/* 导航项激活状态 */
.nav-item.active {
  color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
  font-weight: 600;
}

/* 活动指示器 */
.active-indicator {
  position: absolute;
  bottom: -4px;
  left: 20%;
  width: 60%;
  height: 3px;
  background: linear-gradient(90deg, #ff7a00 0%, #ff9533 100%);
  border-radius: 3px;
  transform: scaleX(0);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.nav-item.active .active-indicator {
  transform: scaleX(1);
}

/* 发布按钮样式 */
.nav-item.publish-btn {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  padding: 10px 24px;
  border-radius: 10px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.nav-item.publish-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.4);
  background: linear-gradient(135deg, #ff6a00 0%, #ff8533 100%);
  color: white;
}

.nav-item.publish-btn:active {
  transform: translateY(0);
  box-shadow: 0 2px 8px rgba(255, 122, 0, 0.3);
}

/* 用户菜单 */
.user-menu {
  display: flex;
  align-items: center;
  gap: 20px;
}

/* 认证按钮组 */
.auth-buttons {
  display: flex;
  gap: 12px;
}

/* 登录按钮 */
.login-btn {
  padding: 10px 24px;
  background: transparent;
  border: 2px solid #ff7a00;
  color: #ff7a00;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.login-btn:hover {
  background: #ff7a00;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

/* 注册按钮 */
.register-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.4);
}

/* 用户区域 */
.user-area {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 消息通知图标 */
.notification-icon {
  position: relative;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 18px;
}

.notification-icon:hover {
  background: #f3f4f6;
  color: #ff7a00;
  transform: translateY(-2px);
}

/* 消息通知数字角标 */
.notification-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  background: #ef4444;
  color: white;
  font-size: 10px;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  border: 2px solid white;
  animation: pulse 2s infinite;
}

/* 用户头像容器 */
.user-avatar-wrapper {
  position: relative;
  cursor: pointer;
  display: inline-block;
}

/* 用户头像 */
.user-avatar {
  border: 3px solid transparent;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.user-avatar.admin-avatar {
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
  color: white;
}

.user-avatar:hover {
  border-color: #ff7a00;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

/* 在线状态指示器 */
.online-indicator {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 12px;
  height: 12px;
  background: #10b981;
  border-radius: 50%;
  border: 2px solid white;
}

/* 用户下拉菜单 */
:deep(.el-dropdown-menu) {
  width: 240px;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid #f3f4f6;
  overflow: hidden;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

:deep(.el-dropdown-menu--visible) {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

/* 下拉菜单头部 */
.dropdown-header {
  padding: 20px;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-bottom: 1px solid #e5e7eb;
}

.user-name {
  font-size: 16px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 4px;
}

.user-email {
  font-size: 13px;
  color: #6b7280;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 菜单项 */
:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  color: #6b7280;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.3s;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  color: #6b7280;
  font-size: 14px;
  text-decoration: none;
  transition: all 0.3s;
}

:deep(.el-dropdown-menu__item) .el-icon {
  width: 20px;
  text-align: center;
  color: #9ca3af;
  font-size: 16px;
  transition: color 0.3s;
}

:deep(.el-dropdown-menu__item:hover) {
  background: #f9fafb;
  color: #ff7a00;
  padding-left: 24px;
}

:deep(.el-dropdown-menu__item:hover .el-icon) {
  color: #ff7a00;
}

/* 管理员退出按钮 */
.admin-logout-btn {
  background: rgba(255, 255, 255, 0.1);
  color: white;
  border: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.admin-logout-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

/* 主要内容样式 */
.app-main {
  flex: 1;
  padding: 100px 0 20px;
  background-color: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
}

/* 底部样式 */
.app-footer {
  background-color: #303133;
  color: #909399;
  padding: 30px 0;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  text-align: center;
}

.footer-info {
  margin-bottom: 20px;
}

.footer-info h3 {
  color: #fff;
  margin: 0 0 10px 0;
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-bottom: 20px;
}

.footer-links a {
  color: #909399;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: #409EFF;
}

.footer-copyright {
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  /* 平板端优化 */
  .search-container {
    max-width: 300px;
  }
  
  .nav-menu {
    gap: 16px;
    margin: 0 20px;
  }
  
  .nav-item {
    padding: 10px 16px;
  }
  
  .user-menu {
    gap: 12px;
  }
}

@media (max-width: 768px) {
  /* 移动端优化 */
  .app-header {
    height: 64px;
    padding: 0 16px;
  }
  
  .header-content {
    padding: 0 16px;
    gap: 16px;
  }
  
  .logo-text {
    font-size: 18px;
  }
  
  .logo-icon {
    width: 36px;
    height: 36px;
    font-size: 16px;
  }
  
  .search-container {
    display: none;
  }
  
  .nav-menu {
    display: none;
  }
  
  .user-avatar {
    width: 36px;
    height: 36px;
    font-size: 16px;
  }
  
  .notification-icon {
    width: 36px;
    height: 36px;
    font-size: 16px;
  }
  
  .login-btn, .register-btn {
    padding: 8px 16px;
    font-size: 14px;
  }
}
</style>
