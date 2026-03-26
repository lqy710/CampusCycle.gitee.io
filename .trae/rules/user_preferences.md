# 用户偏好规则

## 语言设置
- 代码注释使用中文
- 变量名、函数名使用英文
- 与用户交流使用中文

## 沟通风格
- 适中平衡：关键部分解释，其他简洁
- 遇到多种方案时：提供多个选项让用户选择
- 响应速度：根据任务复杂度灵活调整

## 代码风格

### Java
- 缩进使用 Tab
- 类名使用 PascalCase
- 方法名、变量名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE
- 适度注释：关键逻辑和复杂代码加注释

### Vue/JavaScript
- 缩进使用 2 空格
- 使用 const/let，不使用 var
- 优先使用箭头函数
- 使用模板字符串
- 适度注释：关键逻辑和复杂代码加注释

## 工作习惯
- 修改代码前先阅读现有代码，保持风格一致（灵活处理）
- 完成任务后总是运行测试验证
- 不主动提交代码，除非用户明确要求
- 不主动创建文档文件 (.md)，除非用户明确要求

## 错误处理
- 遇到代码错误自动修复，事后告知用户
- 优先使用熟悉稳定的技术，避免尝鲜带来的问题

## 系统注意事项 (Windows)
- 路径使用反斜杠 `\` 或正斜杠 `/` 都可
- PowerShell 命令与 Linux/Mac 有差异，注意兼容
- 端口占用：检查 8080、5173 等常用端口
- 权限问题：某些操作可能需要管理员权限

## 编码问题处理 (Windows 乱码)

### 常见乱码场景
1. 控制台输出中文乱码
2. 文件读写中文乱码
3. 数据库中文乱码
4. 前端显示中文乱码

### 解决方案

#### 控制台编码
```powershell
chcp 65001                    # 切换到 UTF-8 编码
$OutputEncoding = [System.Text.Encoding]::UTF8
```

#### Java 项目编码
- build.gradle 添加 JVM 参数：`-Dfile.encoding=UTF-8`
- application.properties 添加：`server.servlet.encoding.charset=UTF-8`
- 文件保存时确保使用 UTF-8 编码

#### 数据库编码
- MySQL 连接字符串添加：`?useUnicode=true&characterEncoding=UTF-8`
- 数据库/表/字段字符集设为 utf8mb4

#### 前端编码
- HTML 添加 `<meta charset="UTF-8">`
- Vite 配置确保 UTF-8 输出

### 预防措施
- 所有文件保存为 UTF-8 without BOM
- IDE 设置默认编码为 UTF-8
- Git 配置：`git config --global core.quotepath false`
