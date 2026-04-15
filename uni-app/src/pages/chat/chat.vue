<template>
  <view class="chat-page">
    <view class="chat-header">
      <view class="back-btn" @click="goBack">
        <text class="back-icon">←</text>
      </view>
      <view class="header-user-info">
        <text class="header-username">{{ chatUser.username }}</text>
        <view class="user-status">
          <view class="status-dot" :class="{ online: isOnline }"></view>
          <text class="status-text">{{ isOnline ? '在线' : '离线' }}</text>
        </view>
      </view>
      <view class="header-actions">
        <view class="action-btn" @click="viewProfile">
          <text>👤</text>
        </view>
        <view class="action-btn" @click="showMoreOptions">
          <text>⋯</text>
        </view>
      </view>
    </view>

    <scroll-view
      class="messages-container"
      scroll-y
      :scroll-top="scrollTop"
      @scrolltoupper="loadMoreMessages"
    >
      <view
        v-for="message in messages"
        :key="message.id"
        :class="['message-item', isMyMessage(message) ? 'my-message' : 'other-message']"
      >
        <template v-if="!isMyMessage(message)">
          <view class="message-avatar">
            <image
              v-if="chatUser.avatar"
              :src="getUserAvatar(chatUser.avatar)"
              class="avatar-img"
              @error="chatUser.avatar = null"
            />
            <view v-else class="avatar-placeholder">
              {{ chatUser.username ? chatUser.username.charAt(0).toUpperCase() : 'U' }}
            </view>
          </view>
          <view class="message-body">
            <view class="message-bubble other-bubble">
              <view v-if="isImageMessage(message)" class="image-message" @click="previewImage(message.content)">
                <image :src="extractImageUrl(message.content)" class="message-image" mode="aspectFill" />
              </view>
              <text v-else-if="isFileMessage(message)" class="file-card" @click="downloadFile(message)">
                <text class="file-icon">📄</text>
                <text class="file-info">{{ extractFileName(message.content) }}</text>
              </text>
              <text v-else-if="isVoiceMessage(message)" class="voice-card" @click="playVoice(message)">
                <text class="voice-icon">🎤</text>
                <text class="voice-duration">{{ extractVoiceDuration(message.content) }}</text>
              </text>
              <text v-else>{{ message.content }}</text>
            </view>
            <text class="message-time">{{ formatTime(message.createdAt) }}</text>
          </view>
        </template>

        <template v-else>
          <view class="message-body">
            <view class="message-bubble my-bubble">
              <view v-if="isImageMessage(message)" class="image-message" @click="previewImage(message.content)">
                <image :src="extractImageUrl(message.content)" class="message-image" mode="aspectFill" />
              </view>
              <text v-else-if="isFileMessage(message)" class="file-card" @click="downloadFile(message)">
                <text class="file-icon">📄</text>
                <text class="file-info">{{ extractFileName(message.content) }}</text>
              </text>
              <text v-else-if="isVoiceMessage(message)" class="voice-card" @click="playVoice(message)">
                <text class="voice-icon">🎤</text>
                <text class="voice-duration">{{ extractVoiceDuration(message.content) }}</text>
              </text>
              <text v-else>{{ message.content }}</text>
            </view>
            <text class="message-time">{{ formatTime(message.createdAt) }}</text>
          </view>
          <view class="message-avatar">
            <image
              v-if="currentUser.avatar"
              :src="getUserAvatar(currentUser.avatar)"
              class="avatar-img"
              @error="handleAvatarError"
            />
            <view v-else class="avatar-placeholder">
              {{ currentUser.username ? currentUser.username.charAt(0).toUpperCase() : 'U' }}
            </view>
          </view>
        </template>
      </view>
    </scroll-view>

    <view class="input-container">
      <view v-if="showEmojiPanel" class="emoji-panel">
        <scroll-view scroll-y class="emoji-scroll">
          <view class="emoji-grid">
            <text
              v-for="emoji in emojis"
              :key="emoji"
              class="emoji-item"
              @click="insertEmoji(emoji)"
            >
              {{ emoji }}
            </text>
          </view>
        </scroll-view>
      </view>

      <view class="input-area">
        <view class="input-toolbar">
          <view class="toolbar-btn" @click="toggleEmojiPanel">
            <text class="toolbar-icon">😊</text>
          </view>
          <view class="toolbar-btn" @click="selectImage">
            <text class="toolbar-icon">🖼️</text>
          </view>
          <view class="toolbar-btn" @click="selectFile">
            <text class="toolbar-icon">📄</text>
          </view>
          <view class="toolbar-btn" @click="toggleVoiceMode">
            <text class="toolbar-icon">{{ isVoiceMode ? '⌨️' : '🎤' }}</text>
          </view>
        </view>

        <view class="input-row">
          <textarea
            v-if="!isVoiceMode"
            v-model="inputText"
            class="message-input"
            placeholder="输入消息..."
            :auto-height="true"
            :show-confirm-bar="false"
            adjust-position
          />
          <view
            v-else
            class="voice-input-btn"
            :class="{ recording: isRecording }"
            @touchstart="startRecord"
            @touchend="stopRecord"
            @touchcancel="cancelRecord"
          >
            <text>{{ isRecording ? '松开发送' : '按住说话' }}</text>
          </view>
          <button
            v-if="!isVoiceMode"
            class="send-btn"
            :class="{ active: inputText.trim() }"
            :disabled="!inputText.trim()"
            @click="sendMessage"
          >
            <text>发送</text>
          </button>
        </view>
      </view>
    </view>

    <view v-if="showImageViewer" class="image-viewer" @click="closeImageViewer">
      <image :src="previewImageUrl" class="viewer-image" mode="aspectFit" />
    </view>

    <!-- 录音时长指示器 -->
    <view v-if="isRecording" class="recording-indicator">
      <view class="recording-circle">
        <view class="recording-dot"></view>
      </view>
      <view class="recording-text">
        <text>录音中</text>
        <text class="recording-time">{{ recordTime }}″</text>
      </view>
      <view class="recording-tip">
        <text>松开发送</text>
        <text class="recording-cancel">上滑取消</text>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import { getChatHistory, sendMessage as sendMessageAPI } from '../../api/messages'

