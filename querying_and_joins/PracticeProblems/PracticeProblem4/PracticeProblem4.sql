-- List customers who have never placed an order

SELECT
    c.customer_id,
    c.name,
    c.city
FROM retail_db.customers c
LEFT JOIN retail_db.orders o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL
ORDER BY c.name;