# 校园失物招领系统

> Campus Lost and Found System

## 一、项目简介

校园失物招领系统是一个面向校园用户的失物招领平台，旨在解决校园内失物招领信息分散在微信群、QQ群、表白墙中的问题。系统支持用户注册登录、发布失物或招领信息、浏览信息列表、搜索信息、查看详情、留言联系、管理个人发布内容等功能。

## 二、技术栈

### 后端

| 技术 | 说明 |
|---|---|
| Java 17 | 编程语言 |
| Spring Boot 3.2.7 | 后端框架 |
| Spring MVC | 接口开发 |
| MyBatis Plus 3.5.7 | 数据库操作 |
| MySQL 8.0 | 数据库存储 |
| Maven | 项目构建 |
| JWT (jjwt 0.12) | 登录认证 |
| Lombok | 简化代码 |
| Hutool 5.8 | 工具类（BCrypt 加密） |
| Knife4j | 接口文档 |

### 前端

| 技术 | 说明 |
|---|---|
| Vue 3 | 前端框架 |
| Vite 5 | 构建工具 |
| Element Plus | UI 组件库 |
| Vue Router 4 | 页面路由 |
| Axios | HTTP 请求 |

### 开发工具

| 工具 | 用途 |
|---|---|
| IntelliJ IDEA | 后端开发 |
| VS Code | 前端开发 |
| MySQL / Navicat | 数据库管理 |
| Postman / Apifox | 接口测试 |

## 三、功能模块

### MVP 基础版（已实现）

#### 用户模块
- 用户注册
- 用户登录（JWT Token）
- 获取当前用户信息
- 修改个人资料
- 退出登录

#### 失物招领信息模块
- 发布失物/招领信息
- 发布时支持上传物品图片（jpg/png/gif/webp，≤10MB），也可手动粘贴图片链接
- 首页分页展示信息列表
- 按类型（失物/招领）筛选
- 按分类（校园卡、电子产品、书籍等）筛选
- 按状态（待处理/已完成）筛选
- 关键词搜索（标题和描述模糊匹配）
- 查看信息详情（浏览量自增）
- 修改自己发布的信息
- 删除自己发布的信息（逻辑删除）
- 标记已完成
- 查看我的发布

#### 留言模块
- 在信息详情页发布留言
- 查看某条信息下的留言列表
- 留言发布者可删除自己的留言
- 信息发布者可删除该信息下的任何留言

#### 认领模块
- 认领人提交认领申请（认领说明 + 联系方式）
- 发布者在详情页查看申请，可"通过认领"或"拒绝"
- 通过认领后信息自动标记为已完成，其余待处理申请自动拒绝
- "我的认领"页面查看申请状态（待处理/已通过/已拒绝），待处理申请可撤销

#### 图片上传
- 接口：`POST /api/upload`（需登录，multipart 字段名 `file`）
- 上传目录通过 `application.yml` 的 `app.upload-dir` 配置，默认 `./uploads`
- 通过 `/uploads/**` 静态资源路径访问，仅允许常见图片格式

#### 权限控制
- 发布、修改、删除、标记完成等操作需登录
- 只能操作自己发布的信息
- 列表和详情无需登录即可访问

## 四、数据库设计

### 用户表 `user`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 主键 |
| username | VARCHAR(50) | 用户名，唯一 |
| password | VARCHAR(255) | 加密后的密码 |
| nickname | VARCHAR(50) | 昵称 |
| phone | VARCHAR(20) | 手机号 |
| email | VARCHAR(100) | 邮箱 |
| avatar | VARCHAR(255) | 头像URL |
| role | TINYINT | 角色：0普通用户，1管理员 |
| status | TINYINT | 状态：0正常，1禁用 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 失物招领信息表 `lost_item`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 主键 |
| user_id | BIGINT | 发布者ID |
| type | TINYINT | 类型：0失物，1招领 |
| title | VARCHAR(100) | 标题 |
| description | TEXT | 详细描述 |
| category | VARCHAR(50) | 物品分类 |
| location | VARCHAR(100) | 地点 |
| event_time | DATETIME | 丢失/拾取时间 |
| contact_name | VARCHAR(50) | 联系人 |
| contact_info | VARCHAR(100) | 联系方式 |
| image_url | VARCHAR(255) | 图片URL |
| status | TINYINT | 状态：0待处理，1已完成 |
| view_count | INT | 浏览次数 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 留言表 `comment`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 主键 |
| item_id | BIGINT | 信息ID |
| user_id | BIGINT | 留言者ID |
| content | VARCHAR(500) | 留言内容 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

