# 校园闲置物品交易平台技术架构文档

## 1. 技术栈选型

### 1.1 前端技术栈（Web端）
| 技术/框架 | 版本 | 用途 | 选型理由 |
|-----------|------|------|----------|
| Vue.js | 3.5.24 | 前端框架 | 轻量、高效、响应式，生态完善，支持组合式API |
| Vite | 6.0.0 | 构建工具 | 快速的冷启动和热更新，优化开发体验 |
| Vue Router | 4.6.3 | 路由管理 | 官方路由库，支持动态路由和嵌套路由 |
| Pinia | 3.0.4 | 状态管理 | 轻量级，API简洁，官方推荐 |
| Element Plus | 2.12.0 | UI组件库 | 基于Vue 3的企业级UI组件库，功能丰富 |
| Axios | 1.13.2 | HTTP客户端 | 易用的API，支持拦截器和请求取消 |
| @element-plus/icons-vue | 2.3.2 | 图标库 | Element Plus官方图标库 |
| @stomp/stompjs | 7.2.1 | WebSocket客户端 | 支持STOMP协议的WebSocket客户端 |
| sockjs-client | 1.6.1 | WebSocket客户端 | 提供WebSocket连接支持 |
| echarts | 6.0.0 | 图表库 | 强大的数据可视化图表库 |
| xlsx | 0.18.5 | Excel处理 | 支持Excel文件的导入导出 |

### 1.2 小程序技术栈（uni-app）
| 技术/框架 | 版本 | 用途 | 选型理由 |
|-----------|------|------|----------|
| uni-app | - | 跨端框架 | 一套代码多端运行，支持H5和微信小程序 |
| Vue.js | 3.x | 前端框架 | 与Web端技术栈统一，降低学习成本 |
| Pinia | - | 状态管理 | 与Web端保持一致的状态管理方案 |
| Vite | - | 构建工具 | 快速构建，支持多端编译 |
| 原生组件 | - | UI组件 | 小程序原生组件，性能更优 |

### 1.3 后端技术栈
| 技术/框架 | 版本 | 用途 | 选型理由 |
|-----------|------|------|----------|
| Spring Boot | 3.1.0 | 后端框架 | 快速开发，自动配置，生态成熟 |
| Spring Security | 6.x | 安全框架 | 提供认证和授权功能，保护API安全 |
| Spring Data JPA | 3.x | 数据访问 | 简化数据库操作，支持对象关系映射 |
| MySQL | 8.0.33 | 数据库 | 稳定可靠，性能优秀，支持复杂查询 |
| JWT | 0.11.5 | 认证令牌 | 无状态认证，便于水平扩展 |
| Lombok | 1.18.30 | 代码简化 | 减少样板代码，提高开发效率 |
| Gradle | 8.x | 构建工具 | 项目依赖管理，标准化构建流程 |
| Spring Boot Mail | 3.1.0 | 邮件服务 | 发送邮件验证码和通知 |
| Spring WebSocket | 3.1.0 | WebSocket支持 | 提供实时通信功能 |
| Apache POI | 5.2.3 | Excel处理 | 支持Excel文件的导入导出 |
| Springdoc OpenAPI | 2.2.0 | API文档 | 自动生成API文档 |
| Spring Cache | 3.1.0 | 缓存框架 | 提供缓存支持，提升性能 |
| Caffeine | 3.1.8 | 缓存实现 | 高性能的本地缓存库 |
| 智谱AI API | - | AI功能 | 提供智能商品描述生成、图片识别和智能客服功能 |

### 1.4 开发工具
| 工具 | 用途 |
|------|------|
| IntelliJ IDEA | 后端开发IDE |
| VS Code | 前端开发IDE |
| HBuilderX | 小程序开发IDE |
| 微信开发者工具 | 小程序调试工具 |
| Git | 版本控制 |
| Postman | API测试 |
| MySQL Workbench | 数据库管理 |

