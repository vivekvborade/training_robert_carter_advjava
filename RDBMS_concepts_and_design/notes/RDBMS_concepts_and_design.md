# RDBMS Concepts and Design

This guide introduces relational database design, keys, relationship diagrams,
normalization, and basic PostgreSQL 16 work with `psql`. The examples use a
small online shop and Java's JDBC API.

## 1. How a relational database organizes data

A relational database management system (RDBMS) stores data in **tables**.
Tables are made of **rows** and **columns**:

- A **table** represents one kind of thing, such as a customer or product.
- A **row** is one record, such as one particular customer.
- A **column** describes one fact about each record, such as a customer's
  email address.
- A **data type** limits the kind of value a column can contain. For example,
  an ID might be an integer and a price might be a decimal number.

For example, a `customers` table might look like this:

| customer_id | name       | email             |
| ----------- | ---------- | ----------------- |
| 1           | Lee Chen   | <lee@example.com> |
| 2           | Sam Rivera | <sam@example.com> |

Tables are related using keys. Rather than copying a customer's name into
every order, an `orders` row stores the customer's ID. A query can join the
tables to show the related information together.

Relational databases provide rules called **constraints** to protect data:

- `NOT NULL` requires a value.
- `UNIQUE` prevents duplicate values in a column or set of columns.
- `CHECK` requires values to meet a condition.
- A primary key identifies rows.
- A foreign key requires a reference to an existing row (unless the column is
  nullable and the value is `NULL`).

These rules help prevent invalid or inconsistent data, even when multiple
applications use the same database.

## 2. Choosing keys

Consider a table of students and courses. Each student can take many courses,
and each course can have many students.

### Primary key

A **primary key** is the chosen identifier for each row. It must be unique and
not null. A table has one primary key, which can contain one or more columns.

For example, `student_id` is a good primary key for a `students` table. It
identifies the student without relying on a name that might change or be
shared by two people.

### Candidate key

A **candidate key** is any minimal set of columns that can uniquely identify a
row. A table can have several candidate keys; one is selected as the primary
key, and the others should generally be protected with `UNIQUE`.

If both `student_id` and `school_email` are unique, each is a candidate key.
If `student_id` is chosen as the primary key, `school_email` remains an
alternate candidate key and can have a `UNIQUE` constraint.

### Foreign key

A **foreign key** is a column (or group of columns) whose values refer to a
key in another table. It connects related records and prevents references to
records that do not exist.

For example, `orders.customer_id` can reference `customers.customer_id`.
That means an order cannot refer to a nonexistent customer.

### Composite key

A **composite key** uses more than one column. It is useful when the
combination identifies a row, but neither column does so alone.

In an `order_items` table, `(order_id, product_id)` can be a composite
primary key: the same product can appear in many orders, and an order can
contain many products, but a product should appear only once per order in
this design. The row can also store relationship facts such as quantity and
the price charged for that order.

```sql
CREATE TABLE order_items (
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0),
    PRIMARY KEY (order_id, product_id)
);
```

If the same product must be listed on multiple separate lines in one order,
add an `order_item_id` primary key instead, or include a line number in the
composite key.

## 3. Entity-relationship (ER) models

An **entity** is a kind of thing the database stores, such as `Customer` or
`Order`. An **attribute** is a fact about an entity, such as a customer's
email. A **relationship** describes how entities are connected.

The numbers at the ends of a relationship describe its **cardinality**:

- `1:1`: one row on either side relates to at most one row on the other side.
- `1:N`: one row on the first side can relate to many on the second side.
- `M:N`: many rows on either side can relate to many on the other side.

Here is a shop ER model. The labels show the maximum cardinality; whether a
relationship is optional or required depends on the rules for the application.

```text
CUSTOMER 1 -------- 1 CUSTOMER_PROFILE
   |
   | 1
   |
   +---------------- N ORDER
                         |
                         | 1
                         |
                         +---------------- N ORDER_ITEM N --------------- 1 PRODUCT

ORDER M ---------------- N PRODUCT
       (represented by ORDER_ITEM)
```

