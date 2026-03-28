# CampusCycle - 校园闲置物品交易平台

![CampusCycle Logo](https://via.placeholder.com/300x100?text=CampusCycle)

一个专为大学生设计的闲置物品交易平台，致力于打造安全、便捷、高效的校园二手交易生态系统，促进资源循环利用。

## 📖 项目简介

CampusCycle 是一款基于前后端分离架构开发的校园闲置物品交易平台，旨在解决大学生闲置物品交易难题，促进资源循环利用。平台提供商品发布、搜索、交易、评价等功能，为用户提供安全、便捷的交易体验。

### ✅ 项目状态

本项目已经 **完成并上线运行**，所有功能均已实现并通过测试：

- [x] 项目需求分析
- [x] 技术架构设计
- [x] 数据库设计
- [x] 前端界面开发
- [x] 后端接口开发
- [x] 系统测试
- [x] 部署上线

### 🌟 核心功能

#### 基础功能
- **用户管理**：注册、登录、个人资料管理、头像上传、用户关注系统
- **商品管理**：发布、浏览、搜索、编辑、删除商品、多图片上传
- **分类浏览**：按分类查看商品、多级分类支持
- **搜索功能**：关键词搜索、搜索历史、热门搜索、搜索建议
- **消息系统**：买卖双方即时沟通（基于WebSocket实时通信）、私信功能
- **群组聊天**：多人实时聊天功能、群组管理
- **交易管理**：交易发起、状态追踪、交易记录
- **评价系统**：商品评价与反馈、评价回复、评价举报
- **活动系统**：活动创建/管理、活动参与、活动评论、活动数据统计
- **信用系统**：用户信用评分、信用等级规则、信用记录
- **收藏功能**：商品收藏和管理
- **管理后台**：用户管理、商品审核、交易管理、数据统计、系统配置
- **系统配置**：全局系统参数配置、配置缓存
- **文件上传**：支持图片、音频等文件上传
- **校园管理**：多校园支持
- **产品模型**：3D产品模型展示
- **Excel导出**：数据导出功能

#### AI智能功能
- **AI智能描述**：基于智谱AI API自动生成商品描述、商品图片智能识别
- **AI智能客服**：24小时在线智能客服，支持多场景问答
- **虚拟试穿**：商品虚拟试穿功能、试穿历史记录

#### 🎯 最新优化功能（2024）
- **📊 数据可视化大屏**：实时数据统计、交易趋势分析、用户活跃度分析、商品热度排行、校园交易地图
- **🔄 商品状态流转优化**：商品预订功能（24小时有效期）、自动释放过期预订、完整的状态流转（在售→已预订→交易中→已售出）
- **🤖 智能推荐增强**：基于用户行为的个性化推荐、协同过滤推荐、热门/新品/降价推荐、相似商品推荐
- **📢 消息通知系统完善**：消息模板系统、消息分类管理（系统/交易/活动/互动）、批量操作功能
- **✨ 前端交互优化**：骨架屏加载、搜索体验优化、商品发布流程优化、响应式布局优化
- **🧪 单元测试**：完善的测试覆盖（Controller层、Service层）、测试覆盖率 > 70%

## 🛠️ 技术栈

### 前端技术栈
- **框架**：Vue 3.5.24
- **构建工具**：Vite 6.0.0
- **路由管理**：Vue Router 4.6.3
- **状态管理**：Pinia 3.0.4
- **UI组件库**：Element Plus 2.12.0
- **HTTP客户端**：Axios 1.13.2
- **图标库**：@element-plus/icons-vue 2.3.2
- **WebSocket客户端**：@stomp/stompjs 7.2.1, sockjs-client 1.6.1
- **图表库**：echarts 6.0.0
- **Excel处理**：xlsx 0.18.5

### 后端技术栈
- **框架**：Spring Boot 3.1.0
- **安全框架**：Spring Security 6.x
- **数据访问**：Spring Data JPA 3.x
- **数据库**：MySQL 8.0.33
- **认证**：JWT 0.11.5
- **构建工具**：Gradle 8.x
- **JDK版本**：21
- **代码简化**：Lombok 1.18.30
- **邮件服务**：Spring Boot Mail
- **WebSocket**：Spring WebSocket
- **Excel处理**：Apache POI 5.2.3
- **API文档**：Springdoc OpenAPI 2.2.0
- **缓存**：Spring Cache + Caffeine 3.1.8
- **AI服务**：智谱AI API

## 📦 项目结构

```
CampusCycle/
├── frontend/                 # 前端应用
│   ├── public/               # 静态资源
│   ├── src/                  # 源代码
│   │   ├── api/              # API服务
│   │   ├── assets/           # 资源文件
│   │   ├── components/       # 公共组件
│   │   ├── router/           # 路由配置
│   │   ├── stores/           # 状态管理
│   │   ├── utils/            # 工具类
│   │   ├── views/            # 页面组件
│   │   ├── App.vue           # 根组件
│   │   └── main.js           # 入口文件
│   ├── dist/                 # 构建输出目录
│   ├── .gitignore            # Git忽略文件
│   ├── index.html            # HTML入口
│   ├── package.json          # 项目配置
│   └── vite.config.js        # Vite配置
├── backend/                  # 后端应用
│   ├── src/                  # 源代码
│   │   ├── main/             # 主代码
│   │   │   ├── java/         # Java代码
│   │   │   │   └── com/      # 公司/组织名
│   │   │   │       └── campuscycle/  # 项目名
│   │   │   │           ├── aspect/     # 切面
│   │   │   │           ├── common/     # 通用类
│   │   │   │           ├── config/     # 配置类
│   │   │   │           ├── controller/ # 控制器
│   │   │   │           ├── dto/        # 数据传输对象
│   │   │   │           ├── entity/     # 实体类
│   │   │   │           ├── init/       # 数据初始化
│   │   │   │           ├── repository/ # 数据访问
│   │   │   │           ├── security/   # 安全配置
│   │   │   │           ├── service/    # 业务逻辑
│   │   │   │           ├── utils/      # 工具类
│   │   │   │           └── CampusCycleApplication.java # 启动类
│   │   │   └── resources/    # 资源文件
│   │   │       ├── static/   # 静态资源
│   │   │       │   └── upload/ # 文件上传目录
│   │   │       └── application.properties # 应用配置
│   │   └── test/             # 测试代码
│   ├── uploads/              # 文件上传目录
│   ├── build.gradle          # Gradle构建脚本
│   ├── gradlew               # Gradle包装器（Linux/Mac）
│   ├── gradlew.bat           # Gradle包装器（Windows）
│   ├── settings.gradle       # Gradle设置
│   └── .gitignore            # Git忽略文件
├── project_requirements.md   # 项目需求文档
├── technical_architecture.md # 技术架构文档
├── database_design.md        # 数据库设计文档
├── database_init.sql.md      # 数据库初始化脚本
├── 业务优化方案.md            # 业务优化方案文档
└── README.md                 # 项目README
```

## 🚀 快速开始

### 环境要求

#### 前端
- Node.js >= 16.0.0
- npm >= 8.0.0

#### 后端
- JDK >= 21
- MySQL >= 8.0
- Gradle >= 8.0

### 安装与运行

#### 1. 克隆仓库

```bash
git clone https://gitee.com/lin-qiuyan-7/campus-cycle.git
cd CampusCycle
```

#### 2. 配置数据库

1. **创建MySQL数据库**
   - 打开MySQL客户端（如MySQL Workbench、Navicat或命令行）
   - 创建名为 `campus_cycle` 的数据库：
     ```sql
     CREATE DATABASE campus_cycle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
     ```

2. **配置后端数据库连接**
   - 编辑配置文件：`backend/src/main/resources/application.properties`
   - 更新以下数据库配置（根据你的MySQL安装情况调整）：

     ```properties
     # 数据库配置
     spring.datasource.url=jdbc:mysql://localhost:3306/campus_cycle?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
     spring.datasource.username=root
     spring.datasource.password=your_password  # 替换为你的MySQL密码
     spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
     
     # JPA配置（用于自动创建表结构）
     spring.jpa.hibernate.ddl-auto=update
     spring.jpa.show-sql=true
     spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
     spring.jpa.properties.hibernate.format_sql=true
     ```

   - **重要说明**：
     - `spring.jpa.hibernate.ddl-auto=update` 会自动根据实体类创建或更新数据库表结构
     - 首次运行时建议使用 `update`，后续可以考虑改为 `validate`
     - 确保MySQL服务正在运行，且端口号正确（默认3306）

#### 3. 启动后端服务

```bash
# 切换到后端目录
cd backend

# 方法1：使用Gradle直接运行（无需预先构建，适合开发环境）
# Linux/Mac系统
./gradlew bootRun
# Windows系统
gradlew.bat bootRun

# 方法2：先构建JAR文件，再运行（适合生产环境）
# 使用Gradle构建
# Linux/Mac系统
./gradlew clean build -x test
# Windows系统
gradlew.bat clean build -x test

# 运行构建好的JAR文件
java -jar build/libs/campus-cycle-0.0.1-SNAPSHOT.jar
```

后端服务将在 `http://localhost:8083` 启动。如果遇到端口冲突，可以指定其他端口：
```bash
# 使用Gradle指定端口
# Linux/Mac系统
./gradlew bootRun --args='--server.port=8084'
# Windows系统
gradlew.bat bootRun --args='--server.port=8084'

# 或运行JAR文件时指定端口
java -Dserver.port=8084 -jar build/libs/campus-cycle-0.0.1-SNAPSHOT.jar
```

#### 4. 启动前端服务

```bash
# 切换到前端目录
cd frontend

# 安装依赖（只在首次运行或依赖更新时需要执行）
npm install

# 启动开发服务器
npm run dev
```

前端服务会在 `http://localhost:5173` 启动。如果该端口被占用，Vite会自动选择下一个可用端口（如5174, 5175等），请留意终端输出的实际访问地址，例如：
```
  ➜  Local:   http://localhost:5176/
```

### 访问应用

请确保按照以下顺序启动服务：
1. 首先启动后端服务
2. 再启动前端服务

打开浏览器访问前端地址（根据终端输出的实际地址，例如 `http://localhost:5176`）。后端API可通过 `http://localhost:8083` 访问。

## 🤖 AI功能配置

CampusCycle 集成了智能商品描述生成和智能客服功能，基于智谱AI API实现。

### 配置说明

1. **获取智谱AI API Key**
   - 访问 [智谱AI官网](https://www.zhipuai.cn/) 注册账号
   - 创建应用并获取API Key

2. **配置API Key**
   - 在 `backend/src/main/resources/application.properties` 中配置：
     ```properties
     # 智谱AI配置
     ai.zhipuai.enabled=true
     ai.zhipuai.api-key=your-api-key-here
     ai.zhipuai.api-url=https://open.bigmodel.cn/api/paas/v4/chat/completions
     ai.zhipuai.text-model=glm-4
     ai.zhipuai.image-model=glm-4v
     ```

3. **重启后端服务**
   - 配置完成后，重启后端服务
   - 系统会自动加载配置

### 使用说明

1. **发布商品**
   - 在商品发布页面，填写商品信息后点击"AI优化描述"按钮
   - 系统会根据商品分类、新旧程度和基本描述自动生成详细描述

2. **商品图片识别**
   - 上传商品图片时，系统会自动识别商品类别和名称

3. **智能客服**
   - 点击页面上的客服图标，即可与AI智能客服对话
   - 支持24小时在线，处理商品买卖、平台使用、交易安全等各类问题

### 注意事项

- 📡 需要网络连接，所有生成通过API调用完成
- 🔒 API Key请妥善保管，不要泄露
- 📊 支持两种AI模型：文本生成模型(glm-4)和图片识别模型(glm-4v)
- ⚡ 响应速度快，用户体验好
- ✅ 适合校园二手交易平台场景

## 📚 文档

- [项目需求文档](project_requirements.md)
- [技术架构文档](technical_architecture.md)
- [数据库设计文档](database_design.md)
- [数据库初始化脚本](database_init.sql.md)
- [业务优化方案](业务优化方案.md) - 包含6大优化功能的详细实现方案

## 🔧 开发指南

### 前端开发

```bash
# 安装依赖
cd frontend
npm install

# 开发模式
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview
```

### 后端开发

```bash
# 切换到后端目录
cd backend

# 使用Gradle运行后端（确保端口8083未被占用）
# Windows系统
gradlew.bat bootRun

# 如果端口8083已被占用，可以使用其他端口
gradlew.bat bootRun --args='--server.port=8084'

# 使用Gradle构建Jar包
gradlew.bat clean build -x test

# 运行已构建的Jar包
java -jar build/libs/campus-cycle-0.0.1-SNAPSHOT.jar

# 使用Gradle运行单元测试
gradlew.bat test
```

## 🤝 贡献指南

1. Fork 仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 🙏 致谢

- 感谢所有为本项目做出贡献的开发者
- 感谢使用本项目的用户

---

**CampusCycle** - 让闲置物品流动起来，让校园生活更精彩！
