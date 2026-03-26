# 校园二手交易平台数据库设计文档

## 1. 数据库概述

本数据库设计遵循第三范式（3NF），确保数据的完整性和一致性。设计了用户表、商品表、分类表、订单表、消息表、评价表等核心表，用于支持校园二手交易平台的所有核心功能。

## 2. 表结构设计

### 2.1 用户表（user）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 用户ID |
| username | VARCHAR | 50 | UNIQUE, NOT NULL | 学号/用户名 |
| email | VARCHAR | 100 | UNIQUE, NOT NULL | 邮箱 |
| password | VARCHAR | 100 | NOT NULL | 加密后的密码 |
| avatar | VARCHAR | 200 | - | 头像URL |
| phone | VARCHAR | 20 | - | 手机号 |
| status | INT | - | NOT NULL | 状态（0:禁用, 1:启用） |
| role | VARCHAR | 20 | NOT NULL | 角色（USER:普通用户, ADMIN:管理员） |
| created_at | DATETIME | - | NOT NULL | 创建时间 |
| updated_at | DATETIME | - | NOT NULL | 更新时间 |

**索引**：
- 唯一索引：username, email
- 普通索引：created_at

### 2.2 分类表（category）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 分类ID |
| name | VARCHAR | 30 | UNIQUE, NOT NULL | 分类名称 |
| parent_id | BIGINT | - | DEFAULT 0 | 父分类ID（0表示一级分类） |
| level | TINYINT | 1 | NOT NULL | 分类级别（1:一级, 2:二级） |
| sort | INT | - | DEFAULT 0 | 排序值 |
| status | TINYINT | 1 | DEFAULT 1 | 状态（0:禁用, 1:启用） |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：name
- 普通索引：parent_id, level, sort

### 2.3 商品表（product）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 商品ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 发布者ID |
| category_id | BIGINT | - | NOT NULL, FOREIGN KEY (category_id) REFERENCES category(id) | 分类ID |
| title | VARCHAR | 100 | NOT NULL | 商品标题 |
| description | TEXT | - | NOT NULL | 商品描述 |
| price | DECIMAL | 10,2 | NOT NULL | 价格 |
| original_price | DECIMAL | 10,2 | - | 原价 |
| condition | TINYINT | 1 | NOT NULL | 新旧程度（1:全新, 2:九成新, 3:八成新, 4:七成新, 5:六成新以下） |
| images | VARCHAR | 1000 | NOT NULL | 商品图片URL（JSON格式） |
| status | TINYINT | 1 | DEFAULT 1 | 状态（0:下架, 1:上架, 2:已卖出） |
| view_count | INT | - | DEFAULT 0 | 浏览量 |
| like_count | INT | - | DEFAULT 0 | 点赞数 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 普通索引：user_id, category_id, status, create_time, price
- 全文索引：title, description（用于搜索）

### 2.4 订单表（transaction）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 订单ID |
| order_no | VARCHAR | 30 | UNIQUE, NOT NULL | 订单编号 |
| buyer_id | BIGINT | - | NOT NULL, FOREIGN KEY (buyer_id) REFERENCES user(id) | 买家ID |
| seller_id | BIGINT | - | NOT NULL, FOREIGN KEY (seller_id) REFERENCES user(id) | 卖家ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| price | DECIMAL | 10,2 | NOT NULL | 交易价格 |
| status | TINYINT | 1 | DEFAULT 1 | 状态（1:待付款, 2:待发货, 3:待收货, 4:已完成, 5:已取消） |
| delivery_method | TINYINT | 1 | NOT NULL | 交易方式（1:面交, 2:快递） |
| delivery_address | VARCHAR | 255 | - | 交易地址 |
| remark | VARCHAR | 255 | - | 备注 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：order_no
- 普通索引：buyer_id, seller_id, product_id, status, create_time

### 2.5 消息表（message）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 消息ID |
| from_user_id | BIGINT | - | NOT NULL, FOREIGN KEY (from_user_id) REFERENCES user(id) | 发送者ID |
| to_user_id | BIGINT | - | NOT NULL, FOREIGN KEY (to_user_id) REFERENCES user(id) | 接收者ID |
| content | TEXT | - | NOT NULL | 消息内容 |
| read_status | TINYINT | 1 | DEFAULT 0 | 阅读状态（0:未读, 1:已读） |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：from_user_id, to_user_id, read_status, create_time

