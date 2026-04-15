<template>
  <view class="publish-page">
    <!-- 发布成功状态 -->
    <view v-if="publishSuccess" class="success-overlay">
      <view class="success-card">
        <view class="success-icon-wrapper">
          <view class="success-icon">
            <text class="success-symbol">✓</text>
          </view>
          <view class="success-ripple"></view>
        </view>
        <text class="success-title">发布成功</text>
        <text class="success-desc">您的闲置物品已成功发布，正在跳转到个人中心...</text>
        <view class="success-progress">
          <view class="progress-bar" :style="{ width: progressWidth + '%' }"></view>
        </view>
      </view>
    </view>

    <!-- 主内容区域 -->
    <view class="publish-container">
      <!-- 页面头部 -->
      <view class="page-header">
        <view class="header-left">
          <view class="page-title">
            <view class="title-icon">
              <text class="icon">🛍️</text>
            </view>
            <text class="title-text">发布闲置物品</text>
          </view>
          <text class="page-subtitle">让闲置物品找到新主人，开启绿色循环生活</text>
        </view>
        <view class="header-right">
          <view class="tips-badge">
            <text class="badge-icon">💡</text>
            <text class="badge-text">AI智能助手已就绪</text>
          </view>
        </view>
      </view>

      <!-- 主体内容 -->
    <view class="publish-content">
      <!-- 图片上传卡片 -->
      <view class="section-card upload-card">
        <view class="card-header">
          <view class="card-title">
            <text class="title-icon">📷</text>
            <text class="title-text">商品图片</text>
          </view>
          <view class="header-actions">
            <text class="image-count">{{ fileList.length }}/5</text>
          </view>
        </view>
        
        <view class="upload-area">
          <!-- 图片预览网格 -->
          <view class="image-grid">
            <view
              v-for="(file, index) in fileList"
              :key="file.uid || index"
              class="image-item"
              :class="{ 'is-main': index === 0 }"
            >
              <image :src="file.url" :alt="'图片' + (index + 1)" mode="aspectFill" />
              <view class="image-mask">
                <text v-if="index === 0" class="main-tag">主图</text>
                <view class="image-actions">
                  <view v-if="index !== 0" class="action-btn sort-btn" @click="moveToFirst(index)" title="设为主图">
                    <text class="btn-icon">⬆️</text>
                  </view>
                  <view class="action-btn delete-btn" @click="handleDeleteImage(index)">
                    <text class="btn-icon">🗑️</text>
                  </view>
                </view>
              </view>
            </view>
            
            <!-- 上传按钮 -->
            <view v-if="fileList.length < 5" class="upload-trigger" @click="chooseImage">
              <view class="upload-content">
                <text class="upload-icon">+</text>
                <text class="upload-text">添加图片</text>
              </view>
            </view>
          </view>
          
          <view class="upload-tips">
            <text class="tip-icon">ℹ️</text>
            <text class="tip-text">支持 JPG、PNG 格式，单张不超过 5MB，第一张将作为主图</text>
          </view>
        </view>

        <!-- AI识别功能 -->
        <view v-if="fileList.length > 0" class="ai-feature">
          <button class="ai-btn" @click="recognizeProductImage" :disabled="isRecognizing">
            <text class="ai-icon" :class="{ 'is-loading': isRecognizing }">🧙</text>
            <text>{{ isRecognizing ? 'AI识别中...' : 'AI智能识别' }}</text>
          </button>
          <text class="ai-desc">上传图片后，AI将自动识别商品信息</text>
        </view>
      </view>

      <!-- 表单区域 -->
      <view class="form-section">
          <!-- 基本信息卡片 -->
          <view class="section-card form-card">
            <view class="card-header">
              <view class="card-title">
                <text class="title-number">01</text>
                <text class="title-text">基本信息</text>
              </view>
            </view>
            
            <view class="form-content">
              <!-- 商品标题 -->
              <view class="form-group">
                <view class="label-row">
                  <text class="label">商品标题</text>
                  <text class="required">*</text>
                </view>
                <input
                  v-model="productForm.title"
                  type="text"
                  placeholder="给您的商品起个吸引人的名字"
                  class="input-field"
                  maxlength="30"
                />
                <text class="char-count">{{ productForm.title.length }}/30</text>
              </view>

              <!-- 商品分类 -->
              <view class="form-group">
                <view class="label-row">
                  <text class="label">商品分类</text>
                  <text class="required">*</text>
                </view>
                <view class="category-selector">
                  <!-- 常用分类预览 -->
                  <view class="category-preview">
                    <view
                      v-for="category in previewCategories"
                      :key="category.id"
                      class="category-item"
                      :class="{ 'is-active': productForm.categoryId === category.id }"
                      @click="selectCategory(category.id)"
                    >
                      <text class="category-emoji">{{ getCategoryEmoji(category.name) }}</text>
                      <text class="category-name">{{ category.name }}</text>
                    </view>
                    <view class="category-item more" :class="{ 'is-active': isMoreCategorySelected }" @click="showCategoryPicker = true">
                      <text class="category-icon">•••</text>
                      <text class="category-name">更多</text>
                    </view>
                  </view>
                </view>

                <!-- 自定义分类 -->
                <view v-if="productForm.categoryId === -1" class="form-group">
                  <input
                    v-model="productForm.customCategoryName"
                    type="text"
                    placeholder="请输入自定义分类名称"
                    class="input-field"
                    maxlength="20"
                  />
                  <text class="char-count">{{ productForm.customCategoryName.length }}/20</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 价格与属性卡片 -->
          <view class="section-card form-card">
            <view class="card-header">
              <view class="card-title">
                <text class="title-number">02</text>
                <text class="title-text">价格与属性</text>
              </view>
            </view>
            
            <view class="form-content">
              <!-- 价格设置 -->
              <view class="price-group">
                <view class="form-group price-item">
                  <view class="label-row">
                    <text class="label">出售价格</text>
                    <text class="required">*</text>
                  </view>
                  <view class="price-input-wrapper">
                    <text class="currency">¥</text>
                    <input
                      v-model="productForm.price"
                      type="digit"
                      placeholder="0.00"
                      class="price-input"
                    />
                  </view>
                </view>

                <view class="form-group price-item">
                  <view class="label-row">
                    <text class="label">原价（选填）</text>
                  </view>
                  <view class="price-input-wrapper original">
                    <text class="currency">¥</text>
                    <input
                      v-model="productForm.originalPrice"
                      type="digit"
                      placeholder="0.00"
                      class="price-input"
                    />
                  </view>
                  <view v-if="discountRate" class="discount-badge">
                    {{ discountRate }}折
                  </view>
                </view>
              </view>

              <!-- 新旧程度 -->
              <view class="form-group">
                <view class="label-row">
                  <text class="label">新旧程度</text>
                  <text class="required">*</text>
                </view>
                <view class="condition-slider">
                  <view
                    v-for="degree in newDegrees"
                    :key="degree.value"
                    class="condition-item"
                    :class="{ 'is-active': productForm.newDegree === degree.value }"
                    @click="productForm.newDegree = degree.value"
                  >
                    <view class="condition-indicator" :style="{ '--degree': degree.percent }">
                      <view class="indicator-fill"></view>
                    </view>
                    <text class="condition-label">{{ degree.label }}</text>
                  </view>
                </view>
              </view>

              <!-- 所在校区 -->
              <view class="form-group">
                <view class="label-row">
                  <text class="label">所在校区</text>
                  <text class="required">*</text>
                </view>
                <view class="campus-selector">
                  <view
                    v-for="campus in campusOptions"
                    :key="campus.value"
                    class="campus-item"
                    :class="{ 'is-active': productForm.campusId === campus.value }"
                    @click="productForm.campusId = campus.value"
                  >
                    <text class="campus-icon">📍</text>
                    <text>{{ campus.label }}</text>
                  </view>
                </view>
              </view>
            </view>
          </view>

          <!-- 商品描述卡片 -->
          <view class="section-card form-card">
            <view class="card-header">
              <view class="card-title">
                <text class="title-number">03</text>
                <text class="title-text">商品描述</text>
              </view>
              <button
                type="button"
                class="ai-optimize-btn"
                @click="aiOptimize"
                :disabled="aiOptimizing"
              >
                <text class="ai-icon" :class="{ 'is-loading': aiOptimizing }">🧙</text>
                <text>AI优化</text>
              </button>
            </view>
            
            <view class="form-content">
              <view class="form-group">
                <textarea
                  v-model="productForm.description"
                  placeholder="详细描述您的商品，包括品牌、规格、使用情况、瑕疵等，让买家更了解您的商品"
                  class="textarea-field"
                  maxlength="150"
                  :auto-height="true"
                />
                <text class="char-count">{{ productForm.description.length }}/150</text>
                <view class="desc-tips">
                  <text class="tip-icon">💡</text>
                  <text class="tip-text">优质描述更容易吸引买家，建议包含商品特点、使用时长、转让原因等信息</text>
                </view>
              </view>
            </view>
          </view>

          <!-- 操作按钮 -->
          <view class="action-bar">
            <view class="action-left">
              <button size="large" class="action-btn" @click="handleGoBack" :disabled="isPublishing">
                <text class="btn-icon">⬅️</text>
                <text>返回</text>
              </button>
              <button size="large" class="action-btn" @click="resetForm" :disabled="isPublishing">
                <text class="btn-icon">🔄</text>
                <text>重置</text>
              </button>
              <button size="large" class="action-btn" @click="handleSaveDraftClick" :disabled="isPublishing">
                <text class="btn-icon">📄</text>
                <text>保存草稿</text>
              </button>
            </view>
            <button
              type="primary"
              size="large"
              class="publish-btn"
              @click="submitForm"
              :loading="isPublishing"
              :disabled="isPublishing"
            >
              <text class="btn-icon" v-if="!isPublishing">🚀</text>
              <text>{{ isPublishing ? '发布中...' : '立即发布' }}</text>
            </button>
          </view>
        </view>
      </view>
    </view>

    <!-- 分类选择器 -->
    <picker-view v-if="showCategoryPicker" class="category-picker" @change="onCategoryPickerChange">
      <picker-view-column>
        <view v-for="category in categories" :key="category.id" class="picker-item">
          <text class="picker-emoji">{{ getCategoryEmoji(category.name) }}</text>
          <text>{{ category.name }}</text>
        </view>
        <view class="picker-item custom-category">
          <text class="picker-emoji">➕</text>
          <text>自定义分类</text>
        </view>
      </picker-view-column>
    </picker-view>
  </view>
  <AiAssistant />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../../stores/user'
