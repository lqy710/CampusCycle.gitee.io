<template>
  <div class="activities-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <h1 class="page-title">
        <el-icon><Calendar /></el-icon>
        校园活动
      </h1>
      <p class="page-subtitle">发现和参与校园内的精彩活动</p>
    </div>

    <!-- 搜索和筛选区域 -->
    <div class="search-filter-section">
      <div class="search-container">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索活动"
          class="search-input"
          prefix-icon="Search"
          @keyup.enter="handleSearch"
        >
          <template #append>
            <el-button @click="handleSearch" type="primary">
              搜索
            </el-button>
          </template>
        </el-input>
      </div>

      <!-- 快速筛选标签 -->
      <div class="filter-tags">
        <span
          v-for="filter in filterOptions"
          :key="filter.value"
          class="filter-tag"
          :class="{ active: activeFilter === filter.value }"
          @click="handleFilterChange(filter.value)"
        >
          {{ filter.label }}
        </span>
      </div>

      <!-- 高级筛选面板 -->
      <div class="advanced-filter">
        <el-collapse v-model="activeFilterPanels">
          <el-collapse-item title="高级筛选" name="1">
            <div class="filter-content">
              <!-- 活动类型筛选 -->
              <div class="filter-item">
                <label class="filter-label">活动类型</label>
                <el-checkbox-group v-model="selectedActivityTypes" @change="applyFilters">
                  <el-checkbox v-for="type in activityTypes" :key="type.value" :value="type.value" :label="type.label" />
                </el-checkbox-group>
              </div>

              <!-- 活动状态筛选 -->
              <div class="filter-item">
                <label class="filter-label">活动状态</label>
                <el-radio-group v-model="selectedStatus" @change="applyFilters">
                  <el-radio-button value="all">全部</el-radio-button>
                  <el-radio-button value="upcoming">即将开始</el-radio-button>
                  <el-radio-button value="ongoing">进行中</el-radio-button>
                  <el-radio-button value="ended">已结束</el-radio-button>
                </el-radio-group>
              </div>

              <!-- 日期范围筛选 -->
              <div class="filter-item">
                <label class="filter-label">日期范围</label>
                <el-date-picker
                  v-model="dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  @change="applyFilters"
                ></el-date-picker>
              </div>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>

    <!-- 活动列表 -->
    <div class="activities-list">
      <el-skeleton :rows="6" animated v-if="loading"></el-skeleton>
      <div v-else-if="activities.length === 0" class="empty-state">
        <el-empty description="暂无活动" />
      </div>
      <div v-else class="activities-grid">
        <el-card
          v-for="activity in activities"
          :key="activity.id"
          class="activity-card"
          shadow="hover"
          @click="goToActivityDetail(activity.id)"
        >
          <div class="card-body">
            <!-- 活动海报 -->
            <div class="activity-image">
              <img :src="activity.posterUrl || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjIwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMTAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='" :alt="activity.name" />
              <div class="activity-status" :class="getActivityStatusClass(activity)">
                {{ getActivityStatusText(activity) }}
              </div>
            </div>

            <!-- 活动信息 -->
            <div class="activity-info">
              <h3 class="activity-title">{{ activity.name }}</h3>
              <p class="activity-description">{{ activity.description }}</p>

              <!-- 活动元信息 -->
              <div class="activity-meta">
                <div class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ formatDateRange(activity.startTime, activity.endTime) }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><MapLocation /></el-icon>
                  <span>{{ activity.location || '线上活动' }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><UserFilled /></el-icon>
                  <span>{{ activity.participantCount || 0 }}人参与</span>
                </div>
              </div>

              <!-- 活动标签 -->
              <div class="activity-tags">
                <span class="tag type-tag">{{ activity.type }}</span>
                <span class="tag time-tag">{{ getActivityTimeTag(activity.startTime) }}</span>
              </div>

              <!-- 操作按钮 -->
              <div class="activity-actions">
                <el-button size="small" type="primary" @click.stop="goToActivityDetail(activity.id)">
                  查看详情
                </el-button>
                <el-button size="small" @click.stop="handleParticipate(activity.id, activity)">
                  {{ getActivityStatusText(activity) === '进行中' ? '立即参与' : '报名' }}
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="!loading && activities.length > 0">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Search, MapLocation, UserFilled } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()

// 数据
const searchKeyword = ref('')
const activeFilter = ref('all')
const activeFilterPanels = ref([])
const selectedActivityTypes = ref([])
const selectedStatus = ref('all')
const dateRange = ref([])
const loading = ref(false)
const activities = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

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

const applyFilters = () => {
  currentPage.value = 1
  loadActivities()
}

