-- Retail database setup
-- Run this script to create the schema and sample data used in the querying examples.

CREATE SCHEMA IF NOT EXISTS retail_db;
SET search_path TO retail_db;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    customer_id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(100)
);

CREATE TABLE categories (
    category_id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE products (
    product_id INTEGER PRIMARY KEY,
    sku VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category_id INTEGER NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

CREATE TABLE orders (
    order_id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    order_item_id INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL,
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT chk_order_items_quantity
        CHECK (quantity > 0)
);

INSERT INTO categories (category_id, name) VALUES
    (1, 'Electronics'),
    (2, 'Books'),
    (3, 'Clothing');

INSERT INTO customers (customer_id, name, city) VALUES
    (1, 'Asha', 'Pune'),
    (2, 'Ravi', 'Mumbai'),
    (3, 'Vivek', 'Pune'),
    (4, 'Neha', 'Delhi'),
    (5, 'Kiran', NULL);

INSERT INTO products (product_id, sku, name, category_id, price) VALUES
    (1, 'E-100', 'Laptop', 1, 55000.00),
    (2, 'E-200', 'Headphones', 1, 2500.00),
    (3, 'B-100', 'Java Book', 2, 650.00),
    (4, 'B-200', 'SQL Book', 2, 550.00),
    (5, 'C-100', 'T-Shirt', 3, 999.00),
    (6, 'E-300', 'Phone', 1, 25000.00);

INSERT INTO orders (order_id, customer_id, order_date, status) VALUES
    (101, 1, '2026-11-01', 'DELIVERED'),
    (102, 2, '2026-11-03', 'SHIPPED'),
    (103, 3, '2026-11-10', 'PLACED'),
    (104, 3, '2026-11-12', 'DELIVERED');

INSERT INTO order_items (order_item_id, order_id, product_id, quantity) VALUES
    (1, 101, 1, 1),
    (2, 101, 3, 2),
    (3, 102, 2, 1),
    (4, 103, 5, 3),
    (5, 104, 6, 1),
    (6, 104, 4, 1);
