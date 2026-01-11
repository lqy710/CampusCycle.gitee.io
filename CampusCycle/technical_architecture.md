# 校园闲置物品交易平台技术架构文档

## 1. 技术栈选型

### 1.1 前端技术栈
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
| echarts | 6.0.0 | 图表库 | 强大的数据可视化图表库 |
| xlsx | 0.18.5 | Excel处理 | 支持Excel文件的导入导出 |

### 1.2 后端技术栈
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
| ZhipuAI API | - | AI功能 | 提供智能商品描述生成和图片识别功能 |

### 1.3 开发工具
| 工具 | 用途 |
|------|------|
| IntelliJ IDEA | 后端开发IDE |
| VS Code | 前端开发IDE |
| Git | 版本控制 |
| Postman | API测试 |
| MySQL Workbench | 数据库管理 |

## 2. 系统架构设计

### 2.1 整体架构
采用前后端分离架构，前端和后端通过RESTful API进行通信。

```
┌─────────────────┐     ┌─────────────────┐
│   前端应用      │────▶│   后端服务      │
│  (Vue 3 + Vite) │◀────│ (Spring Boot)   │
└─────────────────┘     └────────┬────────┘
                                 │
                                 ▼
                           ┌─────────────────┐
                           │   数据库        │
                           │   (MySQL)       │
                           └─────────────────┘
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

### 3.1 前端模块

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 路由管理 | 页面路由配置 | src/router/index.js |
| 状态管理 | 全局状态管理（用户、商品） | src/stores/ |
| 组件库 | 公共组件 | src/components/ |
| 页面组件 | 页面实现（首页、登录、注册等） | src/views/ |
| 静态资源 | 图片、图标等静态文件 | src/assets/ |
| 根组件 | 应用入口组件 | src/App.vue |
| 入口文件 | Vue应用初始化 | src/main.js |
| 全局样式 | 应用全局样式 | src/style.css |

### 3.2 后端模块

| 模块 | 主要职责 | 文件位置 |
|------|----------|----------|
| 控制器 | REST API实现 | src/main/java/com/campuscycle/controller/ |
| 服务 | 业务逻辑实现（包括AI服务） | src/main/java/com/campuscycle/service/ |
| 数据访问 | 数据库操作 | src/main/java/com/campuscycle/repository/ |
| 实体 | 数据库实体映射 | src/main/java/com/campuscycle/entity/ |
| 数据传输对象 | API请求/响应数据格式 | src/main/java/com/campuscycle/dto/ |
| 配置 | 系统配置 | src/main/java/com/campuscycle/config/ |
| 工具 | 通用工具类 | src/main/java/com/campuscycle/utils/ |
| 安全 | JWT认证和安全配置 | src/main/java/com/campuscycle/security/ |
| 通用组件 | 全局异常处理、响应结果 | src/main/java/com/campuscycle/common/ |
| 数据初始化 | 系统初始化数据加载 | src/main/java/com/campuscycle/init/ |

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
|  Transaction   |       |    Review      |       | content        |       |   SearchHistory |
+----------------+       +----------------+       | createTime     |       +----------------+
| id (PK)        |       | id (PK)        |       +----------------+       | id (PK)        |
| buyerId (FK)   |       | rating         |                                 | userId (FK)    |
| sellerId (FK)  |       | content        |                                 | keyword        |
| productId (FK) |       | createTime     |                                 | searchTime     |
| status         |       | productId (FK) |                                 +----------------+
| createTime     |       | transactionId  |
| updateTime     |       +----------------+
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
| create_time | DATETIME | NOT NULL | 创建时间 |
| update_time | DATETIME | NOT NULL | 更新时间 |

#### 4.2.2 商品表 (product)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 商品ID |
| title | VARCHAR(100) | NOT NULL | 商品标题 |
| description | TEXT | NOT NULL | 商品描述 |
| price | DECIMAL(10,2) | NOT NULL | 商品价格 |
| status | VARCHAR(20) | NOT NULL | 商品状态 |
| images | JSON | | 商品图片URL数组 |
| create_time | DATETIME | NOT NULL | 创建时间 |
| update_time | DATETIME | NOT NULL | 更新时间 |
| user_id | BIGINT | NOT NULL, FOREIGN KEY | 发布者ID |
| category_id | BIGINT | NOT NULL, FOREIGN KEY | 分类ID |

#### 4.2.3 分类表 (category)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 分类ID |
| name | VARCHAR(50) | NOT NULL, UNIQUE | 分类名称 |
| icon | VARCHAR(255) | | 分类图标 |

#### 4.2.4 交易表 (transaction)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 交易ID |
| buyer_id | BIGINT | NOT NULL, FOREIGN KEY | 买家ID |
| seller_id | BIGINT | NOT NULL, FOREIGN KEY | 卖家ID |
| product_id | BIGINT | NOT NULL, FOREIGN KEY | 商品ID |
| status | VARCHAR(20) | NOT NULL | 交易状态 |
| create_time | DATETIME | NOT NULL | 创建时间 |
| update_time | DATETIME | NOT NULL | 更新时间 |

#### 4.2.5 评价表 (review)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 评价ID |
| rating | INT | NOT NULL | 评分 (1-5) |
| content | TEXT | | 评价内容 |
| create_time | DATETIME | NOT NULL | 创建时间 |
| product_id | BIGINT | NOT NULL, FOREIGN KEY | 商品ID |
| transaction_id | BIGINT | NOT NULL, FOREIGN KEY | 交易ID |

#### 4.2.6 消息表 (message)
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 消息ID |
| sender_id | BIGINT | NOT NULL, FOREIGN KEY | 发送者ID |
| receiver_id | BIGINT | NOT NULL, FOREIGN KEY | 接收者ID |
| content | TEXT | NOT NULL | 消息内容 |
| create_time | DATETIME | NOT NULL | 创建时间 |

## 5. 接口设计

### 5.1 API设计原则
- 遵循RESTful API设计规范
- 使用JSON作为数据交换格式
- 统一错误处理和响应格式
- 版本化API

### 5.2 主要API端点

#### 5.2.1 用户API
- `POST /api/v1/users/register` - 用户注册
- `POST /api/v1/users/login` - 用户登录
- `GET /api/v1/users/profile` - 获取用户信息
- `PUT /api/v1/users/profile` - 更新用户信息
- `PUT /api/v1/users/password` - 修改密码

#### 5.2.2 商品API
- `POST /api/v1/products` - 发布商品
- `GET /api/v1/products` - 获取商品列表
- `GET /api/v1/products/{id}` - 获取商品详情
- `PUT /api/v1/products/{id}` - 更新商品信息
- `DELETE /api/v1/products/{id}` - 删除商品
- `GET /api/v1/users/{userId}/products` - 获取用户发布的商品

#### 5.2.3 分类API
- `GET /api/v1/categories` - 获取所有分类

#### 5.2.4 搜索API
- `GET /api/v1/search/products` - 搜索商品
- `POST /api/v1/search/history` - 保存搜索历史
- `GET /api/v1/search/history` - 获取搜索历史
- `DELETE /api/v1/search/history` - 删除搜索历史
- `GET /api/v1/search/hot` - 获取热门搜索

#### 5.2.5 消息API
- `GET /api/v1/messages` - 获取消息列表
- `POST /api/v1/messages` - 发送消息
- `GET /api/v1/messages/conversation/{userId}` - 获取与指定用户的对话

#### 5.2.6 交易API
- `POST /api/v1/transactions` - 发起交易
- `GET /api/v1/transactions` - 获取交易列表
- `GET /api/v1/transactions/{id}` - 获取交易详情
- `PUT /api/v1/transactions/{id}/status` - 更新交易状态

#### 5.2.7 评价API
- `POST /api/v1/reviews` - 提交评价
- `GET /api/v1/products/{productId}/reviews` - 获取商品评价

## 6. 安全设计

### 6.1 认证机制
- 使用JWT进行身份认证
- 登录成功后返回访问令牌和刷新令牌
- 访问令牌有效期较短（1小时），刷新令牌有效期较长（7天）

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
- 前端：npm run dev
- 后端：gradle bootRun
- 数据库：MySQL 8.0+

### 7.2 生产环境部署

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│   Nginx         │────▶│   前端应用      │     │   后端服务集群   │
│  (负载均衡)     │◀────│  (Docker容器)   │◀────│ (Docker容器)    │
└─────────────────┘     └─────────────────┘     └────────┬────────┘
                                                          │
                                                          ▼
                                                    ┌─────────────────┐
                                                    │   MySQL主从     │
                                                    │   (集群)        │
                                                    └─────────────────┘
```

### 7.3 CI/CD流程
- 使用GitHub Actions进行持续集成
- 自动构建和测试
- 自动部署到生产环境

## 8. 性能优化

### 8.1 前端性能优化
- 组件懒加载
- 图片懒加载
- 资源压缩和CDN加速
- 路由缓存
- 减少HTTP请求

### 8.2 后端性能优化
- 数据库索引优化
- 缓存使用（Redis）
- 异步处理（Spring Async）
- 连接池配置
- API限流

### 8.3 数据库性能优化
- 合理设计索引
- 分库分表（未来扩展）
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

## 10. 未来扩展

- 支持微信登录
- 实现支付功能
- 增加商品推荐算法
- 支持视频上传
- 增加管理员后台
- 实现移动端APP