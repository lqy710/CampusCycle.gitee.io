<template>
  <div class="post-product">
    <!-- 发布成功状态 -->
    <div v-if="publishSuccess" class="success-container">
      <div class="success-icon">
        <el-icon class="success-check">✅</el-icon>
      </div>
      <h2 class="success-title">商品发布成功！</h2>
      <p class="success-description">你的闲置物品已成功发布，正在跳转到个人中心...</p>
    </div>
    
    <!-- 发布表单 -->
    <template v-else>
      <!-- 发布头部 -->
      <div class="publish-header">
        <h1 class="publish-title">发布闲置物品</h1>
        <p class="publish-description">分享你的闲置物品，让资源循环利用，遇见有缘人</p>
      </div>
      
      <!-- 步骤指示器 -->
      <div class="steps-container">
        <!-- 步骤连接线 -->
        <div class="steps-line"></div>
        <div class="current-step-line" :style="{ width: isPublishing ? '100%' : '0%' }"></div>
        
        <!-- 单个步骤 -->
        <div class="step-item" :class="{ 'current': !isPublishing, 'completed': isPublishing }">
          <div class="step-dot">1</div>
          <span class="step-label">填写商品信息</span>
        </div>
        <div class="step-item" :class="{ 'current': isPublishing }">
          <div class="step-dot">2</div>
          <span class="step-label">确认发布</span>
        </div>
      </div>
      
      <!-- 表单卡片 -->
      <div class="form-card">
        
        <el-form
          :model="productForm"
          :rules="rules"
          ref="productFormRef"
          label-width="120px"
          label-position="left"
          class="horizontal-form"
        >
          <!-- 商品标题 -->
          <el-form-item label="商品标题" prop="title">
            <el-input
              v-model="productForm.title"
              placeholder="请输入商品标题（不超过50字）"
              maxlength="50"
              show-word-limit
            ></el-input>
          </el-form-item>
          
          <!-- 商品分类 -->
          <el-form-item label="商品分类" prop="categoryId">
            <div class="category-container">
              <div 
                v-for="category in categories" 
                :key="category.id"
                class="category-option"
                :class="{ 'selected': productForm.categoryId === category.id }"
                @click="selectCategory(category.id)"
              >
                <div class="category-icon">📦</div>
                <div class="category-name">{{ category.name }}</div>
              </div>
              
              <!-- 自定义分类选项 -->
              <div 
                class="category-option"
                :class="{ 'selected': productForm.categoryId === -1 }"
                @click="selectCategory(-1)"
              >
                <div class="category-icon custom-category-icon">
                  <el-icon><Plus /></el-icon>
                </div>
                <div class="category-name">自定义分类</div>
              </div>
            </div>
          </el-form-item>
          
          <!-- 自定义分类输入框 -->
          <el-form-item v-if="productForm.categoryId === -1" label="自定义分类名称" prop="customCategoryName">
            <el-input
              v-model="productForm.customCategoryName"
              placeholder="请输入自定义分类名称"
              maxlength="50"
              show-word-limit
            ></el-input>
          </el-form-item>
          
          <!-- 商品价格 -->
          <el-form-item label="商品价格" prop="price">
            <div class="price-container">
              <span class="currency-symbol">¥</span>
              <el-input-number
                v-model="productForm.price"
                :min="0.01"
                :step="0.01"
                :precision="2"
                class="price-input"
                placeholder="0.00"
              ></el-input-number>
            </div>
            
            <!-- 原价输入组 -->
            <div class="original-price-group">
              <span class="original-price-label">原价：</span>
              <el-input-number
                v-model="productForm.originalPrice"
                :min="0.01"
                :step="0.01"
                :precision="2"
                class="original-price-input"
                placeholder="0.00"
              ></el-input-number>
            </div>
          </el-form-item>
          
          <!-- 商品新旧程度 -->
          <el-form-item label="新旧程度" prop="newDegree">
            <div class="degree-container">
              <div 
                v-for="degree in newDegrees" 
                :key="degree.value"
                class="degree-option"
                :class="{ 'selected': productForm.newDegree === degree.value }"
                @click="productForm.newDegree = degree.value"
              >
                <div class="degree-name">{{ degree.label }}</div>
              </div>
            </div>
          </el-form-item>
          
          <!-- 商品描述 -->
          <el-form-item label="商品描述" prop="description">
            <el-input
              v-model="productForm.description"
              type="textarea"
              :rows="4"
              placeholder="请详细描述商品信息（不超过150字）"
              maxlength="150"
              show-word-limit
            ></el-input>
            <el-button 
              type="primary" 
              @click="aiOptimize" 
              :loading="aiOptimizing"
              :disabled="aiOptimizing"
              style="margin-top: 8px;"
            >
              <el-icon class="mr-1"><MagicStick /></el-icon>
              AI优化描述
            </el-button>
          </el-form-item>
          
          <!-- 商品图片 -->
        <el-form-item label="商品图片">
          <div class="upload-wrapper">
            <!-- 上传提示 -->
            <div class="upload-info">
              <div class="upload-title">添加商品图片</div>
              <div class="upload-subtitle">第一张图将作为商品主图</div>
            </div>
            
            <!-- 上传容器 -->
            <div class="upload-container">
              <el-upload
                v-model:file-list="fileList"
                list-type="picture-card"
                :auto-upload="false"
                :limit="5"
                :on-exceed="handleExceed"
                accept="image/*"
              >
                <div class="upload-content">
                  <div class="upload-icon">
                <Plus />
              </div>
                  <div class="upload-hint">点击或拖拽上传</div>
                  <div class="upload-description">支持JPG、PNG格式，单张不超过5MB</div>
                </div>
              </el-upload>
            </div>
            
            <!-- 图片预览网格 -->
            <div class="image-preview-grid">
              <div 
                v-for="(file, index) in fileList" 
                :key="index" 
                class="image-preview-item"
              >
                <img :src="file.url" alt="预览图" class="preview-image" />
                <div class="main-image-tag" v-if="index === 0">主图</div>
                <button class="delete-image-btn" @click.stop="handleDeleteImage(index)">
                  ×
                </button>
              </div>
            </div>
            
            <!-- 商品识别按钮 -->
            <div class="ai-recognition-section" v-if="fileList.length > 0">
              <el-button 
                type="primary" 
                @click="recognizeProductImage" 
                :loading="isRecognizing"
                :disabled="isRecognizing"
                class="recognition-button"
              >
                <el-icon class="mr-1"><MagicStick /></el-icon>
                AI识别商品信息
              </el-button>
              <div class="recognition-hint">点击按钮，AI将自动识别商品名称和类别</div>
            </div>
          </div>
        </el-form-item>
          

          
          <!-- 操作按钮 -->
          <el-form-item class="action-buttons">
            <div class="button-group">
              <el-button class="back-button" @click="$router.back()" :disabled="isPublishing">返回</el-button>
              <el-button class="reset-button" @click="resetForm" :disabled="isPublishing">重置</el-button>
            </div>
            <el-button type="primary" class="submit-button" @click="submitForm" :loading="isPublishing" :disabled="isPublishing">
              {{ isPublishing ? '发布中...' : '发布商品' }}
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import useProductStore from '../stores/product'
import useUserStore from '../stores/user'
import { Plus, MagicStick } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()

