<template>
  <div class="filter-page">
    <el-container>
      <el-header class="page-header">
        <h2>商品筛选</h2>
        <p>根据您的需求筛选商品</p>
      </el-header>
      
      <el-container>
        <!-- 左侧筛选面板 -->
        <el-aside width="280px" class="filter-panel-container">
          <FilterPanel />
        </el-aside>
        
        <!-- 右侧商品列表 -->
        <el-main class="product-list-container">
          <ProductList />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useProductStore } from '../stores/product'
import FilterPanel from '../components/FilterPanel.vue'
import ProductList from '../components/ProductList.vue'

const productStore = useProductStore()

// 页面加载时执行初始筛选
onMounted(async () => {
  // 从本地存储加载筛选参数
  productStore.loadFilterParamsFromStorage()
  // 执行筛选
  await productStore.loadFilteredProducts()
})
</script>

<style scoped>
.filter-page {
  min-height: 100vh;
  background-color: #f0f2f5;
}

.page-header {
  background-color: #ffffff;
  padding: 30px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 10px 0;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.page-header p {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.filter-panel-container {
  padding: 0 10px 20px 20px;
}

.product-list-container {
  padding: 0 20px 20px 10px;
}

/* 响应式调整 */
@media (max-width: 1024px) {
  .filter-panel-container {
    width: 240px;
  }
}

@media (max-width: 768px) {
  .el-container {
    flex-direction: column;
  }
  
  .filter-panel-container {
    width: 100%;
    padding: 0 20px 10px 20px;
  }
  
  .product-list-container {
    padding: 0 20px 20px 20px;
  }
}
</style>
