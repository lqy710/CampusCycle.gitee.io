<template>
  <div class="message-container">
    <!-- 侧边栏：消息列表 -->
    <div class="sidebar">
      <div class="sidebar-header">
        <h3>消息列表</h3>
        <div class="sidebar-description">与校园用户的消息交流</div>
      </div>
      
      <!-- 搜索框 -->
      <div class="search-container">
        <el-input
          v-model="searchQuery"
          placeholder="搜索消息"
          size="small"
          prefix-icon="Search"
          class="message-search"
        ></el-input>
      </div>
      
      <div class="message-list">
        <div
            v-for="conversation in filteredConversations"
            :key="conversation.id"
            class="message-item"
            :class="{ active: selectedConversationId === conversation.id }"
            @click="selectConversation(conversation)"
          >
            <div class="user-avatar">
              <el-avatar 
                :size="48" 
                :src="conversation.user.avatar || ''"
                :icon="!conversation.user.avatar ? 'User' : undefined"
              >
                {{ conversation.user.username ? conversation.user.username.charAt(0).toUpperCase() : 'U' }}
              </el-avatar>
              <div class="online-indicator"></div>
            </div>
          <div class="message-content-wrapper">
            <div class="message-header">
              <div class="username">{{ conversation.user.username }}</div>
              <div class="time">{{ formatTime(conversation.lastMessageTime) }}</div>
            </div>
            <div class="last-message">{{ conversation.lastMessage }}</div>
          </div>
          <div v-if="conversation.unreadCount > 0" class="unread-count">
            {{ conversation.unreadCount }}
          </div>
        </div>
      </div>
    </div>
    
    <!-- 主内容区：聊天界面 -->
    <div class="chat-area">
      <!-- 选择对话提示 -->
      <div v-if="!selectedConversation" class="empty-chat">
        <div class="empty-chat-icon">💬</div>
        <div class="empty-chat-title">开始你的对话</div>
        <div class="empty-chat-desc">选择一条消息开始聊天，或发送新消息给校园用户</div>
      </div>
      
      <!-- 聊天界面 -->
      <div v-else class="chat-container">
        <!-- 聊天头部 -->
        <div class="chat-header">
          <div class="chat-user-info">
            <el-avatar 
              :size="40" 
              class="chat-avatar" 
              :src="selectedConversation?.user?.avatar || ''"
              :icon="!selectedConversation?.user?.avatar ? 'User' : undefined"
            >
              {{ selectedConversation?.user?.username ? selectedConversation.user.username.charAt(0).toUpperCase() : 'U' }}
            </el-avatar>
            <div>
              <div class="chat-username">{{ selectedConversation?.user?.username || '' }}</div>
              <div class="user-status">
                <span class="status-dot"></span>
                <span>在线</span>
              </div>
            </div>
          </div>
          <div class="chat-actions">
            <el-button
              size="small"
              circle
              @click="viewUserProfile(selectedConversation.user.id)"
              class="action-btn"
              title="查看资料"
            >
              <el-icon><User /></el-icon>
            </el-button>
            <el-button
              size="small"
              circle
              @click="deleteConversation(selectedConversation.id)"
              class="action-btn"
              title="删除对话"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        
        <!-- 聊天消息列表 -->
        <div class="chat-messages" ref="messagesContainer">
          <div
            v-for="(message, index) in currentMessages"
            :key="message.id"
            :class="['message', isMyMessage(message) ? 'my-message' : 'other-message']"
          >
            <!-- 添加调试信息 -->
            <div v-if="false" class="debug-info">
              {{ message }}
              <br>
              isMyMessage: {{ isMyMessage(message) }}
              <br>
              isTransactionMessage: {{ isTransactionMessage(message) }}
              <br>
              selectedConversation: {{ selectedConversation?.user?.username }}
            </div>
            
            <!-- 对方头像 - 使用自定义div实现，确保显示 -->
            <div v-if="!isMyMessage(message)" class="custom-avatar message-avatar">
              <div v-if="selectedConversation?.user?.avatar" class="avatar-image">
                <img :src="selectedConversation.user.avatar" alt="头像" />
              </div>
              <div v-else class="avatar-placeholder">
                <el-icon v-if="selectedConversation?.user?.username"><User /></el-icon>
                <span v-else>{{ selectedConversation?.user?.username ? selectedConversation.user.username.charAt(0).toUpperCase() : 'U' }}</span>
              </div>
            </div>
            
            <!-- 交易消息内容 -->
            <div v-if="isTransactionMessage(message)" class="product-share-message-wrapper other-message">
              <div class="product-share-message-content">
                <div class="product-card transaction-card">
                  <div class="product-card-image">
                    <!-- 显示商品图片 -->
                    <img 
                      v-if="message.productImage" 
                      :src="message.productImage" 
                      :alt="extractProductName(message.content)" 
                      class="product-image"
                      @error="$event.target.style.display='none'"
                    />
                    <!-- 使用内部图片占位方案 -->
                    <div class="image-placeholder">
                      <el-icon><Goods /></el-icon>
                    </div>
                  </div>
                  <div class="product-card-info">
                    <div class="product-card-title">{{ extractProductName(message.content) || '未命名商品' }}</div>
                    <div class="product-card-price">¥{{ extractProductPrice(message.content) }}</div>
                    <div class="product-card-desc">{{ message.content }}</div>
                    <div class="product-card-actions transaction-actions">
                      <el-button size="small" type="info" @click="viewTransaction(extractTransactionId(message))">查看商品</el-button>
                      <el-button size="small" type="primary" @click="viewTransaction(extractTransactionId(message))">去下单</el-button>
                    </div>
                  </div>
                </div>
              </div>
              <div class="message-time">{{ formatTime(message.createdAt) }}</div>
            </div>
            
            <!-- 商品分享消息内容 -->
            <div 
              v-else-if="isProductShareMessage(message)" 
              :class="['product-share-message-wrapper', isMyMessage(message) ? 'my-message' : 'other-message']"
            >
              <div class="product-share-message-content">
                <div class="product-card">
                  <div class="product-card-image">
                    <!-- 同时渲染图片和占位符，通过CSS控制显示 -->
                    <div class="image-placeholder">
                      <el-icon><Goods /></el-icon>
                    </div>
                    <img 
                      v-if="extractSharedProductImage(message.content)" 
                      :src="extractSharedProductImage(message.content)" 
                      :alt="extractSharedProductName(message.content)" 
                      class="product-image"
                      @error="$event.target.style.display='none'"
                    />
                  </div>
                  <div class="product-card-info">
                    <div class="product-card-title">{{ extractSharedProductName(message.content) || '未命名商品' }}</div>
                    <div class="product-card-price">{{ extractSharedProductPrice(message.content) || '¥0.00' }}</div>
                    <div class="product-card-actions">
                      <el-button 
                        size="small" 
                        type="info" 
                        @click="viewSharedProduct(message)"
                      >
                        查看商品
                      </el-button>
                      <el-button 
                        size="small" 
                        type="primary" 
                        @click="goToBuyProduct(message)"
                      >
                        去下单
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
              <div class="message-time">{{ formatTime(message.createdAt) }}</div>
            </div>
            
            <!-- 普通消息内容 -->
            <div v-else class="message-content">
              <div class="message-text">{{ message.content }}</div>
              <div class="message-time">{{ formatTime(message.createdAt) }}</div>
            </div>
            
            <!-- 自己头像 - 使用自定义div实现，确保显示 -->
            <div v-if="isMyMessage(message)" class="custom-avatar message-avatar">
              <div v-if="currentUser.avatar" class="avatar-image">
                <img :src="currentUser.avatar" alt="头像" />
              </div>
              <div v-else class="avatar-placeholder">
                <el-icon><User /></el-icon>
                <span>{{ currentUser.username ? currentUser.username.charAt(0).toUpperCase() : 'U' }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 聊天输入框 -->
        <div class="chat-input">
          <div class="input-container">
            <el-input
              v-model="messageInput"
              type="textarea"
              :rows="1"
              placeholder="输入消息..."
              resize="none"
              @keydown.enter="handleKeyDown"
              class="message-input"
            ></el-input>
            <el-button
              type="primary"
              circle
              @click="sendMessage"
              :disabled="!messageInput.trim()"
              class="send-btn"
            >
              <el-icon class="send-icon"><ArrowRight /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
  
  <!-- 商品详情弹窗 -->
  <el-dialog
    v-model="showProductDetailDialog"
    title="商品信息"
    width="80%"
    :before-close="handleDialogClose"
  >
    <div class="product-detail-dialog">
      <h2 class="product-name">{{ currentProductDetail.name }}</h2>
      <div class="product-price">{{ currentProductDetail.price }}</div>
      
      <div class="product-basic-info">
        <div class="product-image-container">
          <div class="image-placeholder">
            <el-icon><Goods /></el-icon>
          </div>
          <img 
            :src="currentProductDetail.image" 
            :alt="currentProductDetail.name" 
            class="product-image"
            v-if="currentProductDetail.image"
            @error="$event.target.style.display='none'"
          />
        </div>
        <div class="basic-info">
          <div class="info-item">
            <span class="label">分类：</span>
            <el-tag>{{ currentProductDetail.category || '未分类' }}</el-tag>
          </div>
          <div class="info-item">
            <span class="label">发布时间：</span>
            <span>{{ currentProductDetail.createdAt || '未知' }}</span>
          </div>
        </div>
      </div>
      
      <div class="product-description-section">
        <h3>商品描述</h3>
        <div class="product-description">{{ currentProductDetail.description || '暂无描述' }}</div>
      </div>
    </div>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleDialogClose">关闭</el-button>
        <el-button type="primary" @click="openProductDetailLink">查看商品详情</el-button>
      </span>
    </template>
  </el-dialog>
  
  <!-- 交易对话框 -->
  <el-dialog
    v-model="showTransactionDialog"
    title="发起交易"
    width="500px"
    :before-close="handleTransactionDialogClose"
  >
    <el-form
      ref="transactionFormRef"
      :model="transactionForm"
      :rules="transactionRules"
      label-width="120px"
    >
      <el-form-item label="商品名称" prop="productName">
        <el-input v-model="transactionForm.productName" disabled></el-input>
      </el-form-item>
      <el-form-item label="商品价格" prop="price">
        <el-input v-model="transactionForm.price" disabled></el-input>
      </el-form-item>
      <el-form-item label="交易方式" prop="deliveryMethod">
        <el-select v-model="transactionForm.deliveryMethod" placeholder="请选择交易方式">
          <el-option label="当面交易" :value="1"></el-option>
          <el-option label="快递配送" :value="2"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="交易地点/地址" prop="deliveryAddress">
        <el-input v-model="transactionForm.deliveryAddress" placeholder="请输入交易地点或地址"></el-input>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input
            v-model="transactionForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息（可选）"
          ></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleTransactionDialogClose">取消</el-button>
        <el-button type="primary" @click="submitTransaction" :loading="submitting">确认交易</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted, watch, computed, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import useUserStore from '../stores/user'
import { useWebSocketStore } from '../stores/websocket'
import { useMessageStore } from '../stores/message'
import useProductStore from '../stores/product'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowRight, Goods } from '@element-plus/icons-vue'
import * as messageApi from '../api/messages'
import * as transactionApi from '../api/transactions'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const webSocketStore = useWebSocketStore()
const messageStore = useMessageStore()
const productStore = useProductStore()

