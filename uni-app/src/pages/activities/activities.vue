<template>
  <view class="activities-page">
    <!-- 页面头部 -->
    <view class="page-header">
      <text class="page-title">
        <text class="title-icon">📅</text>
        校园活动
      </text>
      <text class="page-subtitle">发现和参与校园内的精彩活动</text>
    </view>

    <!-- 搜索和筛选区域 -->
    <view class="search-filter-section">
      <view class="search-container">
        <input 
          v-model="searchKeyword" 
          placeholder="搜索活动" 
          class="search-input"
          @confirm="handleSearch"
        />
        <button class="search-btn" @click="handleSearch">搜索</button>
      </view>

      <!-- 快速筛选标签 -->
      <view class="filter-tags">
        <view 
          v-for="filter in filterOptions" 
          :key="filter.value"
          class="filter-tag"
          :class="{ active: activeFilter === filter.value }"
          @click="handleFilterChange(filter.value)"
        >
          {{ filter.label }}
        </view>
      </view>

      <!-- 高级筛选按钮 -->
      <view class="advanced-filter-btn" @click="toggleAdvancedFilter">
        <text class="filter-icon">⚙️</text>
        <text>高级筛选</text>
      </view>
    </view>

    <!-- 高级筛选弹窗 -->
    <view class="filter-popup" v-if="showAdvancedFilter" @click="toggleAdvancedFilter">
      <view class="filter-popup-content" @click.stop>
        <view class="popup-header">
          <text class="popup-title">高级筛选</text>
          <text class="popup-close" @click="toggleAdvancedFilter">✕</text>
        </view>
        
        <scroll-view scroll-y class="popup-body">
          <!-- 活动类型筛选 -->
          <view class="filter-item">
            <text class="filter-label">活动类型</text>
            <view class="filter-options">
              <checkbox-group :value="selectedActivityTypes" @change="handleActivityTypeChange">
                <label v-for="type in activityTypes" :key="type.value" class="checkbox-item">
                  <checkbox :value="type.value" />
                  <text>{{ type.label }}</text>
                </label>
              </checkbox-group>
            </view>
          </view>

          <!-- 活动状态筛选 -->
          <view class="filter-item">
            <text class="filter-label">活动状态</text>
            <view class="radio-group">
              <radio-group :value="selectedStatus" @change="handleStatusChange">
                <label v-for="status in statusOptions" :key="status.value" class="radio-item">
                  <radio :value="status.value" />
                  <text>{{ status.label }}</text>
                </label>
              </radio-group>
            </view>
          </view>
        </scroll-view>

        <view class="popup-footer">
          <button class="reset-btn" @click="resetFilters">重置</button>
          <button class="apply-btn" @click="applyFilters">应用筛选</button>
        </view>
      </view>
    </view>

    <!-- 活动列表 -->
    <view class="activities-list">
      <!-- 加载状态 -->
      <view v-if="loading" class="loading-state">
        <view class="skeleton-card" v-for="i in 3" :key="i">
          <view class="skeleton-image"></view>
          <view class="skeleton-content">
            <view class="skeleton-title"></view>
            <view class="skeleton-text"></view>
            <view class="skeleton-meta"></view>
          </view>
        </view>
      </view>
      
      <!-- 空状态 -->
      <view v-else-if="activities.length === 0" class="empty-state">
        <text class="empty-text">暂无活动</text>
      </view>
      
      <!-- 活动网格 -->
      <view v-else class="activities-grid">
        <view 
          v-for="activity in activities" 
          :key="activity.id"
          class="activity-card"
          @click="goToDetail(activity.id)"
        >
          <view class="card-body">
            <!-- 活动海报 -->
            <view class="activity-image">
              <image 
                :src="activity.posterUrl || '/static/images/placeholder.png'" 
                mode="aspectFill"
              />
              <view class="activity-status" :class="getActivityStatusClass(activity)">
                {{ getActivityStatusText(activity) }}
              </view>
            </view>

            <!-- 活动信息 -->
            <view class="activity-info">
              <text class="activity-title">{{ activity.name }}</text>
              <text class="activity-description">{{ activity.description || '暂无描述' }}</text>

              <!-- 活动元信息 -->
              <view class="activity-meta">
                <view class="meta-item">
                  <text class="meta-icon">📅</text>
                  <text class="meta-text">{{ formatDateRange(activity.startTime, activity.endTime) }}</text>
                </view>
                <view class="meta-item">
                  <text class="meta-icon">📍</text>
                  <text class="meta-text">{{ activity.location || '线上活动' }}</text>
                </view>
                <view class="meta-item">
                  <text class="meta-icon">👥</text>
                  <text class="meta-text">{{ activity.participantCount || 0 }}人参与</text>
                </view>
              </view>

              <!-- 活动标签 -->
              <view class="activity-tags">
                <view class="tag type-tag">{{ activity.type || '校园活动' }}</view>
                <view class="tag time-tag">{{ getActivityTimeTag(activity.startTime) }}</view>
              </view>

              <!-- 操作按钮 -->
              <view class="activity-actions">
                <button size="mini" type="primary" @click.stop="goToDetail(activity.id)">
                  查看详情
                </button>
                <button size="mini" @click.stop="handleParticipate(activity.id, activity)">
                  {{ getActivityStatusText(activity) === '进行中' ? '立即参与' : '报名' }}
                </button>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 加载更多 -->
    <view class="load-more" v-if="!loading && activities.length > 0">
      <view v-if="hasMore" class="load-more-btn" @click="loadMore">
        <text>加载更多</text>
      </view>
      <view v-else class="no-more">
        <text>没有更多活动了</text>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useUserStore } from '../../stores/user'