const userStore = useUserStore()

const conversationId = ref('')
const chatUser = ref({
  id: '',
  username: '',
  avatar: ''
})
const messages = ref([])
const inputText = ref('')
const scrollTop = ref(0)
const showEmojiPanel = ref(false)
const showImageViewer = ref(false)
const previewImageUrl = ref('')
const isOnline = ref(false)
const isRecording = ref(false)
const isVoiceMode = ref(false)
const recordTime = ref(0)
let recordTimer = null

const currentUser = computed(() => userStore.userInfo || { id: '', username: '未登录', avatar: '' })

// 处理自己头像加载失败
const handleAvatarError = () => {
  if (userStore.userInfo) {
    userStore.userInfo.avatar = null
    uni.setStorageSync('userInfo', JSON.stringify(userStore.userInfo))
  }
}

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

const emojis = ref([
  '😀', '😃', '😄', '😁', '😆', '😅', '😂', '🤣',
  '😊', '😇', '🙂', '🙃', '😉', '😌', '😍', '🥰',
  '😘', '😗', '😙', '😚', '😋', '😛', '😝', '😜',
  '🤪', '🤨', '🧐', '🤓', '😎', '🤩', '🥳', '😏',
  '😒', '😞', '😔', '😟', '😕', '🙁', '☹️', '😣',
  '😖', '😫', '😩', '🥺', '😢', '😭', '😤', '😠',
  '😡', '🤬', '🤯', '😳', '🥵', '🥶', '😱', '😨',
  '😰', '😥', '😓', '🤗', '🤔', '🤭', '🤫', '🤥',
  '👍', '👎', '👏', '🙌', '🤝', '💪', '✌️', '🤞',
  '❤️', '💛', '💚', '💙', '💜', '🖤', '💔', '💕'
])

onLoad((options) => {
  conversationId.value = options.conversationId
  chatUser.value = {
    id: options.userId,
    username: decodeURIComponent(options.username || ''),
    avatar: decodeURIComponent(options.avatar || '')
  }
  loadMessages()
})

const isMyMessage = (message) => {
  return message.senderId === currentUser.value.id || message.senderName === currentUser.value.username
}

