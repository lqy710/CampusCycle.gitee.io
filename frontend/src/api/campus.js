import axios from 'axios'

// 校区相关API
export default {
  // 获取所有校区
  getAllCampuses: () => {
    return axios.get('/campuses')
  },
  
  // 根据ID获取校区
  getCampusById: (id) => {
    return axios.get(`/campuses/${id}`)
  }
}
