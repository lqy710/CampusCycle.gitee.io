# 项目规则

## 技术栈

### 后端 (Spring Boot)
- Java 21
- Spring Boot 3.1.0
- Spring Data JPA + MySQL
- Spring Security + JWT
- Spring WebSocket
- Lombok
- Caffeine Cache

### 前端 (Vue 3)
- Vue 3.5 + Vite 6
- Element Plus UI
- Pinia 状态管理
- Vue Router
- Axios HTTP 客户端
- ECharts 图表
- WebSocket (STOMP)

## 项目结构

```
CampusCycle/
├── backend/              # Spring Boot 后端
│   ├── src/main/java/com/campuscycle/
│   │   ├── controller/   # REST API 控制器
│   │   ├── service/      # 业务逻辑层
│   │   ├── repository/   # 数据访问层
│   │   ├── entity/       # JPA 实体
│   │   ├── dto/          # 数据传输对象
│   │   ├── config/       # 配置类
│   │   ├── security/     # 安全配置
│   │   └── utils/        # 工具类
│   └── src/main/resources/
│       └── application.properties
├── frontend/             # Vue 3 前端
│   └── src/
│       ├── views/        # 页面组件
│       ├── components/   # 通用组件
│       ├── api/          # API 请求
│       ├── stores/       # Pinia 状态
│       ├── router/       # 路由配置
│       └── utils/        # 工具函数
```

## 常用命令

### 后端
```bash
cd backend
./gradlew build          # 构建项目
./gradlew test           # 运行测试
./gradlew bootRun        # 启动服务 (端口 8080)
```

### 前端
```bash
cd frontend
npm install              # 安装依赖
npm run dev              # 启动开发服务器
npm run build            # 构建生产版本
```

## 代码规范

### Java
- 使用 Lombok 减少样板代码 (@Data, @Getter, @Setter, @Builder 等)
- Controller 返回 ResponseResult<T> 统一响应格式
- Service 层定义接口 + impl 包实现
- 使用 @Transactional 管理事务
- 异常使用 BusinessException 抛出

### Vue
- 使用 Composition API (setup 语法糖)
- 使用 Pinia 管理全局状态
- API 请求统一放在 api/ 目录
- 使用 Element Plus 组件库

## API 规范

- RESTful 风格
- 统一响应格式: `{ code, message, data }`
- JWT Token 认证 (Header: Authorization: Bearer <token>)
- API 文档: /swagger-ui.html
