import { defineStore } from 'pinia'
import favoriteApi from '../api/favorite'

export const useFavoriteStore = defineStore('favorite', {
  state: () => ({
    favoriteProductIds: [],
    favorites: [],
    loading: false,
    error: null
  }),
  
  getters: {
    isFavorited: (state) => (productId) => {
      // 确保类型一致，将productId转换为数字进行比较
      const numProductId = Number(productId)
      return state.favoriteProductIds.includes(numProductId)
    },
    favoriteCount: (state) => {
      return state.favoriteProductIds.length
    }
  },
  
  actions: {
    // 初始化收藏状态
    async initFavorites() {
      try {
        this.loading = true
        const response = await favoriteApi.getFavoriteProductIds()
        if (response && Array.isArray(response)) {
          this.favoriteProductIds = response
        } else if (response && response.data) {
          this.favoriteProductIds = response.data
        }
      } catch (error) {
        this.error = '获取收藏状态失败'
        console.error('获取收藏状态失败:', error)
      } finally {
        this.loading = false
      }
    },
    
    // 添加收藏
    async addFavorite(productId) {
      try {
        this.loading = true
        const numProductId = Number(productId)
        await favoriteApi.addFavorite(numProductId)
        if (!this.favoriteProductIds.includes(numProductId)) {
          this.favoriteProductIds.push(numProductId)
        }
        return true
      } catch (error) {
        this.error = error.response?.data?.message || '添加收藏失败'
        console.error('添加收藏失败:', error)
        return false
      } finally {
        this.loading = false
      }
    },
    
    // 取消收藏
    async removeFavorite(productId) {
      try {
        this.loading = true
        const numProductId = Number(productId)
        await favoriteApi.removeFavorite(numProductId)
        this.favoriteProductIds = this.favoriteProductIds.filter(id => id !== numProductId)
        return true
      } catch (error) {
        this.error = error.response?.data?.message || '取消收藏失败'
        console.error('取消收藏失败:', error)
        return false
      } finally {
        this.loading = false
      }
    },
    
    // 切换收藏状态
    async toggleFavorite(productId) {
      if (this.isFavorited(productId)) {
        return await this.removeFavorite(productId)
      } else {
        return await this.addFavorite(productId)
      }
    },
    
    // 获取收藏列表
    async fetchFavorites() {
      try {
        this.loading = true
        const response = await favoriteApi.getFavorites()
        if (response && Array.isArray(response)) {
          this.favorites = response
        } else if (response && response.data) {
          this.favorites = response.data
        }
        return this.favorites
      } catch (error) {
        this.error = '获取收藏列表失败'
        console.error('获取收藏列表失败:', error)
        return []
      } finally {
        this.loading = false
      }
    },
    
    // 清空收藏状态（登出时使用）
    clearFavorites() {
      this.favoriteProductIds = []
      this.favorites = []
      this.error = null
    }
  }
})
