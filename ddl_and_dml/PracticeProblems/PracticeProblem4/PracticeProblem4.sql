-- Increase all product prices in one category by 10%.
UPDATE products
SET price = price * 1.10
WHERE category = 'Electronics';