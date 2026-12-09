# Records: A Modern Way to Create Immutable Classes

## Introduction to Records

**Records** (introduced in Java 14 as preview, finalized in Java 16) are a special type of class designed to hold immutable data with minimal boilerplate. They're perfect for creating simple data-carrying objects.

Think of a record as a quick way to create an immutable class without all the ceremony of writing constructors, getters, `equals()`, `hashCode()`, and `toString()`.

---

## Records vs. Regular Classes

### Without Records (Lots of Code!)

```java
public final class Point {
    private final int x;
    private final int y;

    // Constructor
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Getters
    public int getX() { return x; }
    public int getY() { return y; }

    // equals()
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || !(obj instanceof Point)) return false;
        Point other = (Point) obj;
        return this.x == other.x && this.y == other.y;
    }

    // hashCode()
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    // toString()
    @Override
    public String toString() {
        return "Point{x=" + x + ", y=" + y + '}';
    }
}
```

### With Records (One Line!)

```java
public record Point(int x, int y) {}
```

That's it! The record automatically provides:

- ✓ Constructor
- ✓ Getters (called `x()` and `y()`, not `getX()` and `getY()`)
- ✓ `equals()`
- ✓ `hashCode()`
- ✓ `toString()`
- ✓ All fields are `private final`

**Output:**

```java
Point p = new Point(10, 20);
System.out.println(p);           // Point[x=10, y=20]
System.out.println(p.x());       // 10 (note: x(), not getX()!)
System.out.println(p.y());       // 20

Point p2 = new Point(10, 20);
System.out.println(p.equals(p2)); // true
System.out.println(p.hashCode()); // 961
```

---

## Record Syntax and Components

### Basic Record Declaration

```java
public record ClassName(Type1 field1, Type2 field2, Type3 field3) {}
```

The fields in parentheses are called **components**. They automatically become:

- Private, final instance fields
- Formal parameters of a constructor
- Public accessor methods (without `get` prefix)

### Common Record Examples

```java
// Student record
public record Student(String id, String name, double gpa) {}

// Book record
public record Book(String isbn, String title, String author, int pages) {}

// Weather data
public record Temperature(double celsius, String location, long timestamp) {}

// Payment information
public record Payment(String transactionId, double amount, String status) {}
```

**Usage:**

```java
Student s = new Student("S001", "Alice", 3.8);
System.out.println(s.id());      // S001
System.out.println(s.name());    // Alice
System.out.println(s.gpa());     // 3.8

Book book = new Book("978-0-134-68599-1", "Clean Code", "Robert Martin", 464);
System.out.println(book.title());  // Clean Code
```

---

## Compact Constructors

A **compact constructor** allows you to add validation logic to a record's constructor without repeating the field declarations.

### Regular Constructor (Verbose)

```java
public record Person(String name, int age) {
    // Full constructor - must list all parameters and fields
    public Person(String name, int age) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Invalid age");
        }
        this.name = name;
        this.age = age;
    }
}
```

### Compact Constructor (Clean)

```java
public record Person(String name, int age) {
    // Compact constructor - no parameters or field assignments
    // The field assignments happen automatically!
    public Person {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Invalid age");
        }
    }
}
```

**Usage - same either way:**

```java
Person p = new Person("Bob", 25);        // OK
System.out.println(p);                   // Person[name=Bob, age=25]

Person invalid = new Person("", 25);    // IllegalArgumentException!
Person tooOld = new Person("Bob", 200); // IllegalArgumentException!
```

### Real-World Example: Compact Constructor

```java
public record Email(String address, String subject, String body) {
    // Validation in compact constructor
    public Email {
        if (address == null || !address.contains("@")) {
            throw new IllegalArgumentException("Invalid email address");
        }
        if (subject == null || subject.isEmpty()) {
            throw new IllegalArgumentException("Subject cannot be empty");
        }
        if (body == null || body.isEmpty()) {
            throw new IllegalArgumentException("Body cannot be empty");
        }
    }
}

// Usage:
Email email = new Email("user@example.com", "Hello", "This is a message");
System.out.println(email);  // Email[address=user@example.com, subject=Hello, body=This is a message]

Email invalid = new Email("invalid", "Hello", "Message");  // IllegalArgumentException!
```

---

## Adding Methods to Records

Records can have additional methods beyond the automatic ones.

### Methods for Computation or Transformation

```java
public record Rectangle(double width, double height) {
    // Additional methods
    public double area() {
        return width * height;
    }

    public double perimeter() {
        return 2 * (width + height);
    }

    public boolean isSquare() {
        return width == height;
    }
}
```

**Usage:**

```java
Rectangle rect = new Rectangle(10, 5);
System.out.println(rect.area());           // 50.0
System.out.println(rect.perimeter());      // 30.0
System.out.println(rect.isSquare());       // false

Rectangle square = new Rectangle(5, 5);
System.out.println(square.isSquare());     // true
```

### Complex Example: Product Record

