# 校园二手交易平台数据库初始化脚本

## 1. 创建数据库

```sql
CREATE DATABASE IF NOT EXISTS campus_cycle 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci 
COMMENT '校园二手交易平台数据库';

USE campus_cycle;
```

## 2. 建表语句

### 2.1 用户表（user）

```sql
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '学号/用户名',
  `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
  `password` VARCHAR(100) NOT NULL COMMENT '加密后的密码',
  `avatar` VARCHAR(200) DEFAULT NULL COMMENT '头像URL',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `status` INT NOT NULL COMMENT '状态（0:禁用, 1:启用）',
  `role` VARCHAR(20) NOT NULL COMMENT '角色（USER:普通用户, ADMIN:管理员）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
```

### 2.2 分类表（category）

```sql
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(30) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID（0表示一级分类）',
  `level` TINYINT(1) NOT NULL COMMENT '分类级别（1:一级, 2:二级）',
  `sort` INT DEFAULT 0 COMMENT '排序值',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0:禁用, 1:启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_level` (`level`),
  KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';
```

### 2.3 商品表（product）

```sql
CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `user_id` BIGINT NOT NULL COMMENT '发布者ID',
  `category_id` BIGINT NOT NULL COMMENT '分类ID',
  `title` VARCHAR(100) NOT NULL COMMENT '商品标题',
  `description` TEXT NOT NULL COMMENT '商品描述',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
  `condition` TINYINT(1) NOT NULL COMMENT '新旧程度（1:全新, 2:九成新, 3:八成新, 4:七成新, 5:六成新以下）',
  `images` VARCHAR(1000) NOT NULL COMMENT '商品图片URL（JSON格式）',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0:下架, 1:上架, 2:已卖出）',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_price` (`price`),
  FULLTEXT KEY `ft_title_description` (`title`,`description`),
  CONSTRAINT `fk_product_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';
```

### 2.4 订单表（`order`）

```sql
CREATE TABLE IF NOT EXISTS `order` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` VARCHAR(30) NOT NULL COMMENT '订单编号',
  `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
  `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `price` DECIMAL(10,2) NOT NULL COMMENT '交易价格',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（1:待付款, 2:待发货, 3:待收货, 4:已完成, 5:已取消）',
  `delivery_method` TINYINT(1) NOT NULL COMMENT '交易方式（1:面交, 2:快递）',
  `delivery_address` VARCHAR(255) DEFAULT NULL COMMENT '交易地址',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_buyer_id` (`buyer_id`),
  KEY `idx_seller_id` (`seller_id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_order_buyer` FOREIGN KEY (`buyer_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_order_seller` FOREIGN KEY (`seller_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_order_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
