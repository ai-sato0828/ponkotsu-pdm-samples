SELECT
    o.id AS order_id,
    COUNT(*) AS joined_row_count,
    COUNT(oi.id) AS item_count,
    SUM(oi.quantity * oi.unit_price_yen) AS raw_total_yen,
    COALESCE(SUM(oi.quantity * oi.unit_price_yen), 0) AS total_yen
FROM orders AS o
LEFT JOIN order_items AS oi ON oi.order_id = o.id
GROUP BY o.id
ORDER BY o.id;
