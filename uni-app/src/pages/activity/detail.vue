<template>
  <view class="activity-detail-page" v-if="!loading && activity">
    <!-- 页面头部 -->
    <view class="page-header">
      <button class="back-button" @click="goBack">
        <text class="back-icon">←</text>
        <text>返回</text>
      </button>
      <text class="page-title">{{ activity.name }}</text>
    </view>

    <!-- 活动详情内容 -->
    <view class="activity-content">
      <!-- 活动海报区域 -->
      <view class="activity-poster-section">
        <view class="poster-container">
          <image 
            :src="activity.posterUrl || '/static/images/placeholder.png'" 
            mode="aspectFill"
            class="activity-poster"
          />
          <view class="poster-overlay">
            <view class="activity-status-badge" :class="getActivityStatusClass(activityStatus)">
              {{ getActivityStatusText(activityStatus) }}
            </view>
          </view>
        </view>

        <!-- 活动基本信息 -->
        <view class="activity-info-section">
          <text class="activity-name">{{ activity.name }}</text>
          <view class="activity-meta-info">
            <view class="meta-row">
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
            <view class="meta-row">
              <view class="meta-item">
                <text class="meta-icon">⭐</text>
                <text class="meta-text">{{ activity.type || '通用活动' }}</text>
              </view>
              <view class="meta-item">
                <text class="meta-icon">🕒</text>
                <text class="meta-text">发布于 {{ formatDate(activity.createdAt) }}</text>
              </view>
            </view>
          </view>

          <!-- 活动操作按钮 -->
          <view class="activity-actions">
            <button 
              class="participate-button" 
              :class="{ 'is-participated': hasParticipated }"
              :disabled="!canParticipate && !hasParticipated"
              @click="handleParticipate"
            >
              <text class="button-icon">👤</text>
              <text>{{ participateButtonText }}</text>
            </button>
            <button 
              class="share-button"
              @click="handleShare"
            >
              <text class="button-icon">🔗</text>
              <text>分享活动</text>
            </button>
            <button 
              class="favorite-button"
              :class="{ favorited: isFavorited }"
              @click="handleFavorite"
            >
              <text class="button-icon">{{ isFavorited ? '★' : '☆' }}</text>
              <text>{{ isFavorited ? '已收藏' : '收藏' }}</text>
            </button>
          </view>
        </view>
      </view>

      <!-- 活动详情标签页 -->
      <view class="activity-tabs">
        <view class="tab-buttons">
          <view 
            class="tab-button" 
            :class="{ active: activeTab === 'detail' }"
            @click="activeTab = 'detail'"
          >
            活动详情
          </view>
          <view 
            class="tab-button" 
            :class="{ active: activeTab === 'products' }"
            @click="activeTab = 'products'"
            v-if="activityProducts.length > 0"
          >
            活动商品
          </view>
          <view 
            class="tab-button" 
            :class="{ active: activeTab === 'comments' }"
            @click="activeTab = 'comments'"
          >
            活动评论
          </view>
        </view>

        <!-- 活动详情标签 -->
        <view v-if="activeTab === 'detail'" class="tab-content">
          <view class="activity-description">
            <text class="section-title">活动介绍</text>
            <rich-text :nodes="activity.description || '暂无详细描述'" class="description-text"></rich-text>
          </view>

          <view class="activity-rules">
            <text class="section-title">活动规则</text>
            <view class="rules-content" v-if="activity.rules">
              <view v-for="(rule, index) in formatRules(activity.rules)" :key="index" class="rule-item">
                <text class="rule-icon">✓</text>
                <text class="rule-text">{{ rule }}</text>
              </view>
            </view>
            <text v-else class="no-rules">暂无规则说明</text>
          </view>

          <view class="activity-notes">
            <text class="section-title">注意事项</text>
            <text class="notes-text">{{ activity.notes || '请仔细阅读活动规则，按照要求参与活动。' }}</text>
          </view>
        </view>

        <!-- 活动商品标签 -->
        <view v-if="activeTab === 'products' && activityProducts.length > 0" class="tab-content">
          <view class="products-grid">
            <view 
              v-for="product in activityProducts" 
              :key="product.id"
              class="product-card"
              @click="goToProductDetail(product.id)"
            >
              <view class="card-body">
                <view class="product-image">
                  <image :src="getProductImage(product)" mode="aspectFill" />
                </view>
                <view class="product-info">
                  <text class="product-title">{{ product.name }}</text>
                  <view class="product-price">
                    <text class="activity-price">¥{{ product.activityPrice }}</text>
                    <text class="original-price">¥{{ product.originalPrice }}</text>
                  </view>
                  <text class="product-discount">{{ Math.round(product.discount * 10) }}折</text>
                  <text class="product-stock">库存: {{ product.stock }}件</text>
                </view>
              </view>
            </view>
          </view>
        </view>

        <!-- 活动评论标签 -->
        <view v-if="activeTab === 'comments'" class="tab-content">
          <!-- 评论输入框 -->
          <view class="comment-input-section" v-if="isLoggedIn">
            <text class="section-title">发表评论</text>
            <textarea 
              v-model="commentContent" 
              placeholder="请输入您的评论..." 
              class="comment-input"
              rows="3"
            ></textarea>
            <view class="comment-actions">
              <button class="submit-comment-btn" @click="submitComment">
                发表评论
              </button>
            </view>
          </view>

          <!-- 评论列表 -->
          <view class="comments-list">
            <text class="section-title">全部评论</text>
            <view v-if="comments.length === 0" class="empty-comments">
              <text class="empty-text">暂无评论</text>
            </view>
            <view v-else>
              <view 
                v-for="comment in comments" 
                :key="comment.id"
                class="comment-card"
              >
                <view class="comment-header">
                  <view class="commenter-info">
                    <view class="commenter-avatar">
                      <image v-if="comment.userAvatar" :src="getUserAvatar(comment.userAvatar)" mode="aspectFill" />
                      <text v-else>{{ comment.username?.charAt(0).toUpperCase() || 'U' }}</text>
                    </view>
                    <view class="commenter-meta">
                      <text class="commenter-name">{{ comment.username }}</text>
                      <text class="comment-time">{{ formatDate(comment.createdAt) }}</text>
                    </view>
                  </view>
                  <view class="comment-actions">
                    <button 
                      class="like-button" 
                      :class="{ liked: comment.isLiked }"
                      @click="handleLikeComment(comment.id)"
                    >
                      <text class="like-icon">{{ comment.isLiked ? '★' : '☆' }}</text>
                      <text>{{ comment.likeCount || 0 }}</text>
                    </button>
                  </view>
                </view>
                <text class="comment-content">{{ comment.content }}</text>
              </view>
            </view>

            <!-- 评论分页 -->
            <view class="comments-pagination" v-if="comments.length > 0">
              <view class="page-controls">
                <button class="page-btn" :disabled="commentCurrentPage === 1" @click="handleCommentPageChange(commentCurrentPage - 1)">
                  上一页
                </button>
                <text class="page-number">{{ commentCurrentPage }} / {{ totalCommentPages }}</text>
                <button class="page-btn" :disabled="commentCurrentPage === totalCommentPages" @click="handleCommentPageChange(commentCurrentPage + 1)">
                  下一页
                </button>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 分享弹窗 -->
    <view class="share-dialog" v-if="shareDialogVisible">
      <view class="share-dialog-content">
        <view class="share-header">
          <text class="share-title">分享活动</text>
          <button class="close-btn" @click="shareDialogVisible = false">✕</button>
        </view>
        <view class="share-options">
          <view class="share-option" @click="shareToWeChat">
            <text class="share-icon">💬</text>
            <text class="share-label">微信</text>
          </view>
          <view class="share-option" @click="shareToWeibo">
            <text class="share-icon">📱</text>
            <text class="share-label">微博</text>
          </view>
          <view class="share-option" @click="shareToQQ">
            <text class="share-icon">👥</text>
            <text class="share-label">QQ</text>
          </view>
          <view class="share-option" @click="copyShareLink">
            <text class="share-icon">🔗</text>
            <text class="share-label">复制链接</text>
          </view>
        </view>
        <view class="share-link">
          <input v-model="shareLink" readonly class="link-input" />
        </view>
      </view>
    </view>

    <!-- 参与成功弹窗 -->
    <view class="success-dialog" v-if="participateSuccessVisible">
      <view class="success-content">
        <view class="success-icon">✓</view>
        <text class="success-title">您已成功报名参与活动！</text>
        <text class="success-message">活动开始前我们会提醒您，请注意查收通知。</text>
        <button class="success-btn" @click="closeSuccessDialog">
          确定
        </button>
      </view>
    </view>
  </view>

  <!-- 加载状态 -->
  <view v-else-if="loading" class="loading-state">
    <view class="skeleton-card" v-for="i in 3" :key="i">
      <view class="skeleton-image"></view>
      <view class="skeleton-content">
        <view class="skeleton-title"></view>
        <view class="skeleton-text"></view>
        <view class="skeleton-meta"></view>
      </view>
    </view>
  </view>

  <!-- 错误状态 -->
  <view v-else class="error-state">
    <text>活动不存在或已删除</text>
    <button class="back-btn" @click="goBack">返回列表</button>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import { 
  getActivityById, 
  getActivityProducts, 
  getActivityComments, 
  addActivityComment, 
  likeActivityComment, 
  unlikeActivityComment, 
  participateActivity, 
  cancelParticipation, 
  checkParticipation, 
  favoriteActivity, 
  unfavoriteActivity, 
  checkFavoriteStatus 
} from '../../api/campus'