// 数据
const conversations = ref([])
const selectedConversationId = ref(null)
const selectedConversation = ref(null)
const currentMessages = ref([])
const messageInput = ref('')
const messagesContainer = ref(null)
const searchQuery = ref('')

// 商品图片缓存，用于存储已获取的商品图片
const productImageCache = reactive({})

// 商品详情弹窗
const showProductDetailDialog = ref(false)
const currentProductDetail = ref({
  name: '',
  price: '',
  image: '',
  description: '',
  category: '',
  createdAt: '',
  link: ''
})

// 交易对话框
const showTransactionDialog = ref(false)
const submitting = ref(false)
const transactionForm = reactive({
  productName: '',
  price: '',
  deliveryMethod: '',
  deliveryAddress: '',
  remark: ''
})
const transactionRules = reactive({
  deliveryMethod: [
    { required: true, message: '请选择交易方式', trigger: 'change' }
  ],
  deliveryAddress: [
    { required: true, message: '请输入交易地点或地址', trigger: 'blur' }
  ]
})
const transactionFormRef = ref(null)

// 当前选中的商品信息（用于交易）
const currentTransactionProduct = ref({
  id: '',
  name: '',
  price: '',
  link: ''
})

// 从localStorage获取当前用户信息
const getCurrentUser = () => {
  const savedUserInfo = localStorage.getItem('userInfo')
  const userInfo = savedUserInfo ? JSON.parse(savedUserInfo) : { id: 0, username: '当前用户', avatar: '' }
  // 确保avatar字段存在，避免undefined
  userInfo.avatar = userInfo.avatar || ''
  return userInfo
}

