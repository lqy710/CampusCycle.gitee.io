<template>
  <div class="activity-detail-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-button type="primary" plain @click="$router.back()" class="back-button">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h1 class="page-title">{{ activity.name }}</h1>
    </div>

    <!-- 活动详情内容 -->
    <div class="activity-content" v-if="!loading">
      <!-- 活动海报区域 -->
      <div class="activity-poster-section">
        <div class="poster-container">
          <img :src="activity.posterUrl || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iODAwIiBoZWlnaHQ9IjQwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iODAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjQwMCIgeT0iMjAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='" :alt="activity.name" class="activity-poster">
          <div class="poster-overlay">
            <div class="activity-status-badge" :class="getActivityStatusClass(activityStatus)">
              {{ getActivityStatusText(activityStatus) }}
            </div>
          </div>
        </div>

        <!-- 活动基本信息 -->
        <div class="activity-info-section">
          <h2 class="activity-name">{{ activity.name }}</h2>
          <div class="activity-meta-info">
            <div class="meta-row">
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
            <div class="meta-row">
              <div class="meta-item">
                <el-icon><Star /></el-icon>
                <span>{{ activity.type || '通用活动' }}</span>
              </div>
              <div class="meta-item">
                <el-icon><Clock /></el-icon>
                <span>发布于 {{ formatDate(activity.createdAt) }}</span>
              </div>
            </div>
          </div>

          <!-- 活动操作按钮 -->
          <div class="activity-actions">
            <el-button 
              type="primary" 
              size="large" 
              class="participate-button"
              :class="{ 'is-participated': hasParticipated }"
              :disabled="!canParticipate && !hasParticipated"
              @click="handleParticipate"
            >
              <el-icon><UserFilled /></el-icon>
              {{ participateButtonText }}
            </el-button>
            <el-button 
              type="success" 
              size="large" 
              class="share-button"
              @click="handleShare"
            >
              <el-icon><Share /></el-icon>
              分享活动
            </el-button>
            <el-button 
              type="default" 
              size="large" 
              class="favorite-button"
              :class="{ favorited: isFavorited }"
              @click="handleFavorite"
            >
              <el-icon v-if="isFavorited"><StarFilled /></el-icon>
              <el-icon v-else><Star /></el-icon>
              {{ isFavorited ? '已收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- 活动详情标签页 -->
      <el-tabs v-model="activeTab" class="activity-tabs">
        <!-- 活动详情标签 -->
        <el-tab-pane label="活动详情" name="detail">
          <div class="tab-content">
            <div class="activity-description">
              <h3 class="section-title">活动介绍</h3>
              <p>{{ activity.description }}</p>
            </div>

            <div class="activity-rules">
              <h3 class="section-title">活动规则</h3>
              <div class="rules-content" v-if="activity.rules">
                <div v-for="(rule, index) in formatRules(activity.rules)" :key="index" class="rule-item">
                  <el-icon><Check /></el-icon>
                  <span>{{ rule }}</span>
                </div>
              </div>
              <p v-else>暂无规则说明</p>
            </div>

            <div class="activity-notes">
              <h3 class="section-title">注意事项</h3>
              <p>{{ activity.notes || '请仔细阅读活动规则，按照要求参与活动。' }}</p>
            </div>
          </div>
        </el-tab-pane>

        <!-- 活动商品标签 -->
        <el-tab-pane label="活动商品" name="products" v-if="activityProducts.length > 0">
          <div class="tab-content">
            <div class="products-grid">
              <el-card
                v-for="product in activityProducts"
                :key="product.id"
                class="product-card"
                shadow="hover"
                @click="goToProductDetail(product.id)"
              >
                <div class="card-body">
                  <div class="product-image">
                    <img :src="getProductImage(product)" :alt="product.name" />
                  </div>
                  <div class="product-info">
                    <h4 class="product-title">{{ product.name }}</h4>
                    <div class="product-price">
                      <span class="activity-price">¥{{ product.activityPrice }}</span>
                      <span class="original-price">¥{{ product.originalPrice }}</span>
                    </div>
                    <div class="product-discount">
                      {{ Math.round(product.discount * 10) }}折
                    </div>
                    <div class="product-stock">
                      库存: {{ product.stock }}件
                    </div>
                  </div>
                </div>
              </el-card>
            </div>
          </div>
        </el-tab-pane>

        <!-- 活动评论标签 -->
        <el-tab-pane label="活动评论" name="comments">
          <div class="tab-content">
            <!-- 评论输入框 -->
            <div class="comment-input-section" v-if="isLoggedIn">
              <h3 class="section-title">发表评论</h3>
              <el-input
                v-model="commentContent"
                type="textarea"
                :rows="3"
                placeholder="请输入您的评论..."
                class="comment-input"
              ></el-input>
              <div class="comment-actions">
                <el-button type="primary" @click="submitComment">
                  发表评论
                </el-button>
              </div>
            </div>

            <!-- 评论列表 -->
            <div class="comments-list">
              <h3 class="section-title">全部评论</h3>
              <div v-if="comments.length === 0" class="empty-comments">
                <el-empty description="暂无评论" />
              </div>
              <div v-else>
                <el-card
                  v-for="comment in comments"
                  :key="comment.id"
                  class="comment-card"
                >
                  <div class="comment-header">
                    <div class="commenter-info">
                      <el-avatar :src="comment.userAvatar" :size="40">
                        {{ comment.username?.charAt(0).toUpperCase() || 'U' }}
                      </el-avatar>
                      <div class="commenter-meta">
                        <div class="commenter-name">{{ comment.username }}</div>
                        <div class="comment-time">{{ formatDate(comment.createdAt) }}</div>
                      </div>
                    </div>
                    <div class="comment-actions">
                      <el-button 
                        type="text" 
                        class="like-button"
                        :class="{ liked: comment.isLiked }"
                        @click="handleLikeComment(comment.id)"
                      >
                        <el-icon v-if="comment.isLiked"><StarFilled /></el-icon>
                        <el-icon v-else><Star /></el-icon>
                        {{ comment.likeCount || 0 }}
                      </el-button>
                    </div>
                  </div>
                  <div class="comment-content">{{ comment.content }}</div>
                </el-card>
              </div>

              <!-- 评论分页 -->
              <div class="comments-pagination" v-if="comments.length > 0">
                <el-pagination
                  v-model:current-page="commentCurrentPage"
                  v-model:page-size="commentPageSize"
                  :page-sizes="[10, 20, 50]"
                  layout="total, sizes, prev, pager, next, jumper"
                  :total="commentsTotal"
                  @size-change="handleCommentSizeChange"
                  @current-change="handleCommentCurrentChange"
                />
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 加载状态 -->
    <div class="loading-state" v-if="loading">
      <el-skeleton :rows="10" animated />
    </div>

    <!-- 分享弹窗 -->
    <el-dialog
      v-model="shareDialogVisible"
      title="分享活动"
      width="400px"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
      :lock-scroll="false"
      destroy-on-close
    >
      <div class="share-dialog-content">
        <div class="share-options">
          <div class="share-option" @click="shareToWeChat">
            <el-icon><ChatDotRound /></el-icon>
            <span>微信</span>
          </div>
          <div class="share-option" @click="shareToWeibo">
            <el-icon><Connection /></el-icon>
            <span>微博</span>
          </div>
          <div class="share-option" @click="shareToQQ">
            <el-icon><Message /></el-icon>
            <span>QQ</span>
          </div>
          <div class="share-option" @click="copyShareLink">
            <el-icon><Link /></el-icon>
            <span>复制链接</span>
          </div>
        </div>
        <div class="share-link">
          <el-input v-model="shareLink" readonly class="link-input" />
        </div>
      </div>
    </el-dialog>

    <!-- 参与成功弹窗 -->
    <el-dialog
      v-model="participateSuccessVisible"
      title="报名成功"
      width="400px"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
      :modal="true"
      :append-to-body="true"
      :lock-scroll="false"
      destroy-on-close
      @closed="handleDialogClosed"
    >
      <div class="success-content">
        <div class="success-icon">
          <el-icon><Check /></el-icon>
        </div>
        <h3 class="success-title">您已成功报名参与活动！</h3>
        <p class="success-message">活动开始前我们会提醒您，请注意查收通知。</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="closeSuccessDialog">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ArrowLeft, Calendar, MapLocation, UserFilled, Star, StarFilled, Clock, 
  Share, Check, User, Message as MessageIcon, ChatDotRound, Connection, Link 
} from '@element-plus/icons-vue'
import axios from 'axios'
import useUserStore from '../stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 数据
const activityId = ref(route.params.id)
const activity = ref({})
const activityProducts = ref([])
const comments = ref([])
const loading = ref(true)
const activeTab = ref('detail')
const commentContent = ref('')
const commentCurrentPage = ref(1)
const commentPageSize = ref(10)
const commentsTotal = ref(0)
const shareDialogVisible = ref(false)
const participateSuccessVisible = ref(false)
const isFavorited = ref(false)
const hasParticipated = ref(false)
const shareLink = ref('')

// 计算属性
const isLoggedIn = computed(() => userStore.isLoggedIn)

const canParticipate = computed(() => {
  const now = new Date()
  const startTime = activity.value.startTime ? new Date(activity.value.startTime) : null
  const endTime = activity.value.endTime ? new Date(activity.value.endTime) : null
  
  if (!startTime) return false
  if (now < startTime) return true
  if (now >= startTime && (!endTime || now <= endTime)) return true
  return false
})

const participateButtonText = computed(() => {
  const now = new Date()
  const startTime = activity.value.startTime ? new Date(activity.value.startTime) : null
  const endTime = activity.value.endTime ? new Date(activity.value.endTime) : null
  
  if (!startTime) return '活动时间未定'
  if (now > endTime) return '活动已结束'
  if (hasParticipated.value) return '已报名'
  return '立即报名'
})

const activityStatus = computed(() => {
  const now = new Date()
  const startTime = activity.value.startTime ? new Date(activity.value.startTime) : null
  const endTime = activity.value.endTime ? new Date(activity.value.endTime) : null
  
  if (!startTime) return 'upcoming'
  if (now < startTime) return 'upcoming'
  if (now >= startTime && (!endTime || now <= endTime)) return 'ongoing'
  return 'ended'
})

// 方法
const loadActivityDetail = async () => {
  loading.value = true
  try {
    // 加载活动详情
    const activityResponse = await axios.get(`/activities/${activityId.value}`)
    activity.value = activityResponse

    // 加载活动商品
    const productsResponse = await axios.get(`/activities/${activityId.value}/products`)
    activityProducts.value = productsResponse?.list || []

    // 加载活动评论
    await loadComments()

    // 检查是否已收藏
    if (isLoggedIn.value) {
      await checkFavoriteStatus()
      await checkParticipationStatus()
    }

    // 生成分享链接
    shareLink.value = `${window.location.origin}/activity/${activityId.value}`
  } catch (error) {
    console.error('加载活动详情失败:', error)
    ElMessage.error('加载活动详情失败，请重试')
  } finally {
    loading.value = false
  }
}

const checkParticipationStatus = async () => {
  try {
    const response = await axios.get(`/activities/${activityId.value}/check-participation`)
    hasParticipated.value = response?.participated || false
  } catch (error) {
    console.error('检查报名状态失败:', error)
    hasParticipated.value = false
  }
}

const loadComments = async () => {
  try {
    const response = await axios.get(`/activities/${activityId.value}/comments`, {
      params: {
        page: commentCurrentPage.value,
        size: commentPageSize.value
      }
    })
    comments.value = response?.list || []
    commentsTotal.value = response?.total || 0
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const checkFavoriteStatus = async () => {
  isFavorited.value = false
}

const handleParticipate = async () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!canParticipate.value) {
    ElMessage.info('该活动已结束，无法报名')
    return
  }

  if (hasParticipated.value) {
    ElMessageBox.confirm(
      '确定要取消报名吗？取消后可以重新报名。',
      '取消报名',
      {
        confirmButtonText: '确定取消',
        cancelButtonText: '暂不取消',
        type: 'warning',
        closeOnClickModal: true,
        closeOnPressEscape: true
      }
    ).then(async () => {
      try {
        await axios.post(`/activities/${activityId.value}/cancel-participation`)
        hasParticipated.value = false
        activity.value.participantCount = Math.max((activity.value.participantCount || 1) - 1, 0)
        ElMessage.success('已取消报名')
      } catch (error) {
        console.error('取消报名失败:', error)
        ElMessage.error('取消报名失败，请重试')
      }
    }).catch(() => {
      // 用户点击取消，不做任何操作
    })
    return
  }

  try {
    await axios.post(`/activities/${activityId.value}/participate`)
    hasParticipated.value = true
    participateSuccessVisible.value = true
    activity.value.participantCount = (activity.value.participantCount || 0) + 1
  } catch (error) {
    console.error('报名失败:', error)
    const errorMessage = error.message || error.response?.data?.message || '报名失败，请重试'
    ElMessage.error(errorMessage)
  }
}

const closeSuccessDialog = async () => {
  participateSuccessVisible.value = false
  await nextTick()
}

const handleDialogClosed = async () => {
  await nextTick()
}

const handleShare = () => {
  shareDialogVisible.value = true
}

const handleFavorite = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  isFavorited.value = !isFavorited.value
  ElMessage.success(isFavorited.value ? '收藏成功' : '取消收藏成功')
}

