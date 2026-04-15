import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as productApi from '../api/product'

export const useProductStore = defineStore('product', () => {
  // 状态
  const products = ref([])
  const hotProducts = ref([])
  const categories = ref([])
  const total = ref(0)
  const loading = ref(false)
  
  // 获取商品列表
  const getProducts = async (page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
    loading.value = true
    try {
      const res = await productApi.getProducts(page, size, minPrice, maxPrice, sortBy, status)
      products.value = res.list || []
      total.value = res.total || 0
      return res
    } catch (error) {
      console.error('获取商品列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 根据分类获取商品
  const getProductsByCategory = async (categoryId, page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
    loading.value = true
    try {
      const res = await productApi.getProductsByCategory(categoryId, page, size, minPrice, maxPrice, sortBy, status)
      products.value = res.list || []
      total.value = res.total || 0
      return res
    } catch (error) {
      console.error('获取分类商品失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  // 获取热门商品
  const loadHotProducts = async (limit = 12) => {
    try {
      const res = await productApi.getHotProducts(limit)
      hotProducts.value = Array.isArray(res) ? res : (res.list || [])
      return hotProducts.value
    } catch (error) {
      console.error('获取热门商品失败:', error)
      hotProducts.value = []
      return []
    }
  }
  
  // 获取分类列表
  const getCategories = async () => {
    try {
      const res = await productApi.getCategories()
      categories.value = Array.isArray(res) ? res : (res.list || [])
      return categories.value
    } catch (error) {
      console.error('获取分类列表失败:', error)
      categories.value = []
      return []
    }
  }
  
  // 搜索商品
  const searchProducts = async (keyword, page = 1, size = 10, sortBy = 'latest') => {
    loading.value = true
    try {
      const res = await productApi.searchProducts(keyword, page, size, sortBy)
      products.value = res.list || []
      total.value = res.total || 0
      return res
    } catch (error) {
      console.error('搜索商品失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }
  
  return {
    products,
    hotProducts,
    categories,
    total,
    loading,
    getProducts,
    getProductsByCategory,
    loadHotProducts,
    getCategories,
    searchProducts
  }
})