import { useProductStore } from '../../stores/product'
import * as productApi from '../../api/product'

const userStore = useUserStore()
const productStore = useProductStore()

// Refs
const progressWidth = ref(0)
const showCategoryPicker = ref(false)

// 状态
const isPublishing = ref(false)
const publishSuccess = ref(false)
const aiOptimizing = ref(false)
const isRecognizing = ref(false)
const categories = ref([])
const fileList = ref([])

// 分类预览（显示前4个常用分类）
const previewCategories = computed(() => {
  return categories.value.slice(0, 4)
})

// 更多分类（下拉框中显示）
const moreCategories = computed(() => {
  return categories.value.slice(4)
})

// 判断是否选择了"更多"中的分类
const isMoreCategorySelected = computed(() => {
  if (productForm.categoryId === -1) return true
  return moreCategories.value.some(c => c.id === productForm.categoryId)
})

// 表单数据
const productForm = ref({
  title: '',
  categoryId: '',
  customCategoryName: '',
  price: null,
  originalPrice: null,
  description: '',
  newDegree: '',
  campusId: null
})

// 校区选项
const campusOptions = ref([
  { label: '西校区', value: 1 },
  { label: '北校区', value: 2 }
])

// 新旧程度选项
const newDegrees = ref([
  { label: '全新', value: '全新', percent: 100 },
  { label: '九成新', value: '九成新', percent: 90 },
  { label: '八成新', value: '八成新', percent: 80 },
  { label: '七成新', value: '七成新', percent: 70 },
  { label: '六成新', value: '六成新', percent: 60 },
  { label: '五成新以下', value: '五成新及以下', percent: 50 }
])

