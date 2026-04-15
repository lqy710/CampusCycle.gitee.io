<script setup>
import { ref, computed, onMounted, watch, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from './stores/user'
import { useMessageStore } from './stores/message'
import { useNotificationStore } from './stores/notification'
import useProductStore from './stores/product'
import { House, Search, ShoppingBag, User, Message, Bell, SwitchButton, ChatDotRound, Menu, Close, Calendar, ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage, ElAutocomplete } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const productStore = useProductStore()

// 数据
const isLoggedIn = computed(() => userStore.isLoggedIn)
const userInfo = computed(() => userStore.userInfo)
const messageStore = useMessageStore()
const notificationStore = useNotificationStore()
let pollTimer = null
const headerRef = ref(null)
const showMobileMenu = ref(false)
const isDropdownOpen = ref(false)
const isScrolled = ref(false)

// 处理下拉菜单显示/隐藏
const handleDropdownVisible = (visible) => {
  isDropdownOpen.value = visible
}

// 监听滚动事件，改变导航栏样式
const handleScroll = () => {
  isScrolled.value = window.scrollY > 50
}

// 获取未读消息和通知数量
const fetchUnreadCounts = async () => {
  if (isLoggedIn.value) {
    await Promise.all([
      messageStore.fetchUnreadCount(),
      notificationStore.fetchUnreadCount()
    ])
  } else {
    messageStore.unreadMessageCount = 0
    notificationStore.unreadNotificationCount = 0
  }
}

// 定时轮询获取未读消息和通知数量
const startPolling = () => {
  // 清除现有定时器
  if (pollTimer) {
    clearInterval(pollTimer)
  }
  // 每30秒获取一次未读消息和通知数量
  pollTimer = setInterval(fetchUnreadCounts, 30000)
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
  return router.currentRoute.value.path.startsWith('/admin') || router.currentRoute.value.path === '/statistics'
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
  // 获取未读消息和通知数量
  fetchUnreadCounts()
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
    // 登录后获取未读消息和通知数量
    fetchUnreadCounts()
    // 开始定时轮询
    startPolling()
  } else {
    // 登出后重置未读消息和通知数量
    messageStore.unreadMessageCount = 0
    notificationStore.unreadNotificationCount = 0
    // 停止轮询
    stopPolling()
  }
})

// 监听路由变化，当进入或离开消息页面或通知页面时更新未读数量
watch(
  () => router.currentRoute.value.path,
  (newPath, oldPath) => {
    if (newPath === '/messages' || oldPath === '/messages' || 
        newPath === '/notifications' || oldPath === '/notifications') {
      // 进入或离开消息页面或通知页面时重新获取未读数量
      fetchUnreadCounts()
    }
  }
)
</script>

