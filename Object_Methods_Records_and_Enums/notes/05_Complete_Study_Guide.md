# Java OOP Concepts: Complete Study Guide

## Overview

This guide ties together four essential Java concepts: **Object Methods**, **Encapsulation**, **Records**, and **Enums**. These form the foundation of object-oriented programming in Java.

---

## Quick Reference

### 1. Object Methods (toString, equals, hashCode)

**What they do:**

- `toString()` - Returns a human-readable String representation
- `equals()` - Checks if two objects are logically equivalent
- `hashCode()` - Returns an integer hash value

**Key Rule:** If you override `equals()`, you MUST override `hashCode()`

**When to use:**

- Override `toString()` for all classes (always!)
- Override `equals()` when you need meaningful comparison
- Override `hashCode()` whenever you override `equals()`

**Quick Implementation:**

```java
@Override
public String toString() {
    return "ClassName{field1=" + field1 + ", field2=" + field2 + "}";
}

@Override
public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    ClassName other = (ClassName) obj;
    return this.field1.equals(other.field1) && this.field2 == other.field2;
}

@Override
public int hashCode() {
    return Objects.hash(field1, field2);
}
```

---

### 2. Encapsulation (Getters, Setters, Immutability)

**Core Principles:**

- Hide internal details with `private` fields
- Provide controlled access via public getters/setters
- Validate data in setters to maintain object integrity

**Encapsulation Pattern:**

```java
private String name;

public String getName() {
    return name;
}

public void setName(String name) {
    if (name != null && !name.isEmpty()) {
        this.name = name;
    }
}
```

**Immutable Class Pattern:**

- Make class `final`
- Make all fields `private final`
- No setters (only constructor)
- Defensive copies for mutable fields
- Override `equals()` and `hashCode()`

```java
public final class ImmutableClass {
    private final String field1;
    private final int field2;

    public ImmutableClass(String field1, int field2) {
        this.field1 = field1;
        this.field2 = field2;
    }

    public String getField1() { return field1; }
    public int getField2() { return field2; }
}
```

---

### 3. Records (Immutable Data Carriers)

**What it is:**
Modern replacement for simple immutable classes - generates boilerplate automatically.

**Basic Syntax:**

```java
public record Point(int x, int y) {}
```

Automatically generates:

- Constructor
- Getters (accessors): `x()`, `y()`
- `toString()`, `equals()`, `hashCode()`

**With Validation (Compact Constructor):**

```java
public record Person(String name, int age) {
    public Person {
        if (name == null || name.isEmpty())
            throw new IllegalArgumentException("Name required");
        if (age < 0 || age > 150)
            throw new IllegalArgumentException("Invalid age");
    }
}
```

**When to use Records:**

- ✓ Data Transfer Objects (DTOs)
- ✓ Value objects (immutable data)
- ✓ Configuration objects
- ✗ Complex business logic
- ✗ Mutable objects

---

### 4. Enums (Type-Safe Constants)

**Basic Enum:**

```java
public enum Color {
    RED, GREEN, BLUE
}
```

**Enum with Fields:**

```java
public enum Size {
    SMALL("S"), MEDIUM("M"), LARGE("L");

    private String abbreviation;

    Size(String abbr) {
        this.abbreviation = abbr;
    }

    public String getAbbreviation() { return abbreviation; }
}
```

**Enum with Methods:**

```java
public enum Status {
    ACTIVE, INACTIVE;

    public boolean isActive() {
        return this == ACTIVE;
    }
}
```

**Important Methods:**

- `values()` - returns array of all constants
- `valueOf(String)` - gets constant by name
- `switch` statements - perfect match

```java
Status[] all = Status.values();
Status s = Status.valueOf("ACTIVE");

switch(status) {
    case ACTIVE: ...
    case INACTIVE: ...
}
```

---

## Comparison Table

| Concept             | Use Case                                | Mutable     | Boilerplate | Type-Safe |
| ------------------- | --------------------------------------- | ----------- | ----------- | --------- |
| **Encapsulation**   | Flexible objects with controlled access | Usually yes | Medium      | Yes       |
| **Immutable Class** | Objects that shouldn't change           | No          | High        | Yes       |
| **Record**          | Simple immutable data holders           | No          | Minimal     | Yes       |
| **Enum**            | Fixed set of predefined values          | No          | Low         | Yes       |

