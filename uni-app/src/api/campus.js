import { get, post, put, del } from '../utils/request'

// 获取所有校园
export const getAllCampuses = () => {
  return get('/campuses')
}

// 获取校园详情
export const getCampusById = (id) => {
  return get(`/campuses/${id}`)
}

// 创建校园
export const createCampus = (campusData) => {
  return post('/campuses', campusData)
}

// 更新校园信息
export const updateCampus = (id, campusData) => {
  return put(`/campuses/${id}`, campusData)
}

// 删除校园
export const deleteCampus = (id) => {
  return del(`/campuses/${id}`)
}

// 获取当前用户所在校园
export const getCurrentCampus = () => {
  return get('/campuses/current')
}

// 切换用户校园
export const switchCampus = (campusId) => {
  return post('/campuses/switch', { campusId })
}

// 活动相关API
export const getActivities = (params) => {
  return get('/activities', params)
}

export const getActivityById = (id) => {
  return get(`/activities/${id}`)
}

export const participateActivity = (id) => {
  return post(`/activities/${id}/participate`)
}

export const cancelParticipation = (id) => {
  return post(`/activities/${id}/cancel-participation`)
}

export const checkParticipation = (id) => {
  return get(`/activities/${id}/check-participation`)
}

export const getUpcomingActivities = () => {
  return get('/activities/upcoming/list')
}

export const getOngoingActivities = () => {
  return get('/activities/ongoing/list')
}

export const getEndedActivities = () => {
  return get('/activities/ended/list')
}

export const getPopularActivities = (limit = 10) => {
  return get('/activities/popular/list', { limit })
}

export const getLatestActivities = (limit = 10) => {
  return get('/activities/latest/list', { limit })
}

export const searchActivities = (keyword) => {
  return get('/activities/search', { keyword })
}

// 获取用户参与的活动
export const getUserParticipatedActivities = () => {
  return get('/activities/user/participated')
}

// 活动商品相关API
export const getActivityProducts = (activityId) => {
  return get(`/activities/${activityId}/products`)
}

// 活动评论相关API
export const getActivityComments = (activityId, params) => {
  return get(`/activities/${activityId}/comments`, params)
}

export const addActivityComment = (activityId, content) => {
  return post(`/activities/${activityId}/comments`, { content })
}

export const likeActivityComment = (commentId) => {
  return post(`/comments/${commentId}/like`)
}

export const unlikeActivityComment = (commentId) => {
  return post(`/comments/${commentId}/unlike`)
}

// 活动收藏相关API
export const favoriteActivity = (activityId) => {
  return post(`/activities/${activityId}/favorite`)
}

export const unfavoriteActivity = (activityId) => {
  return post(`/activities/${activityId}/unfavorite`)
}

export const checkFavoriteStatus = (activityId) => {
  return get(`/activities/${activityId}/check-favorite`)
}

export default {
  getAllCampuses,
  getCampusById,
  createCampus,
  updateCampus,
  deleteCampus,
  getCurrentCampus,
  switchCampus,
  getActivities,
  getActivityById,
  participateActivity,
  cancelParticipation,
  checkParticipation,
  getUpcomingActivities,
  getOngoingActivities,
  getEndedActivities,
  getPopularActivities,
  getLatestActivities,
  searchActivities,
  getUserParticipatedActivities,
  getActivityProducts,
  getActivityComments,
  addActivityComment,
  likeActivityComment,
  unlikeActivityComment,
  favoriteActivity,
  unfavoriteActivity,
  checkFavoriteStatus
}