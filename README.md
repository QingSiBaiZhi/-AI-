# AI 旅游推荐系统（ai-travel-advisor-master）

## 项目介绍
本项目是一个面向旅游场景的全栈系统，包含用户端与管理后台，提供“内容浏览 + 业务管理 + AI 对话”一体化能力。定位为可本地开发、可联调测试、可部署上线的工程化项目。

核心能力覆盖：
- 景点、路线、攻略、留言等旅游内容能力
- 后台管理能力（景点/路线/用户/内容等）
- AI 旅游对话能力（基于 Spark AI 配置）

技术栈（简表）：

| 分层 | 技术 |
| --- | --- |
| 后端 | Spring Boot、MyBatis-Plus、MySQL、JWT |
| 前端 | Vue 3、TypeScript、Element Plus、Vue Router、Pinia |
| 文档 | Knife4j（OpenAPI） |
| 部署 | Docker Compose、Nginx |

---

## 项目文件结构（含说明）

### 顶层结构

```text
ai-travel-advisor-master/
├─ src/                        # 后端源码
├─ frontend/                   # 前端源码
├─ sql/                        # 数据库脚本（完整导出）
├─ doc/                        # 补充文档
├─ docker-compose.yml          # 容器编排
├─ Dockerfile                 # 后端镜像构建
├─ .env.example               # 后端环境变量模板
├─ pom.xml                    # Maven 配置
└─ README.md                  # 当前文档
```

### 关键目录说明

后端（`src/main/java/com/xiaobaitiao/springbootinit`）：
- `controller`：接口控制层
- `service`：业务逻辑层
- `mapper`：数据访问层（MyBatis）
- `model`：实体、DTO、VO
- `config`：配置层（拦截器、跨域、序列化等）
- `manager`：外部能力封装（含 AI）
- `utils`：工具类

前端（`frontend/src`）：
- `views`：页面视图
- `components`：通用组件
- `api`：接口请求封装
- `router`：路由配置
- `store`：状态管理
- `styles`：样式资源

### 根目录关键文件说明

| 文件 | 说明 |
| --- | --- |
| `.env.example` | 后端环境变量模板，首次启动前复制为 `.env` |
| `docker-compose.yml` | MySQL / Redis / ES / 应用容器编排 |
| `Dockerfile` | 后端镜像构建文件 |
| `pom.xml` | 后端依赖与构建配置 |
| `frontend/.env.development.example` | 前端开发环境变量模板 |
| `frontend/.env.amap.local.example` | 前端高德地图密钥模板 |

### SQL 文件说明（与当前仓库状态对齐）

| 文件 | 说明 |
| --- | --- |
| `sql/tourism_full.sql` | 当前数据库完整导出（结构 + 数据） |
| `sql/post_es_mapping.json` | Elasticsearch 索引 mapping 示例 |

---

## 快速启动（含数据库配置和 API 配置）

### 1. 环境要求
- JDK 8+
- Maven 3.8+
- Node.js 16+（建议 LTS）
- MySQL 8.0+（可选 Docker）

### 2. 后端配置

#### 2.1 复制模板文件

```bash
cp .env.example .env
cp src/main/resources/spark-ai-config.properties.example src/main/resources/spark-ai-config.properties
```

Windows PowerShell：

```powershell
Copy-Item .env.example .env
Copy-Item src/main/resources/spark-ai-config.properties.example src/main/resources/spark-ai-config.properties
```

#### 2.2 数据库配置（必填）
编辑 `.env`：
- `DB_HOST`
- `DB_PORT`
- `DB_NAME`
- `DB_USERNAME`
- `DB_PASSWORD`

#### 2.3 API 配置（必需）
编辑 `.env`：
- `AMAP_API_KEY`
- `JWT_SECRET`

#### 2.4 API 配置（可选）
按需配置：
- 微信开放平台：`WX_OPEN_APP_ID`、`WX_OPEN_APP_SECRET`
- 微信公众平台：`WX_MP_TOKEN`、`WX_MP_AES_KEY`、`WX_MP_APP_ID`、`WX_MP_SECRET`
- COS：`COS_ACCESS_KEY`、`COS_SECRET_KEY`、`COS_REGION`、`COS_BUCKET`
- Redis / Elasticsearch：仅启用对应能力时配置
- Spark AI：`src/main/resources/spark-ai-config.properties`

### 3. 初始化数据库

先创建数据库（若未创建）：

```sql
CREATE DATABASE tourism CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

导入完整 SQL：

```bash
mysql -h 127.0.0.1 -P 3306 -u root -p tourism < sql/tourism_full.sql
```

### 4. 前端配置

```bash
cd frontend
cp .env.development.example .env.development.local
cp .env.amap.local.example .env.amap.local
```

编辑：
- `.env.development.local`：`VUE_APP_API_BASE_URL`
- `.env.amap.local`：`VITE_AMAP_KEY`、`VITE_AMAP_SECURITY_CODE`

### 5. 启动命令

后端（项目根目录）：

```bash
mvn spring-boot:run
```

前端（`frontend` 目录）：

```bash
npm install
npm run serve
```

### 6. 启动验证
- 前端访问：`http://localhost:8080`
- 后端文档：`http://localhost:8890/api/doc.html`
- 接口前缀：`/api`

> 说明：若你使用 `application-dev.yml` 默认端口，请以实际端口为准（常见为 `8889`）。

---

## 面向部署人员

### A. Docker Compose 部署

启动：

```bash
docker compose up -d --build
```

常用运维命令：

```bash
docker compose ps
docker compose logs -f app
docker compose restart app
docker compose down
```

部署要点：
- 使用命名卷持久化：`mysql_data`、`redis_data`、`es_data`
- 生产环境需替换默认数据库密码
- 生产环境需在应用容器环境变量中补齐必需 API 配置（至少 `AMAP_API_KEY`、`JWT_SECRET`）

### B. 传统部署（Linux + Nginx）

#### B.1 后端
1. 按“快速启动”完成 `.env`、Spark 配置与数据库初始化。  
2. 打包：

```bash
mvn -DskipTests package
```

3. 运行：

```bash
java -jar target/*.jar
```

4. 建议使用 `systemd` 托管后端进程，实现开机自启与异常重启。

#### B.2 前端

```bash
cd frontend
npm install
npm run build
```

将 `frontend/dist/` 发布到 Nginx 静态目录。

#### B.3 Nginx 反向代理示例

```nginx
server {
    listen 80;
    server_name your.domain.com;

    root /var/www/ai-travel-advisor/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8890/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

### C. 生产建议
- 密钥仅存放在环境变量或密钥管理系统，不写入仓库
- 仅开放必要端口，优先由 Nginx 对外暴露 80/443
- 强制 HTTPS，配置证书自动续签
- 开启日志轮转与数据库定时备份
- 使用最小权限数据库账号替代 root

### D. 运维检查清单
- 应用进程/容器状态正常，无持续重启
- 数据库可连接，核心表读写正常
- `/api` 接口可达，`doc.html` 可打开
- 前端页面加载正常，代理配置生效
- 关键密钥非默认占位值

---

## 常见问题与排障（简短）
- 后端启动提示缺少 Key：检查 `.env` 是否存在且 `AMAP_API_KEY`、`JWT_SECRET` 已填写。
- 地图不显示：检查 `.env.amap.local` 的 `VITE_AMAP_KEY` 与 `VITE_AMAP_SECURITY_CODE`。
- 接口 404/跨域异常：检查前端 `VUE_APP_API_BASE_URL`、Nginx `/api/` 代理与后端端口是否一致。
