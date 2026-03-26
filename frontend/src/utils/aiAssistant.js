import axios from 'axios';

// 智能辅助功能服务

// 消息翻译
const translateMessage = async (message, targetLanguage = 'zh-CN') => {
  try {
    return {
      original: message,
      translated: `[翻译] ${message}`,
      language: targetLanguage
    };
  } catch (error) {
    console.error('翻译失败:', error)
    return null;
  }
};

const summarizeMessage = async (message) => {
  try {
    if (message.length > 50) {
      return {
        original: message,
        summary: message.substring(0, 50) + '...'
      };
    } else {
      return {
        original: message,
        summary: message
      };
    }
  } catch (error) {
    console.error('摘要失败:', error)
    return null;
  }
};

const generateReplySuggestions = async (message, context = [], userRole = '买家') => {
  try {
    const response = await axios.post('/chat', {
      message: `你是${userRole}，为以下消息生成3-4个简短的回复建议，每个建议一行，语气自然符合${userRole}身份：\n${message}`,
      history: context
    });
    
    // 解析AI返回的回复建议
    const aiResponse = response.reply;
    const suggestions = aiResponse
      .split('\n')
      .filter(line => line.trim())
      .slice(0, 4);
    
    return suggestions.length > 0 ? suggestions : [
      '好的，我知道了',
      '谢谢你的信息',
      '我会考虑的',
      '可以详细说明一下吗？'
    ];
  } catch (error) {
    console.error('生成回复建议失败:', error);
    // 失败时返回默认回复
    return [
      '好的，我知道了',
      '谢谢你的信息',
      '我会考虑的',
      '可以详细说明一下吗？'
    ];
  }
};

const chatWithBot = async (message, history = [], userRole = '买家') => {
  try {
    const response = await axios.post('/chat', {
      message: `你是${userRole}，请根据以下消息生成符合${userRole}身份的回复：\n${message}`,
      history: history
    });
    
    return {
      message: message,
      response: response.reply
    };
  } catch (error) {
    console.error('聊天机器人对话失败:', error);
    // 失败时返回默认回复
    const defaultResponses = [
      '你好！有什么可以帮助你的吗？',
      '我是CampusCycle的智能助手，很高兴为你服务',
      '请问你需要了解什么信息？',
      '好的，我明白了',
      '谢谢你的咨询'
    ];
    const randomIndex = Math.floor(Math.random() * defaultResponses.length);
    return {
      message: message,
      response: defaultResponses[randomIndex]
    };
  }
};

export {
  translateMessage,
  summarizeMessage,
  generateReplySuggestions,
  chatWithBot
};
