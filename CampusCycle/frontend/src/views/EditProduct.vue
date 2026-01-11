<template>
  <div class="edit-product">
    <el-card shadow="hover" class="edit-card">
      <template #header>
        <div class="card-header">
          <span>编辑商品信息</span>
        </div>
      </template>
      
      <el-form
        :model="productForm"
        :rules="rules"
        ref="productFormRef"
        label-width="100px"
        label-position="right"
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
          <el-select
            v-model="productForm.categoryId"
            placeholder="请选择商品分类"
            @change="handleCategoryChange"
          >
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.name"
              :value="category.id"
            ></el-option>
            <el-option
              :key="-1"
              :label="'自定义分类'"
              :value="-1"
            ></el-option>
          </el-select>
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
          <el-input-number
            v-model="productForm.price"
            :min="0.01"
            :step="0.01"
            :precision="2"
            style="width: 100%"
            placeholder="请输入商品价格"
          >
            <template #prefix>
              <span>¥</span>
            </template>
          </el-input-number>
        </el-form-item>
        
        <!-- 商品新旧程度 -->
        <el-form-item label="新旧程度" prop="newDegree">
          <el-select
            v-model="productForm.newDegree"
            placeholder="请选择商品新旧程度"
          >
            <el-option label="全新" value="全新"></el-option>
            <el-option label="九成新" value="九成新"></el-option>
            <el-option label="八成新" value="八成新"></el-option>
            <el-option label="七成新" value="七成新"></el-option>
            <el-option label="六成新" value="六成新"></el-option>
            <el-option label="五成新及以下" value="五成新及以下"></el-option>
          </el-select>
        </el-form-item>
        
        <!-- 商品描述 -->
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="4"
            placeholder="请详细描述商品信息（不超过500字）"
            maxlength="500"
            show-word-limit
          ></el-input>
        </el-form-item>
        
        <!-- 商品图片 -->
        <el-form-item label="商品图片">
          <el-upload
            v-model:file-list="fileList"
            list-type="picture-card"
            :auto-upload="false"
            :limit="5"
            :on-exceed="handleExceed"
            accept="image/*"
          >
            <el-icon>
              <Plus />
            </el-icon>
            <template #tip>
              <div class="el-upload__tip">
                只能上传jpg/png文件，且不超过5MB，最多上传5张
              </div>
            </template>
          </el-upload>
        </el-form-item>
        
        <!-- 商品状态 -->
        <el-form-item label="商品状态" prop="status">
          <el-select v-model="productForm.status" placeholder="请选择商品状态">
            <el-option label="可交易" value="1"></el-option>
            <el-option label="已售出" value="2"></el-option>
          </el-select>
        </el-form-item>
        
        <!-- 操作按钮 -->
        <el-form-item>
          <el-button type="primary" @click="submitForm">更新商品</el-button>
          <el-button @click="resetForm">重置</el-button>
          <el-button type="info" @click="$router.back()">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import useProductStore from '../stores/product'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const router = useRouter()
const productStore = useProductStore()

// 数据
const productFormRef = ref(null)
const productForm = reactive({
  title: '',
  categoryId: '',
  customCategoryName: '',
  price: 0,
  description: '',
  status: '1',
  newDegree: ''
})

const fileList = ref([])
const categories = ref([])

// 验证规则
const rules = {
  title: [
    { required: true, message: '请输入商品标题', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择商品分类', trigger: 'change' }
  ],
  customCategoryName: [
    { required: true, message: '请输入自定义分类名称', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入商品价格', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' },
    { min: 1, max: 500, message: '长度在 1 到 500 个字符', trigger: 'blur' }
  ],
  newDegree: [
    { required: true, message: '请选择商品新旧程度', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择商品状态', trigger: 'change' }
  ]
}

// 方法
const handleCategoryChange = (value) => {
  if (value !== -1) {
    productForm.customCategoryName = ''
  }
}

const handleExceed = () => {
  ElMessage.warning('最多只能上传5张图片')
}

const submitForm = async () => {
  // 表单验证
  const valid = await productFormRef.value.validate()
  if (!valid) return
  
  try {
    // 获取token
    const token = localStorage.getItem('token')
    if (!token) {
      ElMessage.error('请先登录')
      router.push('/login')
      return
    }
    
    // 构造表单数据
    const formData = new FormData()
    formData.append('name', productForm.title)
    formData.append('categoryId', productForm.categoryId)
    if (productForm.categoryId === -1) {
      formData.append('customCategoryName', productForm.customCategoryName)
    }
    formData.append('price', productForm.price)
    formData.append('description', productForm.description)
    formData.append('newDegree', productForm.newDegree)
    formData.append('status', productForm.status)
    
    // 检查是否需要删除图片：如果fileList为空，说明用户删除了所有图片
    const hasNewImages = fileList.value.some(file => file.raw)
    if (fileList.value.length === 0) {
      // 如果没有图片，传递deleteImage参数
      formData.append('deleteImage', 'true')
    } else {
      // 添加图片文件（如果有新图片）
      fileList.value.forEach(file => {
        if (file.raw) {
          formData.append('imageFiles', file.raw)
        }
      })
    }
    
    // 调用store更新商品
    const success = await productStore.updateProduct(route.params.id, formData, token)
    if (success) {
      ElMessage.success('商品更新成功')
      router.push('/profile')
    } else {
      ElMessage.error('商品更新失败')
    }
  } catch (error) {
    console.error('更新商品失败:', error)
    ElMessage.error('更新商品失败: ' + (error.message || '未知错误'))
  }
}

const resetForm = () => {
  productFormRef.value.resetFields()
  fileList.value = []
}

// 加载商品详情
const loadProductDetail = async () => {
  try {
    const productId = route.params.id
    // 确保 productId 是数字类型
    const productIdNum = parseInt(productId)
    if (isNaN(productIdNum)) {
      throw new Error('无效的商品ID')
    }
    
    const product = await productStore.getProductById(productIdNum)
    
    if (product) {
      // 填充表单数据
      productForm.title = product.name || ''
      productForm.categoryId = product.categoryId || ''
      productForm.price = product.price || 0
      productForm.description = product.description || ''
      productForm.newDegree = product.newDegree || ''
      productForm.status = product.status ? product.status.toString() : '1'
      
      // 如果有图片，设置文件列表
        if (product.images && product.images.length > 0) {
          // 支持多张图片
          fileList.value = product.images.map((image, index) => ({
            name: `image_${index}`,
            url: image.startsWith('http') ? image : `http://localhost:5173/uploads${image}`
          }))
        } else if (product.image) {
          // 兼容单张图片
          fileList.value = [{
            name: product.image.split('/').pop(),
            url: product.image.startsWith('http') ? product.image : `http://localhost:5173/uploads${product.image}`
          }]
        }
    }
  } catch (error) {
    console.error('加载商品详情失败:', error)
    ElMessage.error('加载商品详情失败: ' + (error.message || '未知错误'))
  }
}

// 生命周期
onMounted(async () => {
  // 加载分类列表
  categories.value = await productStore.getCategories()
  
  // 加载商品详情
  await loadProductDetail()
})
</script>

<style scoped>
.edit-product {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}

.edit-card {
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.el-form {
  margin-top: 20px;
}

.el-form-item {
  margin-bottom: 25px;
}

.el-upload__tip {
  font-size: 12px;
  color: #606266;
  margin-top: 7px;
}
</style>