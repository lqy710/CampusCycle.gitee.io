<template>
  <div class="chat-container">
    <!-- 聊天头部 -->
    <div class="chat-header">
      <div class="header-left">
        <el-avatar :size="50" class="ai-avatar">小智</el-avatar>
        <div class="header-info">
          <h2>AI智能客服</h2>
          <div class="user-status">
            <span class="status-dot"></span>
            <span>在线</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-tooltip content="帮助中心" placement="bottom">
          <el-button link :icon="InfoFilled" circle></el-button>
        </el-tooltip>
      </div>
    </div>
    
    <!-- 快捷问题区域 -->
    <div class="quick-questions" v-if="messages.length === 0">
      <div class="quick-questions-title">
        <h3>常见问题</h3>
        <p>点击问题快速获取答案</p>
      </div>
      <div class="quick-questions-list">
        <el-tag
          v-for="(question, index) in quickQuestions"
          :key="index"
          class="quick-question-item"
          @click="selectQuickQuestion(question)"
        >
          {{ question }}
        </el-tag>
      </div>
    </div>
    
    <!-- 聊天消息区域 -->
    <div class="chat-messages" ref="messagesContainer">
      <!-- 欢迎消息 -->
      <div v-if="messages.length === 0" class="welcome-message">
        <div class="welcome-content">
          <el-avatar :size="60" class="welcome-avatar">小智</el-avatar>
          <div class="welcome-text">
            <h3>您好！我是小智</h3>
            <p>校园二手交易平台的智能客服助手</p>
            <p>我可以帮您解答关于商品买卖、平台使用、交易安全等问题</p>
          </div>
        </div>
      </div>
      
      <!-- 消息列表 -->
      <div
        v-for="(msg, index) in messages"
        :key="index"
        :class="['message', msg.role]"
      >
        <div class="message-content">
          <el-avatar
            :size="40"
            :class="['message-avatar', msg.role === 'user' ? 'user-avatar' : 'ai-avatar']"
          >
            {{ msg.role === 'user' ? '我' : '小智' }}
          </el-avatar>
          <div class="message-bubble">
            <div class="message-text">{{ msg.content }}</div>
            
            <!-- 商品卡片展示 -->
            <div v-if="msg.products && msg.products.length > 0" class="product-cards">
              <div class="product-cards-container">
                <div 
                  v-for="(product, productIndex) in msg.products" 
                  :key="productIndex" 
                  class="product-card"
                  @click="viewProduct(product.id)"
                >
                  <div class="product-image">
                    <img 
                      :src="product.images && product.images.length > 0 ? product.images[0] : 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=product%20placeholder%20image&image_size=square'" 
                      :alt="product.name"
                    >
                  </div>
                  <div class="product-info">
                    <h4 class="product-name">{{ product.name }}</h4>
                    <div class="product-price">¥{{ product.price }}</div>
                    <p class="product-desc">{{ product.description?.substring(0, 80) }}{{ product.description?.length > 80 ? '...' : '' }}</p>
                    <div class="product-meta">
                      <span class="product-seller">{{ product.user?.username || '未知卖家' }}</span>
                      <span class="product-time">{{ formatTime(product.createdAt) }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div class="product-card-footer">
                <div class="view-more-button">
                  <el-button type="primary" size="small" plain @click="goToSearch">
                    <template #default>
                      <span>查看更多商品</span>
                      <el-icon class="el-icon--right"><arrow-right /></el-icon>
                    </template>
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 加载中状态 -->
      <div v-if="loading" class="message assistant">
        <div class="message-content">
          <el-avatar :size="40" class="ai-avatar">小智</el-avatar>
          <div class="message-bubble">
            <div class="message-text typing">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 输入区域 -->
    <div class="chat-input">
      <el-input
        v-model="inputMessage"
        type="textarea"
        :rows="3"
        placeholder="请输入您的问题..."
        :disabled="loading"
        @keydown.enter.native="handleKeyDown"
        resize="none"
      ></el-input>
      <el-button
        type="primary"
        :icon="ArrowRight"
        @click="sendMessage"
        :disabled="loading || !inputMessage.trim()"
        class="send-button"
      >
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import useUserStore from '../stores/user'
import { ElMessage, ElTooltip, ElAvatar, ElButton, ElTag, ElInput, ElIcon } from 'element-plus'
import { InfoFilled, ArrowRight } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const userStore = useUserStore()
const messages = ref([])
const inputMessage = ref('')
const loading = ref(false)
const messagesContainer = ref(null)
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

onMounted(async () => {
  // 从后端API获取聊天历史
  if (userStore.isLoggedIn) {
    await loadChatHistory()
  } else {
    // 未登录，显示欢迎消息
    messages.value.push({
      role: 'assistant',
      content: '您好！我是小智，校园二手交易平台的智能客服助手。我可以帮您解答关于商品买卖、平台使用、交易安全等问题。请问有什么可以帮助您的？'
    })
  }
  
  // 滚动到底部显示最新消息
  await scrollToBottom()
  
  // 添加滚动事件监听器
  if (messagesContainer.value) {
    messagesContainer.value.addEventListener('scroll', handleScroll)
  }
})

// 加载聊天历史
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
    const response = await axios.get('/chat/history', {
      params: {
        page: isLoadMore ? currentPage.value + 1 : 1,
        size: pageSize.value
      }
    })
    
    if (response && response.length > 0) {
      const chatMessages = response
      if (chatMessages && chatMessages.length > 0) {
        if (isLoadMore) {
          // 加载更多，添加到现有消息前面
          const newMessages = chatMessages.map(msg => ({
            role: msg.role,
            content: msg.content,
            products: msg.products || []
          }))
          messages.value = [...newMessages, ...messages.value]
          currentPage.value++
        } else {
          // 初始加载，替换现有消息
          messages.value = chatMessages.map(msg => ({
            role: msg.role,
            content: msg.content,
            products: msg.products || []
          }))
          currentPage.value = 1
        }
        
        // 检查是否还有更多消息
        hasMoreMessages.value = chatMessages.length === pageSize.value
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
    } else {
      if (!isLoadMore) {
        // 获取失败，显示欢迎消息
        messages.value.push({
          role: 'assistant',
          content: '您好！我是小智，校园二手交易平台的智能客服助手。我可以帮您解答关于商品买卖、平台使用、交易安全等问题。请问有什么可以帮助您的？'
        })
      }
    }
  } catch (error) {
    console.error('获取聊天历史失败:', error)
    if (!isLoadMore) {
      // 获取失败，显示欢迎消息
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
const handleScroll = () => {
  if (messagesContainer.value) {
    const { scrollTop } = messagesContainer.value
    // 当滚动到顶部时加载更多
    if (scrollTop < 50 && hasMoreMessages.value && !loadingMore.value) {
      loadChatHistory(true)
    }
  }
}

// 组件卸载时移除事件监听器
onUnmounted(() => {
  if (messagesContainer.value) {
    messagesContainer.value.removeEventListener('scroll', handleScroll)
  }
})

const handleKeyDown = (event) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    sendMessage()
  }
}

const sendMessage = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!inputMessage.value.trim() || loading.value) {
    return
  }

  const userMessage = inputMessage.value.trim()
  messages.value.push({
    role: 'user',
    content: userMessage
  })
  
  inputMessage.value = ''
  loading.value = true
  
  await scrollToBottom()
  
  try {
    // 检查是否是询问商品的问题
    const productKeywords = extractProductKeywords(userMessage)
    console.log('提取的商品关键词:', productKeywords)
    if (productKeywords) {
      // 清理关键词中的虚词
      let cleanedKeywords = productKeywords
        .replace(/可以买|有没有|是否有|有|买|帮我|查找|找/g, '')
        .trim()
      console.log('清理后的关键词:', cleanedKeywords)
      
      // 如果清理后关键词为空，使用原始关键词
      if (!cleanedKeywords) {
        cleanedKeywords = productKeywords
      }
      
      // 搜索商品
      try {
        const searchResponse = await axios.get('/products/search', {
          params: {
            keyword: cleanedKeywords,
            page: 1,
            size: 5,
            sortBy: 'latest'
          }
        })
        console.log('商品搜索结果:', searchResponse)
        
        if (searchResponse && searchResponse.list && searchResponse.list.length > 0) {
          const products = searchResponse.list
          // 构建商品推荐消息，包含卡片展示
          const productMessage = '我为您找到了以下相关商品：'
          
          // 添加商品推荐消息，包含卡片展示
          messages.value.push({
            role: 'assistant',
            content: productMessage,
            products: products
          })
          
          // 调用后端API保存聊天记录
          try {
            const history = messages.value
              .filter(msg => msg.role !== 'system')
              .map(msg => ({
                role: msg.role,
                content: msg.content,
                products: msg.products || []
              }))
              .slice(-10)

            await axios.post('/chat/save-history', {
              userMessage: userMessage,
              assistantMessage: productMessage,
              history: history
            })
          } catch (error) {
            console.error('保存聊天记录失败:', error)
            // 即使保存失败，也不影响用户体验
          }
        } else {
          console.log('没有找到商品，调用AI回复')
          // 没有找到商品，调用AI回复
          try {
            const history = messages.value
              .filter(msg => msg.role !== 'system')
              .map(msg => ({
                role: msg.role,
                content: msg.content,
                products: msg.products || []
              }))
              .slice(-10)

            const response = await axios.post('/chat', {
              message: userMessage,
              history: history
            })

            const assistantMessage = response.reply
            messages.value.push({
              role: 'assistant',
              content: assistantMessage
            })
            
            // 调用后端API保存聊天记录
            try {
              await axios.post('/chat/save-history', {
                userMessage: userMessage,
                assistantMessage: assistantMessage,
                history: history
              })
            } catch (saveError) {
              console.error('保存聊天记录失败:', saveError)
              // 即使保存失败，也不影响用户体验
            }
          } catch (error) {
            console.error('调用AI回复失败:', error)
            // 处理API请求限制错误
            let errorMessage = '抱歉，我现在无法回答您的问题。请稍后再试或联系管理员。'
            if (error.response && error.response.data && error.response.data.message) {
              const message = error.response.data.message
              if (message.includes('Too many requests') || message.includes('rate limit') || message.includes('1113')) {
                errorMessage = '抱歉，当前咨询人数较多，系统暂时无法处理您的请求。请稍后再试，或直接查看平台帮助中心获取常见问题解答。'
              }
            }
            messages.value.push({
              role: 'assistant',
              content: errorMessage
            })
            
            // 调用后端API保存聊天记录
            try {
              const history = messages.value
                .filter(msg => msg.role !== 'system')
                .map(msg => ({
                  role: msg.role,
                  content: msg.content
                }))
                .slice(-10)

              await axios.post('/chat/save-history', {
                userMessage: userMessage,
                assistantMessage: errorMessage,
                history: history
              })
            } catch (saveError) {
              console.error('保存聊天记录失败:', saveError)
              // 即使保存失败，也不影响用户体验
            }
          }
        }
      } catch (searchError) {
        console.error('商品搜索失败:', searchError)
        // 搜索失败，调用AI回复
        try {
          const history = messages.value
            .filter(msg => msg.role !== 'system')
            .map(msg => ({
              role: msg.role,
              content: msg.content
            }))
            .slice(-10)

          const response = await axios.post('/chat', {
            message: userMessage,
            history: history
          })

          const assistantMessage = response.reply
          messages.value.push({
            role: 'assistant',
            content: assistantMessage
          })
          
          // 调用后端API保存聊天记录
          try {
            await axios.post('/chat/save-history', {
              userMessage: userMessage,
              assistantMessage: assistantMessage,
              history: history
            })
          } catch (saveError) {
            console.error('保存聊天记录失败:', saveError)
            // 即使保存失败，也不影响用户体验
          }
        } catch (error) {
            console.error('调用AI回复失败:', error)
            // 处理API请求限制错误
            let errorMessage = '抱歉，我现在无法回答您的问题。请稍后再试或联系管理员。'
            if (error.response && error.response.data && error.response.data.message) {
              const message = error.response.data.message
              if (message.includes('Too many requests') || message.includes('rate limit') || message.includes('1113')) {
                errorMessage = '抱歉，当前咨询人数较多，系统暂时无法处理您的请求。请稍后再试，或直接查看平台帮助中心获取常见问题解答。'
              }
            }
            messages.value.push({
              role: 'assistant',
              content: errorMessage
            })
            
            // 调用后端API保存聊天记录
            try {
              const history = messages.value
                .filter(msg => msg.role !== 'system')
                .map(msg => ({
                  role: msg.role,
                  content: msg.content,
                  products: msg.products || []
                }))
                .slice(-10)

              await axios.post('/chat/save-history', {
                userMessage: userMessage,
                assistantMessage: errorMessage,
                history: history
              })
            } catch (saveError) {
              console.error('保存聊天记录失败:', saveError)
              // 即使保存失败，也不影响用户体验
            }
          }
      }
    } else {
      console.log('不是商品问题，调用AI回复')
      // 不是商品问题，调用AI回复
      try {
        const history = messages.value
          .filter(msg => msg.role !== 'system')
          .map(msg => ({
            role: msg.role,
            content: msg.content
          }))
          .slice(-10)

        const response = await axios.post('/chat', {
          message: userMessage,
          history: history
        })

        const assistantMessage = response.reply
        messages.value.push({
          role: 'assistant',
          content: assistantMessage
        })
        
        // 调用后端API保存聊天记录
        try {
          await axios.post('/chat/save-history', {
            userMessage: userMessage,
            assistantMessage: assistantMessage,
            history: history
          })
        } catch (saveError) {
          console.error('保存聊天记录失败:', saveError)
          // 即使保存失败，也不影响用户体验
        }
      } catch (error) {
        console.error('调用AI回复失败:', error)
        // 处理API请求限制错误
        let errorMessage = '抱歉，我现在无法回答您的问题。请稍后再试或联系管理员。'
        if (error.response && error.response.data && error.response.data.message) {
          const message = error.response.data.message
          if (message.includes('Too many requests') || message.includes('rate limit') || message.includes('1113')) {
            errorMessage = '抱歉，当前咨询人数较多，系统暂时无法处理您的请求。请稍后再试，或直接查看平台帮助中心获取常见问题解答。'
          }
        }
        messages.value.push({
          role: 'assistant',
          content: errorMessage
        })
        
        // 调用后端API保存聊天记录
        try {
          const history = messages.value
            .filter(msg => msg.role !== 'system')
            .map(msg => ({
              role: msg.role,
              content: msg.content
            }))
            .slice(-10)

          await axios.post('/chat/save-history', {
            userMessage: userMessage,
            assistantMessage: errorMessage,
            history: history
          })
        } catch (saveError) {
          console.error('保存聊天记录失败:', saveError)
          // 即使保存失败，也不影响用户体验
        }
      }
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    messages.value.push({
      role: 'assistant',
      content: '抱歉，我现在无法回答您的问题。请稍后再试或联系管理员。'
    })
  } finally {
    loading.value = false
    await scrollToBottom()
  }
}

