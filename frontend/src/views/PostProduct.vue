<template>
  <div class="publish-page">
    <!-- 发布成功状态 -->
    <transition name="fade-scale">
      <div v-if="publishSuccess" class="success-overlay">
        <div class="success-card">
          <div class="success-icon-wrapper">
            <div class="success-icon">
              <el-icon :size="48"><CircleCheck /></el-icon>
            </div>
            <div class="success-ripple"></div>
          </div>
          <h2 class="success-title">发布成功</h2>
          <p class="success-desc">您的闲置物品已成功发布，正在跳转到个人中心...</p>
          <div class="success-progress">
            <div class="progress-bar" :style="{ width: progressWidth + '%' }"></div>
          </div>
        </div>
      </div>
    </transition>

    <!-- 主内容区域 -->
    <div class="publish-container">
      <!-- 页面头部 -->
      <header class="page-header">
        <div class="header-left">
          <h1 class="page-title">
            <span class="title-icon">
              <el-icon :size="28"><ShoppingBag /></el-icon>
            </span>
            发布闲置物品
          </h1>
          <p class="page-subtitle">让闲置物品找到新主人，开启绿色循环生活</p>
        </div>
        <div class="header-right">
          <div class="tips-badge">
            <el-icon><InfoFilled /></el-icon>
            <span>AI智能助手已就绪</span>
          </div>
        </div>
      </header>

      <!-- 主体内容 -->
      <div class="publish-content">
        <!-- 左侧：图片上传区域 -->
        <aside class="upload-section">
          <div class="section-card upload-card">
            <div class="card-header">
              <h3 class="card-title">
                <el-icon><Picture /></el-icon>
                商品图片
              </h3>
              <div class="header-actions">
                <span class="image-count">{{ fileList.length }}/5</span>
                <span class="drag-tip" v-if="fileList.length > 1">
                  <el-icon><Rank /></el-icon>
                  拖拽排序
                </span>
              </div>
            </div>
            
            <div class="upload-area">
              <!-- 图片预览网格 -->
              <div class="image-grid">
                <transition-group name="image-list">
                  <div
                    v-for="(file, index) in fileList"
                    :key="file.uid || index"
                    class="image-item"
                    :class="{ 'is-main': index === 0, 'dragging': draggedIndex === index }"
                    draggable="true"
                    @dragstart="handleDragStart(index)"
                    @dragover="handleDragOver($event, index)"
                    @dragend="handleDragEnd"
                  >
                    <img :src="file.url" :alt="'图片' + (index + 1)" />
                    <div class="image-mask">
                      <span v-if="index === 0" class="main-tag">主图</span>
                      <div class="image-actions">
                        <button v-if="index !== 0" class="sort-btn" @click="moveToFirst(index)" title="设为主图">
                          <el-icon><Top /></el-icon>
                        </button>
                        <button class="delete-btn" @click="handleDeleteImage(index)">
                          <el-icon><Delete /></el-icon>
                        </button>
                      </div>
                    </div>
                  </div>
                </transition-group>
                
                <!-- 上传按钮 -->
                <div v-if="fileList.length < 5" class="upload-trigger" @click="triggerUpload">
                  <input
                    ref="fileInput"
                    type="file"
                    accept="image/*"
                    multiple
                    style="display: none"
                    @change="handleFileSelect"
                  />
                  <div class="upload-content">
                    <el-icon class="upload-icon"><Plus /></el-icon>
                    <span class="upload-text">添加图片</span>
                  </div>
                </div>
              </div>
              
              <div class="upload-tips">
                <el-icon><InfoFilled /></el-icon>
                <span>支持 JPG、PNG 格式，单张不超过 5MB</span>
              </div>
            </div>

            <!-- AI识别功能 -->
            <div v-if="fileList.length > 0" class="ai-feature">
              <button class="ai-btn" @click="recognizeProductImage" :disabled="isRecognizing">
                <el-icon class="ai-icon" :class="{ 'is-loading': isRecognizing }">
                  <MagicStick />
                </el-icon>
                <span>{{ isRecognizing ? 'AI识别中...' : 'AI智能识别' }}</span>
              </button>
              <p class="ai-desc">上传图片后，AI将自动识别商品信息</p>
            </div>
          </div>

          <!-- 实时预览卡片 -->
          <div class="section-card preview-card">
            <div class="card-header">
              <h3 class="card-title">
                <el-icon><View /></el-icon>
                实时预览
              </h3>
            </div>
            <div class="preview-content">
              <div class="preview-product">
                <div class="preview-image">
                  <img v-if="fileList.length > 0" :src="fileList[0].url" alt="预览图" />
                  <div v-else class="preview-placeholder">
                    <el-icon :size="40"><Picture /></el-icon>
                    <span>暂无图片</span>
                  </div>
                </div>
                <div class="preview-info">
                  <h4 class="preview-title">{{ productForm.title || '商品标题' }}</h4>
                  <div class="preview-meta">
                    <span class="preview-price">
                      <span class="price-symbol">¥</span>
                      {{ productForm.price || '0.00' }}
                    </span>
                    <span v-if="productForm.originalPrice" class="preview-original">
                      ¥{{ productForm.originalPrice }}
                    </span>
                  </div>
                  <div class="preview-tags">
                    <span v-if="productForm.newDegree" class="tag condition">{{ productForm.newDegree }}</span>
                    <span v-if="selectedCampusLabel" class="tag campus">{{ selectedCampusLabel }}</span>
                  </div>
                  <p class="preview-desc">{{ productForm.description || '商品描述将在这里显示...' }}</p>
                </div>
              </div>
            </div>
          </div>
        </aside>

        <!-- 右侧：表单区域 -->
        <main class="form-section">
          <el-form
            ref="productFormRef"
            :model="productForm"
            :rules="rules"
            label-position="top"
            class="publish-form"
          >
            <!-- 基本信息卡片 -->
            <div class="section-card form-card">
              <div class="card-header">
                <h3 class="card-title">
                  <span class="title-number">01</span>
                  基本信息
                </h3>
              </div>
              
              <div class="form-content">
                <!-- 商品标题 -->
                <el-form-item label="商品标题" prop="title">
                  <el-input
                    v-model="productForm.title"
                    placeholder="给您的商品起个吸引人的名字"
                    maxlength="30"
                    show-word-limit
                    size="large"
                  >
                    <template #prefix>
                      <el-icon><EditPen /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>

                <!-- 商品分类 -->
                <el-form-item label="商品分类" prop="categoryId">
                  <div class="category-selector">
                    <!-- 常用分类预览 -->
                    <div class="category-preview">
                      <div
                        v-for="category in previewCategories"
                        :key="category.id"
                        class="category-item"
                        :class="{ 'is-active': productForm.categoryId === category.id }"
                        @click="selectCategory(category.id)"
                      >
                        <span class="category-emoji">{{ getCategoryEmoji(category.name) }}</span>
                        <span class="category-name">{{ category.name }}</span>
                      </div>
                      <el-dropdown trigger="click" @command="selectCategory" placement="bottom-start">
                        <div class="category-item more" :class="{ 'is-active': isMoreCategorySelected }">
                          <el-icon class="category-icon"><MoreFilled /></el-icon>
                          <span class="category-name">更多</span>
                        </div>
                        <template #dropdown>
                          <el-dropdown-menu class="category-dropdown">
                            <el-dropdown-item
                              v-for="category in moreCategories"
                              :key="category.id"
                              :command="category.id"
                              :class="{ 'is-selected': productForm.categoryId === category.id }"
                            >
                              <span class="dropdown-emoji">{{ getCategoryEmoji(category.name) }}</span>
                              <span>{{ category.name }}</span>
                            </el-dropdown-item>
                            <el-dropdown-item :command="-1" :class="{ 'is-selected': productForm.categoryId === -1 }">
                              <el-icon><Plus /></el-icon>
                              <span>自定义分类</span>
                            </el-dropdown-item>
                          </el-dropdown-menu>
                        </template>
                      </el-dropdown>
                    </div>
                  </div>
                </el-form-item>

                <!-- 自定义分类 -->
                <el-form-item v-if="productForm.categoryId === -1" prop="customCategoryName">
                  <el-input
                    v-model="productForm.customCategoryName"
                    placeholder="请输入自定义分类名称"
                    maxlength="20"
                    show-word-limit
                    size="large"
                  >
                    <template #prefix>
                      <el-icon><FolderAdd /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </div>
            </div>

            <!-- 价格与属性卡片 -->
            <div class="section-card form-card">
              <div class="card-header">
                <h3 class="card-title">
                  <span class="title-number">02</span>
                  价格与属性
                </h3>
              </div>
              
              <div class="form-content">
                <!-- 价格设置 -->
                <div class="price-group">
                  <el-form-item label="出售价格" prop="price" class="price-item">
                    <div class="price-input-wrapper">
                      <span class="currency">¥</span>
                      <el-input-number
                        v-model="productForm.price"
                        :min="0.01"
                        :step="1"
                        :precision="2"
                        :controls="false"
                        placeholder="0.00"
                        size="large"
                        class="price-input"
                      />
                    </div>
                  </el-form-item>

                  <el-form-item label="原价（选填）" class="price-item">
                    <div class="price-input-wrapper original">
                      <span class="currency">¥</span>
                      <el-input-number
                        v-model="productForm.originalPrice"
                        :min="0.01"
                        :step="1"
                        :precision="2"
                        :controls="false"
                        placeholder="0.00"
                        size="large"
                        class="price-input"
                      />
                    </div>
                    <div v-if="discountRate" class="discount-badge">
                      {{ discountRate }}折
                    </div>
                  </el-form-item>
                </div>

                <!-- 新旧程度 -->
                <el-form-item label="新旧程度" prop="newDegree">
                  <div class="condition-slider">
                    <div
                      v-for="degree in newDegrees"
                      :key="degree.value"
                      class="condition-item"
                      :class="{ 'is-active': productForm.newDegree === degree.value }"
                      @click="productForm.newDegree = degree.value"
                    >
                      <div class="condition-indicator" :style="{ '--degree': degree.percent }">
                        <div class="indicator-fill"></div>
                      </div>
                      <span class="condition-label">{{ degree.label }}</span>
                    </div>
                  </div>
                </el-form-item>

                <!-- 所在校区 -->
                <el-form-item label="所在校区" prop="campusId">
                  <div class="campus-selector">
                    <div
                      v-for="campus in campusOptions"
                      :key="campus.value"
                      class="campus-item"
                      :class="{ 'is-active': productForm.campusId === campus.value }"
                      @click="productForm.campusId = campus.value"
                    >
                      <el-icon><Location /></el-icon>
                      <span>{{ campus.label }}</span>
                    </div>
                  </div>
                </el-form-item>
              </div>
            </div>

            <!-- 商品描述卡片 -->
            <div class="section-card form-card">
              <div class="card-header">
                <h3 class="card-title">
                  <span class="title-number">03</span>
                  商品描述
                </h3>
                <button
                  type="button"
                  class="ai-optimize-btn"
                  @click="aiOptimize"
                  :disabled="aiOptimizing"
                >
                  <el-icon :class="{ 'is-loading': aiOptimizing }"><MagicStick /></el-icon>
                  <span>AI优化</span>
                </button>
              </div>
              
              <div class="form-content">
                <el-form-item prop="description">
                  <el-input
                    v-model="productForm.description"
                    type="textarea"
                    :rows="6"
                    placeholder="详细描述您的商品，包括品牌、规格、使用情况、瑕疵等，让买家更了解您的商品"
                    maxlength="150"
                    show-word-limit
                    resize="none"
                  />
                </el-form-item>
                <div class="desc-tips">
                  <el-icon><InfoFilled /></el-icon>
                  <span>优质描述更容易吸引买家，建议包含商品特点、使用时长、转让原因等信息</span>
                </div>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="action-bar">
              <div class="action-left">
                <el-button size="large" @click="handleGoBack" :disabled="isPublishing">
                  <el-icon><ArrowLeft /></el-icon>
                  返回
                </el-button>
                <el-button size="large" @click="resetForm" :disabled="isPublishing">
                  <el-icon><RefreshRight /></el-icon>
                  重置
                </el-button>
                <el-button size="large" @click="handleSaveDraftClick" :disabled="isPublishing">
                  <el-icon><Document /></el-icon>
                  保存草稿
                </el-button>
              </div>
              <el-button
                type="primary"
                size="large"
                class="publish-btn"
                @click="submitForm"
                :loading="isPublishing"
                :disabled="isPublishing"
              >
                <el-icon v-if="!isPublishing"><Promotion /></el-icon>
                <span>{{ isPublishing ? '发布中...' : '立即发布' }}</span>
              </el-button>
            </div>
          </el-form>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'
