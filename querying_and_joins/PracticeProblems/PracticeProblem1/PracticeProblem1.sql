-- List all customers from Pune, sorted by name

SELECT *
FROM retail_db.customers
WHERE city = 'Pune'
ORDER BY name;