const isImageMessage = (message) => message.content?.startsWith('[图片]')
const isFileMessage = (message) => message.content?.startsWith('[文件]')
const isVoiceMessage = (message) => message.content?.startsWith('[语音]')

const extractImageUrl = (content) => content?.replace('[图片]', '')
const extractFileName = (content) => content?.replace('[文件]', '').split('|')[0] || '未知文件'
const extractVoiceDuration = (content) => content?.replace('[语音]', '').split('|')[1] || '0"'

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`

  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const loadMessages = async () => {
  try {
    uni.showLoading({ title: '加载中...' })
    const response = await getChatHistory(chatUser.value.id)
    
    messages.value = response.map(item => ({
      id: item.id,
      content: item.content || '',
      senderId: item.senderId || currentUser.value.id,
      senderName: item.senderName || currentUser.value.username,
      createdAt: item.createdAt || new Date().toISOString()
    }))

    await nextTick()
    scrollToBottom()
  } catch (error) {
    console.error('加载消息失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

const loadMoreMessages = () => {
  uni.showToast({ title: '没有更多消息了', icon: 'none' })
}

const scrollToBottom = () => {
  scrollTop.value = 999999
}

const sendMessage = async () => {
  if (!inputText.value.trim()) return

  try {
    uni.showLoading({ title: '发送中...' })
    
    // 发送消息到后端
    await sendMessageAPI(chatUser.value.id, inputText.value.trim())
    
    // 本地添加消息
    const newMessage = {
      id: Date.now(),
      content: inputText.value.trim(),
      senderId: currentUser.value.id,
      senderName: currentUser.value.username,
      createdAt: new Date().toISOString()
    }

    messages.value.push(newMessage)
    inputText.value = ''
    showEmojiPanel.value = false

    await nextTick()
    scrollToBottom()
    
    uni.hideLoading()
  } catch (error) {
    console.error('发送消息失败:', error)
    uni.showToast({ title: '发送失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

const toggleEmojiPanel = () => {
  showEmojiPanel.value = !showEmojiPanel.value
}

const insertEmoji = (emoji) => {
  inputText.value += emoji
}

const selectImage = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      try {
        // 这里可以添加图片上传逻辑
        const imageUrl = res.tempFilePaths[0]
        const content = `[图片]${imageUrl}`
        
        // 发送消息到后端
        await sendMessageAPI(chatUser.value.id, content)
        
        // 本地添加消息
        const newMessage = {
          id: Date.now(),
          content: content,
          senderId: currentUser.value.id,
          senderName: currentUser.value.username,
          createdAt: new Date().toISOString()
        }
        messages.value.push(newMessage)
        await nextTick()
        scrollToBottom()
      } catch (error) {
        console.error('发送图片失败:', error)
        uni.showToast({ title: '发送失败', icon: 'none' })
      }
    }
  })
}

const selectFile = () => {
  uni.chooseMessageFile({
    count: 1,
    type: 'file',
    success: async (res) => {
      try {
        const file = res.tempFiles[0]
        const content = `[文件]${file.name}|${(file.size / 1024).toFixed(2)}KB`
        
        // 发送消息到后端
        await sendMessageAPI(chatUser.value.id, content)
        
        // 本地添加消息
        const newMessage = {
          id: Date.now(),
          content: content,
          senderId: currentUser.value.id,
          senderName: currentUser.value.username,
          createdAt: new Date().toISOString()
        }
        messages.value.push(newMessage)
        await nextTick()
        scrollToBottom()
      } catch (error) {
        console.error('发送文件失败:', error)
        uni.showToast({ title: '发送失败', icon: 'none' })
      }
    }
  })
}

const toggleVoiceMode = () => {
  isVoiceMode.value = !isVoiceMode.value
  if (isVoiceMode.value) {
    showEmojiPanel.value = false
  }
}

const startRecord = () => {
  isRecording.value = true
  recordTime.value = 0
  
  recordTimer = setInterval(() => {
    recordTime.value++
    if (recordTime.value >= 60) {
      stopRecord()
    }
  }, 1000)
}

const stopRecord = async () => {
  if (!isRecording.value) return
  
  clearInterval(recordTimer)
  recordTimer = null
  isRecording.value = false
  
  uni.hideToast()
  
  if (recordTime.value < 1) {
    uni.showToast({ title: '录音时间太短', icon: 'none' })
    return
  }
  
  try {
    const content = `[语音]voice.mp3|${recordTime.value}"`
    
    await sendMessageAPI(chatUser.value.id, content)
    
    const newMessage = {
      id: Date.now(),
      content: content,
      senderId: currentUser.value.id,
      senderName: currentUser.value.username,
      createdAt: new Date().toISOString()
    }
    messages.value.push(newMessage)
    await nextTick()
    scrollToBottom()
    
    uni.showToast({ title: '发送成功', icon: 'success' })
  } catch (error) {
    console.error('发送语音失败:', error)
    uni.showToast({ title: '发送失败', icon: 'none' })
  }
  
  recordTime.value = 0
}

