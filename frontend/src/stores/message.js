import { defineStore } from 'pinia'
import { getUnreadMessageCount } from '../api/messages'

export const useMessageStore = defineStore('message', {
  state: () => ({
    unreadMessageCount: 0
  }),

  actions: {
    async fetchUnreadCount() {
      try {
        const count = await getUnreadMessageCount()
        this.unreadMessageCount = count || 0
      } catch (error) {
        console.error('获取未读消息数量失败:', error)
      }
    },

    resetUnreadCount() {
      this.unreadMessageCount = 0
    }
  }
})