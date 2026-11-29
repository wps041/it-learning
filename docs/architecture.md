# 项目架构

Vue 通过 `/api` 调用 Spring Boot。后端的业务模块使用 MyBatis 访问同一个 PostgreSQL 数据库。

## 前端

| 文件 | 职责 |
| --- | --- |
| `frontend/src/App.vue` | 页面布局、哈希路由、转场、会话和操作弹窗 |
| `frontend/src/views/LandingPage.vue` | 首页及 HoloMosaic 背景 |
| `frontend/src/views/CommunityView.vue` | 学习社区的筛选、分页和阅读区 |
| `frontend/src/views/PostDetailView.vue` | 帖子详情、解答列表和回复表单 |
| `frontend/src/views/ResourceLibraryView.vue` | 资源筛选、兑换入口与下载链接 |
| `frontend/src/views/PointsCenterView.vue` | 积分余额、获取规则和流水 |
| `frontend/src/composables/useWorkspacePages.js` | 三个详情页的加载状态、请求取消和重试 |
| `frontend/src/api.js` | 请求发送和 HTTP 错误处理 |

## 后端

下列模块都在 `backend/src/main/java/edu/course/itlearning/`。入口类为 `ItLearningApplication.java`。

| 模块 | 接口或职责 |
| --- | --- |
| `member` | `/api/auth/*`、`/api/me`，管理会员和登录 |
| `community` | `/api/boards`、`/api/posts*`，管理版块、帖子和解答 |
| `resource` | `/api/resources*`，提供目录、兑换和下载 |
| `points` | `/api/points`，提供积分流水与记账操作 |
| `common` | 会话读写、异常响应和 MyBatis 生成主键支持 |
| `bootstrap` | 根据 `course.demo.seed.enabled` 加载课程演示数据 |

写操作由业务 Service 开启事务。注册、发表文章和提交解答在相应业务事务内记账。资源兑换锁住会员余额，查询兑换状态，再更新余额并写入流水。重复兑换返回已兑换状态。下载使用兑换流水检查权限。

后端接口集成测试创建独立的 PostgreSQL 测试 Schema，覆盖游客权限、演示数据初始化、积分和资源兑换。前端通过 `npm --prefix frontend run build` 验证生产构建。