import {
  ShoppingBag,
  Picture,
  Plus,
  Delete,
  MagicStick,
  InfoFilled,
  EditPen,
  FolderAdd,
  Location,
  ArrowLeft,
  RefreshRight,
  Promotion,
  View,
  CircleCheck,
  MoreFilled,
  Rank,
  Top,
  Document
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()

// Refs
const productFormRef = ref(null)
const fileInput = ref(null)
const progressWidth = ref(0)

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
const productForm = reactive({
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

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { min: 2, max: 30, message: '标题长度在 2 到 30 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  customCategoryName: [
    { required: true, message: '请输入自定义分类名称', trigger: 'blur' },
    { min: 2, max: 20, message: '分类名称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格不能小于0.01', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' },
    { min: 10, max: 150, message: '描述长度在 10 到 150 个字符', trigger: 'blur' }
  ],
  newDegree: [
    { required: true, message: '请选择商品新旧程度', trigger: 'change' }
  ],
  campusId: [
    { required: true, message: '请选择所在校区', trigger: 'change' }
  ]
}

// 计算属性
const selectedCampusLabel = computed(() => {
  const campus = campusOptions.value.find(c => c.value === productForm.campusId)
  return campus ? campus.label : ''
})

const discountRate = computed(() => {
  if (productForm.price && productForm.originalPrice && productForm.originalPrice > productForm.price) {
    const rate = (productForm.price / productForm.originalPrice * 10).toFixed(1)
    return rate
  }
  return null
})

const canOptimize = computed(() => {
  return productForm.title && productForm.categoryId && productForm.newDegree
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

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFileSelect = (event) => {
  const files = event.target.files
  if (!files || files.length === 0) return

  const remainingSlots = 5 - fileList.value.length
  const filesToAdd = Array.from(files).slice(0, remainingSlots)

  filesToAdd.forEach(file => {
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.warning(`${file.name} 超过5MB，已跳过`)
      return
    }

    const reader = new FileReader()
    reader.onload = (e) => {
      fileList.value.push({
        uid: Date.now() + Math.random(),
        name: file.name,
        url: e.target.result,
        raw: file
      })
    }
    reader.readAsDataURL(file)
  })

  // 清空input，允许重复选择同一文件
  event.target.value = ''
}

const handleDeleteImage = (index) => {
  fileList.value.splice(index, 1)
  saveDraft()
}

// 图片拖拽排序相关
const draggedIndex = ref(null)

const handleDragStart = (index) => {
  draggedIndex.value = index
}

const handleDragOver = (e, index) => {
  e.preventDefault()
  if (draggedIndex.value === null || draggedIndex.value === index) return
  
  const items = [...fileList.value]
  const draggedItem = items[draggedIndex.value]
  items.splice(draggedIndex.value, 1)
  items.splice(index, 0, draggedItem)
  fileList.value = items
  draggedIndex.value = index
}

const handleDragEnd = () => {
  draggedIndex.value = null
  saveDraft()
}

// 草稿保存功能
const DRAFT_KEY = 'product_publish_draft'

const saveDraft = () => {
  const draft = {
    title: productForm.title,
    categoryId: productForm.categoryId,
    customCategoryName: productForm.customCategoryName,
    price: productForm.price,
    originalPrice: productForm.originalPrice,
    description: productForm.description,
    newDegree: productForm.newDegree,
    campusId: productForm.campusId,
    images: fileList.value.map(f => ({
      uid: f.uid,
      name: f.name,
      url: f.url
    })),
    updatedAt: new Date().toISOString()
  }
  localStorage.setItem(DRAFT_KEY, JSON.stringify(draft))
}

const loadDraft = () => {
  const draftStr = localStorage.getItem(DRAFT_KEY)
  if (!draftStr) return false
  
  try {
    const draft = JSON.parse(draftStr)
    productForm.title = draft.title || ''
    productForm.categoryId = draft.categoryId || ''
    productForm.customCategoryName = draft.customCategoryName || ''
    productForm.price = draft.price || null
    productForm.originalPrice = draft.originalPrice || null
    productForm.description = draft.description || ''
    productForm.newDegree = draft.newDegree || ''
    productForm.campusId = draft.campusId || null
    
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
  localStorage.removeItem(DRAFT_KEY)
}

// 将图片移到第一位（设为主图）
const moveToFirst = (index) => {
  if (index === 0) return
  const items = [...fileList.value]
  const item = items.splice(index, 1)[0]
  items.unshift(item)
  fileList.value = items
  saveDraft()
  ElMessage.success('已设为主图')
}

const selectCategory = (categoryId) => {
  productForm.categoryId = categoryId
  if (categoryId === -1) {
    productForm.customCategoryName = ''
  }
}

const loadCategories = async () => {
  categories.value = await productStore.getCategories()
}

const handleGoBack = () => {
  router.back()
}

const resetForm = () => {
  if (productFormRef.value) {
    productFormRef.value.resetFields()
  }
  fileList.value = []
  clearDraft()
  ElMessage.success('表单已重置')
}

const handleSaveDraftClick = () => {
  saveDraft()
  ElMessage.success('草稿已保存')
}

const submitForm = async () => {
  if (!productFormRef.value) return

  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const valid = await productFormRef.value.validate()
    if (!valid) return

    isPublishing.value = true

    const formData = new FormData()
    formData.append('name', productForm.title)
    formData.append('description', productForm.description)
    formData.append('price', productForm.price)
    formData.append('newDegree', productForm.newDegree)

    if (productForm.campusId) {
      formData.append('campusId', productForm.campusId)
    }

    if (productForm.originalPrice) {
      formData.append('originalPrice', productForm.originalPrice)
    }

    // 处理分类
    let finalCategoryId = productForm.categoryId
    if (productForm.categoryId === -1 && productForm.customCategoryName) {
      try {
        const categoryData = {
          name: productForm.customCategoryName,
          description: productForm.customCategoryName,
          parentId: null,
          status: 1
        }
        const newCategory = await axios.post('/categories', categoryData)
        finalCategoryId = newCategory.id
      } catch (error) {
        console.error('创建自定义分类失败:', error)
        ElMessage.error('创建自定义分类失败，请稍后重试')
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

    await productStore.createProduct(formData)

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
          router.push('/profile')
        }, 500)
      }
    }, 40)

    ElMessage.success('商品发布成功')
  } catch (error) {
    console.error('发布商品失败:', error)
    ElMessage.error('发布商品失败，请稍后重试')
    isPublishing.value = false
  }
}

const aiOptimize = async () => {
  const missingItems = []
  if (!productForm.title) missingItems.push('商品标题')
  if (!productForm.categoryId) missingItems.push('商品分类')
  if (!productForm.newDegree) missingItems.push('新旧程度')
  
  if (missingItems.length > 0) {
    ElMessage.warning(`请先完成：${missingItems.join('、')}`)
    return
  }

  try {
    aiOptimizing.value = true

    const categoryName = productForm.categoryId === -1
      ? productForm.customCategoryName
      : categories.value.find(c => c.id === productForm.categoryId)?.name || '未知'

    const response = await axios.post('/ai/optimize-description', {
      category: categoryName,
      condition: productForm.newDegree,
      basicDesc: productForm.title
    })

    let optimizedDesc = response
    if (typeof optimizedDesc === 'object' && optimizedDesc !== null) {
      optimizedDesc = optimizedDesc.optimizedDesc || ''
    }

    if (optimizedDesc && optimizedDesc.length > 150) {
      optimizedDesc = optimizedDesc.substring(0, 147) + '...'
    }

    productForm.description = optimizedDesc
    ElMessage.success('AI描述生成成功')
  } catch (error) {
    console.error('AI优化失败:', error)
    if (error.response?.status === 503) {
      ElMessage.error('AI功能未启用或模型未就绪')
    } else {
      ElMessage.error('AI优化失败: ' + (error.response?.data || error.message))
    }
  } finally {
    aiOptimizing.value = false
  }
}

const recognizeProductImage = async () => {
  const files = Array.isArray(fileList.value) ? fileList.value : []

  if (files.length === 0) {
    ElMessage.warning('请先上传商品图片')
    return
  }

  try {
    isRecognizing.value = true

    const formData = new FormData()
    let validFile = null
    for (const file of files) {
      if (file && file.raw) {
        validFile = file
        break
      }
    }

    if (!validFile) {
      ElMessage.error('无法获取图片文件，请重新上传')
      isRecognizing.value = false
      return
    }

    formData.append('imageFile', validFile.raw)

    const recognitionResult = await axios.post('/products/recognize-image', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })

    if (recognitionResult && recognitionResult.name) {
      productForm.title = recognitionResult.name
    }

    const categoryList = Array.isArray(categories.value) ? categories.value : []
    let matchedCategory = null

    if (recognitionResult && recognitionResult.category && recognitionResult.category.trim()) {
      const recognitionCategory = recognitionResult.category.toLowerCase()

      for (const cat of categoryList) {
        if (cat && cat.name && cat.name.toLowerCase() === recognitionCategory) {
          matchedCategory = cat
          break
        }
      }

      if (!matchedCategory) {
        for (const cat of categoryList) {
          if (cat && cat.name) {
            const catName = cat.name.toLowerCase()
            if (catName.includes(recognitionCategory) || recognitionCategory.includes(catName)) {
              matchedCategory = cat
              break
            }
          }
        }
      }
    }

    if (matchedCategory) {
      productForm.categoryId = matchedCategory.id
    } else if (recognitionResult) {
      productForm.categoryId = -1
      productForm.customCategoryName = recognitionResult.category || '未知分类'
    }

    ElMessage.success('商品识别成功，已自动填充商品信息')
  } catch (error) {
    console.error('商品识别失败:', error)
    ElMessage.error('商品识别失败: ' + (error.response?.data?.message || error.message || '请稍后重试'))
  } finally {
    isRecognizing.value = false
  }
}