const cancelRecord = () => {
  clearInterval(recordTimer)
  recordTimer = null
  isRecording.value = false
  recordTime.value = 0
  uni.hideToast()
  uni.showToast({ title: '已取消', icon: 'none' })
}

const playVoice = (message) => {
  uni.showToast({ title: '播放语音', icon: 'none' })
}

const downloadFile = (message) => {
  uni.showToast({ title: '下载文件', icon: 'none' })
}

const previewImage = (content) => {
  previewImageUrl.value = extractImageUrl(content)
  showImageViewer.value = true
}

const closeImageViewer = () => {
  showImageViewer.value = false
}

const goBack = () => {
  uni.navigateBack()
}

const viewProfile = () => {
  uni.showToast({ title: '查看用户资料', icon: 'none' })
}

const showMoreOptions = () => {
  uni.showActionSheet({
    itemList: ['清空聊天记录', '举报用户', '加入黑名单'],
    success: (res) => {
      const actions = ['清空聊天记录', '举报用户', '加入黑名单']
      uni.showToast({ title: actions[res.tapIndex], icon: 'none' })
    }
  })
}
</script>

<style scoped>
/* 录音时长指示器 */
.recording-indicator {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 40rpx;
  border-radius: 20rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20rpx;
  z-index: 9999;
  min-width: 200rpx;
}

.recording-circle {
  width: 80rpx;
  height: 80rpx;
  border-radius: 50%;
  background: #ef4444;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: pulse 1.5s infinite;
}

.recording-dot {
  width: 20rpx;
  height: 20rpx;
  border-radius: 50%;
  background: white;
}

.recording-text {
  font-size: 32rpx;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.recording-time {
  font-size: 40rpx;
  font-weight: 600;
  color: #ef4444;
}

.recording-tip {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  text-align: center;
  line-height: 1.5;
}

.recording-cancel {
  color: #9ca3af;
  margin-top: 8rpx;
  display: block;
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F5F5F5;
}

.chat-header {
  display: flex;
  align-items: center;
  padding: 20rpx 32rpx;
  background: white;
  border-bottom: 1rpx solid #E5E7EB;
  padding-top: calc(20rpx + var(--status-bar-height, 0));
  box-shadow: 0 1rpx 8rpx rgba(0, 0, 0, 0.05);
}

.back-btn {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12rpx;
  border-radius: 50%;
}

.back-btn:active {
  background: #F3F4F6;
}

.back-icon {
  font-size: 36rpx;
  color: #1A1A1A;
}

.header-user-info {
  flex: 1;
}

.header-username {
  font-size: 30rpx;
  font-weight: 600;
  color: #1A1A1A;
  display: block;
  margin-bottom: 4rpx;
}

.user-status {
  display: flex;
  align-items: center;
}

.status-dot {
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #9CA3AF;
  margin-right: 6rpx;
}

.status-dot.online {
  background: #10B981;
}

.status-text {
  font-size: 22rpx;
  color: #9CA3AF;
}

.header-actions {
  display: flex;
  gap: 12rpx;
}

.action-btn {
  width: 56rpx;
  height: 56rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  border-radius: 50%;
}

.action-btn:active {
  background: #F3F4F6;
}

.messages-container {
  flex: 1;
  padding: 20rpx 24rpx;
  overflow-y: auto;
  box-sizing: border-box;
}

.message-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 24rpx;
  width: 100%;
  box-sizing: border-box;
  padding: 0;
}