const currentUser = getCurrentUser()
console.log('当前用户信息:', currentUser)

// 检查消息是否是当前用户发送的
const isMyMessage = (message) => {
  // 确保message存在
  if (!message) {
    return false
  }
  
  // 检查消息是否是系统消息
  if (message.content && (message.content.includes('交易 ') || message.content.includes('您有一个新的交易请求'))) {
    // 系统消息显示在左侧
    return false
  }
  
  // 获取当前登录用户信息
  const savedUserInfo = localStorage.getItem('userInfo')
  if (!savedUserInfo) {
    console.log('没有找到用户信息')
    return false
  }
  
  const currentUser = JSON.parse(savedUserInfo)
  
  // 根据senderId判断消息是否是当前用户发送的
  // 确保类型匹配，将两者都转换为字符串进行比较
  const messageSenderId = String(message.senderId || message.sender_id || message.sender || '')
  const currentUserId = String(currentUser.id || '')
  
  console.log('消息发送者ID:', messageSenderId, '当前用户ID:', currentUserId)
  console.log('消息内容:', message.content)
  
  return messageSenderId === currentUserId
}

// 检查消息是否是交易消息
const isTransactionMessage = (message) => {
  if (!message || !message.content || typeof message.content !== 'string') {
    return false
  }
  return message.content.includes('交易 ') || message.content.includes('您有一个新的交易请求')
}

// 检查消息是否是商品分享消息
const isProductShareMessage = (message) => {
  if (!message || !message.content || typeof message.content !== 'string') {
    return false
  }
  return message.content.includes('商品分享:') && message.content.includes('商品名称:') && message.content.includes('商品价格:')
}

// 从交易消息中提取商品名称
const extractProductName = (messageContent) => {
  if (!messageContent) return ''
  
  // 匹配模式："您有一个新的交易请求：商品 羽毛球拍，买家 林秋颜"
  // 或 "交易 羽毛球拍 状态已变更为 待确认，操作人：林秋颜"
  const productNameRegex = /商品\s+(.*?)[，。]/g
  const match = productNameRegex.exec(messageContent)
  if (match && match[1]) {
    return match[1]
  }
  
  return ''
}

// 从交易消息中提取商品价格
const extractProductPrice = (messageContent) => {
  if (!messageContent) return '99.00'
  
  // 这里暂时返回固定价格，实际项目中应从消息内容或API中获取
  // 示例：从消息中提取价格 "价格：¥793.85" 或类似格式
  const priceRegex = /¥([\d.]+)/g
  const match = priceRegex.exec(messageContent)
  if (match && match[1]) {
    return match[1]
  }
  
  return '793.85' // 暂时返回固定价格
}

// 从交易消息中提取交易状态
const extractTransactionStatus = (messageContent) => {
  if (!messageContent) return '未知状态'
  
  // 匹配模式："状态已变更为 待确认" 或 "交易状态：已确认"
  const statusRegex = /(状态已变更为|交易状态：)\s*(.*?)[，。]/g
  const match = statusRegex.exec(messageContent)
  if (match && match[2]) {
    return match[2]
  }
  
  // 检测特殊状态
  if (messageContent.includes('待确认')) {
    return '待确认'
  } else if (messageContent.includes('已确认')) {
    return '已确认'
  } else if (messageContent.includes('已完成')) {
    return '已完成'
  } else if (messageContent.includes('已取消')) {
    return '已取消'
  }
  
  return '未知状态'
}

// 从消息中提取交易ID
const extractTransactionId = (message) => {
  console.log('调试：消息对象结构', message);
  if (!message) {
    return null
  }
  
  // 从消息扩展字段中提取交易ID
  if (message.transactionId || message.transaction_id) {
    console.log('调试：提取到的交易ID', message.transactionId || message.transaction_id);
    return message.transactionId || message.transaction_id
  }
  
  // 尝试从content中解析交易ID（临时解决方案）
  if (message.content && message.content.includes('自行车')) {
    return 2; // 假设自行车交易的ID是2
  } else if (message.content && message.content.includes('羽毛球拍')) {
    return 1; // 假设羽毛球拍交易的ID是1
  }
  
  console.log('调试：未找到交易ID');
  return null
}