import { getActivities, participateActivity, getUserParticipatedActivities } from '../../api/campus'

const userStore = useUserStore()

const searchKeyword = ref('')
const activeFilter = ref('all')
const showAdvancedFilter = ref(false)
const selectedActivityTypes = ref([])
const selectedStatus = ref('all')
const loading = ref(false)
const activities = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const isMyActivities = ref(false)

const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value)
})

const hasMore = computed(() => {
  return currentPage.value < totalPages.value
})

// 筛选选项
const filterOptions = [
  { label: '全部', value: 'all' },
  { label: '最新活动', value: 'latest' },
  { label: '热门活动', value: 'popular' },
  { label: '线上活动', value: 'online' },
  { label: '线下活动', value: 'offline' }
]

// 活动类型选项
const activityTypes = [
  { label: '促销活动', value: 'promotion' },
  { label: '主题活动', value: 'theme' },
  { label: '节日活动', value: 'festival' },
  { label: '校园赛事', value: 'competition' },
  { label: '学习活动', value: 'study' }
]

// 状态选项
const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '即将开始', value: 'upcoming' },
  { label: '进行中', value: 'ongoing' },
  { label: '已结束', value: 'ended' }
]

// 方法
const handleSearch = () => {
  currentPage.value = 1
  loadActivities()
}

const handleFilterChange = (filterValue) => {
  activeFilter.value = filterValue
  currentPage.value = 1
  loadActivities()
}

const toggleAdvancedFilter = () => {
  showAdvancedFilter.value = !showAdvancedFilter.value
}

const handleActivityTypeChange = (e) => {
  selectedActivityTypes.value = e.detail.value
}

const handleStatusChange = (e) => {
  selectedStatus.value = e.detail.value
}

const applyFilters = () => {
  currentPage.value = 1
  loadActivities()
}

const resetFilters = () => {
  selectedActivityTypes.value = []
  selectedStatus.value = 'all'
}

