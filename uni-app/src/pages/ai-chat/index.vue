<template>
  <view class="chat-container">
    <!-- 自定义导航栏 -->
    <view class="nav-bar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="nav-content">
        <view class="nav-left" @click="goBack">
          <text class="nav-back">‹</text>
        </view>
        <view class="nav-center">
          <view class="nav-avatar">小智</view>
          <view class="nav-info">
            <text class="nav-title">AI智能客服</text>
            <view class="nav-status">
              <view class="status-dot"></view>
              <text class="status-text">在线</text>
            </view>
          </view>
        </view>
        <view class="nav-right"></view>
      </view>
    </view>

    <!-- 快捷问题区域 -->
    <view v-if="messages.length === 0" class="quick-questions">
      <view class="quick-title">
        <text class="quick-title-text">常见问题</text>
        <text class="quick-title-desc">点击问题快速获取答案</text>
      </view>
      <view class="quick-list">
        <view
          v-for="(question, index) in quickQuestions"
          :key="index"
          class="quick-item"
          @click="selectQuickQuestion(question)"
        >
          <text class="quick-item-text">{{ question }}</text>
        </view>
      </view>
    </view>

    <!-- 聊天消息区域 -->
    <scroll-view
      ref="chatMessagesRef"
      class="chat-messages"
      scroll-y
      :scroll-top="scrollTop"
      :scroll-with-animation="true"
      @scroll="handleScroll"
    >
      <!-- 加载更多状态 -->
      <view v-if="loadingMore" class="loading-more">
        <view class="loading-spinner"></view>
        <text class="loading-text">加载更多消息...</text>
      </view>

      <!-- 欢迎消息 -->
      <view v-if="messages.length === 0" class="welcome">
        <view class="welcome-avatar">小智</view>
        <text class="welcome-title">您好！我是小智</text>
        <text class="welcome-desc">校园二手交易平台的智能客服助手</text>
        <text class="welcome-desc">我可以帮您解答关于商品买卖、平台使用、交易安全等问题</text>
      </view>

      <!-- 消息列表 -->
      <view
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message', msg.role]"
      >
        <view class="message-content">
          <view :class="['msg-avatar', msg.role === 'user' ? 'user-avatar' : 'ai-avatar']">
            {{ msg.role === 'user' ? '我' : '智' }}
          </view>
          <view class="msg-bubble">
            <text class="msg-text">{{ msg.content }}</text>

            <!-- 商品卡片 -->
            <view v-if="msg.products && msg.products.length > 0" class="product-cards">
              <view
                v-for="(product, pIdx) in msg.products"
                :key="pIdx"
                class="product-card"
                @click="viewProduct(product.id)"
              >
                <image
                  class="product-img"
                  :src="getProductImage(product)"
                  mode="aspectFill"
                />
                <view class="product-info">
                  <text class="product-name">{{ product.name }}</text>
                  <text class="product-price">¥{{ product.price }}</text>
                  <text class="product-desc">{{ getProductDesc(product) }}</text>
                  <view class="product-meta">
                    <text class="product-seller">{{ product.user?.username || '未知卖家' }}</text>
                    <text class="product-time">{{ formatTime(product.createdAt) }}</text>
                  </view>
                </view>
              </view>
              <view class="view-more" @click="goToSearch">
                <text class="view-more-text">查看更多商品 ›</text>
              </view>
            </view>
          </view>
        </view>
      </view>

      <!-- 加载中状态 -->
      <view v-if="loading" class="message assistant">
        <view class="message-content">
          <view class="msg-avatar ai-avatar">智</view>
          <view class="msg-bubble">
            <view class="typing-indicator">
              <view class="typing-dot"></view>
              <view class="typing-dot"></view>
              <view class="typing-dot"></view>
            </view>
          </view>
        </view>
      </view>

      <!-- 底部占位 -->
      <view style="height: 20rpx;"></view>
    </scroll-view>

    <!-- 输入区域 -->
    <view class="chat-input" :style="{ paddingBottom: safeAreaBottom + 'px' }">
      <view class="input-wrapper">
        <input
          class="msg-input"
          v-model="inputMessage"
          placeholder="请输入您的问题..."
          :disabled="loading"
          confirm-type="send"
          @confirm="sendMessage"
        />
        <view
          :class="['send-btn', (!inputMessage.trim() || loading) ? 'send-btn-disabled' : '']"
          @click="sendMessage"
        >
          <text class="send-text">发送</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { getChatHistory, sendMessage as apiSendMessage, saveChatHistory, searchProducts } from '../../api/chat'

const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const scrollTop = ref(0)
const statusBarHeight = ref(0)
const safeAreaBottom = ref(0)
const chatMessagesRef = ref(null)

