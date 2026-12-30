SELECT h.product_id, h.history_id, h.effective_on, h.price
FROM price_history h
JOIN (
    SELECT product_id, MAX(effective_on) AS latest_day
    FROM price_history
    WHERE effective_on <= ?
    GROUP BY product_id
) last_day ON last_day.product_id = h.product_id
          AND last_day.latest_day = h.effective_on
ORDER BY h.product_id, h.history_id