### 认领申请表 `claim`

| 字段 | 类型 | 说明 |
|---|---|---|
| id | BIGINT | 主键 |
| item_id | BIGINT | 失物招领信息ID |
| user_id | BIGINT | 认领用户ID |
| message | VARCHAR(500) | 认领说明 |
| contact_info | VARCHAR(100) | 认领人联系方式 |
| status | TINYINT | 状态：0待处理，1已通过，2已拒绝 |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |
| deleted | TINYINT | 逻辑删除 |

## 五、接口说明

### 接口前缀：`/api`

### 统一返回格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 用户接口

| 方法 | 路径 | 说明 | 需要登录 |
|---|---|---|---|
| POST | /api/user/register | 用户注册 | 否 |
| POST | /api/user/login | 用户登录 | 否 |
| GET | /api/user/me | 获取当前用户信息 | 是 |
| PUT | /api/user/profile | 修改个人资料 | 是 |

### 失物招领信息接口

| 方法 | 路径 | 说明 | 需要登录 |
|---|---|---|---|
| POST | /api/items | 发布信息 | 是 |
| GET | /api/items | 分页查询列表 | 否 |
| GET | /api/items/{id} | 查询详情 | 否 |
| PUT | /api/items/{id} | 修改信息 | 是 |
| DELETE | /api/items/{id} | 删除信息 | 是 |
| PUT | /api/items/{id}/finish | 标记已完成 | 是 |
| GET | /api/items/my | 我的发布 | 是 |

### 留言接口

| 方法 | 路径 | 说明 | 需要登录 |
|---|---|---|---|
| POST | /api/comments | 发布留言 | 是 |
| GET | /api/comments/item/{itemId} | 查询留言 | 否 |
| DELETE | /api/comments/{id} | 删除留言 | 是 |

### 认领接口

| 方法 | 路径 | 说明 | 需要登录 |
|---|---|---|---|
| POST | /api/claims | 提交认领申请 | 是 |
| GET | /api/claims/item/{itemId} | 查询某信息下的申请（仅发布者） | 是 |
| GET | /api/claims/my | 分页查询我的认领申请 | 是 |
| PUT | /api/claims/{id}/approve | 通过认领 | 是 |
| PUT | /api/claims/{id}/reject | 拒绝认领 | 是 |
| DELETE | /api/claims/{id} | 撤销认领申请 | 是 |

### 上传接口

| 方法 | 路径 | 说明 | 需要登录 |
|---|---|---|---|
| POST | /api/upload | 上传图片，返回可访问 URL | 是 |

### 接口文档

项目启动后访问：`http://localhost:8080/doc.html`

## 六、项目启动方式

### 1. 数据库准备

```bash
# 执行 src/main/resources/db/init.sql
# 或手动创建数据库并执行 SQL
```

### 2. 修改配置

编辑 `src/main/resources/application.yml`，修改数据库用户名和密码：

```yaml
spring:
  datasource:
    username: root
    password: 你的密码
```

### 3. 启动后端

```bash
cd campus-lost-found-backend
mvn spring-boot:run
```

后端运行在 `http://localhost:8080`

### 4. 启动前端

```bash
cd campus-lost-found-frontend
npm install
npm run dev
```

前端运行在 `http://localhost:3000`

### 5. 测试接口

- 使用 Postman / Apifox 导入接口文档测试
- 或访问 `http://localhost:8080/doc.html` 使用 Knife4j 在线测试

## 七、项目结构

### 后端

