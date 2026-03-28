<template>
  <div class="message-list">
    <el-empty v-if="messages.length === 0" description="暂无消息" />
    
    <div v-else class="message-items">
      <div 
        v-for="message in messages" 
        :key="message.id"
        :class="['message-item', { unread: !message.isRead }]"
        @click="handleClick(message)">
        
        <div class="message-icon">
          <el-icon :size="24" :class="getTypeClass(message.type)">
            <component :is="getTypeIcon(message.type)" />
          </el-icon>
        </div>
        
        <div class="message-body">
          <div class="message-header">
            <span class="message-title">{{ message.title }}</span>
            <span class="message-time">{{ formatTime(message.createdAt) }}</span>
          </div>
          
          <div class="message-content">{{ message.content }}</div>
          
          <div class="message-footer">
            <el-tag 
              :type="getTagType(message.type)" 
              size="small"
              effect="plain">
              {{ getTypeName(message.type) }}
            </el-tag>
            
            <div class="message-actions">
              <el-button 
                v-if="!message.isRead"
                type="primary"
                link
                size="small"
                @click.stop="handleRead(message.id)">
                标记已读
              </el-button>
              <el-button 
                type="danger"
                link
                size="small"
                @click.stop="handleDelete(message.id)">
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue'
import { useRouter } from 'vue-router'
import { 
  Bell, 
  ShoppingCart, 
  Calendar, 
  ChatDotRound,
  User
} from '@element-plus/icons-vue'

const props = defineProps({
  messages: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['read', 'delete'])
const router = useRouter()

const formatTime = (time) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 2592000000) return `${Math.floor(diff / 86400000)}天前`
  
  return date.toLocaleDateString()
}

const getTypeIcon = (type) => {
  const icons = {
    system: Bell,
    transaction: ShoppingCart,
    activity: Calendar,
    interaction: ChatDotRound,
    message: User
  }
  return icons[type] || Bell
}

const getTypeClass = (type) => {
  const classes = {
    system: 'type-system',
    transaction: 'type-transaction',
    activity: 'type-activity',
    interaction: 'type-interaction',
    message: 'type-message'
  }
  return classes[type] || 'type-system'
}

const getTypeName = (type) => {
  const names = {
    system: '系统',
    transaction: '交易',
    activity: '活动',
    interaction: '互动',
    message: '消息'
  }
  return names[type] || '通知'
}

const getTagType = (type) => {
  const types = {
    system: 'info',
    transaction: 'warning',
    activity: 'success',
    interaction: 'primary',
    message: ''
  }
  return types[type] || 'info'
}

const handleClick = (message) => {
  if (message.relatedType === 'product') {
    router.push(`/product/${message.relatedId}`)
  } else if (message.relatedType === 'transaction') {
    router.push(`/transactions/${message.relatedId}`)
  } else if (message.relatedType === 'activity') {
    router.push(`/activities/${message.relatedId}`)
  } else if (message.relatedType === 'user') {
    router.push(`/user/${message.relatedId}`)
  }
}

const handleRead = (messageId) => {
  emit('read', messageId)
}

const handleDelete = (messageId) => {
  emit('delete', messageId)
}
</script>

<style scoped>
.message-list {
  min-height: 400px;
}

.message-item {
  display: flex;
  padding: 16px;
  border-bottom: 1px solid #EBEEF5;
  cursor: pointer;
  transition: background-color 0.3s;
}

.message-item:hover {
  background-color: #F5F7FA;
}

.message-item.unread {
  background-color: #ECF5FF;
}

.message-item.unread:hover {
  background-color: #D9ECFF;
}

.message-icon {
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background-color: #F5F7FA;
  margin-right: 16px;
}

.type-system {
  color: #909399;
}

.type-transaction {
  color: #E6A23C;
}

.type-activity {
  color: #67C23A;
}

.type-interaction {
  color: #409EFF;
}

.type-message {
  color: #F56C6C;
}

.message-body {
  flex: 1;
  min-width: 0;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.message-title {
  font-weight: 600;
  color: #303133;
  font-size: 15px;
}

.message-time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
  margin-left: 12px;
}

.message-content {
  font-size: 14px;
  color: #606266;
  margin-bottom: 12px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.message-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.message-actions {
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.message-item:hover .message-actions {
  opacity: 1;
}
</style>
