# IT 学习天地

软件工程 2024 级 7 班 JavaEE 课程设计项目一。Vue 3 + Vite 前端，Spring Boot 3.5 + Spring MVC + MyBatis 后端，PostgreSQL 持久化。

## 在这台电脑运行

当前 PostgreSQL 16.8 已在 `127.0.0.1:5432` 运行，并建好了 `it_learning` 数据库和专用账号 `it_learning_app`。后端首次启动会自动建表和加载示例数据。

在项目根目录打开 PowerShell，执行：

```powershell
pwsh -File .\run-local.ps1
```

打开 [http://127.0.0.1:5173](http://127.0.0.1:5173)。脚本会使用 PATH 上的 JDK 和 Maven，或使用本机 IntelliJ IDEA 自带的 Java 21 和 Maven。前端需要 Node.js 20.19+ 或 22.12+。

如需手动启动，先在后端终端设置 `COURSE_DB_PASSWORD`，并为已有数据的库设置 `SPRING_SQL_INIT_MODE=never` 和 `COURSE_DEMO_SEED_ENABLED=false`。然后在两个终端分别运行：

```powershell
mvn -f backend/pom.xml spring-boot:run
```

```powershell
cd frontend
npm ci
npm run dev -- --host 127.0.0.1
```

如重启 Windows 后本机 PostgreSQL 未启动，可以运行 `D:\tools\pgsql\start-db.ps1`。将项目移到其他电脑时，用其 PostgreSQL 管理员在 `psql` 中创建专用账号和空数据库：

```sql
CREATE ROLE it_learning_app LOGIN;
\password it_learning_app
CREATE DATABASE it_learning OWNER it_learning_app;
```

本机 PostgreSQL 使用 `scram-sha-256` 认证。`run-local.ps1` 会在使用默认本机连接时读取当前 Windows 用户加密保存的凭据。

在另一台电脑上，可以把 `backend/config/application.properties.example` 复制为同目录下的 `application.properties`，填入那台电脑的数据库连接信息。将 IDEA 的工作目录设为 `backend`，或者在 PowerShell 中进入 `backend` 后执行 `mvn spring-boot:run`。实际配置文件已加入 `.gitignore`。

如果需要迁移已有帖子、用户和积分，请用 `pg_dump -Fc` 将原库备份到项目目录之外，再用 `pg_restore` 恢复到目标机的空库。恢复完成后，取消本地 `application.properties` 末尾两项的注释，再启动后端。

部署时通过服务器的密钥管理或服务配置注入 `COURSE_DB_URL`、`COURSE_DB_USER`、`COURSE_DB_PASSWORD`，并为服务器设置单独的数据库密码。如果部署前已经恢复了数据库，设置 `SPRING_SQL_INIT_MODE=never` 和 `COURSE_DEMO_SEED_ENABLED=false`，避免启动时自动建表或补充演示数据。

## 功能与积分

| 操作 | 游客 | 会员 |
| --- | --- | --- |
| 浏览版块、搜索、阅读文章和问答、查看资源列表 | 可以 | 可以 |
| 注册账号 | +20 积分 | — |
| 发布文章 | 登录后可操作 | +10 积分 |
| 发布问题 | 登录后可操作 | 可以 |
| 解答其他会员的问题 | 登录后可操作 | 每题一次，+5 积分 |
| 兑换和下载资源 | 登录后可操作 | 首次兑换扣除标价，之后可再次下载 |
| 查看积分明细 | 登录后可操作 | 仅本人 |

演示路径为注册、发布文章、打开「Spring 事务没有回滚，应该从哪里排查？」并回答、兑换 12 积分的 Spring Boot 资源、下载 Markdown、核对积分流水。余额依次为 20、30、35、23。

## 项目架构

前端按页面组织，后端按会员、社区、资源和积分组织。后端各模块内部使用 Controller、Service 和 Mapper 处理 HTTP、业务规则和数据库操作。

- [模块入口与事务](docs/architecture.md)
- [数据库表与备份恢复](docs/database.md)

| 层 | 职责 |
| --- | --- |
| Controller | Spring MVC 请求映射、参数校验、HTTP 会话与状态码 |
| Service | 会员规则、发布与答疑、积分事务和兑换授权 |
| Mapper | MyBatis 参数化 SQL、查询、行锁与数据写入 |
| Entity | 会员、版块、帖子、解答、资源及积分流水的数据模型 |

`backend/src/main/resources/schema.sql` 定义 PostgreSQL 表结构。首页使用 HoloMosaic 绘制可随鼠标互动的金属方块背景。学习社区使用 Lenis 实现滚轮缓动，开启系统「减少动态效果」时使用原生滚动。

## 验证

```powershell
mvn -f backend/pom.xml test
npm --prefix frontend run build
```

接口测试使用同一个 PostgreSQL 实例中新建的独立测试 Schema，结束后清理。