## 2. 系统架构设计

### 2.1 整体架构
采用前后端分离架构，支持Web端和小程序端多端访问。

```
┌─────────────────────────────────────────────────────────┐
│                      客户端层                           │
├─────────────────────┬───────────────────────────────────┤
│   Web前端           │        小程序端                   │
│  (Vue 3 + Vite)     │    (uni-app + Vue 3)             │
└─────────┬───────────┴───────────────┬───────────────────┘
          │                           │
          └───────────┬───────────────┘
                      │
                      ▼
          ┌─────────────────────┐
          │     后端服务        │
          │   (Spring Boot)     │
          └──────────┬──────────┘
                     │
                     ▼
          ┌─────────────────────┐
          │     数据库          │
          │     (MySQL)         │
          └─────────────────────┘
```

### 2.2 分层架构

#### 前端分层架构
```
┌─────────────────┐
│   视图层 (View)  │
│ (Vue Components)│
└────────┬────────┘
         │
┌────────▼────────┐
│   控制层 (Controller) │
│  (Vue Composition API)│
└────────┬────────┘
         │
┌────────▼────────┐
│   模型层 (Model) │
│    (Pinia)      │
└────────┬────────┘
         │
┌────────▼────────┐
│   服务层 (Service) │
│  (Axios + API)  │
└─────────────────┘
```

#### 后端分层架构
```
┌─────────────────┐
│  控制器层 (Controller) │
│  (REST API)     │
└────────┬────────┘
         │
┌────────▼────────┐
│  服务层 (Service)│
│  业务逻辑       │
└────────┬────────┘
         │
┌────────▼────────┐
│  数据访问层 (Repository) │
│  (Spring Data JPA)│
└────────┬────────┘
         │
┌────────▼────────┐
│   实体层 (Entity)│
│  (JPA Entities) │
└────────┬────────┘
         │
┌────────▼────────┐
│   数据库 (MySQL)│
└─────────────────┘
```

## 3. 模块划分与职责

### 3.1 前端模块（Web端）

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 路由管理 | 页面路由配置 | src/router/index.js |
| 状态管理 | 全局状态管理（用户、商品） | src/stores/ |
| 组件库 | 公共组件 | src/components/ |
| 页面组件 | 页面实现（首页、登录、注册等） | src/views/ |
| API服务 | 接口请求封装 | src/api/ |
| 工具类 | 通用工具函数 | src/utils/ |
| 根组件 | 应用入口组件 | src/App.vue |
| 入口文件 | Vue应用初始化 | src/main.js |
| 全局样式 | 应用全局样式 | src/style.css |

### 3.2 小程序模块（uni-app）

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 页面组件 | 页面实现（首页、登录、商品详情等） | src/pages/ |
| 状态管理 | 全局状态管理（用户、商品、收藏） | src/stores/ |
| API服务 | 接口请求封装 | src/api/ |
| 工具类 | 通用工具函数 | src/utils/ |
| 静态资源 | 图片、图标等静态文件 | src/static/ |
| 根组件 | 应用入口组件 | src/App.vue |
| 入口文件 | 应用初始化 | src/main.js |
| 页面配置 | 页面路由和样式配置 | src/pages.json |
| 应用配置 | 应用信息和平台配置 | src/manifest.json |