<template>
  <div class="app-container">
    <!-- 导航栏 - 管理员页面不显示 -->
    <header v-if="!isAdminPage" :class="['app-header', { 'scrolled': isScrolled }]" ref="headerRef">
      <div class="header-content">
        <!-- Logo区域 -->
        <div class="logo" @click="$router.push('/')" role="banner" tabindex="0" @keypress.enter="$router.push('/')" @keypress.space="$router.push('/')">
          <div class="logo-icon" aria-hidden="true">CC</div>
          <span class="logo-text">CampusCycle</span>
        </div>
        
        <!-- 移动端汉堡菜单按钮 -->
        <button class="mobile-menu-btn" @click="showMobileMenu = !showMobileMenu" :aria-expanded="showMobileMenu" :aria-label="showMobileMenu ? '关闭菜单' : '打开菜单'" @keydown.esc="showMobileMenu = false">
          <el-icon v-if="!showMobileMenu" aria-hidden="true"><Menu /></el-icon>
          <el-icon v-else aria-hidden="true"><Close /></el-icon>
        </button>
        
        <!-- 普通用户显示前台导航项 -->
        <nav class="nav-menu" aria-label="主要导航">
          <router-link to="/" class="nav-item" active-class="active" aria-current="page" tabindex="0">
            <el-icon aria-hidden="true"><House /></el-icon>
            <span>首页</span>
            <div class="active-indicator"></div>
          </router-link>
          <router-link to="/search" class="nav-item" active-class="active" tabindex="0">
            <el-icon aria-hidden="true"><Search /></el-icon>
            <span>搜索</span>
            <div class="active-indicator"></div>
          </router-link>
          <router-link to="/activities" class="nav-item" active-class="active" tabindex="0">
            <el-icon aria-hidden="true"><Calendar /></el-icon>
            <span>校园活动</span>
            <div class="active-indicator"></div>
          </router-link>
        </nav>
        
        <!-- 用户区域 -->
        <div class="user-menu">
          <!-- 未登录用户显示登录注册按钮 -->
          <div v-if="!isLoggedIn" class="auth-buttons">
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
            <!-- 所有用户显示完整用户菜单 -->
            <div class="user-area">
              <!-- 购物车 -->
              <el-tooltip content="购物车" placement="bottom" effect="light">
                <div class="cart-icon" @click="$router.push('/cart')" role="button" tabindex="0" aria-label="购物车" @keypress.enter="$router.push('/cart')" @keypress.space="$router.push('/cart')">
                  <el-icon aria-hidden="true"><ShoppingCart /></el-icon>
                </div>
              </el-tooltip>
              
              <!-- 消息通知 -->
              <el-tooltip content="消息" placement="bottom" effect="light">
                <div class="notification-icon" @click="$router.push('/messages')" role="button" tabindex="0" aria-label="消息通知" :aria-describedby="messageStore.unreadMessageCount > 0 ? 'notification-count' : undefined" @keypress.enter="$router.push('/messages')" @keypress.space="$router.push('/messages')">
                  <el-icon aria-hidden="true"><Message /></el-icon>
                  <div v-if="messageStore.unreadMessageCount > 0" class="notification-badge" id="notification-count" aria-live="polite">
                    {{ messageStore.unreadMessageCount }}
                  </div>
                </div>
              </el-tooltip>
              
              <!-- 通知中心 -->
              <el-tooltip content="通知" placement="bottom" effect="light">
                <div class="notification-icon" @click="$router.push('/notifications')" role="button" tabindex="0" aria-label="通知中心" :aria-describedby="notificationStore.unreadNotificationCount > 0 ? 'notification-count' : undefined" @keypress.enter="$router.push('/notifications')" @keypress.space="$router.push('/notifications')">
                  <el-icon aria-hidden="true"><Bell /></el-icon>
                  <div v-if="notificationStore.unreadNotificationCount > 0" class="notification-badge" id="notification-count" aria-live="polite">
                    {{ notificationStore.unreadNotificationCount }}
                  </div>
                </div>
              </el-tooltip>
              
              <!-- 用户头像下拉菜单 -->
              <el-dropdown trigger="click" @visible-change="handleDropdownVisible">
                <div class="user-avatar-wrapper" role="button" tabindex="0" aria-haspopup="menu" :aria-expanded="isDropdownOpen" aria-label="用户菜单" @keypress.enter="$event.target.click()" @keypress.space="$event.target.click()" @keydown.esc="handleDropdownVisible(false)">
                  <el-avatar :size="44" :class="{ 'user-avatar': true, 'admin-avatar': userInfo?.role === 'admin' }" :src="userInfo?.avatar" aria-label="用户头像">
                    {{ !userInfo?.avatar && userInfo?.username ? userInfo.username.charAt(0).toUpperCase() : 'U' }}
                  </el-avatar>
                  <div class="online-indicator" aria-hidden="true"></div>
                </div>
                <template #dropdown>
                  <el-dropdown-menu class="user-dropdown-menu" role="menu" aria-label="用户操作菜单">
                    <div class="dropdown-header" role="presentation">
                      <div class="user-name">{{ userInfo?.username || '用户' }}</div>
                      <div class="user-email">{{ userInfo?.email || '' }}</div>
                    </div>
                    <!-- 个人中心 -->
                    <el-dropdown-item @click="$router.push('/profile')" role="menuitem">
                      <el-icon aria-hidden="true"><User /></el-icon>
                      <span>个人中心</span>
                    </el-dropdown-item>
                    <el-dropdown-item @click="$router.push('/chat')" role="menuitem">
                      <el-icon aria-hidden="true"><ChatDotRound /></el-icon>
                      <span>AI客服</span>
                    </el-dropdown-item>
                    <el-dropdown-item divided @click="handleLogout" role="menuitem">
                      <el-icon aria-hidden="true"><SwitchButton /></el-icon>
                      <span>退出登录</span>
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
          
          <!-- 发布按钮 - 始终显示在用户区域旁边 -->
          <router-link to="/publish" class="nav-item publish-btn" active-class="active" tabindex="0">
            <el-icon aria-hidden="true"><ShoppingBag /></el-icon>
            <span>发布</span>
          </router-link>
        </div>
      </div>
    </header>
    
    <!-- 移动端菜单 -->
    <div v-if="!isAdminPage && showMobileMenu" class="mobile-menu-overlay" @click="showMobileMenu = false">
      <div class="mobile-menu-content" @click.stop>
        <!-- 移动端搜索框 -->
        <div class="mobile-search-container">
          <div class="search-wrapper">
            <el-icon class="search-icon"><Search /></el-icon>
            <el-autocomplete
              v-model="searchKeyword"
              :fetch-suggestions="(queryString, cb) => {
                getSearchSuggestions(queryString).then(suggestions => {
                  cb(suggestions.map(s => ({ value: s, label: s })))
                })
              }"
              placeholder="搜索闲置物品"
              class="search-input"
              @keyup.enter="handleSearch"
              @select="(item) => {
                searchKeyword.value = item.value
                handleSearch()
                showMobileMenu = false
              }"
            />
          </div>
        </div>
        
        <!-- 移动端导航菜单 -->
        <div class="mobile-nav-menu">
          <router-link to="/" class="mobile-nav-item" active-class="active" @click="showMobileMenu = false">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </router-link>
          <router-link to="/search" class="mobile-nav-item" active-class="active" @click="showMobileMenu = false">
            <el-icon><Search /></el-icon>
            <span>搜索</span>
          </router-link>
          <router-link to="/activities" class="mobile-nav-item" active-class="active" @click="showMobileMenu = false">
            <el-icon><Calendar /></el-icon>
            <span>校园活动</span>
          </router-link>
          <router-link to="/publish" class="mobile-nav-item publish-btn" active-class="active" @click="showMobileMenu = false">
            <el-icon><ShoppingBag /></el-icon>
            <span>发布</span>
          </router-link>
        </div>
        
        <!-- 移动端登录/注册按钮 -->
        <div v-if="!isLoggedIn" class="mobile-auth-buttons">
          <el-button
            type="default"
            class="login-btn"
            @click="$router.push('/login'); showMobileMenu = false"
          >
            登录
          </el-button>
          <el-button
            type="primary"
            class="register-btn"
            @click="$router.push('/register'); showMobileMenu = false"
          >
            注册
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 移动端浮动搜索按钮 -->
    <div v-if="!isAdminPage" class="floating-search-btn">
      <button @click="$router.push('/search')">
        <el-icon><Search /></el-icon>
      </button>
    </div>
    
    <!-- 主要内容 -->
    <main :class="['app-main', { 'admin-page': isAdminPage }]">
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
  background: var(--color-background-gradient);
  background-color: var(--color-background);
}