// 提取商品关键词
const extractProductKeywords = (message) => {
  // 常见的商品询问模式
  const productPatterns = [
    /(有没有|有没有卖|卖不卖|有没有人卖|想找|想要|求购|寻找)\s*(.+)/,
    /(有没有|有没有卖|卖不卖|有没有人卖|想找|想要|求购|寻找)(.+)/,
    /(.*)\s*(在哪里买|哪里有卖|哪里可以买|哪里能买到)(.*)/,
    /(.*)\s*(价格|多少钱|价位)(.*)/,
    /(.*)\s*(帮我查找|帮我找|查找|找)\s*(有没有|是否有|有)\s*(.*)/,
    /(.*)\s*(帮我查找|帮我找|查找|找)\s*(.*)\s*(有没有|是否有|有)\s*(.*)/,
    /(.*)\s*(可以买|买)(.*)/
  ]
  
  for (const pattern of productPatterns) {
    const match = message.match(pattern)
    if (match) {
      // 提取关键词，根据不同模式获取不同的捕获组
      // 优先检查最后一个捕获组，因为商品关键词通常在句子末尾
      if (match[5] && match[5].trim()) {
        return match[5].trim()
      } else if (match[4] && match[4].trim()) {
        return match[4].trim()
      } else if (match[2] && match[2].trim()) {
        return match[2].trim()
      }
    }
  }
  
  // 直接提取可能的商品名称
  const directProductPatterns = [
    /(手机|电脑|平板|耳机|手表|相机|键盘|鼠标|显示器|打印机|路由器|硬盘|U盘|充电宝|数据线|充电器|音箱|麦克风|摄像头|游戏手柄|智能手环|智能手表|平板电脑|笔记本电脑|台式电脑|一体机|服务器|交换机|路由器|防火墙|网络设备|办公设备|数码产品|电子产品|家用电器|厨房电器|生活电器|运动器材|户外装备|服装|衣服|鞋子|包包|配饰|化妆品|护肤品|图书|文具|教材|教辅|工具书|小说|杂志|期刊|乐器|音乐器材|美术用品|体育用品|健身器材|球类|球拍|运动服|运动鞋|户外装备|露营装备|登山装备|骑行装备|游泳装备|滑雪装备|潜水装备|宠物用品|宠物食品|宠物玩具|宠物医疗|家居用品|家具|床上用品|厨房用品|浴室用品|清洁用品|收纳用品|装饰用品|礼品|纪念品|工艺品|收藏品|二手物品|闲置物品|转让物品|出售物品|回收物品)/
  ]
  
  for (const pattern of directProductPatterns) {
    const match = message.match(pattern)
    if (match) {
      return match[0]
    }
  }
  
  return null
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

const selectQuickQuestion = (question) => {
  inputMessage.value = question
  sendMessage()
}

// 查看商品详情
const viewProduct = (productId) => {
  router.push(`/product/${productId}`)
}

// 跳转到搜索页面
const goToSearch = () => {
  router.push('/search')
}

// 格式化时间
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
/* 主容器 */
.chat-container {
  max-width: 900px;
  height: calc(100vh - 80px);
  margin: 40px auto;
  background: white;
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

/* 聊天头部 */
.chat-header {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.ai-avatar {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%) !important;
  color: #ff7a00 !important;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

.header-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.header-info h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
}

.user-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  opacity: 0.9;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  box-shadow: 0 0 10px rgba(16, 185, 129, 0.5);
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
}

.header-right {
  display: flex;
  align-items: center;
}

/* 快捷问题区域 */
.quick-questions {
  padding: 24px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-bottom: 1px solid #e5e7eb;
}

.quick-questions-title {
  margin-bottom: 20px;
  text-align: center;
}

.quick-questions-title h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333;
}

