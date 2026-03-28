<template>
  <div class="statistics-dashboard">
    <!-- 顶部标题栏 -->
    <div class="dashboard-header">
      <div class="header-left">
        <div class="logo-wrapper">
          <div class="logo-icon">CC</div>
          <div class="logo-text">CampusCycle</div>
        </div>
        <div class="title-wrapper">
          <h1 class="dashboard-title">数据可视化大屏</h1>
          <div class="subtitle">实时监控 · 智能分析 · 数据驱动</div>
        </div>
      </div>
      <div class="header-right">
        <div class="current-time">
          <div class="time">{{ currentTime }}</div>
          <div class="date">{{ currentDate }}</div>
        </div>
        <el-button class="refresh-btn" @click="refreshData" :loading="loading">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <!-- 核心指标卡片 -->
    <div class="metrics-grid">
      <div class="metric-card" v-for="(metric, index) in coreMetrics" :key="index">
        <div class="metric-icon" :style="{ background: metric.gradient }">
          <el-icon><component :is="metric.icon" /></el-icon>
        </div>
        <div class="metric-content">
          <div class="metric-value">
            <span class="value">{{ metric.value }}</span>
            <span class="unit">{{ metric.unit }}</span>
          </div>
          <div class="metric-label">{{ metric.label }}</div>
          <div class="metric-trend" :class="metric.trend > 0 ? 'up' : 'down'">
            <el-icon><component :is="metric.trend > 0 ? 'Top' : 'Bottom'" /></el-icon>
            <span>{{ Math.abs(metric.trend) }}%</span>
          </div>
        </div>
        <div class="metric-bg-icon">
          <el-icon><component :is="metric.icon" /></el-icon>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-container">
      <!-- 第一行：交易趋势 -->
      <div class="chart-row">
        <div class="chart-card large">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><TrendCharts /></el-icon>
              交易趋势分析
            </div>
            <div class="chart-actions">
              <el-radio-group v-model="transactionTimeRange" size="small">
                <el-radio-button value="7days">近7天</el-radio-button>
                <el-radio-button value="30days">近30天</el-radio-button>
              </el-radio-group>
            </div>
          </div>
          <div class="chart-body">
            <div ref="transactionTrendChart" class="chart"></div>
          </div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><PieChart /></el-icon>
              用户活跃度分布
            </div>
          </div>
          <div class="chart-body">
            <div ref="userActivityChart" class="chart"></div>
          </div>
        </div>
      </div>

      <!-- 第二行：商品和分类 -->
      <div class="chart-row">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><Histogram /></el-icon>
              热门分类 TOP10
            </div>
          </div>
          <div class="chart-body">
            <div ref="categoryRankChart" class="chart"></div>
          </div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><DataLine /></el-icon>
              商品发布趋势
            </div>
          </div>
          <div class="chart-body">
            <div ref="productTrendChart" class="chart"></div>
          </div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><Location /></el-icon>
              校区交易分布
            </div>
          </div>
          <div class="chart-body">
            <div ref="campusDistributionChart" class="chart"></div>
          </div>
        </div>
      </div>

      <!-- 第三行：排行榜 -->
      <div class="chart-row">
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><View /></el-icon>
              浏览量排行 TOP10
            </div>
          </div>
          <div class="chart-body ranking-list">
            <div 
              v-for="(item, index) in viewRankList" 
              :key="item.productId"
              class="ranking-item"
            >
              <div class="rank-number" :class="{ top: index < 3 }">{{ index + 1 }}</div>
              <div class="rank-content">
                <div class="rank-name">{{ item.productName }}</div>
                <div class="rank-bar">
                  <div class="rank-bar-inner" :style="{ width: (item.value / viewRankList[0].value * 100) + '%' }"></div>
                </div>
              </div>
              <div class="rank-value">{{ item.value }}</div>
            </div>
          </div>
        </div>
        
        <div class="chart-card">
          <div class="chart-header">
            <div class="chart-title">
              <el-icon><Star /></el-icon>
              收藏量排行 TOP10
            </div>
          </div>
          <div class="chart-body ranking-list">
            <div 
              v-for="(item, index) in favoriteRankList" 
              :key="item.productId"
              class="ranking-item"
            >
              <div class="rank-number" :class="{ top: index < 3 }">{{ index + 1 }}</div>
              <div class="rank-content">
                <div class="rank-name">{{ item.productName }}</div>
                <div class="rank-bar">
                  <div class="rank-bar-inner favorite" :style="{ width: (item.value / favoriteRankList[0].value * 100) + '%' }"></div>
                </div>
              </div>
              <div class="rank-value">{{ item.value }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'
import { 
  Refresh, TrendCharts, PieChart, Histogram, DataLine, 
  Location, View, Star, Top, Bottom, User, ShoppingCart, 
  Money, DocumentChecked
} from '@element-plus/icons-vue'

const loading = ref(false)
const currentTime = ref('')
const currentDate = ref('')
const transactionTimeRange = ref('7days')

const transactionStats = ref({})
const userStats = ref({})
const productStats = ref({})
const campusStats = ref({})

const transactionTrendChart = ref(null)
const userActivityChart = ref(null)
const categoryRankChart = ref(null)
const productTrendChart = ref(null)
const campusDistributionChart = ref(null)

let timeInterval = null

// 核心指标
const coreMetrics = computed(() => [
  {
    label: '总交易量',
    value: transactionStats.value.totalTransactions || 0,
    unit: '笔',
    icon: 'ShoppingCart',
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    trend: 12.5
  },
  {
    label: '总交易额',
    value: ((transactionStats.value.totalAmount || 0) / 10000).toFixed(2),
    unit: '万元',
    icon: 'Money',
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    trend: 8.3
  },
  {
    label: '总用户数',
    value: userStats.value.totalUsers || 0,
    unit: '人',
    icon: 'User',
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    trend: 15.2
  },
  {
    label: '交易成功率',
    value: ((transactionStats.value.successRate || 0) * 100).toFixed(1),
    unit: '%',
    icon: 'DocumentChecked',
    gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    trend: 3.8
  }
])

const viewRankList = computed(() => productStats.value.viewRank || [])
const favoriteRankList = computed(() => productStats.value.favoriteRank || [])

const updateTime = () => {
  const now = new Date()
  currentTime.value = now.toLocaleTimeString('zh-CN', { hour12: false })
  currentDate.value = now.toLocaleDateString('zh-CN', { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long'
  })
}

const fetchStatistics = async () => {
  loading.value = true
  try {
    const data = await axios.get('/statistics')
    
    transactionStats.value = data.transactionStats || {}
    userStats.value = data.userStats || {}
    productStats.value = data.productStats || {}
    campusStats.value = data.campusStats || {}
    
    renderCharts()
  } catch (error) {
    console.error('获取统计数据失败:', error)
  } finally {
    loading.value = false
  }
}

const refreshData = () => {
  fetchStatistics()
}

const renderCharts = () => {
  renderTransactionTrendChart()
  renderUserActivityChart()
  renderCategoryRankChart()
  renderProductTrendChart()
  renderCampusDistributionChart()
}

const renderTransactionTrendChart = () => {
  const chart = echarts.init(transactionTrendChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(16, 31, 56, 0.95)',
      borderColor: '#1a3a5c',
      borderWidth: 1,
      textStyle: { color: '#fff' }
    },
    legend: {
      data: ['交易量', '交易额'],
      textStyle: { color: '#8b9dc3' },
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: transactionStats.value.transactionTrend?.map(item => item.date) || [],
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3' }
    },
    yAxis: [
      {
        type: 'value',
        name: '交易量',
        axisLine: { lineStyle: { color: '#1a3a5c' } },
        axisLabel: { color: '#8b9dc3' },
        splitLine: { lineStyle: { color: '#1a3a5c', opacity: 0.3 } }
      },
      {
        type: 'value',
        name: '交易额',
        axisLine: { lineStyle: { color: '#1a3a5c' } },
        axisLabel: { color: '#8b9dc3' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '交易量',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: transactionStats.value.transactionTrend?.map(item => item.value) || [],
        itemStyle: { color: '#4facfe' },
        lineStyle: { width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(79, 172, 254, 0.5)' },
            { offset: 1, color: 'rgba(79, 172, 254, 0.05)' }
          ])
        }
      },
      {
        name: '交易额',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        yAxisIndex: 1,
        data: transactionStats.value.amountTrend?.map(item => item.value) || [],
        itemStyle: { color: '#f5576c' },
        lineStyle: { width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 87, 108, 0.5)' },
            { offset: 1, color: 'rgba(245, 87, 108, 0.05)' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

const renderUserActivityChart = () => {
  const chart = echarts.init(userActivityChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(16, 31, 56, 0.95)',
      borderColor: '#1a3a5c',
      borderWidth: 1,
      textStyle: { color: '#fff' }
    },
    series: [
      {
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#0a1628',
          borderWidth: 3
        },
        label: {
          show: true,
          position: 'outside',
          color: '#8b9dc3',
          formatter: '{b}: {c}人'
        },
        labelLine: {
          lineStyle: { color: '#1a3a5c' }
        },
        emphasis: {
          label: { show: true, fontSize: 16, fontWeight: 'bold' },
          itemStyle: {
            shadowBlur: 20,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        data: userStats.value.activityDistribution?.map((item, index) => ({
          name: item.name,
          value: item.value,
          itemStyle: {
            color: ['#4facfe', '#43e97b', '#f5576c', '#ffd93d'][index]
          }
        })) || []
      }
    ]
  }
  chart.setOption(option)
}

const renderCategoryRankChart = () => {
  const chart = echarts.init(categoryRankChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(16, 31, 56, 0.95)',
      borderColor: '#1a3a5c',
      borderWidth: 1,
      textStyle: { color: '#fff' }
    },
    grid: {
      left: '3%',
      right: '10%',
      bottom: '3%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3' },
      splitLine: { lineStyle: { color: '#1a3a5c', opacity: 0.3 } }
    },
    yAxis: {
      type: 'category',
      data: productStats.value.hotCategories?.map(item => item.categoryName).reverse() || [],
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3' }
    },
    series: [
      {
        type: 'bar',
        data: productStats.value.hotCategories?.map((item, index) => ({
          value: item.productCount,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#667eea' },
              { offset: 1, color: '#764ba2' }
            ])
          }
        })).reverse() || [],
        barWidth: '60%',
        itemStyle: {
          borderRadius: [0, 4, 4, 0]
        }
      }
    ]
  }
  chart.setOption(option)
}