const userStore = useUserStore()

// 数据
const activityId = ref(null)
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

const totalCommentPages = computed(() => {
  return Math.ceil(commentsTotal.value / commentPageSize.value)
})

// 方法
const loadActivityDetail = async () => {
  if (!activityId.value) return
  
  loading.value = true
  try {
    // 获取活动详情
    const activityRes = await getActivityById(activityId.value)
    if (activityRes.code === 200) {
      activity.value = activityRes.data
    } else {
      throw new Error(activityRes.message || '获取活动详情失败')
    }

    // 获取活动商品
    const productsRes = await getActivityProducts(activityId.value)
    if (productsRes.code === 200) {
      activityProducts.value = productsRes.data || []
    }

    // 获取活动评论
    await loadComments()

    // 检查是否已收藏和报名
    if (isLoggedIn.value) {
      await checkActivityFavoriteStatus()
      await checkParticipationStatus()
    }

    // 生成分享链接
    shareLink.value = `http://localhost:8083/activity/${activityId.value}`
  } catch (error) {
    console.error('加载活动详情失败:', error)
    uni.showToast({ title: error.message || '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const checkParticipationStatus = async () => {
  try {
    const res = await checkParticipation(activityId.value)
    if (res.code === 200) {
      hasParticipated.value = res.data
    } else {
      throw new Error(res.message || '检查报名状态失败')
    }
  } catch (error) {
    console.error('检查报名状态失败:', error)
    hasParticipated.value = false
  }
}

const loadComments = async () => {
  try {
    const res = await getActivityComments(activityId.value, {
      page: commentCurrentPage.value,
      size: commentPageSize.value
    })
    if (res.code === 200) {
      comments.value = res.data.records || []
      commentsTotal.value = res.data.total || 0
    } else {
      throw new Error(res.message || '加载评论失败')
    }
  } catch (error) {
    console.error('加载评论失败:', error)
    uni.showToast({ title: error.message || '加载评论失败', icon: 'none' })
  }
}

const checkActivityFavoriteStatus = async () => {
  try {
    const res = await checkFavoriteStatus(activityId.value)
    if (res.code === 200) {
      isFavorited.value = res.data
    } else {
      throw new Error(res.message || '检查收藏状态失败')
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
    isFavorited.value = false
  }
}

const handleParticipate = async () => {
  if (!isLoggedIn.value) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再报名活动',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  if (!canParticipate.value) {
    uni.showToast({ title: '该活动已结束，无法报名', icon: 'none' })
    return
  }

  if (hasParticipated.value) {
    uni.showModal({
      title: '取消报名',
      content: '确定要取消报名吗？取消后可以重新报名。',
      confirmText: '确定取消',
      cancelText: '暂不取消',
      success: async (res) => {
        if (!res.confirm) return
        
        try {
          uni.showLoading({ title: '处理中...' })
          const cancelRes = await cancelParticipation(activityId.value)
          uni.hideLoading()
          
          if (cancelRes.code === 200) {
            hasParticipated.value = false
            activity.value.participantCount = Math.max((activity.value.participantCount || 1) - 1, 0)
            uni.showToast({ title: '已取消报名', icon: 'success' })
          } else {
            throw new Error(cancelRes.message || '取消报名失败')
          }
        } catch (error) {
          uni.hideLoading()
          uni.showToast({ title: error.message || '取消报名失败，请重试', icon: 'none' })
        }
      }
    })
    return
  }

  try {
    uni.showLoading({ title: '报名中...' })
    const participateRes = await participateActivity(activityId.value)
    uni.hideLoading()
    
    if (participateRes.code === 200) {
      hasParticipated.value = true
      participateSuccessVisible.value = true
      activity.value.participantCount = (activity.value.participantCount || 0) + 1
    } else {
      throw new Error(participateRes.message || '报名失败')
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({
      title: error.message || '报名失败，请重试',
      icon: 'none',
      duration: 2000
    })
  }
}

const closeSuccessDialog = async () => {
  participateSuccessVisible.value = false
  await nextTick()
}

const handleShare = () => {
  shareDialogVisible.value = true
}

const handleFavorite = async () => {
  if (!isLoggedIn.value) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再收藏',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  try {
    uni.showLoading({ title: isFavorited.value ? '取消收藏中...' : '收藏中...' })
    const res = isFavorited.value 
      ? await unfavoriteActivity(activityId.value)
      : await favoriteActivity(activityId.value)
    uni.hideLoading()
    
    if (res.code === 200) {
      isFavorited.value = !isFavorited.value
      uni.showToast({ title: isFavorited.value ? '收藏成功' : '取消收藏成功', icon: 'success' })
    } else {
      throw new Error(res.message || (isFavorited.value ? '取消收藏失败' : '收藏失败'))
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: error.message || '操作失败，请重试', icon: 'none' })
  }
}

const submitComment = async () => {
  if (!isLoggedIn.value) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再发表评论',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  if (!commentContent.value.trim()) {
    uni.showToast({ title: '请输入评论内容', icon: 'none' })
    return
  }

  try {
    uni.showLoading({ title: '发表中...' })
    const res = await addActivityComment(activityId.value, commentContent.value.trim())
    uni.hideLoading()
    
    if (res.code === 200) {
      uni.showToast({ title: '评论发表成功', icon: 'success' })
      commentContent.value = ''
      // 重新加载评论
      commentCurrentPage.value = 1
      loadComments()
    } else {
      throw new Error(res.message || '发表评论失败')
    }
  } catch (error) {
    uni.hideLoading()
    uni.showToast({ title: error.message || '发表评论失败，请重试', icon: 'none' })
  }
}

const handleLikeComment = async (commentId) => {
  if (!isLoggedIn.value) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再点赞',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  const comment = comments.value.find(c => c.id === commentId)
  if (!comment) return

  try {
    const res = comment.isLiked 
      ? await unlikeActivityComment(commentId)
      : await likeActivityComment(commentId)
    
    if (res.code === 200) {
      comment.isLiked = !comment.isLiked
      comment.likeCount = (comment.likeCount || 0) + (comment.isLiked ? 1 : -1)
    } else {
      throw new Error(res.message || (comment.isLiked ? '取消点赞失败' : '点赞失败'))
    }
  } catch (error) {
    console.error('处理点赞失败:', error)
    uni.showToast({ title: error.message || '操作失败，请重试', icon: 'none' })
  }
}

const handleCommentPageChange = (page) => {
  commentCurrentPage.value = page
  loadComments()
}

const shareToWeChat = () => {
  uni.showToast({ title: '请打开微信扫描二维码分享', icon: 'none' })
}

const shareToWeibo = () => {
  const url = `http://service.weibo.com/share/share.php?url=${encodeURIComponent(shareLink.value)}&title=${encodeURIComponent(activity.value.name)}`
  uni.showToast({ title: '分享链接已复制，请粘贴到浏览器打开', icon: 'none' })
}

const shareToQQ = () => {
  const url = `https://connect.qq.com/widget/shareqq/index.html?url=${encodeURIComponent(shareLink.value)}&title=${encodeURIComponent(activity.value.name)}`
  uni.showToast({ title: '分享链接已复制，请粘贴到浏览器打开', icon: 'none' })
}

const copyShareLink = () => {
  uni.setClipboardData({
    data: shareLink.value,
    success: () => {
      uni.showToast({ title: '链接复制成功', icon: 'success' })
    },
    fail: () => {
      uni.showToast({ title: '复制失败，请手动复制', icon: 'none' })
    }
  })
}

const goToProductDetail = (productId) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${productId}` })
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

// 处理用户头像的方法
const getUserAvatar = (avatar) => {
  if (!avatar) return ''
  
  let avatarUrl = avatar
  
  if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
    avatarUrl = avatarUrl.replace('http://localhost:8880', 'http://localhost:8083')
    if (!avatarUrl.startsWith('/')) {
      avatarUrl = '/' + avatarUrl
    }
    // 确保使用完整的 URL，添加域名前缀
    if (!avatarUrl.startsWith('http://') && !avatarUrl.startsWith('https://')) {
      avatarUrl = 'http://localhost:8083' + avatarUrl
    }
  }
  
  return avatarUrl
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
  if (!product) return '/static/images/placeholder.png'
  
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
  
  if (productImage) {
    if (!productImage.startsWith('http://') && !productImage.startsWith('https://')) {
      // 移除可能的重复前缀
      productImage = productImage.replace('http://localhost:8880', '')
      productImage = productImage.replace('http://localhost:8083', '')
      
      // 确保路径以斜杠开头
      if (!productImage.startsWith('/')) {
        productImage = '/' + productImage
      }
      
      // 确保使用完整的 URL，添加域名前缀
      productImage = 'http://localhost:8083' + productImage
    }
  } else {
    productImage = '/static/images/placeholder.png'
  }
  
  return productImage
}

const goBack = () => {
  uni.navigateBack()
}

// 页面加载时获取参数
onLoad((options) => {
  if (options.id) {
    activityId.value = options.id
    loadActivityDetail()
  }
})

onMounted(() => {
  if (!activityId.value) {
    loading.value = false
  }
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

.activity-detail-page {
  min-height: 100vh;
  background: #f9fafb;
  padding: 32rpx 32rpx 60rpx;
}

/* 页面头部样式 */
.page-header {
  display: flex;
  align-items: center;
  margin-bottom: 40rpx;
  animation: fadeInUp 0.8s ease-out forwards;
}

.back-button {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 16rpx 24rpx;
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 24rpx;
  margin-right: 20rpx;
}

.back-icon {
  font-size: 28rpx;
  font-weight: bold;
  color: #374151;
}

.back-button text {
  font-size: 26rpx;
  color: #374151;
}

.page-title {
  font-size: 36rpx;
  font-weight: 800;
  color: #111827;
  margin: 0;
  flex: 1;
  line-height: 1.2;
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
  border-radius: 32rpx;
  padding: 32rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  margin-bottom: 40rpx;
  backdrop-filter: blur(30rpx);
  border: 2rpx solid #e5e7eb;
  position: relative;
}

.activity-poster-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 8rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 32rpx 32rpx 0 0;
}

.poster-container {
  position: relative;
  margin-bottom: 32rpx;
  border-radius: 24rpx;
  overflow: hidden;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.1);
}

.activity-poster {
  width: 100%;
  height: 320rpx;
  object-fit: cover;
  border-radius: 24rpx;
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
  justify-content: flex-end;
  padding: 24rpx;
}

.activity-status-badge {
  padding: 12rpx 24rpx;
  border-radius: 24rpx;
  font-size: 22rpx;
  font-weight: 700;
  color: white;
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

/* 活动信息区域样式 */
.activity-info-section {
  text-align: center;
}

.activity-name {
  font-size: 36rpx;
  font-weight: 800;
  color: #111827;
  margin-bottom: 24rpx;
  line-height: 1.2;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-meta-info {
  margin-bottom: 32rpx;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.meta-row {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8rpx;
  font-size: 24rpx;
  color: #6b7280;
  padding: 12rpx 0;
}

.meta-icon {
  font-size: 28rpx;
  color: #FF7A00;
}

/* 活动操作按钮样式 */
.activity-actions {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  width: 100%;
}

.participate-button,
.share-button,
.favorite-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8rpx;
  width: 100%;
  height: 80rpx;
  border-radius: 24rpx;
  font-size: 26rpx;
  font-weight: 500;
  border: 2rpx solid #e5e7eb;
}

.participate-button {
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.2);
}

.participate-button.is-participated {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  box-shadow: 0 8rpx 24rpx rgba(16, 185, 129, 0.2);
}

.share-button {
  background: white;
  color: #374151;
}

.favorite-button {
  background: white;
  color: #374151;
}

.favorite-button.favorited {
  color: #F59E0B;
}

.button-icon {
  font-size: 28rpx;
}

/* 活动标签页样式 */
.activity-tabs {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 32rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(30rpx);
  border: 2rpx solid #e5e7eb;
  overflow: hidden;
  margin-bottom: 40rpx;
  position: relative;
}

.activity-tabs::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 8rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
}

.tab-buttons {
  display: flex;
  border-bottom: 2rpx solid #e5e7eb;
}

.tab-button {
  flex: 1;
  text-align: center;
  padding: 20rpx 16rpx;
  font-size: 28rpx;
  font-weight: 500;
  color: #6b7280;
  position: relative;
}

.tab-button.active {
  color: #FF7A00;
  font-weight: 700;
}

.tab-button.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 20%;
  right: 20%;
  height: 4rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  border-radius: 2rpx;
}

.tab-content {
  padding: 32rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 24rpx;
  display: block;
}

/* 活动详情内容样式 */
.activity-description {
  margin-bottom: 32rpx;
}

.description-text {
  font-size: 26rpx;
  line-height: 1.6;
  color: #374151;
}

.description-text p {
  margin-bottom: 16rpx;
}

.description-text ul,
.description-text ol {
  padding-left: 32rpx;
  margin: 16rpx 0;
}

.description-text li {
  margin-bottom: 12rpx;
}

.activity-rules {
  margin-bottom: 32rpx;
}

.rules-content {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  font-size: 26rpx;
  line-height: 1.5;
  color: #374151;
}

.rule-icon {
  color: #10B981;
  font-size: 28rpx;
  font-weight: bold;
  margin-top: 4rpx;
  flex-shrink: 0;
}

.no-rules {
  font-size: 26rpx;
  color: #6b7280;
  line-height: 1.6;
}

.activity-notes {
  margin-bottom: 32rpx;
}

.notes-text {
  font-size: 26rpx;
  line-height: 1.6;
  color: #6b7280;
  padding: 24rpx;
  background: rgba(245, 158, 11, 0.1);
  border-radius: 20rpx;
  border-left: 4rpx solid #F59E0B;
  display: block;
}

/* 活动商品样式 */
.products-grid {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.product-card {
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 24rpx;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.product-card:active {
  transform: translateY(-8rpx);
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);
}

.card-body {
  display: flex;
  flex-direction: column;
}

.product-image {
  height: 320rpx;
  overflow: hidden;
  border-radius: 24rpx 24rpx 0 0;
  margin-bottom: 16rpx;
}

.product-image image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.product-card:active .product-image image {
  transform: scale(1.05);
}

.product-info {
  padding: 0 24rpx 24rpx;
  flex: 1;
}

.product-title {
  font-size: 28rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 16rpx;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price {
  display: flex;
  align-items: baseline;
  gap: 12rpx;
  margin-bottom: 8rpx;
}

.activity-price {
  font-size: 32rpx;
  font-weight: 800;
  color: #EF4444;
}

.original-price {
  font-size: 24rpx;
  color: #9ca3af;
  text-decoration: line-through;
}

.product-discount {
  font-size: 24rpx;
  color: #10B981;
  font-weight: 600;
  margin-bottom: 8rpx;
  display: block;
}

.product-stock {
  font-size: 22rpx;
  color: #6b7280;
  display: block;
}

/* 评论区域样式 */
.comment-input-section {
  margin-bottom: 32rpx;
}

.comment-input {
  width: 100%;
  min-height: 160rpx;
  padding: 20rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  font-size: 26rpx;
  line-height: 1.5;
  margin-bottom: 16rpx;
  background: #f9fafb;
}

.comment-actions {
  display: flex;
  justify-content: flex-end;
}

.submit-comment-btn {
  padding: 16rpx 32rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 20rpx;
  font-size: 26rpx;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.2);
}

.comments-list {
  margin-top: 32rpx;
}

.empty-comments {
  text-align: center;
  padding: 60rpx 32rpx;
}

.empty-text {
  color: #9ca3af;
  font-size: 28rpx;
  display: block;
}

.comment-card {
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  transition: all 0.3s;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.comment-card:active {
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.15);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.commenter-info {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.commenter-avatar {
  width: 64rpx;
  height: 64rpx;
  border-radius: 50%;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  font-size: 28rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.commenter-avatar image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.commenter-meta {
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.commenter-name {
  font-size: 26rpx;
  font-weight: 600;
  color: #111827;
  display: block;
}

.comment-time {
  font-size: 22rpx;
  color: #9ca3af;
  display: block;
}

.comment-actions {
  display: flex;
  gap: 8rpx;
}

.like-button {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 8rpx 16rpx;
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  font-size: 22rpx;
  color: #6b7280;
}

.like-button.liked {
  color: #F59E0B;
}

.like-icon {
  font-size: 24rpx;
}

.comment-content {
  font-size: 26rpx;
  line-height: 1.6;
  color: #374151;
  display: block;
}

.comments-pagination {
  margin-top: 32rpx;
  display: flex;
  justify-content: center;
}

.page-controls {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.page-btn {
  padding: 16rpx 32rpx;
  background: white;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  font-size: 24rpx;
  color: #374151;
}

.page-btn:disabled {
  background: #f9fafb;
  color: #d1d5db;
}

.page-number {
  font-size: 24rpx;
  color: #374151;
  font-weight: 500;
}

/* 分享弹窗样式 */
.share-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.share-dialog-content {
  background: white;
  border-radius: 32rpx 32rpx 0 0;
  width: 95%;
  max-height: 85vh;
  padding: 32rpx;
  animation: slideUp 0.3s ease-out;
  overflow-y: auto;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.share-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32rpx;
}

.share-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
}

.close-btn {
  font-size: 32rpx;
  background: none;
  border: none;
  color: #6b7280;
}

.share-options {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24rpx;
  margin-bottom: 32rpx;
}

.share-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
  padding: 24rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  cursor: pointer;
  transition: all 0.3s;
}

.share-option:active {
  border-color: #FF7A00;
  background: rgba(255, 122, 0, 0.05);
  transform: translateY(-4rpx);
}

.share-icon {
  font-size: 48rpx;
}

.share-label {
  font-size: 24rpx;
  color: #374151;
}

.share-link {
  margin-top: 24rpx;
}

.link-input {
  width: 100%;
  padding: 20rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 20rpx;
  font-size: 24rpx;
  color: #374151;
  background: #f9fafb;
}

/* 参与成功弹窗样式 */
.success-dialog {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.success-content {
  background: white;
  border-radius: 32rpx;
  padding: 48rpx;
  text-align: center;
  width: 95%;
  max-width: 95%;
  max-height: 85vh;
  animation: zoomIn 0.3s ease-out;
  box-shadow: 0 20rpx 60rpx rgba(0, 0, 0, 0.2);
  overflow-y: auto;
}

@keyframes zoomIn {
  from {
    transform: scale(0.8);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

.success-icon {
  width: 120rpx;
  height: 120rpx;
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 32rpx;
  font-size: 64rpx;
  color: white;
  font-weight: bold;
  box-shadow: 0 8rpx 24rpx rgba(16, 185, 129, 0.3);
}

.success-title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
  margin-bottom: 16rpx;
  display: block;
}

.success-message {
  font-size: 26rpx;
  color: #6b7280;
  margin-bottom: 32rpx;
  line-height: 1.5;
  display: block;
}

.success-btn {
  padding: 20rpx 48rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 24rpx;
  font-size: 28rpx;
  font-weight: 500;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.2);
}

/* 加载状态样式 */
.loading-state {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 32rpx;
  padding: 32rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(30rpx);
  border: 2rpx solid #e5e7eb;
  margin: 40rpx 0;
}

.skeleton-card {
  background: white;
  border-radius: 24rpx;
  overflow: hidden;
  margin-bottom: 32rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.08);
}

.skeleton-image {
  height: 400rpx;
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

/* 错误状态 */
.error-state {
  text-align: center;
  padding: 120rpx 32rpx;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 32rpx;
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
  margin: 40rpx 0;
}

.error-state text {
  font-size: 28rpx;
  color: #6b7280;
  margin-bottom: 32rpx;
  display: block;
}

.back-btn {
  padding: 20rpx 48rpx;
  background: linear-gradient(135deg, #FF7A00 0%, #FF9533 100%);
  color: white;
  border: none;
  border-radius: 24rpx;
  font-size: 28rpx;
  font-weight: 500;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.2);
}

/* 响应式设计 */
@media (max-width: 768rpx) {
  .activity-detail-page {
    padding: 24rpx 24rpx 40rpx;
  }
  
  .page-title {
    font-size: 28rpx;
  }
  
  .activity-poster-section {
    padding: 24rpx;
  }
  
  .tab-content {
    padding: 24rpx;
  }
  
  .section-title {
    font-size: 28rpx;
  }
  
  .description-text,
  .rule-item,
  .notes-text,
  .comment-content {
    font-size: 24rpx;
  }
  
  .share-options {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>