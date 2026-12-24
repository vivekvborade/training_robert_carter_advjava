-- Find the total number of orders per customer

SELECT
    c.customer_id,
    c.name,
    COUNT(o.order_id) AS order_count
FROM retail_db.customers c
LEFT JOIN retail_db.orders o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.name
ORDER BY c.name;