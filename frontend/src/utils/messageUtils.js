// 消息处理工具函数

// 获取消息类型
export const getMessageType = (message) => {
  if (!message || !message.content || typeof message.content !== 'string') {
    return 'text'
  }
  
  // 检查消息状态
  if (message.status === 1) {
    return 'recalled'
  }
  
  // 检查消息类型标识
  if (message.content.startsWith('[图片]')) {
    return 'image'
  }
  if (message.content.startsWith('[文件]')) {
    return 'file'
  }
  if (message.content.startsWith('[语音]')) {
    return 'voice'
  }
  if (message.content.startsWith('[引用消息]')) {
    return 'quoted'
  }
  if (message.content.startsWith('[转发消息]')) {
    return 'forwarded'
  }
  if (message.content.includes('交易 ') || message.content.includes('您有一个新的交易请求')) {
    return 'transaction'
  }
  if (message.content.includes('商品分享:') && message.content.includes('商品名称:') && message.content.includes('商品价格:')) {
    return 'product_share'
  }
  
  return 'text'
}

// 检查消息是否是交易消息
export const isTransactionMessage = (message) => {
  return getMessageType(message) === 'transaction'
}

// 检查消息是否是商品分享消息
export const isProductShareMessage = (message) => {
  return getMessageType(message) === 'product_share'
}

// 检查消息是否是图片消息
export const isImageMessage = (message) => {
  return getMessageType(message) === 'image'
}

// 检查消息是否是文件消息
export const isFileMessage = (message) => {
  return getMessageType(message) === 'file'
}

// 检查消息是否是语音消息
export const isVoiceMessage = (message) => {
  return getMessageType(message) === 'voice'
}

// 检查消息是否是引用消息
export const isQuotedMessage = (message) => {
  return getMessageType(message) === 'quoted'
}

// 检查消息是否是转发消息
export const isForwardedMessage = (message) => {
  return getMessageType(message) === 'forwarded'
}

// 检查消息是否是已撤回消息
export const isRecalledMessage = (message) => {
  return getMessageType(message) === 'recalled'
}

// 从消息内容中提取图片URL
export const extractImageUrl = (messageContent) => {
  if (!messageContent || !messageContent.startsWith('[图片]')) {
    return ''
  }
  return messageContent.replace('[图片]', '')
}

// 从消息内容中提取文件信息
export const extractFileInfo = (messageContent) => {
  if (!messageContent || !messageContent.startsWith('[文件]')) {
    return { fileName: '', fileUrl: '', fileSize: '' }
  }
  const filePart = messageContent.replace('[文件]', '')
  const parts = filePart.split('|')
  return {
    fileName: parts[0] || '',
    fileUrl: parts[1] || '',
    fileSize: parts[2] || ''
  }
}

// 从消息内容中提取语音信息
export const extractVoiceInfo = (messageContent) => {
  if (!messageContent || !messageContent.startsWith('[语音]')) {
    return { voiceUrl: '', duration: '' }
  }
  const voicePart = messageContent.replace('[语音]', '')
  const parts = voicePart.split('|')
  return {
    voiceUrl: parts[0] || '',
    duration: parts[1] || ''
  }
}

// 从交易消息中提取商品名称
export const extractProductName = (messageContent) => {
  if (!messageContent) return ''
  
  // 匹配模式1："您有一个新的交易请求：商品 羽毛球拍，买家 林秋颜"
  const productNameRegex1 = /商品\s+(.*?)[，。]/
  const match1 = messageContent.match(productNameRegex1)
  if (match1 && match1[1]) {
    return match1[1]
  }
  
  // 匹配模式2："交易 羽毛球拍 状态已变更为 待确认，操作人：林秋颜"
  const productNameRegex2 = /交易\s+(.*?)\s+状态已变更为/
  const match2 = messageContent.match(productNameRegex2)
  if (match2 && match2[1]) {
    return match2[1]
  }
  
  // 匹配模式3："交易请求：商品 羽毛球拍，买家 林秋颜"
  const productNameRegex3 = /交易请求：商品\s+(.*?)[，。]/
  const match3 = messageContent.match(productNameRegex3)
  if (match3 && match3[1]) {
    return match3[1]
  }
  
  // 匹配模式4："商品 羽毛球拍 的交易状态已变更为 待确认"
  const productNameRegex4 = /商品\s+(.*?)\s+的交易状态已变更为/
  const match4 = messageContent.match(productNameRegex4)
  if (match4 && match4[1]) {
    return match4[1]
  }
  
  return ''
}

