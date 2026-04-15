<template>
  <view class="notifications-page">
    <view class="page-container">
      <view class="header-section">
        <view class="back-button" @click="goBack">
          <text class="back-icon">←</text>
        </view>
        <text class="page-title">通知中心</text>
      </view>
      
      <!-- 通知类型切换 -->
      <view class="notification-tabs">
        <view 
          v-for="tab in tabs" 
          :key="tab.value"
          class="tab-item"
          :class="{ active: activeTab === tab.value }"
          @click="switchTab(tab.value)"
        >
          <text class="tab-icon">{{ tab.icon }}</text>
          <text class="tab-text">{{ tab.label }}</text>
          <view v-if="tab.value === 'all' && unreadCount > 0" class="unread-badge">
            {{ unreadCount > 99 ? '99+' : unreadCount }}
          </view>
        </view>
      </view>
      
      <!-- 通知列表 -->
      <scroll-view class="notification-list" scroll-y>
        <view v-if="loading" class="loading-state">
          <text>加载中...</text>
        </view>
        
        <view v-else-if="filteredNotifications.length === 0" class="empty-state">
          <text class="empty-icon">📭</text>
          <text class="empty-title">暂无通知</text>
          <text class="empty-desc">您还没有收到任何通知</text>
        </view>
        
        <view 
          v-else
          v-for="notification in filteredNotifications" 
          :key="notification.id"
          class="notification-card"
          :class="{ unread: !notification.isRead }"
          @click="handleNotificationClick(notification)"
        >
          <view class="notification-icon">
            <text>{{ getNotificationIcon(notification.type) }}</text>
          </view>
          
          <view class="notification-content">
            <view class="notification-header">
              <text class="notification-title">{{ notification.title }}</text>
              <text class="notification-time">{{ formatTime(notification.createdAt) }}</text>
            </view>
            <text class="notification-body">{{ notification.content }}</text>
            <view v-if="notification.relatedId && notification.relatedType" class="notification-link">
              <text class="link-text" @click.stop="navigateToDetail(notification)">查看详情 →</text>
            </view>
          </view>
          
          <view v-if="!notification.isRead" class="unread-dot"></view>
        </view>
      </scroll-view>
      
      <!-- 底部操作 -->
      <view class="footer-actions">
        <button class="action-btn" @click="handleMarkAllAsRead">
          <text class="btn-icon">✓</text>
          标记全部已读
        </button>
        <button class="action-btn" @click="handleClearAllNotifications">
          <text class="btn-icon">🗑️</text>
          清空通知
        </button>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import * as notificationApi from '../../api/notifications'

const userStore = useUserStore()

// 通知类型标签
const tabs = [
  { value: 'all', label: '全部', icon: '📋' },
  { value: 'system', label: '系统', icon: '⚙️' },
  { value: 'transaction', label: '交易', icon: '🛒' },
  { value: 'activity', label: '活动', icon: '🎯' }
]

const activeTab = ref('all')
const notifications = ref([])
const unreadCount = ref(0)
const loading = ref(false)

// 过滤通知
const filteredNotifications = computed(() => {
  if (activeTab.value === 'all') {
    return notifications.value
  }
  return notifications.value.filter(n => n.type === activeTab.value)
})

// 切换标签
const switchTab = (tab) => {
  activeTab.value = tab
}

