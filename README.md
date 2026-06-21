# pig-security

一个基于 Scala 3 构建的轻量级认证服务，专为个人项目使用而设计。

## 项目概述

`pig-security` 是一个简洁高效的认证服务，用于管理用户登录、令牌签发与刷新。本项目**并非标准的 OAuth 授权框架**，而是针对个人项目场景定制的认证解决方案，提供账号密码登录、令牌管理、客户端管理等核心功能。

## 核心功能

### 用户认证

- **注册** (`POST /auth/client/sign/up`)
  - 创建新账号，支持关联用户信息（姓名、手机号、邮箱）
  - 自动生成访问令牌和刷新令牌
  - 触发注册回调事件

- **登录** (`POST /auth/client/sign/in`)
  - 账号密码验证
  - AES 加密密码校验
  - 返回 JWT 令牌（EC 密钥签名）

- **令牌刷新** (`POST /auth/client/sign/refresh`)
  - 使用刷新令牌获取新的访问令牌
  - 刷新令牌有效期内复用

### 客户端管理

- **客户端登录** (`POST /client/sign/in`)：客户端身份验证，获取客户端凭证
- **创建客户端** (`POST /client/create`)：管理员创建新的客户端应用
- **删除客户端** (`DELETE /client/delete`)
- **更新客户端** (`PUT /client/update`)
- **查询客户端** (`GET /client/query`)

### 证书管理

- **获取公钥** (`GET /cert/pem/public`)：获取指定客户端的公钥证书，用于验证 JWT 签名
- **重置证书** (`GET /cert/pem/reset`)：重新生成客户端的公私钥对

### 验证码服务

- **获取验证码图片** (`POST /captcha/img`)：返回验证码图片字节流
- **获取验证码文本** (`POST /captcha/text`)：获取验证码文本

### 管理员功能

- **管理员登录** (`POST /admin/sign/in`)
  - Basic Auth 方式登录
  - 获取管理员令牌

## 技术栈

| 分类 | 技术 | 版本 |
|------|------|------|
| 语言 | Scala | 3.8.4 |
| Web 框架 | Pekko HTTP | 1.13.19 |
| API 定义 | Tapir | 1.13.19 |
| 数据库 | PostgreSQL | 42.7.11 |
| 连接池 | HikariCP | 7.1.0 |
| ORM | Sqala | 0.7.5 |
| 数据库迁移 | Flyway | 12.8.1 |
| 缓存 | Redis (Jedis) | 7.5.2 |
| JWT | jwt-scala | 11.0.4 |
| 加密 | BouncyCastle | 1.84 |
| JSON | Circe | - |
| 日志 | Logback + Scala Logging | - |
| 验证码 | Kaptcha | 2.3.2 |

## 环境要求

- **JDK**: 21+
- **PostgreSQL**: 14+
- **Redis**: 7+
- **sbt**: 1.9+

## 安装与使用

### 1. 环境配置

修改 `src/main/resources/application-dev.conf` 文件，配置数据库和 Redis 连接：

```conf
server {
  port = 8081
  name = "pig-security"
}

hikari {
  driver = "org.postgresql.Driver"
  jdbcUrl = "jdbc:postgresql://localhost:5432/db_name?preferQueryMode=simple"
  username = "your_username"
  password = "your_password"
  migrateOnStart = true
}

redis {
  host = "localhost"
  port = 6379
  password = "your_redis_password"
}
```

### 2. 编译项目

```bash
sbt compile
```

### 3. 运行项目

```bash
sbt run
```

服务启动后访问 `http://localhost:8081`

### 4. 打包部署

```bash
sbt clean assembly
java -jar target/scala-3.8.4/scala-security-assembly-*.jar
```

## 项目结构