### 3.3 后端模块

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 控制器 | REST API实现 | src/main/java/com/campuscycle/controller/ |
| 服务 | 业务逻辑实现（包括AI服务） | src/main/java/com/campuscycle/service/ |
| 服务实现 | 服务接口实现 | src/main/java/com/campuscycle/service/impl/ |
| 数据访问 | 数据库操作 | src/main/java/com/campuscycle/repository/ |
| 实体 | 数据库实体映射 | src/main/java/com/campuscycle/entity/ |
| 数据传输对象 | API请求/响应数据格式 | src/main/java/com/campuscycle/dto/ |
| 配置 | 系统配置 | src/main/java/com/campuscycle/config/ |
| 工具 | 通用工具类 | src/main/java/com/campuscycle/utils/ |
| 安全 | JWT认证和安全配置 | src/main/java/com/campuscycle/security/ |
| 通用组件 | 全局异常处理、响应结果 | src/main/java/com/campuscycle/common/ |
| 数据初始化 | 系统初始化数据加载 | src/main/java/com/campuscycle/init/ |
| 定时任务 | 定时执行的任务 | src/main/java/com/campuscycle/scheduled/ |
| 切面 | 日志、监控等横切关注点 | src/main/java/com/campuscycle/aspect/ |

## 4. 数据库设计

### 4.1 核心实体关系图

```
+----------------+       +----------------+       +----------------+
|     User       |       |    Product     |       |   Category     |
+----------------+       +----------------+       +----------------+
| id (PK)        |       | id (PK)        |       | id (PK)        |
| username       |       | title          |       | name           |
| email          |       | description    |       | icon           |
| phone          |       | price          |       +----------------+
| password       |       | status         |               ▲
| avatar         |       | images         |               |
| createTime     |       | createTime     |               |
| updateTime     |       | updateTime     |               |
+----------------+       | userId (FK)    |---------------+
          ▲              | categoryId (FK)|       +----------------+
          |              +----------------+       |   Message      |
          |                      ▲                +----------------+
          |                      |                | id (PK)        |
          |                      |                | senderId (FK)  |
+----------------+       +----------------+       | receiverId (FK)|       +----------------+
|  Transaction   |       |    Review      |       +----------------+       |   SearchHistory |
+----------------+       +----------------+       |   GroupChat    |       +----------------+
| id (PK)        |       | id (PK)        |       +----------------+       | id (PK)        |
| buyerId (FK)   |       | rating         |       | id (PK)        |       | userId (FK)    |
| sellerId (FK)  |       | content        |       | name           |       | keyword        |
| productId (FK) |       | createTime     |       | createTime     |       | searchTime     |
| status         |       | productId (FK) |       +----------------+       +----------------+
| createTime     |       +----------------+                ▲
| updateTime     |                       |                |
+----------------+                       |                |
          ▲                              |                |
          |                              |                |
+----------------+                +----------------+       |
|  UserCredit    |                | GroupMember    |       |
+----------------+                +----------------+       |
| id (PK)        |                | id (PK)        |       |
| userId (FK)    |                | groupId (FK)   |-------+
| score          |                | userId (FK)    |
| createTime     |                | joinTime       |
+----------------+                +----------------+

+----------------+       +----------------+       +----------------+
|   Favorite     |       |   TryOnHistory |       |   ProductModel |
+----------------+       +----------------+       +----------------+
| id (PK)        |       | id (PK)        |       | id (PK)        |
| userId (FK)    |       | userId (FK)    |       | productId (FK) |
| productId (FK) |       | productId (FK) |       | modelUrl       |
| createTime     |       | tryOnTime      |       | createTime     |
+----------------+       +----------------+       +----------------+

+----------------+       +----------------+       +----------------+
|   Activity     |       |   Follow       |       |   Notification |
+----------------+       +----------------+       +----------------+
| id (PK)        |       | id (PK)        |       | id (PK)        |
| name           |       | followerId(FK) |       | userId (FK)    |
| type           |       | followedId(FK) |       | type           |
| status         |       | createTime     |       | content        |
| createTime     |       +----------------+       | isRead         |
+----------------+                                | createTime     |
                                                  +----------------+
```

### 4.2 主要表结构

