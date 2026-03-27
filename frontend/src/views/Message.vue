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
              <div class="online-indicator" :class="{ 'online': isUserOnline(conversation.user.id), 'offline': !isUserOnline(conversation.user.id) }"></div>
            </div>
            <div class="message-content-wrapper">
              <div class="message-header">
                <div class="username">{{ conversation.user.username }}</div>
                <div class="time">{{ formatTime(conversation.lastMessageTime) }}</div>
              </div>
              <div class="last-message">{{ isImageMessage({ content: conversation.lastMessage }) ? '[图片]' : isFileMessage({ content: conversation.lastMessage }) ? '[文件]' : isVoiceMessage({ content: conversation.lastMessage }) ? '[语音]' : conversation.lastMessage }}</div>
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
                <span class="status-dot" :class="{ 'online': isUserOnline(selectedConversation?.user?.id), 'offline': !isUserOnline(selectedConversation?.user?.id) }"></span>
                <span>{{ isUserOnline(selectedConversation?.user?.id) ? '在线' : '离线' }}</span>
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
        <div class="chat-messages" ref="messagesContainer" @scroll="handleScroll">
          <!-- 显示所有消息，包括普通消息和交易消息 -->
          <div v-for="(message, index) in currentMessages" :key="'message-' + message.id" :class="['message', isMyMessage(message) ? 'my-message' : 'other-message']">
            <!-- 对方消息：头像在左，内容在右 -->
            <template v-if="!isMyMessage(message)">
              <div class="custom-avatar message-avatar">
                <div v-if="selectedConversation?.user?.avatar" class="avatar-image">
                  <img :src="selectedConversation.user.avatar" alt="头像" />
                </div>
                <div v-else class="avatar-placeholder">
                  <el-icon v-if="selectedConversation?.user?.username"><User /></el-icon>
                  <span v-else>{{ selectedConversation?.user?.username ? selectedConversation.user.username.charAt(0).toUpperCase() : 'U' }}</span>
                </div>
              </div>
              <div class="message-content-wrapper">
                <!-- 交易消息内容 -->
                <div v-if="isTransactionMessage(message)" class="transaction-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">
                  <div class="product-card transaction-card">
                    <div class="product-card-image">
                      <img 
                        v-if="message.productImage" 
                        :src="message.productImage" 
                        :alt="extractProductName(message.content)" 
                        class="product-image"
                        @error="(event) => {
                          event.target.style.display='none'
                        }"
                      />
                      <div v-else class="image-placeholder">
                        <el-icon><Goods /></el-icon>
                      </div>
                    </div>
                    <div class="product-card-info">
                      <div class="product-card-title">{{ extractProductName(message.content) || '未命名商品' }}</div>
                      <div class="product-card-price">¥{{ extractProductPrice(message.content) }}</div>
                      <div class="product-card-desc">{{ message.content }}</div>
                      <div class="product-card-actions transaction-actions">
                        <el-button size="small" type="info" @click="viewTransaction(getTransactionIdFromMessage(message))">查看交易</el-button>
                        <el-button v-if="message.transaction && message.transaction.status === 0 && message.transaction.sellerId === currentUser.id" size="small" type="primary" @click="confirmTransaction(message.transaction.id)">确认交易</el-button>
                        <el-button v-if="message.transaction && message.transaction.status === 1 && message.transaction.sellerId === currentUser.id" size="small" type="success" @click="markAsCompleted(message.transaction.id)">标记已完成</el-button>
                        <el-button v-if="message.transaction && (message.transaction.status === 0 || message.transaction.status === 1) && message.transaction.sellerId === currentUser.id" size="small" type="danger" @click="cancelTransaction(message.transaction.id)">取消交易</el-button>
                        <el-button v-else-if="!message.transaction" size="small" type="primary" @click="viewTransaction(getTransactionIdFromMessage(message))">去下单</el-button>
                      </div>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                
                <!-- 商品分享消息内容 -->
                <div v-else-if="isProductShareMessage(message)" class="product-share-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="product-card">
                    <div class="product-card-image">
                      <div class="image-placeholder">
                        <el-icon><Goods /></el-icon>
                      </div>
                      <img 
                        v-if="extractSharedProductImage(message.content)" 
                        :src="extractSharedProductImage(message.content)" 
                        :alt="extractSharedProductName(message.content)" 
                        class="product-image"
                        @error="(event) => {
                          event.target.style.display='none'
                        }"
                      />
                    </div>
                    <div class="product-card-info">
                      <div class="product-card-title">{{ extractSharedProductName(message.content) || '未命名商品' }}</div>
                      <div class="product-card-price">{{ extractSharedProductPrice(message.content) || '¥0.00' }}</div>
                      <div class="product-card-actions">
                        <el-button size="small" type="info" @click="viewSharedProduct(message)">查看商品</el-button>
                        <el-button v-if="isMyMessage(message)" size="small" type="primary" @click="goToBuyProduct(message)">去下单</el-button>
                        <el-button v-else size="small" type="success" @click="editSharedProduct(message)">管理商品</el-button>
                      </div>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                
                <!-- 图片消息内容 -->
                <div v-else-if="isImageMessage(message)" class="image-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="image-container" @click="previewImage(extractImageUrl(message.content))">
                    <el-image
                      :src="extractImageUrl(message.content)"
                      fit="cover"
                      class="message-image"
                    ></el-image>
                    <div class="image-overlay">
                      <el-icon><ZoomIn /></el-icon>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 文件消息内容 -->
                <div v-else-if="isFileMessage(message)" class="file-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="file-card" @click="downloadFile(extractFileInfo(message.content).fileUrl, extractFileInfo(message.content).fileName)">
                    <div class="file-icon">
                      <el-icon><Document /></el-icon>
                    </div>
                    <div class="file-info">
                      <div class="file-name">{{ extractFileInfo(message.content).fileName }}</div>
                      <div class="file-size">{{ extractFileInfo(message.content).fileSize }}</div>
                    </div>
                    <div class="file-action">
                      <el-icon><Download /></el-icon>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 语音消息内容 -->
                <div v-else-if="isVoiceMessage(message)" class="voice-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="voice-card" @click="playVoice(message.id || Date.now(), extractVoiceInfo(message.content).voiceUrl)">
                    <div class="voice-icon">
                      <el-icon v-if="playingVoice !== message.id"><Microphone /></el-icon>
                      <el-icon v-else><VideoPause /></el-icon>
                    </div>
                    <div class="voice-waveform">
                      <div class="waveform-bars">
                        <div class="waveform-bar" :style="{ animationDelay: '0ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '100ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '200ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '300ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '400ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '500ms' }"></div>
                      </div>
                    </div>
                    <div class="voice-duration">{{ extractVoiceInfo(message.content).duration }}</div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 引用消息内容 -->
                <div v-else-if="isQuotedMessage(message) && message.status !== 1" class="text-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="message-bubble other-bubble">{{ extractOriginalContent(message.content) }}</div>
                  <div class="quoted-message-wechat">
                    <div class="quoted-message-author">{{ isMyMessage(message) ? '我' : selectedConversation?.user?.username || '对方' }}:</div>
                    <div class="quoted-message-content">{{ extractQuotedContent(message.content) }}</div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 普通消息内容 -->
                <div v-else-if="message.status !== 1" class="text-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="message-bubble other-bubble">{{ message.content }}</div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 撤回消息内容 -->
                <div v-else class="recalled-message">
                  <div class="recalled-message-text">你撤回了一条消息</div>
                </div>
              </div>
            </template>
            
            <!-- 自己消息：内容在左，头像在右 -->
            <template v-else>
              <div class="message-content-wrapper">
                <!-- 交易消息内容 -->
                <div v-if="isTransactionMessage(message)" class="transaction-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="product-card transaction-card">
                    <div class="product-card-image">
                      <img 
                        v-if="message.productImage" 
                        :src="message.productImage" 
                        :alt="extractProductName(message.content)" 
                        class="product-image"
                        @error="(event) => {
                          event.target.style.display='none'
                        }"
                      />
                      <div v-else class="image-placeholder">
                        <el-icon><Goods /></el-icon>
                      </div>
                    </div>
                    <div class="product-card-info">
                      <div class="product-card-title">{{ extractProductName(message.content) || '未命名商品' }}</div>
                      <div class="product-card-price">¥{{ extractProductPrice(message.content) }}</div>
                      <div class="product-card-desc">{{ message.content }}</div>
                      <div class="product-card-actions transaction-actions">
                        <el-button size="small" type="info" @click="viewTransaction(getTransactionIdFromMessage(message))">查看交易</el-button>
                        <el-button v-if="message.transaction && message.transaction.status === 0 && message.transaction.sellerId === currentUser.id" size="small" type="primary" @click="confirmTransaction(message.transaction.id)">确认交易</el-button>
                        <el-button v-if="message.transaction && message.transaction.status === 1 && message.transaction.sellerId === currentUser.id" size="small" type="success" @click="markAsCompleted(message.transaction.id)">标记已完成</el-button>
                        <el-button v-if="message.transaction && (message.transaction.status === 0 || message.transaction.status === 1) && message.transaction.sellerId === currentUser.id" size="small" type="danger" @click="cancelTransaction(message.transaction.id)">取消交易</el-button>
                        <el-button v-else-if="!message.transaction" size="small" type="primary" @click="viewTransaction(getTransactionIdFromMessage(message))">去下单</el-button>
                      </div>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                
                <!-- 商品分享消息内容 -->
                <div v-else-if="isProductShareMessage(message)" class="product-share-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="product-card">
                    <div class="product-card-image">
                      <div class="image-placeholder">
                        <el-icon><Goods /></el-icon>
                      </div>
                      <img 
                        v-if="extractSharedProductImage(message.content)" 
                        :src="extractSharedProductImage(message.content)" 
                        :alt="extractSharedProductName(message.content)" 
                        class="product-image"
                        @error="(event) => {
                          event.target.style.display='none'
                        }"
                      />
                    </div>
                    <div class="product-card-info">
                      <div class="product-card-title">{{ extractSharedProductName(message.content) || '未命名商品' }}</div>
                      <div class="product-card-price">{{ extractSharedProductPrice(message.content) || '¥0.00' }}</div>
                      <div class="product-card-actions">
                        <el-button size="small" type="info" @click="viewSharedProduct(message)">查看商品</el-button>
                        <el-button v-if="isMyMessage(message)" size="small" type="primary" @click="goToBuyProduct(message)">去下单</el-button>
                        <el-button v-else size="small" type="success" @click="editSharedProduct(message)">管理商品</el-button>
                      </div>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                
                <!-- 图片消息内容 -->
                <div v-else-if="isImageMessage(message)" class="image-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="image-container" @click="previewImage(extractImageUrl(message.content))">
                    <el-image
                      :src="extractImageUrl(message.content)"
                      fit="cover"
                      class="message-image"
                    ></el-image>
                    <div class="image-overlay">
                      <el-icon><ZoomIn /></el-icon>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 文件消息内容 -->
                <div v-else-if="isFileMessage(message)" class="file-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="file-card" @click="downloadFile(extractFileInfo(message.content).fileUrl, extractFileInfo(message.content).fileName)">
                    <div class="file-icon">
                      <el-icon><Document /></el-icon>
                    </div>
                    <div class="file-info">
                      <div class="file-name">{{ extractFileInfo(message.content).fileName }}</div>
                      <div class="file-size">{{ extractFileInfo(message.content).fileSize }}</div>
                    </div>
                    <div class="file-action">
                      <el-icon><Download /></el-icon>
                    </div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 语音消息内容 -->
                <div v-else-if="isVoiceMessage(message)" class="voice-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="voice-card" @click="playVoice(message.id || Date.now(), extractVoiceInfo(message.content).voiceUrl)">
                    <div class="voice-icon">
                      <el-icon v-if="playingVoice !== message.id"><Microphone /></el-icon>
                      <el-icon v-else><VideoPause /></el-icon>
                    </div>
                    <div class="voice-waveform">
                      <div class="waveform-bars">
                        <div class="waveform-bar" :style="{ animationDelay: '0ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '100ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '200ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '300ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '400ms' }"></div>
                        <div class="waveform-bar" :style="{ animationDelay: '500ms' }"></div>
                      </div>
                    </div>
                    <div class="voice-duration">{{ extractVoiceInfo(message.content).duration }}</div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 引用消息内容 -->
                <div v-else-if="isQuotedMessage(message) && message.status !== 1" class="text-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="message-bubble my-bubble">{{ extractOriginalContent(message.content) }}</div>
                  <div class="quoted-message-wechat">
                    <div class="quoted-message-author">{{ isMyMessage(message) ? '我' : selectedConversation?.user?.username || '对方' }}:</div>
                    <div class="quoted-message-content">{{ extractQuotedContent(message.content) }}</div>
                  </div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 普通消息内容 -->
                <div v-else-if="message.status !== 1" class="text-message" @contextmenu="(event) => showMessageMenu(event, message)" @click.right="(event) => showMessageMenu(event, message)">

                  <div class="message-bubble my-bubble">{{ message.content }}</div>
                  <div class="message-time">{{ formatTime(message.createdAt) }}</div>
                </div>
                <!-- 撤回消息内容 -->
                <div v-else class="recalled-message">
                  <div class="recalled-message-text">你撤回了一条消息</div>
                </div>
              </div>
              <div class="custom-avatar message-avatar">
                <div v-if="currentUser.avatar" class="avatar-image">
                  <img :src="currentUser.avatar" alt="头像" />
                </div>
                <div v-else class="avatar-placeholder">
                  <el-icon><User /></el-icon>
                  <span>{{ currentUser.username ? currentUser.username.charAt(0).toUpperCase() : 'U' }}</span>
                </div>
              </div>
            </template>
          </div>
        </div>
        
        <!-- 聊天输入框 -->
        <div class="chat-input">
          <!-- 智能回复建议 -->
          <div v-if="showReplySuggestions && replySuggestions.length > 0" class="reply-suggestions">
            <div class="reply-suggestions-header">
              <el-icon><ChatLineSquare /></el-icon>
              <span>智能回复</span>
            </div>
            <div class="reply-suggestions-list">
              <el-button
                v-for="(suggestion, index) in replySuggestions"
                :key="index"
                size="small"
                text
                @click="useReplySuggestion(suggestion)"
                class="reply-suggestion-btn"
              >
                {{ suggestion }}
              </el-button>
            </div>
          </div>
          
          <!-- 引用消息显示 -->
          <div v-if="quotedMessage" class="quoted-message">
            <div class="quoted-message-header">
              <span class="quoted-message-author">{{ isMyMessage(quotedMessage) ? '我' : selectedConversation?.user?.username || '对方' }}</span>
              <el-button
                size="small"
                text
                @click="cancelQuote"
                class="cancel-quote-btn"
              >
                <el-icon><Close /></el-icon>
              </el-button>
            </div>
            <div class="quoted-message-content">
              {{ formatMessageContent(quotedMessage.content) }}
            </div>
          </div>
          
          <div class="input-toolbar">
            <el-button
              circle
              @click.stop="showEmojiPicker = !showEmojiPicker"
              class="toolbar-btn"
              title="表情"
            >
              <span>😊</span>
            </el-button>
            <el-button
              circle
              @click="selectImage"
              class="toolbar-btn"
              title="图片"
            >
              <el-icon><Picture /></el-icon>
            </el-button>
            <el-button
              circle
              @click="selectFile"
              class="toolbar-btn"
              title="文件"
            >
              <el-icon><Document /></el-icon>
            </el-button>
            <el-button
              circle
              @click="toggleVoiceRecord"
              class="toolbar-btn"
              title="语音"
            >
              <el-icon><Microphone /></el-icon>
            </el-button>
          </div>
          <div class="input-container">
            <el-input
              v-model="messageInput"
              type="textarea"
              :rows="quotedMessage ? 3 : 1"
              placeholder="输入消息..."
              resize="none"
              @keydown.enter="handleKeyDown"
              class="message-input"
            ></el-input>
            <el-button
              type="primary"
              circle
              @click="quotedMessage ? sendQuotedMessage() : sendMessage()"
              :disabled="!messageInput.trim()"
              class="send-btn"
            >
              <el-icon class="send-icon"><ArrowRight /></el-icon>
            </el-button>
          </div>
          
          <!-- 表情选择器 -->
          <div v-if="showEmojiPicker" class="emoji-picker">
            <div class="emoji-grid">
              <span
                v-for="emoji in emojis"
                :key="emoji"
                class="emoji-item"
                @click="insertEmoji(emoji)"
              >
                {{ emoji }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
  
  <!-- 图片查看器 -->
  <el-image-viewer
    v-if="showImageViewer"
    :url-list="imageList"
    @close="showImageViewer = false"
  />

  <!-- 商品详情弹窗 -->
  <el-dialog
    v-model="showProductDetailDialog"
    title="商品信息"
    width="800px"
    :before-close="handleDialogClose"
    custom-class="product-detail-dialog"
    :close-on-click-modal="!loadingProductDetail"
    :close-on-press-escape="!loadingProductDetail"
  >

    <template v-if="loadingProductDetail">
      <div class="product-detail-loading">
        <el-skeleton :rows="10" animated />
      </div>
    </template>
    <template v-else>
      <div class="product-detail-content">
        <!-- 商品基础信息 -->
        <div class="product-header">
          <h1 class="product-title">{{ currentProductDetail.name }}</h1>
          <div class="product-price">¥{{ currentProductDetail.price }}</div>
        </div>
        
        <!-- 商品图片和信息 -->
        <div class="product-main-info">
          <div class="product-image-section">
            <div class="product-image-container">
              <div v-if="currentProductDetail.image" class="image-wrapper">
                <div v-if="!imageLoaded" class="image-loading">
                  <el-icon class="loading-icon"><Loading /></el-icon>
                  <div class="loading-text">加载中...</div>
                </div>
                <el-image
                  :src="currentProductDetail.image"
                  fit="contain"
                  lazy
                  :fallback="''"
                  :unoptimized="true"
                  class="product-image"
                  @error="handleImageError"
                  @load="imageLoaded = true"
                ></el-image>
                <div class="image-zoom-overlay" @click="showImagePreview">
                  <el-icon size="24"><ZoomIn /></el-icon>
                  <span class="zoom-text">点击放大</span>
                </div>
              </div>
              <div v-else class="image-placeholder">
                <el-icon size="48"><Goods /></el-icon>
                <div class="placeholder-text">暂无图片</div>
              </div>
            </div>
          </div>
          
          <div class="product-info-section">
            <div class="info-card">
              <div class="info-item">
                <span class="info-label">分类</span>
                <el-tag class="info-value">{{ currentProductDetail.category || '未分类' }}</el-tag>
              </div>
              <div class="info-item">
                <span class="info-label">发布时间</span>
                <span class="info-value">{{ formatDate(currentProductDetail.createdAt) || '未知' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">价格</span>
                <span class="info-value price-value">¥{{ currentProductDetail.price }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 商品描述 -->
        <div class="product-description-container">
          <div class="section-title">商品描述</div>
          <div class="product-description">
            <div v-if="currentProductDetail.description" v-html="currentProductDetail.description.replace(/\n/g, '<br>')"></div>
            <div v-else class="empty-description">
              <el-icon><Document /></el-icon>
              <span>暂无详细描述</span>
            </div>
          </div>
        </div>
      </div>
    </template>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleDialogClose" class="cancel-button" :loading="loadingProductDetail">关闭</el-button>
        <el-button type="primary" @click="openProductDetailLink" class="primary-button" :loading="loadingProductDetail">查看商品详情</el-button>
      </span>
    </template>
  </el-dialog>
  
  <!-- 交易对话框 -->
  <el-dialog
    v-model="showTransactionDialog"
    title="发起交易"
    width="700px"
    :before-close="handleTransactionDialogClose"
    @open="onDialogOpen"
    custom-class="transaction-dialog"
  >
    <!-- 商品预览 -->
    <div class="product-preview">
      <div class="product-image">
        <el-image
          :src="currentTransactionProduct.image"
          fit="contain"
          lazy
          :fallback="''"
          :unoptimized="true"
          class="preview-image"
          @error="(event) => {
            // 图片加载失败，使用占位图
            event.target.style.display='none'
          }"
        ></el-image>
      </div>
      <div class="product-info">
        <div class="product-title">{{ transactionForm.productName }}</div>
        <div class="product-price">¥{{ transactionForm.price }}</div>
        <div v-if="currentTransactionProduct.originalPrice && currentTransactionProduct.originalPrice > parseFloat(transactionForm.price)" class="product-original-price">
          <span class="original-price">¥{{ currentTransactionProduct.originalPrice }}</span>
          <span class="discount">({{ Math.round((1 - parseFloat(transactionForm.price) / currentTransactionProduct.originalPrice) * 100) }}% OFF)</span>
        </div>
      </div>
    </div>
    
    <el-form
      ref="transactionFormRef"
      :model="transactionForm"
      :rules="transactionRules"
      label-width="130px"
      class="transaction-form"
    >
      <div class="form-row">
        <el-form-item label="商品名称" prop="productName" class="form-item-half">
          <el-input v-model="transactionForm.productName" disabled class="disabled-input"></el-input>
        </el-form-item>
        <el-form-item label="商品价格" prop="price" class="form-item-half">
          <el-input v-model="transactionForm.price" disabled class="disabled-input"></el-input>
        </el-form-item>
      </div>
      
      <el-form-item label="交易方式" prop="deliveryMethod" required>
        <el-select v-model="transactionForm.deliveryMethod" placeholder="请选择交易方式" class="form-select">
          <el-option label="当面交易" :value="1"></el-option>
          <el-option label="快递配送" :value="2"></el-option>
        </el-select>
      </el-form-item>
      
      <el-form-item label="交易地点/地址" prop="deliveryAddress" required>
        <el-input v-model="transactionForm.deliveryAddress" placeholder="请输入交易地点或地址" class="form-input"></el-input>
      </el-form-item>
      
      <el-form-item label="备注" prop="remark">
        <el-input
          v-model="transactionForm.remark"
          type="textarea"
          :rows="4"
          placeholder="请输入备注信息（可选）"
          class="form-textarea"
        ></el-input>
      </el-form-item>
    </el-form>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleTransactionDialogClose" class="cancel-button">取消</el-button>
        <el-button type="primary" @click="submitTransaction" :loading="submitting" class="confirm-button">确认交易</el-button>
      </span>
    </template>
  </el-dialog>
  
  <!-- 消息转发对话框 -->
  <el-dialog
    v-model="showForwardDialog"
    title="转发消息"
    width="600px"
    :close-on-click-modal="false"
  >
    <div v-if="forwardUsers.length === 0" class="forward-loading">
      <el-skeleton :rows="5" animated />
    </div>
    <div v-else class="forward-user-list">
      <el-radio-group v-model="selectedForwardUser" class="user-radio-group">
        <el-radio
          v-for="user in forwardUsers"
          :key="user.id"
          :label="user.id"
          class="user-radio-item"
        >
          <div class="user-info">
            <div class="user-avatar">
              <el-avatar :size="40" :src="user.avatar" :icon="!user.avatar ? 'User' : undefined">
                {{ user.username ? user.username.charAt(0).toUpperCase() : 'U' }}
              </el-avatar>
            </div>
            <div class="user-details">
              <div class="user-name">{{ user.username }}</div>
            </div>
          </div>
        </el-radio>
      </el-radio-group>
      <div v-if="forwardUsers.length === 0" class="no-users">
        暂无可用的联系人
      </div>
    </div>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="showForwardDialog = false">取消</el-button>
        <el-button type="primary" @click="forwardSelectedMessage">确定转发</el-button>
      </span>
    </template>
  </el-dialog>
  
  <!-- 上传进度对话框 -->
  <el-dialog
    v-model="isUploading"
    title="上传文件"
    width="500px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    :show-close="false"
  >
    <div class="upload-progress-container">
      <div class="upload-file-name">{{ uploadFileName }}</div>
      <div class="upload-progress-wrapper">
        <el-progress
          v-model="uploadProgress"
          :format="(percentage) => `${percentage}%`"
          :status="uploadProgress === 100 ? 'success' : ''"
          class="upload-progress"
        ></el-progress>
      </div>
      <div class="upload-tip">
        {{ uploadProgress < 100 ? '文件上传中，请稍候...' : '上传完成，正在处理...' }}
      </div>
    </div>
  </el-dialog>
  
  <!-- 图片预览对话框 -->
  <el-dialog
    v-model="showImagePreviewDialog"
    title="图片预览"
    width="600px"
    :close-on-click-modal="false"
  >
    <div class="image-preview-container">
      <el-image
        :src="previewImageUrl"
        fit="contain"
        class="preview-image"
        :preview-src-list="[previewImageUrl]"
      ></el-image>
    </div>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="cancelImagePreview">取消</el-button>
        <el-button type="primary" @click="confirmImageSend">发送</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<style scoped>
/* 消息动画 */
@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes messageFadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
  100% {
    transform: scale(1);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes typing {
  from {
    width: 0;
  }
  to {
    width: 100%;
  }
}

/* 消息样式 */
.message {
  animation: messageSlideIn 0.3s ease-out forwards;
  margin-bottom: 15px;
  display: flex;
  align-items: flex-start;
  max-width: 100%;
  padding: 0 10px;
}

.my-message {
  justify-content: flex-end;
}

.other-message {
  justify-content: flex-start;
}

.message-bubble {
  max-width: 70%;
  padding: 10px 15px;
  border-radius: 18px;
  word-wrap: break-word;
  position: relative;
  transition: all 0.2s ease;
}

.my-bubble {
  background-color: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
  animation: slideInRight 0.3s ease-out forwards;
}

.other-bubble {
  background-color: #f0f0f0;
  color: #333;
  border-bottom-left-radius: 4px;
  animation: slideInLeft 0.3s ease-out forwards;
}

.message-bubble:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 撤回消息样式 */
.recalled-message {
  display: flex;
  justify-content: center;
  align-items: center;
  margin: 10px 0;
  width: 100%;
}

.recalled-message-text {
  font-size: 12px;
  color: #999;
  text-align: center;
  padding: 4px 12px;
  border-radius: 12px;
  background-color: rgba(0, 0, 0, 0.05);
}

/* 按钮动画 */
.toolbar-btn {
  transition: all 0.2s ease;
}

.toolbar-btn:hover {
  transform: scale(1.1);
  color: #409eff;
}

.send-btn {
  transition: all 0.2s ease;
}

.send-btn:hover {
  transform: scale(1.1);
}

.send-btn:disabled:hover {
  transform: none;
}

/* 对话项动画 */
.message-item {
  transition: all 0.2s ease;
  cursor: pointer;
}

.message-item:hover {
  background-color: #f5f7fa;
  transform: translateX(5px);
}

.message-item.active {
  background-color: #ecf5ff;
  border-left: 4px solid #409eff;
}

/* 加载动画 */
.loading-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 2px solid #f3f3f3;
  border-top: 2px solid #409eff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 上传进度动画 */
.upload-progress-container {
  padding: 20px;
}

.upload-file-name {
  margin-bottom: 15px;
  font-weight: 500;
  color: #333;
}

.upload-progress-wrapper {
  margin-bottom: 15px;
}

.upload-tip {
  text-align: center;
  color: #606266;
  font-size: 14px;
}

/* 图片预览动画 */
.image-preview-container {
  padding: 20px;
  text-align: center;
}

.preview-image {
  max-width: 100%;
  max-height: 400px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.preview-image:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 语音消息动画 */
.voice-card {
  cursor: pointer;
  transition: all 0.2s ease;
}

.voice-card:hover {
  background-color: #f5f7fa;
  transform: translateY(-2px);
}

.waveform-bar {
  display: inline-block;
  width: 4px;
  height: 12px;
  margin: 0 2px;
  background-color: #409eff;
  border-radius: 2px;
  animation: waveform 1.2s ease-in-out infinite;
}

@keyframes waveform {
  0%, 100% {
    height: 4px;
  }
  50% {
    height: 12px;
  }
}

/* 图片消息动画 */
.image-container {
  position: relative;
  transition: all 0.3s ease;
  cursor: pointer;
}

.image-container:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 8px;
}

.image-container:hover .image-overlay {
  opacity: 1;
}

/* 文件消息动画 */
.file-card {
  cursor: pointer;
  transition: all 0.2s ease;
}

.file-card:hover {
  background-color: #f5f7fa;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .message-container {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    height: 200px;
    border-right: none;
    border-bottom: 1px solid #e4e7ed;
  }

  .chat-area {
    flex: 1;
  }

  .message-bubble {
    max-width: 85%;
  }
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>

<script setup>
import { ref, onMounted, onUnmounted, watch, computed, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import useUserStore from '../stores/user'
import { useWebSocketStore } from '../stores/websocket'
import { useMessageStore } from '../stores/message'
import useProductStore from '../stores/product'
import { ElMessage, ElMessageBox, ElSkeleton, ElImageViewer } from 'element-plus'
import { ArrowRight, Goods, Document, Loading, ZoomIn, ChatLineSquare, Close, Microphone, Picture, VideoPause } from '@element-plus/icons-vue'
import * as messageApi from '../api/messages'
import * as transactionApi from '../api/transactions'
import {
  getMessageType,
  isTransactionMessage,
  isProductShareMessage,
  isImageMessage,
  isFileMessage,
  isVoiceMessage,
  isQuotedMessage,
  isForwardedMessage,
  isRecalledMessage,
  extractImageUrl,
  extractFileInfo,
  extractVoiceInfo,
  extractProductName,
  extractProductPrice,
  extractTransactionStatus,
  extractTransactionId,
  extractSharedProductName,
  extractSharedProductPrice,
  extractSharedProductLink,
  extractSharedProductImage,
  extractSharedProductOriginalPrice,
  formatFileSize,
  formatTimeDuration,
  formatDate,
  formatTime,
  getCurrentUser
} from '../utils/messageUtils'

import {
  translateMessage,
  summarizeMessage,
  generateReplySuggestions,
  chatWithBot
} from '../utils/aiAssistant'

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

// 在线状态管理
const onlineStatus = ref(new Map())

// 功能状态
const showEmojiPicker = ref(false)
const isRecording = ref(false)
const recordingTime = ref(0)

// 表情列表
const emojis = ref([
  '😀', '😃', '😄', '😁', '😆', '😅', '😂', '🤣',
  '😊', '😇', '🙂', '🙃', '😉', '😌', '😍', '🥰',
  '😘', '😗', '😙', '😚', '😋', '😛', '😝', '😜',
  '🤪', '🤨', '🧐', '🤓', '😎', '🤩', '🥳', '😏',
  '😒', '😞', '😔', '😟', '😕', '🙁', '☹️', '😣',
  '😖', '😫', '😩', '🥺', '😢', '😭', '😤', '😠',
  '😡', '🤬', '🤯', '😳', '🥵', '🥶', '😱', '😨',
  '😰', '😥', '😓', '🤗', '🤔', '🤭', '🤫', '🤥'
])

// 商品图片缓存，用于存储已获取的商品图片
const productImageCache = reactive({})

// 商品详情弹窗
const showProductDetailDialog = ref(false)
const loadingProductDetail = ref(false)
const currentProductDetail = ref({
  name: '',
  price: '',
  image: '',
  description: '',
  category: '',
  createdAt: '',
  link: ''
})

// 图片加载和预览相关
const imageLoaded = ref(false)
const showImageViewer = ref(false)
const imageList = ref([])

// 处理图片加载错误
const handleImageError = (event) => {
  event.target.style.display = 'none'
  imageLoaded.value = true
}

// 显示图片预览
const showImagePreview = () => {
  if (currentProductDetail.value.image) {
    imageList.value = [currentProductDetail.value.image]
    showImageViewer.value = true
  }
}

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

const currentUser = getCurrentUser()
// 检查消息是否是当前用户发送的
const isMyMessage = (message) => {
  // 确保message存在
  if (!message) {
    return false
  }
  
  // 获取当前登录用户信息
  const savedUserInfo = localStorage.getItem('userInfo');
  if (!savedUserInfo) {
    return false;
  }
  
  const currentUser = JSON.parse(savedUserInfo);
  
  // 获取消息的senderId值，处理Proxy对象
  let messageSenderId = message.senderId;
  if (messageSenderId && typeof messageSenderId === 'object') {
    // 如果是Proxy对象，尝试获取原始值
    try {
      messageSenderId = messageSenderId.valueOf();
    } catch (e) {
      // 如果失败，直接使用原始值
    }
  }
  
  // 获取当前用户ID
  let currentUserId = currentUser.id;
  if (currentUserId && typeof currentUserId === 'object') {
    try {
      currentUserId = currentUserId.valueOf();
    } catch (e) {
      // 如果失败，直接使用原始值
    }
  }
  
  // 方法1：通过senderId匹配
  if (messageSenderId !== undefined && messageSenderId !== null) {
    const isMatchById = String(messageSenderId) === String(currentUserId);
    if (isMatchById) {
      return true;
    }
  }
  
  // 方法2：通过senderName匹配
  if (message.senderName) {
    const isMatchByName = message.senderName === currentUser.username;
    if (isMatchByName) {
      return true;
    }
  }
  
  // 方法3：通过消息内容匹配
  if (message.content) {
    // 如果消息内容包含"卖家: 当前用户名"，则认为是自己的消息
    const sellerPattern = new RegExp(`卖家: ${currentUser.username}`);
    if (sellerPattern.test(message.content)) {
      return true;
    }
  }
  
  return false;
}

// 消息类型检查函数已从 messageUtils.js 导入



// 获取交易消息的交易ID
const getTransactionIdFromMessage = (message) => {
  if (message.transaction && message.transaction.id) {
    return message.transaction.id
  }
  return extractTransactionId(message)
}

// 对交易消息进行分组，只保留每个交易的最新消息
const getLatestTransactionMessages = (messages) => {
  const transactionMessages = messages.filter(isTransactionMessage)
  const latestMessages = {}
  
  // 按交易ID分组，保留最新的消息
  transactionMessages.forEach(message => {
    const transactionId = getTransactionIdFromMessage(message)
    if (transactionId) {
      const existingMessage = latestMessages[transactionId]
      if (!existingMessage || new Date(message.createdAt) > new Date(existingMessage.createdAt)) {
        latestMessages[transactionId] = message
      }
    }
  })
  
  return Object.values(latestMessages)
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

// 跟踪已打开的商品详情标签页
const openedTabs = ref(new Map())

// 打开商品详情链接
const openProductDetailLink = () => {
  if (!currentProductDetail.value.link) {
    ElMessage.warning('商品链接无效')
    return
  }
  
  try {
    const link = currentProductDetail.value.link
    const productId = link.match(/\/product\/(\d+)/)?.[1] || link
    
    // 检查是否已经打开过该商品的标签页
    if (openedTabs.value.has(productId)) {
      const existingTab = openedTabs.value.get(productId)
      try {
        // 尝试聚焦到现有标签页
        existingTab.focus()
        // 刷新标签页内容
        existingTab.location.href = link
      } catch (e) {
        // 如果标签页已关闭，删除记录并重新打开
        openedTabs.value.delete(productId)
        const newTab = window.open(link, '_blank')
        if (newTab) {
          openedTabs.value.set(productId, newTab)
        }
      }
    } else {
      // 打开新标签页并记录
      const newTab = window.open(link, '_blank')
      if (newTab) {
        openedTabs.value.set(productId, newTab)
        // 监听标签页关闭事件
        newTab.addEventListener('beforeunload', () => {
          openedTabs.value.delete(productId)
        })
      }
    }
  } catch (error) {
    console.error('打开商品链接失败:', error)
    ElMessage.error('打开商品链接失败，请稍后重试')
  }
}

// 对话框打开事件处理
const onDialogOpen = () => {
  // 可以在这里添加对话框打开时的初始化逻辑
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
  const image = extractSharedProductImage(message.content)
  const originalPrice = extractSharedProductOriginalPrice(message.content)
  
  // 解析商品ID（从链接中提取）
  const productIdMatch = link.match(/\/product\/(\d+)/)
  const productId = productIdMatch ? productIdMatch[1] : ''
  
  // 设置当前交易商品信息
  currentTransactionProduct.value = {
    id: productId,
    name: name || '未命名商品',
    price: price || '¥0.00',
    originalPrice: originalPrice,
    link: link,
    image: image
  }
  
  // 设置交易表单初始值
  transactionForm.productName = name || '未命名商品'
  transactionForm.price = price || '¥0.00'
  
  // 显示交易对话框
  showTransactionDialog.value = true
}

// 查看共享商品
const viewSharedProduct = async (message) => {
  if (!message || !message.content) {
    ElMessage.warning('商品信息不完整')
    return
  }
  
  // 提取商品链接
  const link = extractSharedProductLink(message.content)
  const productId = link.match(/\/product\/(\d+)/)?.[1] || link
  
  // 检查是否已经有该商品的弹窗打开
  if (showProductDetailDialog.value) {
    // 如果弹窗已打开，检查是否是同一个商品
    const currentLink = currentProductDetail.value.link
    const currentProductId = currentLink.match(/\/product\/(\d+)/)?.[1] || currentLink
    
    if (currentProductId === productId) {
      // 如果是同一个商品，直接返回，避免重复打开
      return
    }
  }
  
  loadingProductDetail.value = true
  
  try {
    // 提取商品信息
    const name = extractSharedProductName(message.content)
    const price = extractSharedProductPrice(message.content)
    const image = extractSharedProductImage(message.content)
    
    // 解析发布时间（简单示例，实际可能需要更复杂的解析）
    const createdAt = new Date().toLocaleString('zh-CN')
    
    // 尝试获取更多商品信息（如果有API支持）
    // 这里可以根据商品链接或ID获取更详细的商品信息
    
    // 提取并过滤商品描述，移除商品图片和商品链接
    const descriptionLines = message.content
      .split('\n')
      .filter(line => {
        // 过滤掉包含商品图片和商品链接的行
        return !line.includes('商品图片:') && !line.includes('商品链接:')
      })
      .filter(Boolean) // 移除空行
    
    // 移除商品分享前缀
    const filteredDescription = descriptionLines
      .map(line => line.replace(/商品分享:/, '').trim())
      .join('\n')
      .trim()
    
    // 设置商品详情
    currentProductDetail.value = {
      name: name || '未命名商品',
      price: price || '¥0.00',
      image: image,
      description: filteredDescription || '暂无详细描述',
      category: message.content.split('\n').find(line => line.includes('商品分类:')) ? 
        message.content.split('\n').find(line => line.includes('商品分类:')).replace('商品分类:', '').trim() : '其他',
      createdAt: createdAt,
      link: link
    }
    
    // 显示商品详情弹窗
    showProductDetailDialog.value = true
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('获取商品详情失败')
  } finally {
    loadingProductDetail.value = false
  }
}

// 管理商品 - 跳转到编辑页面
const editSharedProduct = (message) => {
  if (!message || !message.content) {
    ElMessage.warning('商品信息不完整')
    return
  }
  
  // 提取商品链接
  const link = extractSharedProductLink(message.content)
  
  // 解析商品ID（从链接中提取）
  const productIdMatch = link.match(/\/product\/(\d+)/)
  const productId = productIdMatch ? productIdMatch[1] : ''
  
  if (!productId) {
    ElMessage.warning('无法获取商品ID')
    return
  }
  
  // 跳转到商品编辑页面
  router.push(`/edit-product/${productId}`)
}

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

// 从引用消息中提取实际内容
const extractActualContent = (content) => {
  if (!content || typeof content !== 'string') {
    return content
  }
  
  // 检查是否是引用消息
  if (content.startsWith('[引用消息]')) {
    // 提取引用结束后的内容
    const endIndex = content.indexOf('[引用结束]')
    if (endIndex > -1) {
      return content.substring(endIndex + '[引用结束]'.length).trim()
    }
  }
  
  return content
}

// 加载对话列表
const loadConversations = async () => {
  try {
    const conversationsData = await messageApi.getConversations()
    conversations.value = conversationsData.map((item, index) => {
      const lastMessageContent = item.lastMessage?.content || item.lastMessage || '无消息'
      const actualContent = extractActualContent(lastMessageContent)
      
      return {
        id: item.id,
        user: {
          id: item.user?.id || '',
          username: item.user?.username || '未知用户',
          avatar: item.user?.avatar || ''
        },
        lastMessage: actualContent,
        lastMessageTime: item.lastMessageTime || new Date().toISOString(),
        unreadCount: item.unreadCount || 0
      }
    })
    
    await messageStore.fetchUnreadCount()
    
    await checkOnlineStatus()
  } catch (error) {
    console.error('获取对话列表失败:', error)
    ElMessage.error('获取对话列表失败')
  }
}

const checkOnlineStatus = async () => {
  try {
    const userIds = conversations.value.map(c => c.user.id)
    if (userIds.length === 0) return
    
    const response = await messageApi.batchCheckOnline(userIds)
    const statusData = response.data || response
    
    onlineStatus.value = new Map()
    for (const [userId, isOnline] of Object.entries(statusData)) {
      onlineStatus.value.set(Number(userId), isOnline)
    }
  } catch (error) {
    console.error('检查在线状态失败:', error)
  }
}

const isUserOnline = (userId) => {
  return onlineStatus.value.get(userId) || false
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
    
    // 标记消息为已读
    await markConversationAsRead(conversationId)
    
    // 为交易消息添加商品图片
    await addProductImagesToMessages()
    
    // 生成回复建议
    if (messagesData.length > 0) {
      const lastMessage = messagesData[messagesData.length - 1]
      if (!isMyMessage(lastMessage)) {
        setTimeout(() => {
          generateSuggestions(lastMessage)
        }, 500)
      }
    }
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

// 标记对话为已读
const markConversationAsRead = async (conversationId) => {
  try {
    await messageApi.markMessagesAsRead(conversationId)
    await messageStore.fetchUnreadCount()
  } catch (error) {
    console.error('标记消息为已读失败:', error)
  }
}

// 监听消息容器滚动，实现滚动时标记已读
const handleScroll = async () => {
  if (!messagesContainer.value) return
  
  // 当用户滚动到消息列表底部时，标记所有消息为已读
  const { scrollTop, scrollHeight, clientHeight } = messagesContainer.value
  if (scrollTop + clientHeight >= scrollHeight - 100) {
    if (selectedConversationId.value) {
      await markConversationAsRead(selectedConversationId.value)
    }
  }
}

// 监听新消息，实现实时已读状态更新
const handleNewMessage = async (message) => {
  try {
    const currentUserId = getCurrentUser().id
    
    if (message.senderId === currentUserId) {
      const tempMessageIndex = currentMessages.value.findIndex(tempMsg => {
        return tempMsg.senderId === currentUserId && 
               tempMsg.id > 1000000000000 &&
               tempMsg.content === message.content && 
               Math.abs(new Date(tempMsg.createdAt).getTime() - new Date(message.createdAt).getTime()) < 10000
      })
      
      if (tempMessageIndex > -1) {
        currentMessages.value.splice(tempMessageIndex, 1, message)
      } else {
        currentMessages.value.push(message)
      }
    } else {
      currentMessages.value.push(message)
    }
    
    setTimeout(() => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }, 100)
    
    if (message.senderId !== currentUserId) {
      await markConversationAsRead(message.senderId)
      setTimeout(() => {
        generateSuggestions(message)
      }, 500)
    }
  } catch (error) {
    console.error('处理新消息失败:', error)
  }
}

window.addEventListener('newMessage', (event) => {
  const message = event.detail
  
  handleNewMessage(message)
  updateConversationList(message)
  
  if (!selectedConversationId.value || selectedConversationId.value !== message.senderId) {
    showMessageNotification(message)
  }
})

watch(() => webSocketStore.isConnected, () => {}, { immediate: true })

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
    const messageContent = messageInput.value.trim()
    
    // 获取当前登录用户信息
    const currentUser = getCurrentUser()
    
    // 添加到当前消息列表（临时显示，等待WebSocket确认或HTTP响应）
    const tempMessage = {
      id: Date.now(), // 临时ID
      senderId: currentUser.id,
      content: messageContent,
      createdAt: new Date().toISOString(),
      status: 'sending'
    }
    currentMessages.value.push(tempMessage)
    
    // 清空输入框
    messageInput.value = ''
    
    // 尝试使用WebSocket发送消息
    const webSocketSent = webSocketStore.sendMessage(selectedConversationId.value, messageContent)
    
    if (!webSocketSent) {
      try {
        const response = await messageApi.sendMessage(selectedConversationId.value, messageContent)
        const sentMessage = response
        
        const tempIndex = currentMessages.value.findIndex(m => m.id === tempMessage.id)
        if (tempIndex > -1 && sentMessage && sentMessage.id) {
          currentMessages.value.splice(tempIndex, 1, sentMessage)
        }
      } catch (apiError) {
        console.error('HTTP API发送失败:', apiError)
        throw new Error('网络连接失败，请检查网络后重试')
      }
    }
    
    // 滚动到底部
    setTimeout(() => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
        messagesContainer.value.offsetHeight
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }, 100)
    
    // 重新加载对话列表
    try {
      await loadConversations()
    } catch (loadError) {
      console.error('加载对话列表失败:', loadError)
      // 加载对话列表失败不影响消息发送
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error(error.message || '发送消息失败，请稍后重试')
  }
}

// 发送指定内容的消息
const sendMessageWithContent = async (content) => {
  if (!userStore.isLoggedIn || !selectedConversationId.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (!content) {
    return
  }
  
  try {
    const currentUser = getCurrentUser()
    
    const tempMessage = {
      id: Date.now(),
      senderId: currentUser.id,
      content: content,
      createdAt: new Date().toISOString(),
      status: 'sending'
    }
    currentMessages.value.push(tempMessage)
    
    const webSocketSent = webSocketStore.sendMessage(selectedConversationId.value, content)
    
    if (!webSocketSent) {
      try {
        const response = await messageApi.sendMessage(selectedConversationId.value, content)
        const tempIndex = currentMessages.value.findIndex(m => m.id === tempMessage.id)
        if (tempIndex > -1 && response && response.id) {
          currentMessages.value.splice(tempIndex, 1, response)
        }
      } catch (apiError) {
        console.error('HTTP API发送失败:', apiError)
        const tempIndex = currentMessages.value.findIndex(m => m.id === tempMessage.id)
        if (tempIndex > -1) {
          currentMessages.value.splice(tempIndex, 1)
        }
        throw new Error('网络连接失败，请检查网络后重试')
      }
    } else {
      try {
        const response = await messageApi.sendMessage(selectedConversationId.value, content)
        const tempIndex = currentMessages.value.findIndex(m => m.id === tempMessage.id)
        if (tempIndex > -1 && response && response.id) {
          currentMessages.value.splice(tempIndex, 1, response)
        }
      } catch (apiError) {
        console.error('WebSocket发送成功后，HTTP API发送失败:', apiError)
      }
    }
    
    // 滚动到底部
    setTimeout(() => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
        messagesContainer.value.offsetHeight
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }, 100)
    
    // 重新加载对话列表
    try {
      await loadConversations()
    } catch (loadError) {
      console.error('加载对话列表失败:', loadError)
      // 加载对话列表失败不影响消息发送
    }
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error(error.message || '发送消息失败，请稍后重试')
  }
}

// 插入表情
const insertEmoji = (emoji) => {
  messageInput.value += emoji
  showEmojiPicker.value = false
}

// 上传进度状态
const uploadProgress = ref(0)
const isUploading = ref(false)
const uploadFileName = ref('')

// 图片预览状态
const showImagePreviewDialog = ref(false)
const previewImageUrl = ref('')
const pendingImageMessage = ref('')

// 选择图片
const selectImage = () => {
  // 创建隐藏的文件输入
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/*'
  input.onchange = async (event) => {
    const file = event.target.files[0]
    if (file) {
      try {
        // 验证文件大小
        if (file.size > 5 * 1024 * 1024) {
          ElMessage.error('图片大小不能超过5MB')
          return
        }

        // 显示上传进度对话框
        uploadFileName.value = file.name
        uploadProgress.value = 0
        isUploading.value = true

        // 创建FormData
        const formData = new FormData()
        formData.append('image', file)

        // 使用XMLHttpRequest上传，以获取进度
        const xhr = new XMLHttpRequest()
        xhr.open('POST', 'http://localhost:8083/api/files/upload/image')
        xhr.setRequestHeader('Authorization', `Bearer ${localStorage.getItem('token')}`)

        // 监听上传进度
        xhr.upload.addEventListener('progress', (event) => {
          if (event.lengthComputable) {
            uploadProgress.value = Math.round((event.loaded / event.total) * 100)
          }
        })

        // 监听上传完成
        xhr.addEventListener('load', async () => {
          isUploading.value = false
          if (xhr.status === 200) {
            try {
              const result = JSON.parse(xhr.responseText)
            
            if (result.code === 200 && result.data && result.data.imageUrl) {
              const imageUrl = result.data.imageUrl.startsWith('http') 
                ? result.data.imageUrl 
                : `http://localhost:8083${result.data.imageUrl}`
              const imageMessage = `[图片]${imageUrl}`
              
              previewImageUrl.value = imageUrl
              pendingImageMessage.value = imageMessage
              showImagePreviewDialog.value = true
            } else {
                ElMessage.error(result.message || '上传失败，请稍后重试')
              }
            } catch (error) {
              console.error('解析响应失败:', error)
              ElMessage.error('上传失败，请稍后重试')
            }
          } else {
            ElMessage.error('上传失败，请稍后重试')
          }
        })

        // 监听上传错误
        xhr.addEventListener('error', () => {
          isUploading.value = false
          ElMessage.error('上传失败，请检查网络连接')
        })

        // 发送请求
        xhr.send(formData)
      } catch (error) {
        isUploading.value = false
        console.error('上传图片失败:', error)
        ElMessage.error('上传图片失败，请稍后重试')
      }
    }
  }
  input.click()
}

// 取消图片预览
const cancelImagePreview = () => {
  showImagePreviewDialog.value = false
  previewImageUrl.value = ''
  pendingImageMessage.value = ''
}

// 确认发送图片
const confirmImageSend = async () => {
  if (pendingImageMessage.value) {
    try {
      await sendMessageWithContent(pendingImageMessage.value)
      ElMessage.success('图片发送成功')
    } catch (error) {
      console.error('发送图片失败:', error)
      ElMessage.error('发送图片失败，请稍后重试')
    } finally {
      showImagePreviewDialog.value = false
      previewImageUrl.value = ''
      pendingImageMessage.value = ''
    }
  }
}

// 选择文件
const selectFile = () => {
  // 创建隐藏的文件输入
  const input = document.createElement('input')
  input.type = 'file'
  input.onchange = async (event) => {
    const file = event.target.files[0]
    if (file) {
      try {
        // 验证文件大小（最大10MB）
        if (file.size > 10 * 1024 * 1024) {
          ElMessage.error('文件大小不能超过10MB')
          return
        }

        // 显示上传进度对话框
        uploadFileName.value = file.name
        uploadProgress.value = 0
        isUploading.value = true

        // 创建FormData
        const formData = new FormData()
        formData.append('file', file)

        // 使用XMLHttpRequest上传，以获取进度
        const xhr = new XMLHttpRequest()
        xhr.open('POST', 'http://localhost:8083/api/files/upload')
        xhr.setRequestHeader('Authorization', `Bearer ${localStorage.getItem('token')}`)

        // 监听上传进度
        xhr.upload.addEventListener('progress', (event) => {
          if (event.lengthComputable) {
            uploadProgress.value = Math.round((event.loaded / event.total) * 100)
          }
        })

        // 监听上传完成
        xhr.addEventListener('load', async () => {
          isUploading.value = false
          if (xhr.status === 200) {
            try {
              const result = JSON.parse(xhr.responseText)
            
            if (result.code === 200 && result.data && result.data.fileUrl) {
              const fileMessage = `[文件]${result.data.fileName}|${result.data.fileUrl}|${formatFileSize(result.data.fileSize)}`
              await sendMessageWithContent(fileMessage)
            } else {
                ElMessage.error(result.message || '上传失败，请稍后重试')
              }
            } catch (error) {
              console.error('解析响应失败:', error)
              ElMessage.error('上传失败，请稍后重试')
            }
          } else {
            ElMessage.error('上传失败，请稍后重试')
          }
        })

        // 监听上传错误
        xhr.addEventListener('error', () => {
          isUploading.value = false
          ElMessage.error('上传失败，请检查网络连接')
        })

        // 发送请求
        xhr.send(formData)
      } catch (error) {
        isUploading.value = false
        console.error('上传文件失败:', error)
        ElMessage.error('上传文件失败，请稍后重试')
      }
    }
  }
  input.click()
}

// 语音录制相关变量
let mediaRecorder = null
let audioChunks = []
let recordingInterval = null

// 切换语音录制
const toggleVoiceRecord = async () => {
  if (isRecording.value) {
    // 停止录制
    stopRecording()
  } else {
    // 开始录制
    await startRecording()
  }
}

// 开始录制
const startRecording = async () => {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    mediaRecorder = new MediaRecorder(stream)
    audioChunks = []
    
    mediaRecorder.ondataavailable = (event) => {
      if (event.data.size > 0) {
        audioChunks.push(event.data)
      }
    }
    
    mediaRecorder.onstop = async () => {
      await processRecording()
      // 停止所有音频轨道
      stream.getTracks().forEach(track => track.stop())
    }
    
    mediaRecorder.start()
    isRecording.value = true
    recordingTime.value = 0
    
    // 开始计时
    recordingInterval = setInterval(() => {
      recordingTime.value++
    }, 1000)
    
    ElMessage.success('开始录音')
  } catch (error) {
    console.error('录音失败:', error)
    ElMessage.error('录音失败，请检查麦克风权限')
  }
}

// 停止录制
const stopRecording = () => {
  if (mediaRecorder && mediaRecorder.state === 'recording') {
    mediaRecorder.stop()
  }
  
  isRecording.value = false
  
  if (recordingInterval) {
    clearInterval(recordingInterval)
    recordingInterval = null
  }
}

// 语音转文字功能
const transcribeAudio = async (audioBlob) => {
  try {
    // 检查浏览器是否支持SpeechRecognition
    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
    if (!SpeechRecognition) {
      return null
    }

    // 创建SpeechRecognition实例
    const recognition = new SpeechRecognition()
    recognition.lang = 'zh-CN' // 设置为中文
    recognition.continuous = false
    recognition.interimResults = false

    // 将音频Blob转换为URL
    const audioUrl = URL.createObjectURL(audioBlob)

    // 使用AudioContext和MediaElementSourceNode来处理音频
    const audio = new Audio(audioUrl)
    const audioContext = new (window.AudioContext || window.webkitAudioContext)()
    const source = audioContext.createMediaElementSource(audio)

    // 这里需要使用更复杂的方法来将音频数据传递给SpeechRecognition
    // 由于浏览器安全限制，直接从音频文件进行语音识别可能会受限
    // 这里我们使用简化的方法，仅作为示例

    return new Promise((resolve) => {
      // 由于浏览器安全限制，我们暂时返回null
      // 在实际应用中，可能需要使用后端API来进行语音识别
      setTimeout(() => {
        resolve(null)
      }, 1000)
    })
  } catch (error) {
    console.error('语音转文字失败:', error)
    return null
  }
}

// 处理录制完成的音频
const processRecording = async () => {
  try {
    if (audioChunks.length === 0) {
      ElMessage.error('录音失败，请重试')
      return
    }
    
    const audioBlob = new Blob(audioChunks, { type: 'audio/wav' })
    
    // 显示上传进度对话框
    uploadFileName.value = `voice_${Date.now()}.wav`
    uploadProgress.value = 0
    isUploading.value = true

    // 上传音频文件
    const xhr = new XMLHttpRequest()
    xhr.open('POST', 'http://localhost:8083/api/files/upload')
    xhr.setRequestHeader('Authorization', `Bearer ${localStorage.getItem('token')}`)

    // 监听上传进度
    xhr.upload.addEventListener('progress', (event) => {
      if (event.lengthComputable) {
        uploadProgress.value = Math.round((event.loaded / event.total) * 100)
      }
    })

    // 监听上传完成
    xhr.addEventListener('load', async () => {
      isUploading.value = false
      if (xhr.status === 200) {
        try {
          const result = JSON.parse(xhr.responseText)
          
          if (result.code === 200 && result.data && result.data.fileUrl) {
            let transcript = null
            try {
              transcript = await transcribeAudio(audioBlob)
            } catch (error) {
              console.error('语音转文字失败:', error)
            }

            let voiceMessage = `[语音]${result.data.fileUrl}|${formatTimeDuration(recordingTime.value)}`
            if (transcript) {
              voiceMessage += `|${transcript}`
            }
            
            await sendMessageWithContent(voiceMessage)
          } else {
            ElMessage.error(result.message || '上传失败，请稍后重试')
          }
        } catch (error) {
          console.error('解析响应失败:', error)
          ElMessage.error('上传失败，请稍后重试')
        }
      } else {
        ElMessage.error('上传失败，请稍后重试')
      }
    })

    // 监听上传错误
    xhr.addEventListener('error', () => {
      isUploading.value = false
      ElMessage.error('上传失败，请检查网络连接')
    })

    // 创建FormData并发送
    const formData = new FormData()
    formData.append('file', audioBlob, `voice_${Date.now()}.wav`)
    xhr.send(formData)
  } catch (error) {
    isUploading.value = false
    console.error('处理录音失败:', error)
    ElMessage.error('发送语音失败，请稍后重试')
  } finally {
    recordingTime.value = 0
  }
}







// 预览图片
const previewImage = (imageUrl) => {
  if (!imageUrl) return
  
  imageList.value = [imageUrl]
  showImageViewer.value = true
}







// 下载文件
const downloadFile = (fileUrl, fileName) => {
  if (!fileUrl) return
  
  // 创建下载链接
  const link = document.createElement('a')
  link.href = fileUrl
  link.download = fileName
  link.target = '_blank'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}





// 语音播放状态管理
const playingVoice = ref(null)
const audioElements = ref({})

// 播放语音
const playVoice = (messageId, voiceUrl) => {
  if (!voiceUrl) return
  
  // 停止当前播放的语音
  if (playingVoice.value && audioElements.value[playingVoice.value]) {
    audioElements.value[playingVoice.value].pause()
    audioElements.value[playingVoice.value].currentTime = 0
  }
  
  // 开始播放新语音
  if (!audioElements.value[messageId]) {
    const audio = new Audio(voiceUrl)
    audioElements.value[messageId] = audio
    
    audio.onended = () => {
      playingVoice.value = null
    }
  }
  
  const audio = audioElements.value[messageId]
  audio.play()
  playingVoice.value = messageId
}

// 撤回消息
const recallMessage = async (message) => {
  if (!message || !message.id) return
  
  try {
    const response = await messageApi.recallMessage(message.id)
    if (response === true) {
      const index = currentMessages.value.findIndex(m => m.id === message.id)
      if (index > -1) {
            currentMessages.value[index].content = '你撤回了一条消息'
            currentMessages.value[index].status = 1
          }
          ElMessage.success('消息已撤回')
    }
  } catch (error) {
    console.error('撤回消息失败:', error)
    ElMessage.error(error.message || '撤回消息失败，请稍后重试')
  }
}

// 消息转发相关变量
const showForwardDialog = ref(false)
const selectedForwardUser = ref(null)
const forwardMessage = ref(null)
const forwardUsers = ref([])

// 显示消息操作菜单
const showMessageMenu = (event, message) => {
  event.stopPropagation()
  event.preventDefault() // 阻止浏览器默认右键菜单
  
  // 如果消息已撤回，不显示操作菜单
  if (message.status === 1) {
    return
  }
  
  // 创建遮罩层
  const overlay = document.createElement('div')
  overlay.style.cssText = `
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: transparent;
    z-index: 1999;
  `
  
  // 创建菜单容器 - 微信电脑版风格
  const menuContainer = document.createElement('div')
  
  // 计算菜单位置 - 更准确地显示在消息上方
  const menuTop = event.clientY - 30 // 向上偏移30px，显示在消息上方
  const menuLeft = event.clientX - 90 // 向左偏移，使菜单居中显示
  
  menuContainer.style.cssText = `
    position: fixed;
    top: ${menuTop}px;
    left: ${menuLeft}px;
    background: rgba(0, 0, 0, 0.7);
    border-radius: 6px;
    padding: 8px 0;
    z-index: 2000;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
    min-width: 180px;
  `
  
  // 存储元素引用
  const elementsToRemove = {
    menuContainer,
    overlay
  }
  
  // 关闭菜单函数
  const closeMenu = () => {
    try {
      if (document.body.contains(elementsToRemove.menuContainer)) {
        document.body.removeChild(elementsToRemove.menuContainer)
      }
      if (document.body.contains(elementsToRemove.overlay)) {
        document.body.removeChild(elementsToRemove.overlay)
      }
    } catch (error) {
      console.error('关闭菜单失败:', error)
    }
  }
  
  // 菜单项配置 - 微信电脑版风格
  const menuItems = []
  
  // 添加引用选项
  if (message.status !== 1) {
    menuItems.push({
      text: '引用',
      callback: () => {
        quoteMessage(message)
        closeMenu()
      }
    })
  }
  
  // 添加撤回选项（只对自己发送的消息）
  if (isMyMessage(message) && message.status !== 1) {
    menuItems.push({
      text: '撤回',
      callback: () => {
        recallMessage(message)
        closeMenu()
      }
    })
  }
  
  // 创建菜单项
  menuItems.forEach(item => {
    const menuItem = document.createElement('div')
    menuItem.style.cssText = `
      display: flex;
      align-items: center;
      padding: 8px 20px;
      cursor: pointer;
      transition: background-color 0.2s;
      font-size: 14px;
      color: white;
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    `
    
    // 悬停效果
    menuItem.onmouseover = () => {
      menuItem.style.backgroundColor = 'rgba(255, 255, 255, 0.15)'
    }
    
    menuItem.onmouseout = () => {
      menuItem.style.backgroundColor = 'transparent'
    }
    
    // 点击事件
    menuItem.onclick = () => {
      try {
        item.callback()
      } catch (error) {
        console.error('菜单项点击失败:', error)
      }
    }
    
    // 文本
    const text = document.createTextNode(item.text)
    menuItem.appendChild(text)
    menuContainer.appendChild(menuItem)
  })
  
  // 遮罩层点击事件
  overlay.onclick = closeMenu
  
  // 添加到页面
  document.body.appendChild(overlay)
  document.body.appendChild(menuContainer)
}

// 准备转发消息
const prepareForwardMessage = (message) => {
  forwardMessage.value = message
  loadForwardUsers()
  showForwardDialog.value = true
}

// 加载可转发的用户列表
const loadForwardUsers = async () => {
  try {
    const response = await messageApi.getConversations()
    const conversations = Array.isArray(response) ? response : (response.data || [])
    forwardUsers.value = conversations.map(item => ({
      id: item.id,
      username: item.user.username,
      avatar: item.user.avatar
    }))
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  }
}

// 执行消息转发
const forwardSelectedMessage = async () => {
  if (!selectedForwardUser.value || !forwardMessage.value) {
    ElMessage.warning('请选择转发目标')
    return
  }
  
  try {
    // 构造转发消息内容
    const forwardedContent = `[转发消息]\n${forwardMessage.value.content}`
    
    // 发送转发消息
    await messageApi.sendMessage(selectedForwardUser.value, forwardedContent)
    
    ElMessage.success('消息转发成功')
    showForwardDialog.value = false
    selectedForwardUser.value = null
    forwardMessage.value = null
  } catch (error) {
    console.error('转发消息失败:', error)
    ElMessage.error('转发消息失败，请稍后重试')
  }
}

// 消息引用相关变量
const quotedMessage = ref(null)
const showQuoteButton = ref(false)

// 智能辅助功能相关变量
const replySuggestions = ref([])
const showReplySuggestions = ref(false)
const isGeneratingSuggestions = ref(false)
const translatedMessage = ref(null)
const messageSummary = ref(null)
const chatBotResponse = ref(null)
const showChatBot = ref(false)

// 使用回复建议
const useReplySuggestion = (suggestion) => {
  messageInput.value = suggestion
  showReplySuggestions.value = false
}

// 生成回复建议
const generateSuggestions = async (message) => {
  if (!message || !message.content) return
  
  try {
    isGeneratingSuggestions.value = true
    // 构建对话历史
    const history = currentMessages.value
      .filter(msg => msg.content) // 过滤空消息
      .map(msg => ({
        role: isMyMessage(msg) ? 'user' : 'assistant',
        content: msg.content
      }))
      .slice(-10) // 只保留最近10条消息
    
    // 检查当前用户是否是卖家
    let userRole = '买家'
    if (selectedConversation && selectedConversation.user && message.transaction) {
      // 从交易信息中判断用户角色
      const currentUserId = getCurrentUser().id
      if (message.transaction.sellerId === currentUserId) {
        userRole = '卖家'
      } else if (message.transaction.buyerId === currentUserId) {
        userRole = '买家'
      }
    }
    
    const suggestions = await generateReplySuggestions(message.content, history, userRole)
    replySuggestions.value = suggestions
    showReplySuggestions.value = suggestions.length > 0
  } catch (error) {
    console.error('生成回复建议失败:', error)
  } finally {
    isGeneratingSuggestions.value = false
  }
}

// 翻译消息
const translateMessageContent = async (message) => {
  if (!message || !message.content) return
  
  try {
    const translated = await translateMessage(message.content)
    translatedMessage.value = translated
    ElMessage.success('消息翻译完成')
  } catch (error) {
    console.error('翻译消息失败:', error)
    ElMessage.error('翻译失败，请稍后重试')
  }
}

// 生成消息摘要
const summarizeMessageContent = async (messages) => {
  if (!messages || messages.length === 0) return
  
  try {
    const content = messages.map(m => m.content).join('\n')
    const summary = await summarizeMessage(content)
    messageSummary.value = summary
    ElMessage.success('消息摘要生成完成')
  } catch (error) {
    console.error('生成消息摘要失败:', error)
    ElMessage.error('摘要生成失败，请稍后重试')
  }
}

// 与聊天机器人对话
const chatWithBotAssistant = async (message) => {
  if (!message) return
  
  try {
    const response = await chatWithBot(message)
    chatBotResponse.value = response
    showChatBot.value = true
  } catch (error) {
    console.error('聊天机器人对话失败:', error)
    ElMessage.error('对话失败，请稍后重试')
  }
}

// 引用消息
const quoteMessage = (message) => {
  quotedMessage.value = message
  showQuoteButton.value = false
}

// 取消引用
const cancelQuote = () => {
  quotedMessage.value = null
}

// 提取引用消息内容
const extractQuotedContent = (content) => {
  if (!content) return ''
  const lines = content.split('\n')
  const quotedContent = []
  let inQuote = false
  
  for (const line of lines) {
    if (line === '[引用消息]') {
      inQuote = true
      continue
    }
    if (line === '[引用结束]') {
      inQuote = false
      break
    }
    if (inQuote) {
      // 检查是否是图片消息或图片URL
      if (line.startsWith('[图片]') || isImageUrl(line)) {
        quotedContent.push('[图片]')
      } 
      // 检查是否是文件消息
      else if (line.startsWith('[文件]')) {
        quotedContent.push('[文件]')
      } 
      // 检查是否是语音消息
      else if (line.startsWith('[语音]')) {
        quotedContent.push('[语音]')
      } else {
        quotedContent.push(line)
      }
    }
  }
  
  return quotedContent.join('\n').trim()
}

// 检查是否是图片URL
const isImageUrl = (url) => {
  if (!url || typeof url !== 'string') return false
  
  // 检查是否以http或https开头
  if (!url.startsWith('http://') && !url.startsWith('https://')) return false
  
  // 检查是否包含常见的图片文件扩展名
  const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.webp', '.bmp', '.svg']
  const lowerUrl = url.toLowerCase()
  
  return imageExtensions.some(ext => lowerUrl.includes(ext))
}

// 格式化消息内容，处理图片URL、文件消息和语音消息
const formatMessageContent = (content) => {
  if (!content) return ''
  
  // 检查是否是图片消息或图片URL
  if (content.startsWith('[图片]') || isImageUrl(content)) {
    return '[图片]'
  }
  
  // 检查是否是文件消息
  if (content.startsWith('[文件]')) {
    return '[文件]'
  }
  
  // 检查是否是语音消息
  if (content.startsWith('[语音]')) {
    return '[语音]'
  }
  
  return content
}

// 提取原始消息内容
const extractOriginalContent = (content) => {
  if (!content) return ''
  const lines = content.split('\n')
  const originalContent = []
  let afterQuote = false
  
  for (const line of lines) {
    if (line === '[引用结束]') {
      afterQuote = true
      continue
    }
    if (afterQuote) {
      originalContent.push(line)
    }
  }
  
  return originalContent.join('\n').trim()
}

// 发送带引用的消息
const sendQuotedMessage = async () => {
  if (!messageInput.value.trim() || !selectedConversationId.value || !quotedMessage.value) {
    return
  }
  
  try {
    // 构造带引用的消息内容
    const quotedContent = `[引用消息]\n${quotedMessage.value.content}\n[引用结束]\n${messageInput.value.trim()}`
    
    // 获取当前登录用户信息
    const savedUserInfo = localStorage.getItem('userInfo')
    const currentUser = savedUserInfo ? JSON.parse(savedUserInfo) : { id: 0, username: '当前用户' }
    
    // 添加到当前消息列表
    const tempMessage = {
      id: Date.now(), // 临时ID
      senderId: currentUser.id,
      content: quotedContent,
      createdAt: new Date().toISOString(),
      status: 'sending'
    }
    currentMessages.value.push(tempMessage)
    
    // 尝试使用WebSocket发送消息
    const webSocketSent = false; // 强制使用HTTP API发送消息
    
    if (!webSocketSent) {
      const response = await messageApi.sendMessage(selectedConversationId.value, quotedContent)
      const sentMessage = response
      
      const tempIndex = currentMessages.value.findIndex(m => m.id === tempMessage.id)
      if (tempIndex > -1 && sentMessage && sentMessage.id) {
        currentMessages.value.splice(tempIndex, 1, sentMessage)
      }
    }
    
    // 清空输入框和引用
    messageInput.value = ''
    quotedMessage.value = null
    
    // 滚动到底部
    setTimeout(() => {
      if (messagesContainer.value) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
        messagesContainer.value.offsetHeight
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }, 100)
    
    // 重新加载对话列表
    loadConversations()
  } catch (error) {
    console.error('发送引用消息失败:', error)
    ElMessage.error('发送消息失败')
  }
}

// 停止播放语音
const stopVoice = (messageId) => {
  if (audioElements.value[messageId]) {
    audioElements.value[messageId].pause()
    audioElements.value[messageId].currentTime = 0
    playingVoice.value = null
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

// 确认交易 - 卖家操作，将状态从0改为1
const confirmTransaction = async (transactionId) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, 1)
    ElMessage.success('交易确认成功')
    // 重新加载消息列表，更新交易状态
    await loadMessages(selectedConversationId.value)
  } catch (error) {
    console.error('确认交易失败:', error)
    ElMessage.error('确认交易失败')
  }
}

// 取消交易 - 将状态改为3
const cancelTransaction = async (transactionId) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, 3)
    ElMessage.success('交易已取消')
    // 重新加载消息列表，更新交易状态
    await loadMessages(selectedConversationId.value)
  } catch (error) {
    console.error('取消交易失败:', error)
    ElMessage.error('取消交易失败')
  }
}

// 标记交易已完成 - 将状态改为2
const markAsCompleted = async (transactionId) => {
  try {
    await transactionApi.updateTransactionStatus(transactionId, 2)
    ElMessage.success('交易已完成')
    // 重新加载消息列表，更新交易状态
    await loadMessages(selectedConversationId.value)
  } catch (error) {
    console.error('标记完成失败:', error)
    ElMessage.error('标记完成失败')
  }
}

// 获取交易详情
const getTransactionDetail = async (transactionId) => {
  try {
    const transaction = await transactionApi.getTransactionDetail(transactionId)
    return transaction
  } catch (error) {
    console.error('获取交易详情失败:', error)
    return null
  }
}

// 删除对话
const deleteConversation = async (conversationId) => {
  ElMessageBox.confirm('确定要删除这条对话吗？删除后聊天记录将不可恢复，但交易记录仍会在个人中心显示。', '删除提醒', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      // 调用后端API删除对话
      await messageApi.deleteConversation(conversationId)
      
      const index = conversations.value.findIndex(c => c.id === conversationId)
      if (index > -1) {
        // 从对话列表中移除
        conversations.value.splice(index, 1)
        
        // 如果删除的是当前选中的对话，清空相关状态
        if (selectedConversationId.value === conversationId) {
          selectedConversationId.value = null
          selectedConversation.value = null
          currentMessages.value = []
        }
        
        // 显示删除成功提示
        ElMessage.success('对话已删除，聊天记录已清除')
      }
    } catch (error) {
      console.error('删除对话失败:', error)
      ElMessage.error('删除对话失败，请稍后重试')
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

// 为交易消息添加商品图片和交易详情
const addProductImagesToMessages = async () => {
  for (const message of currentMessages.value) {
    if (isTransactionMessage(message) && !message.productImage) {
      const productName = extractProductName(message.content)
      if (productName) {
        const productImage = await getProductImage(productName)
        message.productImage = productImage
      }
    }
    
    // 为交易消息获取交易详情
    if (isTransactionMessage(message)) {
      const transactionId = extractTransactionId(message)
      if (transactionId) {
        const transaction = await getTransactionDetail(transactionId)
        if (transaction) {
          message.transaction = transaction
        }
      }
    }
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

// 更新对话列表
const updateConversationList = (message) => {
  const senderId = message.senderId
  const conversationIndex = conversations.value.findIndex(conv => conv.user.id === senderId)
  
  if (conversationIndex !== -1) {
    // 更新现有对话
    const conversation = conversations.value[conversationIndex]
    conversation.lastMessage = message.content
    conversation.lastMessageTime = message.sentAt || new Date().toISOString()
    conversation.unreadCount = (conversation.unreadCount || 0) + 1
    
    // 将对话移到列表顶部
    conversations.value.splice(conversationIndex, 1)
    conversations.value.unshift(conversation)
  } else {
    // 创建新对话
    const newConversation = {
      id: senderId,
      user: {
        id: senderId,
        username: message.senderUsername || `用户${senderId}`
      },
      lastMessage: message.content,
      lastMessageTime: message.sentAt || new Date().toISOString(),
      unreadCount: 1
    }
    conversations.value.unshift(newConversation)
  }
}

// 显示消息通知
const showMessageNotification = (message) => {
  ElMessage({
    message: `收到来自 ${message.senderUsername || `用户${message.senderId}`} 的消息`,
    type: 'info',
    showClose: true,
    duration: 3000
  })
}

// 生命周期
onMounted(async () => {
  // 先加载对话列表
  await loadConversations()
  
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

// 组件卸载时移除事件监听器
onUnmounted(() => {
  if (window.removeEventListener) {
    window.removeEventListener('newMessage', handleNewMessage)
  }
})
</script>

<style scoped>
/* 消息操作菜单 */
.message-menu-box {
  .el-message-box__content {
    padding: 0;
  }
}

/* 转发消息对话框 */
.forward-user-list {
  max-height: 400px;
  overflow-y: auto;
}

.user-radio-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.user-radio-item {
  display: block;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.3s;
  cursor: pointer;
  
  &:hover {
    background-color: #f5f7fa;
  }
  
  .el-radio__input {
    margin-right: 12px;
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  flex-shrink: 0;
}

.user-details {
  flex: 1;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.no-users {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}

.forward-loading {
  padding: 20px 0;
}

/* 智能回复建议样式 */
.reply-suggestions {
  background-color: #f0f9ff;
  border: 1px solid #e0f2fe;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 10px;
  animation: slideInUp 0.3s ease-out;
}

.reply-suggestions-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 600;
  color: #0284c7;
}

.reply-suggestions-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.reply-suggestion-btn {
  background-color: #ffffff;
  border: 1px solid #bae6fd;
  border-radius: 16px;
  padding: 6px 16px;
  font-size: 13px;
  color: #0369a1;
  transition: all 0.2s ease;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.reply-suggestion-btn:hover {
  background-color: #e0f2fe;
  border-color: #0ea5e9;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(14, 165, 233, 0.2);
}

/* 引用消息样式 */
.quoted-message {
  background-color: #f5f7fa;
  border-left: 4px solid #409eff;
  border-radius: 4px;
  padding: 10px;
  margin-bottom: 10px;
  font-size: 14px;
  max-height: 120px;
  overflow-y: auto;
}

.quoted-message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.quoted-message-author {
  font-weight: 500;
  color: #409eff;
  font-size: 12px;
}

.cancel-quote-btn {
  padding: 0;
  margin: 0;
  font-size: 12px;
  color: #909399;
  
  &:hover {
    color: #f56c6c;
  }
}

.quoted-message-content {
  color: #606266;
  line-height: 1.4;
  font-size: 13px;
  white-space: pre-wrap;
  word-break: break-word;
}

/* 微信风格的引用消息样式 */
.quoted-message-wechat {
  background-color: #f0f0f0;
  border-radius: 8px;
  padding: 8px 12px;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.4;
  max-width: 100%;
  word-wrap: break-word;
}

.quoted-message-wechat .quoted-message-author {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
  display: block;
  font-weight: normal;
}

.quoted-message-wechat .quoted-message-content {
  font-size: 13px;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.4;
}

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
  background: white;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s ease;
}

/* 侧边栏 */
.sidebar {
  width: 360px;
  background: linear-gradient(180deg, #ffffff 0%, #fafafa 100%);
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.03);
}

/* 侧边栏头部 */
.sidebar-header {
  padding: 24px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(180deg, #ffffff 0%, #f8f8f8 100%);
}

.sidebar-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 4px;
  line-height: 1.2;
}

.sidebar-description {
  font-size: 13px;
  color: #666666;
  opacity: 0.9;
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
  background: #ffffff;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  font-size: 14px;
  color: #1a1a1a;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
}

.message-search:focus {
  border-color: #ff7a00;
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.1);
  background: #ffffff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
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
  padding: 16px;
  border-radius: 12px;
  margin: 6px 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  background: #ffffff;
  border: 1px solid transparent;
  /* 确保布局正确 */
  flex-wrap: nowrap;
  gap: 16px;
}

.message-item:hover {
  background: linear-gradient(135deg, #f9f9f9 0%, #f0f0f0 100%);
  border-color: #e0e0e0;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.message-item.active {
  background: linear-gradient(135deg, #fff8f0 0%, #fff0e0 100%);
  border-color: #ffd0b0;
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.15);
  border-left: 4px solid #ff7a00;
}

/* 用户头像 */
.user-avatar {
  position: relative;
  margin-right: 16px;
  flex-shrink: 0;
  margin-top: 4px;
}

/* 在线状态指示器 */
.online-indicator {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #10b981;
  border: 3px solid #ffffff;
  box-shadow: 0 0 0 1px rgba(16, 185, 129, 0.3);
  transition: all 0.3s ease;
  animation: pulse 2s infinite;
}

.online-indicator.online {
  background: #10b981;
  box-shadow: 0 0 0 1px rgba(16, 185, 129, 0.3);
  animation: pulse 2s infinite;
}

.online-indicator.offline {
  background: #9ca3af;
  box-shadow: 0 0 0 1px rgba(156, 163, 175, 0.3);
  animation: none;
}

/* 在线状态脉冲动画 */
@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.4);
  }
  70% {
    box-shadow: 0 0 0 6px rgba(16, 185, 129, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(16, 185, 129, 0);
  }
}

/* 消息内容包装器 */
.message-content-wrapper {
  flex: 1;
  min-width: 0;
  margin-right: 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  /* 确保内容可见 */
  visibility: visible !important;
  opacity: 1 !important;
  display: flex !important;
}

/* 消息头部 */
.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2px;
}

/* 用户名 */
.username {
  font-size: 16px;
  font-weight: 700;
  color: #1a1a1a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.3s ease;
}

.message-item:hover .username {
  color: #ff7a00;
}

/* 消息时间 */
.time {
  font-size: 12px;
  color: #999999;
  flex-shrink: 0;
  transition: color 0.3s ease;
}

.message-item:hover .time {
  color: #666666;
}

/* 最新消息 */
.last-message {
  font-size: 14px;
  color: #666666;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
  transition: color 0.3s ease;
}

.message-item:hover .last-message {
  color: #444444;
}

.message-item.active .last-message {
  color: #333333;
}

/* 未读计数 */
.unread-count {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 12px;
  font-weight: 700;
  min-width: 24px;
  height: 24px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 8px;
  margin-top: 8px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(255, 122, 0, 0.3);
  transition: all 0.3s ease;
}

.message-item:hover .unread-count {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.4);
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

.status-dot.online {
  background: #10b981;
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.2);
}

.status-dot.offline {
  background: #9ca3af;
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
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  display: flex;
  flex-direction: column;
  gap: 16px;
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

/* 消息容器 - 基础flex布局 */
.message {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
}

/* 对方消息 - 左侧 */
.message.other-message {
  justify-content: flex-start;
}

/* 自己消息 - 右侧 */
.message.my-message {
  justify-content: flex-end;
  /* 移除 flex-direction: row-reverse，因为模板已经调整了顺序 */
  align-items: flex-start;
}

/* 消息头像 - 确保显示 */
.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  align-self: flex-start;
  flex-shrink: 0;
  border: 2px solid #ffffff;
  background: white;
  z-index: 10;
  display: block !important;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

/* 对方消息的头像样式 */
.message.other-message .message-avatar {
  margin: 4px 12px 0 0;
}

/* 自己消息的头像样式 */
.message.my-message .message-avatar {
  margin: 4px 0 0 12px;
}

.message:hover .message-avatar {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 自定义头像样式 */
.custom-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border: 2px solid #ffffff;
  border-radius: 50%;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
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
  transition: transform 0.3s ease;
}

.avatar-image:hover img {
  transform: scale(1.1);
}

/* 头像占位符样式 */
.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f0f0 0%, #e0e0e0 100%);
  color: #666666;
  font-size: 18px;
  font-weight: 700;
}

.avatar-placeholder span {
  font-size: 16px;
  font-weight: 700;
  color: #444444;
}

/* 头像图标样式 */
.avatar-placeholder el-icon {
  font-size: 18px;
  color: #ff7a00;
}

/* 消息内容包装器 */
.message-content-wrapper {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  flex-shrink: 0;
}

/* 自己消息的内容包装器 */
.message.my-message .message-content-wrapper {
  align-items: flex-end;
}

/* 消息气泡 */
.message-bubble {
  position: relative;
  border-radius: 18px;
  padding: 14px 18px;
  font-size: 15px;
  line-height: 1.6;
  word-wrap: break-word;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  max-width: 100%;
}

/* 对方消息气泡 */
.other-bubble {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  color: #1a1a1a;
  border: 1px solid #e0e0e0;
  border-bottom-left-radius: 6px;
}

.other-bubble:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-1px);
}