// 生命周期
onMounted(async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  await loadCategories()
  
  // 加载草稿
  const hasDraft = loadDraft()
  if (hasDraft) {
    ElMessage.info('已恢复上次未完成的发布内容')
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
  min-height: calc(100vh - 100px);
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 50%, #e8f4f8 100%);
  padding: 32px 24px;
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
}

.success-desc {
  font-size: 15px;
  color: #6b7280;
  margin-bottom: 32px;
  line-height: 1.6;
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
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
  animation: slideUp 0.5s ease-out;
}

.page-title {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 32px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.title-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.25);
}

.page-subtitle {
  font-size: 16px;
  color: #6b7280;
  margin: 0;
  padding-left: 60px;
}

.tips-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 149, 51, 0.1) 100%);
  border: 1px solid rgba(255, 122, 0, 0.2);
  border-radius: 100px;
  color: #ff7a00;
  font-size: 14px;
  font-weight: 500;
}

/* 主体内容布局 */
.publish-content {
  display: grid;
  grid-template-columns: 400px 1fr;
  gap: 24px;
  align-items: start;
}

/* 卡片通用样式 */
.section-card {
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
  border: 1px solid #f3f4f6;
  overflow: hidden;
  transition: all 0.3s ease;
}

.section-card:hover {
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f3f4f6;
  background: linear-gradient(135deg, #fafbfc 0%, #f8f9fa 100%);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.card-title .el-icon {
  color: #ff7a00;
  font-size: 20px;
}

.title-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
}

