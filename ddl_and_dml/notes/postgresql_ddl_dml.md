# PostgreSQL DDL and DML

DDL (Data Definition Language) defines and changes database structures. DML
(Data Manipulation Language) reads and changes the rows stored in those
structures. This guide focuses on choosing types, defining constraints and
foreign keys, and changing data safely.

## 1. Choosing PostgreSQL data types

Choose a type that matches the meaning and range of the value. Good types help
the database reject invalid data and make queries easier to understand.

| Data | Useful type | Notes |
| --- | --- | --- |
| Whole-number identifier or count | `integer`, `bigint` | Use `bigint` when the possible range may exceed `integer`. |
| Automatically generated integer key | `integer GENERATED ... AS IDENTITY` or `bigint GENERATED ... AS IDENTITY` | Prefer identity columns to older `SERIAL` syntax for new tables. |
| Exact decimal amount | `numeric(precision, scale)` | For example, `numeric(10, 2)` stores up to 10 digits, with 2 after the decimal point. |
| Approximate scientific measurement | `real`, `double precision` | Floating-point values are approximate; do not use them for exact money calculations. |
| Short or long text | `text` | PostgreSQL handles `text` efficiently. Use `varchar(n)` when the maximum length is a meaningful rule. |
| Calendar date | `date` | Use when a time of day is not relevant. |
| Instant in time | `timestamp with time zone` (`timestamptz`) | Use for events that happen at a particular moment. PostgreSQL stores the instant in UTC and displays it in the session time zone. |
| True/false state | `boolean` | Use `NOT NULL` too when the state must always be known. |
| Structured document | `jsonb` | Useful for flexible, queryable JSON data; prefer regular columns for stable, important fields. |
| Globally unique identifier | `uuid` | Useful when IDs need to be generated or exchanged across systems. |

For monetary values, `numeric` avoids floating-point rounding surprises. Choose
precision and scale based on the domain, and add a `CHECK` constraint when
values have a valid range.

## 2. Create tables and constraints

Constraints make rules part of the schema, so every insert or update must
follow them.

```sql
CREATE TABLE customers (
    customer_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email text NOT NULL UNIQUE,
    display_name text NOT NULL,
    is_active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE orders (
    order_id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer_id bigint NOT NULL,
    status text NOT NULL DEFAULT 'pending',
    total numeric(10, 2) NOT NULL CHECK (total >= 0),
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT orders_status_check
        CHECK (status IN ('pending', 'paid', 'cancelled'))
);
```

Common constraints:

- `PRIMARY KEY` uniquely identifies each row and does not allow `NULL`.
- `NOT NULL` requires a value.
- `UNIQUE` prevents duplicate values (or duplicate combinations of columns).
- `CHECK` requires a condition to be true.
- `DEFAULT` supplies a value when an insert leaves the column out.
- `FOREIGN KEY` requires a referenced row to exist.

`UNIQUE` and `CHECK` do not automatically mean a column must have a value:
use `NOT NULL` as well if `NULL` is not allowed. A primary key already implies
both uniqueness and non-nullness.

### Foreign-key actions

An action controls what happens to referencing rows when a referenced row is
updated or deleted:

- `NO ACTION` (the default) rejects the change if it would leave an invalid
  reference. The check can be deferred when the constraint is deferrable.
- `RESTRICT` rejects the change if referencing rows exist; it is not deferred.
- `CASCADE` propagates the update or delete to referencing rows.
- `SET NULL` changes the referencing column to `NULL`. That column must allow
  `NULL`.
- `SET DEFAULT` changes the referencing column to its default, which must
  still satisfy the foreign key.

Choose actions to reflect the data's ownership. `CASCADE` is often appropriate
for dependent detail rows, but can delete many rows; use it only when that
behavior is intended. In the example, orders prevent a customer from being
deleted while order history refers to them.

## 3. Change a table with `ALTER TABLE`

Use `ALTER TABLE` to make focused schema changes. The example below adds a
nullable phone number and then adds a named constraint:

