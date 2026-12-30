SELECT l.line_id, l.amount AS billed,
       p.payment_id, p.amount AS paid
FROM orders o
LEFT JOIN lines l ON l.order_id = o.order_id
LEFT JOIN payments p ON p.order_id = o.order_id
WHERE o.order_id = 501
ORDER BY l.line_id, p.payment_id
