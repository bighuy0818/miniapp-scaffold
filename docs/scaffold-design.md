# 小程序后端脚手架设计文档

> 基于 GitHub 热门开源项目分析生成
> 分析日期: 2026-03-12

---

## 一、开源项目分析总结

### 1.1 热门项目推荐

| 项目 | Stars | 特点 | 适合场景 |
|------|-------|------|----------|
| **mall** | 83,113 | 最全电商系统，文档完善 | 企业级电商 |
| **mall-tiny** | 2,063 | 轻量级脚手架 MyBatis-Plus | 快速开发 |
| **RuoYi-Vue-Pro** | 35,761 | 小程序+后台+权限 | 全栈项目 |
| **Sa-Token** | 18,669 | 轻量级权限认证 | 鉴权需求 |
| **mall-swarm** | 12,862 | 微服务架构 | 大型平台 |
| **litemall** | 20,189 | 微信小程序商城 | 小程序专用 |

### 1.2 技术栈选型

| 层级 | 推荐技术 | 参考项目 |
|------|----------|----------|
| 框架 | Spring Boot 3.x | mall-tiny |
| ORM | MyBatis Plus | mall-tiny |
| 权限 | Sa-Token | Sa-Token |
| 数据库 | MySQL 8.x | mall |
| 缓存 | Redis | mall |
| 文档 | SpringDoc OpenAPI | 主流 |
| 校验 | Hibernate Validator | 主流 |

---

## 二、模块设计

### 2.1 核心模块 (必选)

```
miniapp-scaffold/
├── common/                    # 公共模块
│   ├── Result.java           # 统一返回体
│   ├── BusinessException.java # 业务异常
│   └── GlobalExceptionHandler # 全局异常处理
│
├── config/                    # 配置模块
│   ├── JwtUtils.java         # JWT 工具
│   ├── JwtInterceptor.java   # JWT 拦截器
│   ├── SaTokenConfig.java    # Sa-Token 配置
│   ├── MyBatisPlusConfig.java
│   ├── RedisConfig.java
│   └── CorsConfig.java       # 跨域配置
│
├── entity/                    # 实体类
│   ├── User.java             # 用户
│   ├── UserAddress.java      # 收货地址
│   ├── Category.java         # 商品分类
│   ├── Brand.java            # 品牌
│   ├── Product.java          # 商品
│   ├── ProductSku.java       # SKU
│   ├── Cart.java             # 购物车
│   ├── Order.java            # 订单
│   └── OrderItem.java        # 订单商品
│
├── mapper/                    # 数据层
├── service/                   # 业务层
└── controller/                # 控制器
```

### 2.2 扩展模块 (可选)

| 模块 | 说明 | 参考项目 |
|------|------|----------|
| **支付模块** | 微信支付/支付宝 | mall |
| **短信模块** | 验证码/通知 | RuoYi |
| **OSS模块** | 文件上传/图片处理 | mall-tiny |
| **日志模块** | 操作日志/登录日志 | RuoYi |
| **定时任务** | 订单超时/库存释放 | mall |
| **消息队列** | 异步下单/通知 | mall |

---

## 三、数据库设计

### 3.1 核心表结构

```sql
-- 用户体系 (小程序专用，无密码)
CREATE TABLE `sys_user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
  `openid` VARCHAR(100) COMMENT '微信openid',
  `unionid` VARCHAR(100) COMMENT '微信unionid',
  `nickname` VARCHAR(50) COMMENT '昵称',
  `avatar` VARCHAR(255) COMMENT '头像URL',
  `phone` VARCHAR(20) COMMENT '手机号',
  `gender` TINYINT COMMENT '性别 0未知 1男 2女',
  `status` TINYINT DEFAULT 1 COMMENT '状态',
  `deleted` TINYINT DEFAULT 0,
  `create_time` DATETIME,
  `update_time` DATETIME
);

-- 收货地址
CREATE TABLE `user_address` (
  `id` BIGINT PRIMARY KEY,
  `user_id` BIGINT,
  `receiver_name` VARCHAR(50),
  `receiver_phone` VARCHAR(20),
  `province` VARCHAR(50),
  `city` VARCHAR(50),
  `district` VARCHAR(50),
  `detail_address` VARCHAR(200),
  `is_default` TINYINT DEFAULT 0
);

-- 商品分类
CREATE TABLE `category` (
  `id` BIGINT PRIMARY KEY,
  `name` VARCHAR(50),
  `parent_id` BIGINT DEFAULT 0,
  `level` TINYINT DEFAULT 1,
  `sort` INT DEFAULT 0,
  `icon` VARCHAR(255),
  `status` TINYINT DEFAULT 1
);