const submitComment = () => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  axios.post(`/activities/${activityId.value}/comments`, {
    content: commentContent.value
  })
    .then(() => {
      ElMessage.success('评论发表成功')
      commentContent.value = ''
      // 重新加载评论
      commentCurrentPage.value = 1
      loadComments()
    })
    .catch(error => {
      console.error('发表评论失败:', error)
      ElMessage.error('发表评论失败，请重试')
    })
}

const handleLikeComment = (commentId) => {
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  axios.post(`/comments/${commentId}/like`)
    .then(() => {
      const comment = comments.value.find(c => c.id === commentId)
      if (comment) {
        comment.isLiked = !comment.isLiked
        comment.likeCount = (comment.likeCount || 0) + (comment.isLiked ? 1 : -1)
      }
    })
    .catch(error => {
      console.error('点赞失败:', error)
      ElMessage.error('点赞失败，请重试')
    })
}

const handleCommentSizeChange = (size) => {
  commentPageSize.value = size
  commentCurrentPage.value = 1
  loadComments()
}

const handleCommentCurrentChange = (page) => {
  commentCurrentPage.value = page
  loadComments()
}

const shareToWeChat = () => {
  ElMessage.info('请打开微信扫描二维码分享')
}

const shareToWeibo = () => {
  const url = `http://service.weibo.com/share/share.php?url=${encodeURIComponent(shareLink.value)}&title=${encodeURIComponent(activity.value.name)}`
  window.open(url, '_blank')
}