// 计算属性
const selectedCampusLabel = computed(() => {
  const campus = campusOptions.value.find(c => c.value === productForm.value.campusId)
  return campus ? campus.label : ''
})

const discountRate = computed(() => {
  if (productForm.value.price && productForm.value.originalPrice && productForm.value.originalPrice > productForm.value.price) {
    const rate = (productForm.value.price / productForm.value.originalPrice * 10).toFixed(1)
    return rate
  }
  return null
})

const canOptimize = computed(() => {
  return productForm.value.title && productForm.value.categoryId && productForm.value.newDegree
})

// 方法
const getCategoryEmoji = (name) => {
  const emojiMap = {
    '电子数码': '📱',
    '图书教材': '📚',
    '服装鞋包': '👔',
    '生活用品': '🏠',
    '运动户外': '⚽',
    '美妆护肤': '💄',
    '食品饮料': '🍎',
    '文具用品': '✏️',
    '其他': '📦'
  }
  return emojiMap[name] || '📦'
}

// 选择图片
const chooseImage = () => {
  uni.chooseImage({
    count: 5 - fileList.value.length,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      res.tempFilePaths.forEach(filePath => {
        fileList.value.push({
          uid: Date.now() + Math.random(),
          name: `image_${Date.now()}.jpg`,
          url: filePath,
          raw: filePath
        })
      })
      
      // 上传图片到服务器
      uploadImages(res.tempFilePaths)
    }
  })
}

// 删除图片
const handleDeleteImage = (index) => {
  uni.showModal({
    title: '提示',
    content: '确定删除这张图片吗？',
    success: (res) => {
      if (res.confirm) {
        fileList.value.splice(index, 1)
        saveDraft()
      }
    }
  })
}