---

## Common Patterns and Examples

### Pattern 1: Entity Class with Encapsulation

```java
public class Student {
    private String id;
    private String name;
    private double gpa;

    public Student(String id, String name, double gpa) {
        setId(id);
        setName(name);
        setGpa(gpa);
    }

    public String getId() { return id; }
    public void setId(String id) {
        if (id != null && !id.isEmpty()) this.id = id;
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name != null && !name.isEmpty()) this.name = name;
    }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) {
        if (gpa >= 0 && gpa <= 4.0) this.gpa = gpa;
    }

    @Override
    public String toString() {
        return "Student{" + "id='" + id + '\'' + ", name='" + name + '\'' +
               ", gpa=" + gpa + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Student)) return false;
        Student other = (Student) obj;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
```

---

### Pattern 2: Value Object (Immutable)

```java
public final class Money {
    private final double amount;
    private final String currency;

    public Money(double amount, String currency) {
        if (amount < 0) throw new IllegalArgumentException("Amount must be non-negative");
        this.amount = amount;
        this.currency = currency;
    }

    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Cannot add different currencies");
        }
        return new Money(this.amount + other.amount, this.currency);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Money)) return false;
        Money other = (Money) obj;
        return this.amount == other.amount && this.currency.equals(other.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }
}
```

---

### Pattern 3: DTO with Record

```java
// Simple data transfer object
public record UserDTO(long id, String username, String email) {}

// API response wrapper
public record ApiResponse<T>(int status, String message, T data) {}

// Request with validation
public record CreateUserRequest(String username, String email, String password) {
    public CreateUserRequest {
        if (username == null || username.length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}
```

---

### Pattern 4: Type-Safe Constants with Enum

```java
public enum UserRole {
    ADMIN(1, "Administrator", true),
    USER(2, "Regular User", false),
    GUEST(3, "Guest User", false);

    private int code;
    private String description;
    private boolean canDelete;

    UserRole(int code, String description, boolean canDelete) {
        this.code = code;
        this.description = description;
        this.canDelete = canDelete;
    }

    public int getCode() { return code; }
    public String getDescription() { return description; }
    public boolean canDelete() { return canDelete; }

    public static UserRole fromCode(int code) {
        for (UserRole role : UserRole.values()) {
            if (role.code == code) return role;
        }
        return GUEST;
    }
}

// Usage
UserRole role = UserRole.ADMIN;
System.out.println(role.getDescription());  // Administrator
System.out.println(role.canDelete());       // true

switch(role) {
    case ADMIN -> System.out.println("Full access");
    case USER -> System.out.println("Limited access");
    case GUEST -> System.out.println("View only");
}
```

---

## Decision Flowchart

```text
Is this a fixed set of predefined values?
├─ YES → Use ENUM
└─ NO → Continue

Should the object be immutable (never change)?
├─ YES → Use RECORD (if simple data)
│        or IMMUTABLE CLASS (if complex behavior)
└─ NO → Continue

Is this a simple data holder (DTO, value object)?
├─ YES → Use RECORD
└─ NO → Continue

Does it need complex business logic?
├─ YES → Use REGULAR CLASS with Encapsulation
└─ NO → Reconsider, might not need a class
```

---

## Practice Exercises

### Exercise 1: Object Methods

Create a `Book` class with:

- Fields: isbn, title, author
- Override toString(), equals(), hashCode()
- Ensure equals compares by ISBN only
- Create two books with same ISBN, verify they're equal

### Exercise 2: Encapsulation

Create a `Temperature` class with:

- Private field for Celsius
- Setter validates -273.15 ≤ temp ≤ 1000
- Getter returns Celsius
- Add method to convert to Fahrenheit

### Exercise 3: Immutable Class

Create an immutable `PhoneNumber` class with:

