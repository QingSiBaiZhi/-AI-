# API 密钥安全配置指南

## 📋 目录
- [概述](#概述)
- [环境变量配置](#环境变量配置)
- [后端配置](#后端配置)
- [前端配置](#前端配置)
- [部署建议](#部署建议)

## 概述

为了保护敏感的 API 密钥和配置信息，本项目采用以下安全措施：

1. **环境变量隔离**：所有敏感信息通过环境变量读取
2. **配置文件模板化**：提供 `.example` 模板文件供参考
3. **Git 忽略敏感文件**：`.gitignore` 已配置忽略真实配置文件
4. **多环境支持**：开发/生产环境分离配置

## 环境变量配置

### 1. 根目录 `.env` 文件

项目根目录包含 `.env` 文件（已被 `.gitignore` 忽略），用于存储本地开发环境的配置。

**配置步骤：**
```bash
# 复制示例文件
cp .env.example .env

# 编辑 .env 文件，填入真实的配置信息
vim .env
```

**必填配置项：**

```ini
# 数据库配置
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=tourism
DB_USERNAME=root
DB_PASSWORD=你的数据库密码

# 高德地图 API 密钥
AMAP_API_KEY=你的高德地图 API 密钥

# JWT 配置
JWT_SECRET=你的 JWT 密钥

# 微信开放平台配置
WX_OPEN_APP_ID=你的微信开放平台 AppID
WX_OPEN_APP_SECRET=你的微信开放平台 AppSecret

# 微信公众平台配置
WX_MP_TOKEN=你的微信公众平台 Token
WX_MP_AES_KEY=你的微信公众平台 AES Key
WX_MP_APP_ID=你的微信公众平台 AppID
WX_MP_SECRET=你的微信公众平台 Secret

# 对象存储配置 (COS)
COS_ACCESS_KEY=你的 COS AccessKey
COS_SECRET_KEY=你的 COS SecretKey
COS_REGION=你的 COS 区域
COS_BUCKET=你的 COS 存储桶名称
```

### 2. Spark AI 大模型配置

讯飞星火大模型的配置单独管理：

```bash
# 复制示例文件
cp src/main/resources/spark-ai-config.properties.example src/main/resources/spark-ai-config.properties

# 编辑配置文件，填入真实的讯飞星火配置
vim src/main/resources/spark-ai-config.properties
```

**配置项：**
```properties
# Spark AI 讯飞星火大模型配置
SPARK_AI_APPID=你的讯飞星火 APPID
SPARK_AI_API_SECRET=你的讯飞星火 API Secret
SPARK_AI_API_KEY=你的讯飞星火 API Key
SPARK_AI_HOST_URL=你的讯飞星火 Host URL
```

或者使用环境变量：
```bash
export SPARK_AI_APPID=your_appid
export SPARK_AI_API_SECRET=your_api_secret
export SPARK_AI_API_KEY=your_api_key
export SPARK_AI_HOST_URL=your_host_url
```

## 后端配置

### application.yml 配置说明

所有敏感配置已从 `application.yml` 中移除，改为从环境变量读取：

```yaml
# ✅ 正确的方式 - 从环境变量读取
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:127.0.0.1}:${DB_PORT:3306}/${DB_NAME:tourism}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:hsp}

amap:
  key: ${AMAP_API_KEY:default_key_if_needed}

jwt:
  secret: ${JWT_SECRET:default_secret}

wx:
  open:
    appId: ${WX_OPEN_APP_ID:default_app_id}
    appSecret: ${WX_OPEN_APP_SECRET:default_app_secret}

cos:
  client:
    accessKey: ${COS_ACCESS_KEY:default_access_key}
    secretKey: ${COS_SECRET_KEY:default_secret_key}
```

### SparkAIManager 配置

`SparkAIManager.java` 已更新为从环境变量读取配置：

```java
public static final String hostUrl = System.getenv("SPARK_AI_HOST_URL") != null ? 
    System.getenv("SPARK_AI_HOST_URL") : "default_host";
public static final String appid = System.getenv("SPARK_AI_APPID") != null ? 
    System.getenv("SPARK_AI_APPID") : "default_appid";
public static final String apiSecret = System.getenv("SPARK_AI_API_SECRET") != null ? 
    System.getenv("SPARK_AI_API_SECRET") : "default_secret";
public static final String apiKey = System.getenv("SPARK_AI_API_KEY") != null ? 
    System.getenv("SPARK_AI_API_KEY") : "default_key";
```

## 前端配置

### 环境变量文件

前端项目使用 Vue CLI 的环境变量配置：

**开发环境** (`.env.development`)：
```ini
NODE_ENV = 'development'
VUE_APP_TITLE = '智能 AI 旅游推荐平台'
VUE_APP_API_BASE_URL=http://localhost:8890
```

**生产环境** (`.env.production`)：
```ini
NODE_ENV = 'production'
VUE_APP_TITLE = '智能 AI 旅游推荐平台'
VUE_APP_API_BASE_URL=https://your-domain.com
```

⚠️ **注意**：前端环境变量会打包到构建产物中，请勿在前端代码中暴露后端 API 密钥！

## 部署建议

### 开发环境

1. 确保 `.env` 文件存在并配置正确
2. 启动服务前加载环境变量：
   ```bash
   # Mac/Linux
   export $(cat .env | xargs)
   
   # Windows PowerShell
   Get-Content .env | ForEach-Object { setx $_.Split('=')[0] $_.Split('=')[1] }
   ```

3. 启动后端服务：
   ```bash
   mvn spring-boot:run
   ```

### 生产环境

#### 方案一：Docker 部署（推荐）

使用 Docker Compose 部署时，通过环境变量文件注入配置：

```yaml
# docker-compose.yml
services:
  app:
    image: your-app-image
    env_file:
      - .env.production
    environment:
      - DB_HOST=mysql
      - REDIS_HOST=redis
```

创建 `.env.production` 文件：
```ini
DB_HOST=production-db-host
DB_PASSWORD=strong_password
AMAP_API_KEY=production_api_key
JWT_SECRET=very_strong_jwt_secret
# ... 其他配置
```

启动：
```bash
docker-compose up -d
```

#### 方案二：服务器直接部署

1. **设置系统环境变量**（推荐）：
   ```bash
   # 添加到 /etc/environment 或 ~/.bashrc
   export DB_HOST=production-db-host
   export DB_PASSWORD=strong_password
   export AMAP_API_KEY=production_api_key
   export JWT_SECRET=very_strong_jwt_secret
   
   # 使配置生效
   source /etc/environment
   ```

2. **使用进程管理工具**（如 systemd）：
   ```ini
   # /etc/systemd/system/tourism-app.service
   [Service]
   User=www-data
   WorkingDirectory=/var/www/tourism
   Environment="DB_HOST=production-db-host"
   Environment="DB_PASSWORD=strong_password"
   Environment="AMAP_API_KEY=production_api_key"
   ExecStart=/usr/bin/java -jar tourism-app.jar
   ```

3. **使用 CI/CD 工具注入**：
   - GitHub Actions Secrets
   - GitLab CI Variables
   - Jenkins Credentials

### 安全检查清单

部署前请确认：

- [ ] `.env` 文件未被提交到 Git
- [ ] `spark-ai-config.properties` 未被提交到 Git
- [ ] 生产环境使用独立的强密码和密钥
- [ ] API 密钥有访问频率限制
- [ ] 数据库用户权限最小化
- [ ] JWT 密钥足够复杂（建议 32 位以上）
- [ ] 定期轮换密钥和密码

## 获取 API 密钥

### 高德地图
1. 访问 [高德开放平台](https://lbs.amap.com/)
2. 注册开发者账号
3. 创建应用获取 Key

### 讯飞星火
1. 访问 [讯飞星火官网](https://xinghuo.xfyun.cn/)
2. 注册并登录
3. 在控制台创建应用获取凭证

### 微信支付/公众号
1. 访问 [微信开放平台](https://open.weixin.qq.com/)
2. 完成开发者认证
3. 创建应用获取 AppID 和 AppSecret

### 腾讯云 COS
1. 访问 [腾讯云控制台](https://console.cloud.tencent.com/)
2. 开通对象存储服务
3. 在访问管理中获取密钥

## 常见问题

### Q: 环境变量不生效？
A: 检查是否正确加载了 `.env` 文件，重启应用后再次尝试。

### Q: 如何验证配置是否成功？
A: 查看应用启动日志，确认没有配置相关的错误信息。

### Q: 生产环境如何管理多套环境配置？
A: 为每套环境创建独立的环境变量文件，如 `.env.dev`、`.env.staging`、`.env.prod`。

## 参考资料

- [Spring Boot 外部化配置](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Vue CLI 环境变量和模式](https://cli.vuejs.org/zh/guide/mode-and-env.html)
- [12-Factor App - 配置](https://12factor.net/zh_cn/config)

---

**安全提示**：请妥善保管您的 API 密钥，避免泄露给他人。如发现密钥泄露，请立即在对应平台重新生成。
