-- Find categories with more than 5 products using HAVING.

SELECT
    c.category_id,
    c.name,
    COUNT(p.product_id) AS product_count
FROM retail_db.categories c
JOIN retail_db.products p ON p.category_id = c.category_id
GROUP BY c.category_id, c.name
HAVING COUNT(p.product_id) > 5
ORDER BY c.name;