// 上传图片
const uploadImages = async (tempPaths) => {
  for (let i = 0; i < tempPaths.length; i++) {
    try {
      const uploadRes = await new Promise((resolve, reject) => {
        uni.uploadFile({
          url: 'http://localhost:8083/upload/image',
          filePath: tempPaths[i],
          name: 'file',
          header: {
            'Authorization': `Bearer ${uni.getStorageSync('token')}`
          },
          success: (res) => {
            try {
              // 尝试解析JSON数据
              if (res.data) {
                const data = JSON.parse(res.data)
                resolve(data.data || tempPaths[i])
              } else {
                // 处理空数据情况
                resolve(tempPaths[i])
              }
            } catch (parseError) {
              // 解析失败时使用本地路径
              console.warn('JSON解析失败，使用本地路径:', parseError)
              resolve(tempPaths[i])
            }
          },
          fail: reject
        })
      })
      
      // 更新图片URL
      const file = fileList.value.find(f => f.raw === tempPaths[i])
      if (file) {
        file.url = uploadRes
        file.raw = null
      }
    } catch (error) {
      console.error('图片上传失败:', error)
    }
  }
}

// 将图片移到第一位（设为主图）
const moveToFirst = (index) => {
  if (index === 0) return
  const items = [...fileList.value]
  const item = items.splice(index, 1)[0]
  items.unshift(item)
  fileList.value = items
  saveDraft()
  uni.showToast({ title: '已设为主图', icon: 'success' })
}

// 选择分类
const selectCategory = (categoryId) => {
  productForm.value.categoryId = categoryId
  if (categoryId === -1) {
    productForm.value.customCategoryName = ''
  }
  showCategoryPicker.value = false
}

// 分类选择器变化
const onCategoryPickerChange = (e) => {
  const index = e.detail.value[0]
  if (index < categories.value.length) {
    productForm.value.categoryId = categories.value[index].id
  } else {
    productForm.value.categoryId = -1
    productForm.value.customCategoryName = ''
  }
  showCategoryPicker.value = false
}

// 草稿保存功能
const DRAFT_KEY = 'product_publish_draft'

const saveDraft = () => {
  const draft = {
    title: productForm.value.title,
    categoryId: productForm.value.categoryId,
    customCategoryName: productForm.value.customCategoryName,
    price: productForm.value.price,
    originalPrice: productForm.value.originalPrice,
    description: productForm.value.description,
    newDegree: productForm.value.newDegree,
    campusId: productForm.value.campusId,
    images: fileList.value.map(f => ({
      uid: f.uid,
      name: f.name,
      url: f.url
    })),
    updatedAt: new Date().toISOString()
  }
  uni.setStorageSync(DRAFT_KEY, JSON.stringify(draft))
}

const loadDraft = () => {
  const draftStr = uni.getStorageSync(DRAFT_KEY)
  if (!draftStr) return false
  
  try {
    const draft = JSON.parse(draftStr)
    productForm.value.title = draft.title || ''
    productForm.value.categoryId = draft.categoryId || ''
    productForm.value.customCategoryName = draft.customCategoryName || ''
    productForm.value.price = draft.price || null
    productForm.value.originalPrice = draft.originalPrice || null
    productForm.value.description = draft.description || ''
    productForm.value.newDegree = draft.newDegree || ''
    productForm.value.campusId = draft.campusId || null
    
    if (draft.images && draft.images.length > 0) {
      fileList.value = draft.images.map(img => ({
        uid: img.uid || Date.now() + Math.random(),
        name: img.name || '',
        url: img.url,
        raw: null
      }))
    }
    
    return true
  } catch (e) {
    console.error('加载草稿失败:', e)
    return false
  }
}

const clearDraft = () => {
  uni.removeStorageSync(DRAFT_KEY)
}

const handleGoBack = () => {
  uni.navigateBack()
}

const resetForm = () => {
  productForm.value = {
    title: '',
    categoryId: '',
    customCategoryName: '',
    price: null,
    originalPrice: null,
    description: '',
    newDegree: '',
    campusId: null
  }
  fileList.value = []
  clearDraft()
  uni.showToast({ title: '表单已重置', icon: 'success' })
}

const handleSaveDraftClick = () => {
  saveDraft()
  uni.showToast({ title: '草稿已保存', icon: 'success' })
}

// 表单验证
const validateForm = () => {
  if (fileList.value.length === 0) {
    uni.showToast({ title: '请至少上传一张图片', icon: 'none' })
    return false
  }
  
  if (!productForm.value.title.trim()) {
    uni.showToast({ title: '请输入商品标题', icon: 'none' })
    return false
  }

  if (!productForm.value.categoryId) {
    uni.showToast({ title: '请选择商品分类', icon: 'none' })
    return false
  }

  if (productForm.value.categoryId === -1 && !productForm.value.customCategoryName.trim()) {
    uni.showToast({ title: '请输入自定义分类名称', icon: 'none' })
    return false
  }

  if (!productForm.value.price || parseFloat(productForm.value.price) <= 0) {
    uni.showToast({ title: '请输入有效价格', icon: 'none' })
    return false
  }

  if (!productForm.value.newDegree) {
    uni.showToast({ title: '请选择商品新旧程度', icon: 'none' })
    return false
  }

  if (!productForm.value.campusId) {
    uni.showToast({ title: '请选择所在校区', icon: 'none' })
    return false
  }

  if (!productForm.value.description.trim() || productForm.value.description.length < 10) {
    uni.showToast({ title: '商品描述至少10个字符', icon: 'none' })
    return false
  }

  return true
}