/* 导航栏基础样式 */
.app-header {
  height: 72px;
  background: var(--color-background);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--color-dark-700);
  box-shadow: var(--shadow-sm);
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  z-index: 1000;
  transition: all var(--transition-normal);
}

/* 导航栏滚动样式 */
.app-header.scrolled {
  background: var(--color-background);
  box-shadow: var(--shadow-lg);
  border-bottom-color: var(--color-primary-transparent);
}

/* 管理员导航栏样式 */
.admin-header {
  background: var(--color-primary-gradient);
  backdrop-filter: blur(12px);
  box-shadow: var(--shadow-md);
  color: var(--color-text-inverse);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  transition: all var(--transition-normal);
}

/* 管理员导航栏滚动样式 */
.admin-header.scrolled {
  background: var(--color-primary-gradient);
  box-shadow: var(--shadow-xl);
  color: var(--color-text-inverse);
}

.admin-header.scrolled .logo-text {
  color: var(--color-text-inverse);
  -webkit-text-fill-color: var(--color-text-inverse);
  background: linear-gradient(135deg, white 0%, rgba(255, 255, 255, 0.8) 100%);
  -webkit-background-clip: text;
  background-clip: text;
}

/* 导航栏内容容器 */
.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 var(--spacing-lg);
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  gap: var(--spacing-lg);
}

