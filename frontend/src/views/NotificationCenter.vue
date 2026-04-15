<template>
  <div class="notification-center">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Bell /></el-icon>
        消息通知
      </h1>
      <p class="page-subtitle">查看你的交易、互动、活动和系统通知</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div
        v-for="stat in statsCards"
        :key="stat.key"
        class="stat-card"
        :class="{ active: activeTab === stat.key }"
        @click="handleTabChange(stat.key)"
      >
        <div class="stat-icon" :class="stat.iconClass">
          <el-icon :size="22"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-number">{{ stat.count }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div v-if="stat.count > 0" class="stat-badge">{{ stat.count }}</div>
      </div>
    </div>

    <!-- 筛选和操作区域 -->
    <div class="filter-action-bar">
      <div class="filter-tags">
        <span
          v-for="filter in filterOptions"
          :key="filter.value"
          class="filter-tag"
          :class="{ active: activeTab === filter.value }"
          @click="handleTabChange(filter.value)"
        >
          <el-icon v-if="filter.icon" :size="14"><component :is="filter.icon" /></el-icon>
          {{ filter.label }}
          <span v-if="filter.count > 0" class="tag-count">{{ filter.count }}</span>
        </span>
      </div>
      <div class="action-buttons">
        <button class="action-btn read-all-btn" @click="handleMarkAllRead" :disabled="unreadCount === 0">
          <el-icon><Select /></el-icon>
          全部已读
        </button>
        <button class="action-btn delete-read-btn" @click="handleDeleteRead">
          <el-icon><Delete /></el-icon>
          删除已读
        </button>
      </div>
    </div>

    <!-- 通知列表 -->
    <div class="notification-content" v-loading="loading">
      <div v-if="currentNotifications.length === 0 && !loading" class="empty-state">
        <div class="empty-icon">
          <el-icon :size="48"><Bell /></el-icon>
        </div>
        <div class="empty-title">暂无通知</div>
        <div class="empty-desc">当你收到新通知时，会在这里显示</div>
      </div>

      <div v-else class="notification-list">
        <div
          v-for="(notification, index) in currentNotifications"
          :key="notification.id"
          :class="['notification-item', { unread: !notification.isRead }]"
          :style="{ animationDelay: `${index * 0.05}s` }"
          @click="handleClick(notification)"
        >
          <div class="item-accent" :class="`accent-${notification.type}`"></div>

          <div class="item-icon" :class="`icon-${notification.type}`">
            <el-icon :size="20"><component :is="getTypeIcon(notification.type)" /></el-icon>
          </div>

          <div class="item-body">
            <div class="item-header">
              <span class="item-title">{{ notification.title }}</span>
              <span class="item-time">{{ formatTime(notification.createdAt) }}</span>
            </div>
            <div class="item-content">{{ notification.content }}</div>
            <div class="item-footer">
              <span class="item-type-tag" :class="`tag-${notification.type}`">
                {{ getTypeName(notification.type) }}
              </span>
              <div class="item-actions">
                <button
                  v-if="!notification.isRead"
                  class="item-action-btn read-btn"
                  @click.stop="handleRead(notification.id)"
                >
                  <el-icon :size="14"><Select /></el-icon>
                  标记已读
                </button>
                <button
                  class="item-action-btn delete-btn"
                  @click.stop="handleDelete(notification.id)"
                >
                  <el-icon :size="14"><Delete /></el-icon>
                  删除
                </button>
              </div>
            </div>
          </div>

          <div v-if="!notification.isRead" class="unread-dot"></div>
        </div>
      </div>

      <div v-if="hasMore && currentNotifications.length > 0" class="load-more">
        <button class="load-more-btn" @click="loadMore" :disabled="loadingMore">
          <el-icon v-if="loadingMore" class="is-loading"><Loading /></el-icon>
          <span>{{ loadingMore ? '加载中...' : '加载更多' }}</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Bell, ShoppingCart, Calendar, ChatDotRound,
  Select, Delete, Loading, Setting
} from '@element-plus/icons-vue'
import notificationApi from '../api/notifications'

const router = useRouter()
const activeTab = ref('all')
const loading = ref(false)
const loadingMore = ref(false)
const page = ref(1)
const limit = 20
const hasMore = ref(true)

