import { defineStore } from 'pinia'
import { ref } from 'vue'
import { get, post, del } from '../utils/request'

export const useFavoriteStore = defineStore('favorite', () => {
  const favorites = ref(new Set())
  const loading = ref(false)

  // 初始化收藏列表
  const initFavorites = async () => {
    loading.value = true
    try {
      const data = await get('/favorites')
      if (Array.isArray(data)) {
        favorites.value = new Set(data.map(item => item.productId || item.id))
      } else if (data && Array.isArray(data.list)) {
        favorites.value = new Set(data.list.map(item => item.productId || item.id))
      }
    } catch (error) {
      console.error('初始化收藏列表失败:', error)
      favorites.value = new Set()
    } finally {
      loading.value = false
    }
  }

  // 检查是否已收藏
  const isFavorited = (productId) => {
    return favorites.value.has(productId)
  }

  // 切换收藏状态
  const toggleFavorite = async (productId) => {
    try {
      if (favorites.value.has(productId)) {
        // 取消收藏
        await del(`/favorites/products/${productId}`)
        favorites.value.delete(productId)
      } else {
        // 添加收藏
        await post(`/favorites/products/${productId}`)
        favorites.value.add(productId)
      }
      return true
    } catch (error) {
      console.error('切换收藏状态失败:', error)
      throw error
    }
  }

  // 获取收藏列表
  const getFavorites = async () => {
    loading.value = true
    try {
      const data = await get('/favorites')
      return Array.isArray(data) ? data : (data?.list || [])
    } catch (error) {
      console.error('获取收藏列表失败:', error)
      return []
    } finally {
      loading.value = false
    }
  }

  return {
    favorites,
    loading,
    initFavorites,
    isFavorited,
    toggleFavorite,
    getFavorites
  }
})