```
scala-security/
├── project/                    # sbt 构建配置
│   ├── build.properties
│   └── plugins.sbt
├── src/
│   ├── main/
│   │   ├── resources/          # 配置与资源文件
│   │   │   ├── db/migration/   # Flyway 数据库迁移脚本
│   │   │   ├── application.conf
│   │   │   ├── application-dev.conf
│   │   │   ├── application-prod.conf
│   │   │   └── logback.xml
│   │   └── scala/
│   │       ├── Application.scala     # 应用入口
│   │       ├── internal/             # 内部业务模块
│   │       │   ├── auth/             # 认证核心模块
│   │       │   │   ├── controller/   # REST API 控制器
│   │       │   │   │   ├── AdminController.scala
│   │       │   │   │   ├── AuthController.scala
│   │       │   │   │   ├── CaptchaController.scala
│   │       │   │   │   ├── CertController.scala
│   │       │   │   │   └── ClientController.scala
│   │       │   │   ├── entity/       # 数据实体与请求/响应模型
│   │       │   │   │   ├── account/
│   │       │   │   │   ├── auth/
│   │       │   │   │   ├── client/
│   │       │   │   │   ├── user/
│   │       │   │   │   ├── CallbackLog.scala
│   │       │   │   │   └── Cert.scala
│   │       │   │   ├── enums/        # 枚举类型定义
│   │       │   │   │   ├── CallbackType.scala
│   │       │   │   │   ├── CertType.scala
│   │       │   │   │   ├── ClientType.scala
│   │       │   │   │   └── LoginType.scala
│   │       │   │   ├── errors/       # 自定义异常
│   │       │   │   ├── service/      # 业务逻辑服务层
│   │       │   │   │   ├── AdminService.scala
│   │       │   │   │   ├── AuthService.scala
│   │       │   │   │   ├── CallbackService.scala
│   │       │   │   │   ├── CaptchaService.scala
│   │       │   │   │   ├── ClientService.scala
│   │       │   │   │   └── JwtService.scala
│   │       │   │   └── utils/        # 认证模块工具类
│   │       │   └── InitService.scala # 应用初始化服务
│   │       └── utils/                # 公共工具模块
│   │           ├── base/             # 基础工具（配置、日志、HTTP等）
│   │           ├── captcha/          # 验证码工具
│   │           ├── db/               # 数据库工具
│   │           ├── password/         # AES 加密
│   │           ├── pem/              # PEM 密钥处理
│   │           ├── redis/            # Redis 操作
│   │           ├── result/           # 统一响应封装
│   │           ├── route/            # 路由与异常处理
│   │           ├── thread/          # 异步任务
│   │           └── time/             # 时间工具
│   └── test/                           # 测试模块
│       └── scala/
├── .gitignore
├── .scalafmt.conf
└── build.sbt
```

## API 接口说明

### 认证接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/auth/client/sign/up` | 用户注册 |
| POST | `/auth/client/sign/in` | 用户登录 |
| POST | `/auth/client/sign/refresh` | 刷新令牌 |

**注册/登录请求体：**

```json
{
  "account": "string (必填, 至少6位)",
  "password": "string (必填, 至少6位)",
  "captcha": "string (可选)",
  "userId": "number (可选, 关联已有用户)",
  "username": "string (可选, 用户姓名)",
  "phone": "string (可选, 手机号)",
  "email": "string (可选, 邮箱)",
  "clientType": "number (可选, 客户端类型)"
}
```

**响应体：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "accountId": 1,
    "userId": 1,
    "accessToken": "string",
    "refreshToken": "string"
  }
}
```

### 客户端接口

| 方法 | 路径 | 描述 | 权限 |
|------|------|------|------|
| POST | `/client/sign/in` | 客户端登录 | 无 |
| POST | `/client/create` | 创建客户端 | 管理员 |
| DELETE | `/client/delete?id=` | 删除客户端 | 管理员 |
| PUT | `/client/update` | 更新客户端 | 管理员 |
| GET | `/client/query?id=` | 查询客户端 | 管理员 |

### 证书接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/cert/pem/public` | 获取公钥证书 |
| GET | `/cert/pem/reset` | 重置证书 |

### 验证码接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/captcha/img` | 获取验证码图片 |
| POST | `/captcha/text` | 获取验证码文本 |

### 管理员接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/admin/sign/in` | 管理员登录 (Basic Auth) |

## 安全机制

1. **密码加密**：使用 AES-256 加密存储用户密码
2. **JWT 签名**：使用 EC (Elliptic Curve) 密钥对进行 JWT 签名验证
3. **令牌管理**：访问令牌（30分钟）+ 刷新令牌（7天）分离设计
4. **客户端认证**：请求需携带客户端凭证进行身份验证
5. **验证码**：登录/注册支持验证码校验

## 注意事项

1. **首次部署**：确保数据库连接正确，`migrateOnStart = true` 会自动执行数据库迁移
2. **密钥安全**：生产环境中不要将密码和密钥硬编码在配置文件中
3. **Redis 依赖**：验证码和令牌缓存依赖 Redis，确保服务可用
4. **CORS 配置**：根据前端实际域名修改 `pekko.http.cors.allowed-origins`
5. **日志级别**：生产环境建议调整 `logback.xml` 日志级别

## 开发命令

```bash
# 编译
sbt compile

# 运行
sbt run

# 测试
sbt test

# 打包
sbt clean assembly

# 查看主类
sbt "show discoveredMainClasses"

# 代码格式化
sbt scalafmt
```

## 许可证

MIT License