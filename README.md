# Todo 待办任务练习项目

基于 **Spring Boot + Vue 3** 的前后端分离多用户待办任务管理系统，支持用户注册登录、JWT 鉴权、多用户数据隔离、条件分页筛选及批量操作。

## 技术栈

### 后端
- Java 17 / Spring Boot 4.1.2
- MyBatis 4.0.0 / MySQL 8
- BCrypt 密码加密（`jbcrypt`）+ JWT 鉴权（`jjwt` 0.12.6）
- SpringDoc OpenAPI（Swagger UI）

### 前端
- Vue 3 + Vite 8 + JavaScript + Axios
- 纯手写 CSS（无 UI 框架、无 Vue Router / Pinia）
- Vite 开发代理转发 `/auth`、`/todos` 至后端 `8080` 端口

## 主要功能
- **用户认证**：注册、登录、退出登录、Token 本地持久化与 `401` 自动登出
- **多用户隔离**：基于 JWT + 拦截器 + `ThreadLocal` 上下文隔离各用户数据
- **任务管理**：新增、行内编辑、标记完成、单条详情、单条删除、逻辑删除
- **筛选与分页**：关键词模糊搜索、状态筛选（全部 / 进行中 / 已完成）、分页与每页条数切换
- **批量操作**：批量新增、全量替换、勾选批量删除、清空全部

## 目录结构

```text
practice/
├── src/                # Spring Boot 后端源码
├── frontend/           # Vue 3 + Vite 前端源码
└── pom.xml             # Maven 配置
```

## 快速启动

### 1. 准备数据库与配置文件
确保本地 MySQL 8 已启动，并创建数据库 `todo_db`（含 `user`、`todo` 表）。

由于 `src/main/resources/application.properties` 已加入 `.gitignore` 未提交到仓库，首次运行前需手动新建该文件并填写本机配置：

```properties
spring.application.name=practice
spring.datasource.url=jdbc:mysql://localhost:3306/todo_db?serverTimezone=UTC&characterEncoding=utf8
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
mybatis.mapper-locations=classpath:mapper/*.xml
mybatis.configuration.map-underscore-to-camel-case=true
# JWT 密钥（HS256 要求至少 32 字节）
jwt.secret=replace-with-your-secret-key-at-least-32-bytes
# Token 有效期（毫秒，默认 24 小时）
jwt.expiration=86400000
```

### 2. 启动后端（端口 `8080`）
在 IDEA 中直接运行 `PracticeApplication`，或在项目根目录执行：

```powershell
.\mvnw.cmd spring-boot:run
```

- 接口文档（Swagger UI）：`http://localhost:8080/swagger-ui/index.html`

### 3. 启动前端（端口 `5173`）

```powershell
cd frontend
npm install
npm run dev
```

- 浏览器访问：`http://localhost:5173/`
