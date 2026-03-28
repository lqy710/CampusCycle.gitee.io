import axios from 'axios'

// 获取通知列表
export const getNotifications = (type, page = 1, limit = 20) => {
  return axios.get('/notifications', {
    params: {
      type,
      page,
      limit
    }
  })
}

// 获取未读通知数量
export const getUnreadCount = (type) => {
  return axios.get('/notifications/unread-count', {
    params: { type }
  })
}

// 标记通知为已读
export const markAsRead = (notificationId) => {
  return axios.put(`/notifications/${notificationId}/read`)
}

// 标记所有通知为已读
export const markAllAsRead = (type) => {
  if (type) {
    return axios.put(`/notifications/read-all/${type}`)
  }
  return axios.put('/notifications/read-all')
}

// 删除通知
export const deleteNotification = (notificationId) => {
  return axios.delete(`/notifications/${notificationId}`)
}

// 删除所有已读通知
export const deleteReadNotifications = () => {
  return axios.delete('/notifications/read')
}

export default {
  getNotifications,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  deleteNotification,
  deleteReadNotifications
}
