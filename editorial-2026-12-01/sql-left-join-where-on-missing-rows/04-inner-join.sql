SELECT w.id AS warehouse_id, COUNT(s.id) AS shipped_count
FROM warehouses AS w
INNER JOIN shipments AS s
  ON s.warehouse_id = w.id
 AND s.ship_date = :report_date
 AND s.status = 'SHIPPED'
WHERE w.active = 1
GROUP BY w.id
ORDER BY w.id;