// 提交表单
const submitForm = async () => {
  // 检查登录状态
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再发布',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  // 验证表单
  if (!validateForm()) return

  isPublishing.value = true

  try {
    const formData = new FormData()
    formData.append('name', productForm.value.title)
    formData.append('description', productForm.value.description)
    formData.append('price', productForm.value.price)
    formData.append('newDegree', productForm.value.newDegree)

    if (productForm.value.campusId) {
      formData.append('campusId', productForm.value.campusId)
    }

    if (productForm.value.originalPrice) {
      formData.append('originalPrice', productForm.value.originalPrice)
    }

    // 处理分类
        let finalCategoryId = productForm.value.categoryId
        if (productForm.value.categoryId === -1 && productForm.value.customCategoryName) {
          try {
            const categoryData = {
              name: productForm.value.customCategoryName,
              description: productForm.value.customCategoryName,
              parentId: null,
              status: 1
            }
            // 调用创建分类的API
            const newCategory = await productApi.createCategory(categoryData)
            finalCategoryId = newCategory.id
          } catch (error) {
            console.error('创建自定义分类失败:', error)
            uni.showToast({ title: '创建自定义分类失败，请稍后重试', icon: 'none' })
            isPublishing.value = false
            return
          }
        }

    formData.append('categoryId', finalCategoryId)

    // 添加图片
    if (fileList.value.length > 0) {
      fileList.value.forEach(file => {
        if (file.raw) {
          formData.append('imageFiles', file.raw)
        }
      })
    }

    await productApi.createProduct(formData)

    isPublishing.value = false
    publishSuccess.value = true

    // 清除草稿
    clearDraft()

    // 进度条动画
    let progress = 0
    const timer = setInterval(() => {
      progress += 2
      progressWidth.value = progress
      if (progress >= 100) {
        clearInterval(timer)
        setTimeout(() => {
          uni.navigateTo({ url: '/pages/profile/index' })
        }, 500)
      }
    }, 40)

  } catch (error) {
    console.error('发布商品失败:', error)
    uni.showToast({ title: '发布商品失败，请稍后重试', icon: 'none' })
    isPublishing.value = false
  }
}

// AI优化描述
const aiOptimize = async () => {
  const missingItems = []
  if (!productForm.value.title) missingItems.push('商品标题')
  if (!productForm.value.categoryId) missingItems.push('商品分类')
  if (!productForm.value.newDegree) missingItems.push('新旧程度')
  
  if (missingItems.length > 0) {
    uni.showToast({ title: `请先完成：${missingItems.join('、')}`, icon: 'none' })
    return
  }

  try {
    aiOptimizing.value = true

    const categoryName = productForm.value.categoryId === -1
      ? productForm.value.customCategoryName
      : categories.value.find(c => c.id === productForm.value.categoryId)?.name || '未知'

    // 调用AI优化API
    const response = await productApi.optimizeDescription({
      title: productForm.value.title,
      category: categoryName,
      newDegree: productForm.value.newDegree,
      price: productForm.value.price
    })
    
    if (response && response.description) {
      productForm.value.description = response.description
      uni.showToast({ title: 'AI描述生成成功', icon: 'success' })
    } else {
      uni.showToast({ title: 'AI优化失败，请稍后重试', icon: 'none' })
    }
    aiOptimizing.value = false

  } catch (error) {
    console.error('AI优化失败:', error)
    uni.showToast({ title: 'AI优化失败，请稍后重试', icon: 'none' })
    aiOptimizing.value = false
  }
}

// AI识别商品图片
const recognizeProductImage = async () => {
  if (fileList.value.length === 0) {
    uni.showToast({ title: '请先上传商品图片', icon: 'none' })
    return
  }

  try {
    isRecognizing.value = true

    // 调用AI识别API
    const formData = new FormData()
    // 使用第一张图片进行识别
    const firstImage = fileList.value[0]
    if (firstImage.raw) {
      formData.append('image', firstImage.raw)
    } else if (firstImage.url) {
      // 如果图片已经上传到服务器，使用图片URL
      formData.append('imageUrl', firstImage.url)
    }

    const response = await productApi.recognizeProduct(formData)
    
    if (response) {
      // 填充识别结果
      if (response.title) productForm.value.title = response.title
      if (response.categoryId) productForm.value.categoryId = response.categoryId
      if (response.newDegree) productForm.value.newDegree = response.newDegree
      if (response.price) productForm.value.price = response.price
      if (response.originalPrice) productForm.value.originalPrice = response.originalPrice
      if (response.description) productForm.value.description = response.description
      
      uni.showToast({ title: '商品识别成功，已自动填充商品信息', icon: 'success' })
    } else {
      uni.showToast({ title: '商品识别失败，请稍后重试', icon: 'none' })
    }
    isRecognizing.value = false

  } catch (error) {
    console.error('商品识别失败:', error)
    uni.showToast({ title: '商品识别失败，请稍后重试', icon: 'none' })
    isRecognizing.value = false
  }
}