/* Logo区域 */
.logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  text-decoration: none;
  transition: transform var(--transition-normal);
  cursor: pointer;
}

.logo:hover {
  transform: scale(1.05);
}

/* Logo图标 */
.logo-icon {
  width: 40px;
  height: 40px;
  background: var(--color-primary-gradient);
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-inverse);
  font-size: 20px;
  font-weight: 700;
  box-shadow: var(--shadow-sm);
}

.admin-logo {
  background: linear-gradient(135deg, var(--color-primary-light) 0%, var(--color-primary-dark) 100%);
}

/* Logo文字 */
.logo-text {
  font-size: 22px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, var(--color-text-primary) 0%, var(--color-primary) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.admin-header .logo-text {
  color: var(--color-text-inverse);
  -webkit-text-fill-color: var(--color-text-inverse);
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
  animation: slideIn 0.3s ease-out forwards 0.1s;
  opacity: 0;
  transform: translateY(-10px);
}

.search-wrapper {
  position: relative;
  width: 100%;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: var(--spacing-md);
  top: 50%;
  transform: translateY(-50%);
  color: var(--color-dark-500);
  font-size: 18px;
  transition: all var(--transition-normal);
  z-index: 1;
}

.search-input {
  width: 100%;
  padding: var(--spacing-md) var(--spacing-lg) var(--spacing-md) 48px;
  background: var(--color-dark-800);
  border: 2px solid var(--color-dark-700);
  border-radius: var(--border-radius-xl);
  font-size: 15px;
  color: var(--color-text-primary);
  transition: all var(--transition-normal);
  font-weight: 500;
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.1);
}

.search-input::placeholder {
  color: var(--color-dark-500);
  font-weight: 400;
  opacity: 0.8;
}

.search-input:focus {
  background: var(--color-background);
  border-color: var(--color-primary);
  box-shadow: 0 0 0 4px var(--color-primary-transparent), inset 0 1px 2px rgba(0, 0, 0, 0.1);
  outline: none;
}

.search-input:focus + .search-icon {
  color: var(--color-primary);
  transform: translateY(-50%) scale(1.1);
}

/* 导航菜单 */
.nav-menu {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  margin: 0 var(--spacing-xl);
  flex-grow: 1;
  justify-content: center;
}

/* 导航项 */
.nav-item {
  position: relative;
  padding: var(--spacing-sm) var(--spacing-lg);
  color: var(--color-text-secondary);
  font-size: 15px;
  font-weight: 500;
  text-decoration: none;
  border-radius: var(--border-radius-md);
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  animation: slideIn 0.3s ease-out forwards;
  white-space: nowrap;
}

.nav-item:nth-child(1) { animation-delay: 0.1s; }
.nav-item:nth-child(2) { animation-delay: 0.2s; }
.nav-item:nth-child(3) { animation-delay: 0.3s; }

/* 导航项图标 */
.nav-item .el-icon {
  font-size: 18px;
  transition: transform var(--transition-normal);
}

/* 导航项悬停效果 */
.nav-item:hover {
  color: var(--color-primary);
  background: var(--color-primary-transparent);
  transform: translateY(-2px);
}

.nav-item:hover .el-icon {
  transform: scale(1.1);
}

/* 导航项激活状态 */
.nav-item.active {
  color: var(--color-primary);
  background: var(--color-primary-transparent);
  font-weight: 600;
}

/* 活动指示器 */
.active-indicator {
  position: absolute;
  bottom: -4px;
  left: 20%;
  width: 60%;
  height: 3px;
  background: var(--color-primary-gradient);
  border-radius: 3px;
  transform: scaleX(0);
  transition: transform var(--transition-normal);
}

.nav-item.active .active-indicator {
  transform: scaleX(1);
}

