# Querying and Joins in Java

## Learning outcomes

After studying these notes, you should be able to:

- filter, sort, and page rows with `SELECT`;
- calculate totals, averages, counts, minimums, and maximums;
- use `GROUP BY` and `HAVING`;
- combine tables with inner, outer, cross, and self joins;
- write order reports for a small retail database;
- run SQL safely from Java with JDBC and `PreparedStatement`.

This lesson separates **SQL** (the language used to query a database) from **JDBC** (the Java API used to send SQL to the database).

---

## 1. A sample retail schema

The examples use a small retail database.

### Tables

```text
customers
+-------------+----------------+
| customer_id | name           |
| city        |                |
+-------------+----------------+

orders
+----------+-------------+-------------+------------+
| order_id | customer_id | order_date  | status     |
+----------+-------------+-------------+------------+

order_items
+--------------+----------+-----------+----------+
| order_item_id| order_id | product_id| quantity |
+--------------+----------+-----------+----------+

products
+------------+------+----------------+-------------+-------+
| product_id | sku  | name           | category_id | price |
+------------+------+----------------+-------------+-------+

categories
+-------------+------------+
| category_id | name       |
+-------------+------------+
```

### SQL data used by the examples

```sql
CREATE TABLE customers (
    customer_id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    city VARCHAR(100)
);

CREATE TABLE categories (
    category_id INTEGER PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE orders (
    order_id INTEGER PRIMARY KEY,
    customer_id INTEGER NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE products (
    product_id INTEGER PRIMARY KEY,
    sku VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    category_id INTEGER NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

CREATE TABLE order_items (
    order_item_id INTEGER PRIMARY KEY,
    order_id INTEGER NOT NULL,
    product_id INTEGER NOT NULL,
    quantity INTEGER NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);
```

### Sample rows

```sql
INSERT INTO customers VALUES
    (1, 'Asha', 'Pune'),
    (2, 'Ravi', 'Mumbai'),
    (3, 'Vivek', 'Pune'),
    (4, 'Neha', 'Delhi'),
    (5, 'Kiran', NULL);

INSERT INTO categories VALUES
    (1, 'Electronics'),
    (2, 'Books'),
    (3, 'Clothing');

INSERT INTO products VALUES
    (1, 'E-100', 'Laptop', 1, 55000.00),
    (2, 'E-200', 'Headphones', 1, 2500.00),
    (3, 'B-100', 'Java Book', 2, 650.00),
    (4, 'B-200', 'SQL Book', 2, 550.00),
    (5, 'C-100', 'T-Shirt', 3, 999.00),
    (6, 'E-300', 'Phone', 1, 25000.00);

INSERT INTO orders VALUES
    (101, 1, DATE '2026-11-01', 'DELIVERED'),
    (102, 2, '2026-11-03', 'SHIPPED'),
    (103, 3, '2026-11-10', 'PLACED'),
    (104, 3, '2026-11-12', 'DELIVERED');

INSERT INTO order_items VALUES
    (1, 101, 1, 1),
    (2, 101, 3, 2),
    (3, 102, 2, 1),
    (4, 103, 5, 3),
    (5, 104, 6, 1),
    (6, 104, 4, 1);
```

> The diagram formatting is simplified. The real relationships are:
>
> - a customer can have many orders;
> - an order can contain many order items;
> - a product can appear in many order items;
> - a product belongs to one category.

The complete setup, including the `retail_db` schema and image data, is in
[create_retail_db.sql](../PracticeProblems/create_retail_db.sql).

---

## 2. Basic `SELECT`

`SELECT` chooses the columns that a query returns.

```sql
SELECT name, city
FROM customers;
```

Use `*` to select every column, but it is better to list columns in application code:

```sql
SELECT customer_id, name, city
FROM customers;
```

Use a column alias to give a result column a clear name:

```sql
SELECT
    name AS customer_name,
    city AS customer_city
FROM customers;
```

Use `DISTINCT` to remove duplicate result rows:

```sql
SELECT DISTINCT city
FROM customers;
```

---

## 3. Filtering rows with `WHERE`

`WHERE` filters rows **before** sorting or aggregation.

```sql
SELECT *
FROM products
WHERE price >= 50;
```

### Common operators