### 2.6 评价表（review）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 评价ID |
| order_id | BIGINT | - | UNIQUE, NOT NULL, FOREIGN KEY (order_id) REFERENCES transaction(id) | 订单ID |
| reviewer_id | BIGINT | - | NOT NULL, FOREIGN KEY (reviewer_id) REFERENCES user(id) | 评价者ID |
| reviewee_id | BIGINT | - | NOT NULL, FOREIGN KEY (reviewee_id) REFERENCES user(id) | 被评价者ID |
| rating | TINYINT | 1 | NOT NULL | 评分（1-5星） |
| content | VARCHAR | 500 | - | 评价内容 |
| images | VARCHAR | 1000 | - | 评价图片URL（JSON格式） |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 唯一索引：order_id
- 普通索引：reviewer_id, reviewee_id, rating, create_time

### 2.7 商品收藏表（favorite）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 收藏ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 唯一索引：user_id, product_id（联合唯一索引，防止重复收藏）
- 普通索引：user_id, create_time

### 2.8 群组聊天表（group_chat）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 群组ID |
| name | VARCHAR | 100 | NOT NULL | 群组名称 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：name, create_time

### 2.9 群组成员表（group_member）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 成员ID |
| group_id | BIGINT | - | NOT NULL, FOREIGN KEY (group_id) REFERENCES group_chat(id) | 群组ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| join_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 加入时间 |

**索引**：
- 唯一索引：group_id, user_id（联合唯一索引，防止重复加入）
- 普通索引：group_id, user_id, join_time

### 2.10 群消息表（group_message）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 消息ID |
| group_id | BIGINT | - | NOT NULL, FOREIGN KEY (group_id) REFERENCES group_chat(id) | 群组ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 发送者ID |
| content | TEXT | - | NOT NULL | 消息内容 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：group_id, user_id, create_time

### 2.11 用户信用表（user_credit）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 信用ID |
| user_id | BIGINT | - | UNIQUE, NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| score | INT | - | NOT NULL | 信用评分 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 唯一索引：user_id
- 普通索引：score, create_time

### 2.12 信用记录表（credit_record）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 记录ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| type | TINYINT | 1 | NOT NULL | 类型（1:加分, 2:减分） |
| score | INT | - | NOT NULL | 分数变动 |
| reason | VARCHAR | 255 | NOT NULL | 变动原因 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：user_id, type, create_time

### 2.13 搜索历史表（search_history）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 历史ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| keyword | VARCHAR | 100 | NOT NULL | 搜索关键词 |
| search_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 搜索时间 |

**索引**：
- 普通索引：user_id, keyword, search_time

### 2.14 产品模型表（product_model）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 模型ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| model_url | VARCHAR | 255 | NOT NULL | 模型URL |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：product_id, create_time

### 2.15 虚拟试穿历史表（try_on_history）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 试穿ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| try_on_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 试穿时间 |
| result_url | VARCHAR | 255 | - | 试穿结果URL |

**索引**：
- 普通索引：user_id, product_id, try_on_time

### 2.16 校园表（campus）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 校园ID |
| name | VARCHAR | 100 | NOT NULL | 校园名称 |
| address | VARCHAR | 255 | - | 校园地址 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 唯一索引：name
- 普通索引：create_time

### 2.17 系统配置表（system_config）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 配置ID |
| key | VARCHAR | 100 | UNIQUE, NOT NULL | 配置键 |
| value | VARCHAR | 500 | NOT NULL | 配置值 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：key
- 普通索引：create_time

### 2.18 系统日志表（system_log）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 日志ID |
| operation | VARCHAR | 255 | NOT NULL | 操作内容 |
| operator_id | BIGINT | - | FOREIGN KEY (operator_id) REFERENCES user(id) | 操作人ID |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：operator_id, create_time

### 2.19 AI聊天历史表（ai_chat_history）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 历史ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| query | TEXT | - | NOT NULL | 用户查询 |
| response | TEXT | - | NOT NULL | AI响应 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：user_id, create_time