#### 4.2.1 用户表 (user)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 用户ID |
| username | VARCHAR(50) | NOT NULL, UNIQUE | 用户名 |
| email | VARCHAR(100) | NOT NULL, UNIQUE | 邮箱 |
| phone | VARCHAR(20) | UNIQUE | 手机号 |
| password | VARCHAR(100) | NOT NULL | 密码 |
| avatar | VARCHAR(255) | | 头像URL |
| status | INT | NOT NULL | 状态（0:禁用, 1:启用） |
| role | VARCHAR(20) | NOT NULL | 角色（USER:普通用户, ADMIN:管理员） |
| created_at | DATETIME | NOT NULL | 创建时间 |
| updated_at | DATETIME | NOT NULL | 更新时间 |

#### 4.2.2 商品表 (product)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 商品ID |
| user_id | BIGINT | NOT NULL, FOREIGN KEY | 发布者ID |
| category_id | BIGINT | NOT NULL, FOREIGN KEY | 分类ID |
| title | VARCHAR(100) | NOT NULL | 商品标题 |
| description | TEXT | NOT NULL | 商品描述 |
| price | DECIMAL(10,2) | NOT NULL | 价格 |
| original_price | DECIMAL(10,2) | | 原价 |
| condition | TINYINT | NOT NULL | 新旧程度 |
| images | VARCHAR(1000) | NOT NULL | 商品图片URL |
| status | TINYINT | DEFAULT 1 | 状态（0:下架, 1:上架, 2:已卖出） |
| view_count | INT | DEFAULT 0 | 浏览量 |
| like_count | INT | DEFAULT 0 | 点赞数 |
| create_time | DATETIME | NOT NULL | 创建时间 |
| update_time | DATETIME | NOT NULL | 更新时间 |

#### 4.2.3 交易表 (t_transaction)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 交易ID |
| order_no | VARCHAR(30) | UNIQUE, NOT NULL | 订单编号 |
| buyer_id | BIGINT | NOT NULL, FOREIGN KEY | 买家ID |
| seller_id | BIGINT | NOT NULL, FOREIGN KEY | 卖家ID |
| product_id | BIGINT | NOT NULL, FOREIGN KEY | 商品ID |
| price | DECIMAL(10,2) | NOT NULL | 交易价格 |
| status | TINYINT | DEFAULT 1 | 状态 |
| delivery_method | TINYINT | NOT NULL | 交易方式 |
| delivery_address | VARCHAR(255) | | 交易地址 |
| remark | VARCHAR(255) | | 备注 |
| create_time | DATETIME | NOT NULL | 创建时间 |
| update_time | DATETIME | NOT NULL | 更新时间 |

#### 4.2.4 评价表 (t_review)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 评价ID |
| order_id | BIGINT | UNIQUE, NOT NULL, FOREIGN KEY | 订单ID |
| reviewer_id | BIGINT | NOT NULL, FOREIGN KEY | 评价者ID |
| reviewee_id | BIGINT | NOT NULL, FOREIGN KEY | 被评价者ID |
| rating | TINYINT | NOT NULL | 评分 (1-5) |
| content | VARCHAR(500) | | 评价内容 |
| images | VARCHAR(1000) | | 评价图片URL |
| create_time | DATETIME | NOT NULL | 创建时间 |

## 5. 接口设计

### 5.1 API设计原则
- 遵循RESTful API设计规范
- 使用JSON作为数据交换格式
- 统一错误处理和响应格式

### 5.2 主要API端点

