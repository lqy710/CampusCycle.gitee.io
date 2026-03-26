# 校园二手交易平台数据库初始化脚本

> 本文档根据 JPA 实体类自动生成，与代码保持同步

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
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `email` VARCHAR(100) NOT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `avatar` VARCHAR(200) DEFAULT NULL COMMENT '头像URL',
  `role` VARCHAR(20) DEFAULT NULL COMMENT '角色（兼容旧数据）',
  `status` INT NOT NULL COMMENT '状态（0:禁用, 1:启用）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  `last_login` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  UNIQUE KEY `uk_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
```

### 2.2 分类表（category）

```sql
CREATE TABLE IF NOT EXISTS `category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
  `parent_id` BIGINT DEFAULT NULL COMMENT '父分类ID',
  `sort` INT DEFAULT NULL COMMENT '排序',
  `status` INT NOT NULL COMMENT '状态（0:禁用, 1:启用）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='分类表';
```

### 2.3 商品表（product）

```sql
CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '商品描述',
  `price` DOUBLE NOT NULL COMMENT '价格',
  `original_price` DOUBLE DEFAULT NULL COMMENT '原价',
  `image` VARCHAR(200) DEFAULT NULL COMMENT '商品主图',
  `images` TEXT DEFAULT NULL COMMENT '商品多张图片（JSON格式）',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '发布者ID',
  `status` INT NOT NULL COMMENT '状态（0:待审核, 1:审核通过, -1:拒绝）',
  `new_degree` VARCHAR(20) DEFAULT NULL COMMENT '新旧程度',
  `campus_id` BIGINT DEFAULT NULL COMMENT '校区ID',
  `transaction_method` VARCHAR(20) DEFAULT NULL COMMENT '交易方式',
  `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
  `seller_type` VARCHAR(20) DEFAULT NULL COMMENT '卖家类型',
  `is_featured` INT DEFAULT NULL COMMENT '是否推荐',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';
