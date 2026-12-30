SELECT c.row_id
FROM candidates c
WHERE c.customer_no NOT IN (
    SELECT b.customer_no FROM exclusions b
)
ORDER BY c.row_id