```java
public record Product(String id, String name, double price, int quantity) {
    // Compact constructor with validation
    public Product {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty");
        }
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    // Additional methods
    public double totalValue() {
        return price * quantity;
    }

    public boolean inStock() {
        return quantity > 0;
    }

    public void displayInfo() {
        System.out.println("Product: " + name);
        System.out.println("Price: $" + price);
        System.out.println("In Stock: " + inStock());
        System.out.println("Total Value: $" + totalValue());
    }
}
```

**Usage:**

```java
Product laptop = new Product("P001", "MacBook Pro", 1299.99, 5);
laptop.displayInfo();
// Output:
// Product: MacBook Pro
// Price: $1299.99
// In Stock: true
// Total Value: $6499.95
```

---

## When to Use Records

### Perfect For Records ✓

1. **Data Transfer Objects (DTOs)** - passing data between layers

   ```java
   public record UserDTO(long id, String username, String email) {}
   ```

2. **Value Objects** - immutable objects representing values

   ```java
   public record Coordinate(double latitude, double longitude) {}
   ```

3. **Configuration Objects** - holding configuration data

   ```java
   public record DatabaseConfig(String host, int port, String database) {}
   ```

4. **API Response Objects** - holding JSON response data

   ```java
   public record WeatherResponse(String city, double temperature, String condition) {}
   ```

5. **Simple Data Holders** - no complex business logic

   ```java
   public record OrderItem(String productId, int quantity, double price) {}
   ```

### Not Suitable for Records ✗

1. **Complex Business Logic** - records are for data, not complex behavior

   ```java
   // ✗ BAD: Too much logic for a record
   public record BankAccount(String number, double balance) {
       public void withdraw(double amount) {
           // Complex business logic, state changes...
       }
   }
   ```

2. **Mutable Objects** - records are immutable

   ```java
   // ✗ BAD: If you need to modify state
   public record MutableConfig(String setting1, String setting2) {
       public void updateSetting1(String value) { }  // Can't modify!
   }
   ```

3. **Inheritance Needs** - records can't be extended

   ```java
   // ✗ BAD: If you need a class hierarchy
   public record Animal(String name) {}
   public class Dog extends Animal {}  // Won't compile!
   ```

---

## Record Features in Detail

### Component Accessor Methods

Records use component names as accessor methods (not `get` prefix):

```java
public record Person(String name, int age) {}

Person p = new Person("Alice", 30);
System.out.println(p.name());  // Alice (not getName())
System.out.println(p.age());   // 30 (not getAge())
```

### Records are Final and Abstract

```java
// All records are implicitly final - can't extend them
public record Point(int x, int y) {}

Point p = new Point(10, 20);
class ColoredPoint extends Point {}  // ✗ Won't compile!

// But records can't be abstract
public abstract record Shape(String color) {}  // ✗ Won't compile!
```

### Serialization

Records automatically support serialization (useful for saving/loading objects):

```java
public record Student(String id, String name, double gpa) {}

// Can be serialized and deserialized easily
// (if using a framework that supports records)
```

---

## Comparison Table: Class vs. Record

| Feature         | Regular Class      | Record                |
| --------------- | ------------------ | --------------------- |
| Boilerplate     | High               | Minimal               |
| Mutable         | Yes (by default)   | No (always immutable) |
| Constructor     | Manual             | Automatic             |
| Getters         | Manual             | Automatic             |
| equals()        | Manual             | Automatic             |
| hashCode()      | Manual             | Automatic             |
| toString()      | Manual             | Automatic             |
| Can extend      | Yes                | No                    |
| Can be extended | Yes (unless final) | No                    |
| Complex logic   | Good               | Not ideal             |
| Data holding    | Acceptable         | Excellent             |

---

## Practical Example: Building a System with Records

```java
// API Response records
public record ApiUser(long id, String username, String email) {}

public record ApiResponse<T>(int status, String message, T data) {}

// Validation record
public record ValidationError(String field, String message) {}

// Request record
public record LoginRequest(String username, String password) {
    public LoginRequest {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username required");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters");
        }
    }
}

// Usage in a service
public class AuthService {
    public ApiResponse<ApiUser> login(LoginRequest request) {
        // Validation happens automatically in the compact constructor

        if (isValidUser(request.username(), request.password())) {
            ApiUser user = new ApiUser(1L, request.username(), "user@example.com");
            return new ApiResponse<>(200, "Login successful", user);
        } else {
            return new ApiResponse<>(401, "Invalid credentials", null);
        }
    }

    private boolean isValidUser(String username, String password) {
        // Authentication logic
        return true;
    }
}
```

---

## Key Takeaways

1. **Records** are perfect for immutable data-holding classes
2. **Less boilerplate** - automatic `equals()`, `hashCode()`, `toString()`, constructor, and getters
3. **Compact constructor** - add validation without repeating field declarations
4. **Can add methods** - for computation or transformation logic
5. **Always immutable** - all fields are `private final`
6. **Can't be extended** - but can implement interfaces
7. **Best for**: DTOs, value objects, configuration data, API responses
8. **Not for**: Complex business logic, mutable state, inheritance hierarchies

Records represent a modern approach to object-oriented programming in Java, eliminating ceremony while maintaining type safety!