// 数据
const productFormRef = ref(null)
const productForm = reactive({
  title: '',
  categoryId: '',
  customCategoryName: '',
  price: null,
  originalPrice: null,
  description: '',
  newDegree: ''
})
const categories = ref([])
const fileList = ref([])
const isPublishing = ref(false)
const publishSuccess = ref(false)
const aiOptimizing = ref(false)
const isRecognizing = ref(false)

// 新旧程度选项
const newDegrees = ref([
  { label: '全新', value: '全新' },
  { label: '九成新', value: '九成新' },
  { label: '八成新', value: '八成新' },
  { label: '七成新', value: '七成新' },
  { label: '六成新', value: '六成新' },
  { label: '五成新及以下', value: '五成新及以下' }
])

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  customCategoryName: [
    { required: true, message: '请输入自定义分类名称', trigger: 'blur' },
    { min: 2, max: 50, message: '分类名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格不能小于0.01', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ],
  newDegree: [
    { required: true, message: '请选择商品新旧程度', trigger: 'change' }
  ]
}

// 方法
const loadCategories = async () => {
  categories.value = await productStore.getCategories()
}

const handleCategoryChange = () => {
  // 当选择自定义分类时，清空已选分类ID
  if (productForm.categoryId === -1) {
    productForm.customCategoryName = ''
  }
}

