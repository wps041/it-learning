# PostgreSQL 积分流水对账练习

## 核对余额

这个项目的每次积分变动都写入 point_entries。用左连接保留无流水的示例作者，比较流水合计与会员表余额。

```sql
SELECT m.id, m.username, m.points, COALESCE(SUM(e.delta), 0) AS sum_delta
FROM members m
LEFT JOIN point_entries e ON e.member_id = m.id
GROUP BY m.id, m.username, m.points
HAVING m.points <> COALESCE(SUM(e.delta), 0);
```

预期无结果。若出现记录，用会员 ID 查询对应流水，找出首次不一致的事件。

## 复核逐笔余额

```sql
SELECT id, member_id, event_type, delta, balance,
       SUM(delta) OVER (
           PARTITION BY member_id ORDER BY id ROWS UNBOUNDED PRECEDING
       ) AS expected_balance
FROM point_entries
ORDER BY member_id, id;
```

## 延伸练习

让新账号注册、发文、兑换一次，写出预期的三笔变动。执行查询，核对数据库结果与页面显示是否一致。