| Operator     | Example                      | Meaning                  |
| ------------ | ---------------------------- | ------------------------ |
| `=`          | `city = 'Pune'`              | Equals                   |
| `<>` or `!=` | `status <> 'CANCELLED'`      | Not equal                |
| `>`          | `price > 100`                | Greater than             |
| `>=`         | `quantity >= 5`              | Greater than or equal    |
| `<`          | `price < 20`                 | Less than                |
| `<=`         | `price <= 20`                | Less than or equal       |
| `BETWEEN`    | `price BETWEEN 20 AND 50`    | Inclusive range          |
| `IN`         | `city IN ('Pune', 'Mumbai')` | Matches one listed value |
| `LIKE`       | `name LIKE 'A%'`             | Text pattern             |
| `IS NULL`    | `manager_id IS NULL`         | Is missing               |

Combine conditions with `AND`, `OR`, and parentheses:

```sql
SELECT name, price
FROM products
WHERE price >= 20
  AND (name LIKE 'L%' OR name LIKE 'M%');
```

Useful `LIKE` patterns include:

- `%` matches zero or more characters;
- `_` matches one character.

For example, `LIKE 'S%'` matches names beginning with `S`.

> Do not use `= NULL` or `<> NULL`. Use `IS NULL` or `IS NOT NULL`.

### `WHERE` with dates

```sql
SELECT order_id, order_date, status
FROM orders
WHERE order_date >= DATE '2026-01-01'
  AND order_date < DATE '2026-02-01';
```

Date literals vary by database. Many Java applications use a parameter instead of a text date.

---

## 4. Sorting with `ORDER BY`

`ORDER BY` sorts the returned rows.

```sql
SELECT name, price
FROM products
ORDER BY price ASC;
```

- `ASC` means ascending, which is the default;
- `DESC` means descending.

Sort by more than one column:

```sql
SELECT name, city
FROM customers
ORDER BY city ASC, name ASC;
```

You can sort by a selected expression or alias:

```sql
SELECT name, price * 1.20 AS price_with_tax
FROM products
ORDER BY price_with_tax DESC;
```

Database support for sorting by aliases may vary, so sorting by the original expression is also safe:

```sql
SELECT name, price * 1.20
FROM products
ORDER BY price * 1.20 DESC;
```

---

## 5. Limiting and paging rows

Limiting prevents a query from returning too many rows.

### SQL `LIMIT`

This works in PostgreSQL, H2, and many other databases:

```sql
SELECT product_id, name, price
FROM products
ORDER BY price DESC
LIMIT 10;
```

To return the next page, combine `LIMIT` and `OFFSET`:

```sql
SELECT product_id, name, price
FROM products
ORDER BY product_id
LIMIT 10 OFFSET 20;
```

`OFFSET 20` skips the first 20 rows, so this is page 3 when each page contains 10 rows.

The formula is:

```text
offset = pageNumber * pageSize
```

For a stable page, always order by a unique column such as `product_id`.

### SQL Server style

Some databases use `FETCH`:

```sql
SELECT product_id, name, price
FROM products
ORDER BY product_id
OFFSET 20 ROWS
FETCH NEXT 10 ROWS ONLY;
```

---

## 6. Aggregate functions

Aggregate functions summarise multiple rows into one result.

| Function        | Purpose                  |
| --------------- | ------------------------ |
| `COUNT(*)`      | Counts rows              |
| `COUNT(column)` | Counts non-`NULL` values |
| `SUM(column)`   | Adds values              |
| `AVG(column)`   | Calculates an average    |
| `MIN(column)`   | Finds the smallest value |
| `MAX(column)`   | Finds the largest value  |

Examples:

```sql
SELECT COUNT(*) AS total_customers
FROM customers;
```

```sql
SELECT
    COUNT(*) AS total_orders,
    MIN(order_date) AS first_order,
    MAX(order_date) AS latest_order
FROM orders;
```

Calculate the total value of an order:

```sql
SELECT SUM(p.price * oi.quantity) AS order_total
FROM order_items oi
JOIN products p ON p.product_id = oi.product_id
WHERE oi.order_id = 101;
```

`SUM` ignores `NULL` values. If no rows match, `SUM` and `AVG` can return `NULL`; `COUNT` returns `0`.

Use `DISTINCT` inside `COUNT` to count unique values:

```sql
SELECT COUNT(DISTINCT city) AS city_count
FROM customers;
```

---

## 7. `GROUP BY`

`GROUP BY` creates one result row for each group.

Count customers in each city:

```sql
SELECT
    city,
    COUNT(*) AS customer_count
FROM customers
GROUP BY city
ORDER BY city;
```

A basic rule is:

- columns in `SELECT` must be grouped;
- or be inside an aggregate function.