// 从商品分享消息中提取商品名称
const extractSharedProductName = (messageContent) => {
  if (!messageContent) return '未命名商品'
  
  console.log('提取商品名称，消息内容:', messageContent)
  
  // 尝试按固定格式提取
  const nameRegex = /商品名称:(.*?)[\n\r]/g
  let match = nameRegex.exec(messageContent)
  if (match && match[1]) {
    const name = match[1].trim()
    console.log('按格式提取到商品名称:', name)
    // 即使提取到空字符串，也返回默认值
    return name || '未命名商品'
  }
  
  // 尝试直接匹配商品名称（针对可能的旧格式或格式错误）
  const productNameMatch = messageContent.match(/商品分享:\s*(.*?)\s*\n/)
  if (productNameMatch && productNameMatch[1]) {
    const name = productNameMatch[1].trim()
    console.log('直接匹配到商品名称:', name)
    return name || '未命名商品'
  }
  
  // 尝试匹配所有非换行字符（作为最后的兜底）
  match = messageContent.match(/商品名称:(.*)/)
  if (match && match[1]) {
    const name = match[1].trim()
    console.log('兜底匹配到商品名称:', name)
    return name || '未命名商品'
  }
  
  // 尝试从商品链接中提取商品ID，作为最后的尝试
  const productIdMatch = messageContent.match(/\/product\/(\d+)/)
  if (productIdMatch && productIdMatch[1]) {
    const productId = productIdMatch[1]
    console.log('从链接提取到商品ID:', productId)
    return `商品ID: ${productId}`
  }
  
  console.log('未提取到商品名称')
  return '未命名商品'
}

// 从商品分享消息中提取商品价格
const extractSharedProductPrice = (messageContent) => {
  if (!messageContent) return '¥0.00'
  
  console.log('提取商品价格，消息内容:', messageContent)
  
  // 尝试按固定格式提取
  const priceRegex = /商品价格:(.*?)[\n\r]/g
  let match = priceRegex.exec(messageContent)
  if (match && match[1]) {
    let price = match[1].trim()
    // 确保价格带有¥符号
    if (!price.startsWith('¥')) {
      price = '¥' + price
    }
    console.log('按格式提取到商品价格:', price)
    return price
  }
  
  // 尝试匹配价格（针对可能的旧格式或格式错误）
  const priceMatch = messageContent.match(/¥(\d+\.\d+)/)
  if (priceMatch && priceMatch[0]) {
    console.log('直接匹配到商品价格:', priceMatch[0])
    return priceMatch[0]
  }
  
  console.log('未提取到商品价格')
  return '¥0.00'
}

// 从商品分享消息中提取商品链接
const extractSharedProductLink = (messageContent) => {
  if (!messageContent) return ''
  
  console.log('提取商品链接，消息内容:', messageContent)
  
  // 1. 按固定格式提取商品链接（优先级最高）
  const linkRegex = /商品链接:(.*?)[\n\r]/g
  const linkMatch = linkRegex.exec(messageContent)
  if (linkMatch && linkMatch[1]) {
    const link = linkMatch[1].trim()
    console.log('按格式提取到商品链接:', link)
    return link
  }
  
  // 2. 提取图片链接（用于显示商品图片）
  const imageRegex = /商品图片:(.*?)[\n\r]/g
  const imageMatch = imageRegex.exec(messageContent)
  if (imageMatch && imageMatch[1]) {
    console.log('按格式提取到图片链接:', imageMatch[1].trim())
  }
  
  // 3. 如果没有找到固定格式的链接，尝试从所有URL中选择最合适的
  const allUrls = messageContent.match(/https?:\/\/[^\s]+/g) || []
  console.log('找到所有URL:', allUrls)
  
  // 过滤掉图片URL，选择商品页面URL
  const nonImageUrls = allUrls.filter(url => {
    const lowerUrl = url.toLowerCase()
    return !lowerUrl.endsWith('.jpg') && 
           !lowerUrl.endsWith('.jpeg') && 
           !lowerUrl.endsWith('.png') && 
           !lowerUrl.endsWith('.gif') && 
           !lowerUrl.endsWith('.webp')
  })
  
  console.log('过滤后的非图片URL:', nonImageUrls)
  
  // 如果有非图片URL，返回第一个
  if (nonImageUrls.length > 0) {
    console.log('返回非图片URL:', nonImageUrls[0])
    return nonImageUrls[0]
  }
  
  // 如果没有非图片URL，返回第一个URL
  if (allUrls.length > 0) {
    console.log('没有非图片URL，返回第一个URL:', allUrls[0])
    return allUrls[0]
  }
  
  console.log('未提取到链接')
  return ''
}

// 从商品分享消息中提取商品图片
const extractSharedProductImage = (messageContent) => {
  if (!messageContent) return ''
  
  const imageRegex = /商品图片:(.*?)[\n\r]/g
  const match = imageRegex.exec(messageContent)
  return match && match[1] ? match[1].trim() : ''
}

// 处理弹窗关闭
const handleDialogClose = () => {
  showProductDetailDialog.value = false
  // 重置商品详情数据
  currentProductDetail.value = {
    name: '',
    price: '',
    image: '',
    description: '',
    category: '',
    createdAt: '',
    link: ''
  }
}

// 打开商品详情链接
const openProductDetailLink = () => {
  if (!currentProductDetail.value.link) {
    ElMessage.warning('商品链接无效')
    return
  }
  
  try {
    window.open(currentProductDetail.value.link, '_blank')
  } catch (error) {
    console.error('打开商品链接失败:', error)
    ElMessage.error('打开商品链接失败，请稍后重试')
  }
}

// 处理交易对话框关闭
const handleTransactionDialogClose = () => {
  showTransactionDialog.value = false
  resetTransactionForm()
}

