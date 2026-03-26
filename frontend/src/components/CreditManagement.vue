<template>
  <div class="credit-management">
    <!-- 信用信息卡片 -->
    <el-card class="credit-card" :body-style="{ padding: '20px' }">
      <template #header>
        <div class="credit-header">
          <el-icon><InfoFilled /></el-icon>
          <span class="credit-title">信用信息</span>
        </div>
      </template>
      
      <div class="credit-info">
        <div class="credit-main">
          <div class="credit-level" :class="creditLevelClass">
            <div class="level-icon" :class="levelIconClass">
              {{ creditInfo.currentLevel.charAt(0) }}
            </div>
            <div class="level-info">
              <div class="level-name">{{ creditInfo.currentLevel }}</div>
              <div class="level-desc">{{ getLevelDescription(creditInfo.currentLevel) }}</div>
            </div>
          </div>
          
          <div class="credit-score">
            <div class="score-value">{{ creditInfo.currentScore }}</div>
            <div class="score-label">信用分</div>
          </div>
        </div>
        
        <!-- 信用分进度条 -->
        <div class="credit-progress">
          <div class="progress-item">
            <span class="progress-label">信用分</span>
            <el-progress 
              :percentage="creditInfo.currentScore" 
              :format="formatProgress" 
              :color="getProgressColor(creditInfo.currentScore)"
            />
          </div>
          
          <div class="progress-item">
            <span class="progress-label">好评率</span>
            <el-progress 
              :percentage="creditInfo.positiveRate || 0" 
              :format="formatProgress" 
              :color="getProgressColor(creditInfo.positiveRate || 0)"
            />
          </div>
        </div>
        
        <!-- 评价统计 -->
        <div class="evaluation-stats">
          <div class="stats-item">
            <div class="stats-value">{{ creditInfo.totalEvaluations || 0 }}</div>
            <div class="stats-label">总评价</div>
          </div>
          <div class="stats-item">
            <div class="stats-value">{{ creditInfo.positiveEvaluations || 0 }}</div>
            <div class="stats-label">好评</div>
          </div>
          <div class="stats-item">
            <div class="stats-value">{{ creditInfo.negativeEvaluations || 0 }}</div>
            <div class="stats-label">差评</div>
          </div>
        </div>
      </div>
    </el-card>
    
    <!-- 信用记录 -->
    <el-card class="credit-records-card" :body-style="{ padding: '20px' }">
      <template #header>
        <div class="credit-header">
          <el-icon><Document /></el-icon>
          <span class="credit-title">信用记录</span>
        </div>
      </template>
      
      <div class="credit-records">
        <el-empty 
          v-if="creditRecords.length === 0" 
          description="暂无信用记录"
        />
        
        <el-timeline v-else>
          <el-timeline-item 
            v-for="(record, index) in creditRecords" 
            :key="index"
            :type="record.changeAmount >= 0 ? 'success' : 'danger'"
            :timestamp="formatDate(record.createTime)"
          >
            <div class="record-content">
              <div class="record-reason">{{ record.changeReason }}</div>
              <div class="record-score">
                <span :class="record.changeAmount >= 0 ? 'score-increase' : 'score-decrease'">
                  {{ record.changeAmount >= 0 ? '+' : '' }}{{ record.changeAmount }}分
                </span>
                <span class="current-score">当前: {{ record.creditScore }}分</span>
              </div>
              <div class="record-level">
                信用等级: <span :class="getLevelClass(record.creditLevel)">{{ record.creditLevel }}</span>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      
      <!-- 分页 -->
      <div class="pagination" v-if="creditRecords.length > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalRecords"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 信用等级规则 -->
    <el-card class="credit-rules-card" :body-style="{ padding: '20px' }">
      <template #header>
        <div class="credit-header">
          <el-icon><DocumentChecked /></el-icon>
          <span class="credit-title">信用等级规则</span>
        </div>
      </template>
      
      <div class="credit-rules">
        <el-table :data="creditRules" style="width: 100%">
          <el-table-column prop="level" label="信用等级" width="120">
            <template #default="scope">
              <span :class="getLevelClass(scope.row.level)">{{ scope.row.level }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="minScore" label="最低分数" width="100" />
          <el-table-column prop="maxScore" label="最高分数" width="100" />
          <el-table-column prop="description" label="等级描述" />
        </el-table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { InfoFilled, Document, DocumentChecked } from '@element-plus/icons-vue'

const props = defineProps({
  creditInfo: {
    type: Object,
    default: () => ({
      currentScore: 80,
      currentLevel: '良好',
      lastUpdateTime: new Date(),
      totalEvaluations: 0,
      positiveEvaluations: 0,
      negativeEvaluations: 0,
      positiveRate: 0
    })
  },
  creditRecords: {
    type: Array,
    default: () => []
  },
  creditRules: {
    type: Array,
    default: () => [
      {
        minScore: 90,
        maxScore: 100,
        level: '优秀',
        description: '信用极好，值得信赖'
      },
      {
        minScore: 80,
        maxScore: 89,
        level: '良好',
        description: '信用良好，交易安全'
      },
      {
        minScore: 60,
        maxScore: 79,
        level: '一般',
        description: '信用一般，建议谨慎交易'
      },
      {
        minScore: 40,
        maxScore: 59,
        level: '较差',
        description: '信用较差，需注意交易风险'
      },
      {
        minScore: 0,
        maxScore: 39,
        level: '差',
        description: '信用极差，建议避免交易'
      }
    ]
  }
})

const emit = defineEmits(['page-change'])

const currentPage = ref(1)
const pageSize = ref(10)
const totalRecords = computed(() => props.creditRecords.length)

const creditLevelClass = computed(() => {
  const level = props.creditInfo.currentLevel
  return `level-${level.toLowerCase()}`
})

const levelIconClass = computed(() => {
  const level = props.creditInfo.currentLevel
  return `icon-${level.toLowerCase()}`
})

const getLevelDescription = (level) => {
  const rule = props.creditRules.find(rule => rule.level === level)
  return rule ? rule.description : ''
}

const formatProgress = (percentage) => {
  return `${percentage}%`
}

const getProgressColor = (score) => {
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 60) return '#E6A23C'
  if (score >= 40) return '#F56C6C'
  return '#909399'
}