### 2.20 活动表（activity）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 活动ID |
| name | VARCHAR | 100 | NOT NULL | 活动名称 |
| type | VARCHAR | 50 | - | 活动类型 |
| status | VARCHAR | 20 | - | 状态（draft:草稿, pending:待审核, published:已发布, ended:已结束） |
| start_time | DATETIME | - | - | 开始时间 |
| end_time | DATETIME | - | - | 结束时间 |
| description | TEXT | - | - | 活动描述 |
| poster_url | TEXT | - | - | 海报URL |
| rules | TEXT | - | - | 活动规则 |
| location | VARCHAR | 255 | - | 活动地点 |
| creator_id | BIGINT | - | FOREIGN KEY (creator_id) REFERENCES user(id) | 创建者ID |
| participant_count | INT | - | DEFAULT 0 | 参与人数 |
| view_count | INT | - | DEFAULT 0 | 浏览量 |
| share_count | INT | - | DEFAULT 0 | 分享数 |
| like_count | INT | - | DEFAULT 0 | 点赞数 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 普通索引：creator_id, status, create_time, start_time, end_time

### 2.21 活动商品表（activity_product）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 主键ID |
| activity_id | BIGINT | - | NOT NULL, FOREIGN KEY (activity_id) REFERENCES activity(id) | 活动ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| discount | DOUBLE | - | - | 折扣 |
| original_price | DOUBLE | - | - | 原价 |
| activity_price | DOUBLE | - | - | 活动价 |
| stock | INT | - | - | 库存 |
| sort_order | INT | - | - | 排序 |

**索引**：
- 普通索引：activity_id, product_id

### 2.22 活动参与表（activity_participation）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 主键ID |
| activity_id | BIGINT | - | NOT NULL, FOREIGN KEY (activity_id) REFERENCES activity(id) | 活动ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| participate_time | DATETIME | - | - | 参与时间 |
| status | VARCHAR | 20 | - | 状态（participated:已参与, cancelled:已取消） |
| reward | VARCHAR | 255 | - | 奖励 |

**索引**：
- 普通索引：activity_id, user_id, status

### 2.23 活动评论表（activity_comment）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 评论ID |
| activity_id | BIGINT | - | NOT NULL, FOREIGN KEY (activity_id) REFERENCES activity(id) | 活动ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| content | TEXT | - | NOT NULL | 评论内容 |
| like_count | INT | - | DEFAULT 0 | 点赞数 |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 普通索引：activity_id, user_id, create_time

### 2.24 活动提醒表（activity_reminder）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 提醒ID |
| activity_id | BIGINT | - | NOT NULL, FOREIGN KEY (activity_id) REFERENCES activity(id) | 活动ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| reminder_type | VARCHAR | 50 | NOT NULL | 提醒类型 |
| sent_at | DATETIME | - | NOT NULL | 发送时间 |

**索引**：
- 唯一索引：activity_id, user_id, reminder_type（联合唯一索引）
- 普通索引：activity_id, user_id

### 2.25 活动数据表（activity_data）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 数据ID |
| activity_id | BIGINT | - | NOT NULL, FOREIGN KEY (activity_id) REFERENCES activity(id) | 活动ID |
| date | DATE | - | NOT NULL | 日期 |
| participate_count | INT | - | DEFAULT 0 | 参与人数 |
| view_count | INT | - | DEFAULT 0 | 浏览量 |
| share_count | INT | - | DEFAULT 0 | 分享数 |
| transaction_count | INT | - | DEFAULT 0 | 交易数 |
| transaction_amount | DOUBLE | - | DEFAULT 0 | 交易金额 |

**索引**：
- 普通索引：activity_id, date

### 2.26 关注表（follow）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 关注ID |
| follower_id | BIGINT | - | NOT NULL, FOREIGN KEY (follower_id) REFERENCES user(id) | 关注者ID |
| followed_id | BIGINT | - | NOT NULL, FOREIGN KEY (followed_id) REFERENCES user(id) | 被关注者ID |
| created_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：follower_id, followed_id（联合唯一索引，防止重复关注）
- 普通索引：follower_id, followed_id, created_at