const selectCategory = (categoryId) => {
  productForm.categoryId = categoryId
  // 当选择自定义分类时，清空已选分类ID
  if (categoryId === -1) {
    productForm.customCategoryName = ''
  }
}

const submitForm = async () => {
  if (!productFormRef.value) return
  
  // 检查登录状态
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  productFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        isPublishing.value = true
        
        // 创建FormData对象用于文件上传
        const formData = new FormData()
        
        // 添加商品基本信息
        formData.append('name', productForm.title)
        formData.append('description', productForm.description)
        formData.append('price', productForm.price)
        formData.append('newDegree', productForm.newDegree)
        
        // 如果设置了原价，添加原价信息
        if (productForm.originalPrice) {
          formData.append('originalPrice', productForm.originalPrice)
        }
        
        // 如果选择了自定义分类，先创建新分类
        let finalCategoryId = productForm.categoryId
        if (productForm.categoryId === -1 && productForm.customCategoryName) {
          // 创建自定义分类
          const categoryData = {
            name: productForm.customCategoryName,
            description: productForm.customCategoryName,
            parentId: null,
            status: 1
          }
          
          try {
            const newCategory = await axios.post('/api/categories', categoryData)
            finalCategoryId = newCategory.data.id
          } catch (error) {
            console.error('创建自定义分类失败:', error)
            ElMessage.error('创建自定义分类失败，请稍后重试')
            isPublishing.value = false
            return
          }
        }
        
        // 添加分类ID
        formData.append('categoryId', finalCategoryId)
        
        // 添加图片文件
        if (fileList.value.length > 0) {
          // 支持多张图片上传
          fileList.value.forEach(file => {
            if (file.raw) {
              formData.append('imageFiles', file.raw)
            }
          })
        }
        
        // 调试信息
        console.log('提交的formData:', formData)
        
        await productStore.createProduct(formData)
        
        isPublishing.value = false
        publishSuccess.value = true
        
        // 延迟跳转到个人中心，让用户看到成功状态
        setTimeout(() => {
          // 跳转到个人中心，确保商品列表能正确显示
          router.push('/profile')
        }, 2000)
        
        ElMessage.success('商品发布成功')
      } catch (error) {
        console.error('发布商品失败:', error)
        ElMessage.error('发布商品失败，请稍后重试')
        isPublishing.value = false
      }
    } else {
      console.log('表单验证失败')
      return false
    }
  })
}

const resetForm = () => {
  if (productFormRef.value) {
    productFormRef.value.resetFields()
  }
  fileList.value = []
}

const handleExceed = (files, fileList) => {
  ElMessage.warning(`最多只能上传${fileList.length}个文件`)
}

// 删除图片
const handleDeleteImage = (index) => {
  fileList.value.splice(index, 1)
}

// AI优化描述
const aiOptimize = async () => {
  if (!productForm.categoryId) {
    ElMessage.warning('请先选择商品分类')
    return
  }

  if (!productForm.newDegree) {
    ElMessage.warning('请先选择商品新旧程度')
    return
  }

  if (!productForm.title) {
    ElMessage.warning('请先输入商品标题')
    return
  }

  try {
    aiOptimizing.value = true

    const categoryName = productForm.categoryId === -1 
      ? productForm.customCategoryName 
      : categories.value.find(c => c.id === productForm.categoryId)?.name || '未知'

    console.log('调用AI优化描述API，参数:', {
      category: categoryName,
      condition: productForm.newDegree,
      basicDesc: productForm.title
    })

    const response = await axios.post('/ai/optimize-description', {
      category: categoryName,
      condition: productForm.newDegree,
      basicDesc: productForm.title
    })

    console.log('AI优化描述API返回:', response)
    
    // 直接使用返回的内容作为描述（axios拦截器已经处理了响应）
    let optimizedDesc = response
    
    // 检查返回的是否是对象，如果是则提取optimizedDesc属性
    if (typeof optimizedDesc === 'object' && optimizedDesc !== null) {
      optimizedDesc = optimizedDesc.optimizedDesc || ''
    }
    
    // 确保描述长度在合适范围内（150字上限）
    if (optimizedDesc && optimizedDesc.length > 150) {
      optimizedDesc = optimizedDesc.substring(0, 147) + '...'
    }
    productForm.description = optimizedDesc
    
    console.log('最终生成的描述:', productForm.description)
    ElMessage.success('AI描述生成成功')
  } catch (error) {
    console.error('AI优化失败:', error)
    console.error('错误详情:', {
      status: error.response?.status,
      data: error.response?.data,
      message: error.message
    })
    if (error.response?.status === 503) {
      ElMessage.error('AI功能未启用或模型未就绪')
    } else if (error.response?.data) {
      ElMessage.error('AI优化失败: ' + error.response.data)
    } else {
      ElMessage.error('AI优化失败: ' + error.message)
    }
  } finally {
    aiOptimizing.value = false
  }
}