/* 发布按钮样式 */
.nav-item.publish-btn {
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
  padding: var(--spacing-sm) var(--spacing-xl);
  border-radius: var(--border-radius-xl);
  font-weight: 700;
  font-size: 15px;
  box-shadow: var(--shadow-lg);
  transition: all var(--transition-normal);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  border: none;
  position: relative;
  overflow: hidden;
}

.nav-item.publish-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2) 0%, transparent 100%);
  transform: translateX(-100%);
  transition: transform var(--transition-normal);
}

.nav-item.publish-btn:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-xl);
  background: linear-gradient(135deg, var(--color-primary-dark) 0%, var(--color-primary-light) 100%);
  color: var(--color-text-inverse);
}

.nav-item.publish-btn:hover::before {
  transform: translateX(0);
}

.nav-item.publish-btn:active {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.nav-item.publish-btn .el-icon {
  font-size: 18px;
  transition: transform var(--transition-normal);
}

.nav-item.publish-btn:hover .el-icon {
  transform: scale(1.2) rotate(5deg);
}

/* 用户菜单 */
.user-menu {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  animation: slideIn 0.3s ease-out forwards 0.4s;
  opacity: 0;
  transform: translateY(-10px);
}

/* 认证按钮组 */
.auth-buttons {
  display: flex;
  gap: var(--spacing-sm);
}

/* 登录按钮 */
.login-btn {
  padding: var(--spacing-sm) var(--spacing-xl);
  background: transparent;
  border: 2px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--border-radius-lg);
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.login-btn:hover {
  background: var(--color-primary);
  color: var(--color-text-inverse);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

/* 注册按钮 */
.register-btn {
  padding: var(--spacing-sm) var(--spacing-xl);
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
  border: none;
  border-radius: var(--border-radius-lg);
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-normal);
  box-shadow: var(--shadow-md);
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

/* 用户区域 */
.user-area {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

/* 消息通知图标 */
.notification-icon {
  position: relative;
  width: 40px;
  height: 40px;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-dark-800);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-normal);
  font-size: 18px;
  border: 2px solid transparent;
}

/* 购物车图标 */
.cart-icon {
  position: relative;
  width: 40px;
  height: 40px;
  border-radius: var(--border-radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-dark-800);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-normal);
  font-size: 18px;
  border: 2px solid transparent;
}

.cart-icon:hover {
  background: var(--color-dark-700);
  color: var(--color-primary);
  transform: translateY(-2px);
  border-color: var(--color-primary-transparent);
}

.notification-icon:hover {
  background: var(--color-dark-700);
  color: var(--color-primary);
  transform: translateY(-2px);
  border-color: var(--color-primary-transparent);
}

/* 消息通知数字角标 */
.notification-badge {
  position: absolute;
  top: 2px;
  right: 2px;
  background: var(--color-error);
  color: var(--color-text-inverse);
  font-size: 10px;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
  border: 2px solid var(--color-background);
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
  transition: all var(--transition-normal);
  border-radius: var(--border-radius-xl);
}

.user-avatar.admin-avatar {
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
}

.user-avatar:hover {
  border-color: var(--color-primary);
  transform: scale(1.1);
  box-shadow: var(--shadow-md);
}

/* 在线状态指示器 */
.online-indicator {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 12px;
  height: 12px;
  background: var(--color-success);
  border-radius: 50%;
  border: 2px solid var(--color-background);
  box-shadow: 0 0 0 2px var(--color-success-transparent);
}

/* 管理员页面在线指示器 */
.admin-header .online-indicator {
  border-color: rgba(255, 122, 0, 0.95);
}

/* 用户下拉菜单 */
:deep(.el-dropdown-menu) {
  width: 240px;
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-xl);
  border: 1px solid var(--color-dark-700);
  overflow: hidden;
  opacity: 0;
  visibility: hidden;
  transform: translateY(-10px);
  transition: all var(--transition-normal);
}

:deep(.el-dropdown-menu--visible) {
  opacity: 1;
  visibility: visible;
  transform: translateY(0);
}

/* 下拉菜单头部 */
.dropdown-header {
  padding: var(--spacing-lg);
  background: linear-gradient(135deg, var(--color-dark-800) 0%, var(--color-dark-700) 100%);
  border-bottom: 1px solid var(--color-dark-600);
}