#### 5.2.1 认证API
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/send-code` - 发送验证码
- `POST /api/auth/reset-password` - 重置密码
- `GET /api/auth/me` - 获取当前用户信息

#### 5.2.2 商品API
- `GET /api/products` - 获取商品列表
- `GET /api/products/{id}` - 获取商品详情
- `POST /api/products` - 创建商品
- `PUT /api/products/{id}` - 更新商品
- `DELETE /api/products/{id}` - 删除商品
- `PUT /api/products/{id}/status` - 更新商品状态
- `GET /api/products/search` - 搜索商品
- `POST /api/products/recognize-image` - AI识别商品图片

#### 5.2.3 交易API
- `POST /api/transactions` - 创建交易
- `GET /api/transactions/{id}` - 获取交易详情
- `PUT /api/transactions/{id}/status` - 更新交易状态
- `GET /api/transactions/buyer` - 获取买家交易记录
- `GET /api/transactions/seller` - 获取卖家交易记录

#### 5.2.4 活动API
- `GET /api/activities` - 获取活动列表
- `GET /api/activities/{id}` - 获取活动详情
- `POST /api/activities` - 创建活动
- `PUT /api/activities/{id}` - 更新活动
- `DELETE /api/activities/{id}` - 删除活动
- `POST /api/activities/{id}/participate` - 参与活动

#### 5.2.5 消息API
- `GET /api/messages/conversations` - 获取对话列表
- `GET /api/messages/conversation/{otherUserId}` - 获取对话消息
- `POST /api/messages` - 发送消息
- `GET /api/messages/unread/count` - 获取未读消息数

#### 5.2.6 评价API
- `POST /api/reviews` - 创建评价
- `GET /api/reviews/{reviewId}` - 获取评价详情
- `GET /api/reviews/reviewer/{reviewerId}` - 获取评价者的评价
- `GET /api/reviews/reviewee/{revieweeId}` - 获取被评价者的评价

#### 5.2.7 AI API
- `POST /api/chat` - 智能客服对话
- `POST /api/ai/generate-description` - 生成商品描述
- `POST /api/ai/optimize-description` - 优化商品描述

#### 5.2.8 其他API
- `GET /api/categories` - 获取分类列表
- `GET /api/search/hot` - 获取热门搜索
- `GET /api/recommend/home` - 首页推荐
- `GET /api/credit/me` - 获取用户信用
- `GET /api/favorites` - 获取收藏列表
- `POST /api/favorites/products/{productId}` - 添加收藏

## 6. 安全设计

### 6.1 认证机制
- 使用JWT进行身份认证
- 登录成功后返回访问令牌
- 访问令牌有效期：可配置

### 6.2 授权机制
- 基于角色的访问控制（RBAC）
- 使用Spring Security的@PreAuthorize注解进行方法级授权
- 实现细粒度的权限控制

### 6.3 数据安全
- 密码使用BCrypt加密存储
- 敏感数据传输使用HTTPS
- 防止SQL注入和XSS攻击
- 接口参数验证

### 6.4 跨域处理
- 使用Spring Boot的CORS配置允许跨域请求
- 限制允许的来源、方法和头部

## 7. 部署架构

### 7.1 开发环境部署
- Web前端：npm run dev（端口5173）
- 小程序H5：npm run dev:h5（端口5173）
- 小程序微信端：npm run dev:mp-weixin
- 后端：gradle bootRun（端口8083）
- 数据库：MySQL 8.0+

### 7.2 生产环境部署

```
┌─────────────────────────────────────────────────────────────┐
│                        Nginx (负载均衡)                      │
└─────────────────────────────┬───────────────────────────────┘
                              │
          ┌───────────────────┼───────────────────┐
          │                   │                   │
          ▼                   ▼                   ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   Web前端       │ │   小程序H5      │ │   后端服务集群   │
│  (Docker容器)   │ │  (Docker容器)   │ │ (Docker容器)    │
└─────────────────┘ └─────────────────┘ └────────┬────────┘
                                               │
                                               ▼
                                    ┌─────────────────────┐
                                    │     MySQL主从       │
                                    │      (集群)         │
                                    └─────────────────────┘