// 商品图片识别
const recognizeProductImage = async () => {
  // 确保fileList是数组
  const files = Array.isArray(fileList.value) ? fileList.value : []
  
  if (files.length === 0) {
    ElMessage.warning('请先上传商品图片')
    return
  }

  try {
    isRecognizing.value = true
    
    // 准备FormData对象
    const formData = new FormData()
    
    // 遍历文件列表，找到第一个有效的图片文件
    let validFile = null
    for (const file of files) {
      if (file && file.raw) {
        validFile = file
        break
      }
    }
    
    if (!validFile) {
      console.error('文件列表中没有找到有效的文件对象:', fileList.value)
      ElMessage.error('无法获取图片文件，请重新上传图片')
      isRecognizing.value = false
      return
    }
    
    // 检查文件类型
    const fileType = validFile.raw.type
    if (!fileType.startsWith('image/')) {
      ElMessage.error('请上传图片格式的文件')
      isRecognizing.value = false
      return
    }
    
    formData.append('imageFile', validFile.raw)
    
    // 调用后端识别接口
    const recognitionResult = await axios.post('/products/recognize-image', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    // 自动填充商品名称 - 总是更新，无论之前是否有值
    if (recognitionResult && recognitionResult.name) {
      productForm.title = recognitionResult.name
    }
      
    // 自动匹配商品分类
    // 确保categories是数组
    const categoryList = Array.isArray(categories.value) ? categories.value : []
    let matchedCategory = null
    
    // 打印调试信息
    console.log('AI识别结果:', recognitionResult)
    console.log('系统分类列表:', categoryList)
    
    // 优先使用AI返回的分类
    if (recognitionResult && recognitionResult.category && recognitionResult.category.trim()) {
      const recognitionCategory = recognitionResult.category.toLowerCase()
      
      // 打印调试信息
      console.log('AI返回的分类:', recognitionCategory)
      
      // 先尝试精确匹配
      for (const cat of categoryList) {
        if (cat && cat.name && cat.name.toLowerCase() === recognitionCategory) {
          matchedCategory = cat
          break
        }
      }
      
      // 如果没有精确匹配，尝试模糊匹配
      if (!matchedCategory) {
        for (const cat of categoryList) {
          if (cat && cat.name) {
            const catName = cat.name.toLowerCase()
            // 检查分类名称是否包含识别结果，或者识别结果是否包含分类名称
            if (catName.includes(recognitionCategory) || recognitionCategory.includes(catName)) {
              matchedCategory = cat
              break
            }
          }
        }
      }
      
      // 如果还是没有匹配到，针对常见情况进行特定处理
      if (!matchedCategory) {
        // 处理文具相关分类
        if (recognitionCategory.includes('文具') || recognitionCategory.includes('笔')) {
          matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('文具'))
        }
        // 处理图书相关分类
        else if (recognitionCategory.includes('书') || recognitionCategory.includes('图书')) {
          matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('图书'))
        }
      }
    }
    
    // 打印调试信息
    console.log('精确/模糊匹配结果:', matchedCategory)
    
    // 如果根据分类没有匹配到，尝试根据商品名称匹配
    if (!matchedCategory && recognitionResult && recognitionResult.name && recognitionResult.name.trim()) {
      const productName = recognitionResult.name.toLowerCase()
      
      // 针对常见商品名称进行分类匹配
      // 处理图书相关商品
      if (productName.includes('书') || productName.includes('课本') || productName.includes('教材') || productName.includes('书籍')) {
        matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('图书'))
      }
      // 处理文具相关商品
      else if (productName.includes('笔') || productName.includes('文具') || productName.includes('笔记本') || productName.includes('本子')) {
        matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('文具'))
      }
      // 处理电子数码相关商品
      else if (productName.includes('手机') || productName.includes('电脑') || productName.includes('平板') || productName.includes('耳机') || productName.includes('电子')) {
        matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('电子'))
      }
      // 处理服装鞋包相关商品
      else if (productName.includes('衣服') || productName.includes('鞋') || productName.includes('包') || productName.includes('服装')) {
        matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('服装'))
      }
      // 处理运动户外相关商品
      else if (productName.includes('运动') || productName.includes('健身') || productName.includes('球') || productName.includes('户外')) {
        matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('运动'))
      }
      // 处理生活用品相关商品
      else if (productName.includes('生活') || productName.includes('日用') || productName.includes('家居') || productName.includes('用品')) {
        matchedCategory = categoryList.find(cat => cat && cat.name && cat.name.toLowerCase().includes('生活'))
      }
    }
    
    if (matchedCategory) {
      productForm.categoryId = matchedCategory.id
    } else if (recognitionResult) {
      // 如果没有匹配的分类，使用自定义分类
      productForm.categoryId = -1
      productForm.customCategoryName = recognitionResult.category || '未知分类'
    }
    
    ElMessage.success('商品识别成功，已自动填充商品信息')
  } catch (error) {
    console.error('商品识别失败:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else if (error.message) {
      ElMessage.error('商品识别失败: ' + error.message)
    } else {
      ElMessage.error('商品识别失败，请稍后重试')
    }
  } finally {
    isRecognizing.value = false
  }
}

