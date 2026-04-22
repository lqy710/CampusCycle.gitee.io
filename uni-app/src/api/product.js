import { get, post, put, del } from '../utils/request'

const BASE_URL = 'http://localhost:8083/api'

// 获取所有商品（分页）
export const getAllProducts = (page = 1, size = 10, sortBy = 'latest') => {
  return get('/products/all', { page, size, sortBy })
}

// 获取商品（分页）
export const getProducts = (page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
  return get('/products', { page, size, minPrice, maxPrice, sortBy, status })
}

// 获取当前登录用户的商品（分页）
export const getCurrentUserProducts = (page = 1, size = 10, sortBy = 'latest') => {
  return get('/products/user', { page, size, sortBy })
}

// 根据分类获取商品（分页）
export const getProductsByCategory = (categoryId, page = 1, size = 10, minPrice, maxPrice, sortBy = 'latest', status) => {
  return get(`/products/category/${categoryId}`, { page, size, minPrice, maxPrice, sortBy, status })
}

// 多维度商品筛选（分页）
export const filterProducts = (params) => {
  return get('/products/filter', {
    categoryId: params.categoryId,
    page: params.page || 1,
    size: params.size || 10,
    minPrice: params.minPrice,
    maxPrice: params.maxPrice,
    campusId: params.campusId,
    transactionMethod: params.transactionMethod,
    newDegree: params.newDegree,
    brand: params.brand,
    sellerType: params.sellerType,
    sortBy: params.sortBy || 'latest',
    status: params.status
  })
}

// 根据ID获取商品
export const getProductById = (id) => {
  return get(`/products/${id}`)
}

// 搜索商品
export const searchProducts = (keyword, page = 1, size = 10, sortBy = 'latest') => {
  return get('/products/search', { keyword, page, size, sortBy })
}

// 创建商品（使用 uni.uploadFile 上传）
export const createProduct = (data) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    const formData = {}
    
    // 添加普通字段
    if (data.name) formData.name = data.name
    if (data.description) formData.description = data.description
    if (data.price) formData.price = data.price
    if (data.categoryId) formData.categoryId = data.categoryId
    if (data.newDegree) formData.newDegree = data.newDegree
    if (data.originalPrice != null) formData.originalPrice = data.originalPrice
    if (data.campusId) formData.campusId = data.campusId
    
    // 如果有本地图片文件，使用 uni.uploadFile
    if (data.imageFiles && data.imageFiles.length > 0 && data.imageFiles[0].raw) {
      // 构建上传配置
      const uploadTask = uni.uploadFile({
        url: `${BASE_URL}/products`,
        filePath: data.imageFiles[0].raw,
        name: 'imageFiles',
        formData: formData,
        header: {
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (uploadRes) => {
          try {
            const response = JSON.parse(uploadRes.data);
            if (response.code === 200 || response.code === 0) {
              resolve(response.data);
            } else {
              reject(new Error(response.message || '发布商品失败'));
            }
          } catch (e) {
            reject(new Error('解析响应失败'));
          }
        },
        fail: (err) => {
          reject(err);
        }
      });
    } else {
      // 没有本地文件，直接使用普通 post
      post('/products', formData).then(resolve).catch(reject);
    }
  });
};

// 更新商品
export const updateProduct = (id, data) => {
  return put(`/products/${id}`, data);
};

// 删除商品
export const deleteProduct = (id) => {
  return del(`/products/${id}`);
};

// 识别商品图片（使用 uni.uploadFile）
export const recognizeProductImage = (filePath) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token');
    
    uni.uploadFile({
      url: `${BASE_URL}/products/recognize-image`,
      filePath: filePath,
      name: 'imageFile',
      header: {
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (uploadRes) => {
        try {
          const response = JSON.parse(uploadRes.data);
          if (response.code === 200 || response.code === 0) {
            resolve(response.data);
          } else {
            reject(new Error(response.message || '识别失败'));
          }
        } catch (e) {
          reject(new Error('解析响应失败'));
        }
      },
      fail: (err) => {
        reject(err);
      }
    });
  });
};

// 识别商品（兼容旧的调用方式）
export const recognizeProduct = (data) => {
  if (data && data.raw) {
    return recognizeProductImage(data.raw);
  } else if (data && data.url) {
    // 如果已经是上传过的图片，直接使用URL调用
    return new Promise((resolve, reject) => {
      const token = uni.getStorageSync('token');
      
      // 使用uni.uploadFile，通过formData传递imageUrl
      // 我们需要一个临时文件，所以先尝试用已有的第一张图片
      uni.uploadFile({
        url: `${BASE_URL}/products/recognize-image`,
        filePath: data.url, // 可以是任何路径，主要是通过formData传递imageUrl
        name: 'imageFile',
        formData: {
          imageUrl: data.url
        },
        header: {
          'Authorization': token ? `Bearer ${token}` : ''
        },
        success: (uploadRes) => {
          try {
            const response = JSON.parse(uploadRes.data);
            if (response.code === 200 || response.code === 0) {
              resolve(response.data);
            } else {
              reject(new Error(response.message || '识别失败'));
            }
          } catch (e) {
            reject(new Error('解析响应失败'));
          }
        },
        fail: (err) => {
          reject(err);
        }
      });
    });
  }
  return recognizeProductImage(data);
};

// 生成商品描述
export const generateProductDescription = (category, condition, basicDesc) => { 
  return get('/products/generate-description', { category, condition, basicDesc });
};

// 获取热门商品
export const getHotProducts = (limit = 12) => {
  return get('/recommend/hot', { limit });
};

// 获取分类列表
export const getCategories = () => {
  return get('/categories');
};

// 获取价格推荐
export const getPriceSuggestion = (productId) => {
  return get(`/products/${productId}/price-suggestion`);
};

// 创建分类
export const createCategory = (categoryData) => {
  return post('/categories', categoryData);
};

// AI优化描述
export const optimizeDescription = (data) => {
  return post('/products/optimize-description', data);
};

export default {
  getAllProducts,
  getProducts,
  getCurrentUserProducts,
  getProductsByCategory,
  filterProducts,
  getProductById,
  searchProducts,
  createProduct,
  updateProduct,
  deleteProduct,
  recognizeProductImage,
  generateProductDescription,
  getHotProducts,
  getCategories,
  getPriceSuggestion,
  createCategory,
  optimizeDescription,
  recognizeProduct
};