The last line shows the conceptual many-to-many relationship between orders
and products. A relational database represents it using the `ORDER_ITEM`
linking entity, so that each order-product pair has its own row.

### Implementing each relationship

- **One-to-one:** `customer_profiles.customer_id` can be both a primary key
  and a foreign key to `customers.customer_id`. This permits at most one
  profile per customer. If every customer must have a profile, that
  requirement also needs to be enforced by application logic or a suitable
  database design.
- **One-to-many:** Put the foreign key on the many side. For example,
  `orders.customer_id` refers to `customers.customer_id`.
- **Many-to-many:** Create a linking table with foreign keys to both sides.
  `order_items` links orders to products. Its composite primary key prevents
  duplicate order-product pairs.

When drawing an ER model, write down the business rule first. For example,
"each order belongs to exactly one customer" and "a customer may have no
orders yet" clarify which side is required and which is optional.

## 4. Normalization: from an unstructured table to 3NF

**Normalization** is the process of arranging tables to reduce repeated facts
and avoid data problems. A good design makes it possible to insert, change,
or delete a fact without accidentally changing or losing unrelated facts.

We will normalize course enrollment data. Assume:

- A student has one name.
- A course has one title and one instructor.
- An instructor has one name.
- Each student takes a course at most once.
- A student's grade belongs to that student-course enrollment.

The enrollment's key is `(student_id, course_id)`.

### Starting point: repeating values

An unnormalized design might put a list of courses in one student row:

| student_id | student_name | courses      |
| ---------- | ------------ | ------------ |
| 10         | Alex Kim     | CS101, MA201 |

This makes it difficult to search, validate, or update individual courses.
The `courses` cell contains a repeating group rather than one value.

### First normal form (1NF): one value per cell

Make each row represent one student taking one course:

| student_id | student_name | course_id | course_title | instructor_id | instructor_name | grade |
| ---------- | ------------ | --------- | ------------ | ------------- | --------------- | ----- |
| 10         | Alex Kim     | CS101     | Databases    | 7             | Pat Shah        | A     |
| 10         | Alex Kim     | MA201     | Algebra      | 8             | Jo Park         | B     |

Each cell now contains one value, and each row can be identified by
`(student_id, course_id)`. This is 1NF.

### Second normal form (2NF): remove partial dependencies

For a table with a composite key, 2NF requires each non-key column to depend
on the _whole_ key, not just part of it.

In the 1NF table:

- `student_name` depends only on `student_id`.
- `course_title` and `instructor_id` depend only on `course_id`.
- `grade` depends on the full pair `(student_id, course_id)`.

Move student and course facts into their own tables. Keep the enrollment fact
in a linking table:

```text
STUDENTS(student_id, student_name)
COURSES(course_id, course_title, instructor_id, instructor_name)
ENROLLMENTS(student_id, course_id, grade)
```

The key of `STUDENTS` is `student_id`; the key of `COURSES` is `course_id`;
the composite key of `ENROLLMENTS` is `(student_id, course_id)`. The IDs in
`ENROLLMENTS` are also foreign keys. Now each non-key value depends on the
whole key of its table. This is 2NF.

### Third normal form (3NF): remove transitive dependencies

3NF requires non-key columns to depend on the key, the whole key, and
nothing but the key. More precisely, for every functional dependency
`X -> A`, either `X` is a superkey or `A` is a prime attribute (part of at
least one candidate key).

In `COURSES(course_id, course_title, instructor_id, instructor_name)`:

```text
course_id -> instructor_id
instructor_id -> instructor_name
```

Therefore `instructor_name` depends on `course_id` through `instructor_id`.
That is a transitive dependency: changing an instructor's name would require
changing multiple course rows. Store instructor facts separately:

```text
STUDENTS(student_id, student_name)
INSTRUCTORS(instructor_id, instructor_name)
COURSES(course_id, course_title, instructor_id)
ENROLLMENTS(student_id, course_id, grade)
```

Now `instructor_id` in `COURSES` is a foreign key to `INSTRUCTORS`, and
`student_id` and `course_id` in `ENROLLMENTS` refer to their respective
tables. Each table describes one kind of fact. Under the assumptions above,
these tables are in 3NF.