```text
campus-lost-found-backend
├── src/main/java/com/example/lostfound
│   ├── LostFoundApplication.java       # 启动类
│   ├── common/                           # 通用类
│   │   ├── Result.java                   # 统一返回结果
│   │   └── PageResult.java               # 分页返回结果
│   ├── config/                           # 配置
│   │   ├── WebMvcConfig.java             # CORS + 拦截器
│   │   ├── MyBatisPlusConfig.java        # 分页插件
│   │   └── JwtInterceptor.java           # JWT 拦截器
│   ├── controller/                       # 控制器
│   │   ├── HealthController.java
│   │   ├── UserController.java
│   │   ├── LostItemController.java
│   │   └── CommentController.java
│   ├── service/                          # 服务接口
│   │   ├── UserService.java
│   │   ├── LostItemService.java
│   │   ├── CommentService.java
│   │   └── impl/                         # 服务实现
│   ├── mapper/                           # 数据访问
│   │   ├── UserMapper.java
│   │   ├── LostItemMapper.java
│   │   └── CommentMapper.java
│   ├── entity/                           # 实体类
│   │   ├── User.java
│   │   ├── LostItem.java
│   │   └── Comment.java
│   ├── dto/                              # 请求参数
│   ├── vo/                               # 返回对象
│   ├── exception/                        # 异常处理
│   │   ├── BusinessException.java
│   │   └── GlobalExceptionHandler.java
│   └── utils/                            # 工具类
│       ├── JwtUtils.java
│       ├── PasswordUtils.java
│       └── UserContext.java
├── src/main/resources
│   ├── application.yml
│   ├── db/init.sql
│   └── mapper/
│       ├── LostItemMapper.xml
│       └── CommentMapper.xml
└── pom.xml
```

### 前端

```text
campus-lost-found-frontend
├── src
│   ├── api/                    # 接口请求
│   │   ├── user.js
│   │   ├── lostItem.js
│   │   └── comment.js
│   ├── components/             # 组件
│   │   ├── NavBar.vue
│   │   ├── ItemCard.vue
│   │   └── CommentList.vue
│   ├── router/
│   │   └── index.js            # 路由配置
│   ├── utils/
│   │   ├── request.js          # Axios 封装
│   │   └── auth.js             # Token 管理
│   ├── views/                  # 页面
│   │   ├── Login.vue
│   │   ├── Register.vue
│   │   ├── Home.vue
│   │   ├── Publish.vue
│   │   ├── ItemDetail.vue
│   │   ├── MyItems.vue
│   │   └── Profile.vue
│   ├── App.vue
│   └── main.js
├── index.html
├── vite.config.js
└── package.json
```

## 八、项目亮点

1. **分层架构清晰**：Controller → Service → Mapper 三层架构，职责明确，易于维护
2. **JWT 登录认证**：使用 JWT + 拦截器实现无状态认证，通过 ThreadLocal 传递用户上下文
3. **权限控制严谨**：修改/删除操作校验发布者身份，防止越权操作
4. **数据库设计合理**：type 区分失物/招领、status 管理状态、deleted 逻辑删除
5. **分页搜索完善**：支持多条件组合筛选 + 关键词模糊搜索
6. **前后端分离**：Vue 3 + Element Plus 构建 SPA 应用，Vite 代理解决跨域

## 九、后续优化方向

- [ ] 图片上传（MultipartFile 上传 + 本地存储或云存储）
- [ ] 管理员后台（审核信息、管理用户、数据统计）
- [ ] Redis 缓存首页热门信息
- [ ] 敏感词过滤
- [ ] 邮箱/短信通知
- [ ] 部署到云服务器

## 十、简历描述参考

```text
校园失物招领系统
技术栈：Spring Boot、MyBatis Plus、MySQL、JWT、Vue3、Element Plus、Axios

项目描述：
该项目是一个面向校园场景的失物招领平台，支持用户注册登录、失物/招领信息发布、
分页搜索、详情查看、留言互动、个人发布管理等功能。

主要工作：
1. 负责后端接口设计与实现，采用 Controller-Service-Mapper 分层架构，
   提高代码可维护性。
2. 设计 user、lost_item、comment 等核心数据表，支持信息分类、状态管理、
   逻辑删除和分页查询。
3. 使用 JWT 实现用户登录认证，并通过拦截器完成接口权限校验。
4. 实现发布者权限控制，保证用户只能修改或删除自己发布的信息。
5. 使用 Vue3 + Element Plus 实现前端页面，并通过 Axios 完成前后端接口联调。
```

---

**开发时间**：2026年7月

**当前版本**：v1.0.0（MVP 基础版）
