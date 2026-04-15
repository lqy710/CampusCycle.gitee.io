import { defineStore } from 'pinia'
import notificationApi from '../api/notifications'

export const useNotificationStore = defineStore('notification', {
  state: () => ({
    unreadNotificationCount: 0
  }),

  actions: {
    async fetchUnreadCount() {
      try {
        const response = await notificationApi.getUnreadCount()
        this.unreadNotificationCount = response.count || 0
      } catch (error) {
        console.error('获取未读通知数量失败:', error)
      }
    },

    resetUnreadCount() {
      this.unreadNotificationCount = 0
    }
  }
})