### Check the result with SQL

```sql
CREATE TABLE students (
    student_id INTEGER PRIMARY KEY,
    student_name TEXT NOT NULL
);

CREATE TABLE instructors (
    instructor_id INTEGER PRIMARY KEY,
    instructor_name TEXT NOT NULL
);

CREATE TABLE courses (
    course_id TEXT PRIMARY KEY,
    course_title TEXT NOT NULL,
    instructor_id INTEGER NOT NULL REFERENCES instructors(instructor_id)
);

CREATE TABLE enrollments (
    student_id INTEGER NOT NULL REFERENCES students(student_id),
    course_id TEXT NOT NULL REFERENCES courses(course_id),
    grade TEXT,
    PRIMARY KEY (student_id, course_id)
);
```

## 5. Boyce-Codd normal form (BCNF)

**BCNF** is a stricter form of 3NF. A relation is in BCNF when, for every
non-trivial functional dependency `X -> Y`, `X` is a superkey. In plain
language, every determinant must be able to identify a whole row.

Most simple designs that are in 3NF are also in BCNF. Here is a case where
3NF does not guarantee BCNF.

Suppose `StudentInstructor(student, course, instructor)` follows these rules:

1. A student takes a particular course from one instructor.
2. Each instructor teaches exactly one course.
3. Many students may study with the same instructor.

The functional dependencies are:

```text
(student, course) -> instructor
instructor -> course
```

The candidate keys are `(student, course)` and `(student, instructor)`.
`instructor -> course` violates BCNF because `instructor` alone is not a
superkey. However, the right-hand attribute `course` is part of a candidate
key, so the relation meets the 3NF exception for prime attributes.

Decompose it into:

```text
INSTRUCTOR_COURSE(instructor, course)
STUDENT_INSTRUCTOR(student, instructor)
```

Use `(instructor)` as the key of `INSTRUCTOR_COURSE`, and
`(student, instructor)` as the key of `STUDENT_INSTRUCTOR`. Both relations
are in BCNF under the stated rules. Their shared `instructor` column lets
them be joined back together without losing the original facts.

Always write down the business rules and functional dependencies before
claiming a table is in a normal form. Different rules can produce different
candidate keys and normalization results.

## 6. Create and explore a PostgreSQL 16 database with `psql`

`psql` is PostgreSQL's interactive command-line client. The commands below
assume PostgreSQL 16 is installed and running locally, and that your account
can create databases. `psql` may ask for your password; do not put passwords
in scripts or share them.

### Connect and create a database

From a terminal, connect as a PostgreSQL account that can create a database:

```text
psql -U postgres -h localhost -p 5432
```

At the `psql` prompt, create a database and connect to it:

```text
CREATE DATABASE shop_db;
\c shop_db
```

PostgreSQL SQL statements end with a semicolon. Most `psql` commands that
start with a backslash, such as `\c`, are client commands and do not need a
semicolon.

### Create related tables

Run this SQL after connecting to `shop_db`:

```sql
CREATE TABLE customers (
    customer_id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE
);

CREATE TABLE customer_profiles (
    customer_id BIGINT PRIMARY KEY REFERENCES customers(customer_id)
        ON DELETE CASCADE,
    delivery_notes TEXT
);

CREATE TABLE products (
    product_id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    product_name TEXT NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
);

CREATE TABLE orders (
    order_id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(customer_id),
    placed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE order_items (
    order_id BIGINT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(product_id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0),
    PRIMARY KEY (order_id, product_id)
);
```

`customer_profiles.customer_id` is both a primary key and a foreign key,
which implements the one-to-one limit. `orders.customer_id` implements the
one-to-many customer-to-orders relationship. `order_items` implements the
many-to-many orders-to-products relationship and stores the quantity and
price for each order-product pair.

### Add and query sample data

