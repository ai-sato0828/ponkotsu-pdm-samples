SELECT c.row_id
FROM candidates c
WHERE c.customer_no NOT IN (
    SELECT b.customer_no FROM exclusions b
    WHERE b.customer_no IS NOT NULL
)
ORDER BY c.row_id
