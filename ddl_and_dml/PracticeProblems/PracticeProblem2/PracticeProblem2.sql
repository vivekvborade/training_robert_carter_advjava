-- Add a CHECK so product price must be greater than 0.
CREATE TABLE IF NOT EXISTS products (
    product_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku text NOT NULL UNIQUE,
    name text NOT NULL,
    category text NOT NULL,
    price numeric(10, 2) NOT NULL
);

ALTER TABLE products
    ADD CONSTRAINT products_price_check
    CHECK (price > 0);