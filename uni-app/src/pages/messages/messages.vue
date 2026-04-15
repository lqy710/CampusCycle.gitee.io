<template>
  <view class="messages-page">
    <view class="page-header">
      <text class="page-title">消息</text>
    </view>

    <view class="search-container">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <input
          v-model="searchQuery"
          placeholder="搜索消息"
          class="search-input"
        />
      </view>
    </view>

    <scroll-view class="message-list" scroll-y>
      <view
        v-for="conversation in filteredConversations"
        :key="conversation.id"
        class="conversation-card"
        @click="goToChat(conversation)"
      >
        <view class="avatar-wrapper">
          <view class="avatar-container">
            <image
              v-if="conversation.user.avatar"
              :src="getUserAvatar(conversation.user.avatar)"
              class="avatar-image"
              @error="() => { conversation.user.avatar = null }"
            />
            <view v-else class="avatar-placeholder">
              {{ conversation.user.username ? conversation.user.username.charAt(0).toUpperCase() : 'U' }}
            </view>
          </view>
          <view
            class="online-dot"
            :class="{ online: isUserOnline(conversation.user.id) }"
          ></view>
        </view>

        <view class="conversation-content">
          <view class="conversation-header">
            <text class="username">{{ conversation.user.username }}</text>
            <text class="time">{{ formatTime(conversation.lastMessageTime) }}</text>
          </view>
          <view class="conversation-preview">
            <text class="last-message">
              {{ isImageMessage({ content: conversation.lastMessage }) ? '[图片]' :
                 isFileMessage({ content: conversation.lastMessage }) ? '[文件]' :
                 isVoiceMessage({ content: conversation.lastMessage }) ? '[语音]' :
                 conversation.lastMessage }}
            </text>
            <view v-if="conversation.unreadCount > 0" class="unread-badge">
              {{ conversation.unreadCount > 99 ? '99+' : conversation.unreadCount }}
            </view>
          </view>
        </view>
      </view>

      <view v-if="filteredConversations.length === 0" class="empty-state">
        <text class="empty-icon">💬</text>
        <text class="empty-text">暂无消息</text>
      </view>
    </scroll-view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import { getMessages } from '../../api/messages'

const userStore = useUserStore()

const conversations = ref([])
const searchQuery = ref('')
const onlineStatus = ref(new Map())

const filteredConversations = computed(() => {
  if (!searchQuery.value) return conversations.value
  const query = searchQuery.value.toLowerCase()
  return conversations.value.filter(conv =>
    conv.user.username.toLowerCase().includes(query) ||
    conv.lastMessage.toLowerCase().includes(query)
  )
})

const isImageMessage = (message) => message.content?.startsWith('[图片]')
const isFileMessage = (message) => message.content?.startsWith('[文件]')
const isVoiceMessage = (message) => message.content?.startsWith('[语音]')

const isUserOnline = (userId) => onlineStatus.value.get(userId) || false

// 处理用户头像的方法
const getUserAvatar = (avatar) => {
  if (!avatar) return ''
  
  let avatarUrl = avatar
  
  if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
    avatarUrl = avatarUrl.replace('http://localhost:8880', 'http://localhost:8083')
    if (!avatarUrl.startsWith('/')) {
      avatarUrl = '/' + avatarUrl
    }
    // 确保使用完整的 URL，添加域名前缀
    if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
      avatarUrl = 'http://localhost:8083' + avatarUrl
    }
  }
  
  return avatarUrl
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}

const goToChat = (conversation) => {
  uni.navigateTo({
    url: `/pages/chat/chat?conversationId=${conversation.id}&userId=${conversation.user.id}&username=${encodeURIComponent(conversation.user.username)}&avatar=${encodeURIComponent(conversation.user.avatar || '')}`
  })
}

const loadConversations = async () => {
  if (!userStore.isLoggedIn) {
    conversations.value = []
    return
  }

  try {
    uni.showLoading({ title: '加载中...' })
    const response = await getMessages()
    
    // 确保数据格式与UI结构匹配
    conversations.value = response.map(item => ({
      id: item.id,
      user: item.user,
      lastMessage: item.lastMessage?.content || '',
      lastMessageTime: item.lastMessageTime || new Date().toISOString(),
      unreadCount: item.unreadCount || 0
    }))
  } catch (error) {
    console.error('加载会话失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

onShow(() => {
  loadConversations()
})
</script>

<style scoped>
.messages-page {
  min-height: 100vh;
  background: #F5F5F5;
}

.page-header {
  padding: 20rpx 32rpx 16rpx;
  background: white;
  border-bottom: 1rpx solid #E5E7EB;
}

.page-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
}

.search-container {
  padding: 0 32rpx 16rpx;
  background: white;
}

.search-box {
  display: flex;
  align-items: center;
  background: #F3F4F6;
  border-radius: 24rpx;
  padding: 12rpx 20rpx;
}

.search-icon {
  font-size: 24rpx;
  margin-right: 12rpx;
}

.search-input {
  flex: 1;
  font-size: 26rpx;
  color: #1a1a1a;
}

.message-list {
  padding: 8rpx 0;
}

.conversation-card {
  display: flex;
  align-items: center;
  padding: 20rpx 32rpx;
  background: white;
  margin-bottom: 8rpx;
  border-radius: 16rpx;
  margin: 8rpx 16rpx;
  transition: all 0.2s ease;
}

.conversation-card:active {
  background: #F9FAFB;
  transform: scale(0.98);
}

.avatar-wrapper {
  position: relative;
  margin-right: 20rpx;
  flex-shrink: 0;
}

.avatar-container {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 32rpx;
  font-weight: 600;
  color: white;
  text-transform: uppercase;
}

.online-dot {
  position: absolute;
  bottom: 2rpx;
  right: 2rpx;
  width: 18rpx;
  height: 18rpx;
  border-radius: 50%;
  border: 3rpx solid white;
  background: #9CA3AF;
}

.online-dot.online {
  background: #10B981;
}

.conversation-content {
  flex: 1;
  min-width: 0;
}

.conversation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6rpx;
}

.username {
  font-size: 30rpx;
  font-weight: 600;
  color: #1a1a1a;
}

.time {
  font-size: 22rpx;
  color: #9CA3AF;
  flex-shrink: 0;
}

.conversation-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.last-message {
  font-size: 26rpx;
  color: #6B7280;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 12rpx;
}

.unread-badge {
  background: #FF7A00;
  color: white;
  font-size: 20rpx;
  font-weight: 600;
  min-width: 32rpx;
  height: 32rpx;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  margin-top: 50rpx;
}

.empty-icon {
  font-size: 70rpx;
  margin-bottom: 20rpx;
  opacity: 0.4;
}

.empty-text {
  font-size: 26rpx;
  color: #9CA3AF;
}
</style>
