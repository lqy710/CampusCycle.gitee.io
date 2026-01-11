import { defineStore } from 'pinia'
import axios from 'axios'

// 创建产品状态管理
export const useProductStore = defineStore('product', {
  state: () => ({
    products: [],
    currentProduct: null,
    categories: [],
    searchResults: [],
    loading: false,
    error: null
  }),
  
  actions: {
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
        console.log('Calling axios.get with URL:', '/products', 'params:', params)
        const response = await axios.get('/products', {
          params
        })
        
        console.log('Store getProducts response type:', typeof response)
        console.log('Store getProducts response:', response)
        console.log('Store getProducts response structure:', JSON.stringify(response))
        
        // 处理响应数据（axios拦截器已经处理了响应，直接返回了数据）
        if (response) {
          console.log('Response has list property:', response.list !== undefined)
          console.log('Response list type:', typeof response.list)
          console.log('Response list length:', response.list ? response.list.length : 'undefined')
          console.log('Response is Array:', Array.isArray(response))
          
          // 检查数据是否直接是PageResult格式 (包含list属性)
          if (response.list) {
            // 数据直接包含list属性
            this.products = response.list
            console.log('Setting store products:', response.list)
            return response
          } else if (Array.isArray(response)) {
            // 数据直接是数组
            this.products = response
            console.log('Setting store products from array:', response)
            return { list: response, total: response.length }
          } else {
            // 数据是对象但没有 list 属性
            console.log('Response data structure:', JSON.stringify(response))
            this.products = []
            return { list: [], total: 0 }
          }
        }
        
        // 默认返回空列表
        console.log('Response is null or undefined, returning empty list')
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
        console.log('Store getProductById response:', response)
        
        // 处理响应数据（axios拦截器已经处理了响应，直接返回了数据）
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
        
        console.log('搜索API调用URL:', url)
        console.log('搜索API调用参数:', params)
        
        const response = await axios.get(url, {
          params
        })
        
        console.log('搜索API响应:', response)
        
        // 处理响应数据（axios拦截器已经处理了响应，直接返回了数据）
        if (response) {
          if (response.list) {
            // 数据直接包含list属性
            this.searchResults = response.list
            return response
          } else if (Array.isArray(response)) {
            // 数据直接是数组
            this.searchResults = response
            return { list: response, total: response.length }
          } else {
            // 数据是对象但没有 list 属性
            console.log('Response data structure:', JSON.stringify(response))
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
        console.log('Calling axios.get for categories with URL:', '/categories')
        const response = await axios.get('/categories')
        console.log('获取分类响应 type:', typeof response)
        console.log('获取分类响应:', response)
        console.log('获取分类响应 structure:', JSON.stringify(response))
        console.log('获取分类响应 is Array:', Array.isArray(response))
        
        // 处理响应数据（axios拦截器已经处理了响应，直接返回了数据）
        if (Array.isArray(response)) {
          console.log('分类响应是数组，长度:', response.length)
          this.categories = response
          return response
        } else if (response && Array.isArray(response.data)) {
          console.log('分类响应.data是数组，长度:', response.data.length)
          this.categories = response.data
          return response.data
        } else {
          console.log('分类响应不是数组，设置为空数组')
          this.categories = []
          return []
        }
      } catch (error) {
        console.error('获取分类列表失败:', error)
        console.error('错误详情:', error.response || error.message)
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
        
        return response.data.success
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
        console.log('发送给后端的productForm:', productForm)
        
        // 当使用FormData时，axios会自动设置Content-Type为multipart/form-data
        const response = await axios.post('/products', productForm, {
          headers: {
            // 不直接设置Content-Type，让axios自动添加边界
          }
        })
        
        console.log('createProduct raw response:', response)
        
        // 处理响应数据
        // 由于axios拦截器已经处理了ResponseResult，直接返回了ProductDTO
        let createdProduct = response
        
        if (createdProduct && createdProduct.id) {
          // 商品创建成功，添加到当前商品列表中
          this.products.unshift(createdProduct)
          console.log('Product created successfully, added to products list:', createdProduct)
          return createdProduct
        } else {
          console.error('Unexpected response format from createProduct:', response)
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
        
        console.log('Store getProductsByCategory response:', response)
        
        // 处理响应数据（axios拦截器已经处理了响应，直接返回了数据）
        if (response) {
          if (response.list) {
            // 数据直接包含list属性
            this.products = response.list
            return response
          } else if (Array.isArray(response)) {
            // 数据直接是数组
            this.products = response
            return { list: response, total: response.length }
          } else {
            // 数据是对象但没有 list 属性
            console.log('Response data structure:', JSON.stringify(response))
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
    // 直接调用API获取当前用户的产品，不需要先获取用户信息
    console.log('Calling API: /products/user with params:', { page, size })
    const response = await axios.get('/products/user', {
      params: { page, size }
    })
    console.log('User products API response:', response)
    console.log('Response type:', typeof response)
    
    // 处理响应数据
    let productList = []
    
    // 检查响应数据的各种可能格式
    if (!response) {
      console.error('Response is null or undefined')
    } else if (Array.isArray(response)) {
      // 格式1: 直接是商品数组
      productList = response
      console.log('Case 1: Response is direct array, length:', productList.length)
    } else if (response.list) {
      // 格式2: 直接是PageResult，包含list和total
      productList = response.list
      console.log('Case 2: Response is PageResult, list length:', productList.length)
    } else {
      // 格式3: 其他意外格式
      console.error('Case 3: Unexpected response format, response:', response)
    }
    
    // 更新store状态
    this.products = productList
    console.log('Final productList:', productList)
    
    // 返回商品列表，供组件使用
    return productList
  } catch (error) {
    this.error = error.message
    console.error('获取用户产品失败:', error)
    console.error('Error details:', error.response || error.message)
    if (error.response) {
      console.error('Error response data:', error.response.data)
      console.error('Error status:', error.response.status)
      console.error('Error headers:', error.response.headers)
      console.error('Error URL:', error.config.url)
    }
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
        
        // 从本地状态中移除该产品
        this.products = this.products.filter(product => product.id !== productId)
        
        // 由于axios拦截器已经处理了响应，直接返回response
        return response
      } catch (error) {
        this.error = error.message
        console.error('删除产品失败:', error)
        console.error('错误详情:', error.response?.data || error)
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
        // 使用 FormData 格式发送数据
        const config = {
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'multipart/form-data'
          }
        };
        
        const response = await axios.put(`/products/${productId}`, productForm, config);
        
        // 更新本地状态中的产品
        // 由于axios拦截器已经处理了ResponseResult，直接返回了ProductDTO
        const updatedProduct = response;
        const index = this.products.findIndex(product => product.id === productId);
        if (index !== -1) {
          this.products[index] = updatedProduct;
        }
        
        // 同时更新 currentProduct
        if (this.currentProduct && this.currentProduct.id === productId) {
          this.currentProduct = updatedProduct;
        }
        
        return true;
      } catch (error) {
        this.error = error.message;
        console.error('更新产品失败:', error);
        console.error('错误详情:', error.response?.data || error);
        throw error;
      } finally {
        this.loading = false;
      }
    },
    
    // 获取商品定价推荐
    async getPriceSuggestion(productId) {
      try {
        const response = await axios.get(`/pricing/suggest/${productId}`);
        console.log('获取定价推荐响应:', response);
        return response;
      } catch (error) {
        console.error('获取定价推荐失败:', error);
        return null;
      }
    }
  }
})

export default useProductStore