const loadActivities = async () => {
  loading.value = true
  try {
    let response = null
    
    if (activeFilter.value === 'latest') {
      response = await axios.get('/activities/latest/list', {
        params: { limit: 20 }
      })
      activities.value = Array.isArray(response) ? response : []
      total.value = activities.value.length
    } else if (activeFilter.value === 'popular') {
      response = await axios.get('/activities/popular/list', {
        params: { limit: 20 }
      })
      activities.value = Array.isArray(response) ? response : []
      total.value = activities.value.length
    } else if (activeFilter.value === 'online') {
      const params = {
        page: currentPage.value - 1,
        size: pageSize.value,
        keyword: searchKeyword.value || ''
      }
      response = await axios.get('/activities', { params })
      const allActivities = response?.list || []
      activities.value = allActivities.filter(a => 
        a.location && (a.location.toLowerCase().includes('online') || a.location.includes('线上'))
      )
      total.value = activities.value.length
    } else if (activeFilter.value === 'offline') {
      const params = {
        page: currentPage.value - 1,
        size: pageSize.value,
        keyword: searchKeyword.value || ''
      }
      response = await axios.get('/activities', { params })
      const allActivities = response?.list || []
      activities.value = allActivities.filter(a => 
        !a.location || (!a.location.toLowerCase().includes('online') && !a.location.includes('线上'))
      )
      total.value = activities.value.length
    } else {
      const params = {
        page: currentPage.value - 1,
        size: pageSize.value,
        keyword: searchKeyword.value || '',
        type: selectedActivityTypes.value.join(',') || '',
        status: selectedStatus.value === 'all' ? '' : selectedStatus.value
      }
      response = await axios.get('/activities', { params })
      activities.value = response?.list || []
      total.value = response?.total || 0
    }
  } catch (error) {
    console.error('加载活动失败:', error)
    ElMessage.error('加载活动失败，请重试')
  } finally {
    loading.value = false
  }
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  loadActivities()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadActivities()
}

const goToActivityDetail = (activityId) => {
  router.push(`/activity/${activityId}`)
}

const handleParticipate = (activityId, activity) => {
  const now = new Date()
  const startTime = activity.startTime ? new Date(activity.startTime) : null
  const endTime = activity.endTime ? new Date(activity.endTime) : null
  
  if (!startTime) {
    ElMessage.warning('活动时间未确定')
    return
  }
  
  if (now < startTime || (now >= startTime && (!endTime || now <= endTime))) {
    router.push(`/activity/${activityId}`)
  } else {
    ElMessage.info('该活动已结束，无法参与')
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
  loadActivities()
})
</script>

<style scoped>
.activities-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: 100px 20px 40px;
  background-color: #F9FAFB;
  min-height: calc(100vh - 140px);
}

/* 页面头部样式 */
.page-header {
  text-align: center;
  margin-bottom: 40px;
  animation: fadeInUp 0.8s ease-out forwards;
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
}

.page-title .el-icon {
  color: var(--color-primary);
  font-size: 28px;
}

.page-subtitle {
  font-size: 18px;
  color: var(--color-text-secondary);
  margin: 0;
}

/* 搜索和筛选区域样式 */
.search-filter-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  padding: 24px;
  box-shadow: var(--shadow-xl);
  margin-bottom: 40px;
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
  animation: slideDown 0.5s ease-out forwards;
}

.search-container {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
  max-width: 600px;
  margin: 0 auto;
}

.filter-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
}

.filter-tag {
  padding: 8px 16px;
  border-radius: 20px;
  border: 2px solid var(--color-dark-700);
  background: var(--color-background);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-normal);
}

.filter-tag:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
  transform: translateY(-2px);
  box-shadow: 0 4px 6px -1px var(--color-primary-transparent);
}

.filter-tag.active {
  border-color: var(--color-primary);
  background: var(--color-primary);
  color: var(--color-text-inverse);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px var(--color-primary-transparent);
}

.advanced-filter {
  margin-top: 16px;
}

.filter-content {
  padding: 16px;
  background: var(--color-dark-800);
  border-radius: var(--border-radius-lg);
}

.filter-item {
  margin-bottom: 20px;
}

.filter-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 12px;
}

/* 活动列表样式 */
.activities-list {
  margin-bottom: 40px;
}

.activities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 32px;
  padding: 0 20px;
}

/* 活动卡片样式 */
.activity-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-xl);
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
  transition: all var(--transition-normal);
  cursor: pointer;
}

.activity-card:hover {
  transform: translateY(-10px) scale(1.02);
  box-shadow: var(--shadow-2xl);
  border-color: var(--color-primary-transparent);
}

.card-body {
  display: flex;
  flex-direction: column;
}

.activity-image {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.activity-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.activity-card:hover .activity-image img {
  transform: scale(1.1);
}

.activity-status {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 700;
  color: var(--color-text-inverse);
  z-index: 10;
}

.status-upcoming {
  background: var(--color-warning-gradient);
}

.status-ongoing {
  background: var(--color-success-gradient);
}

.status-ended {
  background: var(--color-error-gradient);
}

.activity-info {
  padding: 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.activity-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 12px;
  line-height: 1.4;
}

.activity-description {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-bottom: 16px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 16px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.meta-item .el-icon {
  font-size: 14px;
  color: var(--color-primary);
}

.activity-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.tag {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.type-tag {
  background: var(--color-primary-transparent);
  color: var(--color-primary);
}

.time-tag {
  background: var(--color-success-transparent);
  color: var(--color-success);
}

.activity-actions {
  display: flex;
  gap: 8px;
  margin-top: auto;
}

.activity-actions .el-button {
  flex: 1;
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 40px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .activities-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 24px;
  }
}

@media (max-width: 768px) {
  .activities-page {
    padding: 80px 16px 32px;
  }

  .page-title {
    font-size: 28px;
  }

  .page-subtitle {
    font-size: 16px;
  }

  .search-filter-section {
    padding: 16px;
  }

  .filter-tags {
    gap: 8px;
  }

  .filter-tag {
    padding: 6px 12px;
    font-size: 12px;
  }

  .activities-grid {
    grid-template-columns: 1fr;
    gap: 20px;
    padding: 0 16px;
  }

  .activity-info {
    padding: 16px;
  }

  .activity-meta {
    gap: 12px;
    font-size: 12px;
  }
}

/* 动画定义 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>