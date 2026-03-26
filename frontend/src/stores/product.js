import { defineStore } from 'pinia'
import axios from 'axios'

// 创建产品状态管理
export const useProductStore = defineStore('product', {
  state: () => ({
    products: [],
    currentProduct: null,
    categories: [],
    searchResults: [],
    filterResults: [],
    filterParams: {
      categoryId: null,
      minPrice: null,
      maxPrice: null,
      campusId: null,
      transactionMethod: null,
      newDegree: null,
      brand: null,
      sellerType: null,
      sortBy: 'latest',
      status: null,
      page: 1,
      size: 10
    },
    loading: false,
    error: null
  }),
  
  actions: {
    // 从本地存储加载筛选参数
    loadFilterParamsFromStorage() {
      try {
        const savedParams = localStorage.getItem('filterParams')
        if (savedParams) {
          const parsedParams = JSON.parse(savedParams)
          this.filterParams = { ...this.filterParams, ...parsedParams }
        }
      } catch (error) {
        console.error('从本地存储加载筛选参数失败:', error)
      }
    },
    
    // 保存筛选参数到本地存储
    saveFilterParamsToStorage() {
      try {
        localStorage.setItem('filterParams', JSON.stringify(this.filterParams))
      } catch (error) {
        console.error('保存筛选参数到本地存储失败:', error)
      }
    },
    
    // 获取所有产品
    async getProducts(page = 1, size = 10, minPrice = null, maxPrice = null, sortBy = 'default', statusList = []) {
      this.loading = true
      this.error = null
      
      try {
        const params = { page, size }
        if (minPrice !== null && minPrice !== '') {
          params.minPrice = minPrice
        }
        if (maxPrice !== null && maxPrice !== '') {
          params.maxPrice = maxPrice
        }
        if (sortBy && sortBy !== 'default') {
          params.sortBy = sortBy
        }
        // 添加状态列表参数
        if (statusList && statusList.length > 0) {
          params.status = statusList.join(',')
        }
        const response = await axios.get('/products', {
          params
        })

        if (response) {
          if (response.list) {
            this.products = response.list
            return response
          } else if (Array.isArray(response)) {
            this.products = response
            return { list: response, total: response.length }
          } else {
            this.products = []
            return { list: [], total: 0 }
          }
        }

        this.products = []
        return { list: [], total: 0 }
      } catch (error) {
        this.error = error.message
        console.error('获取产品列表失败:', error)
        this.products = []
        return { list: [], total: 0 }
      } finally {
        this.loading = false
      }
    },
    
    // 根据ID获取产品详情
    async getProductById(id) {
      this.loading = true
      this.error = null
      
      try {
        const response = await axios.get(`/products/${id}`)

        if (response) {
          this.currentProduct = response
          return response
        } else {
          this.currentProduct = null
          return null
        }
      } catch (error) {
        this.error = error.message
        console.error('获取产品详情失败:', error)
        this.currentProduct = null
        return null
      } finally {
        this.loading = false
      }
    },
    
    // 搜索产品
    async searchProducts(keyword, categoryId = null, page = 1, size = 10) {
      this.loading = true
      this.error = null
      
      try {
        let url = '/search'
        const params = { keyword, page: page - 1, size }
        
        if (categoryId) {
          url = `/search/category/${categoryId}`
        }

        const response = await axios.get(url, {
          params
        })

        if (response) {
          if (response.list) {
            this.searchResults = response.list
            return response
          } else if (Array.isArray(response)) {
            this.searchResults = response
            return { list: response, total: response.length }
          } else {
            this.searchResults = []
            return { list: [], total: 0 }
          }
        }

        this.searchResults = []
        return { list: [], total: 0 }
      } catch (error) {
        this.error = error.message
        console.error('搜索产品失败:', error)
        this.searchResults = []
        return { list: [], total: 0 }
      } finally {
        this.loading = false
      }
    },
    
    // 获取分类列表
    async getCategories() {
      try {
        const response = await axios.get('/categories')

        if (Array.isArray(response)) {
          this.categories = response
          return response
        } else if (response && Array.isArray(response.data)) {
          this.categories = response.data
          return response.data
        } else {
          this.categories = []
          return []
        }
      } catch (error) {
        console.error('获取分类列表失败:', error)
        this.categories = []
        return []
      }
    },
    
    // 发布产品
    async publishProduct(productForm, token) {
      this.loading = true
      this.error = null
      
      try {
        const response = await axios.post('/products', productForm, {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'multipart/form-data'
          }
        })
        
        return response.success
      } catch (error) {
        this.error = error.message
        console.error('发布产品失败:', error)
        return false
      } finally {
        this.loading = false
      }
    },
    
    // 创建产品（支持文件上传）
    async createProduct(productForm) {
      this.loading = true
      this.error = null

      try {
        const response = await axios.post('/products', productForm, {
          headers: {
          }
        })

        let createdProduct = response

        if (createdProduct && createdProduct.id) {
          this.products.unshift(createdProduct)
          return createdProduct
        } else {
          throw new Error('商品创建失败，响应格式不正确')
        }
      } catch (error) {
        this.error = error.message
        console.error('创建产品失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 根据分类获取产品
    async getProductsByCategory(categoryId, page = 1, size = 10, minPrice = null, maxPrice = null, sortBy = 'default', statusList = []) {
      this.loading = true
      this.error = null
      
      try {
        const params = { page, size }
        if (minPrice !== null && minPrice !== '') {
          params.minPrice = minPrice
        }
        if (maxPrice !== null && maxPrice !== '') {
          params.maxPrice = maxPrice
        }
        if (sortBy && sortBy !== 'default') {
          params.sortBy = sortBy
        }
        // 添加状态列表参数
        if (statusList && statusList.length > 0) {
          params.status = statusList.join(',')
        }
        const response = await axios.get(`/products/category/${categoryId}`, {
          params
        })

        if (response) {
          if (response.list) {
            this.products = response.list
            return response
          } else if (Array.isArray(response)) {
            this.products = response
            return { list: response, total: response.length }
          } else {
            this.products = []
            return { list: [], total: 0 }
          }
        }

        this.products = []
        return { list: [], total: 0 }
      } catch (error) {
        this.error = error.message
        console.error('根据分类获取产品失败:', error)
        this.products = []
        return { list: [], total: 0 }
      } finally {
        this.loading = false
      }
    },
    
    // 获取当前用户的产品
async getUserProducts(page = 1, size = 10) {
  this.loading = true
  this.error = null

  try {
    const response = await axios.get('/products/user', {
      params: { page, size }
    })

    let productList = []

    if (!response) {
      productList = []
    } else if (Array.isArray(response)) {
      productList = response
    } else if (response.list) {
      productList = response.list
    } else {
      productList = []
    }

    this.products = productList

    return productList
  } catch (error) {
    this.error = error.message
    console.error('获取用户产品失败:', error)
    return []
  } finally {
    this.loading = false
  }
},

    // 删除产品
    async deleteProduct(productId, token) {
      this.loading = true
      this.error = null

      try {
        const response = await axios.delete(`/products/${productId}`, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        })

        this.products = this.products.filter(product => product.id !== productId)

        return response
      } catch (error) {
        this.error = error.message
        console.error('删除产品失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },

    // 更新产品
    async updateProduct(productId, productForm, token) {
      this.loading = true
      this.error = null

      try {
        const config = {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'multipart/form-data'
          }
        }

        const response = await axios.put(`/products/${productId}`, productForm, config)

        const updatedProduct = response
        const index = this.products.findIndex(product => product.id === productId)
        if (index !== -1) {
          this.products[index] = updatedProduct
        }

        if (this.currentProduct && this.currentProduct.id === productId) {
          this.currentProduct = updatedProduct
        }

        return true
      } catch (error) {
        this.error = error.message
        console.error('更新产品失败:', error)
        throw error
      } finally {
        this.loading = false
      }
    },
    
    // 获取商品定价推荐
    async getPriceSuggestion(productId) {
      try {
        const response = await axios.get(`/pricing/suggest/${productId}`)
        return response
      } catch (error) {
        console.error('获取定价推荐失败:', error)
        return null
      }
    },
    
    // 获取搜索建议
    async getSearchSuggestions(keyword) {
      try {
        const response = await axios.get('/search/suggestions', { 
          params: { keyword, limit: 10 } 
        });
        return response || [];
      } catch (error) {
        console.error('获取搜索建议失败:', error);
        return [];
      }
    },
    
    // 设置筛选参数
    setFilterParams(params) {
      this.filterParams = { ...this.filterParams, ...params };
      this.saveFilterParamsToStorage();
    },
    
    // 重置筛选参数
    resetFilterParams() {
      this.filterParams = {
        categoryId: null,
        minPrice: null,
        maxPrice: null,
        campusId: null,
        transactionMethod: null,
        newDegree: null,
        brand: null,
        sellerType: null,
        sortBy: 'latest',
        status: null,
        page: 1,
        size: 10
      };
      this.saveFilterParamsToStorage();
    },
    
    // 执行商品筛选
    async filterProducts(params = {}) {
      this.loading = true
      this.error = null

      try {
        const filterParams = { ...this.filterParams, ...params }

        const response = await axios.get('/products/filter', {
          params: {
            categoryId: filterParams.categoryId,
            page: filterParams.page || 1,
            size: filterParams.size || 10,
            minPrice: filterParams.minPrice,
            maxPrice: filterParams.maxPrice,
            campusId: filterParams.campusId,
            transactionMethod: filterParams.transactionMethod,
            newDegree: filterParams.newDegree,
            brand: filterParams.brand,
            sellerType: filterParams.sellerType,
            sortBy: filterParams.sortBy || 'latest',
            status: filterParams.status
          }
        })

        if (response) {
          if (response.list) {
            this.filterResults = response.list
            return response
          } else if (Array.isArray(response)) {
            this.filterResults = response
            return { list: response, total: response.length }
          } else {
            this.filterResults = []
            return { list: [], total: 0 }
          }
        }

        this.filterResults = []
        return { list: [], total: 0 }
      } catch (error) {
        this.error = error.message
        console.error('筛选商品失败:', error)
        this.filterResults = []
        return { list: [], total: 0 }
      } finally {
        this.loading = false
      }
    },
    
    // 加载筛选结果
    async loadFilteredProducts() {
      return this.filterProducts(this.filterParams);
    }
  }
})

export default useProductStore