/* 图片上传区域 */
.upload-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.upload-card .upload-area {
  padding: 20px;
}

.image-count {
  font-size: 14px;
  color: #9ca3af;
  font-weight: 500;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.drag-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #9ca3af;
}

.drag-tip .el-icon {
  font-size: 14px;
}

.image-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.image-item {
  position: relative;
  aspect-ratio: 1;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  background: #f3f4f6;
  transition: all 0.3s ease;
}

.image-item:hover {
  transform: scale(1.02);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.image-item.is-main {
  grid-column: span 2;
  aspect-ratio: 16/9;
}

.image-item img {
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
  padding: 12px;
}

.image-item:hover .image-mask {
  opacity: 1;
}

.image-item.dragging {
  opacity: 0.5;
  transform: scale(0.95);
}

.image-actions {
  display: flex;
  gap: 8px;
  align-self: flex-end;
}

.sort-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(59, 130, 246, 0.9);
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.sort-btn:hover {
  background: #3b82f6;
  transform: scale(1.1);
}

.main-tag {
  align-self: flex-start;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 100px;
}

.delete-btn {
  align-self: flex-end;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(239, 68, 68, 0.9);
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: #ef4444;
  transform: scale(1.1);
}

.upload-trigger {
  aspect-ratio: 1;
  border: 2px dashed #d1d5db;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafbfc;
}

.upload-trigger:hover {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
}

.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.upload-icon {
  font-size: 32px;
  color: #9ca3af;
  transition: color 0.3s ease;
}

.upload-trigger:hover .upload-icon {
  color: #ff7a00;
}

.upload-text {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.upload-tips {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  padding: 12px;
  background: #f8fafc;
  border-radius: 10px;
  font-size: 13px;
  color: #6b7280;
}

.upload-tips .el-icon {
  color: #9ca3af;
  font-size: 16px;
}

/* AI功能 */
.ai-feature {
  padding: 20px;
  border-top: 1px solid #f3f4f6;
}

.ai-btn {
  width: 100%;
  padding: 14px 24px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(255, 122, 0, 0.25);
}

.ai-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.35);
}

