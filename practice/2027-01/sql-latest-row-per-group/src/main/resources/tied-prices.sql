SELECT product_id, history_id, effective_on, price
FROM (
    SELECT h.*,
           RANK() OVER (
               PARTITION BY product_id
               ORDER BY effective_on DESC
           ) AS pos
    FROM price_history h
    WHERE effective_on <= ?
) ranked
WHERE pos = 1
ORDER BY product_id, history_id
