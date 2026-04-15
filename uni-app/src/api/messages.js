import { get, post, put, del } from '../utils/request'

// 获取消息列表（对话列表）
export const getMessages = () => {
  return get('/messages/conversations')
}

// 获取消息详情
export const getMessageById = (id) => {
  return get(`/messages/${id}`)
}

// 发送消息
export const sendMessage = (receiverId, content) => {
  return post('/messages', { receiverId, content })
}

// 标记消息为已读
export const markMessageAsRead = (senderId) => {
  return put('/messages/read', {}, { senderId })
}

// 标记所有消息为已读
export const markAllMessagesAsRead = () => {
  return put('/messages/read-all')
}

// 删除消息
export const deleteMessage = (id) => {
  return del(`/messages/${id}`)
}

// 获取未读消息数量
export const getUnreadMessageCount = () => {
  return get('/messages/unread/count')
}

// 获取聊天记录
export const getChatHistory = (userId) => {
  return get(`/messages/conversation/${userId}`)
}

export default {
  getMessages,
  getMessageById,
  sendMessage,
  markMessageAsRead,
  markAllMessagesAsRead,
  deleteMessage,
  getUnreadMessageCount,
  getChatHistory
}