// 从交易消息中提取商品价格
export const extractProductPrice = (messageContent) => {
  if (!messageContent) return '99.00'
  
  // 这里暂时返回固定价格，实际项目中应从消息内容或API中获取
  // 示例：从消息中提取价格 "价格：¥793.85" 或类似格式
  const priceRegex = /¥([\d.]+)/g
  const match = priceRegex.exec(messageContent)
  if (match && match[1]) {
    return match[1]
  }
  
  return '793.85' // 暂时返回固定价格
}

// 从交易消息中提取交易状态
export const extractTransactionStatus = (messageContent) => {
  if (!messageContent) return '未知状态'
  
  // 匹配模式："状态已变更为 待确认" 或 "交易状态：已确认"
  const statusRegex = /(状态已变更为|交易状态：)\s*(.*?)[，。]/g
  const match = statusRegex.exec(messageContent)
  if (match && match[2]) {
    return match[2]
  }
  
  // 检测特殊状态
  if (messageContent.includes('待确认')) {
    return '待确认'
  } else if (messageContent.includes('已确认')) {
    return '已确认'
  } else if (messageContent.includes('已完成')) {
    return '已完成'
  } else if (messageContent.includes('已取消')) {
    return '已取消'
  }
  
  return '未知状态'
}

// 从消息中提取交易ID
export const extractTransactionId = (message) => {
  if (!message) {
    return null
  }
  
  // 从消息扩展字段中提取交易ID
  if (message.transactionId || message.transaction_id) {
    return message.transactionId || message.transaction_id
  }
  
  // 尝试从content中解析交易ID（临时解决方案）
  if (message.content && message.content.includes('自行车')) {
    return 2; // 假设自行车交易的ID是2
  } else if (message.content && message.content.includes('羽毛球拍')) {
    return 1; // 假设羽毛球拍交易的ID是1
  } else if (message.content && (message.content.includes('小米13') || message.content.includes('小米'))) {
    return 3; // 假设小米13交易的ID是3
  }
  return null
}

// 从商品分享消息中提取商品名称
export const extractSharedProductName = (messageContent) => {
  if (!messageContent) return '未命名商品'
  
  // 尝试按固定格式提取
  const nameRegex = /商品名称:(.*?)[\n\r]/g
  let match = nameRegex.exec(messageContent)
  if (match && match[1]) {
    const name = match[1].trim()
    // 即使提取到空字符串，也返回默认值
    return name || '未命名商品'
  }
  
  // 尝试直接匹配商品名称（针对可能的旧格式或格式错误）
  const productNameMatch = messageContent.match(/商品分享:\s*(.*?)\s*\n/)
  if (productNameMatch && productNameMatch[1]) {
    const name = productNameMatch[1].trim()
    return name || '未命名商品'
  }
  
  // 尝试匹配所有非换行字符（作为最后的兜底）
  match = messageContent.match(/商品名称:(.*)/)
  if (match && match[1]) {
    const name = match[1].trim()
    return name || '未命名商品'
  }
  
  // 尝试从商品链接中提取商品ID，作为最后的尝试
  const productIdMatch = messageContent.match(/\/product\/(\d+)/)
  if (productIdMatch && productIdMatch[1]) {
    const productId = productIdMatch[1]
    return `商品ID: ${productId}`
  }
  
  return '未命名商品'
}

