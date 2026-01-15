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

- **用户管理**：注册、登录、个人资料管理
- **商品管理**：发布、浏览、搜索、编辑、删除商品
- **分类浏览**：按分类查看商品
- **搜索功能**：关键词搜索、搜索历史、热门搜索
- **消息系统**：买卖双方即时沟通（基于WebSocket实时通信，当前已临时禁用）
- **交易管理**：交易发起、状态追踪
- **评价系统**：商品评价与反馈
- **AI智能描述**：基于ZhipuAI API自动生成商品描述

## 🛠️ 技术栈

### 前端技术栈
- **框架**：Vue 3.5.24
- **构建工具**：Vite 6.0.0
- **路由管理**：Vue Router 4.6.3
- **状态管理**：Pinia 3.0.4
- **UI组件库**：Element Plus 2.12.0
- **HTTP客户端**：Axios 1.13.2
- **图标库**：@element-plus/icons-vue 2.3.2
- **WebSocket客户端**：@stomp/stompjs 7.2.1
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
│   │   │   │           ├── common/     # 通用类
│   │   │   │           ├── config/     # 配置类
│   │   │   │           ├── controller/ # 控制器
│   │   │   │           ├── dto/        # 数据传输对象
│   │   │   │           ├── entity/     # 实体类
│   │   │   │           ├── init/       # 数据初始化
│   │   │   │           ├── repository/ # 数据访问
│   │   │   │           ├── security/   # 安全配置
│   │   │   │           ├── service/    # 业务逻辑（包括AI服务）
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
- Gradle >= 8.0 或 Maven >= 3.6.0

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

后端服务将在 `http://localhost:8080` 启动。如果遇到端口冲突，可以指定其他端口：
```bash
# 使用Gradle指定端口
# Linux/Mac系统
./gradlew bootRun --args='--server.port=8081'
# Windows系统
gradlew.bat bootRun --args='--server.port=8081'

# 或运行JAR文件时指定端口
java -Dserver.port=8081 -jar build/libs/campus-cycle-0.0.1-SNAPSHOT.jar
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

打开浏览器访问前端地址（根据终端输出的实际地址，例如 `http://localhost:5176`）。后端API可通过 `http://localhost:8080` 访问。

## 🤖 AI功能配置

CampusCycle 集成了智能商品描述生成功能，基于ZhipuAI API实现。

### 配置说明

1. **获取ZhipuAI API Key**
   - 访问 [ZhipuAI官网](https://www.zhipuai.cn/) 注册账号
   - 创建应用并获取API Key

2. **配置API Key**
   - 在 `backend/src/main/resources/application.properties` 中配置：
     ```properties
     # 智谱AI配置
     ai.zhipuai.enabled=true
     ai.zhipuai.api-key=your-api-key-here
     ai.zhipuai.api-url=https://open.bigmodel.cn/api/paas/v4/chat/completions
     ai.zhipuai.text-model=glm-4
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

### 注意事项

- 📡 需要网络连接，所有生成通过API调用完成
- 🔒 API Key请妥善保管，不要泄露
- 📊 支持两种AI模型：文本生成模型和图片识别模型
- ⚡ 响应速度快，用户体验好
- ✅ 适合校园二手交易平台场景

## 📚 文档

- [项目需求文档](project_requirements.md)
- [技术架构文档](technical_architecture.md)
- [API设计文档](api_design.md)
- [数据库设计文档](database_design.md)
- [数据库初始化脚本](database_init.sql.md)
- [前端开发文档](frontend/README.md)
- [AI集成建议](ai_integration_suggestions.md)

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

# 使用Gradle运行后端（确保端口8080未被占用）
# Linux/Mac系统
./gradlew bootRun
# Windows系统
gradlew.bat bootRun

# 使用Maven运行后端
# 所有系统通用
mvn spring-boot:run

# 如果端口8080已被占用，可以使用其他端口
# 使用Gradle指定端口
# Linux/Mac系统
./gradlew bootRun --args='--server.port=8081'
# Windows系统
gradlew.bat bootRun --args='--server.port=8081'

# 使用Maven指定端口
# 所有系统通用
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"

# 使用Gradle构建Jar包
# Linux/Mac系统
./gradlew clean build -x test
# Windows系统
gradlew.bat clean build -x test

# 运行已构建的Jar包
java -jar build/libs/campus-cycle-0.0.1-SNAPSHOT.jar

# 使用Gradle运行单元测试
# Linux/Mac系统
./gradlew test
# Windows系统
gradlew.bat test

# 使用Maven运行单元测试
# 所有系统通用
mvn test
```

## 🤝 贡献指南

1. Fork 仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 📞 联系方式

- 项目负责人: [Your Name](mailto:your.email@example.com)
- 团队成员: [Team Members](team.md)

## 🙏 致谢

- 感谢所有为本项目做出贡献的开发者
- 感谢使用本项目的用户

---

**CampusCycle** - 让闲置物品流动起来，让校园生活更精彩！