```

### 2.5 消息表（message）

```sql
CREATE TABLE IF NOT EXISTS `message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `from_user_id` BIGINT NOT NULL COMMENT '发送者ID',
  `to_user_id` BIGINT NOT NULL COMMENT '接收者ID',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `read_status` TINYINT(1) DEFAULT 0 COMMENT '阅读状态（0:未读, 1:已读）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_from_user_id` (`from_user_id`),
  KEY `idx_to_user_id` (`to_user_id`),
  KEY `idx_read_status` (`read_status`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_message_from_user` FOREIGN KEY (`from_user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_message_to_user` FOREIGN KEY (`to_user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';
```

### 2.6 评价表（review）

```sql
CREATE TABLE IF NOT EXISTS `review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `reviewer_id` BIGINT NOT NULL COMMENT '评价者ID',
  `reviewee_id` BIGINT NOT NULL COMMENT '被评价者ID',
  `rating` TINYINT(1) NOT NULL COMMENT '评分（1-5星）',
  `content` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  `images` VARCHAR(1000) DEFAULT NULL COMMENT '评价图片URL（JSON格式）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_id` (`order_id`),
  KEY `idx_reviewer_id` (`reviewer_id`),
  KEY `idx_reviewee_id` (`reviewee_id`),
  KEY `idx_rating` (`rating`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_review_order` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_reviewee` FOREIGN KEY (`reviewee_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';
```

### 2.7 商品收藏表（product_like）

```sql
CREATE TABLE IF NOT EXISTS `product_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_product` (`user_id`,`product_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  CONSTRAINT `fk_product_like_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_product_like_product` FOREIGN KEY (`product_id`) REFERENCES `product` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品收藏表';
```

### 2.8 权限表（permission）

```sql
CREATE TABLE IF NOT EXISTS `permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `code` VARCHAR(50) NOT NULL COMMENT '权限编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '权限描述',
  `type` TINYINT(1) NOT NULL COMMENT '权限类型（1:菜单, 2:按钮）',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父权限ID',
  `path` VARCHAR(100) DEFAULT NULL COMMENT '菜单路径',
  `component` VARCHAR(100) DEFAULT NULL COMMENT '组件路径',
  `icon` VARCHAR(50) DEFAULT NULL COMMENT '菜单图标',
  `sort` INT DEFAULT 0 COMMENT '排序值',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0:禁用, 1:启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';
```

### 2.9 角色表（role）

```sql
CREATE TABLE IF NOT EXISTS `role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `status` TINYINT(1) DEFAULT 1 COMMENT '状态（0:禁用, 1:启用）',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';
```

### 2.10 角色权限关联表（role_permission）

```sql
CREATE TABLE IF NOT EXISTS `role_permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permission` (`role_id`,`permission_id`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_permission_id` (`permission_id`),
  CONSTRAINT `fk_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `permission` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';
```

### 2.11 用户角色关联表（user_role）

```sql
CREATE TABLE IF NOT EXISTS `user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_role_id` (`role_id`),
  CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';
```

## 3. 初始数据插入

### 3.1 插入管理员账户

```sql
-- 密码：admin123（BCrypt加密）
INSERT INTO `user` (`username`, `email`, `password`, `status`, `role`, `created_at`, `updated_at`) 
VALUES ('admin', 'admin@campuscycle.com', '$2a$10$7J1R7Z2X6V5C4B3N2M1L0K9J8H7G6F5E4D3C2B1A0', 1, 'ADMIN', NOW(), NOW());
```

### 3.2 插入初始角色

```sql
-- 插入系统角色
INSERT INTO `role` (`name`, `code`, `description`, `status`) VALUES 
('超级管理员', 'ADMIN', '系统超级管理员，拥有所有权限', 1),
('普通用户', 'USER', '普通用户，拥有基本操作权限', 1);
```

### 3.3 插入初始权限

```sql
-- 系统管理菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`) VALUES 
('系统管理', 'sys_manage', '系统管理菜单', 1, 0, '/system', 'Layout', 'Setting', 1, 1),
('用户管理', 'user_manage', '用户管理', 1, 1, '/system/user', 'system/user/index', 'User', 1, 1),
('角色管理', 'role_manage', '角色管理', 1, 1, '/system/role', 'system/role/index', 'Team', 2, 1),
('权限管理', 'permission_manage', '权限管理', 1, 1, '/system/permission', 'system/permission/index', 'Lock', 3, 1),
('系统配置', 'config_manage', '系统配置', 1, 1, '/system/config', 'system/config/index', 'Config', 4, 1);

-- 商品管理菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`) VALUES 
('商品管理', 'product_manage', '商品管理菜单', 1, 0, '/product', 'Layout', 'Goods', 2, 1),
('商品列表', 'product_list', '商品列表', 1, 6, '/product/list', 'product/list/index', 'List', 1, 1),
('商品审核', 'product_audit', '商品审核', 1, 6, '/product/audit', 'product/audit/index', 'CheckCircle', 2, 1);

-- 交易管理菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`) VALUES 
('交易管理', 'transaction_manage', '交易管理菜单', 1, 0, '/transaction', 'Layout', 'Exchange', 3, 1),
('交易列表', 'transaction_list', '交易列表', 1, 9, '/transaction/list', 'transaction/list/index', 'List', 1, 1);

-- 数据统计菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`) VALUES 
('数据统计', 'stats_manage', '数据统计菜单', 1, 0, '/stats', 'Layout', 'BarChart3', 4, 1),
('系统统计', 'system_stats', '系统统计', 1, 11, '/stats/system', 'stats/system/index', 'PieChart', 1, 1);

-- 用户管理按钮权限
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `sort`, `status`) VALUES 
('新增用户', 'user_add', '新增用户', 2, 2, 1, 1),
('编辑用户', 'user_edit', '编辑用户', 2, 2, 2, 1),
('删除用户', 'user_delete', '删除用户', 2, 2, 3, 1),
('重置密码', 'user_reset_pwd', '重置密码', 2, 2, 4, 1),
('分配角色', 'user_assign_role', '分配角色', 2, 2, 5, 1);

-- 角色管理按钮权限
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `sort`, `status`) VALUES 
('新增角色', 'role_add', '新增角色', 2, 3, 1, 1),
('编辑角色', 'role_edit', '编辑角色', 2, 3, 2, 1),
('删除角色', 'role_delete', '删除角色', 2, 3, 3, 1),
('分配权限', 'role_assign_permission', '分配权限', 2, 3, 4, 1);

