SELECT o.order_id,
       COALESCE(SUM(l.amount), 0) AS billed,
       COALESCE(SUM(p.amount), 0) AS paid
FROM orders o
LEFT JOIN lines l ON l.order_id = o.order_id
LEFT JOIN payments p ON p.order_id = o.order_id
GROUP BY o.order_id
ORDER BY o.order_id
