import { get, put, del } from '../utils/request'

export const getNotifications = (type, page = 1, limit = 20) => {
  return get('/notifications', { type, page, limit })
}

export const getUnreadCount = (type) => {
  return get('/notifications/unread-count', { type })
}

export const markAsRead = (notificationId) => {
  return put(`/notifications/${notificationId}/read`)
}

export const markAllAsRead = () => {
  return put('/notifications/read-all')
}

export const markAllByTypeAsRead = (type) => {
  return put(`/notifications/read-all/${type}`)
}

export const deleteNotification = (notificationId) => {
  return del(`/notifications/${notificationId}`)
}

export const deleteReadNotifications = () => {
  return del('/notifications/read')
}

export default {
  getNotifications,
  getUnreadCount,
  markAsRead,
  markAllAsRead,
  markAllByTypeAsRead,
  deleteNotification,
  deleteReadNotifications
}