// 分页相关
const currentPage = ref(1)
const pageSize = ref(20)
const hasMoreMessages = ref(true)
const loadingMore = ref(false)

const quickQuestions = ref([
  '如何发布商品？',
  '如何购买商品？',
  '交易安全注意事项',
  '如何联系卖家？',
  '平台支持哪些支付方式？'
])

onMounted(() => {
  const sysInfo = uni.getSystemInfoSync()
  statusBarHeight.value = sysInfo.statusBarHeight || 20
  safeAreaBottom.value = sysInfo.safeAreaInsets?.bottom || 0
  loadChatHistory()
})

const loadChatHistory = async (isLoadMore = false) => {
  if (loadingMore.value || (!isLoadMore && loading.value)) {
    return
  }
  
  if (isLoadMore) {
    loadingMore.value = true
  } else {
    loading.value = true
  }
  
  try {
    // 由于后端只返回最新的聊天记录，我们需要调整前端逻辑
    // 直接获取所有历史消息，然后在前端进行分页
    const response = await getChatHistory({ page: 1, size: 1000 })
    
    if (response && response.length > 0) {
      // 后端返回的消息已经是按时间正序排列（旧消息在前，新消息在后）
      const allMessages = response.map(msg => ({
        role: msg.role,
        content: msg.content,
        products: msg.products || []
      }))
      
      if (isLoadMore) {
        // 加载更多，添加到现有消息前面
        const currentCount = messages.value.length
        const startIndex = Math.max(0, allMessages.length - currentCount - pageSize.value)
        const endIndex = allMessages.length - currentCount
        const newMessages = allMessages.slice(startIndex, endIndex)
        
        if (newMessages.length > 0) {
          messages.value = [...newMessages, ...messages.value]
        } else {
          hasMoreMessages.value = false
        }
      } else {
        // 初始加载，只显示最新的pageSize条消息
        const startIndex = Math.max(0, allMessages.length - pageSize.value)
        messages.value = allMessages.slice(startIndex)
        currentPage.value = 1
        
        // 检查是否还有更多消息
        hasMoreMessages.value = startIndex > 0
      }
    } else {
      if (isLoadMore) {
        hasMoreMessages.value = false
      } else {
        // 没有聊天记录，显示欢迎消息
        messages.value.push({
          role: 'assistant',
          content: '您好！我是小智，校园二手交易平台的智能客服助手。我可以帮您解答关于商品买卖、平台使用、交易安全等问题。请问有什么可以帮助您的？'
        })
      }
    }
    
    if (!isLoadMore) {
      scrollToBottom()
    }
  } catch (error) {
    console.error('获取聊天历史失败:', error)
    if (!isLoadMore) {
      messages.value.push({
        role: 'assistant',
        content: '您好！我是小智，校园二手交易平台的智能客服助手。我可以帮您解答关于商品买卖、平台使用、交易安全等问题。请问有什么可以帮助您的？'
      })
    }
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 滚动事件处理
const handleScroll = (e) => {
  const { scrollTop } = e.detail
  // 当滚动到顶部时加载更多
  if (scrollTop < 50 && hasMoreMessages.value && !loadingMore.value) {
    loadChatHistory(true)
  }
}

const goBack = () => {
  uni.navigateBack({ delta: 1 })
}

const scrollToBottom = async () => {
  await nextTick()
  // 直接设置一个很大的值，确保滚动到底部
  scrollTop.value = 999999
  await nextTick()
}

const selectQuickQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

const sendMessage = async () => {
  const token = uni.getStorageSync('token')
  if (!token) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    setTimeout(() => {
      uni.navigateTo({ url: '/pages/login/login' })
    }, 1500)
    return
  }

  if (!inputMessage.value.trim() || loading.value) return

  const userMessage = inputMessage.value.trim()
  messages.value.push({ role: 'user', content: userMessage })
  inputMessage.value = ''
  loading.value = true
  scrollToBottom()

  try {
    const productKeywords = extractProductKeywords(userMessage)

    if (productKeywords) {
      let cleanedKeywords = productKeywords
        .replace(/可以买|有没有|是否有|有|买|帮我|查找|找/g, '')
        .trim()
      if (!cleanedKeywords) cleanedKeywords = productKeywords

      try {
        const searchResponse = await searchProducts({
          keyword: cleanedKeywords,
          page: 1,
          size: 5,
          sortBy: 'latest'
        })

        if (searchResponse && searchResponse.list && searchResponse.list.length > 0) {
          const products = searchResponse.list
          const productMessage = '我为您找到了以下相关商品：'
          messages.value.push({
            role: 'assistant',
            content: productMessage,
            products
          })
          trySaveHistory(userMessage, productMessage)
        } else {
          await callAiReply(userMessage)
        }
      } catch (searchError) {
        console.error('商品搜索失败:', searchError)
        await callAiReply(userMessage)
      }
    } else {
      await callAiReply(userMessage)
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    messages.value.push({
      role: 'assistant',
      content: '抱歉，我现在无法回答您的问题。请稍后再试或联系管理员。'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const callAiReply = async (userMessage) => {
  try {
    const history = messages.value
      .filter(msg => msg.role !== 'system')
      .map(msg => ({ role: msg.role, content: msg.content, products: msg.products || [] }))
      .slice(-10)

    const response = await apiSendMessage({ message: userMessage, history })
    const assistantMessage = response.reply
    messages.value.push({ role: 'assistant', content: assistantMessage })
    trySaveHistory(userMessage, assistantMessage)
  } catch (error) {
    console.error('调用AI回复失败:', error)
    let errorMessage = '抱歉，我现在无法回答您的问题。请稍后再试或联系管理员。'
    if (error.message && (error.message.includes('Too many requests') || error.message.includes('rate limit'))) {
      errorMessage = '抱歉，当前咨询人数较多，系统暂时无法处理您的请求。请稍后再试。'
    }
    messages.value.push({ role: 'assistant', content: errorMessage })
    trySaveHistory(userMessage, errorMessage)
  }
}

const trySaveHistory = async (userMessage, assistantMessage) => {
  try {
    const history = messages.value
      .filter(msg => msg.role !== 'system')
      .map(msg => ({ role: msg.role, content: msg.content, products: msg.products || [] }))
      .slice(-10)
    await saveChatHistory({ userMessage, assistantMessage, history })
  } catch (e) {
    console.error('保存聊天记录失败:', e)
  }
}

const extractProductKeywords = (message) => {
  const productPatterns = [
    /(有没有|有没有卖|卖不卖|有没有人卖|想找|想要|求购|寻找)\s*(.+)/,
    /(有没有|有没有卖|卖不卖|有没有人卖|想找|想要|求购|寻找)(.+)/,
    /(.*)\s*(在哪里买|哪里有卖|哪里可以买|哪里能买到)(.*)/,
    /(.*)\s*(价格|多少钱|价位)(.*)/,
    /(.*)\s*(可以买|买)(.*)/
  ]

  for (const pattern of productPatterns) {
    const match = message.match(pattern)
    if (match) {
      if (match[5] && match[5].trim()) return match[5].trim()
      if (match[4] && match[4].trim()) return match[4].trim()
      if (match[2] && match[2].trim()) return match[2].trim()
    }
  }

  const directProductPatterns = [
    /(手机|电脑|平板|耳机|手表|相机|键盘|鼠标|显示器|打印机|路由器|硬盘|U盘|充电宝|数据线|充电器|音箱|麦克风|摄像头|游戏手柄|智能手环|智能手表|笔记本电脑|台式电脑|服装|衣服|鞋子|包包|化妆品|护肤品|图书|文具|教材|乐器|运动器材|健身器材|球类|球拍|户外装备|露营装备|骑行装备|宠物用品|家具|家居用品|厨房用品|自行车|电动车)/
  ]

  for (const pattern of directProductPatterns) {
    const match = message.match(pattern)
    if (match) return match[0]
  }

  return null
}

const getProductImage = (product) => {
  if (product.images && product.images.length > 0) {
    const img = product.images[0]
    if (img.startsWith('http')) return img
    return `http://localhost:8083${img}`
  }
  return '/static/images/default-avatar.svg'
}

const getProductDesc = (product) => {
  if (!product.description) return ''
  return product.description.length > 50 ? product.description.substring(0, 50) + '...' : product.description
}

const viewProduct = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
}

const goToSearch = () => {
  uni.switchTab({ url: '/pages/search/search' })
}

const formatTime = (timeString) => {
  if (!timeString) return ''
  const date = new Date(timeString)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.chat-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background-color: #f5f5f5;
}

/* 导航栏 */
.nav-bar {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  position: relative;
  z-index: 100;
}

.nav-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 88rpx;
  padding: 0 24rpx;
}

.nav-left {
  width: 80rpx;
  display: flex;
  align-items: center;
}

.nav-back {
  font-size: 48rpx;
  color: #fff;
  font-weight: 300;
}

.nav-center {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.nav-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  font-size: 24rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.nav-info {
  display: flex;
  flex-direction: column;
}

.nav-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #fff;
}

.nav-status {
  display: flex;
  align-items: center;
  gap: 8rpx;
  margin-top: 4rpx;
}

.status-dot {
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #10b981;
}

.status-text {
  font-size: 22rpx;
  color: rgba(255, 255, 255, 0.85);
}

.nav-right {
  width: 80rpx;
}

/* 快捷问题 */
.quick-questions {
  padding: 32rpx 24rpx;
  background: #fff;
  border-bottom: 1rpx solid #eee;
}

.quick-title {
  text-align: center;
  margin-bottom: 24rpx;
}

.quick-title-text {
  display: block;
  font-size: 32rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 8rpx;
}

.quick-title-desc {
  font-size: 24rpx;
  color: #999;
}

.quick-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
  justify-content: center;
}

.quick-item {
  padding: 16rpx 28rpx;
  background: #fff;
  border: 1rpx solid #e5e7eb;
  border-radius: 32rpx;
}

.quick-item:active {
  background: #FF7A00;
  border-color: #FF7A00;
}

.quick-item:active .quick-item-text {
  color: #fff;
}

.quick-item-text {
  font-size: 26rpx;
  color: #333;
}

/* 欢迎消息 */
.welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80rpx 40rpx;
}

.welcome-avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: #fff;
  font-size: 40rpx;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 24rpx;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.3);
}