// 重置交易表单
const resetTransactionForm = () => {
  if (transactionFormRef.value) {
    transactionFormRef.value.resetFields()
  }
  Object.assign(transactionForm, {
    productName: '',
    price: '',
    deliveryMethod: '',
    deliveryAddress: '',
    remark: ''
  })
}

// 提交交易
const submitTransaction = async () => {
  if (!transactionFormRef.value) return
  
  await transactionFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        await transactionApi.createTransaction(
          currentTransactionProduct.value.id,
          parseFloat(currentTransactionProduct.value.price.replace('¥', '')),
          transactionForm.deliveryMethod,
          transactionForm.deliveryAddress,
          transactionForm.remark
        )
        ElMessage.success('交易发起成功')
        showTransactionDialog.value = false
        resetTransactionForm()
      } catch (error) {
        console.error('发起交易失败:', error)
        ElMessage.error('发起交易失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    }
  })
}

// 去下单 - 显示交易对话框
const goToBuyProduct = (message) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!message || !message.content) {
    ElMessage.warning('商品信息不完整')
    return
  }
  
  // 提取商品信息
  const name = extractSharedProductName(message.content)
  const price = extractSharedProductPrice(message.content)
  const link = extractSharedProductLink(message.content)
  
  // 解析商品ID（从链接中提取）
  const productIdMatch = link.match(/\/product\/(\d+)/)
  const productId = productIdMatch ? productIdMatch[1] : ''
  
  // 设置当前交易商品信息
  currentTransactionProduct.value = {
    id: productId,
    name: name || '未命名商品',
    price: price || '¥0.00',
    link: link
  }
  
  // 设置交易表单初始值
  transactionForm.productName = name || '未命名商品'
  transactionForm.price = price || '¥0.00'
  
  // 显示交易对话框
  showTransactionDialog.value = true
}

// 查看共享商品
const viewSharedProduct = (message) => {
  if (!message || !message.content) {
    ElMessage.warning('商品信息不完整')
    return
  }
  
  console.log('查看商品，消息内容:', message.content)
  
  // 提取商品信息
  const name = extractSharedProductName(message.content)
  const price = extractSharedProductPrice(message.content)
  const image = extractSharedProductImage(message.content)
  const link = extractSharedProductLink(message.content)
  
  // 解析发布时间（简单示例，实际可能需要更复杂的解析）
  const createdAt = new Date().toLocaleString('zh-CN')
  
  // 设置商品详情
  currentProductDetail.value = {
    name: name || '未命名商品',
    price: price || '¥0.00',
    image: image,
    description: message.content.split('\n').find(line => line.includes('商品名称:')) ? 
      '商品分享信息' : message.content,
    category: '运动户外', // 默认分类，实际可以从商品信息中提取
    createdAt: createdAt,
    link: link
  }
  
  // 显示商品详情弹窗
  showProductDetailDialog.value = true
}

console.log('isMyMessage函数已定义')

// 过滤对话列表
const filteredConversations = computed(() => {
  if (!searchQuery.value) {
    return conversations.value
  }
  const query = searchQuery.value.toLowerCase()
  return conversations.value.filter(conversation => {
    return (
      conversation.user.username.toLowerCase().includes(query) ||
      conversation.lastMessage.toLowerCase().includes(query)
    )
  })
})

// 加载对话列表
const loadConversations = async () => {
  try {
    const conversationsData = await messageApi.getConversations()
    conversations.value = conversationsData.map(item => ({
      id: item.id,
      user: {
        id: item.user.id,
        username: item.user.username,
        avatar: item.user.avatar
      },
      lastMessage: item.lastMessage.content,
      lastMessageTime: item.lastMessageTime,
      unreadCount: item.unreadCount
    }))
    await messageStore.fetchUnreadCount()
  } catch (error) {
    console.error('获取对话列表失败:', error)
    ElMessage.error('获取对话列表失败')
  }
}

// 选择对话
const selectConversation = (conversation) => {
  selectedConversationId.value = conversation.id
  selectedConversation.value = conversation
  loadMessages(conversation.id)
  conversation.unreadCount = 0
}

// 加载对话消息
const loadMessages = async (conversationId) => {
  try {
    const messagesData = await messageApi.getConversationMessages(conversationId)
    currentMessages.value = messagesData
    await messageApi.markMessagesAsRead(conversationId)
    await messageStore.fetchUnreadCount()
    
    // 为交易消息添加商品图片
    await addProductImagesToMessages()
  } catch (error) {
    console.error('获取对话消息失败:', error)
    ElMessage.error('获取对话消息失败')
  }
  
  // 滚动到底部
  setTimeout(() => {
    if (messagesContainer.value) {
      // 确保元素可见且有正确的滚动高度
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      // 强制重绘
      messagesContainer.value.offsetHeight
      // 再次滚动到底部，确保生效
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  }, 100)
}

// 处理按键事件
const handleKeyDown = (event) => {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault()
    sendMessage()
  }
}

// 发送消息
const sendMessage = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!messageInput.value.trim() || !selectedConversationId.value) {
    return
  }
  
  try {
    const response = await messageApi.sendMessage(selectedConversationId.value, messageInput.value.trim())
    
    // 获取当前登录用户信息
    const savedUserInfo = localStorage.getItem('userInfo')
    const currentUser = savedUserInfo ? JSON.parse(savedUserInfo) : { id: 0, username: '当前用户' }
    
    // 添加到当前消息列表
    const newMessage = {
      id: response.id,
      senderId: currentUser.id, // 设置为当前用户的实际ID
      content: response.content,
      createdAt: response.createdAt
    }
    currentMessages.value.push(newMessage)
    
    // 更新对话的最后一条消息
    if (selectedConversation.value) {
      selectedConversation.value.lastMessage = response.content
      selectedConversation.value.lastMessageTime = response.createdAt
    }
    
    messageInput.value = ''
    
    // 滚动到底部
    setTimeout(() => {
      if (messagesContainer.value) {
        // 确保元素可见且有正确的滚动高度
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
        // 强制重绘
        messagesContainer.value.offsetHeight
        // 再次滚动到底部，确保生效
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }, 100)
    
    loadConversations()
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败')
  }
}