// 加载通知数据
const loadNotifications = async () => {
  if (!userStore.isLoggedIn) {
    notifications.value = []
    return
  }
  
  loading.value = true
  try {
    const response = await notificationApi.getNotifications()
    if (response && response.notifications) {
      notifications.value = response.notifications
      unreadCount.value = response.unreadCount || 0
    }
  } catch (error) {
    console.error('加载通知失败:', error)
    uni.showToast({ title: '加载通知失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

// 点击通知
const handleNotificationClick = async (notification) => {
  // 标记为已读
  if (!notification.isRead) {
    try {
      await notificationApi.markAsRead(notification.id)
      notification.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
  
  // 如果有相关链接，跳转到对应页面
  if (notification.relatedId && notification.relatedType) {
    navigateToDetail(notification)
  }
}

// 标记全部已读
const handleMarkAllAsRead = async () => {
  if (notifications.value.length === 0) {
    uni.showToast({ title: '暂无通知', icon: 'none' })
    return
  }
  
  try {
    await notificationApi.markAllAsRead()
    notifications.value.forEach(n => {
      n.isRead = true
    })
    unreadCount.value = 0
    uni.showToast({ title: '已全部标记为已读', icon: 'success' })
  } catch (error) {
    console.error('标记全部已读失败:', error)
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

// 清空通知
const handleClearAllNotifications = () => {
  if (notifications.value.length === 0) {
    uni.showToast({ title: '暂无通知', icon: 'none' })
    return
  }
  
  uni.showModal({
    title: '确认清空',
    content: '确定要清空所有已读通知吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await notificationApi.deleteReadNotifications()
          notifications.value = notifications.value.filter(n => !n.isRead)
          uni.showToast({ title: '已清空已读通知', icon: 'success' })
        } catch (error) {
          console.error('清空通知失败:', error)
          uni.showToast({ title: '操作失败', icon: 'none' })
        }
      }
    }
  })
}

// 导航到详情页
const navigateToDetail = (notification) => {
  const { relatedId, relatedType, title, content } = notification
  
  // 检查是否是预订相关通知（卖家收到预定请求）
  if (title && title.includes('预订')) {
    // 如果是卖家收到的预订通知，跳转到我的商品页面并筛选"已预订"状态
    uni.navigateTo({ url: '/pages/my-products/index?status=2' })
    return
  }
  
  // 检查是否是交易确认/完成通知
  if (title && (title.includes('交易确认') || title.includes('交易完成'))) {
    uni.navigateTo({ url: '/pages/my-products/index?status=3' })
    return
  }
  
  switch (relatedType) {
    case 'product':
      uni.navigateTo({ url: `/pages/product/detail?id=${relatedId}` })
      break
    case 'transaction':
      uni.navigateTo({ url: `/pages/my-transactions/index` })
      break
    case 'activity':
      uni.navigateTo({ url: `/pages/activity/detail?id=${relatedId}` })
      break
    case 'user':
      uni.navigateTo({ url: `/pages/user-profile/index?userId=${relatedId}` })
      break
    default:
      break
  }
}

// 获取通知图标
const getNotificationIcon = (type) => {
  const icons = {
    system: '⚙️',
    transaction: '🛒',
    activity: '🎯',
    message: '💬'
  }
  return icons[type] || '📋'
}

// 格式化时间
const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

// 返回上一页
const goBack = () => {
  uni.navigateBack()
}

// 初始化
onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.notifications-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #FFF9F5 0%, #FFFFFF 100%);
  padding: 32rpx 24rpx 120rpx;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.page-container {
  max-width: 680rpx;
  margin: 0 auto;
}

.header-section {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
  padding-top: 20rpx;
}

.back-button {
  width: 60rpx;
  height: 60rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 32rpx;
}

.back-icon {
  font-size: 32rpx;
  color: #333;
  font-weight: bold;
}

.page-title {
  font-size: 36rpx;
  font-weight: 700;
  color: #1a1a1a;
  flex: 1;
}

/* 通知类型切换 */
.notification-tabs {
  display: flex;
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  margin-bottom: 32rpx;
  overflow: hidden;
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24rpx 16rpx;
  position: relative;
  transition: all 0.3s ease;
}

.tab-item.active {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
}

.tab-icon {
  font-size: 32rpx;
  margin-bottom: 8rpx;
}

.tab-text {
  font-size: 24rpx;
  font-weight: 600;
}

.unread-badge {
  position: absolute;
  top: 8rpx;
  right: 16rpx;
  background: #EF4444;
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

/* 通知列表 */
.notification-list {
  min-height: 500rpx;
  padding-bottom: 20rpx;
}

.loading-state {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  color: #6B7280;
  font-size: 26rpx;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100rpx 0;
  text-align: center;
}

.empty-icon {
  font-size: 80rpx;
  margin-bottom: 24rpx;
  opacity: 0.4;
}

.empty-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #374151;
  margin-bottom: 12rpx;
}

.empty-desc {
  font-size: 24rpx;
  color: #6B7280;
}

.notification-card {
  background: white;
  border-radius: 16rpx;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.05);
  padding: 24rpx;
  margin-bottom: 16rpx;
  display: flex;
  align-items: flex-start;
  gap: 16rpx;
  transition: all 0.3s ease;
  position: relative;
}

.notification-card:active {
  transform: scale(0.98);
  box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.05);
}

.notification-card.unread {
  border-left: 4rpx solid #FF7A00;
  background: linear-gradient(90deg, rgba(255, 122, 0, 0.05) 0%, white 100%);
}

.notification-icon {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 2rpx 8rpx rgba(255, 122, 0, 0.2);
}

.notification-icon text {
  font-size: 32rpx;
  color: white;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8rpx;
}

.notification-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  flex: 1;
  margin-right: 16rpx;
}

.notification-time {
  font-size: 20rpx;
  color: #9CA3AF;
  flex-shrink: 0;
}

.notification-body {
  font-size: 24rpx;
  color: #4B5563;
  line-height: 1.5;
  margin-bottom: 12rpx;
}

.notification-link {
  margin-top: 8rpx;
}

.link-text {
  font-size: 22rpx;
  color: #FF7A00;
  font-weight: 600;
  text-decoration: none;
}

.unread-dot {
  position: absolute;
  top: 24rpx;
  right: 24rpx;
  width: 12rpx;
  height: 12rpx;
  border-radius: 50%;
  background: #EF4444;
}

/* 底部操作 */
.footer-actions {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: white;
  border-top: 1rpx solid #E5E7EB;
  padding: 24rpx;
  display: flex;
  gap: 16rpx;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.05);
  z-index: 100;
}

.action-btn {
  flex: 1;
  height: 72rpx;
  background: #F3F4F6;
  border: 1rpx solid #E5E7EB;
  border-radius: 16rpx;
  font-size: 24rpx;
  font-weight: 600;
  color: #374151;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  transition: all 0.3s ease;
}

.action-btn:active {
  background: #E5E7EB;
  transform: scale(0.98);
}

.btn-icon {
  font-size: 24rpx;
}
</style>
