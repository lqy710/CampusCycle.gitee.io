<template>
  <div class="filter-panel">
    <div class="filter-header">
      <h3>筛选条件</h3>
      <el-button type="text" size="small" @click="resetFilters">重置</el-button>
    </div>
    
    <!-- 分类筛选 -->
    <div class="filter-section">
      <h4>商品分类</h4>
      <el-tree
        :data="categories"
        :props="categoryProps"
        node-key="id"
        @node-click="handleCategoryClick"
        :default-expanded-keys="[activeCategoryId]"
        :highlight-current="true"
      />
    </div>
    
    <!-- 价格区间筛选 -->
    <div class="filter-section">
      <h4>价格区间</h4>
      <el-slider
        v-model="priceRange"
        range
        :min="0"
        :max="5000"
        :step="50"
        @change="handlePriceChange"
      />
      <div class="price-inputs">
        <el-input-number
          v-model="filterParams.minPrice"
          :min="0"
          :max="5000"
          @change="handlePriceInputChange"
        />
        <span>-</span>
        <el-input-number
          v-model="filterParams.maxPrice"
          :min="0"
          :max="5000"
          @change="handlePriceInputChange"
        />
      </div>
    </div>
    
    <!-- 校区筛选 -->
    <div class="filter-section">
      <h4>校区</h4>
      <el-checkbox-group v-model="selectedCampusId" @change="handleCampusChange">
        <el-checkbox
          v-for="campus in campuses"
          :key="campus.id"
          :label="campus.id"
        >
          {{ campus.name }}
        </el-checkbox>
      </el-checkbox-group>
    </div>
    
    <!-- 交易方式筛选 -->
    <div class="filter-section">
      <h4>交易方式</h4>
      <el-checkbox-group v-model="selectedTransactionMethods" @change="handleTransactionMethodChange">
        <el-checkbox label="当面交易">当面交易</el-checkbox>
        <el-checkbox label="快递配送">快递配送</el-checkbox>
      </el-checkbox-group>
    </div>
    
    <!-- 商品成色筛选 -->
    <div class="filter-section">
      <h4>商品成色</h4>
      <el-checkbox-group v-model="selectedNewDegrees" @change="handleNewDegreeChange">
        <el-checkbox label="全新">全新</el-checkbox>
        <el-checkbox label="九成新">九成新</el-checkbox>
        <el-checkbox label="八成新">八成新</el-checkbox>
        <el-checkbox label="七成新">七成新</el-checkbox>
        <el-checkbox label="六成新">六成新</el-checkbox>
        <el-checkbox label="五成新及以下">五成新及以下</el-checkbox>
      </el-checkbox-group>
    </div>
    
    <!-- 品牌筛选 -->
    <div class="filter-section">
      <h4>品牌</h4>
      <el-checkbox-group v-model="selectedBrands" @change="handleBrandChange">
        <el-checkbox label="Nike">Nike</el-checkbox>
        <el-checkbox label="Adidas">Adidas</el-checkbox>
        <el-checkbox label="Apple">Apple</el-checkbox>
        <el-checkbox label="Xiaomi">Xiaomi</el-checkbox>
        <el-checkbox label="Huawei">Huawei</el-checkbox>
      </el-checkbox-group>
    </div>
    
    <!-- 卖家类型筛选 -->
    <div class="filter-section">
      <h4>卖家类型</h4>
      <el-checkbox-group v-model="selectedSellerTypes" @change="handleSellerTypeChange">
        <el-checkbox label="个人卖家">个人卖家</el-checkbox>
        <el-checkbox label="商家卖家">商家卖家</el-checkbox>
      </el-checkbox-group>
    </div>
    
    <!-- 排序方式 -->
    <div class="filter-section">
      <h4>排序方式</h4>
      <el-radio-group v-model="filterParams.sortBy" @change="handleSortChange">
        <el-radio label="latest">最新发布</el-radio>
        <el-radio label="price_asc">价格从低到高</el-radio>
        <el-radio label="price_desc">价格从高到低</el-radio>
      </el-radio-group>
    </div>
    
    <!-- 筛选按钮 -->
    <div class="filter-footer">
      <el-button type="primary" @click="applyFilters" :loading="loading">
        应用筛选
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useProductStore } from '../stores/product'
import campusApi from '../api/campus'
import axios from 'axios'