.my-message {
  justify-content: flex-end;
}

.other-message {
  justify-content: flex-start;
}

.message-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  overflow: hidden;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
  z-index: 1;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  font-size: 24rpx;
  font-weight: 600;
  color: white;
  text-transform: uppercase;
}

.message-body {
  max-width: 70%;
  margin: 0 12rpx;
}

.my-message .message-body {
  margin: 0 12rpx 0 0;
}

.other-message .message-body {
  margin: 0 0 0 12rpx;
}

.message-bubble {
  padding: 16rpx 20rpx;
  border-radius: 16rpx;
  word-wrap: break-word;
  display: inline-block;
  box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.05);
}

.other-bubble {
  background: white;
  color: #1A1A1A;
  border-bottom-left-radius: 4rpx;
}

.my-bubble {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border-bottom-right-radius: 4rpx;
}

.message-time {
  display: block;
  font-size: 20rpx;
  color: #9CA3AF;
  margin-top: 6rpx;
  text-align: left;
}

.my-message .message-time {
  text-align: right;
}

.image-message {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  border-radius: 12rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
}

.my-message .image-message {
  align-items: flex-end;
}

.message-image {
  width: 300rpx;
  height: 225rpx;
  border-radius: 12rpx;
  object-fit: cover;
}

.file-card {
  display: flex;
  align-items: center;
  padding: 12rpx;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 8rpx;
  min-width: 200rpx;
}

.my-bubble .file-card {
  background: rgba(255, 255, 255, 0.2);
}

.file-icon {
  font-size: 28rpx;
  margin-right: 10rpx;
}

.file-info {
  font-size: 24rpx;
}

.voice-card {
  display: flex;
  align-items: center;
  padding: 10rpx 14rpx;
}

.voice-icon {
  font-size: 24rpx;
  margin-right: 10rpx;
}

.voice-duration {
  font-size: 24rpx;
}

.voice-input-btn {
  flex: 1;
  height: 72rpx;
  background: #F3F4F6;
  border-radius: 36rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
  color: #1A1A1A;
  transition: all 0.2s ease;
}

.voice-input-btn.recording {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
}

.voice-input-btn:active {
  transform: scale(0.98);
}



.input-toolbar {
  display: flex;
  gap: 20rpx;
  margin-bottom: 12rpx;
}

.toolbar-btn {
  width: 44rpx;
  height: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.toolbar-btn:active {
  background: #F3F4F6;
}

.toolbar-icon {
  font-size: 44rpx;
}

.input-row {
  display: flex;
  align-items: flex-end;
  gap: 12rpx;
}

.message-input {
  flex: 1;
  min-height: 72rpx;
  max-height: 180rpx;
  padding: 14rpx 20rpx;
  background: #F3F4F6;
  border-radius: 36rpx;
  font-size: 26rpx;
  color: #1A1A1A;
}

.send-btn {
  min-width: 110rpx;
  height: 72rpx;
  background: #D1D5DB;
  color: white;
  border: none;
  border-radius: 36rpx;
  font-size: 26rpx;
  font-weight: 500;
  padding: 0 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.send-btn.active {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
}

.input-container {
  display: flex;
  flex-direction: column;
  background: white;
  border-top: 1rpx solid #E5E7EB;
  box-shadow: 0 -1rpx 8rpx rgba(0, 0, 0, 0.05);
}

.emoji-panel {
  background: white;
  border-bottom: 1rpx solid #E5E7EB;
  max-height: 400rpx;
  overflow: hidden;
}

.input-area {
  padding: 12rpx 24rpx;
  padding-bottom: calc(12rpx + var(--safe-area-inset-bottom, 0));
}

.emoji-scroll {
  height: 100%;
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  padding: 20rpx;
  gap: 14rpx;
}

.emoji-item {
  font-size: 44rpx;
  text-align: center;
  padding: 10rpx;
  border-radius: 8rpx;
}

.emoji-item:active {
  background: #F3F4F6;
}

.image-viewer {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.viewer-image {
  width: 100%;
  max-height: 100%;
}
</style>