// 生命周期
onMounted(async () => {
  // 检查登录状态
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  await loadCategories()
})
</script>

<style scoped>
/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 页面整体布局 */
.post-product {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  animation: fadeIn 0.6s ease-out;
}

/* 发布头部 */
.publish-header {
  text-align: center;
  margin-bottom: 40px;
}

.publish-title {
  font-size: 32px;
  font-weight: 700;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.publish-description {
  font-size: 16px;
  color: #6b7280;
  max-width: 600px;
  margin: 0 auto;
  line-height: 1.6;
}

/* 表单卡片 */
.form-card {
  background: white;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
  border: 1px solid #f3f4f6;
  transition: all 0.3s;
}

.form-card:hover {
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.12);
}

/* 表单样式 */
.el-form {
  margin-top: 20px;
}

/* 水平表单布局 */
.horizontal-form .el-form-item {
  display: flex;
  align-items: flex-start;
  margin-bottom: 32px;
}

.horizontal-form .el-form-item__label {
  margin-right: 16px;
  margin-top: 8px;
}

.horizontal-form .el-form-item__content {
  flex: 1;
  width: 100%;
}

/* 表单组样式 */
.el-form-item {
  margin-bottom: 32px;
}

/* 表单标签 */
.el-form-item__label {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  padding-right: 16px;
  width: 120px;
  flex-shrink: 0;
}

/* 必填标记 */
.el-form-item.is-required:not(.is-no-asterisk) > .el-form-item__label:before {
  color: #ef4444;
}