For example, this is valid:

```sql
SELECT city, COUNT(*) AS customer_count
FROM customers
GROUP BY city;
```

This is not valid in most databases because `name` is not grouped:

```sql
SELECT city, name, COUNT(*)
FROM customers
GROUP BY city;
```

### Multiple grouping columns

```sql
SELECT
    status,
    customer_id,
    COUNT(*) AS order_count
FROM orders
GROUP BY status, customer_id
ORDER BY status, customer_id;
```

This creates a row for every `status` and `customer_id` combination.

---

## 8. `HAVING`

Use `WHERE` to filter individual source rows.

Use `HAVING` to filter groups created by `GROUP BY`.

Find cities with at least two customers:

```sql
SELECT
    city,
    COUNT(*) AS customer_count
FROM customers
GROUP BY city
HAVING COUNT(*) >= 2
ORDER BY customer_count DESC;
```

The complete execution order is helpful:

```text
FROM
WHERE
GROUP BY
HAVING
SELECT
ORDER BY
LIMIT / OFFSET
```

`SELECT` aliases are usually not available to `WHERE`, but a database can sometimes allow aliases in `ORDER BY`.

---

## 9. Combining tables with joins

A join combines rows from two tables. The `ON` clause describes how a row from one table matches a row from another.

### Inner join

An inner join returns only matching rows.

```sql
SELECT
    o.order_id,
    c.name AS customer_name,
    o.order_date,
    o.status
FROM orders o
INNER JOIN customers c
    ON c.customer_id = o.customer_id;
```

Table aliases such as `o` and `c` shorten a query. `INNER JOIN` can be shortened to `JOIN`.

### Left join

A left join returns every row from the left table. If no match exists, right-table columns become `NULL`.

```sql
SELECT
    c.customer_id,
    c.name,
    o.order_id
FROM customers c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id;
```

A customer with no orders appears once with `order_id = NULL`.

Find customers with no orders:

```sql
SELECT c.customer_id, c.name
FROM customers c
LEFT JOIN orders o
    ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL;
```

### Right join

A right join returns every row from the right table. If no left-table match exists, left-table columns become `NULL`.

```sql
SELECT
    c.name,
    o.order_id,
    o.order_date
FROM customers c
RIGHT JOIN orders o
    ON o.customer_id = c.customer_id;
```

This is less common than a left join. It can usually be rewritten by swapping the tables:

```sql
SELECT c.name, o.order_id, o.order_date
FROM orders o
LEFT JOIN customers c
    ON c.customer_id = o.customer_id;
```

### Full outer join

A full outer join returns matching rows plus unmatched rows from both tables.

```sql
SELECT
    c.customer_id,
    c.name,
    o.order_id
FROM customers c
FULL OUTER JOIN orders o
    ON o.customer_id = c.customer_id;
```

Some databases do not support `FULL OUTER JOIN` directly. In those databases, it can be simulated with `UNION ALL` and a not-matching condition.

### Cross join

A cross join produces every combination of left and right rows.

```sql
SELECT c.name AS customer_name, p.name AS product_name
FROM customers c
CROSS JOIN products p;
```

If there are 10 customers and 20 products, this returns 200 rows.

Use cross joins deliberately. A missing join condition is easy to do accidentally and can produce a very large result.

### Self join

A self join joins a table to itself. Aliases are required.

```sql
SELECT
    employee.name AS employee_name,
    manager.name AS manager_name
FROM employees employee
LEFT JOIN employees manager
    ON manager.employee_id = employee.manager_id;
```

### Joining more than two tables

```sql
SELECT
    c.name AS customer_name,
    o.order_id,
    p.name AS product_name,
    oi.quantity
FROM customers c
JOIN orders o ON o.customer_id = c.customer_id
JOIN order_items oi ON oi.order_id = o.order_id
JOIN products p ON p.product_id = oi.product_id;
```

Joins do not change the underlying tables. They build a result containing the requested combination.

### Natural join

A natural join is sometimes used to join columns with the same name automatically:

```sql
SELECT *
FROM customers
NATURAL JOIN orders;
```

It is easy to misunderstand and it can produce unexpected matches if tables gain new columns with the same name. Listing the join columns with `ON` is clearer and is recommended for beginner code.

---

## 10. Avoiding duplicate and incorrect totals

A common mistake is joining a table that has many rows and then using `SUM`:

