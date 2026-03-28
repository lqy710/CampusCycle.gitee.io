<template>
  <div class="notification-center">
    <div class="notification-header">
      <h2>消息通知</h2>
      <div class="header-actions">
        <el-button @click="handleMarkAllRead" :disabled="unreadCount === 0">
          全部已读
        </el-button>
        <el-button @click="handleDeleteRead" type="danger" plain>
          删除已读
        </el-button>
      </div>
    </div>

    <el-tabs v-model="activeTab" @tab-change="handleTabChange" class="notification-tabs">
      <el-tab-pane label="全部" name="all">
        <template #label>
          <span>
            全部
            <el-badge v-if="unreadCount > 0" :value="unreadCount" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="交易通知" name="transaction">
        <template #label>
          <span>
            交易通知
            <el-badge v-if="typeUnreadCount.transaction > 0" :value="typeUnreadCount.transaction" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="互动通知" name="interaction">
        <template #label>
          <span>
            互动通知
            <el-badge v-if="typeUnreadCount.interaction > 0" :value="typeUnreadCount.interaction" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="活动通知" name="activity">
        <template #label>
          <span>
            活动通知
            <el-badge v-if="typeUnreadCount.activity > 0" :value="typeUnreadCount.activity" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
      <el-tab-pane label="系统通知" name="system">
        <template #label>
          <span>
            系统通知
            <el-badge v-if="typeUnreadCount.system > 0" :value="typeUnreadCount.system" class="tab-badge" />
          </span>
        </template>
      </el-tab-pane>
    </el-tabs>

    <div class="notification-content" v-loading="loading">
      <MessageList 
        :messages="currentNotifications" 
        @read="handleRead"
        @delete="handleDelete" 
      />
      
      <div v-if="hasMore" class="load-more">
        <el-button @click="loadMore" :loading="loadingMore">
          加载更多
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import MessageList from '../components/MessageList.vue'
import notificationApi from '../api/notifications'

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

const fetchNotifications = async (type = null, pageNum = 1, append = false) => {
  if (pageNum === 1) {
    loading.value = true
  } else {
    loadingMore.value = true
  }
  
  try {
    const response = await notificationApi.getNotifications(type, pageNum, limit)
    const data = response.data.data
    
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
    
    unreadCount.value = totalRes.data.data.count
    typeUnreadCount.transaction = transactionRes.data.data.count
    typeUnreadCount.interaction = interactionRes.data.data.count
    typeUnreadCount.activity = activityRes.data.data.count
    typeUnreadCount.system = systemRes.data.data.count
  } catch (error) {
    console.error('获取未读数量失败:', error)
  }
}

const handleTabChange = (tab) => {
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
.notification-center {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.notification-header h2 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.notification-tabs {
  margin-bottom: 20px;
}

.tab-badge {
  margin-left: 5px;
}

.notification-content {
  min-height: 400px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.load-more {
  padding: 20px;
  text-align: center;
}
</style>