const getLevelClass = (level) => {
  return `level-${level.toLowerCase()}`
}

const handleSizeChange = (size) => {
  pageSize.value = size
  emit('page-change', {
    page: currentPage.value,
    size: size
  })
}

const handleCurrentChange = (current) => {
  currentPage.value = current
  emit('page-change', {
    page: current,
    size: pageSize.value
  })
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}
</script>

<style scoped>
.credit-management {
  width: 100%;
}

.credit-card,
.credit-records-card,
.credit-rules-card {
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.credit-header {
  display: flex;
  align-items: center;
}

.credit-header .el-icon {
  margin-right: 8px;
  color: #409EFF;
}

.credit-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.credit-info {
  width: 100%;
}

.credit-main {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.credit-level {
  display: flex;
  align-items: center;
  padding: 10px 20px;
  border-radius: 8px;
  background-color: #f9f9f9;
}

.level-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  margin-right: 15px;
}

.level-info {
  display: flex;
  flex-direction: column;
}

.level-name {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 4px;
}

.level-desc {
  font-size: 14px;
  color: #606266;
}

.credit-score {
  text-align: center;
}

.score-value {
  font-size: 36px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 4px;
}

.score-label {
  font-size: 14px;
  color: #606266;
}

.credit-progress {
  margin-bottom: 20px;
}

.progress-item {
  margin-bottom: 15px;
}

.progress-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
}

.evaluation-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.stats-item {
  text-align: center;
}

.stats-value {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 4px;
}

.stats-label {
  font-size: 14px;
  color: #606266;
}

.credit-records {
  margin-bottom: 20px;
}

.record-content {
  padding: 10px;
  background-color: #f9f9f9;
  border-radius: 4px;
}

.record-reason {
  font-size: 14px;
  margin-bottom: 8px;
  color: #303133;
}

.record-score {
  font-size: 14px;
  margin-bottom: 4px;
}

.score-increase {
  color: #67C23A;
  font-weight: bold;
}

.score-decrease {
  color: #F56C6C;
  font-weight: bold;
}

.current-score {
  margin-left: 10px;
  color: #606266;
}

.record-level {
  font-size: 12px;
  color: #909399;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.level-优秀 {
  border-left: 4px solid #67C23A;
}

.level-良好 {
  border-left: 4px solid #409EFF;
}

.level-一般 {
  border-left: 4px solid #E6A23C;
}

.level-较差 {
  border-left: 4px solid #F56C6C;
}

.level-差 {
  border-left: 4px solid #909399;
}

.icon-优秀 {
  background-color: #67C23A;
  color: #fff;
}

.icon-良好 {
  background-color: #409EFF;
  color: #fff;
}

.icon-一般 {
  background-color: #E6A23C;
  color: #fff;
}

.icon-较差 {
  background-color: #F56C6C;
  color: #fff;
}

.icon-差 {
  background-color: #909399;
  color: #fff;
}
</style>