### 2.27 通知表（notification）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 通知ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| type | VARCHAR | 20 | NOT NULL | 通知类型（message:私信, system:系统, transaction:交易, activity:活动） |
| title | VARCHAR | 100 | NOT NULL | 标题 |
| content | TEXT | NOT NULL | 内容 |
| related_id | BIGINT | - | - | 关联ID |
| is_read | TINYINT | 1 | NOT NULL, DEFAULT 0 | 是否已读（0:未读, 1:已读） |
| created_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 普通索引：user_id, type, is_read, created_at

### 2.28 购物车表（cart_items）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 购物车项ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| quantity | INT | - | NOT NULL, DEFAULT 1 | 数量 |
| created_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 普通索引：user_id, product_id

### 2.29 屏蔽关键词表（blocked_keyword）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 关键词ID |
| keyword | VARCHAR | 100 | UNIQUE, NOT NULL | 关键词 |
| reason | VARCHAR | 255 | - | 屏蔽原因 |
| created_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：keyword
- 普通索引：created_at

### 2.30 信用等级规则表（credit_level_rule）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 规则ID |
| level_name | VARCHAR | 20 | NOT NULL | 等级名称 |
| min_score | INT | - | NOT NULL | 最低分数 |
| max_score | INT | - | NOT NULL | 最高分数 |
| description | TEXT | - | - | 描述 |
| sort | INT | - | NOT NULL | 排序 |
| status | INT | - | NOT NULL, DEFAULT 1 | 状态（0:禁用, 1:启用） |
| created_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| updated_at | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 普通索引：min_score, max_score, sort, status

### 2.31 权限表（permission）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 权限ID |
| name | VARCHAR | 50 | NOT NULL | 权限名称 |
| code | VARCHAR | 50 | UNIQUE, NOT NULL | 权限编码 |
| description | VARCHAR | 200 | - | 权限描述 |
| type | TINYINT | 1 | NOT NULL | 权限类型（1:菜单, 2:按钮） |
| parent_id | BIGINT | - | DEFAULT 0 | 父权限ID |
| path | VARCHAR | 100 | - | 菜单路径 |
| component | VARCHAR | 100 | - | 组件路径 |
| icon | VARCHAR | 50 | - | 菜单图标 |
| sort | INT | - | DEFAULT 0 | 排序值 |
| status | TINYINT | 1 | DEFAULT 1 | 状态（0:禁用, 1:启用） |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：code
- 普通索引：parent_id, status

### 2.32 角色表（role）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 角色ID |
| name | VARCHAR | 50 | NOT NULL | 角色名称 |
| code | VARCHAR | 50 | UNIQUE, NOT NULL | 角色编码 |
| description | VARCHAR | 200 | - | 角色描述 |
| status | TINYINT | 1 | DEFAULT 1 | 状态（0:禁用, 1:启用） |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**：
- 唯一索引：code
- 普通索引：status

### 2.33 用户角色关联表（user_role）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 主键ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| role_id | BIGINT | - | NOT NULL, FOREIGN KEY (role_id) REFERENCES role(id) | 角色ID |

**索引**：
- 唯一索引：user_id, role_id（联合唯一索引）
- 普通索引：user_id, role_id

### 2.34 角色权限关联表（role_permission）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 主键ID |
| role_id | BIGINT | - | NOT NULL, FOREIGN KEY (role_id) REFERENCES role(id) | 角色ID |
| permission_id | BIGINT | - | NOT NULL, FOREIGN KEY (permission_id) REFERENCES permission(id) | 权限ID |

**索引**：
- 唯一索引：role_id, permission_id（联合唯一索引）
- 普通索引：role_id, permission_id

## 3. 表间关系图