/* 自己消息气泡 */
.my-bubble {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-bottom-right-radius: 6px;
}

.my-bubble:hover {
  box-shadow: 0 6px 18px rgba(255, 122, 0, 0.35);
  transform: translateY(-1px);
}

/* 消息文本 */
.message-text {
  word-wrap: break-word;
  margin-bottom: 6px;
}

/* 消息时间 */
.message-time {
  font-size: 11px;
  opacity: 0.7;
  transition: opacity 0.3s ease;
}

.message:hover .message-time {
  opacity: 1;
}

/* 消息时间 */
.message.other-message .message-time {
  color: #999999;
  text-align: left;
}

.message.my-message .message-time {
  color: rgba(255, 255, 255, 0.9);
  text-align: right;
}

/* 交易消息样式 */
.transaction-message-wrapper {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin: 0 12px;
  width: 100%;
  animation: fadeInUp 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.transaction-message-content {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  padding: 18px;
  width: fit-content;
  max-width: 85%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(5px);
}

.transaction-message-content:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
  border-color: #ffd0b0;
}

.transaction-header {
  margin-bottom: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.transaction-title {
  font-size: 14px;
  color: #666666;
  margin-bottom: 4px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.transaction-item {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 18px;
  padding: 16px;
  background: linear-gradient(135deg, #f9fafb 0%, #f0f0f0 100%);
  border-radius: 10px;
  border: 1px solid #e8e8e8;
}

.product-image {
  width: 90px;
  height: 90px;
  border-radius: 8px;
  overflow: hidden;
  background: white;
  border: 2px solid #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.product-image:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.15);
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999999;
  font-size: 32px;
  background: linear-gradient(135deg, #f0f0f0 0%, #e0e0e0 100%);
}

.product-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-name {
  font-size: 16px;
  color: #1a1a1a;
  font-weight: 600;
  margin-bottom: 6px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-price {
  font-size: 22px;
  color: #ff7a00;
  font-weight: 700;
  margin-bottom: 4px;
}

.transaction-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.transaction-actions .el-button {
  padding: 8px 20px;
  font-size: 14px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.transaction-actions .el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 商品分享消息样式 */
.product-share-message-wrapper {
  display: flex;
  flex-direction: column;
  margin: 0 12px;
  width: 100%;
  animation: fadeInUp 0.4s cubic-bezier(0.4, 0, 0.2, 1);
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
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  padding: 12px;
  width: fit-content;
  max-width: 90%;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 自己消息样式 */
.product-share-message-wrapper.my-message .product-share-message-content {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-color: #ff7a00;
}

.product-share-message-wrapper.my-message .product-card {
  background: rgba(255, 255, 255, 0.98);
}

.product-share-message-content:hover {
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.product-card {
  display: flex;
  gap: 14px;
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.product-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.product-card-image {
  width: 110px;
  height: 110px;
  flex-shrink: 0;
  background: white;
  border: 1px solid #e0e0e0;
  overflow: hidden;
  position: relative;
  border-radius: 6px;
}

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
  background: linear-gradient(135deg, #f5f5f5 0%, #e8e8e8 100%);
  z-index: 1;
  transition: all 0.3s ease;
}

.product-card-image .product-image {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 2;
}

.product-card:hover .product-image {
  transform: scale(1.08);
}

.product-card-info {
  flex: 1;
  padding: 14px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-card-title {
  font-size: 15px;
  color: #1a1a1a;
  font-weight: 600;
  line-height: 1.4;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-card-price {
  font-size: 22px;
  color: #ff7a00;
  font-weight: 700;
  margin-bottom: 12px;
  line-height: 1;
}

/* 自己消息的价格颜色 */
.product-share-message-wrapper.my-message .product-card-price {
  color: #ff7a00;
}

.product-card-actions {
  display: flex;
  gap: 10px;
  margin-top: 8px;
}

.product-card-actions .el-button {
  padding: 6px 16px;
  font-size: 13px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.product-card-actions .el-button[type="info"] {
  background: #f1f8ff;
  color: #0366d6;
  border: 1px solid #c6e0ff;
}

.product-card-actions .el-button[type="info"]:hover {
  background: #e1f0ff;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(3, 102, 214, 0.2);
}

.product-card-actions .el-button[type="primary"] {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
}

.product-card-actions .el-button[type="primary"]:hover {
  background: linear-gradient(135deg, #e66a00 0%, #ff8c1a 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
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
  line-clamp: 2;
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
  line-clamp: 2;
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
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  animation: dialogFadeIn 0.3s ease-out;
  transition: all 0.3s ease;
}

.product-detail-dialog:hover {
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
}

.product-detail-dialog .el-dialog__body {
  padding: 0;
  background-color: #ffffff;
}

.product-detail-content {
  display: flex;
  flex-direction: column;
  gap: 0;
  animation: contentSlideIn 0.4s ease-out;
}

/* 对话框动画 */
@keyframes dialogFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px) scale(0.95);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  }
}

/* 内容滑入动画 */
@keyframes contentSlideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 对话框按钮样式优化 */
.product-detail-dialog .el-dialog__footer {
  padding: 24px 32px;
  background: linear-gradient(135deg, #ffffff 0%, #fafafa 100%);
  border-top: 1px solid #e5e7eb;
  border-radius: 0 0 16px 16px;
}

.dialog-footer .el-button {
  padding: 10px 24px;
  font-size: 14px;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.dialog-footer .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.dialog-footer .primary-button {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  color: white;
}

.dialog-footer .primary-button:hover {
  background: linear-gradient(135deg, #e66a00 0%, #ff8c1a 100%);
  box-shadow: 0 6px 18px rgba(255, 122, 0, 0.3);
}

.dialog-footer .cancel-button {
  border-color: #e5e7eb;
  color: #6b7280;
  background: white;
}

.dialog-footer .cancel-button:hover {
  background: #f3f4f6;
  border-color: #d1d5db;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 响应式设计 */
@media (max-width: 768px) {
  /* 调整弹窗宽度 */
  .product-detail-dialog {
    width: 95% !important;
    margin: 10px auto !important;
  }
  
  /* 调整商品头部区域 */
  .product-header {
    padding: 20px 24px 16px;
  }
  
  .product-title {
    font-size: 20px;
  }
  
  .product-price {
    font-size: 28px;
  }
  
  /* 调整商品图片和信息布局 - 从横向变为纵向 */
  .product-main-info {
    flex-direction: column;
    gap: 24px;
    padding: 24px;
  }
  
  /* 调整商品图片区域 */
  .product-image-section {
    width: 100%;
    max-width: 320px;
    margin: 0 auto;
  }
  
  .product-image-container {
    height: 200px;
  }
  
  /* 调整商品描述区域 */
  .product-description-container {
    padding: 20px 24px;
  }
  
  .section-title {
    font-size: 18px;
  }
  
  .product-description {
    padding: 16px;
    font-size: 14px;
  }
  
  /* 调整对话框底部按钮 */
  .product-detail-dialog .el-dialog__footer {
    padding: 16px 24px;
  }
  
  .dialog-footer {
    display: flex;
    flex-direction: column-reverse;
    gap: 12px;
  }
  
  .dialog-footer .el-button {
    width: 100%;
  }
}

@media (max-width: 480px) {
  /* 进一步调整小屏幕设备 */
  .product-image-container {
    height: 180px;
  }
  
  .product-title {
    font-size: 18px;
  }
  
  .product-price {
    font-size: 24px;
  }
  
  .info-card {
    padding: 16px;
  }
  
  .info-item {
    margin-bottom: 16px;
    padding-bottom: 16px;
  }
  
  .info-label {
    font-size: 13px;
  }
  
  .info-value {
    font-size: 14px;
  }
  
  .price-value {
    font-size: 20px;
  }
}

/* 商品头部区域 */
.product-header {
  padding: 28px 32px 24px;
  background: linear-gradient(135deg, #fafafa 0%, #f5f5f5 100%);
  border-bottom: 1px solid #e5e7eb;
}

.product-title {
  font-size: 26px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 12px;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price {
  font-size: 36px;
  font-weight: 800;
  color: #ff7a00;
  margin-bottom: 0;
  line-height: 1;
}

/* 商品主信息区域 */
.product-main-info {
  display: flex;
  gap: 32px;
  padding: 32px;
  background-color: #ffffff;
}

/* 商品图片区域 */
.product-image-section {
  flex-shrink: 0;
  width: 240px;
}

.product-image-container {
  width: 100%;
  height: 240px;
  background-color: #fafafa;
  border: 2px solid #f0f0f0;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.product-image-container:hover {
  border-color: #ffd0b0;
  box-shadow: 0 6px 24px rgba(255, 122, 0, 0.12);
  transform: translateY(-2px);
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  transition: transform 0.3s ease;
}

.product-image-container:hover .product-image {
  transform: scale(1.02);
}

/* 图片加载动画 */
.image-loading {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  z-index: 10;
  transition: opacity 0.3s ease;
}

.loading-icon {
  font-size: 40px;
  color: #ff7a00;
  margin-bottom: 12px;
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

/* 图片放大覆盖层 */
.image-zoom-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 60px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.7) 0%, rgba(0, 0, 0, 0) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
  z-index: 20;
}

.image-wrapper:hover .image-zoom-overlay {
  opacity: 1;
}

.image-zoom-overlay .el-icon {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
  padding: 8px;
  border-radius: 50%;
}

.zoom-text {
  color: #ffffff;
  font-size: 14px;
  font-weight: 600;
}

/* 图片占位符 */
.image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  color: #9ca3af;
  padding: 32px;
  text-align: center;
}

.image-placeholder .el-icon {
  font-size: 64px;
  color: #ff7a00;
  margin-bottom: 16px;
  opacity: 0.7;
  transition: all 0.3s ease;
}

.image-placeholder:hover .el-icon {
  opacity: 1;
  transform: scale(1.1);
}

.placeholder-text {
  font-size: 16px;
  color: #6b7280;
  font-weight: 500;
  margin-top: 12px;
}

/* 商品信息区域 */
.product-info-section {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.info-card {
  background: linear-gradient(135deg, #ffffff 0%, #fafafa 100%);
  border-radius: 12px;
  padding: 24px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.info-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-1px);
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f3f4f6;
  transition: all 0.2s ease;
}

.info-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.info-item:hover {
  transform: translateX(4px);
}

.info-label {
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  width: 90px;
  flex-shrink: 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 15px;
  color: #1f2937;
  flex: 1;
  font-weight: 500;
}

.info-value .el-tag {
  font-weight: 600;
  font-size: 13px;
  padding: 6px 14px;
  border-radius: 20px;
  background-color: #f1f5f9;
  color: #334155;
  border-color: #cbd5e1;
}

/* 价格值样式 */
.price-value {
  font-size: 24px;
  font-weight: 700;
  color: #ff7a00;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 商品描述区域 */
.product-description-container {
  background: linear-gradient(135deg, #ffffff 0%, #fafafa 100%);
  border-radius: 12px;
  padding: 28px 32px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border-top: 1px solid #e5e7eb;
  border-bottom: 1px solid #e5e7eb;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #1a1a1a;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #ff7a00;
  display: inline-block;
}

.product-description {
  font-size: 16px;
  color: #4b5563;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  background: #ffffff;
  padding: 24px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  box-shadow: inset 0 2px 8px rgba(0, 0, 0, 0.03);
  transition: all 0.3s ease;
}

.product-description:hover {
  box-shadow: inset 0 4px 12px rgba(0, 0, 0, 0.05);
}

/* 对话框动画 */
@keyframes dialogFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }
  to {
    opacity: 1;
    transform: translateY(0);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  }
}

/* 商品详情加载状态 */
.product-detail-loading {
  padding: 32px;
  background-color: #ffffff;
}

.product-detail-loading .el-skeleton {
  border-radius: 8px;
}

/* 图片包装器 */
.image-wrapper {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* 空描述样式 */
.empty-description {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #9ca3af;
  text-align: center;
  background-color: #f9fafb;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
}

.empty-description .el-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.7;
}

.empty-description span {
  font-size: 16px;
  font-weight: 500;
}

/* 底部按钮 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-button {
  border-radius: 8px;
  padding: 8px 20px;
  font-size: 14px;
}

.primary-button {
  border-radius: 8px;
  padding: 8px 24px;
  font-size: 14px;
  font-weight: 500;
  background-color: #ff7a00;
  border-color: #ff7a00;
}

.primary-button:hover {
  background-color: #ff9533;
  border-color: #ff9533;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .product-main-info {
    gap: 24px;
  }
  
  .product-image-section {
    width: 240px;
  }
  
  .product-image-container {
    height: 240px;
  }
}

@media (max-width: 768px) {
  .product-detail-dialog .el-dialog {
    width: 98% !important;
    margin: 5px auto;
    border-radius: 12px;
  }
  
  .product-header {
    padding: 20px 24px 16px;
  }
  
  .product-title {
    font-size: 22px;
  }
  
  .product-price {
    font-size: 32px;
  }
  
  .product-main-info {
    flex-direction: column;
    gap: 20px;
    padding: 24px;
  }
  
  .product-image-section {
    width: 100%;
    max-width: 320px;
    margin: 0 auto;
  }
  
  .product-image-container {
    height: 240px;
    width: 100%;
  }
  
  .product-description-container {
    padding: 20px 24px;
  }
  
  .section-title {
    font-size: 18px;
  }
  
  .product-description {
    padding: 20px;
    font-size: 15px;
  }
  
  .info-card {
    padding: 20px;
  }
  
  .info-item {
    margin-bottom: 16px;
    padding-bottom: 16px;
  }
}

@media (max-width: 480px) {
  .product-detail-dialog .el-dialog {
    width: 100% !important;
    margin: 0;
    border-radius: 0;
  }
  
  .product-header {
    padding: 16px 20px 12px;
  }
  
  .product-title {
    font-size: 20px;
  }
  
  .product-price {
    font-size: 28px;
  }
  
  .product-main-info {
    padding: 20px;
    gap: 16px;
  }
  
  .product-image-section {
    max-width: 280px;
  }
  
  .product-image-container {
    height: 200px;
  }
  
  .product-description-container {
    padding: 16px 20px;
  }
  
  .product-description {
    padding: 16px;
    font-size: 14px;
  }
  
  .info-card {
    padding: 16px;
  }
  
  .info-label {
    width: 80px;
    font-size: 13px;
  }
  
  .info-value {
    font-size: 14px;
  }
}

/* 输入区域 */
.chat-input {
  position: relative;
  padding: 20px 24px;
  border-top: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.05);
}

/* 输入框容器 */
.input-container {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  max-width: 100%;
}

/* 消息输入框 */
.message-input {
  flex: 1;
  min-height: 48px;
  max-height: 150px;
  padding: 14px 18px;
  border: 1px solid #e0e0e0;
  border-radius: 16px;
  background: #ffffff;
  font-size: 15px;
  color: #1a1a1a;
  line-height: 1.5;
  resize: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.message-input:focus {
  background: #ffffff;
  border-color: #ff7a00;
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.15);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.message-input::placeholder {
  color: #999999;
  font-style: italic;
}

/* 发送按钮 */
.send-btn {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

.send-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #e66a00 0%, #ff8c1a 100%);
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 6px 18px rgba(255, 122, 0, 0.4);
}

.send-btn:active:not(:disabled) {
  transform: translateY(-1px) scale(0.98);
}

.send-btn:disabled {
  background: #d1d5db;
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

/* 发送按钮图标 */
.send-icon {
  font-size: 20px;
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.send-btn:hover:not(:disabled) .send-icon {
  transform: rotate(20deg) scale(1.1);
}

.send-btn:active:not(:disabled) .send-icon {
  transform: rotate(20deg) scale(0.9);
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
/* 移动端优化 */
@media (max-width: 768px) {
  .message-container {
    height: 100vh;
    flex-direction: column;
    border-radius: 0;
    box-shadow: none;
  }
  
  .sidebar {
    width: 100%;
    position: absolute;
    z-index: 1000;
    height: 100%;
    transform: translateX(-100%);
    box-shadow: 4px 0 20px rgba(0, 0, 0, 0.15);
  }
  
  .sidebar.show {
    transform: translateX(0);
  }
  
  .chat-area {
    width: 100%;
    height: 100%;
  }
  
  .message-content {
    max-width: 88%;
    font-size: 14px;
    padding: 12px 16px;
  }
  
  .chat-messages {
    padding: 16px;
    gap: 12px;
  }
  
  .chat-input {
    padding: 16px;
  }
  
  .message-item {
    padding: 12px 16px;
    margin: 4px 8px;
  }
  
  .user-avatar {
    margin-right: 12px;
  }
  
  .online-indicator {
    width: 12px;
    height: 12px;
  }
  
  .username {
    font-size: 15px;
  }
  
  .last-message {
    font-size: 13px;
  }
  
  .unread-count {
    min-width: 20px;
    height: 20px;
    font-size: 11px;
  }
  
  .action-btn {
    width: 36px;
    height: 36px;
  }
  
  .send-btn {
    width: 44px;
    height: 44px;
  }
  
  .send-icon {
    font-size: 18px;
  }
  
  .product-card {
    gap: 10px;
  }
  
  .product-card-image {
    width: 90px;
    height: 90px;
  }
  
  .product-card-info {
    padding: 10px;
  }
  
  .product-card-title {
    font-size: 14px;
    margin-bottom: 6px;
  }
  
  .product-card-price {
    font-size: 18px;
    margin-bottom: 8px;
  }
  
  .product-card-actions {
    gap: 8px;
  }
  
  .product-card-actions .el-button {
    padding: 4px 12px;
    font-size: 12px;
  }
  
  .transaction-message-content {
    max-width: 95%;
    padding: 14px;
  }
  
  .transaction-item {
    padding: 12px;
    gap: 12px;
  }
  
  .product-image {
    width: 80px;
    height: 80px;
  }
}

/* 平板设备优化 */
@media (min-width: 769px) and (max-width: 1024px) {
  .sidebar {
    width: 300px;
  }
  
  .message-content {
    max-width: 75%;
  }
  
  .chat-messages {
    padding: 20px;
  }
  
  .chat-input {
    padding: 18px 20px;
  }
  
  .product-card {
    gap: 12px;
  }
  
  .product-card-image {
    width: 100px;
    height: 100px;
  }
}

/* 桌面设备优化 */
@media (min-width: 1025px) {
  .message-container {
    max-width: 1400px;
  }
  
  .chat-messages {
    padding: 32px;
  }
  
  .chat-input {
    padding: 24px 32px;
  }
  
  .sidebar {
    width: 380px;
  }
  
  .message-content {
    max-width: 65%;
  }
  
  .product-card-image {
    width: 120px;
    height: 120px;
  }
}

/* 澶у睆骞曡澶囦紭鍖?*/   
@media (min-width: 1400px) 
{
  .message-container {     
    max-width: 1600px;     
  }

  .sidebar {
    width: 420px;
  }

  .chat-messages {
    padding: 40px;
  }

  .chat-input {
    padding: 28px 40px;    
  }
}

/* 交易对话框样式 */
.transaction-dialog .el-dialog__body {
  padding: 20px;
}

/* 商品预览区域 */
.product-preview {
  display: flex;
  align-items: center;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

/* 商品图片 */
.product-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  background-color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.preview-image {
  width: 100%;
  height: 100%;
}

/* 商品信息 */
.product-info {
  flex: 1;
}

.product-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
}

.product-price {
  font-size: 24px;
  font-weight: 700;
  color: #ff7a00;
}

/* 交易表单 */
.transaction-form {
  margin-top: 10px;
}

/* 主要按钮样式 */
.el-button--primary {
  background-color: #ff7a00;
  border-color: #ff7a00;
}

.el-button--primary:hover, .el-button--primary:focus {
  background-color: #ff9533;
  border-color: #ff9533;
}

/* 表单布局 */
.form-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.form-item-half {
  flex: 1;
}

/* 表单元素样式 */
.form-input,
.form-select,
.form-textarea {
  width: 100%;
}

/* 禁用输入框样式 */
.disabled-input {
  background-color: #f5f5f5;
  color: #999;
}

/* 原始价格和折扣 */
.product-original-price {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.original-price {
  font-size: 16px;
  color: #999;
  text-decoration: line-through;
}

.discount {
  font-size: 14px;
  color: #ff4d4f;
  font-weight: 500;
}

/* 对话框按钮样式 */
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.cancel-button {
  border-radius: 6px;
  padding: 8px 20px;
  font-size: 14px;
}

.confirm-button {
  border-radius: 6px;
  padding: 8px 24px;
  font-size: 14px;
  font-weight: 500;
}

/* 工具栏样式 */
.input-toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  padding: 4px 0;
}

.toolbar-btn {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  background: white;
  color: #666666;
  transition: all 0.3s ease;
  
  &:hover {
    background: #f0f0f0;
    color: #ff7a00;
    border-color: #ffd0b0;
  }
}

/* 表情选择器样式 */
.emoji-picker {
  position: absolute;
  bottom: 100%;
  left: 0;
  width: 100%;
  max-height: 200px;
  overflow-y: auto;
  background-color: #fff;
  border: 1px solid #dcdfe6;
  border-radius: 8px 8px 0 0;
  box-shadow: 0 -2px 12px rgba(0, 0, 0, 0.1);
  padding: 10px;
  z-index: 1000;
  margin-bottom: 10px;
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
}

.emoji-item {
  font-size: 20px;
  text-align: center;
  padding: 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  
  &:hover {
    background-color: #f0f0f0;
    transform: scale(1.1);
  }
}

/* 语音录制样式 */
.voice-recording {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background-color: rgba(0, 0, 0, 0.8);
  color: #fff;
  padding: 10px 20px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  z-index: 1000;
}

.recording-indicator {
  width: 8px;
  height: 8px;
  background-color: #ff4d4f;
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(0.8);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.7;
  }
  100% {
    transform: scale(0.8);
    opacity: 1;
  }
}

/* 消息状态样式 */
.message-status {
  font-size: 10px;
  opacity: 0.7;
  margin-left: 4px;
}

.message-status.sending {
  color: #999999;
}

.message-status.sent {
  color: #67c23a;
}

.message-status.read {
  color: #409eff;
}

.message-status.failed {
  color: #ff4d4f;
}

/* 图片消息样式 */
.image-message {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.message.my-message .image-message {
  align-items: flex-end;
}

.image-container {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.image-container:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.message-image {
  width: 200px;
  height: 150px;
  border-radius: 12px;
  transition: transform 0.3s ease;
}

.image-container:hover .message-image {
  transform: scale(1.02);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-container:hover .image-overlay {
  opacity: 1;
}

.image-overlay .el-icon {
  font-size: 32px;
  color: white;
  background: rgba(0, 0, 0, 0.5);
  padding: 8px;
  border-radius: 50%;
}

/* 响应式图片消息 */
@media (max-width: 768px) {
  .message-image {
    width: 150px;
    height: 100px;
  }
  
  .image-message {
    max-width: 80%;
  }
}

/* 文件消息样式 */
.file-message {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.message.my-message .file-message {
  align-items: flex-end;
}

.file-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 18px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.message.my-message .file-card {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-color: #ff7a00;
  color: white;
}

.file-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.file-icon {
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  background: #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #666666;
}

.message.my-message .file-icon {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  font-size: 14px;
  font-weight: 500;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  color: #333333;
}

.message.my-message .file-name {
  color: white;
}

.file-size {
  font-size: 12px;
  opacity: 0.7;
  color: #666666;
}

.message.my-message .file-size {
  color: rgba(255, 255, 255, 0.8);
}

.file-action {
  flex: 0 0 32px;
  width: 32px;
  height: 32px;
  background: #f0f0f0;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #666666;
  transition: all 0.3s ease;
}

.message.my-message .file-action {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.file-card:hover .file-action {
  background: #e0e0e0;
  transform: scale(1.05);
}

.message.my-message .file-card:hover .file-action {
  background: rgba(255, 255, 255, 0.3);
}

/* 响应式文件消息 */
@media (max-width: 768px) {
  .file-message {
    max-width: 80%;
  }
  
  .file-card {
    padding: 12px 16px;
  }
  
  .file-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  
  .file-name {
    font-size: 13px;
  }
  
  .file-size {
    font-size: 11px;
  }
}

/* 语音消息样式 */
.voice-message {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.message.my-message .voice-message {
  align-items: flex-end;
}

.voice-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: white;
  border: 1px solid #e0e0e0;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  cursor: pointer;
}

.message.my-message .voice-card {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-color: #ff7a00;
  color: white;
}

.voice-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.voice-icon {
  flex: 0 0 40px;
  width: 40px;
  height: 40px;
  background: #f0f0f0;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #666666;
  transition: all 0.3s ease;
}

.message.my-message .voice-icon {
  background: rgba(255, 255, 255, 0.2);
  color: white;
}

.voice-card:hover .voice-icon {
  transform: scale(1.1);
}

.voice-waveform {
  flex: 1;
  min-width: 100px;
  display: flex;
  align-items: center;
}

.waveform-bars {
  display: flex;
  align-items: center;
  gap: 4px;
  height: 20px;
}

.waveform-bar {
  width: 4px;
  background: #666666;
  border-radius: 2px;
  animation: waveform 1.5s infinite ease-in-out;
}

.message.my-message .waveform-bar {
  background: white;
}

.waveform-bar:nth-child(1) { height: 8px; }
.waveform-bar:nth-child(2) { height: 12px; }
.waveform-bar:nth-child(3) { height: 16px; }
.waveform-bar:nth-child(4) { height: 12px; }
.waveform-bar:nth-child(5) { height: 8px; }
.waveform-bar:nth-child(6) { height: 10px; }

@keyframes waveform {
  0%, 100% { transform: scaleY(0.5); }
  50% { transform: scaleY(1); }
}

.voice-duration {
  flex: 0 0 40px;
  font-size: 12px;
  opacity: 0.7;
  color: #666666;
  text-align: right;
}

.message.my-message .voice-duration {
  color: rgba(255, 255, 255, 0.8);
}

/* 语音录制状态样式 */
.voice-recording {
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 12px 24px;
  border-radius: 24px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  z-index: 1000;
}

.recording-indicator {
  width: 10px;
  height: 10px;
  background: #ff4d4f;
  border-radius: 50%;
  animation: pulse 1.5s infinite;
}

.recording-time {
  font-size: 14px;
  font-weight: 500;
}

.recording-actions {
  display: flex;
  gap: 8px;
}

/* 响应式语音消息 */
@media (max-width: 768px) {
  .voice-message {
    max-width: 80%;
  }
  
  .voice-card {
    padding: 10px 14px;
  }
  
  .voice-icon {
    width: 36px;
    height: 36px;
    font-size: 18px;
  }
  
  .voice-waveform {
    min-width: 80px;
  }
  
  .waveform-bars {
    gap: 3px;
    height: 16px;
  }
  
  .waveform-bar {
    width: 3px;
  }
  
  .voice-duration {
    font-size: 11px;
    flex: 0 0 35px;
  }
}
</style>