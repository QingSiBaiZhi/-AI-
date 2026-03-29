# API 密钥隐藏和模板化 - 完成清单

## ✅ 已完成的工作

### 1. 创建环境变量模板文件

#### 后端模板
- ✅ `.env.example` - 根目录环境变量示例文件
- ✅ `src/main/resources/spark-ai-config.properties.example` - Spark AI 大模型配置模板

#### 前端模板
- ✅ `frontend/.env.development.example` - 开发环境配置模板
- ✅ `frontend/.env.production.example` - 生产环境配置模板
- ✅ `frontend/.env.amap.local.example` - 高德地图 API 配置模板

### 2. 更新 .gitignore

#### 后端 .gitignore
- ✅ 添加 `.env` 到忽略列表
- ✅ 添加 `src/main/resources/spark-ai-config.properties` 到忽略列表
- ✅ 移除 `application-prod.yml` 的重复提交（可选）

#### 前端 .gitignore
- ✅ 已包含 `.env.local` 和 `.env.*.local` 的忽略规则
- ✅ 添加 `.env.amap.local` 到忽略列表（高德地图配置）

### 3. 修改配置文件

#### application.yml
已将以下敏感配置改为从环境变量读取：

- ✅ 数据库配置 (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`)
- ✅ 高德地图 API Key - 后端服务 (`AMAP_API_KEY`)
- ✅ JWT 密钥 (`JWT_SECRET`)
- ✅ 微信开放平台配置 (`WX_OPEN_APP_ID`, `WX_OPEN_APP_SECRET`)
- ✅ 微信公众平台配置 (`WX_MP_TOKEN`, `WX_MP_AES_KEY`, `WX_MP_APP_ID`, `WX_MP_SECRET`)
- ✅ 对象存储配置 (`COS_ACCESS_KEY`, `COS_SECRET_KEY`, `COS_REGION`, `COS_BUCKET`)

#### frontend/public/index.html
- ✅ 高德地图 Web SDK 配置改为从环境变量读取
  - `VITE_AMAP_KEY` - 高德地图 API Key
  - `VITE_AMAP_SECURITY_CODE` - 高德地图安全密钥

#### SparkAIManager.java
- ✅ 修改为从环境变量读取讯飞星火大模型配置
- ✅ 支持环境变量：`SPARK_AI_HOST_URL`, `SPARK_AI_APPID`, `SPARK_AI_API_SECRET`, `SPARK_AI_API_KEY`

### 4. 文档说明

- ✅ `API_KEY_CONFIG_GUIDE.md` - 详细的配置指南和使用说明

---

## 📋 使用步骤

### 开发环境配置

#### 1. 后端配置

```bash
# 在项目根目录下执行
cp .env.example .env

# 编辑 .env 文件，填入真实配置
vim .env
```

**.env 文件内容示例：**
```ini
# 数据库配置
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=tourism
DB_USERNAME=root
DB_PASSWORD=your_password

# 高德地图 API 密钥
AMAP_API_KEY=your_amap_key

# JWT 配置
JWT_SECRET=your_jwt_secret_32_chars_minimum

# 微信开放平台配置
WX_OPEN_APP_ID=wx_xxxxxxxxxx
WX_OPEN_APP_SECRET=your_open_app_secret

# 微信公众平台配置
WX_MP_TOKEN=your_mp_token
WX_MP_AES_KEY=your_mp_aes_key
WX_MP_APP_ID=wx_xxxxxxxxxx
WX_MP_SECRET=your_mp_secret

# 对象存储配置
COS_ACCESS_KEY=your_cos_access_key
COS_SECRET_KEY=your_cos_secret_key
COS_REGION=ap-guangzhou
COS_BUCKET=your-bucket-name
```

**Spark AI 配置：**
```bash
# 方式一：使用配置文件
cp src/main/resources/spark-ai-config.properties.example src/main/resources/spark-ai-config.properties
vim src/main/resources/spark-ai-config.properties

# 方式二：使用系统环境变量
export SPARK_AI_APPID=your_appid
export SPARK_AI_API_SECRET=your_api_secret
export SPARK_AI_API_KEY=your_api_key
export SPARK_AI_HOST_URL=your_host_url
```

#### 2. 前端配置

```bash
cd frontend

# 开发环境
cp .env.development.example .env.development.local
vim .env.development.local

# 生产环境
cp .env.production.example .env.production.local
vim .env.production.local

# 高德地图配置（重要！）
cp .env.amap.local.example .env.amap.local
vim .env.amap.local
```

**.env.development.local 示例：**
```ini
VUE_APP_TITLE = '智能 AI 旅游推荐平台'
VUE_APP_API_BASE_URL=http://localhost:8890
```

**.env.production.local 示例：**
```ini
VUE_APP_TITLE = '智能 AI 旅游推荐平台'
VUE_APP_API_BASE_URL=https://backend.your-domain.com
```

**.env.amap.local 示例（高德地图专用）：**
```ini
# 高德地图 Web 端 API Key
VITE_AMAP_KEY=your_amap_key_here

# 高德地图安全密钥（必须在高德控制台申请绑定域名）
VITE_AMAP_SECURITY_CODE=your_security_code_here
```

### 启动服务

#### 后端启动

```bash
# Mac/Linux - 加载环境变量并启动
set -a && source .env && set +a && mvn spring-boot:run

# 或者直接在 IDE 中配置环境变量后运行 MainApplication
```

#### 前端启动

```bash
cd frontend
npm install  # 首次运行
npm run dev
```

---

## 🔒 安全特性

### 1. Git 安全
- ✅ 所有包含真实密钥的文件都已被 `.gitignore` 忽略
- ✅ 只有示例模板文件会被提交到 Git
- ✅ 团队成员可以基于模板快速配置自己的环境

### 2. 多环境隔离
- ✅ 开发环境、测试环境、生产环境配置完全隔离
- ✅ 每个环境使用独立的密钥和凭证

### 3. 灵活配置
- ✅ 支持环境变量和配置文件两种方式
- ✅ 提供默认值，开发环境可快速启动
- ✅ 生产环境强制使用环境变量注入

---

## 📁 文件结构

```
tourism_backend/
├── .env                          # ✨ 实际使用的环境变量文件（已忽略）
├── .env.example                  # ✨ 环境变量模板文件
├── .gitignore                    # ✨ 已更新，忽略敏感文件
├── API_KEY_CONFIG_GUIDE.md       # ✨ 详细配置指南
├── API_KEYS_HIDDEN_TODO.md       # ✨ 完成清单和使用说明
├── src/main/resources/
│   ├── application.yml           # ✨ 已改为从环境变量读取
│   ├── spark-ai-config.properties          # ✨ Spark AI 配置（已忽略）
│   └── spark-ai-config.properties.example  # ✨ Spark AI 配置模板
└── frontend/
    ├── .env.development          # 开发环境配置
    ├── .env.development.example  # ✨ 开发环境配置模板
    ├── .env.development.local    # ✨ 本地开发配置（已忽略）
    ├── .env.production           # 生产环境配置
    ├── .env.production.example   # ✨ 生产环境配置模板
    ├── .env.production.local     # ✨ 本地生产配置（已忽略）
    ├── .env.amap.local.example   # ✨ 高德地图配置模板
    ├── .env.amap.local           # ✨ 高德地图本地配置（已忽略）
    └── public/
        └── index.html            # ✨ 已支持从环境变量读取高德地图 Key
```

---

## ⚠️ 注意事项

### 1. 团队协作
- 新成员加入时，只需复制 `.example` 文件并填入自己的配置
- 不要在群聊中明文发送密钥，建议使用密码管理工具共享

### 2. 密钥轮换
- 定期更换 API 密钥和密码
- 如发现密钥泄露，立即在对应平台重新生成并更新配置

### 3. 生产部署
- 推荐使用 Docker 部署，通过 `docker-compose.yml` 的 `environment` 注入变量
- 或使用 CI/CD 工具的 Secrets 功能自动注入环境变量
- 严禁将真实密钥打包到镜像或构建产物中

---

## 🚀 下一步建议

### 可选增强措施

1. **加密敏感配置**
   - 使用 Jasypt 等工具加密配置文件中的敏感字段
   - 数据库密码、API 密钥等可采用加密存储

2. **集中配置管理**
   - 引入 Spring Cloud Config 集中管理配置
   - 使用 Nacos、Apollo 等配置中心

3. **密钥管理服务**
   - AWS Secrets Manager
   - Azure Key Vault
   - HashiCorp Vault

4. **访问控制**
   - 实施最小权限原则
   - 不同环境使用不同的数据库账号
   - API 密钥设置访问频率限制

---

## 📞 问题反馈

如遇到配置相关问题，请查阅 `API_KEY_CONFIG_GUIDE.md` 获取详细说明。

常见错误排查：
- 环境变量不生效 → 检查是否正确加载 `.env` 文件
- 应用启动失败 → 查看日志确认是否缺少必填配置
- API 调用失败 → 验证 API 密钥是否正确且有足够配额