// 查看用户资料
const viewUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}

// 查看交易详情
const viewTransaction = (transactionId) => {
  if (!transactionId) {
    ElMessage.warning('无法获取交易ID')
    return
  }
  router.push(`/transaction/${transactionId}`)
}

// 删除对话
const deleteConversation = (conversationId) => {
  ElMessageBox.confirm('确定要删除这条对话吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = conversations.value.findIndex(c => c.id === conversationId)
    if (index > -1) {
      conversations.value.splice(index, 1)
      
      if (selectedConversationId.value === conversationId) {
        selectedConversationId.value = null
        selectedConversation.value = null
        currentMessages.value = []
      }
      
      ElMessage.success('对话已删除')
    }
  }).catch(() => {})
}

// 获取商品图片
const getProductImage = async (productName) => {
  // 如果商品图片已缓存，直接返回
  if (productImageCache[productName]) {
    return productImageCache[productName]
  }
  
  try {
    // 搜索商品
    const searchResult = await productStore.searchProducts(productName, null, 1, 1)
    
    if (searchResult && searchResult.list && searchResult.list.length > 0) {
      const product = searchResult.list[0]
      // 商品图片可以是product.image或product.images[0]
      const productImage = product.images && product.images.length > 0 ? product.images[0] : product.image || ''
      productImageCache[productName] = productImage
      return productImage
    }
  } catch (error) {
    console.error('获取商品图片失败:', error)
  }
  
  return ''
}

// 为交易消息添加商品图片
const addProductImagesToMessages = async () => {
  for (const message of currentMessages.value) {
    if (isTransactionMessage(message) && !message.productImage) {
      const productName = extractProductName(message.content)
      if (productName) {
        const productImage = await getProductImage(productName)
        message.productImage = productImage
      }
    }
  }
}

// 格式化时间
const formatTime = (timeString) => {
  const date = new Date(timeString)
  const now = new Date()
  const diffTime = Math.abs(now - date)
  const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    return `昨天 ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else if (diffDays < 7) {
    const days = ['日', '一', '二', '三', '四', '五', '六']
    return `星期${days[date.getDay()]} ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else {
    return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
  }
}

// 监听选中的对话变化
watch(selectedConversationId, (newVal) => {
  if (newVal) {
    const conversation = conversations.value.find(c => c.id === newVal)
    if (conversation) {
      selectConversation(conversation)
    }
  }
})

// 监听消息列表变化，自动滚动到底部
watch(currentMessages, () => {
  // 滚动到底部
  setTimeout(() => {
    if (messagesContainer.value) {
      // 确保元素可见且有正确的滚动高度
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      // 强制重绘
      messagesContainer.value.offsetHeight
      // 再次滚动到底部，确保生效
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  }, 100)
}, { deep: true })

// 生命周期
onMounted(async () => {
  loadConversations()
  
  // 如果用户已登录且WebSocket未连接，则连接WebSocket
  if (userStore.isLoggedIn && !webSocketStore.isConnected && userStore.token) {
    webSocketStore.connect(userStore.token)
  }
  
  // 处理URL参数，自动创建或选择与卖家的对话
  const { sellerId, sellerName } = route.query
  if (sellerId && sellerName) {
    const otherUserId = Number(sellerId)
    let existingConversation = conversations.value.find(conv => conv.user.id === otherUserId)
    
    if (!existingConversation) {
      existingConversation = {
        id: otherUserId,
        user: {
          id: otherUserId,
          username: sellerName
        },
        lastMessage: '',
        lastMessageTime: new Date().toISOString(),
        unreadCount: 0
      }
      conversations.value.unshift(existingConversation)
    }
    
    selectConversation(existingConversation)
  }
})
</script>

<style scoped>
/* 动画效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

/* 整体布局 */
.message-container {
  display: flex;
  height: calc(100vh - 80px);
  max-width: 1200px;
  margin: 0 auto;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  background: white;
}

/* 侧边栏 */
.sidebar {
  width: 360px;
  background: #f9fafb;
  border-right: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 侧边栏头部 */
.sidebar-header {
  padding: 24px;
  border-bottom: 1px solid #e5e7eb;
  background: white;
}

.sidebar-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 4px;
}

.sidebar-description {
  font-size: 14px;
  color: #6b7280;
}

/* 搜索框容器 */
.search-container {
  padding: 16px 24px 0 24px;
  position: relative;
}

/* 消息搜索框 */
.message-search {
  width: 100%;
  padding: 12px 16px 12px 44px;
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  color: #1f2937;
  transition: all 0.3s;
}

.message-search:focus {
  border-color: #ff7a00;
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.1);
}

/* 消息列表 */
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px;
}

/* 自定义滚动条 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: transparent;
}

.message-list::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}

/* 消息项容器 */
.message-item {
  display: flex;
  align-items: flex-start;
  padding: 12px 16px;
  border-radius: 12px;
  margin: 4px 8px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.message-item:hover {
  background: #f3f4f6;
}

.message-item.active {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-left: 4px solid #ff7a00;
}

/* 用户头像 */
.user-avatar {
  position: relative;
  margin-right: 12px;
  flex-shrink: 0;
  margin-top: 4px;
}

/* 在线状态指示器 */
.online-indicator {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #10b981;
  border: 2px solid white;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

/* 消息内容包装器 */
.message-content-wrapper {
  flex: 1;
  min-width: 0;
  margin-right: 12px;
}

/* 消息头部 */
.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

/* 用户名 */
.username {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 消息时间 */
.time {
  font-size: 12px;
  color: #9ca3af;
  flex-shrink: 0;
}

/* 最新消息 */
.last-message {
  font-size: 14px;
  color: #6b7280;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: 1.4;
}

/* 未读计数 */
.unread-count {
  background: #ff7a00;
  color: white;
  font-size: 12px;
  font-weight: 600;
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
  margin-top: 12px;
  flex-shrink: 0;
}

/* 聊天主区域 */
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  height: 100%;
}

/* 聊天容器 */
.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
  height: 100%;
}

/* 聊天头部 */
.chat-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: white;
}