// 加载分类
const loadCategories = async () => {
  categories.value = await productStore.getCategories()
}

// 初始化
onMounted(async () => {
  if (!userStore.isLoggedIn) {
    uni.showModal({
      title: '提示',
      content: '请先登录后再发布商品',
      confirmText: '去登录',
      success: (res) => {
        if (res.confirm) {
          uni.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
    return
  }

  await loadCategories()
  
  // 加载草稿
  const hasDraft = loadDraft()
  if (hasDraft) {
    uni.showToast({ title: '已恢复上次未完成的发布内容', icon: 'info' })
  }
})
</script>

<style scoped>
/* 动画定义 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes ripple {
  0% {
    transform: scale(1);
    opacity: 0.4;
  }
  100% {
    transform: scale(2.5);
    opacity: 0;
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 页面容器 */
.publish-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e8f4f8 100%);
  padding: 0 0 140rpx 0;
}

/* 成功状态 */
.success-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
}

.success-card {
  text-align: center;
  padding: 48px;
  background: white;
  border-radius: 24px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.1);
  max-width: 420px;
  animation: scaleIn 0.5s cubic-bezier(0.4, 0, 0.2, 1);
}

.success-icon-wrapper {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto 24px;
}

.success-icon {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  position: relative;
  z-index: 1;
}

.success-symbol {
  font-size: 48rpx;
  font-weight: bold;
}

.success-ripple {
  position: absolute;
  top: 0;
  left: 0;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: #10b981;
  animation: ripple 1.5s ease-out infinite;
}

.success-title {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 12px;
  display: block;
}

.success-desc {
  font-size: 15px;
  color: #6b7280;
  margin-bottom: 32px;
  line-height: 1.6;
  display: block;
}

.success-progress {
  height: 4px;
  background: #e5e7eb;
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #10b981 0%, #059669 100%);
  border-radius: 2px;
  transition: width 0.1s linear;
}

/* 发布容器 */
.publish-container {
  max-width: 1400px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 32rpx 24rpx;
  margin-bottom: 24rpx;
  animation: slideUp 0.5s ease-out;
}

.header-left {
  flex: 1;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 16rpx;
  margin-bottom: 12rpx;
}

.title-icon {
  width: 80rpx;
  height: 80rpx;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-radius: 20rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.25);
}

.icon {
  font-size: 40rpx;
}

.title-text {
  font-size: 40rpx;
  font-weight: 700;
  color: #1f2937;
}

.page-subtitle {
  font-size: 28rpx;
  color: #6b7280;
  padding-left: 96rpx;
  display: block;
}

.header-right {
  display: flex;
  align-items: flex-start;
}

.tips-badge {
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 16rpx 24rpx;
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 149, 51, 0.1) 100%);
  border: 1rpx solid rgba(255, 122, 0, 0.2);
  border-radius: 100rpx;
  color: #ff7a00;
  font-size: 24rpx;
  font-weight: 500;
}

.badge-icon {
  font-size: 28rpx;
}

/* 主体内容布局 */
.publish-content {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  padding: 0 24rpx;
}

/* 卡片通用样式 */
.section-card {
  background: white;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 24rpx rgba(0, 0, 0, 0.04);
  border: 1rpx solid #f3f4f6;
  overflow: hidden;
  transition: all 0.3s ease;
}

.section-card:active {
  box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx;
  border-bottom: 1rpx solid #f3f4f6;
  background: linear-gradient(135deg, #fafbfc 0%, #f8f9fa 100%);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 12rpx;
  font-size: 28rpx;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.title-icon {
  color: #ff7a00;
  font-size: 32rpx;
}

.title-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 48rpx;
  height: 48rpx;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-radius: 12rpx;
  font-size: 24rpx;
  font-weight: 700;
}

/* 图片上传区域 */
.upload-card .upload-area {
  padding: 24rpx;
}

.image-count {
  font-size: 28rpx;
  color: #9ca3af;
  font-weight: 500;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16rpx;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 16rpx;
  overflow: hidden;
  background: #f3f4f6;
  transition: all 0.3s ease;
}

.image-item.is-main {
  grid-column: span 2;
  grid-row: span 2;
}

.image-item image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.6) 0%, transparent 50%);
  opacity: 0;
  transition: opacity 0.3s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 16rpx;
}

.image-item:active .image-mask {
  opacity: 1;
}