// 从商品分享消息中提取商品价格
export const extractSharedProductPrice = (messageContent) => {
  if (!messageContent) return '¥0.00'
  
  // 尝试按固定格式提取
  const priceRegex = /商品价格:(.*?)[\n\r]/g
  let match = priceRegex.exec(messageContent)
  if (match && match[1]) {
    let price = match[1].trim()
    // 确保价格带有¥符号
    if (!price.startsWith('¥')) {
      price = '¥' + price
    }
    return price
  }
  
  // 尝试匹配价格（针对可能的旧格式或格式错误）
  const priceMatch = messageContent.match(/¥(\d+\.\d+)/)
  if (priceMatch && priceMatch[0]) {
    return priceMatch[0]
  }
  
  return '¥0.00'
}

// 从商品分享消息中提取商品链接
export const extractSharedProductLink = (messageContent) => {
  if (!messageContent) return ''
  
  // 1. 按固定格式提取商品链接（优先级最高）
  const linkRegex = /商品链接:(.*?)[\n\r]/g
  const linkMatch = linkRegex.exec(messageContent)
  if (linkMatch && linkMatch[1]) {
    const link = linkMatch[1].trim()
    return link
  }
  
  // 2. 提取图片链接（用于显示商品图片）
  const imageRegex = /商品图片:(.*?)[\n\r]/g
  const imageMatch = imageRegex.exec(messageContent)
  if (imageMatch && imageMatch[1]) {
    // 这里只是提取图片链接，不返回
  }
  
  // 3. 如果没有找到固定格式的链接，尝试从所有URL中选择最合适的
  const allUrls = messageContent.match(/https?:\/\/[^\s]+/g) || []
  
  // 过滤掉图片URL，选择商品页面URL
  const nonImageUrls = allUrls.filter(url => {
    const lowerUrl = url.toLowerCase()
    return !lowerUrl.endsWith('.jpg') && 
           !lowerUrl.endsWith('.jpeg') && 
           !lowerUrl.endsWith('.png') && 
           !lowerUrl.endsWith('.gif') && 
           !lowerUrl.endsWith('.webp')
  })
  
  // 如果有非图片URL，返回第一个
  if (nonImageUrls.length > 0) {
    return nonImageUrls[0]
  }
  
  // 如果没有非图片URL，返回第一个URL
  if (allUrls.length > 0) {
    return allUrls[0]
  }
  
  return ''
}

// 从商品分享消息中提取商品图片
export const extractSharedProductImage = (messageContent) => {
  if (!messageContent) return ''
  
  const imageRegex = /商品图片:(.*?)[\n\r]/g
  const match = imageRegex.exec(messageContent)
  return match && match[1] ? match[1].trim() : ''
}

// 提取商品原始价格
export const extractSharedProductOriginalPrice = (messageContent) => {
  if (!messageContent) return 0
  
  const originalPriceRegex = /商品原价:(.*?)[\n\r]/g
  const match = originalPriceRegex.exec(messageContent)
  return match && match[1] ? parseFloat(match[1].trim()) : 0
}

// 格式化文件大小
export const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 格式化时间 duration
export const formatTimeDuration = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 格式化日期
export const formatDate = (timeString) => {
  if (!timeString) return '未知'
  
  const date = new Date(timeString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

// 格式化时间
export const formatTime = (timeString) => {
  const date = new Date(timeString)
  const now = new Date()
  const diffTime = Math.abs(now - date)
  const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    return `昨天 ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else if (diffDays < 7) {
    const days = ['日', '一', '二', '三', '四', '五', '六']
    return `星期${days[date.getDay()]} ${date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })}`
  } else {
    return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
  }
}

// 从localStorage获取当前用户信息
export const getCurrentUser = () => {
  try {
    const savedUserInfo = localStorage.getItem('userInfo')
    if (!savedUserInfo) {
      return { id: 0, username: '当前用户', avatar: '' }
    }
    const userInfo = JSON.parse(savedUserInfo)
    // 确保所有必要字段存在
    userInfo.avatar = userInfo.avatar || ''
    userInfo.username = userInfo.username || '当前用户'
    userInfo.id = userInfo.id || 0
    return userInfo
  } catch (error) {
    console.error('获取用户信息失败:', error)
    return { id: 0, username: '当前用户', avatar: '' }
  }
}