.welcome-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #333;
  margin-bottom: 16rpx;
}

.welcome-desc {
  font-size: 26rpx;
  color: #999;
  line-height: 1.6;
  text-align: center;
}

/* 聊天消息 */
.chat-messages {
  flex: 1;
  padding: 24rpx;
}

.message {
  margin-bottom: 32rpx;
  display: flex;
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10rpx); }
  to { opacity: 1; transform: translateY(0); }
}

.message.user {
  justify-content: flex-end;
}

.message.assistant {
  justify-content: flex-start;
}

.message-content {
  display: flex;
  align-items: flex-start;
  max-width: 80%;
  gap: 16rpx;
}

.message.user .message-content {
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26rpx;
  font-weight: 700;
}

.ai-avatar {
  background: linear-gradient(135deg, #fff 0%, #f8f9fa 100%);
  color: #FF7A00;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.2);
}

.user-avatar {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: #fff;
}

.msg-bubble {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.msg-text {
  padding: 24rpx 28rpx;
  border-radius: 28rpx;
  line-height: 1.6;
  font-size: 28rpx;
  word-break: break-all;
}

.message.assistant .msg-text {
  background: #fff;
  color: #333;
  border-bottom-left-radius: 8rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
}

.message.user .msg-text {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: #fff;
  border-bottom-right-radius: 8rpx;
}

/* 打字动画 */
.typing-indicator {
  display: flex;
  gap: 8rpx;
  padding: 24rpx 28rpx;
  background: #fff;
  border-radius: 28rpx;
  border-bottom-left-radius: 8rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
}

.typing-dot {
  width: 14rpx;
  height: 14rpx;
  border-radius: 50%;
  background: #FF7A00;
  animation: typing 1.4s infinite;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-16rpx); }
}