/* 聊天用户信息 */
.chat-user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 聊天用户名 */
.chat-username {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

/* 用户状态 */
.user-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #6b7280;
}

/* 状态圆点 */
.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
}

/* 聊天操作按钮 */
.chat-actions {
  display: flex;
  gap: 12px;
}

/* 操作图标按钮 */
.action-btn {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: white;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn:hover {
  background: #f3f4f6;
  color: #ff7a00;
  transform: translateY(-2px);
}

/* 聊天消息区域 */
.chat-messages {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: #f9fafb;
  display: flex;
  flex-direction: column;
}

/* 自定义滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}

/* 消息容器 */
.message {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-start;
  animation: fadeInUp 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 对方消息 - 左侧 */
.message.other-message {
  justify-content: flex-start;
}

/* 自己消息 - 右侧 */
.message.my-message {
  justify-content: flex-end;
}

/* 消息头像 - 确保显示 */
.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin: 4px 12px 0 12px;
  align-self: flex-start;
  flex-shrink: 0;
  border: 2px solid #e5e7eb;
  background: white;
  z-index: 10;
  display: block !important;
}

/* 自定义头像样式 */
.custom-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border: 2px solid #e5e7eb;
  border-radius: 50%;
  overflow: hidden;
}

/* 头像图片样式 */
.avatar-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

/* 头像占位符样式 */
.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f3f4f6;
  color: #6b7280;
  font-size: 16px;
  font-weight: 600;
}

.avatar-placeholder span {
  font-size: 14px;
  font-weight: 600;
  color: #4b5563;
}

/* 头像图标样式 */
.avatar-placeholder el-icon {
  font-size: 16px;
  color: #ff7a00;
}

/* 消息内容 */
.message-content {
  max-width: 70%;
  position: relative;
  border-radius: 18px;
  padding: 12px 16px;
  font-size: 15px;
  line-height: 1.5;
  word-wrap: break-word;
}

/* 对方消息气泡 */
.message.other-message .message-content {
  background: white;
  color: #1f2937;
  border: 1px solid #e5e7eb;
  border-bottom-left-radius: 4px;
  transition: all 0.3s;
}

.message.other-message .message-content:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 自己消息气泡 */
.message.my-message .message-content {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-bottom-right-radius: 4px;
  transition: all 0.3s;
}

.message.my-message .message-content:hover {
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

/* 消息文本 */
.message-text {
  word-wrap: break-word;
  margin-bottom: 4px;
}

/* 消息时间 */
.message-time {
  font-size: 11px;
  opacity: 0.7;
}
/* 消息时间 */
.message.other-message .message-time {
  color: #9ca3af;
  text-align: left;
}

.message.my-message .message-time {
  color: rgba(255, 255, 255, 0.8);
  text-align: right;
}

/* 交易消息样式 */
.transaction-message-wrapper {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin: 0 12px;
  width: 100%;
}

.transaction-message-content {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 16px;
  width: fit-content;
  max-width: 80%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.transaction-message-content:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.transaction-header {
  margin-bottom: 12px;
}

.transaction-title {
  font-size: 14px;
  color: #6b7280;
  margin-bottom: 4px;
  font-weight: 500;
}

.transaction-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  background: white;
  border: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 24px;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 15px;
  color: #1f2937;
  font-weight: 500;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-price {
  font-size: 18px;
  color: #ef4444;
  font-weight: 600;
}

.transaction-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.transaction-actions .el-button {
  padding: 6px 16px;
  font-size: 14px;
  border-radius: 6px;
}

/* 商品分享消息样式 */
.product-share-message-wrapper {
  display: flex;
  flex-direction: column;
  margin: 0 12px;
  width: 100%;
}

/* 对方消息 - 左侧 */
.product-share-message-wrapper.other-message {
  align-items: flex-start;
}

/* 自己消息 - 右侧 */
.product-share-message-wrapper.my-message {
  align-items: flex-end;
}

.product-share-message-content {
  background: white;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 12px;
  width: fit-content;
  max-width: 90%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
}

/* 自己消息样式 */
.product-share-message-wrapper.my-message .product-share-message-content {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-color: #ff7a00;
}

.product-share-message-wrapper.my-message .product-card {
  background: rgba(255, 255, 255, 0.95);
}

.product-share-message-content:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.product-card {
  display: flex;
  gap: 12px;
  background: #fafafa;
  border-radius: 8px;
  overflow: hidden;
}

.product-card-image { width: 100px; height: 100px; flex-shrink: 0; background: white; border: 1px solid #e5e7eb; overflow: hidden; position: relative; }

/* 确保图片和占位符正确显示 */
.product-card-image .image-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
  z-index: 1;
}

.product-card-image .product-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
  z-index: 2;
}

.product-card-image .product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border: none;
  border-radius: 0;
  background: transparent;
  padding: 0;
  margin: 0;
}