const shareToQQ = () => {
  const url = `https://connect.qq.com/widget/shareqq/index.html?url=${encodeURIComponent(shareLink.value)}&title=${encodeURIComponent(activity.value.name)}`
  window.open(url, '_blank')
}

const copyShareLink = () => {
  navigator.clipboard.writeText(shareLink.value)
    .then(() => {
      ElMessage.success('链接复制成功')
    })
    .catch(() => {
      ElMessage.error('复制失败，请手动复制')
    })
}

const goToProductDetail = (productId) => {
  router.push(`/product/${productId}`)
}

const getActivityStatusClass = (status) => {
  const classMap = {
    upcoming: 'status-upcoming',
    ongoing: 'status-ongoing',
    ended: 'status-ended'
  }
  return classMap[status] || 'status-upcoming'
}

const getActivityStatusText = (status) => {
  const textMap = {
    upcoming: '即将开始',
    ongoing: '进行中',
    ended: '已结束'
  }
  return textMap[status] || '即将开始'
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

const formatRules = (rules) => {
  if (typeof rules === 'string') {
    try {
      const parsedRules = JSON.parse(rules)
      if (Array.isArray(parsedRules)) {
        return parsedRules
      } else if (typeof parsedRules === 'object') {
        return Object.values(parsedRules)
      }
    } catch (e) {
      return [rules]
    }
  } else if (Array.isArray(rules)) {
    return rules
  }
  return ['暂无规则说明']
}

const getProductImage = (product) => {
  if (!product) return ''
  
  let productImage = ''
  
  if (product.images) {
    if (typeof product.images === 'string') {
      try {
        const imagesArray = JSON.parse(product.images)
        if (Array.isArray(imagesArray) && imagesArray.length > 0) {
          productImage = imagesArray[0]
        }
      } catch (e) {
        console.error('解析images字段失败:', e)
      }
    } else if (Array.isArray(product.images) && product.images.length > 0) {
      productImage = product.images[0]
    }
  }
  
  if (!productImage && product.image) {
    productImage = product.image
  }
  
  if (productImage && !productImage.startsWith('http://') && !productImage.startsWith('https://')) {
    if (!productImage.startsWith('/')) {
      productImage = '/' + productImage
    }
  }
  
  return productImage || 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjQwMCIgZmlsbD0iI2ZmZiIvPjx0ZXh0IHg9IjIwMCIgeT0iMjAwIiBmb250LWZhbWlseT0iQXJpYWwiIGZvbnQtc2l6ZT0iMjAiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGZpbGw9IiNmNGY0ZjQiPk5vIEltYWdlPC90ZXh0Pjwvc3ZnPg=='
}

// 生命周期
onMounted(async () => {
  await userStore.initUserInfo()
  await loadActivityDetail()
})
</script>

<style scoped>
.activity-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: 100px 20px 40px;
  background-color: #F9FAFB;
  min-height: calc(100vh - 140px);
}