```
+----------+       +----------+       +----------+
|   user   |       | product  |       |category  |
+----------+       +----------+       +----------+
| id (PK)  |<------| id (PK)  |       | id (PK)  |
|          |       | user_id  |------>| name     |
|          |       | category_id |<---+          |
+----------+       +----------+       +----------+
    |   |                |
    |   |                |
    |   v                v
    | +----------+ +----------+
    | | message  | |favorite  |
    | +----------+ +----------+
    | | id (PK)  | | id (PK)  |
    | | from_user| | user_id  |
    | | to_user  | | product_id|
    | +----------+ +----------+
    |       |
    v       v
+----------+       +----------+
|transaction|       |  review  |
+----------+       +----------+
| id (PK)  |------>| id (PK)  |
| buyer_id |       | order_id |
| seller_id|       | reviewer |
| product_id|<-----+ reviewee |
+----------+       +----------+
    |
    v
+----------+       +----------+
|user_credit|       |group_chat|
+----------+       +----------+
| id (PK)  |       | id (PK)  |
| user_id  |       | name     |
+----------+       +----------+
    |                   |
    |                   |
    v                   v
+----------+       +----------+
|credit_record|     |group_member|
+----------+       +----------+
| id (PK)  |       | id (PK)  |
| user_id  |       | group_id |
+----------+       | user_id  |
                  +----------+
                       |
                       v
                  +----------+
                  |group_message|
                  +----------+
                  | id (PK)  |
                  | group_id |
                  | user_id  |
                  +----------+

+----------+       +----------+
| activity |       |  follow  |
+----------+       +----------+
| id (PK)  |       | id (PK)  |
| name     |       | follower |
| creator_id|------>| followed |
+----------+       +----------+
    |
    v
+------------------+       +----------+
| activity_product |       |notification|
+------------------+       +----------+
| id (PK)          |       | id (PK)  |
| activity_id      |       | user_id  |
| product_id       |       | type     |
+------------------+       | title    |
    |                     +----------+
    v
+---------------------+
|activity_participation|
+---------------------+
| id (PK)             |
| activity_id         |
| user_id             |
+---------------------+

+----------+       +----------+
|cart_items|       |blocked_  |
+----------+       |keyword   |
| id (PK)  |       +----------+
| user_id  |       | id (PK)  |
| product_id|       | keyword  |
+----------+       +----------+
```

## 4. 数据安全性与完整性

1. **密码安全**：用户密码使用BCrypt算法进行加密存储，确保密码安全。
2. **数据完整性**：通过外键约束确保表间数据的一致性。
3. **唯一性约束**：对学号、邮箱、订单编号等唯一标识符设置唯一性约束。
4. **非空约束**：对必要字段设置非空约束，确保数据完整性。
5. **状态管理**：对用户、商品、订单等设置状态字段，便于管理和筛选。
6. **索引优化**：为常用查询字段创建索引，提高查询效率。
7. **数据验证**：在应用层对输入数据进行验证，防止恶意输入。

## 5. 索引策略

1. **主键索引**：所有表都以id字段作为主键，自动创建主键索引。
2. **唯一索引**：对学号、邮箱、订单编号等唯一字段创建唯一索引。
3. **普通索引**：对经常用于查询条件、排序和连接的字段创建普通索引，提高查询效率。
4. **全文索引**：对商品标题和描述字段创建全文索引，支持高效的关键词搜索。
5. **联合索引**：对经常一起使用的字段创建联合索引，如用户ID和商品ID的组合。

## 6. 数据库初始化

提供数据库初始化脚本，包括表结构创建、初始数据插入（如分类数据、管理员账户等）。

### 6.1 初始化步骤

1. **创建数据库**：
   ```sql
   CREATE DATABASE campus_cycle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. **执行初始化脚本**：运行 `database_init.sql.md` 中的SQL语句创建表结构和初始数据。

3. **验证初始化**：检查数据库表结构是否正确创建，初始数据是否正确插入。

## 7. 数据库优化建议

1. **定期备份**：设置定期备份策略，确保数据安全。
2. **分表分库**：当数据量较大时，考虑使用分表分库策略，提高系统性能。
3. **缓存使用**：对热点数据使用缓存，减少数据库访问压力。
4. **查询优化**：优化复杂查询语句，避免全表扫描。
5. **连接池配置**：合理配置数据库连接池，提高连接效率。
6. **定期清理**：定期清理过期数据，保持数据库性能。

## 8. 未来扩展

1. **支持多语言**：添加语言相关的表结构。
2. **支持多币种**：添加币种相关的表结构。
3. **支持多支付方式**：添加支付相关的表结构。
4. **支持数据分析**：添加数据仓库相关的表结构。
5. **支持社交功能**：添加更多社交相关的表结构。