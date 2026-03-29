# 智能 AI 旅游推荐平台

基于 Spring Boot + Vue3 的智能 AI 旅游推荐系统。

## 技术栈

### 后端
- Spring Boot 2.7.2
- MyBatis-Plus
- MySQL
- Redis
- Elasticsearch
- JWT 认证
- 讯飞星火大模型 API

### 前端
- Vue 3
- TypeScript
- Element Plus
- Axios
- 高德地图 SDK

## 主要功能

- 🎯 **AI 智能推荐** - 基于用户喜好推荐旅游景点
- 🗺️ **景点展示** - 景点信息、门票、路线规划
- 💬 **在线预订** - 景点门票订购
- ⭐ **评分评论** - 用户对景点进行评分和评论
- 🔐 **用户认证** - JWT Token 认证体系
- 📊 **后台管理** - 景点、订单、用户管理

## 快速开始

### 环境要求
- JDK 1.8+
- Node.js 14+
- MySQL 5.7+
- Redis

### 后端启动

```bash
# 1. 配置环境变量
cp .env.example .env
# 编辑 .env 文件，填入数据库等配置

# 2. 启动服务
mvn spring-boot:run
```

### 前端启动

```bash
cd frontend

# 1. 安装依赖
npm install

# 2. 配置环境变量
cp .env.development.example .env.development.local

# 3. 启动开发服务器
npm run dev
```

## 项目结构

```
vue3_tourism_backend-master/
├── src/                      # 后端源代码
│   ├── main/java/           # Java 源码
│   │   ├── controller/      # 控制器层
│   │   ├── service/         # 服务层
│   │   ├── mapper/          # 数据访问层
│   │   ├── model/           # 数据模型
│   │   └── config/          # 配置类
│   └── resources/           # 资源文件
├── frontend/                 # 前端源代码
│   ├── src/
│   │   ├── api/            # API 接口
│   │   ├── views/          # 页面组件
│   │   ├── components/     # 通用组件
│   │   └── utils/          # 工具函数
│   └── public/             # 静态资源
└── sql/                     # 数据库脚本
```

## 配置说明

### 后端配置 (.env)
```ini
# 数据库配置
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=tourism
DB_USERNAME=root
DB_PASSWORD=your_password

# JWT 配置
JWT_SECRET=your_jwt_secret

# 高德地图 API
AMAP_API_KEY=your_amap_key
```

### 前端配置 (.env.development.local)
```ini
VUE_APP_TITLE = '智能 AI 旅游推荐平台'
VUE_APP_API_BASE_URL=http://localhost:8890
```

## API 文档

启动后端后访问：http://localhost:8890/api/doc.html

## License

MIT