/* 页面头部样式 */
.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 40px;
  animation: fadeInUp 0.8s ease-out forwards;
}

.back-button {
  margin-right: 20px;
}

.page-title {
  font-size: 32px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin: 0;
  flex: 1;
}

/* 活动详情内容样式 */
.activity-content {
  animation: fadeInUp 0.8s ease-out forwards;
  animation-delay: 0.2s;
  opacity: 0;
}

/* 活动海报区域样式 */
.activity-poster-section {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-2xl);
  padding: 32px;
  box-shadow: var(--shadow-xl);
  margin-bottom: 40px;
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
}

.poster-container {
  position: relative;
  margin-bottom: 32px;
  border-radius: var(--border-radius-xl);
  overflow: hidden;
  box-shadow: var(--shadow-lg);
}

.activity-poster {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: var(--border-radius-xl);
}

.poster-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.2), transparent);
  display: flex;
  align-items: flex-start;
  padding: 24px;
}

.activity-status-badge {
  padding: 8px 20px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 700;
  color: var(--color-text-inverse);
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

/* 活动信息区域样式 */
.activity-info-section {
  text-align: center;
}

.activity-name {
  font-size: 28px;
  font-weight: 800;
  color: var(--color-text-primary);
  margin-bottom: 24px;
}

.activity-meta-info {
  margin-bottom: 32px;
}

.meta-row {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 32px;
  margin-bottom: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: var(--color-text-secondary);
}

.meta-item .el-icon {
  font-size: 18px;
  color: var(--color-primary);
}

/* 活动操作按钮样式 */
.activity-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

.participate-button {
  min-width: 160px;
}

.participate-button.is-participated {
  background: var(--color-success);
  border-color: var(--color-success);
}

.participate-button.is-participated:hover {
  background: var(--color-success-dark);
  border-color: var(--color-success-dark);
}

.share-button {
  min-width: 140px;
}

.favorite-button {
  min-width: 120px;
}

.favorite-button.favorited {
  color: var(--color-warning);
}

/* 活动标签页样式 */
.activity-tabs {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  padding: 24px;
  box-shadow: var(--shadow-xl);
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
}

.tab-content {
  padding: 24px 0;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 活动详情内容样式 */
.activity-description {
  margin-bottom: 32px;
}

.activity-description p {
  font-size: 16px;
  line-height: 1.6;
  color: var(--color-text-primary);
  margin: 0;
}

.activity-rules {
  margin-bottom: 32px;
}

.rules-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  font-size: 16px;
  line-height: 1.5;
  color: var(--color-text-primary);
}

.rule-item .el-icon {
  color: var(--color-success);
  font-size: 18px;
  margin-top: 2px;
  flex-shrink: 0;
}

.activity-notes {
  margin-bottom: 32px;
}

.activity-notes p {
  font-size: 16px;
  line-height: 1.6;
  color: var(--color-text-secondary);
  margin: 0;
  padding: 16px;
  background: var(--color-warning-transparent);
  border-radius: var(--border-radius-lg);
  border-left: 4px solid var(--color-warning);
}

/* 活动商品样式 */
.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.product-card {
  transition: all var(--transition-normal);
  cursor: pointer;
}

.product-card:hover {
  transform: translateY(-8px);
  box-shadow: var(--shadow-xl);
}

.card-body {
  display: flex;
  flex-direction: column;
}

.product-image {
  height: 200px;
  overflow: hidden;
  border-radius: var(--border-radius-lg);
  margin-bottom: 16px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform var(--transition-slow);
}

.product-card:hover .product-image img {
  transform: scale(1.1);
}

.product-info {
  flex: 1;
}

.product-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 12px;
  line-height: 1.4;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 8px;
}