const allNotifications = ref([])
const transactionNotifications = ref([])
const interactionNotifications = ref([])
const activityNotifications = ref([])
const systemNotifications = ref([])

const unreadCount = ref(0)
const typeUnreadCount = reactive({
  transaction: 0,
  interaction: 0,
  activity: 0,
  system: 0
})

const statsCards = computed(() => [
  {
    key: 'all',
    label: '全部通知',
    count: unreadCount.value,
    icon: Bell,
    iconClass: 'icon-all'
  },
  {
    key: 'transaction',
    label: '交易通知',
    count: typeUnreadCount.transaction,
    icon: ShoppingCart,
    iconClass: 'icon-transaction'
  },
  {
    key: 'interaction',
    label: '互动通知',
    count: typeUnreadCount.interaction,
    icon: ChatDotRound,
    iconClass: 'icon-interaction'
  },
  {
    key: 'activity',
    label: '活动通知',
    count: typeUnreadCount.activity,
    icon: Calendar,
    iconClass: 'icon-activity'
  },
  {
    key: 'system',
    label: '系统通知',
    count: typeUnreadCount.system,
    icon: Setting,
    iconClass: 'icon-system'
  }
])

const filterOptions = computed(() => [
  { label: '全部', value: 'all', icon: Bell, count: unreadCount.value },
  { label: '交易', value: 'transaction', icon: ShoppingCart, count: typeUnreadCount.transaction },
  { label: '互动', value: 'interaction', icon: ChatDotRound, count: typeUnreadCount.interaction },
  { label: '活动', value: 'activity', icon: Calendar, count: typeUnreadCount.activity },
  { label: '系统', value: 'system', icon: Setting, count: typeUnreadCount.system }
])

const currentNotifications = computed(() => {
  switch (activeTab.value) {
    case 'transaction':
      return transactionNotifications.value
    case 'interaction':
      return interactionNotifications.value
    case 'activity':
      return activityNotifications.value
    case 'system':
      return systemNotifications.value
    default:
      return allNotifications.value
  }
})

const getTypeIcon = (type) => {
  const icons = {
    system: Setting,
    transaction: ShoppingCart,
    activity: Calendar,
    interaction: ChatDotRound
  }
  return icons[type] || Bell
}

const getTypeName = (type) => {
  const names = {
    system: '系统通知',
    transaction: '交易通知',
    activity: '活动通知',
    interaction: '互动通知'
  }
  return names[type] || '通知'
}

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

const handleClick = (notification) => {
  if (!notification.isRead) {
    handleRead(notification.id)
  }
  if (notification.relatedType === 'product') {
    router.push(`/product/${notification.relatedId}`)
  } else if (notification.relatedType === 'transaction') {
    router.push(`/transactions/${notification.relatedId}`)
  } else if (notification.relatedType === 'activity') {
    router.push(`/activity/${notification.relatedId}`)
  } else if (notification.relatedType === 'user') {
    router.push(`/user/${notification.relatedId}`)
  }
}