.product-card-info {
  flex: 1;
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-card-title {
  font-size: 14px;
  color: #1f2937;
  font-weight: 500;
  line-height: 1.4;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-card-price {
  font-size: 20px;
  color: #ff7a00;
  font-weight: 700;
  margin-bottom: 12px;
}

/* 自己消息的价格颜色 */
.product-share-message-wrapper.my-message .product-card-price {
  color: #ff7a00;
}

.product-card-actions {
  display: flex;
  gap: 8px;
}

.product-card-actions .el-button {
  padding: 6px 12px;
  font-size: 13px;
  border-radius: 6px;
}

.product-card-actions .el-button[type="info"] {
  background: #f0f9ff;
  color: #0369a1;
  border: 1px solid #bae6fd;
}

.product-card-actions .el-button[type="info"]:hover {
  background: #e0f2fe;
}

.product-card-actions .el-button[type="primary"] {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
}

.product-card-actions .el-button[type="primary"]:hover {
  background: linear-gradient(135deg, #e66a00 0%, #ff8c1a 100%);
}

/* 交易卡片特定样式 */
.transaction-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  transition: all 0.3s ease;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  background-color: white;
}

.transaction-card:hover {
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
  border-color: #ff7a00;
}

/* 商品卡片描述样式 */
.product-card-desc {
  font-size: 13px;
  color: #475569;
  margin-bottom: 16px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  font-weight: 500;
}

/* 交易卡片操作按钮样式 */
.transaction-actions {
  display: flex;
  gap: 12px;
  justify-content: space-between;
}

.transaction-actions .el-button {
  flex: 1;
  padding: 8px 16px;
  font-size: 14px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.transaction-actions .el-button[type="info"] {
  background: #f1f5f9;
  color: #334155;
  border: 1px solid #cbd5e1;
}

.transaction-actions .el-button[type="info"]:hover {
  background: #e2e8f0;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.transaction-actions .el-button[type="primary"] {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}



/* 商品图片样式优化 */
.product-card-image .product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

/* 商品卡片标题样式优化 */
.product-card-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 6px;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 商品卡片价格样式优化 */
.product-card-price {
  font-size: 20px;
  font-weight: 700;
  color: #ff7a00;
  margin-bottom: 8px;
  line-height: 1;
}

/* 商品详情弹窗样式 */
.product-detail-dialog {
  padding: 20px 0;
}

.product-detail-dialog .product-name {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 16px;
}

.product-detail-dialog .product-price {
  font-size: 32px;
  font-weight: 800;
  color: #ef4444;
  margin-bottom: 24px;
}

.product-detail-dialog .product-basic-info {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid #e5e7eb;
}

.product-image-container {
  position: relative;
  width: 200px;
  height: 200px;
  border-radius: 8px;
  overflow: hidden;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
}

.product-image-container .image-placeholder {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
  z-index: 1;
}

.product-detail-dialog .product-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  z-index: 2;
}

.product-detail-dialog .basic-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
  justify-content: center;
}

.product-detail-dialog .info-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-detail-dialog .info-item .label {
  font-size: 16px;
  font-weight: 500;
  color: #6b7280;
  min-width: 80px;
}

.product-detail-dialog .info-item .el-tag {
  font-size: 14px;
  padding: 6px 12px;
}

.product-detail-dialog .product-description-section {
  margin-bottom: 24px;
}

.product-detail-dialog .product-description-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 12px;
}

.product-detail-dialog .product-description {
  font-size: 16px;
  line-height: 1.6;
  color: #4b5563;
  white-space: pre-wrap;
  background: #f9fafb;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

/* 输入区域 */
.chat-input {
  padding: 20px 24px;
  border-top: 1px solid #e5e7eb;
  background: white;
}

/* 输入框容器 */
.input-container {
  display: flex;
  align-items: flex-end;
  gap: 12px;
}

/* 消息输入框 */
.message-input {
  flex: 1;
  min-height: 44px;
  max-height: 120px;
  padding: 12px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  background: #f9fafb;
  font-size: 15px;
  color: #1f2937;
  line-height: 1.5;
  resize: none;
  transition: all 0.3s;
}

.message-input:focus {
  background: white;
  border-color: #ff7a00;
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.1);
}

/* 发送按钮 */
.send-btn {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: #ff7a00;
  color: white;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  background: #4338ca;
  transform: translateY(-2px);
}

.send-btn:disabled {
  background: #d1d5db;
  cursor: not-allowed;
}

/* 发送按钮图标 */
.send-icon {
  font-size: 20px;
  transition: transform 0.3s;
}

.send-btn:hover:not(:disabled) .send-icon {
  transform: rotate(15deg);
}

/* 空聊天状态 */
.empty-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  text-align: center;
  background: #f9fafb;
}

/* 空状态图标 */
.empty-chat-icon {
  font-size: 64px;
  color: #d1d5db;
  margin-bottom: 24px;
  opacity: 0.5;
}

/* 空状态标题 */
.empty-chat-title {
  font-size: 20px;
  color: #6b7280;
  margin-bottom: 12px;
  font-weight: 600;
}

/* 空状态描述 */
.empty-chat-desc {
  font-size: 15px;
  color: #9ca3af;
  max-width: 400px;
  line-height: 1.6;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .message-container {
    height: 100vh;
    flex-direction: column;
  }
  
  .sidebar {
    width: 100%;
    position: absolute;
    z-index: 100;
    height: 100%;
    transform: translateX(-100%);
  }
  
  .sidebar.show {
    transform: translateX(0);
  }
  
  .chat-area {
    width: 100%;
  }
  
  .message-content {
    max-width: 85%;
  }
  
  .chat-input {
    padding: 16px;
  }
  
  .action-btn {
    width: 44px;
    height: 44px;
  }
  
  .send-btn {
    width: 48px;
    height: 48px;
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .sidebar {
    width: 300px;
  }
  
  .message-content {
    max-width: 75%;
  }
}

@media (min-width: 1025px) {
  .chat-messages {
    padding: 32px;
  }
  
  .chat-input {
    padding: 24px 32px;
  }
}
</style>