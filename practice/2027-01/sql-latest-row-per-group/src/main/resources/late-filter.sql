SELECT product_id, history_id, effective_on, price
FROM (
    SELECT h.*,
           ROW_NUMBER() OVER (
               PARTITION BY product_id
               ORDER BY effective_on DESC, history_id DESC
           ) AS rn
    FROM price_history h
) ranked
WHERE rn = 1 AND effective_on <= ?
ORDER BY product_id
