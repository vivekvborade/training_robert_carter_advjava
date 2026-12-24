-- Insert a product and update its price if the SKU already exists, using ON CONFLICT.
INSERT INTO products (sku, name, category, price)
VALUES ('LAP-001', 'Laptop', 'Electronics', 899.99)
ON CONFLICT (sku)
DO UPDATE SET price = EXCLUDED.price;