微信小程序端：
┌─────────────────┐     ┌─────────────────┐
│  微信小程序包   │────▶│   微信服务器    │
│ (mp-weixin)     │     │   (审核发布)    │
└─────────────────┘     └─────────────────┘
```

## 8. 性能优化

### 8.1 前端性能优化
- 组件懒加载
- 图片懒加载
- 资源压缩和CDN加速
- 路由缓存
- 减少HTTP请求

### 8.2 后端性能优化
- 数据库索引优化
- 缓存使用（Caffeine）
- 异步处理（Spring Async）
- 连接池配置

### 8.3 数据库性能优化
- 合理设计索引
- 查询优化
- 定期数据清理

## 9. 监控与日志

### 9.1 日志系统
- 使用SLF4J和Logback记录日志
- 不同环境配置不同的日志级别
- 日志文件定期轮换和清理

### 9.2 监控系统
- 服务健康检查
- 性能指标监控
- 异常报警

## 10. 已实现功能

### 10.1 用户系统
- 用户注册/登录（支持邮箱验证码）
- 密码找回
- 个人资料管理
- 头像上传
- 用户关注/粉丝系统

### 10.2 商品系统
- 商品发布/编辑/删除
- 多图片上传
- 商品分类管理
- 商品状态管理（待审核/已通过/已拒绝）
- 多维度筛选（价格、校区、成色、品牌等）
- 商品收藏

### 10.3 交易系统
- 交易创建
- 交易状态管理（待确认/进行中/已完成/已取消）
- 交易方式（当面交易/快递配送）
- 买家/卖家交易记录

### 10.4 活动系统
- 活动创建/编辑/删除
- 活动参与/取消
- 活动评论
- 活动数据统计

### 10.5 评价系统
- 交易评价（1-5星）
- 评价回复
- 评价举报

### 10.6 消息系统
- 私信功能
- 群组聊天
- 消息已读/未读
- WebSocket实时通信

### 10.7 AI功能
- AI智能客服
- AI商品描述生成
- AI商品图片识别

### 10.8 其他功能
- 搜索功能（关键词搜索、搜索历史、热门搜索）
- 推荐系统（首页推荐、相关商品推荐）
- 信用系统（用户信用评分、信用等级规则）
- 虚拟试穿功能
- 管理后台（用户管理、商品审核、数据统计、系统配置）
- Excel数据导出

### 10.9 小程序端功能
- 用户登录（账号密码登录 + 微信小程序登录）
- 商品浏览与搜索
- 商品发布与管理
- 购物车功能
- 消息通知与聊天
- 校园活动浏览
- 个人中心管理

## 11. 最新优化功能（2024）

### 11.1 数据可视化大屏
- 实时数据统计展示
- 交易数据统计（成交量、成交额趋势）
- 用户数据统计（DAU、MAU、增长趋势）
- 商品数据统计（热门分类、浏览排行）
- 校园特色数据（各校区交易分布）
- 技术实现：StatisticsController、StatisticsService、Statistics.vue

### 11.2 商品状态流转优化
- 商品预订功能（24小时有效期）
- 自动释放过期预订（定时任务）
- 完整的状态流转（在售→已预订→交易中→已售出）
- 预订状态通知
- 技术实现：ReservationController、ReservationService、ReservationScheduler

### 11.3 智能推荐增强
- 基于用户行为的个性化推荐
- 协同过滤推荐算法
- 热门/新品/降价商品推荐
- 相似商品推荐
- 技术实现：RecommendationController、RecommendationService

### 11.4 消息通知系统完善
- 消息模板系统
- 消息分类管理（系统/交易/活动/互动）
- 批量操作功能（批量已读、批量删除）
- 模板化消息生成
- 技术实现：MessageTemplate、MessageTemplateService

### 11.5 前端交互优化
- 骨架屏加载效果
- 搜索体验优化（搜索历史、热门搜索）
- 商品发布流程优化
- 响应式布局优化
- 技术实现：SkeletonLoader.vue、LoadingAnimation.vue、PostProduct.vue

### 11.6 单元测试
- Controller层测试覆盖
- Service层测试覆盖
- 测试覆盖率 > 70%
- 技术实现：ProductControllerTest、ProductServiceTest等11个测试文件
