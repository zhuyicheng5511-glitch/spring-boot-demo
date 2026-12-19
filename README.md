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
├── src/                # Spring Boot 后端源码与配置
├── frontend/           # Vue 3 + Vite 前端源码
├── notes/              # 学习复盘笔记
└── pom.xml             # Maven 配置
```

## 快速启动

### 1. 准备数据库
确保本地 MySQL 8 已启动，并创建数据库 `todo_db`（含 `user`、`todo` 表）。默认连接配置见 `src/main/resources/application.properties`，按本机环境调整用户名与密码即可。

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
