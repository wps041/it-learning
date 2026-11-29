# SQL 查询与索引练习

## 数据约定

设 posts 有 id、board_id、author_id 与 created_at，answers 有 post_id 与 author_id。

练习一：查询指定板块最新 20 条帖子，按时间与 id 倒序排列。
练习二：查询帖子及其回答数，保留没有回答的帖子。
练习三：为练习一设计联合索引，并用 EXPLAIN 对比执行计划。

## 参考

```sql
SELECT p.id, COUNT(a.post_id) AS answer_count
FROM posts p
LEFT JOIN answers a ON a.post_id = p.id
WHERE p.board_id = ?
GROUP BY p.id;
```

联合索引可以从 (board_id, created_at, id) 开始验证。写入频率高、表很小或选择性低时，数据库可能采用其他计划，应以 EXPLAIN 为准。