/* 加载更多 */
.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 32rpx 0;
}

.loading-spinner {
  width: 32rpx;
  height: 32rpx;
  border: 4rpx solid rgba(255, 122, 0, 0.2);
  border-top: 4rpx solid #FF7A00;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-text {
  font-size: 24rpx;
  color: #999;
}

/* 商品卡片 */
.product-cards {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.product-card {
  display: flex;
  gap: 20rpx;
  padding: 20rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
}

.product-card:active {
  opacity: 0.85;
}

.product-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 16rpx;
  flex-shrink: 0;
  background: #f5f5f5;
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  overflow: hidden;
}

.product-name {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 32rpx;
  font-weight: 700;
  color: #FF7A00;
}

.product-desc {
  font-size: 24rpx;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 22rpx;
  color: #bbb;
}

.view-more {
  text-align: center;
  padding: 20rpx;
  background: #fff;
  border-radius: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.08);
}

.view-more:active {
  opacity: 0.85;
}

.view-more-text {
  font-size: 28rpx;
  color: #FF7A00;
  font-weight: 600;
}

/* 输入区域 */
.chat-input {
  background: #fff;
  border-top: 1rpx solid #eee;
  padding: 16rpx 24rpx;
}

.input-wrapper {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.msg-input {
  flex: 1;
  height: 80rpx;
  padding: 0 28rpx;
  background: #f5f5f5;
  border-radius: 40rpx;
  font-size: 28rpx;
}

.send-btn {
  width: 128rpx;
  height: 80rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 40rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.send-btn-disabled {
  opacity: 0.5;
}

.send-text {
  font-size: 28rpx;
  font-weight: 700;
  color: #fff;
}
</style>