.ai-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.ai-icon.is-loading {
  animation: spin 1s linear infinite;
}

.ai-desc {
  margin: 12px 0 0;
  font-size: 13px;
  color: #9ca3af;
  text-align: center;
}

/* 预览卡片 */
.preview-card .preview-content {
  padding: 20px;
}

.preview-product {
  background: #f8fafc;
  border-radius: 16px;
  overflow: hidden;
}

.preview-image {
  aspect-ratio: 16/9;
  background: #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
}

.preview-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
}

.preview-info {
  padding: 16px;
}

.preview-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.preview-meta {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 12px;
}

.preview-price {
  font-size: 24px;
  font-weight: 700;
  color: #ff7a00;
}

.price-symbol {
  font-size: 16px;
  margin-right: 2px;
}

.preview-original {
  font-size: 14px;
  color: #9ca3af;
  text-decoration: line-through;
}

.preview-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.preview-tags .tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.tag.condition {
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
}

.tag.campus {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
}

.preview-desc {
  font-size: 13px;
  color: #6b7280;
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* 表单区域 */
.form-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-card {
  animation: slideUp 0.5s ease-out;
  animation-fill-mode: both;
}

.form-card:nth-child(1) { animation-delay: 0.1s; }
.form-card:nth-child(2) { animation-delay: 0.2s; }
.form-card:nth-child(3) { animation-delay: 0.3s; }

.form-content {
  padding: 24px;
}

/* 分类选择器 */
.category-selector {
  width: 100%;
}

.category-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 12px;
  border: 2px solid #e5e7eb;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafbfc;
  min-width: 90px;
  flex: 0 0 auto;
}

