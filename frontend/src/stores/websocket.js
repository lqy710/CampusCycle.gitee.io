import { defineStore } from 'pinia'
import { Client } from '@stomp/stompjs'

export const useWebSocketStore = defineStore('websocket', {
  state: () => ({
    stompClient: null,
    messages: [],
    isConnected: false,
    reconnectAttempts: 0,
    maxReconnectAttempts: 10,
    heartbeatInterval: null,
    reconnectTimeout: null,
    connectionTimestamp: null,
    isReconnecting: false
  }),

  actions: {
    connect(token) {
      if (!token) {
        return
      }

      if (this.isReconnecting) {
        return
      }

      try {
        this.stompClient = new Client({
          brokerURL: `ws://localhost:8083/ws/chat?token=${token}`,
          connectHeaders: {
            token: token
          },
          onConnect: (frame) => {
            this.isConnected = true
            this.isReconnecting = false
            this.reconnectAttempts = 0
            this.connectionTimestamp = Date.now()
            
            this.startHeartbeat()
            
            const userId = JSON.parse(localStorage.getItem('userInfo'))?.id
            if (userId) {
              this.stompClient.subscribe('/user/queue/messages', (message) => {
                try {
                  const messageData = JSON.parse(message.body)
                  this.addMessage(messageData)
                } catch (error) {
                  console.error('Failed to parse message:', error)
                }
              })
              
              this.stompClient.subscribe('/user/queue/ping', () => {})
              
              this.stompClient.subscribe('/topic/online-status', (message) => {
                try {
                  const statusUpdate = JSON.parse(message.body)
                  this.updateOnlineStatus(statusUpdate)
                } catch (error) {
                  console.error('Failed to parse online status:', error)
                }
              })
              
              this.stompClient.subscribe('/topic/config/tryon', (message) => {
                try {
                  const configUpdate = JSON.parse(message.body)
                  window.dispatchEvent(new CustomEvent('tryon-config-update', {
                    detail: configUpdate.data
                  }))
                } catch (error) {
                  console.error('Failed to parse tryon config:', error)
                }
              })
            }
          },
          onDisconnect: () => {
            this.isConnected = false
            this.stopHeartbeat()
          },
          onStompError: (frame) => {
            console.error('WebSocket STOMP error:', frame)
          },
          onWebSocketError: (error) => {
            console.error('WebSocket connection error:', error)
            this.attemptReconnect(token)
          },
          onWebSocketClose: () => {
            this.isConnected = false
            this.stopHeartbeat()
            if (!this.isReconnecting) {
              this.attemptReconnect(token)
            }
          },
          reconnectDelay: (count) => {
            return Math.min(30000, Math.pow(2, count) * 1000)
          },
          heartbeatIncoming: 10000,
          heartbeatOutgoing: 10000,
          debug: () => {}
        })

        this.stompClient.activate()
      } catch (error) {
        console.error('Failed to initialize WebSocket:', error)
        this.attemptReconnect(token)
      }
    },

    attemptReconnect(token) {
      if (this.reconnectAttempts >= this.maxReconnectAttempts) {
        console.error('Max reconnect attempts reached, stopping reconnection')
        this.isReconnecting = false
        return
      }

      this.isReconnecting = true
      this.reconnectAttempts++
      
      // 计算重连延迟（指数退避）
      const delay = Math.min(30000, Math.pow(2, this.reconnectAttempts) * 1000)
      
      // 清除之前的重连定时器
      if (this.reconnectTimeout) {
        clearTimeout(this.reconnectTimeout)
      }
      
      this.reconnectTimeout = setTimeout(() => {
        this.connect(token)
      }, delay)
    },

    disconnect() {
      // 清除重连定时器
      if (this.reconnectTimeout) {
        clearTimeout(this.reconnectTimeout)
        this.reconnectTimeout = null
      }
      
      // 停止心跳
      this.stopHeartbeat()
      
      if (this.stompClient) {
        this.stompClient.deactivate()
        this.stompClient = null
        this.isConnected = false
        this.isReconnecting = false
      }
    },

    startHeartbeat() {
      // 清除之前的心跳定时器
      this.stopHeartbeat()
      
      // 每30秒发送一次ping消息
      this.heartbeatInterval = setInterval(() => {
        this.sendPing()
      }, 30000)
    },

    stopHeartbeat() {
      if (this.heartbeatInterval) {
        clearInterval(this.heartbeatInterval)
        this.heartbeatInterval = null
      }
    },

    sendMessage(receiverId, content, messageType = 'text') {
      if (!this.isConnected || !this.stompClient) {
        return false
      }

      try {
        const userId = JSON.parse(localStorage.getItem('userInfo'))?.id
        
        this.stompClient.publish({
          destination: '/app/chat/send',
          body: JSON.stringify({
            senderId: userId,
            receiverId,
            content,
            messageType
          })
        })
        return true
      } catch (error) {
        console.error('Failed to send message:', error)
        return false
      }
    },

    sendGroupMessage(groupId, content, messageType = 'text') {
      if (!this.isConnected || !this.stompClient) {
        return false
      }

      try {
        this.stompClient.publish({
          destination: '/app/group-chat/send',
          body: JSON.stringify({
            groupId,
            content,
            messageType
          })
        })
        return true
      } catch (error) {
        console.error('Failed to send group message:', error)
        return false
      }
    },

    sendPing() {
      if (this.isConnected && this.stompClient) {
        try {
          this.stompClient.publish({
            destination: '/app/chat/ping'
          })
        } catch (error) {
          console.error('Failed to send ping:', error)
          // 发送ping失败，可能是连接已经断开，尝试重连
          const token = localStorage.getItem('token')
          if (token) {
            this.attemptReconnect(token)
          }
        }
      }
    },

    updateOnlineStatus(statusUpdate) {
      const { userId, isOnline } = statusUpdate
      
      if (window.dispatchEvent) {
        window.dispatchEvent(new CustomEvent('online-status-update', {
          detail: { userId, isOnline }
        }))
      }
    },

    addMessage(message) {
      this.messages.unshift(message)
      
      if (window.dispatchEvent) {
        const event = new CustomEvent('newMessage', { detail: message })
        window.dispatchEvent(event)
      }
    },

    clearMessages() {
      this.messages = []
    },

    // 检查连接状态
    checkConnectionStatus() {
      if (this.isConnected) {
        return true
      } else {
        return false
      }
    }
  }
})