const renderProductTrendChart = () => {
  const chart = echarts.init(productTrendChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(16, 31, 56, 0.95)',
      borderColor: '#1a3a5c',
      borderWidth: 1,
      textStyle: { color: '#fff' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: productStats.value.productTrend?.map(item => item.date) || [],
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3' }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3' },
      splitLine: { lineStyle: { color: '#1a3a5c', opacity: 0.3 } }
    },
    series: [
      {
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: productStats.value.productTrend?.map(item => item.value) || [],
        itemStyle: { color: '#43e97b' },
        lineStyle: { width: 3 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(67, 233, 123, 0.5)' },
            { offset: 1, color: 'rgba(67, 233, 123, 0.05)' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

const renderCampusDistributionChart = () => {
  const chart = echarts.init(campusDistributionChart.value)
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      backgroundColor: 'rgba(16, 31, 56, 0.95)',
      borderColor: '#1a3a5c',
      borderWidth: 1,
      textStyle: { color: '#fff' }
    },
    legend: {
      data: ['用户数', '商品数', '交易数'],
      textStyle: { color: '#8b9dc3' },
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: campusStats.value.campusDistribution?.map(item => item.campusName) || [],
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3', rotate: 30 }
    },
    yAxis: {
      type: 'value',
      axisLine: { lineStyle: { color: '#1a3a5c' } },
      axisLabel: { color: '#8b9dc3' },
      splitLine: { lineStyle: { color: '#1a3a5c', opacity: 0.3 } }
    },
    series: [
      {
        name: '用户数',
        type: 'bar',
        data: campusStats.value.campusDistribution?.map(item => item.userCount) || [],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#4facfe' },
            { offset: 1, color: '#00f2fe' }
          ])
        }
      },
      {
        name: '商品数',
        type: 'bar',
        data: campusStats.value.campusDistribution?.map(item => item.productCount) || [],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#43e97b' },
            { offset: 1, color: '#38f9d7' }
          ])
        }
      },
      {
        name: '交易数',
        type: 'bar',
        data: campusStats.value.campusDistribution?.map(item => item.transactionCount) || [],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#f5576c' },
            { offset: 1, color: '#f093fb' }
          ])
        }
      }
    ]
  }
  chart.setOption(option)
}