- Final fields: countryCode, areaCode, number
- Constructor validation
- Proper equals() and hashCode()
- toString() in format: +1-555-1234

### Exercise 4: Record

Create a record `Order` with:

- id, customerId, totalPrice, status
- Compact constructor validates price > 0
- Add method: `hasShipped()` - returns true if status is "SHIPPED"

### Exercise 5: Enum

Create an enum `PaymentMethod` with:

- Constants: CREDIT_CARD, DEBIT_CARD, PAYPAL, BANK_TRANSFER
- Field: processingTime (in days)
- Method: `isFastPayment()` - true if time ≤ 1 day
- Use in switch statement

---

## Common Mistakes to Avoid

### ❌ Mistake 1: Forgetting hashCode() when overriding equals()

```java
// BAD: HashMap/HashSet won't work correctly!
@Override
public boolean equals(Object obj) { ... }
// Missing: @Override public int hashCode() { ... }
```

### ❌ Mistake 2: Mutable fields in immutable class

```java
// BAD: External code can modify the list!
public final class ImmutableWithList {
    private final List<String> items;

    public List<String> getItems() {
        return items;  // Returns reference to internal list!
    }
}
```

### ❌ Mistake 3: Breaking equals contract

```java
// BAD: equals() not reflexive or transitive
@Override
public boolean equals(Object obj) {
    if (obj == null) return true;  // Violates contract!
    // ...
}
```

### ❌ Mistake 4: Creating mutable records

```java
// BAD: Records are immutable, can't have setters
public record Point(int x, int y) {
    public void setX(int x) { this.x = x; }  // Won't compile!
}
```

### ❌ Mistake 5: Extending enums

```java
// BAD: Can't extend enums
public class SpecialColor extends Color { }  // Won't compile!
```

---

## Real-World Application Example

```java
// Use enums for order status
public enum OrderStatus {
    PENDING(1, false),
    CONFIRMED(2, false),
    SHIPPED(3, false),
    DELIVERED(4, false),
    CANCELLED(5, false);

    private int code;
    private boolean isFinal;

    OrderStatus(int code, boolean isFinal) {
        this.code = code;
        this.isFinal = isFinal;
    }

    public boolean canTransitionTo(OrderStatus next) {
        // Define valid state transitions
        return !this.isFinal;
    }
}

// Use records for data transfer
public record OrderDTO(
    String orderId,
    String customerId,
    double totalAmount,
    OrderStatus status
) {
    public OrderDTO {
        if (orderId == null || orderId.isEmpty())
            throw new IllegalArgumentException("Order ID required");
        if (totalAmount < 0)
            throw new IllegalArgumentException("Amount cannot be negative");
    }
}

// Use encapsulation for business logic
public class Order {
    private String orderId;
    private String customerId;
    private double totalAmount;
    private OrderStatus status;
    private List<OrderItem> items;

    public Order(String orderId, String customerId) {
        setOrderId(orderId);
        setCustomerId(customerId);
        this.status = OrderStatus.PENDING;
        this.items = new ArrayList<>();
    }

    public void updateStatus(OrderStatus newStatus) {
        if (this.status.canTransitionTo(newStatus)) {
            this.status = newStatus;
        } else {
            throw new IllegalStateException(
                "Cannot transition from " + status + " to " + newStatus
            );
        }
    }

    public OrderDTO toDTO() {
        return new OrderDTO(orderId, customerId, totalAmount, status);
    }

    // ... getters, setters, equals, hashCode, toString ...
}
```

---

## Summary

| Concept               | Purpose                   | Key Feature                    | Complexity |
| --------------------- | ------------------------- | ------------------------------ | ---------- |
| **Object Methods**    | Customize object behavior | toString, equals, hashCode     | Low        |
| **Encapsulation**     | Control data access       | Private fields, public methods | Medium     |
| **Immutable Classes** | Thread-safe value objects | final class, final fields      | Medium     |
| **Records**           | Simple data containers    | Auto-generated methods         | Low        |
| **Enums**             | Type-safe constants       | Fixed set of values            | Low-Medium |

Master these five concepts and you'll have a solid foundation for object-oriented programming in Java!
