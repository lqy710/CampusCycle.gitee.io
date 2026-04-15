<template>
  <view class="credit-page">
    <view class="credit-header">
      <text class="credit-title">信用等级</text>
      <text class="credit-score">{{ creditInfo.currentScore }}分</text>
    </view>
    
    <view class="credit-level-display" :class="getCreditLevelClass(creditInfo.currentLevel)">
      <text class="credit-level-text">{{ creditInfo.currentLevel }}</text>
      <text class="credit-desc">{{ getCreditDescription(creditInfo.currentLevel) }}</text>
    </view>
    
    <view class="credit-stats">
      <view class="credit-stat-item">
        <text class="stat-value">{{ creditInfo.totalEvaluations || 0 }}</text>
        <text class="stat-label">总评价</text>
      </view>
      <view class="credit-stat-item">
        <text class="stat-value">{{ creditInfo.positiveEvaluations || 0 }}</text>
        <text class="stat-label">好评</text>
      </view>
      <view class="credit-stat-item">
        <text class="stat-value">{{ creditInfo.negativeEvaluations || 0 }}</text>
        <text class="stat-label">差评</text>
      </view>
      <view class="credit-stat-item">
        <text class="stat-value">{{ Math.round((creditInfo.positiveRate || 0) * 100) }}%</text>
        <text class="stat-label">好评率</text>
      </view>
    </view>
    
    <view class="credit-rules">
      <text class="rules-title">信用等级规则</text>
      <view class="rule-item" v-for="rule in creditRules" :key="rule.level">
        <text class="rule-level">{{ rule.level }}</text>
        <text class="rule-score">{{ rule.minScore }}-{{ rule.maxScore }}分</text>
        <text class="rule-desc">{{ rule.description }}</text>
      </view>
    </view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import axios from '../../utils/request'

const userStore = useUserStore()

const creditInfo = ref({
  currentLevel: '普通',
  currentScore: 0,
  totalEvaluations: 0,
  positiveEvaluations: 0,
  negativeEvaluations: 0,
  positiveRate: 0
})

const creditRules = ref([
  { level: '普通', minScore: 0, maxScore: 99, description: '新用户初始等级' },
  { level: '良好', minScore: 100, maxScore: 299, description: '完成10次以上交易' },
  { level: '优秀', minScore: 300, maxScore: 499, description: '完成50次以上交易' },
  { level: '精英', minScore: 500, maxScore: 999, description: '完成100次以上交易' },
  { level: '大师', minScore: 1000, maxScore: 9999, description: '完成500次以上交易' }
])

const getCreditLevelClass = (level) => {
  switch (level) {
    case '普通':
      return 'credit-normal'
    case '良好':
      return 'credit-good'
    case '优秀':
      return 'credit-excellent'
    case '精英':
      return 'credit-elite'
    case '大师':
      return 'credit-master'
    default:
      return ''
  }
}

const getCreditDescription = (level) => {
  switch (level) {
    case '普通':
      return '新用户初始等级'
    case '良好':
      return '完成10次以上交易'
    case '优秀':
      return '完成50次以上交易'
    case '精英':
      return '完成100次以上交易'
    case '大师':
      return '完成500次以上交易'
    default:
      return ''
  }
}

const loadCreditInfo = async () => {
  try {
    uni.showLoading({ title: '加载中...' })
    const userId = userStore.userInfo?.id
    if (userId) {
      const response = await axios.get(`/credit/user/${userId}`)
      creditInfo.value = response || {}
    }
  } catch (error) {
    console.error('加载信用信息失败:', error)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    uni.hideLoading()
  }
}

onMounted(() => {
  loadCreditInfo()
})
</script>

<style scoped>
.credit-page {
  min-height: 100vh;
  background-color: #f9fafb;
  padding: 24rpx;
}

.credit-header {
  background: white;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.credit-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #111827;
}

.credit-score {
  font-size: 48rpx;
  font-weight: 700;
  color: #FF7A00;
}

.credit-level-display {
  background: white;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  text-align: center;
}

.credit-normal {
  border-left: 4rpx solid #9CA3AF;
}

.credit-good {
  border-left: 4rpx solid #10B981;
}

.credit-excellent {
  border-left: 4rpx solid #3B82F6;
}

.credit-elite {
  border-left: 4rpx solid #8B5CF6;
}

.credit-master {
  border-left: 4rpx solid #F59E0B;
}

.credit-level-text {
  font-size: 48rpx;
  font-weight: 700;
  color: #111827;
  display: block;
  margin-bottom: 16rpx;
}

.credit-desc {
  font-size: 24rpx;
  color: #6b7280;
}

.credit-stats {
  background: white;
  border-radius: 16rpx;
  padding: 32rpx;
  margin-bottom: 24rpx;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
}

.credit-stat-item {
  text-align: center;
}

.stat-value {
  font-size: 32rpx;
  font-weight: 600;
  color: #FF7A00;
  display: block;
  margin-bottom: 8rpx;
}

.stat-label {
  font-size: 20rpx;
  color: #6b7280;
}

.credit-rules {
  background: white;
  border-radius: 16rpx;
  padding: 32rpx;
}

.rules-title {
  font-size: 28rpx;
  font-weight: 600;
  color: #111827;
  margin-bottom: 24rpx;
  display: block;
}

.rule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f3f4f6;
}

.rule-item:last-child {
  border-bottom: none;
}

.rule-level {
  font-size: 24rpx;
  font-weight: 600;
  color: #111827;
  min-width: 100rpx;
}

.rule-score {
  font-size: 22rpx;
  color: #6b7280;
  min-width: 120rpx;
}

.rule-desc {
  font-size: 22rpx;
  color: #9ca3af;
  flex: 1;
  text-align: right;
}
</style>
