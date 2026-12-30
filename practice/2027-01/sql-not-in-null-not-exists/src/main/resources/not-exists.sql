SELECT c.row_id
FROM candidates c
WHERE NOT EXISTS (
    SELECT 1 FROM exclusions b
    WHERE b.customer_no = c.customer_no
)
ORDER BY c.row_id
