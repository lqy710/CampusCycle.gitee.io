import request from '../utils/request'

export const getUserActivities = () => {
  return request.request({
    url: '/activities/user/participated',
    method: 'GET'
  })
}

export const participateActivity = (activityId) => {
  return request.request({
    url: `/activities/${activityId}/participate`,
    method: 'POST'
  })
}

export const cancelParticipation = (activityId) => {
  return request.request({
    url: `/activities/${activityId}/cancel-participation`,
    method: 'POST'
  })
}

export const checkParticipation = (activityId) => {
  return request.request({
    url: `/activities/${activityId}/check-participation`,
    method: 'GET'
  })
}

export const getActivityById = (activityId) => {
  return request.request({
    url: `/activities/${activityId}`,
    method: 'GET'
  })
}

export const getActivities = (page = 0, size = 10, status = null, type = null, keyword = null) => {
  const params = { page, size }
  if (status) params.status = status
  if (type) params.type = type
  if (keyword) params.keyword = keyword
  
  return request.request({
    url: '/activities',
    method: 'GET',
    params
  })
}

export const getUpcomingActivities = () => {
  return request.request({
    url: '/activities/upcoming/list',
    method: 'GET'
  })
}

export const getOngoingActivities = () => {
  return request.request({
    url: '/activities/ongoing/list',
    method: 'GET'
  })
}

export const getEndedActivities = () => {
  return request.request({
    url: '/activities/ended/list',
    method: 'GET'
  })
}

export const likeActivity = (activityId) => {
  return request.request({
    url: `/activities/${activityId}/like`,
    method: 'POST'
  })
}

export const shareActivity = (activityId) => {
  return request.request({
    url: `/activities/${activityId}/share`,
    method: 'POST'
  })
}
