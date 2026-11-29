# PostgreSQL 数据库

建表脚本位于 `backend/src/main/resources/schema.sql`。默认库名为 `it_learning`。

| 表 | 保存内容 |
| --- | --- |
| `members` | 用户名、昵称、密码哈希和积分余额 |
| `boards` | 技术版块 |
| `posts` | 文章和问题，关联版块与作者 |
| `answers` | 解答，每位会员对同一个问题最多回答一次 |
| `resources` | 学习资料、内容、所属版块和兑换积分 |
| `point_entries` | 注册、发文、解答和兑换流水 |

资源兑换权限由 `point_entries` 的兑换流水判定。应备份整个应用库，恢复表结构、数据和主键序列。

## 备份与恢复

在源机器上运行，归档放在项目目录之外。

```powershell
pg_dump -h 127.0.0.1 -p 5432 -U it_learning_app -d it_learning -Fc -f D:\it_learning.backup
pg_restore --list D:\it_learning.backup
```

在目标机创建项目角色和由该角色拥有的空数据库，随后使用目标机的密码恢复。

```powershell
pg_restore -h 127.0.0.1 -p 5432 -U it_learning_app -d it_learning --no-owner --no-privileges --single-transaction D:\it_learning.backup
```

使用 [项目启动说明](../README.md) 配置连接，并为恢复后的库设置 `SPRING_SQL_INIT_MODE=never` 和 `COURSE_DEMO_SEED_ENABLED=false`。归档包含业务数据，应通过私下渠道传输。
