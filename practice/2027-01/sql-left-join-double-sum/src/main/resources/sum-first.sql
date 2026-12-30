WITH billed_by_order AS (
    SELECT order_id, SUM(amount) AS billed
    FROM lines
    GROUP BY order_id
),
paid_by_order AS (
    SELECT order_id, SUM(amount) AS paid
    FROM payments
    GROUP BY order_id
)
SELECT o.order_id,
       COALESCE(l.billed, 0) AS billed,
       COALESCE(p.paid, 0) AS paid
FROM orders o
LEFT JOIN billed_by_order l ON l.order_id = o.order_id
LEFT JOIN paid_by_order p ON p.order_id = o.order_id
ORDER BY o.order_id
