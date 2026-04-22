// API配置文件
const env = 'development' // 可以通过环境变量或者手动切换

const config = {
  development: {
    // 开发环境配置
    baseUrl: 'http://localhost:8083/api'
  },
  production: {
    // 生产环境配置
    baseUrl: 'https://your-domain.com/api'
  }
}

export default config[env]