.activity-price {
  font-size: 20px;
  font-weight: 800;
  color: var(--color-error);
}

.original-price {
  font-size: 14px;
  color: var(--color-text-secondary);
  text-decoration: line-through;
}

.product-discount {
  font-size: 14px;
  color: var(--color-success);
  font-weight: 600;
  margin-bottom: 8px;
}

.product-stock {
  font-size: 13px;
  color: var(--color-text-secondary);
}

/* 评论区域样式 */
.comment-input-section {
  margin-bottom: 32px;
}

.comment-input {
  margin-bottom: 16px;
}

.comments-list {
  margin-top: 32px;
}

.comment-card {
  margin-bottom: 16px;
  transition: all var(--transition-normal);
}

.comment-card:hover {
  box-shadow: var(--shadow-lg);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.commenter-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.commenter-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.commenter-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.comment-time {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.comment-actions {
  display: flex;
  gap: 8px;
}

.like-button.liked {
  color: var(--color-warning);
}

.comment-content {
  font-size: 16px;
  line-height: 1.6;
  color: var(--color-text-primary);
}

.comments-pagination {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}

/* 分享弹窗样式 */
.share-dialog-content {
  padding: 24px 0;
}

.share-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 32px;
}

.share-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px;
  border: 2px solid var(--color-dark-700);
  border-radius: var(--border-radius-lg);
  cursor: pointer;
  transition: all var(--transition-normal);
}