onMounted(() => {
  updateTime()
  timeInterval = setInterval(updateTime, 1000)
  fetchStatistics()
})

onBeforeUnmount(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;500;600;700;900&family=Rajdhani:wght@300;400;500;600;700&display=swap');

.statistics-dashboard {
  min-height: 100vh;
  background: linear-gradient(135deg, #0a1628 0%, #1a2a4a 50%, #0f1f38 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.statistics-dashboard::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: 
    radial-gradient(circle at 20% 50%, rgba(79, 172, 254, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(245, 87, 108, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 40% 20%, rgba(67, 233, 123, 0.08) 0%, transparent 50%);
  pointer-events: none;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px 30px;
  background: rgba(16, 31, 56, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(79, 172, 254, 0.2);
  position: relative;
  z-index: 1;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 30px;
}

.logo-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  font-weight: 900;
  font-family: 'Orbitron', sans-serif;
  box-shadow: 0 4px 20px rgba(255, 122, 0, 0.4);
}

.logo-text {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-family: 'Orbitron', sans-serif;
  letter-spacing: 1px;
}

.title-wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.dashboard-title {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  margin: 0;
  font-family: 'Rajdhani', sans-serif;
  letter-spacing: 2px;
  text-shadow: 0 0 20px rgba(79, 172, 254, 0.5);
}

.subtitle {
  font-size: 14px;
  color: #8b9dc3;
  letter-spacing: 3px;
  font-family: 'Rajdhani', sans-serif;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.current-time {
  text-align: right;
}

.time {
  font-size: 36px;
  font-weight: 700;
  color: #4facfe;
  font-family: 'Orbitron', sans-serif;
  letter-spacing: 2px;
  text-shadow: 0 0 20px rgba(79, 172, 254, 0.5);
}

.date {
  font-size: 14px;
  color: #8b9dc3;
  margin-top: 4px;
  font-family: 'Rajdhani', sans-serif;
}

.refresh-btn {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  color: white;
  padding: 12px 24px;
  border-radius: 12px;
  font-weight: 600;
  font-family: 'Rajdhani', sans-serif;
  transition: all 0.3s;
  box-shadow: 0 4px 15px rgba(255, 122, 0, 0.3);
}

.refresh-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 122, 0, 0.4);
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 30px;
  position: relative;
  z-index: 1;
}

.metric-card {
  background: rgba(16, 31, 56, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(79, 172, 254, 0.2);
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.metric-card:hover {
  transform: translateY(-5px);
  border-color: rgba(79, 172, 254, 0.5);
  box-shadow: 0 8px 30px rgba(79, 172, 254, 0.2);
}

.metric-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
  flex-shrink: 0;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
}

.metric-content {
  flex: 1;
  position: relative;
  z-index: 1;
}

.metric-value {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 4px;
}

.metric-value .value {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  font-family: 'Orbitron', sans-serif;
}

.metric-value .unit {
  font-size: 14px;
  color: #8b9dc3;
  font-family: 'Rajdhani', sans-serif;
}

.metric-label {
  font-size: 14px;
  color: #8b9dc3;
  margin-bottom: 8px;
  font-family: 'Rajdhani', sans-serif;
}

.metric-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
  font-family: 'Rajdhani', sans-serif;
}

.metric-trend.up {
  color: #43e97b;
}

.metric-trend.down {
  color: #f5576c;
}

.metric-bg-icon {
  position: absolute;
  right: -10px;
  bottom: -10px;
  font-size: 100px;
  color: rgba(79, 172, 254, 0.05);
  z-index: 0;
}

.charts-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: relative;
  z-index: 1;
}

.chart-row {
  display: grid;
  gap: 20px;
}

.chart-row:first-child {
  grid-template-columns: 2fr 1fr;
}

.chart-row:nth-child(2) {
  grid-template-columns: repeat(3, 1fr);
}

.chart-row:nth-child(3) {
  grid-template-columns: repeat(2, 1fr);
}

.chart-card {
  background: rgba(16, 31, 56, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px solid rgba(79, 172, 254, 0.2);
  overflow: hidden;
  transition: all 0.3s;
}

.chart-card:hover {
  border-color: rgba(79, 172, 254, 0.5);
  box-shadow: 0 8px 30px rgba(79, 172, 254, 0.2);
}

.chart-header {
  padding: 20px 24px;
  border-bottom: 1px solid rgba(79, 172, 254, 0.2);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  font-family: 'Rajdhani', sans-serif;
}

.chart-title .el-icon {
  font-size: 20px;
  color: #4facfe;
}

.chart-body {
  padding: 20px;
  height: 300px;
}

.chart {
  width: 100%;
  height: 100%;
}

.ranking-list {
  height: auto;
  max-height: 320px;
  overflow-y: auto;
  padding: 16px;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  margin-bottom: 12px;
  background: rgba(26, 58, 92, 0.3);
  border-radius: 8px;
  transition: all 0.3s;
}

.ranking-item:hover {
  background: rgba(26, 58, 92, 0.6);
  transform: translateX(5px);
}

.rank-number {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: rgba(79, 172, 254, 0.2);
  color: #8b9dc3;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-family: 'Orbitron', sans-serif;
  flex-shrink: 0;
}

.rank-number.top {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
}

.rank-content {
  flex: 1;
}

.rank-name {
  font-size: 14px;
  color: #fff;
  margin-bottom: 8px;
  font-family: 'Rajdhani', sans-serif;
}

.rank-bar {
  height: 6px;
  background: rgba(26, 58, 92, 0.5);
  border-radius: 3px;
  overflow: hidden;
}

.rank-bar-inner {
  height: 100%;
  background: linear-gradient(90deg, #4facfe 0%, #00f2fe 100%);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.rank-bar-inner.favorite {
  background: linear-gradient(90deg, #f5576c 0%, #f093fb 100%);
}

.rank-value {
  font-size: 16px;
  font-weight: 700;
  color: #4facfe;
  font-family: 'Orbitron', sans-serif;
  min-width: 60px;
  text-align: right;
}

:deep(.el-radio-button__inner) {
  background: rgba(26, 58, 92, 0.5);
  border-color: rgba(79, 172, 254, 0.3);
  color: #8b9dc3;
}

:deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-color: #ff7a00;
  color: white;
}

@media (max-width: 1600px) {
  .metrics-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .chart-row:first-child {
    grid-template-columns: 1fr;
  }
  
  .chart-row:nth-child(2) {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 1200px) {
  .chart-row:nth-child(2),
  .chart-row:nth-child(3) {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    gap: 20px;
    align-items: flex-start;
  }
  
  .header-right {
    width: 100%;
    justify-content: space-between;
  }
  
  .metrics-grid {
    grid-template-columns: 1fr;
  }
  
  .dashboard-title {
    font-size: 24px;
  }
  
  .time {
    font-size: 28px;
  }
}
</style>