```sql
INSERT INTO customers (name, email)
VALUES ('Lee Chen', 'lee@example.com');

INSERT INTO customer_profiles (customer_id, delivery_notes)
VALUES (1, 'Leave at the front desk');

INSERT INTO products (product_name, price)
VALUES ('Notebook', 4.50), ('Pen', 1.25);

INSERT INTO orders (customer_id)
VALUES (1);

INSERT INTO order_items (order_id, product_id, quantity, unit_price)
VALUES (1, 1, 2, 4.50), (1, 2, 3, 1.25);

SELECT
    c.name,
    o.order_id,
    p.product_name,
    oi.quantity,
    oi.unit_price
FROM customers AS c
JOIN orders AS o ON o.customer_id = c.customer_id
JOIN order_items AS oi ON oi.order_id = o.order_id
JOIN products AS p ON p.product_id = oi.product_id
ORDER BY o.order_id, p.product_name;
```

Identity values are generated by PostgreSQL. The sample uses IDs `1` for
clarity in a fresh database; in a database that already contains rows, check
the generated IDs before inserting related rows.

### Explore with `psql`

At the `psql` prompt, try these commands:

| Command           | What it shows                                 |
| ----------------- | --------------------------------------------- |
| `\conninfo`       | Current connection details                    |
| `\l`              | Available databases                           |
| `\dt`             | Tables in the current schema                  |
| `\d customers`    | Columns, constraints, and indexes for a table |
| `\d+ order_items` | More detail about a table                     |
| `\q`              | Exit `psql`                                   |

You can also use regular SQL to inspect the data:

```sql
SELECT * FROM customers;
SELECT * FROM orders;
SELECT * FROM order_items;
```

### A few safe editing habits

- Use `SELECT` to inspect rows before changing or deleting them.
- Use a `WHERE` condition with `UPDATE` and `DELETE` so you affect only the
  intended rows.
- Use transactions when several changes must succeed or fail together:

```sql
BEGIN;
UPDATE products SET price = 4.75 WHERE product_id = 1;
SELECT product_id, product_name, price FROM products WHERE product_id = 1;
COMMIT;
```

Use `ROLLBACK;` instead of `COMMIT;` if you decide not to keep the changes
before committing.

## 7. Connecting a Java program with JDBC

Java applications commonly communicate with relational databases through
**JDBC** (Java Database Connectivity). Add the PostgreSQL JDBC driver to
the Java project's dependencies before using this example. The exact
dependency setup depends on whether the project uses Maven, Gradle, or
another build tool.

Use a `Connection` to connect, `PreparedStatement` to run parameterized SQL,
and try-with-resources to close database resources reliably:

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerLookup {
    public static void main(String[] args) throws SQLException {
        String url = "jdbc:postgresql://localhost:5432/shop_db";
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        String sql = "SELECT customer_id, name, email "
                + "FROM customers WHERE email = ?";

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "lee@example.com");

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    System.out.println(
                            results.getLong("customer_id") + ": "
                                    + results.getString("name") + " ("
                                    + results.getString("email") + ")");
                }
            }
        }
    }
}
```

Configure `DB_USER` and `DB_PASSWORD` in the environment where the program
runs. Do not hard-code real credentials in source code. The `?` placeholder
keeps the email value separate from the SQL text, which is safer and handles
quoting correctly.

The Java object model and database model are related but not identical. A
Java `Customer` object may contain a list of orders, while the database
stores those orders in a separate table connected by a foreign key. JDBC
queries and maps rows to Java values; an object-relational mapper (ORM) can
automate some of this work, but the relational keys and constraints still
matter.

## Quick review

- Tables store one kind of entity or relationship; rows are records and
  columns are facts.
- Primary keys identify rows; candidate keys are all minimal identifiers;
  foreign keys connect tables; composite keys use multiple columns.
- A many-to-many relationship is represented by a linking table.
- 1NF removes repeating groups, 2NF removes partial dependencies on a
  composite key, and 3NF removes transitive dependencies.
- BCNF requires every determinant to be a superkey.
- PostgreSQL constraints enforce important data rules; `psql` lets you create,
  query, and inspect a database.
- Java connects to PostgreSQL through JDBC or a library built on top of it.