-- 商品SPU
CREATE TABLE `product` (
  `id` BIGINT PRIMARY KEY,
  `name` VARCHAR(200),
  `brand_id` BIGINT,
  `category_id` BIGINT,
  `main_image` VARCHAR(255),
  `images` TEXT,
  `price` DECIMAL(10,2),
  `stock` INT DEFAULT 0,
  `sale_count` INT DEFAULT 0,
  `status` TINYINT DEFAULT 1
);

-- 购物车
CREATE TABLE `cart` (
  `id` BIGINT PRIMARY KEY,
  `user_id` BIGINT,
  `product_id` BIGINT,
  `quantity` INT DEFAULT 1
);

-- 订单
CREATE TABLE `order_info` (
  `id` BIGINT PRIMARY KEY,
  `order_no` VARCHAR(50) UNIQUE,
  `user_id` BIGINT,
  `address_id` BIGINT,
  `total_amount` DECIMAL(10,2),
  `pay_amount` DECIMAL(10,2),
  `status` TINYINT DEFAULT 0
);

-- 订单商品
CREATE TABLE `order_item` (
  `id` BIGINT PRIMARY KEY,
  `order_id` BIGINT,
  `product_id` BIGINT,
  `product_name` VARCHAR(200),
  `price` DECIMAL(10,2),
  `quantity` INT,
  `total_price` DECIMAL(10,2)
);
```

---

## 四、API 设计

### 4.1 认证模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/auth/wechat/login` | GET | 微信登录 |
| `/auth/wechat/phone/login` | POST | 手机号登录 |
| `/auth/info` | GET | 获取用户信息 |
| `/auth/logout` | POST | 登出 |

### 4.2 商品模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/product/home` | GET | 首页推荐 |
| `/product/list` | GET | 商品列表 |
| `/product/{id}` | GET | 商品详情 |
| `/category/tree` | GET | 分类树 |

### 4.3 购物车模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/cart/list` | GET | 购物车列表 |
| `/cart/add` | POST | 加入购物车 |
| `/cart/quantity/{id}` | PUT | 更新数量 |
| `/cart/{id}` | DELETE | 删除 |

### 4.4 订单模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/order/create` | POST | 创建订单 |
| `/order/list` | GET | 订单列表 |
| `/order/{id}` | GET | 订单详情 |
| `/order/pay/{id}` | PUT | 支付 |
| `/order/cancel/{id}` | PUT | 取消订单 |

### 4.5 地址模块

| 接口 | 方法 | 说明 |
|------|------|------|
| `/address/list` | GET | 地址列表 |
| `/address` | POST | 新增地址 |
| `/address` | PUT | 更新地址 |
| `/address/{id}` | DELETE | 删除地址 |

---

## 五、技术亮点

### 5.1 权限认证 (Sa-Token)

```java
// 登录
StpUtil.login(userId);
String token = StpUtil.getTokenValue();

// 验证
StpUtil.checkLogin();

// 获取用户ID
Long userId = StpUtil.getLoginIdAsLong();
```

### 5.2 统一返回体

```java
Result<T> success(T data);
Result<T> error(String message);
Result<T> error(int code, String message);
```

### 5.3 全局异常处理

```java
@ExceptionHandler(BusinessException.class)
public Result<Void> handleBusinessException(BusinessException e) {
    return Result.error(e.getCode(), e.getMessage());
}
```

### 5.4 微信登录流程

```
1. 小程序调用 wx.login() 获取 code
2. 后端调用微信 API 获取 openid
3. 查询/创建用户
4. 生成 JWT/Sa-Token 返回
5. 后续请求携带 token
```

---

## 六、目录结构

```
miniapp-scaffold/
├── src/main/
│   ├── java/com/miniapp/
│   │   ├── MiniAppApplication.java
│   │   ├── common/              # 公共
│   │   ├── config/              # 配置
│   │   ├── entity/              # 实体
│   │   ├── mapper/              # 数据层
│   │   ├── service/              # 业务层
│   │   │   └── impl/
│   │   ├── controller/           # 控制器
│   │   ├── util/                # 工具类
│   │   └── exception/           # 异常
│   └── resources/
│       ├── mapper/              # MyBatis XML
│       ├── application.yml
│       └── logback-spring.xml
├── docs/                        # 文档
│   ├── schema.sql              # 建表脚本
│   └── api.md                  # API 文档
├── pom.xml
└── README.md
```

---

## 七、参考资料

| 项目 | Stars | GitHub |
|------|-------|--------|
| mall | 83,113 | github.com/macrozheng/mall |
| mall-tiny | 2,063 | github.com/macrozheng/mall-tiny |
| Sa-Token | 18,669 | github.com/dromara/Sa-Token |
| RuoYi-Vue-Pro | 35,761 | github.com/YunaiV/ruoyi-vue-pro |
| litemall | 20,189 | github.com/linlinjava/litemall |

---

*文档版本: 1.0*
*最后更新: 2026-03-12*