.quick-questions-title p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.quick-questions-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
}

.quick-question-item {
  padding: 12px 20px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  color: #333;
}

.quick-question-item:hover {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-color: transparent;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

/* 欢迎消息 */
.welcome-message {
  padding: 40px 20px;
  text-align: center;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.welcome-content {
  max-width: 400px;
}

.welcome-avatar {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%) !important;
  color: white !important;
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: 700;
  box-shadow: 0 8px 20px rgba(255, 122, 0, 0.3);
}

.welcome-text h3 {
  margin: 0 0 12px 0;
  font-size: 24px;
  color: #333;
}

.welcome-text p {
  margin: 8px 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

/* 聊天消息区域 */
.chat-messages {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 消息样式 */
.message {
  display: flex;
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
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
  max-width: 70%;
  gap: 12px;
}

.message.user .message-content {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.message-avatar:hover {
  transform: scale(1.05);
}

.user-avatar {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%) !important;
  color: white !important;
}

.message-bubble {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
}

.message-text {
  padding: 14px 18px;
  border-radius: 18px;
  line-height: 1.6;
  word-wrap: break-word;
  font-size: 14px;
  max-width: 100%;
  position: relative;
}

.message.assistant .message-text {
  background: white;
  color: #333;
  border-bottom-left-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message.user .message-text {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-bottom-right-radius: 6px;
  box-shadow: 0 2px 8px rgba(255, 122, 0, 0.2);
}

/* 加载中动画 */
.message-text.typing {
  display: flex;
  gap: 4px;
  padding: 14px 18px;
}

.message-text.typing span {
  width: 8px;
  height: 8px;
  background: #ff7a00;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.message-text.typing span:nth-child(2) {
  animation-delay: 0.2s;
}

.message-text.typing span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

/* 输入区域 */
.chat-input {
  padding: 20px;
  background: white;
  border-top: 1px solid #e5e7eb;
  display: flex;
  gap: 12px;
  align-items: center;
}

:deep(.el-input) {
  display: flex;
  align-items: center;
}

:deep(.el-input__wrapper) {
  height: 60px;
  border-radius: 16px;
  border: 2px solid #e5e7eb;
  transition: all 0.3s ease;
}

:deep(.el-input__inner) {
  border: none !important;
  padding: 12px 16px;
  font-size: 14px;
  resize: none;
  min-height: 60px;
  max-height: 120px;
  overflow-y: auto;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:focus-within) {
  border-color: #ff7a00 !important;
  box-shadow: 0 0 0 2px rgba(255, 122, 0, 0.1) !important;
}

.send-button {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%) !important;
  border: none !important;
  border-radius: 16px !important;
  padding: 0 24px !important;
  font-weight: 700 !important;
  font-size: 14px !important;
  transition: all 0.3s ease !important;
  height: 60px !important;
  min-width: 80px;
}

.send-button:hover:not(:disabled) {
  transform: translateY(-2px) !important;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.4) !important;
}

.send-button:disabled {
  opacity: 0.5 !important;
  cursor: not-allowed !important;
}

/* 商品卡片样式 */
.product-cards {
  margin-top: 16px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.product-cards-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  display: flex;
  gap: 16px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #f0f0f0;
  width: 100%;
}

.product-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100px;
  height: 100px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image img {
  transform: scale(1.05);
}

.product-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-name {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-price {
  font-size: 18px;
  font-weight: 700;
  color: #ff7a00;
}

.product-desc {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
  font-size: 12px;
  color: #999;
}

.product-seller {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.product-card-footer {
  margin-top: 8px;
  text-align: center;
}

.view-more-button {
  display: flex;
  justify-content: center;
  margin-top: 12px;
}

.view-more-button .el-button {
  border-radius: 20px;
  padding: 6px 20px;
  font-size: 14px;
  transition: all 0.3s ease;
}

.view-more-button .el-button:hover {
  background-color: #ff7a00;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

/* 自定义滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
  transition: background 0.3s ease;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #999999;
}

:deep(.el-input__inner::-webkit-scrollbar) {
  width: 4px;
}

:deep(.el-input__inner::-webkit-scrollbar-track) {
  background: transparent;
}

:deep(.el-input__inner::-webkit-scrollbar-thumb) {
  background: #c1c1c1;
  border-radius: 2px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-container {
    max-width: 100%;
    height: calc(100vh - 40px);
    margin: 20px;
    border-radius: 12px;
  }
  
  .chat-header {
    padding: 16px 20px;
  }
  
  .header-info h2 {
    font-size: 18px;
  }
  
  .message-content {
    max-width: 85%;
  }
  
  .quick-questions {
    padding: 16px;
  }
  
  .quick-question-item {
    padding: 10px 16px;
    font-size: 13px;
  }
  
  .chat-messages {
    padding: 16px;
    gap: 16px;
  }
  
  .message-text {
    padding: 12px 16px;
    font-size: 13px;
  }
  
  .chat-input {
    padding: 16px;
    gap: 8px;
  }
  
  :deep(.el-input__inner) {
    padding: 10px 14px;
    min-height: 50px;
  }
  
  .send-button {
    padding: 10px 20px !important;
    font-size: 13px !important;
  }
}

@media (max-width: 480px) {
  .chat-container {
    margin: 0;
    border-radius: 0;
    height: 100vh;
  }
  
  .message-content {
    max-width: 90%;
  }
  
  .quick-questions-list {
    gap: 8px;
  }
  
  .quick-question-item {
    padding: 8px 12px;
    font-size: 12px;
  }
}
</style>