```

### 2.4 交易表（t_transaction）

```sql
CREATE TABLE IF NOT EXISTS `t_transaction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `buyer_id` BIGINT NOT NULL COMMENT '买家ID',
  `seller_id` BIGINT NOT NULL COMMENT '卖家ID',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0:待确认, 1:进行中, 2:已完成, 3:已取消）',
  `price` DECIMAL(10,2) NOT NULL COMMENT '交易价格',
  `delivery_method` TINYINT NOT NULL COMMENT '交易方式（1:当面交易, 2:快递配送）',
  `delivery_address` VARCHAR(255) NOT NULL COMMENT '交易地址',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `transaction_time` DATETIME DEFAULT NULL COMMENT '交易完成时间',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_buyer_id` (`buyer_id`),
  KEY `idx_seller_id` (`seller_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='交易表';
```

### 2.5 消息表（t_message）

```sql
CREATE TABLE IF NOT EXISTS `t_message` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` BIGINT NOT NULL COMMENT '发送者ID',
  `receiver_id` BIGINT NOT NULL COMMENT '接收者ID',
  `content` TEXT NOT NULL COMMENT '消息内容',
  `transaction_id` BIGINT DEFAULT NULL COMMENT '交易ID',
  `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读（0:未读, 1:已读）',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '消息状态（0:正常, 1:已撤回）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_sender_id` (`sender_id`),
  KEY `idx_receiver_id` (`receiver_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';
```

### 2.6 评价表（t_review）

```sql
CREATE TABLE IF NOT EXISTS `t_review` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `transaction_id` BIGINT NOT NULL COMMENT '交易ID',
  `reviewer_id` BIGINT NOT NULL COMMENT '评价者ID',
  `reviewee_id` BIGINT NOT NULL COMMENT '被评价者ID',
  `rating` TINYINT NOT NULL COMMENT '评分（1-5星）',
  `content` VARCHAR(500) NOT NULL COMMENT '评价内容',
  `images` VARCHAR(1000) DEFAULT NULL COMMENT '评价图片（JSON格式）',
  `reply_content` VARCHAR(500) DEFAULT NULL COMMENT '回复内容',
  `reply_time` DATETIME DEFAULT NULL COMMENT '回复时间',
  `status` VARCHAR(20) NOT NULL DEFAULT '正常' COMMENT '评价状态',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transaction_id` (`transaction_id`),
  KEY `idx_reviewer_id` (`reviewer_id`),
  KEY `idx_reviewee_id` (`reviewee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';
```

### 2.7 收藏表（favorites）

```sql
CREATE TABLE IF NOT EXISTS `favorites` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';
```

### 2.8 用户信用表（t_user_credit）

```sql
CREATE TABLE IF NOT EXISTS `t_user_credit` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '信用ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `current_score` INT NOT NULL COMMENT '当前信用分',
  `current_level` VARCHAR(20) NOT NULL COMMENT '当前信用等级',
  `last_update_time` DATETIME NOT NULL COMMENT '最后更新时间',
  `total_evaluations` INT NOT NULL COMMENT '总评价数',
  `positive_evaluations` INT NOT NULL COMMENT '正面评价数',
  `negative_evaluations` INT NOT NULL COMMENT '负面评价数',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信用表';
```

### 2.9 信用记录表（t_credit_record）

```sql
CREATE TABLE IF NOT EXISTS `t_credit_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `credit_score` INT NOT NULL COMMENT '信用分数',
  `credit_level` VARCHAR(20) NOT NULL COMMENT '信用等级',
  `change_reason` VARCHAR(200) NOT NULL COMMENT '分数变化原因',
  `change_amount` INT NOT NULL COMMENT '分数变化量',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='信用记录表';
```

### 2.10 信用等级规则表（credit_level_rule）

```sql
CREATE TABLE IF NOT EXISTS `credit_level_rule` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  `level_name` VARCHAR(20) NOT NULL COMMENT '等级名称',
  `min_score` INT NOT NULL COMMENT '最低分数',
  `max_score` INT NOT NULL COMMENT '最高分数',
  `description` TEXT DEFAULT NULL COMMENT '描述',
  `sort` INT NOT NULL COMMENT '排序',
  `status` INT NOT NULL COMMENT '状态（0:禁用, 1:启用）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='信用等级规则表';
```

### 2.11 搜索历史表（search_history）

```sql
CREATE TABLE IF NOT EXISTS `search_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '历史ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `keyword` VARCHAR(100) NOT NULL COMMENT '搜索关键词',
  `create_time` DATETIME NOT NULL COMMENT '搜索时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='搜索历史表';
```

### 2.12 活动表（activity）

```sql
CREATE TABLE IF NOT EXISTS `activity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  `name` VARCHAR(255) NOT NULL COMMENT '活动名称',
  `type` VARCHAR(50) DEFAULT NULL COMMENT '活动类型',
  `status` VARCHAR(20) DEFAULT NULL COMMENT '状态（draft:草稿, pending:待审核, published:已发布, ended:已结束）',
  `start_time` DATETIME DEFAULT NULL COMMENT '开始时间',
  `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
  `description` TEXT DEFAULT NULL COMMENT '活动描述',
  `poster_url` TEXT DEFAULT NULL COMMENT '海报URL',
  `rules` TEXT DEFAULT NULL COMMENT '活动规则',
  `location` VARCHAR(255) DEFAULT NULL COMMENT '活动地点',
  `creator_id` BIGINT DEFAULT NULL COMMENT '创建者ID',
  `participant_count` INT DEFAULT 0 COMMENT '参与人数',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `share_count` INT DEFAULT 0 COMMENT '分享数',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
  `update_time` DATETIME DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动表';
```

### 2.13 活动商品表（activity_product）

```sql
CREATE TABLE IF NOT EXISTS `activity_product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` BIGINT DEFAULT NULL COMMENT '活动ID',
  `product_id` BIGINT DEFAULT NULL COMMENT '商品ID',
  `discount` DOUBLE DEFAULT NULL COMMENT '折扣',
  `original_price` DOUBLE DEFAULT NULL COMMENT '原价',
  `activity_price` DOUBLE DEFAULT NULL COMMENT '活动价',
  `stock` INT DEFAULT NULL COMMENT '库存',
  `sort_order` INT DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动商品表';
```

### 2.14 活动参与表（activity_participation）

```sql
CREATE TABLE IF NOT EXISTS `activity_participation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` BIGINT DEFAULT NULL COMMENT '活动ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
  `participate_time` DATETIME DEFAULT NULL COMMENT '参与时间',
  `status` VARCHAR(20) DEFAULT NULL COMMENT '状态（participated:已参与, cancelled:已取消）',
  `reward` VARCHAR(255) DEFAULT NULL COMMENT '奖励',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动参与表';
```

### 2.15 活动评论表（activity_comment）

```sql
CREATE TABLE IF NOT EXISTS `activity_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `activity_id` BIGINT DEFAULT NULL COMMENT '活动ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
  `content` TEXT DEFAULT NULL COMMENT '评论内容',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动评论表';
```

### 2.16 活动数据表（activity_data）

```sql
CREATE TABLE IF NOT EXISTS `activity_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '数据ID',
  `activity_id` BIGINT DEFAULT NULL COMMENT '活动ID',
  `date` DATE DEFAULT NULL COMMENT '日期',
  `participate_count` INT DEFAULT 0 COMMENT '参与人数',
  `view_count` INT DEFAULT 0 COMMENT '浏览量',
  `share_count` INT DEFAULT 0 COMMENT '分享数',
  `transaction_count` INT DEFAULT 0 COMMENT '交易数',
  `transaction_amount` DOUBLE DEFAULT 0 COMMENT '交易金额',
  PRIMARY KEY (`id`),
  KEY `idx_activity_id` (`activity_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动数据表';
```

### 2.17 活动提醒表（activity_reminder）

```sql
CREATE TABLE IF NOT EXISTS `activity_reminder` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '提醒ID',
  `activity_id` BIGINT NOT NULL COMMENT '活动ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `reminder_type` VARCHAR(50) NOT NULL COMMENT '提醒类型',
  `sent_at` DATETIME NOT NULL COMMENT '发送时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user_type` (`activity_id`, `user_id`, `reminder_type`),
  KEY `idx_activity_id` (`activity_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='活动提醒表';
```

### 2.18 关注表（follow）

```sql
CREATE TABLE IF NOT EXISTS `follow` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '关注ID',
  `follower_id` BIGINT NOT NULL COMMENT '关注者ID',
  `followed_id` BIGINT NOT NULL COMMENT '被关注者ID',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follower_followed` (`follower_id`, `followed_id`),
  KEY `idx_follower_id` (`follower_id`),
  KEY `idx_followed_id` (`followed_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='关注表';
```

### 2.19 通知表（notification）

```sql
CREATE TABLE IF NOT EXISTS `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `type` VARCHAR(20) NOT NULL COMMENT '通知类型',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
  `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读（0:未读, 1:已读）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';
```

### 2.20 购物车表（cart_items）

```sql
CREATE TABLE IF NOT EXISTS `cart_items` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL COMMENT '数量',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';
```

### 2.21 屏蔽关键词表（blocked_keyword）

```sql
CREATE TABLE IF NOT EXISTS `blocked_keyword` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '关键词ID',
  `keyword` VARCHAR(100) NOT NULL COMMENT '关键词',
  `reason` VARCHAR(255) DEFAULT NULL COMMENT '屏蔽原因',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_keyword` (`keyword`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='屏蔽关键词表';
```

### 2.22 校区表（campus）

```sql
CREATE TABLE IF NOT EXISTS `campus` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '校区ID',
  `name` VARCHAR(50) NOT NULL COMMENT '校区名称',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '校区描述',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='校区表';
```



### 2.23 系统配置表（system_config）

```sql
CREATE TABLE IF NOT EXISTS `system_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` VARCHAR(500) NOT NULL COMMENT '配置值',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '描述',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';
```

### 2.24 系统日志表（system_log）

```sql
CREATE TABLE IF NOT EXISTS `system_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
  `operation` VARCHAR(255) NOT NULL COMMENT '操作内容',
  `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` VARCHAR(255) DEFAULT NULL COMMENT '用户代理',
  `request_url` VARCHAR(255) DEFAULT NULL COMMENT '请求URL',
  `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方法',
  `request_params` TEXT DEFAULT NULL COMMENT '请求参数',
  `response_status` INT DEFAULT NULL COMMENT '响应状态',
  `execution_time` BIGINT DEFAULT NULL COMMENT '执行时间（毫秒）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统日志表';
```

### 2.25 AI聊天历史表（ai_chat_history）

```sql
CREATE TABLE IF NOT EXISTS `ai_chat_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '历史ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `chat_content` TEXT DEFAULT NULL COMMENT '聊天内容（JSON格式）',
  `created_at` DATETIME NOT NULL COMMENT '创建时间',
  `updated_at` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI聊天历史表';
```

### 2.26 权限表（permission）

```sql
CREATE TABLE IF NOT EXISTS `permission` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
  `name` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `code` VARCHAR(50) NOT NULL COMMENT '权限编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '权限描述',
  `type` INT NOT NULL COMMENT '权限类型（1:菜单, 2:按钮）',
  `parent_id` BIGINT DEFAULT NULL COMMENT '父权限ID',
  `path` VARCHAR(100) DEFAULT NULL COMMENT '菜单路径',
  `component` VARCHAR(100) DEFAULT NULL COMMENT '组件路径',
  `icon` VARCHAR(50) DEFAULT NULL COMMENT '菜单图标',
  `sort` INT DEFAULT NULL COMMENT '排序值',
  `status` INT DEFAULT NULL COMMENT '状态（0:禁用, 1:启用）',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';
```

### 2.27 角色表（role）

```sql
CREATE TABLE IF NOT EXISTS `role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `status` INT DEFAULT NULL COMMENT '状态（0:禁用, 1:启用）',
  `create_time` DATETIME NOT NULL COMMENT '创建时间',
  `update_time` DATETIME NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';
```

### 2.28 用户角色关联表（user_role）

```sql
CREATE TABLE IF NOT EXISTS `user_role` (
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';
```

### 2.29 角色权限关联表（role_permission）

```sql
CREATE TABLE IF NOT EXISTS `role_permission` (
  `role_id` BIGINT NOT NULL COMMENT '角色ID',
  `permission_id` BIGINT NOT NULL COMMENT '权限ID',
  PRIMARY KEY (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';
```

## 3. 初始数据插入

### 3.1 插入管理员账户

```sql
-- 密码：123456（BCrypt加密）
INSERT INTO `user` (`username`, `email`, `password`, `status`, `role`, `created_at`, `updated_at`) 
VALUES ('admin', 'admin@example.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 1, 'ADMIN', NOW(), NOW());
```

### 3.2 插入初始角色

```sql
INSERT INTO `role` (`name`, `code`, `description`, `status`, `create_time`, `update_time`) VALUES 
('超级管理员', 'ADMIN', '系统超级管理员，拥有所有权限', 1, NOW(), NOW()),
('普通用户', 'USER', '普通用户，拥有基本操作权限', 1, NOW(), NOW());
```

### 3.3 插入初始权限

```sql
-- 系统管理菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`, `create_time`, `update_time`) VALUES 
('系统管理', 'sys_manage', '系统管理菜单', 1, NULL, '/system', 'Layout', 'Setting', 1, 1, NOW(), NOW()),
('用户管理', 'user_manage', '用户管理', 1, 1, '/system/user', 'system/user/index', 'User', 1, 1, NOW(), NOW()),
('角色管理', 'role_manage', '角色管理', 1, 1, '/system/role', 'system/role/index', 'Team', 2, 1, NOW(), NOW()),
('权限管理', 'permission_manage', '权限管理', 1, 1, '/system/permission', 'system/permission/index', 'Lock', 3, 1, NOW(), NOW()),
('系统配置', 'config_manage', '系统配置', 1, 1, '/system/config', 'system/config/index', 'Config', 4, 1, NOW(), NOW());

-- 商品管理菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`, `create_time`, `update_time`) VALUES 
('商品管理', 'product_manage', '商品管理菜单', 1, NULL, '/product', 'Layout', 'Goods', 2, 1, NOW(), NOW()),
('商品列表', 'product_list', '商品列表', 1, 6, '/product/list', 'product/list/index', 'List', 1, 1, NOW(), NOW()),
('商品审核', 'product_audit', '商品审核', 1, 6, '/product/audit', 'product/audit/index', 'CheckCircle', 2, 1, NOW(), NOW());

-- 交易管理菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`, `create_time`, `update_time`) VALUES 
('交易管理', 'transaction_manage', '交易管理菜单', 1, NULL, '/transaction', 'Layout', 'Exchange', 3, 1, NOW(), NOW()),
('交易列表', 'transaction_list', '交易列表', 1, 9, '/transaction/list', 'transaction/list/index', 'List', 1, 1, NOW(), NOW());

-- 数据统计菜单
INSERT INTO `permission` (`name`, `code`, `description`, `type`, `parent_id`, `path`, `component`, `icon`, `sort`, `status`, `create_time`, `update_time`) VALUES 
('数据统计', 'stats_manage', '数据统计菜单', 1, NULL, '/stats', 'Layout', 'BarChart3', 4, 1, NOW(), NOW()),
('系统统计', 'system_stats', '系统统计', 1, 11, '/stats/system', 'stats/system/index', 'PieChart', 1, 1, NOW(), NOW());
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

### 3.6 插入商品分类

```sql
-- 一级分类
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('电子数码', '手机、电脑、平板等电子设备', NULL, 1, 1, NOW(), NOW()),
('图书文具', '各类图书、文具用品', NULL, 2, 1, NOW(), NOW()),
('运动户外', '运动器材、户外装备', NULL, 3, 1, NOW(), NOW()),
('服装鞋包', '衣服、鞋子、包包', NULL, 4, 1, NOW(), NOW()),
('生活用品', '生活日用品', NULL, 5, 1, NOW(), NOW()),
('美妆护肤', '美容护肤产品', NULL, 6, 1, NOW(), NOW());

-- 二级分类（电子数码）
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('手机', '手机', 1, 1, 1, NOW(), NOW()),
('电脑', '电脑', 1, 2, 1, NOW(), NOW()),
('平板', '平板', 1, 3, 1, NOW(), NOW()),
('耳机', '耳机', 1, 4, 1, NOW(), NOW()),
('充电宝', '充电宝', 1, 5, 1, NOW(), NOW()),
('键盘', '键盘', 1, 6, 1, NOW(), NOW()),
('鼠标', '鼠标', 1, 7, 1, NOW(), NOW()),
('显示器', '显示器', 1, 8, 1, NOW(), NOW());

-- 二级分类（图书文具）
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('教材', '教材', 2, 1, 1, NOW(), NOW()),
('教辅', '教辅', 2, 2, 1, NOW(), NOW()),
('小说', '小说', 2, 3, 1, NOW(), NOW()),
('文具', '文具', 2, 4, 1, NOW(), NOW()),
('笔记本', '笔记本', 2, 5, 1, NOW(), NOW());

-- 二级分类（运动户外）
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('篮球', '篮球', 3, 1, 1, NOW(), NOW()),
('足球', '足球', 3, 2, 1, NOW(), NOW()),
('羽毛球', '羽毛球', 3, 3, 1, NOW(), NOW()),
('自行车', '自行车', 3, 4, 1, NOW(), NOW()),
('滑板', '滑板', 3, 5, 1, NOW(), NOW());

-- 二级分类（服装鞋包）
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('T恤', 'T恤', 4, 1, 1, NOW(), NOW()),
('牛仔裤', '牛仔裤', 4, 2, 1, NOW(), NOW()),
('运动鞋', '运动鞋', 4, 3, 1, NOW(), NOW()),
('背包', '背包', 4, 4, 1, NOW(), NOW());

-- 二级分类（生活用品）
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('水杯', '水杯', 5, 1, 1, NOW(), NOW()),
('台灯', '台灯', 5, 2, 1, NOW(), NOW()),
('收纳盒', '收纳盒', 5, 3, 1, NOW(), NOW());

-- 二级分类（美妆护肤）
INSERT INTO `category` (`name`, `description`, `parent_id`, `sort`, `status`, `created_at`, `updated_at`) VALUES 
('洗面奶', '洗面奶', 6, 1, 1, NOW(), NOW()),
('面膜', '面膜', 6, 2, 1, NOW(), NOW()),
('护肤品', '护肤品', 6, 3, 1, NOW(), NOW());
```

### 3.7 插入信用等级规则

```sql
INSERT INTO `credit_level_rule` (`level_name`, `min_score`, `max_score`, `description`, `sort`, `status`) VALUES 
('信用极差', 0, 299, '信用极差，需要改善交易行为', 1, 1),
('信用较差', 300, 499, '信用较差，建议提高交易诚信度', 2, 1),
('信用一般', 500, 699, '信用一般，继续保持良好交易习惯', 3, 1),
('信用良好', 700, 849, '信用良好，是值得信赖的交易伙伴', 4, 1),
('信用优秀', 850, 949, '信用优秀，交易诚信度高', 5, 1),
('信用极好', 950, 1000, '信用极好，是平台优质用户', 6, 1);
```

### 3.8 插入默认屏蔽关键词

```sql
INSERT INTO `blocked_keyword` (`keyword`, `reason`, `created_at`, `updated_at`) VALUES 
('违禁品', '法律法规禁止交易', NOW(), NOW()),
('假货', '涉嫌欺诈', NOW(), NOW()),
('仿冒', '涉嫌侵权', NOW(), NOW()),
('代考', '学术诚信问题', NOW(), NOW()),
('作弊', '学术诚信问题', NOW(), NOW());
```

## 4. 使用说明

1. **执行顺序**：先执行数据库创建语句，再执行建表语句，最后执行初始数据插入语句。
2. **执行方式**：
   - 使用 MySQL Workbench、Navicat 等可视化工具执行
   - 或使用命令行执行：
     ```bash
     mysql -u root -p < database_init.sql
     ```
3. **注意事项**：
   - 确保MySQL服务已启动
   - 替换脚本中的数据库用户名和密码（如果需要）
   - 初始管理员账户密码为：123456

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
OPTIMIZE TABLE `user`, `category`, `product`, `t_transaction`, `t_message`, `t_review`, `favorites`, 
`activity`, `activity_product`, `activity_participation`, `activity_comment`, `activity_data`,
`follow`, `notification`, `cart_items`, `blocked_keyword`, `credit_level_rule`, `ai_chat_history`;
```

---

**注意**：本文档根据 JPA 实体类自动生成，实际数据库表结构由 Spring Boot 的 `ddl-auto=update` 自动管理。此文档仅供参考。
