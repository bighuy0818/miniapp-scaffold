# CHANGELOG.md

## 更新日志

### 2026-03-12

#### 项目初始化
- 创建项目目录 /opt/javaProject/miniapp-scaffold
- 初始化 Git 仓库
- 创建 README.md, TASKS.md, CHANGELOG.md
- 创建 docs 目录

#### GitHub 仓库检索
- 检索候选仓库分析报告
- 筛选参考项目: X-SpringBoot (整体框架) + XBoot (微信小程序方案)

#### Spring Boot 3 基础工程
- 创建 pom.xml (Maven)
- 搭建最小 Spring Boot 3 工程
- 配置统一返回体 Result<T>
- 配置全局异常处理 GlobalExceptionHandler
- 配置 OpenAPI/Swagger 文档
- 配置 JWT 鉴权链路 (JwtUtils + JwtAuthInterceptor)
- mvn clean package 验证通过 ✅

#### 第四阶段 - 功能模块
- 用户模块: User Entity, UserMapper, UserService
- 登录模块: AuthController (登录/注册)
- 基础权限: Spring Security + BCrypt 密码加密
- 文件上传: FileController (单文件上传)
- 微信登录: WeChatLoginController (扩展点)
- 数据库: docs/schema.sql (用户表)

#### 微信登录接入
- 配置微信 AppID/Secret
- 移除 password 字段，用户体系改为 openid 唯一标识
- 新增微信登录接口 /auth/wechat/login
- 新增手机号快捷登录 /auth/wechat/phone/login
- 新增手机号绑定 /auth/wechat/bind/phone
- 新增手机号实时验证 /auth/wechat/verify/phone
- 更新用户信息接口 /auth/wechat/update/info

---
更新于: 2026-03-12 15:25