.category-item:hover {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
  transform: translateY(-2px);
}

.category-item.is-active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.15);
}

.category-emoji {
  font-size: 28px;
}

.category-icon {
  font-size: 24px;
  color: #9ca3af;
}

.category-item.is-active .category-icon {
  color: #ff7a00;
}

.category-name {
  font-size: 13px;
  font-weight: 500;
  color: #6b7280;
  text-align: center;
}

.category-item.is-active .category-name {
  color: #ff7a00;
  font-weight: 600;
}

/* 更多分类按钮 */
.category-item.more {
  border-style: dashed;
}

.category-item.more:hover {
  border-style: solid;
}

/* 下拉菜单样式 */
.category-dropdown {
  max-height: 300px;
  overflow-y: auto;
}

.category-dropdown .el-dropdown-menu__item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 20px;
  font-size: 14px;
}

.category-dropdown .el-dropdown-menu__item.is-selected {
  color: #ff7a00;
  font-weight: 600;
  background: rgba(255, 122, 0, 0.1);
}

.dropdown-emoji {
  font-size: 18px;
}

/* 价格组 */
.price-group {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.price-item {
  margin-bottom: 0;
}

.price-input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.price-input-wrapper .currency {
  position: absolute;
  left: 16px;
  font-size: 20px;
  font-weight: 600;
  color: #1f2937;
  z-index: 1;
}

.price-input-wrapper.original .currency {
  color: #9ca3af;
}

.price-input {
  flex: 1;
}

.price-input :deep(.el-input__wrapper) {
  padding-left: 40px;
  border-radius: 12px;
}

.price-input :deep(.el-input__inner) {
  font-size: 24px;
  font-weight: 600;
  color: #1f2937;
}

.price-input-wrapper.original .price-input :deep(.el-input__inner) {
  font-size: 18px;
  color: #9ca3af;
}

.discount-badge {
  position: absolute;
  right: -60px;
  top: 50%;
  transform: translateY(-50%);
  background: linear-gradient(135deg, #ef4444 0%, #f97316 100%);
  color: white;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 100px;
}

/* 新旧程度滑块 */
.condition-slider {
  display: flex;
  gap: 8px;
}

.condition-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 8px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafbfc;
}

.condition-item:hover {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
}

.condition-item.is-active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
}