.user-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: var(--spacing-xs);
}

.user-email {
  font-size: 13px;
  color: var(--color-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 菜单项 */
:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md) var(--spacing-lg);
  color: var(--color-text-secondary);
  font-size: 14px;
  text-decoration: none;
  transition: all var(--transition-normal);
}

:deep(.el-dropdown-menu__item) .el-icon {
  width: 20px;
  text-align: center;
  color: var(--color-dark-500);
  font-size: 16px;
  transition: color var(--transition-normal);
}

:deep(.el-dropdown-menu__item:hover) {
  background: var(--color-dark-800);
  color: var(--color-primary);
  padding-left: 24px;
}

:deep(.el-dropdown-menu__item:hover .el-icon) {
  color: var(--color-primary);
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

/* 管理员页面样式 */
.app-main.admin-page {
  padding: 20px 0 20px;
  background-color: var(--color-background-alt);
  backdrop-filter: none;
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

/* 移动端汉堡菜单按钮 */
.mobile-menu-btn {
  display: none;
  width: 40px;
  height: 40px;
  border-radius: var(--border-radius-lg);
  background: var(--color-dark-800);
  border: none;
  color: var(--color-text-secondary);
  cursor: pointer;
  align-items: center;
  justify-content: center;
  transition: all var(--transition-normal);
  z-index: 1001;
}

.mobile-menu-btn:hover {
  background: var(--color-dark-700);
  color: var(--color-primary);
  transform: scale(1.1);
}

/* 移动端菜单覆盖层 */
.mobile-menu-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  z-index: 999;
  animation: fadeIn 0.3s ease-out;
}

/* 移动端菜单内容 */
.mobile-menu-content {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  max-width: 360px;
  height: 100%;
  background: var(--color-background);
  box-shadow: var(--shadow-xl);
  padding: 80px 20px 20px;
  animation: slideInLeft 0.3s ease-out;
  overflow-y: auto;
}

/* 移动端搜索框 */
.mobile-search-container {
  margin-bottom: 30px;
}

/* 移动端导航菜单 */
.mobile-nav-menu {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 30px;
}

/* 移动端导航项 */
.mobile-nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: var(--border-radius-lg);
  background: var(--color-dark-800);
  color: var(--color-text-secondary);
  text-decoration: none;
  transition: all var(--transition-normal);
}

.mobile-nav-item:hover {
  background: var(--color-primary-transparent);
  color: var(--color-primary);
  transform: translateX(8px);
}

.mobile-nav-item.active {
  background: var(--color-primary-transparent);
  color: var(--color-primary);
}

.mobile-nav-item .el-icon {
  font-size: 20px;
}

/* 移动端发布按钮 */
.mobile-nav-item.publish-btn {
  background: var(--color-primary-gradient);
  color: var(--color-text-inverse);
}

.mobile-nav-item.publish-btn:hover {
  background: linear-gradient(135deg, var(--color-primary-dark) 0%, var(--color-primary-light) 100%);
  transform: translateX(8px);
}

/* 移动端登录/注册按钮 */
.mobile-auth-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.mobile-auth-buttons .login-btn,
.mobile-auth-buttons .register-btn {
  width: 100%;
  padding: 12px;
  font-size: 16px;
}

/* 移动端浮动搜索按钮 */
.floating-search-btn {
  display: none;
  position: fixed;
  bottom: 20px;
  right: 20px;
  z-index: 999;
}

.floating-search-btn button {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: var(--color-primary-gradient);
  border: none;
  color: var(--color-text-inverse);
  font-size: 24px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-xl);
  transition: all var(--transition-normal);
  animation: bounce 2s infinite;
}

.floating-search-btn button:hover {
  transform: scale(1.1) translateY(-4px);
  box-shadow: var(--shadow-2xl);
  animation: none;
}

/* 动画定义 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-100%);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% { transform: translateY(0); }
  40% { transform: translateY(-10px); }
  60% { transform: translateY(-5px); }
}

/* 移动端样式显示 */
@media (max-width: 768px) {
  .mobile-menu-btn {
    display: flex;
  }
  
  .floating-search-btn {
    display: block;
  }
}
</style>