```sql
-- This is not always correct if an order has many items.
SELECT o.order_id, SUM(p.price * oi.quantity)
FROM orders o
JOIN order_items oi ON oi.order_id = o.order_id
JOIN products p ON p.product_id = oi.product_id
GROUP BY o.order_id;
```

In this example, the join is actually necessary for the report and does not duplicate an order more than once per item.

However, joining another one-to-many table can multiply counts or sums. For example, if an order also had shipment rows, joining both tables could repeat each item for every shipment. A safe approach is to verify row counts or calculate totals in a separate grouped subquery.

```sql
SELECT
    o.order_id,
    totals.order_total
FROM orders o
JOIN (
    SELECT
        oi.order_id,
        SUM(p.price * oi.quantity) AS order_total
    FROM order_items oi
    JOIN products p ON p.product_id = oi.product_id
    GROUP BY oi.order_id
) totals ON totals.order_id = o.order_id;
```

---

## 11. Building order reports

### Report 1: Order details

This joins customers, orders, order items, and products:

```sql
SELECT
    o.order_id,
    c.name AS customer_name,
    o.order_date,
    p.name AS product_name,
    oi.quantity,
    p.price,
    oi.quantity * p.price AS line_total
FROM orders o
JOIN customers c ON c.customer_id = o.customer_id
JOIN order_items oi ON oi.order_id = o.order_id
JOIN products p ON p.product_id = oi.product_id
ORDER BY o.order_id, p.name;
```

### Report 2: Order totals

```sql
SELECT
    o.order_id,
    c.name AS customer_name,
    SUM(oi.quantity * p.price) AS order_total
FROM orders o
JOIN customers c ON c.customer_id = o.customer_id
JOIN order_items oi ON oi.order_id = o.order_id
JOIN products p ON p.product_id = oi.product_id
GROUP BY o.order_id, c.name
ORDER BY o.order_id;
```

### Report 3: Customer purchase totals

```sql
SELECT
    c.customer_id,
    c.name,
    COUNT(DISTINCT o.order_id) AS order_count,
    COALESCE(SUM(oi.quantity * p.price), 0) AS customer_total
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.customer_id
LEFT JOIN order_items oi ON oi.order_id = o.order_id
LEFT JOIN products p ON p.product_id = oi.product_id
GROUP BY c.customer_id, c.name
ORDER BY customer_total DESC, c.name;
```

`COALESCE(value, fallback)` returns the fallback when `value` is `NULL`. This makes a customer with no purchases display `0`.

### Report 4: Daily sales

```sql
SELECT
    o.order_date,
    COUNT(DISTINCT o.order_id) AS order_count,
    SUM(oi.quantity * p.price) AS sales_total
FROM orders o
JOIN order_items oi ON oi.order_id = o.order_id
JOIN products p ON p.product_id = oi.product_id
WHERE o.status = 'PAID'
GROUP BY o.order_date
HAVING SUM(oi.quantity * p.price) >= 100
ORDER BY o.order_date;
```

The `WHERE` keeps only paid orders. The `HAVING` keeps only days whose sales meet the threshold.

### Report 5: Customers who have not ordered

```sql
SELECT c.customer_id, c.name
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL;
```

This is an important example of using a left join for a difference report.

---

## 12. Querying from Java with JDBC

JDBC uses these main objects:

1. `Connection` represents the database connection.
2. `PreparedStatement` stores and runs SQL with parameters.
3. `ResultSet` contains the returned rows.

### Prepared statement example

```java
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductRepository {
    public void findProducts(Connection connection,
                             String city,
                             int minimumPrice,
                             int pageNumber,
                             int pageSize) throws SQLException {

        String sql = """
            SELECT p.product_id, p.name, p.price
            FROM products p
            JOIN order_items oi ON oi.product_id = p.product_id
            JOIN orders o ON o.order_id = oi.order_id
            JOIN customers c ON c.customer_id = o.customer_id
            WHERE c.city = ?
              AND p.price >= ?
            ORDER BY p.product_id
            LIMIT ? OFFSET ?
            """;

        int offset = pageNumber * pageSize;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, city);
            statement.setInt(2, minimumPrice);
            statement.setInt(3, pageSize);
            statement.setInt(4, offset);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int productId = rows.getInt("product_id");
                    String name = rows.getString("name");
                    double price = rows.getDouble("price");

                    System.out.println(productId + ": " + name + " (" + price + ")");
                }
            }
        }
    }
}
```

### Parameter placeholders

Use `?` placeholders instead of concatenating user input into SQL:

