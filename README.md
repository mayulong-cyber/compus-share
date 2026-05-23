<p align="center">
  <h1 align="center">🏫 校内资源分享平台</h1>
  <p align="center">Campus Share — 一个面向高校师生的学习资源分享与交流平台</p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring%20Boot-2.7-green?logo=springboot" />
  <img src="https://img.shields.io/badge/Vue-3.5-brightgreen?logo=vuedotjs" />
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql" />
  <img src="https://img.shields.io/badge/Redis-latest-red?logo=redis" />
</p>

---

## ✨ 功能特性

| 模块 | 功能 |
|------|------|
| 🔐 **用户认证** | 统一身份认证（模拟 LDAP），JWT 令牌鉴权，自动刷新 |
| 📁 **资源管理** | 文件上传/下载、分类浏览、关键词搜索、版本管理、资源收藏 |
| 💬 **社交互动** | 评论嵌套回复、评论点赞、关注/粉丝、私信会话 |
| 📢 **公告系统** | 管理员发布公告，置顶展示 |
| 📊 **管理后台** | 用户管理、资源审核、数据统计面板 |
| 🎯 **积分等级** | 上传/下载/评论等行为获取积分，6 级成长体系 |
| 🔗 **外部对接** | 图书馆检索、教务查询、实验室预约接口（骨架） |

---

## 🛠 技术栈

### 后端

- **Java 17** + **Spring Boot 2.7**
- **Spring Security** + **JWT** 无状态认证
- **Spring Data JPA** + **MySQL 8.0**
- **Redis** 缓存 / 搜索热词 / Token 黑名单
- **Maven** 多模块管理

### 前端

- **Vue 3.5** + **Vite 8**
- **Element Plus** UI 组件库
- **Pinia** 状态管理
- **Vue Router 4** 路由
- **Axios** HTTP 请求（自动令牌刷新）

---

## 📂 项目结构

```
campus-share/
├── campus-common/          # 公共模块：统一响应、异常处理、雪花ID
├── campus-security/        # 安全模块：JWT、Spring Security、模拟LDAP
├── campus-user/            # 用户模块：登录、个人信息、积分等级
├── campus-resource/        # 资源模块：上传下载、分类、搜索、收藏、版本
├── campus-social/          # 社交模块：评论、讨论区、关注、私信
├── campus-admin/           # 管理模块：用户管理、资源审核、统计面板
├── campus-integration/     # 对接模块：图书馆、教务、实验室（骨架）
├── campus-server/          # 启动模块：SpringBoot 入口、配置文件
├── campus-web/             # 前端：Vue 3 + Element Plus
└── pom.xml                 # 父 POM
```

---

## 🚀 快速开始

### 环境要求

- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Node.js 20+
- Maven 3.8+

### 1. 启动 MySQL 和 Redis

确保 MySQL 和 Redis 服务已启动，默认配置：
- MySQL：`localhost:3306`，用户名 `root`，密码 `123456`
- Redis：`localhost:6379`

### 2. 启动后端

```bash
cd campus-share
mvn clean compile -pl campus-server -am
mvn spring-boot:run -pl campus-server
```

首次启动会自动创建数据库 `campus_share` 和相关表结构，并写入默认分类数据。

### 3. 启动前端

```bash
cd campus-share/campus-web
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:3000`，API 请求自动代理到后端 `8080` 端口。

### 4. 测试登录

| 角色 | 账号 | 密码 |
|------|------|------|
| 学生 | `2023001` ~ `2023020` | `123456` |
| 教师 | `T001` ~ `T005` | `123456` |
| 管理员 | `admin` | `123456` |

---

## ⚙️ 配置说明

主要配置文件位于 [application.yml](campus-server/src/main/resources/application.yml)：

```yaml
server.port: 8080                          # 服务端口
spring.datasource.url: jdbc:mysql://...    # 数据库连接
spring.redis.host: localhost               # Redis 地址
jwt.access-token-expire: 1800000           # 访问令牌 30 分钟
jwt.refresh-token-expire: 604800000        # 刷新令牌 7 天
file.upload.path: ./uploads                # 文件上传路径
file.upload.max-size: 50MB                 # 单文件最大 50MB
```

---

## 📡 API 概览

| 模块 | 端点前缀 | 说明 |
|------|---------|------|
| 认证 | `/api/auth/*` | 登录、刷新令牌、退出 |
| 用户 | `/api/user/*` | 个人信息、用户主页 |
| 资源 | `/api/resources/*` | 上传、浏览、下载、版本 |
| 分类 | `/api/categories/*` | 分类树、分类管理 |
| 搜索 | `/api/search/*` | 热词、建议、首页数据 |
| 社交 | `/api/comments/*` `/api/follow/*` `/api/messages/*` `/api/discussions/*` | 评论、关注、私信、讨论 |
| 收藏 | `/api/favorites/*` | 收藏资源 |
| 管理 | `/api/admin/*` `/api/announcements/*` | 用户管理、审核、统计、公告 |
| 对接 | `/api/integration/*` | 图书馆、教务、实验室 |

---

## 🧪 测试账号体系

系统内置模拟 LDAP，预置 26 个账号：
- **20 个学生**：`2023001` ~ `2023020`，密码 `123456`
- **5 个教师**：`T001` ~ `T005`，密码 `123456`
- **1 个管理员**：`admin`，密码 `123456`