/* 输入框样式 */
.el-input__wrapper {
  border-radius: 12px;
  padding: 0 20px;
  background: #f9fafb;
  border: 2px solid #e5e7eb;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-input__wrapper:focus-within {
  background: white;
  border-color: #ff7a00;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

.el-input__inner {
  font-size: 16px;
  color: #1f2937;
  padding: 16px 0;
}

/* 选择器样式 */
.el-select .el-input__wrapper {
  border-radius: 12px;
}

.el-select-dropdown__item.selected {
  color: #ff7a00;
  font-weight: 600;
}

/* 文本域样式 */
.el-textarea__inner {
  border-radius: 12px;
  padding: 20px;
  font-size: 16px;
  color: #1f2937;
  line-height: 1.6;
  border: 2px solid #e5e7eb;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-textarea__inner:focus {
  border-color: #ff7a00;
  box-shadow: 0 0 0 4px rgba(255, 122, 0, 0.1);
}

/* 操作按钮区域 */
.action-buttons {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #e5e7eb;
}

/* 按钮组 */
.button-group {
  display: flex;
  gap: 12px;
}

/* 按钮样式 */
.el-button {
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s;
  padding: 14px 32px;
}

/* 返回按钮 */
.back-button {
  background: transparent;
  border: 2px solid #e5e7eb;
  color: #6b7280;
}

.back-button:hover {
  border-color: #ff7a00;
  color: #ff7a00;
  transform: translateY(-2px);
}

/* 重置按钮 */
.reset-button {
  background: transparent;
  border: 2px solid #e5e7eb;
  color: #6b7280;
}

.reset-button:hover {
  border-color: #ff7a00;
  color: #ff7a00;
  transform: translateY(-2px);
}

/* 发布按钮 */
.submit-button {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  font-size: 18px;
  padding: 16px 48px;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.submit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(255, 122, 0, 0.4);
  background: linear-gradient(135deg, #4338ca 0%, #7c3aed 100%);
  border-color: transparent;
}

/* 按钮加载状态 */
.submit-button.is-loading {
  opacity: 0.7;
  cursor: not-allowed;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 发布成功状态 */
.success-container {
  text-align: center;
  padding: 80px 20px;
  animation: fadeIn 0.6s ease-out;
}

.success-icon {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 32px auto;
  animation: scaleIn 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}

.success-check {
  color: white;
  font-size: 48px;
}

.success-title {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 16px;
  animation: fadeInUp 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}

.success-description {
  font-size: 16px;
  color: #6b7280;
  margin-bottom: 32px;
  max-width: 500px;
  margin-left: auto;
  margin-right: auto;
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 动画效果 */
@keyframes scaleIn {
  from {
    transform: scale(0);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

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

/* 图片上传区域 */
.upload-wrapper {
  width: 100%;
}

/* 上传信息 */
.upload-info {
  margin-bottom: 16px;
}

.upload-title {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
}

.upload-subtitle {
  font-size: 14px;
  color: #6b7280;
}

/* 上传容器 */
.upload-container {
  border: 2px dashed #d1d5db;
  border-radius: 12px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f9fafb;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}

.upload-container:hover {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.03);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.1);
}

/* 拖拽状态 */
.upload-container.dragover {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.08);
  box-shadow: 0 0 0 3px rgba(255, 122, 0, 0.15);
}

/* 上传内容 */
.upload-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  pointer-events: none;
}

/* 上传图标 */
.upload-icon {
  font-size: 40px;
  color: #9ca3af;
  transition: color 0.3s ease;
}

.upload-container:hover .upload-icon {
  color: #ff7a00;
}

/* 上传提示 */
.upload-hint {
  font-size: 16px;
  color: #ff7a00;
  font-weight: 600;
}

/* 上传描述 */
.upload-description {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

/* 隐藏默认的上传按钮和列表 */
.el-upload--picture-card {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}

.el-upload-list--picture-card {
  display: none;
}

/* 图片预览网格 */
.image-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 12px;
}

/* 图片预览项 */
.image-preview-item {
  position: relative;
  aspect-ratio: 1/1;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid transparent;
  transition: all 0.3s ease;
  cursor: pointer;
  background: #f3f4f6;
}

.image-preview-item:hover {
  border-color: #ff7a00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.15);
}

/* 预览图片 */
.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.image-preview-item:hover .preview-image {
  transform: scale(1.05);
}

/* 主图标记 */
.main-image-tag {
  position: absolute;
  top: 6px;
  left: 6px;
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  color: white;
  font-size: 11px;
  padding: 3px 6px;
  border-radius: 4px;
  font-weight: 500;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 1;
}

/* 删除图片按钮 */
.delete-image-btn {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 24px;
  height: 24px;
  background: rgba(239, 68, 68, 0.95);
  color: white;
  border: none;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
  transition: all 0.2s ease;
  opacity: 0;
  z-index: 1;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.15);
}

.image-preview-item:hover .delete-image-btn {
  opacity: 1;
}

.delete-image-btn:hover {
  background: #ef4444;
  transform: scale(1.15);
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}

/* AI商品识别样式 */
.ai-recognition-section {
  margin-top: 24px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.recognition-button {
  background: linear-gradient(135deg, #ff7a00 0%, #ff9533 100%);
  border: none;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.2);
  transition: all 0.3s;
}

.recognition-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 122, 0, 0.3);
  background: linear-gradient(135deg, #ff9533 0%, #ff7a00 100%);
}

.recognition-hint {
  font-size: 14px;
  color: #6b7280;
  margin-left: 8px;
}

/* 图片数量提示 */
.image-count {
  position: absolute;
  bottom: 16px;
  right: 16px;
  font-size: 12px;
  color: #6b7280;
  background: rgba(255, 255, 255, 0.8);
  padding: 4px 8px;
  border-radius: 12px;
  backdrop-filter: blur(4px);
}

/* 价格容器 */
.price-container {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #f9fafb;
  padding: 20px;
  border-radius: 16px;
  margin-bottom: 16px;
}

/* 货币符号 */
.currency-symbol {
  font-size: 24px;
  color: #ff7a00;
  font-weight: 600;
}

/* 价格输入框 */
.price-input {
  flex: 1;
}

.price-input .el-input__wrapper {
  background: transparent;
  border: none;
  padding: 0;
}

.price-input .el-input__inner {
  font-size: 32px;
  font-weight: 700;
  color: #1f2937;
  text-align: center;
  padding: 0;
}

.price-input .el-input-number__increase,
.price-input .el-input-number__decrease {
  display: none;
}

/* 原价输入组 */
.original-price-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.original-price-label {
  font-size: 14px;
  color: #6b7280;
}

.original-price-input {
  flex: 1;
}

.original-price-input .el-input__wrapper {
  border-radius: 8px;
  padding: 0 16px;
  background: white;
}

.original-price-input .el-input__inner {
  padding: 10px 0;
  font-size: 16px;
  color: #9ca3af;
  text-decoration: line-through;
}

.original-price-input .el-input-number__increase,
.original-price-input .el-input-number__decrease {
  border-radius: 8px;
  background: #f3f4f6;
  border-color: #e5e7eb;
}

.original-price-input .el-input-number__increase:hover,
.original-price-input .el-input-number__decrease:hover {
  background: #e5e7eb;
}

/* 分类容器 */
.category-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  width: 100%;
  max-width: 100%;
}