const fetchNotifications = async (type = null, pageNum = 1, append = false) => {
  if (pageNum === 1) {
    loading.value = true
  } else {
    loadingMore.value = true
  }

  try {
    const data = await notificationApi.getNotifications(type, pageNum, limit)

    if (append) {
      if (type === 'transaction') {
        transactionNotifications.value = [...transactionNotifications.value, ...data.notifications]
      } else if (type === 'interaction') {
        interactionNotifications.value = [...interactionNotifications.value, ...data.notifications]
      } else if (type === 'activity') {
        activityNotifications.value = [...activityNotifications.value, ...data.notifications]
      } else if (type === 'system') {
        systemNotifications.value = [...systemNotifications.value, ...data.notifications]
      } else {
        allNotifications.value = [...allNotifications.value, ...data.notifications]
      }
    } else {
      if (type === 'transaction') {
        transactionNotifications.value = data.notifications
      } else if (type === 'interaction') {
        interactionNotifications.value = data.notifications
      } else if (type === 'activity') {
        activityNotifications.value = data.notifications
      } else if (type === 'system') {
        systemNotifications.value = data.notifications
      } else {
        allNotifications.value = data.notifications
      }
    }

    hasMore.value = data.notifications.length === limit
    page.value = pageNum
  } catch (error) {
    console.error('获取通知失败:', error)
    ElMessage.error('获取通知失败')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const fetchUnreadCounts = async () => {
  try {
    const [totalRes, transactionRes, interactionRes, activityRes, systemRes] = await Promise.all([
      notificationApi.getUnreadCount(),
      notificationApi.getUnreadCount('transaction'),
      notificationApi.getUnreadCount('interaction'),
      notificationApi.getUnreadCount('activity'),
      notificationApi.getUnreadCount('system')
    ])

    unreadCount.value = totalRes.count
    typeUnreadCount.transaction = transactionRes.count
    typeUnreadCount.interaction = interactionRes.count
    typeUnreadCount.activity = activityRes.count
    typeUnreadCount.system = systemRes.count
  } catch (error) {
    console.error('获取未读数量失败:', error)
  }
}

const handleTabChange = (tab) => {
  activeTab.value = tab
  page.value = 1
  const type = tab === 'all' ? null : tab
  fetchNotifications(type, 1)
}

const loadMore = () => {
  const type = activeTab.value === 'all' ? null : activeTab.value
  fetchNotifications(type, page.value + 1, true)
}

const handleRead = async (notificationId) => {
  try {
    await notificationApi.markAsRead(notificationId)
    await fetchUnreadCounts()
    const type = activeTab.value === 'all' ? null : activeTab.value
    fetchNotifications(type, 1)
    ElMessage.success('已标记为已读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (notificationId) => {
  try {
    await notificationApi.deleteNotification(notificationId)
    await fetchUnreadCounts()
    const type = activeTab.value === 'all' ? null : activeTab.value
    fetchNotifications(type, 1)
    ElMessage.success('删除成功')
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const handleMarkAllRead = async () => {
  try {
    const type = activeTab.value === 'all' ? null : activeTab.value
    await notificationApi.markAllAsRead(type)
    await fetchUnreadCounts()
    fetchNotifications(type, 1)
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDeleteRead = async () => {
  try {
    await notificationApi.deleteReadNotifications()
    const type = activeTab.value === 'all' ? null : activeTab.value
    fetchNotifications(type, 1)
    ElMessage.success('已删除已读消息')
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  fetchNotifications()
  fetchUnreadCounts()
})
</script>

<style scoped>
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(16px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulseDot {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.3);
    opacity: 0.7;
  }
}

.notification-center {
  max-width: 960px;
  margin: 0 auto;
  padding: 100px 24px 60px;
  min-height: calc(100vh - 140px);
  background-color: var(--color-background-alt, #F9FAFB);
}

/* 页面头部 */
.page-header {
  text-align: center;
  margin-bottom: 36px;
  animation: fadeInUp 0.6s ease-out forwards;
}

.page-title {
  font-size: 36px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  letter-spacing: -0.02em;
}

.page-title .el-icon {
  color: var(--color-primary);
  font-size: 32px;
}

.page-subtitle {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin: 0;
  font-weight: 400;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 28px;
  animation: fadeInUp 0.6s ease-out 0.1s forwards;
  opacity: 0;
}

.stat-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 12px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-lg, 16px);
  border: 2px solid var(--color-dark-700, #D1D5DB);
  cursor: pointer;
  transition: all var(--transition-normal, 0.3s ease);
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: transparent;
  transition: background var(--transition-normal, 0.3s ease);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg, 0 10px 15px -3px rgba(0, 0, 0, 0.1));
  border-color: var(--color-primary, #FF7A00);
}

.stat-card.active {
  border-color: var(--color-primary, #FF7A00);
  background: var(--color-primary-transparent, rgba(255, 122, 0, 0.06));
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.15);
}

.stat-card.active::before {
  background: var(--color-primary-gradient, linear-gradient(135deg, #FF7A00 0%, #FF9533 100%));
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  transition: transform var(--transition-normal, 0.3s ease);
}

.stat-card:hover .stat-icon {
  transform: scale(1.1);
}

.stat-icon.icon-all {
  background: linear-gradient(135deg, #FF7A00, #FF9533);
  color: white;
}

.stat-icon.icon-transaction {
  background: linear-gradient(135deg, #F59E0B, #FBBF24);
  color: white;
}

.stat-icon.icon-interaction {
  background: linear-gradient(135deg, #3B82F6, #60A5FA);
  color: white;
}

.stat-icon.icon-activity {
  background: linear-gradient(135deg, #10B981, #34D399);
  color: white;
}

.stat-icon.icon-system {
  background: linear-gradient(135deg, #6366F1, #818CF8);
  color: white;
}

.stat-info {
  text-align: center;
}

.stat-number {
  font-size: 24px;
  font-weight: 800;
  color: var(--color-text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 4px;
  font-weight: 500;
}

.stat-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  background: var(--color-error, #EF4444);
  color: white;
  font-size: 11px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
  animation: pulseDot 2s ease-in-out infinite;
}

/* 筛选和操作栏 */
.filter-action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 24px;
  animation: fadeInUp 0.6s ease-out 0.2s forwards;
  opacity: 0;
}

.filter-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 24px;
  border: 2px solid var(--color-dark-700, #D1D5DB);
  background: var(--color-background, #FFFFFF);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal, 0.3s ease);
  user-select: none;
}

.filter-tag:hover {
  border-color: var(--color-primary, #FF7A00);
  color: var(--color-primary, #FF7A00);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(255, 122, 0, 0.12);
}

.filter-tag.active {
  border-color: var(--color-primary, #FF7A00);
  background: var(--color-primary, #FF7A00);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

.tag-count {
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  background: rgba(255, 255, 255, 0.25);
  font-size: 11px;
  font-weight: 700;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
}

.filter-tag:not(.active) .tag-count {
  background: var(--color-primary-transparent, rgba(255, 122, 0, 0.1));
  color: var(--color-primary, #FF7A00);
}

.action-buttons {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: var(--border-radius-md, 10px);
  border: 2px solid var(--color-dark-700, #D1D5DB);
  background: var(--color-background, #FFFFFF);
  color: var(--color-text-secondary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal, 0.3s ease);
}

.action-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md, 0 4px 6px -1px rgba(0, 0, 0, 0.1));
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.read-all-btn:hover:not(:disabled) {
  border-color: var(--color-success, #10B981);
  color: var(--color-success, #10B981);
  background: var(--color-success-transparent, rgba(16, 185, 129, 0.06));
}

.delete-read-btn:hover:not(:disabled) {
  border-color: var(--color-error, #EF4444);
  color: var(--color-error, #EF4444);
  background: var(--color-error-transparent, rgba(239, 68, 68, 0.06));
}

/* 通知内容区域 */
.notification-content {
  min-height: 300px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl, 24px);
  box-shadow: var(--shadow-xl, 0 20px 25px -5px rgba(0, 0, 0, 0.1));
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600, #9CA3AF);
  overflow: hidden;
  animation: fadeInUp 0.6s ease-out 0.3s forwards;
  opacity: 0;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 24px;
}

.empty-icon {
  width: 96px;
  height: 96px;
  border-radius: 50%;
  background: var(--color-dark-900, #F3F4F6);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-dark-600, #9CA3AF);
  margin-bottom: 20px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: var(--color-text-tertiary);
}

/* 通知列表 */
.notification-list {
  padding: 8px;
}

.notification-item {
  position: relative;
  display: flex;
  align-items: flex-start;
  padding: 20px;
  border-radius: var(--border-radius-lg, 16px);
  cursor: pointer;
  transition: all var(--transition-normal, 0.3s ease);
  animation: fadeInUp 0.4s ease-out forwards;
  opacity: 0;
  margin-bottom: 4px;
}

.notification-item:hover {
  background: var(--color-dark-900, #F3F4F6);
  transform: translateX(4px);
}

.notification-item.unread {
  background: rgba(255, 122, 0, 0.04);
}

.notification-item.unread:hover {
  background: rgba(255, 122, 0, 0.08);
}

/* 左侧彩色条 */
.item-accent {
  position: absolute;
  left: 0;
  top: 16px;
  bottom: 16px;
  width: 4px;
  border-radius: 2px;
  opacity: 0;
  transition: opacity var(--transition-normal, 0.3s ease);
}

.notification-item.unread .item-accent {
  opacity: 1;
}

.accent-transaction {
  background: linear-gradient(180deg, #F59E0B, #FBBF24);
}

.accent-interaction {
  background: linear-gradient(180deg, #3B82F6, #60A5FA);
}

.accent-activity {
  background: linear-gradient(180deg, #10B981, #34D399);
}

.accent-system {
  background: linear-gradient(180deg, #6366F1, #818CF8);
}

/* 图标 */
.item-icon {
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  transition: transform var(--transition-normal, 0.3s ease);
}

.notification-item:hover .item-icon {
  transform: scale(1.08);
}

.icon-transaction {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.12), rgba(251, 191, 36, 0.12));
  color: #F59E0B;
}

.icon-interaction {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.12), rgba(96, 165, 250, 0.12));
  color: #3B82F6;
}

.icon-activity {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.12), rgba(52, 211, 153, 0.12));
  color: #10B981;
}

.icon-system {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.12), rgba(129, 140, 248, 0.12));
  color: #6366F1;
}

/* 内容区域 */
.item-body {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.item-title {
  font-weight: 600;
  color: var(--color-text-primary);
  font-size: 15px;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 70%;
}

.notification-item.unread .item-title {
  font-weight: 700;
}

.item-time {
  font-size: 12px;
  color: var(--color-text-tertiary);
  flex-shrink: 0;
  margin-left: 12px;
  font-weight: 400;
}

.item-content {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 12px;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-type-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.tag-transaction {
  background: rgba(245, 158, 11, 0.1);
  color: #D97706;
}

.tag-interaction {
  background: rgba(59, 130, 246, 0.1);
  color: #2563EB;
}

.tag-activity {
  background: rgba(16, 185, 129, 0.1);
  color: #059669;
}

.tag-system {
  background: rgba(99, 102, 241, 0.1);
  color: #4F46E5;
}

.item-actions {
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity var(--transition-normal, 0.3s ease);
}

.notification-item:hover .item-actions {
  opacity: 1;
}

.item-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 8px;
  border: none;
  background: transparent;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast, 0.2s ease);
}

.read-btn {
  color: var(--color-success, #10B981);
}

.read-btn:hover {
  background: var(--color-success-transparent, rgba(16, 185, 129, 0.1));
}

.delete-btn {
  color: var(--color-error, #EF4444);
}

.delete-btn:hover {
  background: var(--color-error-transparent, rgba(239, 68, 68, 0.1));
}

/* 未读圆点 */
.unread-dot {
  position: absolute;
  top: 24px;
  right: 16px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--color-primary, #FF7A00);
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.2);
  animation: pulseDot 2s ease-in-out infinite;
  flex-shrink: 0;
}

/* 加载更多 */
.load-more {
  padding: 24px;
  text-align: center;
  border-top: 1px solid var(--color-dark-800, #E5E7EB);
}

.load-more-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 28px;
  border-radius: var(--border-radius-md, 10px);
  border: 2px solid var(--color-dark-700, #D1D5DB);
  background: var(--color-background, #FFFFFF);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal, 0.3s ease);
}

.load-more-btn:hover:not(:disabled) {
  border-color: var(--color-primary, #FF7A00);
  color: var(--color-primary, #FF7A00);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.15);
}

.load-more-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(5, 1fr);
    gap: 12px;
  }

  .stat-card {
    padding: 16px 8px;
  }

  .stat-number {
    font-size: 20px;
  }

  .stat-label {
    font-size: 11px;
  }
}

@media (max-width: 768px) {
  .notification-center {
    padding: 80px 16px 40px;
  }

  .page-title {
    font-size: 28px;
  }

  .page-subtitle {
    font-size: 14px;
  }

  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
  }

  .stat-icon {
    width: 40px;
    height: 40px;
    border-radius: 10px;
  }

  .stat-number {
    font-size: 18px;
  }

  .filter-action-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-tags {
    overflow-x: auto;
    flex-wrap: nowrap;
    padding-bottom: 4px;
    -webkit-overflow-scrolling: touch;
  }

  .filter-tag {
    flex-shrink: 0;
  }

  .action-buttons {
    justify-content: flex-end;
  }

  .notification-item {
    padding: 16px;
  }

  .item-icon {
    width: 38px;
    height: 38px;
    margin-right: 12px;
  }

  .item-title {
    max-width: 60%;
  }

  .item-actions {
    opacity: 1;
  }
}

@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }

  .stat-card {
    padding: 12px 6px;
  }

  .stat-icon {
    width: 36px;
    height: 36px;
    margin-bottom: 8px;
  }

  .stat-number {
    font-size: 16px;
  }

  .stat-label {
    font-size: 10px;
  }

  .action-btn {
    padding: 6px 12px;
    font-size: 12px;
  }
}
</style>
