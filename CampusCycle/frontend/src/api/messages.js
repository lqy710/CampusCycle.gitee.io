import axios from 'axios'

// 发送消息
export const sendMessage = (receiverId, content) => {
  return axios.post('/messages', null, {
    params: {
      receiverId,
      content
    }
  })
}

export const getConversationMessages = (otherUserId) => {
  return axios.get(`/messages/conversation/${otherUserId}`)
}

export const getUnreadMessageCount = () => {
  return axios.get('/messages/unread/count')
}

export const markMessagesAsRead = (senderId) => {
  return axios.put('/messages/read', null, {
    params: {
      senderId
    }
  })
}

// 获取对话列表
export const getConversations = () => {
  return axios.get('/messages/conversations')
}

export default {
  sendMessage,
  getConversationMessages,
  getUnreadMessageCount,
  markMessagesAsRead,
  getConversations
}