```sql
ALTER TABLE customers
    ADD COLUMN phone_number text;

ALTER TABLE customers
    ADD CONSTRAINT customers_phone_number_check
    CHECK (phone_number IS NULL OR length(phone_number) >= 7);
```

Add the foreign key to the `orders` table created above:

```sql
ALTER TABLE orders
    ADD CONSTRAINT orders_customer_fk
    FOREIGN KEY (customer_id)
    REFERENCES customers (customer_id)
    ON DELETE RESTRICT
    ON UPDATE CASCADE;
```

Before adding a constraint to a populated table, check that existing rows
already satisfy it. PostgreSQL will reject the change if they do not. Use
`DROP TABLE` or `DROP COLUMN` only when removing that data or structure is
intentional.

## 4. Insert rows with `RETURNING`

`RETURNING` reports the affected row values, including generated IDs, without
needing a second query:

```sql
INSERT INTO customers (email, display_name)
VALUES ('sam@example.com', 'Sam Rivera')
RETURNING customer_id, email, created_at;
```

List columns explicitly. This makes the insert clearer and avoids depending
on the table's column order. If a constraint is violated (for example, a
duplicate email), PostgreSQL reports an error instead of silently accepting
invalid data.

## 5. Update and delete rows safely

An `UPDATE` or `DELETE` without a `WHERE` condition affects every row. Use a
specific condition, and use `RETURNING` to inspect exactly what changed:

```sql
UPDATE customers
SET display_name = 'Sam R.'
WHERE customer_id = 1
RETURNING customer_id, email, display_name;
```

```sql
DELETE FROM orders
WHERE order_id = 25
RETURNING order_id, customer_id, total;
```

If the returned rows do not match what you expected, stop and investigate.
For a change that needs review before it is permanent, run it in a transaction:

```sql
BEGIN;

UPDATE customers
SET is_active = false
WHERE customer_id = 1
RETURNING customer_id, email, is_active;

-- After checking the returned row, finish with exactly one:
-- COMMIT;
-- ROLLBACK;
```

Applications should pass values as query parameters rather than building SQL
by concatenating user-provided text. Parameters keep data separate from SQL
syntax and help prevent SQL injection.

## 6. Upsert with `ON CONFLICT`

An upsert inserts a row, or handles a uniqueness conflict by updating or
ignoring it. The conflict target must match a unique constraint or unique
index.

Update the existing customer when its email already exists:

```sql
INSERT INTO customers (email, display_name)
VALUES ('sam@example.com', 'Sam Rivera')
ON CONFLICT (email)
DO UPDATE SET display_name = EXCLUDED.display_name
RETURNING customer_id, email, display_name;
```

`EXCLUDED` refers to the row that the insert attempted to add. Here,
`ON CONFLICT (email)` is supported by the `UNIQUE` constraint on `customers.email`.

If duplicates should be ignored instead:

```sql
INSERT INTO customers (email, display_name)
VALUES ('sam@example.com', 'Sam Rivera')
ON CONFLICT (email) DO NOTHING
RETURNING customer_id, email;
```

With `DO NOTHING`, a conflicting row is not returned because this statement
did not insert or update it. Handle the possibility of no returned row in the
application.

Use `ON CONFLICT` only when the conflict behavior is the intended business
rule. It handles uniqueness conflicts; it does not suppress unrelated errors
such as a failed `CHECK` or foreign-key constraint.

## Quick checklist

- Choose types that represent the data accurately; use `numeric` for exact
  decimal amounts and `timestamptz` for instants.
- Put important data rules in constraints, and give foreign-key constraints
  deliberate update and delete actions.
- Specify insert columns and use `RETURNING` to see affected rows and generated
  values.
- Give updates and deletes a specific `WHERE` condition; review `RETURNING`
  results, and use a transaction when you need the option to roll back.
- Upsert against a unique key with an explicit `ON CONFLICT` action, and
  account for `DO NOTHING` returning no row.