const productStore = useProductStore()

const categories = ref([])
const campuses = ref([])
const priceRange = ref([0, 5000])
const selectedCampusId = ref([])
const selectedTransactionMethods = ref([])
const selectedNewDegrees = ref([])
const selectedBrands = ref([])
const selectedSellerTypes = ref([])
const loading = ref(false)

const filterParams = computed({
  get: () => productStore.filterParams,
  set: (value) => productStore.setFilterParams(value)
})

const activeCategoryId = computed(() => filterParams.value.categoryId || null)

const categoryProps = {
  children: 'children',
  label: 'name'
}

const loadCategories = async () => {
  try {
    const response = await axios.get('/categories/all')
    if (response && Array.isArray(response)) {
      categories.value = response
    } else {
      categories.value = []
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    categories.value = []
  }
}

const loadCampuses = async () => {
  try {
    const response = await campusApi.getAllCampuses()
    campuses.value = response || []
  } catch (error) {
    console.error('加载校区失败:', error)
    campuses.value = [
      { id: 1, name: '主校区' },
      { id: 2, name: '东校区' },
      { id: 3, name: '西校区' },
      { id: 4, name: '北校区' }
    ]
  }
}

const handleCategoryClick = (category) => {
  filterParams.value.categoryId = category.id
  applyFilters()
}

const handlePriceChange = (val) => {
  filterParams.value.minPrice = val[0]
  filterParams.value.maxPrice = val[1]
  applyFilters()
}

const handlePriceInputChange = () => {
  priceRange.value = [filterParams.value.minPrice || 0, filterParams.value.maxPrice || 5000]
  applyFilters()
}

const handleCampusChange = (val) => {
  filterParams.value.campusId = val.length > 0 ? val[0] : null
  applyFilters()
}

const handleTransactionMethodChange = (val) => {
  filterParams.value.transactionMethod = val.length > 0 ? val[0] : null
  applyFilters()
}

const handleNewDegreeChange = (val) => {
  filterParams.value.newDegree = val.length > 0 ? val[0] : null
  applyFilters()
}

const handleBrandChange = (val) => {
  filterParams.value.brand = val.length > 0 ? val[0] : null
  applyFilters()
}

const handleSellerTypeChange = (val) => {
  filterParams.value.sellerType = val.length > 0 ? val[0] : null
  applyFilters()
}

const handleSortChange = () => {
  applyFilters()
}

const applyFilters = async () => {
  loading.value = true
  try {
    await productStore.filterProducts()
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  productStore.resetFilterParams()
  priceRange.value = [0, 5000]
  selectedCampusId.value = []
  selectedTransactionMethods.value = []
  selectedNewDegrees.value = []
  selectedBrands.value = []
  selectedSellerTypes.value = []
  applyFilters()
}

onMounted(async () => {
  await Promise.all([
    loadCategories(),
    loadCampuses()
  ])
})

watch(
  () => [filterParams.value.minPrice, filterParams.value.maxPrice],
  ([min, max]) => {
    priceRange.value = [min || 0, max || 5000]
  },
  { deep: true }
)
</script>

<style scoped>
.filter-panel {
  background-color: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e7ed;
}

.filter-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.filter-section {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.filter-section:last-child {
  border-bottom: none;
}

.filter-section h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.price-inputs {
  display: flex;
  align-items: center;
  margin-top: 10px;
}

.price-inputs el-input-number {
  width: 80px;
}

.price-inputs span {
  margin: 0 10px;
}

.filter-footer {
  margin-top: 20px;
  text-align: center;
}

:deep(.el-tree-node__content) {
  height: 32px;
}

:deep(.el-tree-node.is-current > .el-tree-node__content) {
  background-color: #ecf5ff;
  color: #409eff;
}

:deep(.el-slider__runway) {
  height: 6px;
}

:deep(.el-slider__bar) {
  background-color: #409eff;
}

:deep(.el-slider__button) {
  border-color: #409eff;
}

:deep(.el-checkbox) {
  display: block;
  margin-bottom: 8px;
}

:deep(.el-radio) {
  display: block;
  margin-bottom: 8px;
}
</style>