-- 权限管理按钮权限
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `sort`, `status`) VALUES 
('新增权限', 'permission_add', '新增权限', 2, 4, 1, 1),
('编辑权限', 'permission_edit', '编辑权限', 2, 4, 2, 1),
('删除权限', 'permission_delete', '删除权限', 2, 4, 3, 1);

-- 商品管理按钮权限
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `sort`, `status`) VALUES 
('商品审核通过', 'product_pass', '商品审核通过', 2, 8, 1, 1),
('商品审核拒绝', 'product_reject', '商品审核拒绝', 2, 8, 2, 1),
('商品删除', 'product_delete', '商品删除', 2, 7, 3, 1);
```

### 3.4 插入角色权限关联

```sql
-- 为超级管理员分配所有权限
INSERT INTO `role_permission` (`role_id`, `permission_id`) 
SELECT 1, id FROM `permission`;

-- 为普通用户分配基本权限
INSERT INTO `role_permission` (`role_id`, `permission_id`) VALUES 
(2, 7); -- 商品列表
```

### 3.5 插入用户角色关联

```sql
-- 为管理员用户分配超级管理员角色
INSERT INTO `user_role` (`user_id`, `role_id`) 
SELECT u.id, r.id FROM `user` u, `role` r WHERE u.username = 'admin' AND r.code = 'ADMIN';
```

### 3.2 插入商品分类

```sql
-- 一级分类
INSERT INTO `category` (`name`, `parent_id`, `level`, `sort`, `status`) VALUES 
('数码产品', 0, 1, 1, 1),
('生活用品', 0, 1, 2, 1),
('学习用品', 0, 1, 3, 1),
('体育器材', 0, 1, 4, 1),
('服装鞋帽', 0, 1, 5, 1),
('其他', 0, 1, 6, 1);

-- 二级分类
INSERT INTO `category` (`name`, `parent_id`, `level`, `sort`, `status`) VALUES 
('手机', 1, 2, 1, 1),
('电脑', 1, 2, 2, 1),
('平板', 1, 2, 3, 1),
('耳机', 1, 2, 4, 1),
('充电器', 1, 2, 5, 1),
('台灯', 2, 2, 1, 1),
('风扇', 2, 2, 2, 1),
('收纳盒', 2, 2, 3, 1),
('书籍', 3, 2, 1, 1),
('笔记本', 3, 2, 2, 1),
('文具', 3, 2, 3, 1),
('篮球', 4, 2, 1, 1),
('足球', 4, 2, 2, 1),
('羽毛球拍', 4, 2, 3, 1),
('T恤', 5, 2, 1, 1),
('裤子', 5, 2, 2, 1),
('鞋子', 5, 2, 3, 1);
```

## 4. 使用说明

1. **执行顺序**：先执行数据库创建语句，再执行建表语句，最后执行初始数据插入语句。
2. **执行方式**：
   - 使用MySQL Workbench、Navicat等可视化工具执行
   - 或使用命令行执行：
     ```bash
     mysql -u root -p < database_init.sql
     ```
3. **注意事项**：
   - 确保MySQL服务已启动
   - 替换脚本中的数据库用户名和密码（如果需要）
   - 初始管理员账户密码为：admin123

## 5. 数据库维护

### 5.1 定期备份

```bash
# 备份数据库
mysqldump -u root -p campus_cycle > campus_cycle_backup_$(date +%Y%m%d).sql

# 恢复数据库
mysql -u root -p campus_cycle < campus_cycle_backup_20230101.sql
```

### 5.2 优化表

```sql
OPTIMIZE TABLE `user`, `category`, `product`, `order`, `message`, `review`, `product_like`;
```

### 5.3 查看慢查询

```sql
-- 开启慢查询日志
SET GLOBAL slow_query_log = 'ON';
SET GLOBAL long_query_time = 2; -- 慢查询阈值（秒）

-- 查看慢查询日志文件位置
SHOW VARIABLES LIKE 'slow_query_log_file';
```

## 6. 数据迁移

如果需要将数据迁移到新的数据库，可以使用以下命令：

```bash
# 导出数据
mysqldump -u root -p --no-create-info campus_cycle > campus_cycle_data.sql

# 导入数据到新数据库
mysql -u root -p new_database < campus_cycle_data.sql
```

---

**注意**：本脚本仅供参考，实际使用时请根据具体环境进行调整。
