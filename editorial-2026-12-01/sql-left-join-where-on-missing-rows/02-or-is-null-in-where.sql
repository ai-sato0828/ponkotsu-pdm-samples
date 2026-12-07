SELECT w.id AS warehouse_id, COUNT(s.id) AS shipped_count
FROM warehouses AS w
LEFT JOIN shipments AS s ON s.warehouse_id = w.id
WHERE w.active = 1
  AND (
      (s.ship_date = :report_date AND s.status = 'SHIPPED')
      OR s.id IS NULL
  )
GROUP BY w.id
ORDER BY w.id;