.share-option:hover {
  border-color: var(--color-primary);
  background: var(--color-primary-transparent);
  transform: translateY(-4px);
  box-shadow: var(--shadow-lg);
}

.share-option .el-icon {
  font-size: 32px;
  color: var(--color-primary);
}

.share-link {
  margin-top: 24px;
}

/* 参与成功弹窗样式 */
.success-content {
  text-align: center;
  padding: 24px 0;
}

.success-icon {
  width: 80px;
  height: 80px;
  background: var(--color-success-gradient);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  box-shadow: var(--shadow-xl);
}

.success-icon .el-icon {
  font-size: 48px;
  color: var(--color-text-inverse);
}

.success-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 12px;
}

.success-message {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin: 0;
}

/* 加载状态样式 */
.loading-state {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--border-radius-xl);
  padding: 32px;
  box-shadow: var(--shadow-xl);
  backdrop-filter: blur(15px);
  border: 1px solid var(--color-dark-600);
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .meta-row {
    gap: 24px;
  }

  .activity-actions {
    flex-direction: column;
    align-items: center;
  }

  .participate-button,
  .share-button,
  .favorite-button {
    min-width: 200px;
    width: 100%;
  }
}

@media (max-width: 768px) {
  .activity-detail-page {
    padding: 80px 16px 32px;
  }

  .page-title {
    font-size: 24px;
  }

  .activity-poster-section {
    padding: 20px;
  }

  .activity-poster {
    height: 200px;
  }

  .meta-row {
    flex-direction: column;
    align-items: center;
    gap: 16px;
  }

  .meta-item {
    font-size: 14px;
  }

  .activity-tabs {
    padding: 16px;
  }

  .tab-content {
    padding: 16px 0;
  }

  .section-title {
    font-size: 18px;
  }

  .activity-description p,
  .rule-item,
  .comment-content {
    font-size: 14px;
  }

  .products-grid {
    grid-template-columns: 1fr;
  }

  .share-options {
    grid-template-columns: 1fr;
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
</style>