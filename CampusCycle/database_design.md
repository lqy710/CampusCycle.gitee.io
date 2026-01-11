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

### 2.4 订单表（order）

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
| order_id | BIGINT | - | UNIQUE, NOT NULL, FOREIGN KEY (order_id) REFERENCES order(id) | 订单ID |
| reviewer_id | BIGINT | - | NOT NULL, FOREIGN KEY (reviewer_id) REFERENCES user(id) | 评价者ID |
| reviewee_id | BIGINT | - | NOT NULL, FOREIGN KEY (reviewee_id) REFERENCES user(id) | 被评价者ID |
| rating | TINYINT | 1 | NOT NULL | 评分（1-5星） |
| content | VARCHAR | 500 | - | 评价内容 |
| images | VARCHAR | 1000 | - | 评价图片URL（JSON格式） |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 唯一索引：order_id
- 普通索引：reviewer_id, reviewee_id, rating, create_time

### 2.7 商品收藏表（product_like）

| 字段名 | 数据类型 | 长度 | 约束条件 | 描述 |
| --- | --- | --- | --- | --- |
| id | BIGINT | - | PRIMARY KEY, AUTO_INCREMENT | 收藏ID |
| user_id | BIGINT | - | NOT NULL, FOREIGN KEY (user_id) REFERENCES user(id) | 用户ID |
| product_id | BIGINT | - | NOT NULL, FOREIGN KEY (product_id) REFERENCES product(id) | 商品ID |
| create_time | DATETIME | - | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

**索引**：
- 唯一索引：user_id, product_id（联合唯一索引，防止重复收藏）
- 普通索引：user_id, create_time

## 3. 表间关系图

```
+----------+       +----------+       +----------+
|   user   |       | product  |       |category  |
+----------+       +----------+       +----------+
| id (PK)  |<------| id (PK)  |       | id (PK)  |
|          |       | user_id  |------>| name     |
|          |       | category_id |<---+          |
+----------+       +----------+       +----------+
        |                 |
        |                 |
        v                 v
+----------+       +----------+
| message  |       |product_like|
+----------+       +----------+
| id (PK)  |       | id (PK)  |
| from_user|       | user_id  |
| to_user  |       | product_id|
+----------+       +----------+
        |
        v
+----------+       +----------+
|   order  |       |  review  |
+----------+       +----------+
| id (PK)  |------>| id (PK)  |
| buyer_id |       | order_id |
| seller_id|       | reviewer |
| product_id|<-----+ reviewee |
+----------+       +----------+
```

## 4. 数据安全性与完整性

1. **密码安全**：用户密码使用BCrypt算法进行加密存储，确保密码安全。
2. **数据完整性**：通过外键约束确保表间数据的一致性。
3. **唯一性约束**：对学号、邮箱、订单编号等唯一标识符设置唯一性约束。
4. **非空约束**：对必要字段设置非空约束，确保数据完整性。
5. **状态管理**：对用户、商品、订单等设置状态字段，便于管理和筛选。

## 5. 索引策略

1. **主键索引**：所有表都以id字段作为主键，自动创建主键索引。
2. **唯一索引**：对学号、邮箱、订单编号等唯一字段创建唯一索引。
3. **普通索引**：对经常用于查询条件、排序和连接的字段创建普通索引，提高查询效率。
4. **全文索引**：对商品标题和描述字段创建全文索引，支持高效的关键词搜索。

## 6. 数据库初始化

提供数据库初始化脚本，包括表结构创建、初始数据插入（如分类数据、管理员账户等）。