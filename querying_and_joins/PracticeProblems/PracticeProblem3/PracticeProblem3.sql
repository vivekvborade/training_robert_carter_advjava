-- Show each order with the customer's name using a join

SELECT
    o.order_id,
    o.order_date,
    o.status,
    c.name AS customer_name
FROM retail_db.orders o
JOIN retail_db.customers c ON c.customer_id = o.customer_id
ORDER BY o.order_id;