/* 分类选项 */
.category-option {
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

/* 分类图标 */
.category-icon {
  font-size: 32px;
  color: #9ca3af;
  margin-bottom: 12px;
  transition: color 0.3s;
}

/* 确保所有分类图标颜色正确，包括HTML实体字符 */
.category-container .category-icon {
  color: #9ca3af !important;
}

.category-option:hover .category-icon {
  color: #ff7a00 !important;
}

.category-option.selected .category-icon {
  color: #ff7a00 !important;
}

/* 针对自定义分类的加号图标，确保它不是紫色 */
.custom-category-icon {
  color: #9ca3af !important;
}

.category-option:hover .custom-category-icon {
  color: #ff7a00 !important;
}

.category-option.selected .custom-category-icon {
  color: #ff7a00 !important;
}

/* 确保Plus图标的内部元素也显示正确颜色 */
.custom-category-icon :deep(.el-icon svg) {
  color: inherit !important;
  fill: currentColor !important;
}

/* 分类名称 */
.category-name {
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  transition: color 0.3s;
}

/* 分类交互 - 悬停状态 */
.category-option:hover {
  border-color: #ff7a00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.1);
}

.category-option:hover .category-icon {
  color: #ff7a00;
}

/* 分类交互 - 选中状态 */
.category-option.selected {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
}

.category-option.selected .category-icon {
  color: #ff7a00;
}

.category-option.selected .category-name {
  color: #ff7a00;
}

/* 新旧程度容器 */
.degree-container {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
  width: 100%;
}

/* 新旧程度选项 */
.degree-option {
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  padding: 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

/* 新旧程度名称 */
.degree-name {
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  transition: color 0.3s;
}

/* 新旧程度交互 - 悬停状态 */
.degree-option:hover {
  border-color: #ff7a00;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.1);
}

/* 新旧程度交互 - 选中状态 */
.degree-option.selected {
  border-color: #ff7a00;
  background: rgba(255, 122, 0, 0.05);
}

.degree-option.selected .degree-name {
  color: #ff7a00;
}

/* 步骤指示器样式 */
.steps-container {
  display: flex;
  justify-content: space-between;
  position: relative;
  margin-bottom: 40px;
  max-width: 600px;
  margin-left: auto;
  margin-right: auto;
}

/* 步骤连接线 */
.steps-line {
  position: absolute;
  top: 20px;
  left: 50px;
  right: 50px;
  height: 3px;
  background: #e5e7eb;
  z-index: 1;
}

/* 当前步骤线 */
.current-step-line {
  position: absolute;
  top: 20px;
  left: 50px;
  height: 3px;
  background: #ff7a00;
  z-index: 2;
  transition: width 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 单个步骤 */
.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 3;
}

/* 步骤圆点 */
.step-dot {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  border: 3px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #6b7280;
  font-weight: 600;
  margin-bottom: 8px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 步骤状态 - 已完成 */
.step-item.completed .step-dot {
  background: #10b981;
  border-color: #10b981;
  color: white;
}

/* 步骤状态 - 当前步骤 */
.step-item.current .step-dot {
  background: #ff7a00;
  border-color: #ff7a00;
  color: white;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 122, 0, 0.3);
}

/* 步骤标签 */
.step-label {
  font-size: 14px;
  color: #9ca3af;
  font-weight: 500;
}

/* 步骤标签 - 当前步骤 */
.step-item.current .step-label {
  color: #ff7a00;
  font-weight: 600;
}

/* 步骤标签 - 已完成 */
.step-item.completed .step-label {
  color: #10b981;
}

/* 响应式设计 */

/* 平板端优化 */
@media (max-width: 768px) {
  /* 发布容器 */
  .post-product {
    padding: 24px 16px;
  }
  
  /* 发布标题 */
  .publish-title {
    font-size: 24px;
  }
  
  /* 表单卡片 */
  .form-card {
    padding: 24px;
  }
  
  /* 水平表单布局 */
  .horizontal-form .el-form-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .horizontal-form .el-form-item__label {
    margin-right: 0;
    margin-top: 0;
    margin-bottom: 12px;
  }
  
  /* 分类容器 */
  .category-container {
    grid-template-columns: repeat(3, 1fr);
  }
  
  /* 图片预览网格 */
  .image-preview-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

/* 移动端优化 */
@media (max-width: 480px) {
  /* 步骤指示器 */
  .steps-container {
    flex-direction: column;
    align-items: flex-start;
    gap: 24px;
    max-width: 100%;
  }
  
  /* 步骤连接线 */
  .steps-line {
    height: 100%;
    width: 3px;
    left: 20px;
    top: 0;
  }
  
  /* 当前步骤线 */
  .current-step-line {
    height: auto;
    width: 3px;
  }
  
  /* 单个步骤 */
  .step-item {
    flex-direction: row;
    align-items: center;
    gap: 16px;
  }
  
  .step-dot {
    margin-bottom: 0;
  }
  
  /* 水平表单布局 */
  .horizontal-form .el-form-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .horizontal-form .el-form-item__label {
    margin-right: 0;
    margin-top: 0;
    margin-bottom: 12px;
  }
  
  /* 分类容器 */
  .category-container {
    grid-template-columns: repeat(2, 1fr);
  }
  
  /* 图片预览网格 */
  .image-preview-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  /* 价格容器 */
  .price-container {
    padding: 16px;
  }
  
  .currency-symbol {
    font-size: 20px;
  }
  
  .price-input .el-input__inner {
    font-size: 24px;
  }
  
  /* 按钮容器 */
  .action-buttons {
    flex-direction: column;
    gap: 16px;
  }
  
  /* 按钮组 */
  .button-group {
    width: 100%;
    justify-content: space-between;
  }
  
  /* 按钮宽度 */
  .el-button {
    width: 100%;
  }
  
  .button-group .el-button {
    width: auto;
    flex: 1;
  }
}
</style>