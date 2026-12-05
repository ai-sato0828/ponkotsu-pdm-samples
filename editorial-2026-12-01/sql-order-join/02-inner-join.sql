SELECT
    o.id AS order_id,
    oi.id AS item_id,
    oi.quantity,
    oi.unit_price_yen
FROM orders AS o
INNER JOIN order_items AS oi ON oi.order_id = o.id
ORDER BY o.id, oi.id;
