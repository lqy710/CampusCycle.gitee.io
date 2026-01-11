import { defineStore } from 'pinia'
import { Client } from '@stomp/stompjs'

export const useWebSocketStore = defineStore('websocket', {
  state: () => ({
    stompClient: null,
    messages: [],
    isConnected: false
  }),

  actions: {
    connect(token) {
      // 暂时禁用WebSocket连接，避免产生调试日志
      console.log('WebSocket connection disabled for debugging')
      return
    },

    disconnect() {
      if (this.stompClient) {
        this.stompClient.deactivate()
        this.stompClient = null
        this.isConnected = false
        console.log('WebSocket disconnected')
      }
    },

    addMessage(message) {
      this.messages.unshift(message)
    },

    clearMessages() {
      this.messages = []
    }
  }
})