.condition-indicator {
  width: 32px;
  height: 32px;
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
  font-size: 12px;
  font-weight: 500;
  color: #6b7280;
  white-space: nowrap;
}

.condition-item.is-active .condition-label {
  color: #ff7a00;
  font-weight: 600;
}

/* 校区选择 */
.campus-selector {
  display: flex;
  gap: 12px;
}

.campus-item {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 14px 20px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafbfc;
  font-size: 15px;
  font-weight: 500;
  color: #6b7280;
}

.campus-item:hover {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
}

.campus-item.is-active {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.1);
  color: #ff7a00;
}

/* AI优化按钮 */
.ai-optimize-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.1) 0%, rgba(255, 149, 51, 0.1) 100%);
  border: 1px solid rgba(255, 122, 0, 0.3);
  border-radius: 100px;
  color: #ff7a00;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.ai-optimize-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(255, 122, 0, 0.2) 0%, rgba(255, 149, 51, 0.2) 100%);
  transform: translateY(-1px);
}

.ai-optimize-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.ai-optimize-btn .is-loading {
  animation: spin 1s linear infinite;
}

/* 描述提示 */
.desc-tips {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px 16px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.05) 0%, rgba(99, 102, 241, 0.05) 100%);
  border-radius: 10px;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
}

.desc-tips .el-icon {
  color: #3b82f6;
  font-size: 16px;
  flex-shrink: 0;
  margin-top: 2px;
}