const loadActivities = async () => {
  loading.value = true
  try {
    if (isMyActivities.value) {
      // 加载用户参与的活动
      const response = await getUserParticipatedActivities()
      if (response && response.code === 200) {
        activities.value = response.data || []
        total.value = activities.value.length
      } else if (Array.isArray(response)) {
        activities.value = response
        total.value = response.length
      } else {
        activities.value = []
        total.value = 0
        uni.showToast({ title: '加载失败', icon: 'none' })
      }
    } else {
      // 加载所有活动
      const params = {
        page: currentPage.value - 1,
        size: pageSize.value,
        keyword: searchKeyword.value,
        status: selectedStatus.value === 'all' ? undefined : selectedStatus.value
      }
      
      const response = await getActivities(params)
      if (response.code === 200) {
        activities.value = response.data.list
        total.value = response.data.total
      } else {
        uni.showToast({ title: response.message || '加载失败', icon: 'none' })
      }
    }
  } catch (error) {
    console.error('加载活动失败:', error)
    uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadActivities()
}

const loadMore = () => {
  if (hasMore.value) {
    currentPage.value++
    loadActivities()
  }
}

const goToDetail = (id) => {
  uni.navigateTo({ url: `/pages/activity/detail?id=${id}` })
}

const handleParticipate = async (activityId, activity) => {
  const now = new Date()
  const startTime = activity.startTime ? new Date(activity.startTime) : null
  const endTime = activity.endTime ? new Date(activity.endTime) : null
  
  if (!startTime) {
    uni.showToast({ title: '活动时间未确定', icon: 'none' })
    return
  }
  
  if (now < startTime || (now >= startTime && (!endTime || now <= endTime))) {
    try {
      const response = await participateActivity(activityId)
      if (response.code === 200) {
        uni.showToast({ title: '参与成功', icon: 'success' })
        // 刷新活动列表
        loadActivities()
      } else {
        uni.showToast({ title: response.message || '参与失败', icon: 'none' })
      }
    } catch (error) {
      console.error('参与活动失败:', error)
      uni.showToast({ title: '网络错误，请稍后重试', icon: 'none' })
    }
  } else {
    uni.showToast({ title: '该活动已结束，无法参与', icon: 'none' })
  }
}

const getActivityStatusClass = (activity) => {
  const now = new Date()
  const startTime = activity.startTime ? new Date(activity.startTime) : null
  const endTime = activity.endTime ? new Date(activity.endTime) : null
  
  if (!startTime) return 'status-upcoming'
  if (now < startTime) return 'status-upcoming'
  if (now >= startTime && (!endTime || now <= endTime)) return 'status-ongoing'
  return 'status-ended'
}

const getActivityStatusText = (activity) => {
  const now = new Date()
  const startTime = activity.startTime ? new Date(activity.startTime) : null
  const endTime = activity.endTime ? new Date(activity.endTime) : null
  
  if (!startTime) return '即将开始'
  if (now < startTime) return '即将开始'
  if (now >= startTime && (!endTime || now <= endTime)) return '进行中'
  return '已结束'
}

const getActivityTimeTag = (startTime) => {
  const startDate = new Date(startTime)
  const today = new Date()
  const tomorrow = new Date(today)
  tomorrow.setDate(today.getDate() + 1)
  
  if (startDate.toDateString() === today.toDateString()) {
    return '今日'
  } else if (startDate.toDateString() === tomorrow.toDateString()) {
    return '明日'
  } else {
    return '近期'
  }
}

const formatDateRange = (startTime, endTime) => {
  if (!startTime) return ''
  
  const start = new Date(startTime)
  const end = endTime ? new Date(endTime) : null
  
  if (end && start.toDateString() === end.toDateString()) {
    return `${start.toLocaleDateString()} ${start.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })} - ${end.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else if (end) {
    return `${start.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })} - ${end.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })}`
  } else {
    return start.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
  }
}

// 生命周期
onMounted(() => {
  // 检查是否是"我的活动"模式
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || currentPage.$page?.options || {}
  if (options.tab === 'my') {
    isMyActivities.value = true
  }
  loadActivities()
})
</script>

<style scoped>
/* 动画定义 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(40rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20rpx);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes skeleton-loading {
  0% {
    background-position: 200% 0;
  }
  100% {
    background-position: -200% 0;
  }
}

.activities-page {
  min-height: 100vh;
  background: #f9fafb;
  padding: 32rpx 32rpx 60rpx;
}

/* 页面头部样式 */
.page-header {
  text-align: center;
  margin-bottom: 40rpx;
  animation: fadeInUp 0.8s ease-out forwards;
}

.page-title {
  font-size: 48rpx;
  font-weight: 800;
  color: #111827;
  margin-bottom: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.title-icon {
  font-size: 40rpx;
  color: #FF7A00;
}

.page-subtitle {
  font-size: 24rpx;
  color: #6b7280;
  margin: 0;
}

/* 搜索和筛选区域样式 */
.search-filter-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 32rpx;
  padding: 28rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  margin-bottom: 40rpx;
  backdrop-filter: blur(30rpx);
  border: 2rpx solid #e5e7eb;
  animation: slideDown 0.5s ease-out forwards;
  opacity: 0;
  position: relative;
}

.search-filter-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 8rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 32rpx 32rpx 0 0;
}

.search-container {
  display: flex;
  gap: 12rpx;
  margin-bottom: 24rpx;
}

.search-input {
  flex: 1;
  padding: 20rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  font-size: 24rpx;
  background: #f9fafb;
}

.search-btn {
  padding: 20rpx 28rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 20rpx;
  font-size: 24rpx;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.2);
}

.filter-tags {
  display: flex;
  flex-wrap: nowrap;
  gap: 12rpx;
  margin-bottom: 24rpx;
  overflow-x: auto;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 8rpx;
}

.filter-tags::-webkit-scrollbar {
  display: none;
}

.filter-tag {
  padding: 16rpx 32rpx;
  border-radius: 60rpx;
  border: 4rpx solid #d1d5db;
  background: white;
  color: #6b7280;
  font-size: 24rpx;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-tag.active {
  border-color: #FF7A00;
  background: #FF7A00;
  color: white;
  transform: translateY(-4rpx);
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.2);
}

.advanced-filter-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  padding: 16rpx 24rpx;
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  font-size: 24rpx;
  color: #374151;
  margin-top: 16rpx;
}

.filter-icon {
  font-size: 24rpx;
}

.filter-popup {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  align-items: flex-end;
}

.filter-popup-content {
  width: 100%;
  background: white;
  border-radius: 32rpx 32rpx 0 0;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.popup-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx;
  border-bottom: 2rpx solid #e5e7eb;
}

.popup-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #111827;
}

.popup-close {
  font-size: 32rpx;
  color: #6b7280;
  padding: 8rpx;
}

.popup-body {
  flex: 1;
  padding: 32rpx;
  overflow-y: auto;
  max-height: 60vh;
}

.popup-footer {
  display: flex;
  gap: 16rpx;
  padding: 24rpx 32rpx;
  border-top: 2rpx solid #e5e7eb;
  background: white;
}

.reset-btn {
  flex: 1;
  padding: 24rpx;
  background: #f9fafb;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  font-size: 26rpx;
  color: #374151;
}

.filter-item {
  margin-bottom: 24rpx;
}

.filter-label {
  display: block;
  font-size: 24rpx;
  font-weight: 600;
  color: #111827;
  margin-bottom: 16rpx;
}

.filter-options {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
}

.checkbox-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: #374151;
}

.radio-group {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: #374151;
}

.apply-btn {
  flex: 1;
  padding: 24rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 20rpx;
  font-size: 26rpx;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.2);
}

/* 活动列表样式 */
.activities-list {
  margin-bottom: 40rpx;
}

.activities-grid {
  display: flex;
  flex-direction: column;
  gap: 32rpx;
}

/* 活动卡片样式 */
.activity-card {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 32rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(30rpx);
  border: 2rpx solid #e5e7eb;
  transition: all 0.3s;
  cursor: pointer;
  animation: fadeInUp 0.6s ease-out forwards;
  opacity: 0;
  position: relative;
}

.activity-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 8rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  transform: scaleX(0);
  transition: transform 0.3s;
}

.activity-card:active::before {
  transform: scaleX(1);
}

.card-body {
  display: flex;
  flex-direction: column;
}

.activity-image {
  position: relative;
  height: 280rpx;
  overflow: hidden;
  background: #f3f4f6;
  border-radius: 32rpx 32rpx 0 0;
}

.activity-image image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.activity-card:active .activity-image image {
  transform: scale(1.05);
}

.activity-status {
  position: absolute;
  top: 20rpx;
  right: 20rpx;
  padding: 12rpx 24rpx;
  border-radius: 24rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: white;
  z-index: 10;
}

.status-upcoming {
  background: linear-gradient(135deg, #3B82F6 0%, #60A5FA 100%);
}

.status-ongoing {
  background: linear-gradient(135deg, #10B981 0%, #34D399 100%);
}

.status-ended {
  background: linear-gradient(135deg, #9CA3AF 0%, #D1D5DB 100%);
}

.activity-info {
  padding: 32rpx;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.activity-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 16rpx;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-description {
  font-size: 26rpx;
  color: #6b7280;
  margin-bottom: 24rpx;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-meta {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-bottom: 24rpx;
  font-size: 24rpx;
  color: #6b7280;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.meta-icon {
  font-size: 24rpx;
  color: #FF7A00;
}

.activity-tags {
  display: flex;
  gap: 12rpx;
  margin-bottom: 24rpx;
}

.tag {
  padding: 8rpx 20rpx;
  border-radius: 24rpx;
  font-size: 20rpx;
  font-weight: 600;
}

.type-tag {
  background: rgba(255, 122, 0, 0.1);
  color: #FF7A00;
}

.time-tag {
  background: rgba(16, 185, 129, 0.1);
  color: #10B981;
}

.activity-actions {
  display: flex;
  gap: 12rpx;
  margin-top: auto;
}

.activity-actions button {
  flex: 1;
  font-size: 24rpx;
  border-radius: 16rpx;
  padding: 16rpx 24rpx;
}

/* 加载状态 */
.loading-state {
  padding: 32rpx 0;
}

.skeleton-card {
  background: white;
  border-radius: 32rpx;
  overflow: hidden;
  margin-bottom: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.skeleton-image {
  height: 280rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
}

.skeleton-content {
  padding: 32rpx;
}

.skeleton-title {
  height: 64rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 16rpx;
  border-radius: 8rpx;
}

.skeleton-text {
  height: 32rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  margin-bottom: 16rpx;
  border-radius: 8rpx;
  width: 80%;
}

.skeleton-meta {
  height: 24rpx;
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8rpx;
  width: 60%;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 120rpx 32rpx;
}

.empty-text {
  display: block;
  margin-top: 32rpx;
  color: #9ca3af;
  font-size: 28rpx;
}

.load-more {
  margin-top: 40rpx;
  text-align: center;
}

.load-more-btn {
  padding: 24rpx 48rpx;
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 24rpx;
  font-size: 26rpx;
  color: #374151;
  display: inline-block;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.no-more {
  padding: 32rpx;
  color: #9ca3af;
  font-size: 24rpx;
}

/* 响应式设计 */
@media (max-width: 768rpx) {
  .activities-page {
    padding: 24rpx 24rpx 40rpx;
  }
  
  .page-title {
    font-size: 36rpx;
  }
  
  .page-subtitle {
    font-size: 20rpx;
  }
  
  .search-filter-section {
    padding: 20rpx;
  }
  
  .filter-tags {
    gap: 8rpx;
  }
  
  .filter-tag {
    padding: 12rpx 24rpx;
    font-size: 20rpx;
  }
  
  .activity-image {
    height: 240rpx;
  }
  
  .activity-info {
    padding: 24rpx;
  }
  
  .activity-title {
    font-size: 28rpx;
  }
  
  .activity-description {
    font-size: 24rpx;
  }
  
  .meta-item {
    font-size: 22rpx;
  }
}
</style>