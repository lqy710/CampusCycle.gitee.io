# CampusCycle Uni-App 跨端版本

## 项目说明

这是 CampusCycle 校园闲置交易平台的跨端版本，基于 uni-app 框架开发，支持同时运行在 H5 网页和微信小程序平台。

## 技术栈

- **框架**: uni-app + Vue 3.4
- **状态管理**: Pinia 2.1.7
- **UI组件**: 原生组件 + 自定义样式
- **构建工具**: Vite 5.2.8

## 项目结构

```
uni-app/
├── src/
│   ├── pages/              # 页面目录
│   │   ├── index/          # 首页
│   │   ├── login/          # 登录页
│   │   ├── register/       # 注册页
│   │   ├── search/         # 搜索页
│   │   ├── product/        # 商品相关（详情、发布）
│   │   ├── profile/        # 个人中心
│   │   ├── cart/           # 购物车
│   │   ├── messages/       # 消息通知
│   │   ├── chat/           # 聊天
│   │   ├── activities/     # 校园活动
│   │   └── activity/       # 活动详情
│   ├── api/                # API接口层
│   │   ├── user.js         # 用户相关接口
│   │   ├── product.js      # 商品相关接口
│   │   ├── cart.js         # 购物车接口
│   │   ├── messages.js     # 消息接口
│   │   ├── campus.js       # 校园活动接口
│   │   ├── favorite.js     # 收藏接口
│   │   ├── reviews.js      # 评价接口
│   │   ├── reservation.js  # 预订接口
│   │   └── transactions.js # 交易接口
│   ├── stores/             # Pinia状态管理
│   │   ├── user.js         # 用户状态
│   │   ├── product.js      # 商品状态
│   │   └── favorite.js     # 收藏状态
│   ├── utils/              # 工具函数
│   │   └── request.js      # 请求封装
│   ├── static/             # 静态资源
│   │   └── tabbar/         # TabBar图标
│   ├── App.vue             # 根组件
│   ├── main.js             # 入口文件
│   ├── manifest.json       # 应用配置
│   └── pages.json          # 页面路由配置
├── package.json
└── vite.config.js
```

## 开发命令

### H5 开发模式
```bash
npm run dev:h5
```

### 微信小程序开发模式
```bash
npm run dev:mp-weixin
```

### H5 生产构建
```bash
npm run build:h5
```

### 微信小程序生产构建
```bash
npm run build:mp-weixin
```

## 功能特性

### 已实现功能
- 首页展示（热门推荐、最新发布、分类筛选）
- 用户登录（账号密码登录 + 微信小程序登录）
- 用户注册
- 商品搜索与筛选
- 商品详情展示
- 发布闲置商品
- 个人中心
- 购物车
- 消息通知
- 实时聊天
- 校园活动列表与详情
- 商品收藏
- 响应式设计（适配不同屏幕尺寸）

### 平台特有功能

#### H5 网页版
- 完整的网页浏览体验
- 支持PC和平板访问
- SEO优化

#### 微信小程序版
- 微信一键登录
- 分享到朋友圈/好友
- 扫码功能
- 推送通知
- 客服对话

## 后端API兼容性

本项目完全复用现有的 Spring Boot 后端API，无需修改后端代码。

API基础地址: `http://localhost:8083`

## 部署指南

### H5 部署
1. 运行 `npm run build:h5`
2. 将 `dist/build/h5` 目录部署到Web服务器
3. 配置反向代理指向后端API

### 微信小程序部署
1. 运行 `npm run build:mp-weixin`
2. 使用微信开发者工具打开 `dist/build/mp-weixin` 目录
3. 在微信公众平台配置合法域名
4. 上传审核并发布

## 注意事项

1. **图片资源**: 需要在 `static/images/` 目录下添加相应的占位图
2. **TabBar图标**: 已在 `static/tabbar/` 目录下配置SVG图标
3. **微信小程序配置**: 需要在 `manifest.json` 中配置真实的 AppID
4. **后端地址**: 根据实际部署情况修改环境变量配置

## 开发建议

- 使用 HBuilderX 或 VS Code 进行开发
- 安装 uni-app 相关插件提升开发效率
- 使用 Chrome DevTools 进行H5调试
- 使用微信开发者工具进行小程序调试

## 真机调试指南

### 准备工作

1. **启动后端服务**
   ```bash
   cd backend
   ./gradlew bootRun
   ```

2. **启动微信小程序开发模式**
   ```bash
   cd uni-app
   npm run dev:mp-weixin
   ```

### 网络配置

#### 方法1：使用路由器（推荐）
- 手机和电脑连接同一个路由器
- 获取电脑的局域网IP地址

#### 方法2：使用手机热点
- 手机开启热点
- 电脑连接到手机热点
- 获取电脑的热点局域网IP地址

### IP地址获取方法

**Windows**：
```powershell
ipconfig
# 查看 "无线局域网适配器 WLAN" 的 IPv4 地址
```

**Mac**：
```bash
ifconfig | grep inet
# 查看 en0 或 en1 接口的 inet 地址
```

### 配置API地址

1. 打开 `uni-app/.env.development.local` 文件
2. 修改 `VITE_API_BASE_URL` 为电脑的IP地址：
   ```
   VITE_API_BASE_URL=http://192.168.1.100:8083/api
   ```
3. 保存文件并重新启动开发服务器

### 开始真机调试

1. 在微信开发者工具中点击 "真机调试"
2. 选择 "二维码真机调试"
3. 使用微信扫描二维码
4. 手机会自动打开小程序进行调试

### 常见问题及解决方案

**问题1：无法连接后端服务**
- 检查电脑IP地址是否正确
- 确保后端服务已启动（端口8083）
- 检查防火墙是否允许8083端口访问
- 确认手机和电脑在同一网络

**问题2：网络连接超时**
- 检查网络稳定性
- 尝试重启热点或路由器
- 确认API地址配置正确

**问题3：IP地址变化**
- 在电脑网络设置中为热点连接设置静态IP
- 每次连接后重新获取并更新IP地址

### 注意事项

- 真机调试时API地址会自动切换为局域网IP
- 开发时默认使用 localhost
- 生产环境构建时会使用正式配置
- 手机开热点会消耗较多电量，请确保电量充足
- 网络稳定性可能影响调试体验

## 版本信息

- 版本号: 1.0.0
- 更新日期: 2025-01-12
- 兼容性: H5 (Chrome/Safari/Firefox) + 微信小程序