```java
// Safe:
PreparedStatement statement =
    connection.prepareStatement("SELECT * FROM customers WHERE city = ?");
statement.setString(1, "London");

// Unsafe:
// "SELECT * FROM customers WHERE city = '" + cityInput + "'"
```

The unsafe form can allow SQL injection. A prepared statement treats the input as data rather than executable SQL.

### Reading an aggregate

```java
String sql = """
    SELECT COUNT(*) AS customer_count
    FROM customers
    WHERE city = ?
    """;

try (PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, "London");

    try (ResultSet rows = statement.executeQuery()) {
        if (rows.next()) {
            int customerCount = rows.getInt("customer_count");
            System.out.println(customerCount);
        }
    }
}
```

---

## 13. A Java order report example

```java
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OrderReport {
    public void printPaidOrderTotals(Connection connection) throws SQLException {
        String sql = """
            SELECT
                o.order_id,
                c.name AS customer_name,
                SUM(oi.quantity * p.price) AS order_total
            FROM orders o
            JOIN customers c ON c.customer_id = o.customer_id
            JOIN order_items oi ON oi.order_id = o.order_id
            JOIN products p ON p.product_id = oi.product_id
            WHERE o.status = ?
            GROUP BY o.order_id, c.name
            HAVING SUM(oi.quantity * p.price) >= ?
            ORDER BY order_total DESC
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "PAID");
            statement.setDouble(2, 100.00);

            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int orderId = rows.getInt("order_id");
                    String customerName = rows.getString("customer_name");
                    double orderTotal = rows.getDouble("order_total");

                    System.out.printf(
                        "Order %d: %s - %.2f%n",
                        orderId,
                        customerName,
                        orderTotal
                    );
                }
            }
        }
    }
}
```

Important details:

- call `executeQuery()` for `SELECT`;
- call `executeUpdate()` for `INSERT`, `UPDATE`, and `DELETE`;
- call `next()` once to move to the first row and again to move to later rows;
- close JDBC resources by using try-with-resources.

---

## 14. Practice exercises

### Exercise 1: Filter and sort

Write a query that returns the name and price of products priced from 10 to 100, inclusive. Sort by price descending and then name ascending.

### Exercise 2: Page results

Write a query for page 3 with 15 products per page. Sort by `product_id` and use `LIMIT`/`OFFSET`.

### Exercise 3: Aggregates

Write a query that shows the highest, lowest, and average product price.

### Exercise 4: Group by

Count the number of orders by status.

### Exercise 5: Having

Find states or cities that have at least three customers.

### Exercise 6: Inner join

List order IDs, customer names, and order dates.

### Exercise 7: Left join

List every customer and the ID of one order, if they have one.

### Exercise 8: Right join

Write a right join that still includes every order, even if its customer record is missing.

### Exercise 9: Full outer join

Combine customers and orders so unmatched rows from both tables appear.

### Exercise 10: Cross join

Display every possible customer and product pair.

### Exercise 11: Self join

Display each employee and the name of their manager.

### Exercise 12: Complete report

Create a report containing:

- order ID;
- customer name;
- order date;
- number of products ordered;
- order total;
- status.

Filter to paid orders and sort by order date descending.

### Exercise 13: Safe JDBC

Change a product search so the search text and minimum price are bound with `PreparedStatement` parameters.

---

## 15. Quick reference

```sql
SELECT column
FROM table
WHERE conditions
GROUP BY grouping_columns
HAVING group_conditions
ORDER BY sorting_columns
LIMIT pageSize OFFSET pageNumber * pageSize;
```

Join summary:

| Join              | Rows returned                                     |
| ----------------- | ------------------------------------------------- |
| `INNER JOIN`      | Rows that match in both tables                    |
| `LEFT JOIN`       | Every left row, with matching right rows          |
| `RIGHT JOIN`      | Every right row, with matching left rows          |
| `FULL OUTER JOIN` | Matching rows and unmatched rows from both tables |
| `CROSS JOIN`      | Every combination of left and right rows          |
| `SELF JOIN`       | A table joined to itself using aliases            |

Common mistakes to avoid:

- forgetting `WHERE` and changing every row;
- using `= NULL` instead of `IS NULL`;
- grouping a column that is not in `SELECT`;
- forgetting `HAVING` for aggregate conditions;
- not using `DISTINCT` when counting unique values;
- mixing aggregate and non-aggregate columns incorrectly;
- paging without a stable `ORDER BY`;
- concatenating user input into SQL;
- creating unintended cross joins by forgetting `ON`.