/* 操作按钮栏 */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.04);
  border: 1px solid #f3f4f6;
  animation: slideUp 0.5s ease-out 0.4s;
  animation-fill-mode: both;
}

.action-left {
  display: flex;
  gap: 12px;
}

.action-left .el-button {
  padding: 12px 24px;
  border-radius: 12px;
  font-weight: 500;
}

.publish-btn {
  padding: 14px 48px;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.3);
  transition: all 0.3s ease;
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(255, 122, 0, 0.4);
}

/* Element Plus 样式覆盖 */
:deep(.el-form-item__label) {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  padding-bottom: 8px;
}

:deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: none;
  border: 2px solid #e5e7eb;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: #d1d5db;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #ff7a00;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

:deep(.el-textarea__inner) {
  border-radius: 12px;
  border: 2px solid #e5e7eb;
  box-shadow: none;
  transition: all 0.3s ease;
  font-size: 15px;
  line-height: 1.6;
}

:deep(.el-textarea__inner:hover) {
  border-color: #d1d5db;
}

:deep(.el-textarea__inner:focus) {
  border-color: #ff7a00;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

/* 图片列表动画 */
.image-list-enter-active,
.image-list-leave-active {
  transition: all 0.3s ease;
}

.image-list-enter-from,
.image-list-leave-to {
  opacity: 0;
  transform: scale(0.8);
}

/* 淡入缩放动画 */
.fade-scale-enter-active,
.fade-scale-leave-active {
  transition: all 0.3s ease;
}

.fade-scale-enter-from,
.fade-scale-leave-to {
  opacity: 0;
  transform: scale(0.95);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .publish-content {
    grid-template-columns: 360px 1fr;
  }
}

@media (max-width: 1024px) {
  .publish-content {
    grid-template-columns: 1fr;
  }

  .upload-section {
    order: 2;
  }

  .form-section {
    order: 1;
  }

  .preview-card {
    display: none;
  }

  .image-grid {
    grid-template-columns: repeat(4, 1fr);
  }

  .image-item.is-main {
    grid-column: span 2;
    aspect-ratio: 1;
  }
}

@media (max-width: 768px) {
  .publish-page {
    padding: 20px 16px;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
  }

  .page-title {
    font-size: 24px;
  }

  .title-icon {
    width: 40px;
    height: 40px;
    border-radius: 12px;
  }

  .page-subtitle {
    padding-left: 0;
    font-size: 14px;
  }

  .tips-badge {
    align-self: flex-start;
    font-size: 13px;
    padding: 8px 14px;
  }

  .card-header {
    padding: 16px 20px;
  }

  .form-content {
    padding: 20px;
  }

  .price-group {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .discount-badge {
    position: static;
    transform: none;
    margin-top: 8px;
    align-self: flex-start;
  }

  .condition-slider {
    flex-wrap: wrap;
  }

  .condition-item {
    flex: 1 1 calc(33.333% - 6px);
    min-width: calc(33.333% - 6px);
  }

  .category-preview {
    gap: 10px;
  }

  .category-item {
    min-width: 80px;
  }

  .campus-selector {
    flex-direction: column;
  }

  .action-bar {
    flex-direction: column;
    gap: 16px;
  }

  .action-left {
    width: 100%;
    justify-content: space-between;
  }

  .action-left .el-button {
    flex: 1;
  }

  .publish-btn {
    width: 100%;
  }

  .image-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 480px) {
  .publish-page {
    padding: 16px 12px;
  }

  .page-title {
    font-size: 20px;
  }

  .section-card {
    border-radius: 16px;
  }

  .card-header {
    padding: 14px 16px;
  }

  .form-content {
    padding: 16px;
  }

  .category-preview {
    gap: 8px;
  }

  .category-item {
    padding: 12px 8px;
    min-width: 70px;
  }

  .category-emoji {
    font-size: 24px;
  }

  .category-name {
    font-size: 12px;
  }

  .condition-item {
    flex: 1 1 calc(50% - 4px);
    min-width: calc(50% - 4px);
    padding: 10px 6px;
  }

  .condition-label {
    font-size: 11px;
  }

  .image-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .image-item.is-main {
    grid-column: span 2;
  }

  .action-left {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