.image-actions {
  display: flex;
  gap: 12rpx;
  align-self: flex-end;
}

.action-btn {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.sort-btn {
  background: rgba(59, 130, 246, 0.9);
  color: white;
}

.delete-btn {
  background: rgba(239, 68, 68, 0.9);
  color: white;
}

.btn-icon {
  font-size: 24rpx;
}

.main-tag {
  align-self: flex-start;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 20rpx;
  font-weight: 600;
  padding: 6rpx 16rpx;
  border-radius: 100rpx;
  display: block;
}

.upload-trigger {
  aspect-ratio: 1;
  border: 2rpx dashed #d1d5db;
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  background: #fafbfc;
}

.upload-trigger:active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12rpx;
}

.upload-icon {
  font-size: 56rpx;
  color: #9ca3af;
  transition: color 0.3s ease;
}

.upload-trigger:active .upload-icon {
  color: #ff7a00;
}

.upload-text {
  font-size: 24rpx;
  color: #6b7280;
  font-weight: 500;
  display: block;
}

.upload-tips {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-top: 16rpx;
  padding: 16rpx;
  background: #f8fafc;
  border-radius: 12rpx;
  font-size: 24rpx;
  color: #6b7280;
}

.tip-icon {
  color: #9ca3af;
  font-size: 28rpx;
}

.tip-text {
  flex: 1;
}

/* AI功能 */
.ai-feature {
  padding: 24rpx;
  border-top: 1rpx solid #f3f4f6;
}

.ai-btn {
  width: 100%;
  padding: 24rpx;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 16rpx;
  font-size: 28rpx;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  transition: all 0.3s ease;
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.25);
}

.ai-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.ai-btn:disabled {
  opacity: 0.7;
}

.ai-icon.is-loading {
  animation: spin 1s linear infinite;
}

.ai-desc {
  margin: 16rpx 0 0;
  font-size: 24rpx;
  color: #9ca3af;
  text-align: center;
  display: block;
}

/* 表单区域 */
.form-section {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.form-card {
  animation: slideUp 0.5s ease-out;
  animation-fill-mode: both;
}

.form-card:nth-child(1) { animation-delay: 0.1s; }
.form-card:nth-child(2) { animation-delay: 0.2s; }
.form-card:nth-child(3) { animation-delay: 0.3s; }

.form-content {
  padding: 24rpx;
}

.form-group {
  margin-bottom: 32rpx;
}

.form-group:last-child {
  margin-bottom: 0;
}

.label-row {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.label {
  font-size: 28rpx;
  font-weight: 600;
  color: #374151;
}

.required {
  color: #EF4444;
  margin-left: 8rpx;
  font-size: 28rpx;
}

/* 输入框 */
.input-field {
  width: 100%;
  height: 88rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  background: #fafafa;
  box-sizing: border-box;
}

.input-field:focus {
  border-color: #ff7a00;
  background: white;
  outline: none;
}

.textarea-field {
  width: 100%;
  min-height: 200rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  padding: 20rpx 24rpx;
  font-size: 28rpx;
  background: #fafafa;
  box-sizing: border-box;
  resize: none;
}

.textarea-field:focus {
  border-color: #ff7a00;
  background: white;
  outline: none;
}

.char-count {
  display: block;
  text-align: right;
  font-size: 24rpx;
  color: #9ca3af;
  margin-top: 12rpx;
}

/* 分类选择器 */
.category-selector {
  width: 100%;
}

.category-preview {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 24rpx 16rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  transition: all 0.3s ease;
  background: #fafbfc;
}

.category-item:active {
  transform: scale(0.98);
}

.category-item.is-active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
  box-shadow: 0 4rpx 12rpx rgba(255, 122, 0, 0.15);
}

.category-emoji {
  font-size: 48rpx;
}

.category-icon {
  font-size: 40rpx;
  color: #9ca3af;
}

.category-item.is-active .category-icon {
  color: #ff7a00;
}

.category-name {
  font-size: 26rpx;
  font-weight: 500;
  color: #6b7280;
  text-align: center;
  display: block;
}

.category-item.is-active .category-name {
  color: #ff7a00;
  font-weight: 600;
}

/* 更多分类按钮 */
.category-item.more {
  border-style: dashed;
}

.category-item.more.is-active {
  border-style: solid;
}

/* 价格组 */
.price-group {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
  margin-bottom: 32rpx;
}

.price-item {
  margin-bottom: 0;
}

.price-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  padding: 0 24rpx;
  background: #fafafa;
}

.price-input-wrapper .currency {
  position: absolute;
  left: 24rpx;
  font-size: 36rpx;
  font-weight: 600;
  color: #1f2937;
  z-index: 1;
}

.price-input-wrapper.original .currency {
  color: #9ca3af;
}

.price-input {
  flex: 1;
  height: 88rpx;
  font-size: 40rpx;
  font-weight: 600;
  color: #1f2937;
  padding-left: 60rpx;
  background: transparent;
  border: none;
  box-sizing: border-box;
}

.price-input-wrapper.original .price-input {
  font-size: 32rpx;
  color: #9ca3af;
}

.discount-badge {
  display: inline-block;
  background: linear-gradient(135deg, #ef4444 0%, #f97316 100%);
  color: white;
  font-size: 24rpx;
  font-weight: 600;
  padding: 8rpx 20rpx;
  border-radius: 100rpx;
  margin-top: 12rpx;
}

/* 新旧程度滑块 */
.condition-slider {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.condition-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 20rpx 12rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  transition: all 0.3s ease;
  background: #fafbfc;
}

.condition-item:active {
  transform: scale(0.98);
}

.condition-item.is-active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
}

.condition-indicator {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #e5e7eb;
  position: relative;
  overflow: hidden;
}

.indicator-fill {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: var(--degree);
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-radius: 0 0 50% 50%;
  transition: height 0.3s ease;
}

.condition-item.is-active .indicator-fill {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
}

.condition-label {
  font-size: 24rpx;
  font-weight: 500;
  color: #6b7280;
  white-space: nowrap;
  display: block;
}

.condition-item.is-active .condition-label {
  color: #ff7a00;
  font-weight: 600;
}

/* 校区选择 */
.campus-selector {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
}

.campus-item {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  padding: 24rpx 20rpx;
  border: 2rpx solid #e5e7eb;
  border-radius: 16rpx;
  transition: all 0.3s ease;
  background: #fafbfc;
  font-size: 28rpx;
  font-weight: 500;
  color: #6b7280;
}

.campus-item:active {
  transform: scale(0.98);
}

.campus-item.is-active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
}

.campus-icon {
  font-size: 32rpx;
}

/* AI优化按钮 */
.ai-optimize-btn {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 149, 51, 0.1) 100%);
  border: 1rpx solid rgba(255, 122, 0, 0.3);
  border-radius: 100rpx;
  color: #ff7a00;
  font-size: 24rpx;
  font-weight: 500;
  transition: all 0.3s ease;
}

.ai-optimize-btn:active:not(:disabled) {
  transform: scale(0.98);
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.2) 0%, rgba(255, 149, 51, 0.2) 100%);
}

.ai-optimize-btn:disabled {
  opacity: 0.5;
}

.ai-optimize-btn .is-loading {
  animation: spin 1s linear infinite;
}

/* 描述提示 */
.desc-tips {
  display: flex;
  align-items: flex-start;
  gap: 12rpx;
  padding: 16rpx 20rpx;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.05) 0%, rgba(99, 102, 241, 0.05) 100%);
  border-radius: 12rpx;
  font-size: 24rpx;
  color: #6b7280;
  line-height: 1.5;
  margin-top: 12rpx;
}

.desc-tips .tip-icon {
  color: #3b82f6;
  font-size: 28rpx;
  flex-shrink: 0;
  margin-top: 2rpx;
}

/* 操作按钮栏 */
.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  padding: 24rpx;
  background: white;
  border-top: 1rpx solid #f3f4f6;
  box-shadow: 0 -4rpx 24rpx rgba(0, 0, 0, 0.04);
  z-index: 100;
  animation: slideUp 0.5s ease-out 0.4s;
  animation-fill-mode: both;
}

.action-left {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.action-btn {
  padding: 24rpx 24rpx;
  border-radius: 16rpx;
  font-weight: 600;
  font-size: 28rpx;
  background: #f3f4f6;
  border: 2rpx solid #e5e7eb;
  color: #6b7280;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  transition: all 0.3s ease;
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
}

.action-btn:active {
  transform: scale(0.98);
  background: #e5e7eb;
  box-shadow: 0 1rpx 4rpx rgba(0, 0, 0, 0.1);
}

.publish-btn {
  width: 100%;
  padding: 32rpx 48rpx;
  border-radius: 16rpx;
  font-size: 32rpx;
  font-weight: 700;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  color: white;
  box-shadow: 0 8rpx 24rpx rgba(255, 122, 0, 0.3);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16rpx;
}

.publish-btn:active {
  transform: scale(0.98);
  box-shadow: 0 4rpx 16rpx rgba(255, 122, 0, 0.2);
}

.btn-icon {
  font-size: 32rpx;
}

/* 分类选择器 */
.category-picker {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 500rpx;
  background: white;
  border-top-left-radius: 20rpx;
  border-top-right-radius: 20rpx;
  z-index: 1000;
}

.picker-item {
  height: 80rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  color: #374151;
}

.picker-emoji {
  font-size: 32rpx;
}

.custom-category {
  border-top: 1rpx solid #e5e7eb;
  color: #ff7a00;
  font-weight: 500;
}
</style>