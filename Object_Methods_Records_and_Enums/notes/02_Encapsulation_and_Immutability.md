# Encapsulation with Getters/Setters and Immutable Classes

## Introduction to Encapsulation

**Encapsulation** is one of the core principles of Object-Oriented Programming (OOP). It's about hiding the internal details of an object and controlling how data is accessed and modified. Think of it like a car: you don't need to know how the engine works internally; you just use the steering wheel, pedals, and buttons. The complex mechanics are hidden from you.

In Java, we achieve encapsulation using:

- **Private fields** (hide data)
- **Public getters and setters** (control access)

---

## Why Encapsulation Matters

### Without Encapsulation (Bad)

```java
public class Student {
    public String name;
    public int age;
    public double gpa;
}

// Anyone can do this:
Student student = new Student();
student.name = null;      // No validation!
student.age = -50;        // Nonsensical value!
student.gpa = 500.0;      // GPA can't be more than 4.0!

// The object is in an invalid state.
```

### With Encapsulation (Good)

```java
public class Student {
    private String name;
    private int age;
    private double gpa;

    // Controlled access with validation
    public void setAge(int age) {
        if (age > 0 && age < 150) {
            this.age = age;
        } else {
            throw new IllegalArgumentException("Invalid age");
        }
    }

    public int getAge() {
        return age;
    }
}

// Now this is prevented:
Student student = new Student();
student.setAge(-50);  // Throws an exception!
student.setAge(25);   // OK!
```

**Benefits:**

- **Validation**: Ensure data is in a valid state
- **Control**: You decide how data can be accessed
- **Flexibility**: Change internal implementation without affecting external code
- **Security**: Prevent unauthorized modifications

---

## Getters and Setters

### Basic Pattern

```java
public class Person {
    // Private field (hidden from outside)
    private String name;

    // Getter: allows reading the value
    public String getName() {
        return name;
    }

    // Setter: allows modifying the value with control
    public void setName(String name) {
        if (name != null && !name.isEmpty()) {
            this.name = name;
        } else {
            throw new IllegalArgumentException("Name cannot be empty");
        }
    }
}
```

### Complete Example

```java
public class BankAccount {
    private String accountNumber;
    private double balance;
    private String accountHolder;

    // Constructor
    public BankAccount(String accountNumber, String accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        if (initialBalance >= 0) {
            this.balance = initialBalance;
        } else {
            throw new IllegalArgumentException("Initial balance must be non-negative");
        }
    }

    // Getter for account number (read-only - no setter!)
    public String getAccountNumber() {
        return accountNumber;
    }

    // Getter for account holder (read-only)
    public String getAccountHolder() {
        return accountHolder;
    }

    // Getter for balance (read-only)
    public double getBalance() {
        return balance;
    }

    // Business methods that modify balance with validation
    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("Deposited: $" + amount);
        } else {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
    }

    public void withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            System.out.println("Withdrew: $" + amount);
        } else {
            throw new IllegalArgumentException("Invalid withdrawal amount");
        }
    }
}
```

**Usage:**

```java
BankAccount account = new BankAccount("123456", "Alice", 1000.0);

System.out.println(account.getBalance());    // 1000.0
account.deposit(500);                        // Deposited: $500
System.out.println(account.getBalance());    // 1500.0
account.withdraw(200);                       // Withdrew: $200
System.out.println(account.getBalance());    // 1300.0

// These are prevented:
account.balance = -500;        // Compilation error! balance is private
account.deposit(-100);         // Runtime error! Validation fails
```

### Naming Conventions

For a field named `example`:

- **Getter**: `getExample()` or `isExample()` (for booleans)
- **Setter**: `setExample(value)`

```java
private boolean active;
private int count;
private String email;

public boolean isActive() { return active; }
public void setActive(boolean active) { this.active = active; }

public int getCount() { return count; }
public void setCount(int count) { this.count = count; }

public String getEmail() { return email; }
public void setEmail(String email) { this.email = email; }
```

---

## Creating Immutable Classes

### What is Immutability?

An **immutable** object is one that **cannot be changed after creation**. Once you create it, its state remains the same forever. This is powerful for security, simplicity, and thread safety.

**Immutable objects in Java:**

- `String`
- `Integer`, `Double`, `Boolean` (wrapper classes)
- `LocalDate`, `LocalDateTime`

### Benefits of Immutability

1. **Thread-Safe**: Multiple threads can safely access the same immutable object
2. **Easy to Reason About**: State never changes unexpectedly
3. **Perfect Hash Keys**: Can be used safely in HashMap/HashSet
4. **Defensive**: Can't be accidentally modified
5. **Shareable**: Safe to pass around and return from methods

### How to Create an Immutable Class

Follow these rules:

1. **Make the class `final`** so it can't be subclassed
2. **Make all fields `private` and `final`**
3. **Don't provide setters**
4. **Initialize fields in constructor**
5. **Return defensive copies** (for mutable field types)
6. **Override `equals()` and `hashCode()`**

### Example: Immutable Person Class

```java
import java.util.Objects;

public final class Person {
    private final String name;
    private final int age;
    private final String email;

    // Constructor is the only way to create instances
    public Person(String name, int age, String email) {
        // Validate inputs
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Invalid age");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }

        // All fields are final, assigned once
        this.name = name;
        this.age = age;
        this.email = email;
    }

    // Getters only - NO SETTERS
    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getEmail() {
        return email;
    }

    // Required methods for immutable classes
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof Person)) return false;

        Person other = (Person) obj;
        return Objects.equals(this.name, other.name) &&
               this.age == other.age &&
               Objects.equals(this.email, other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age, email);
    }

    @Override
    public String toString() {
        return "Person{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", email='" + email + '\'' +
                '}';
    }
}
```

**Usage:**

```java
Person person = new Person("Alice", 25, "alice@example.com");

System.out.println(person.getName());   // Alice
System.out.println(person.getAge());    // 25

// These are impossible:
person.name = "Bob";           // Compilation error! field is final
person.setAge(30);             // Compilation error! no setter exists

// If you need to change a field, create a new object
Person updatedPerson = new Person("Alice", 26, "alice@example.com");
```

### Immutable Class with Defensive Copies

When a field is mutable (like a List or Date), you must return defensive copies:

```java
import java.time.LocalDate;
import java.util.*;

public final class Employee {
    private final String name;
    private final LocalDate hireDate;
    private final List<String> skills;  // Mutable field!

    public Employee(String name, LocalDate hireDate, List<String> skills) {
        this.name = Objects.requireNonNull(name);
        this.hireDate = Objects.requireNonNull(hireDate);
        // Create a defensive copy so external changes don't affect this object
        this.skills = new ArrayList<>(skills);
    }

    public String getName() {
        return name;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public List<String> getSkills() {
        // Return an immutable copy to prevent external modifications
        return Collections.unmodifiableList(new ArrayList<>(skills));
    }
}
```

**Why this matters:**

```java
List<String> skillsList = new ArrayList<>();
skillsList.add("Java");
skillsList.add("Python");

Employee emp = new Employee("Bob", LocalDate.now(), skillsList);

// Try to modify the external list:
skillsList.add("C++");

// emp's skills are unchanged because we made a defensive copy!
System.out.println(emp.getSkills());  // [Java, Python]

// Try to modify through the getter:
emp.getSkills().add("C++");  // UnsupportedOperationException!
// (because we returned an unmodifiable list)
```

### Comparison: Mutable vs. Immutable

| Aspect                 | Mutable                      | Immutable           |
| ---------------------- | ---------------------------- | ------------------- |
| Can change state       | Yes                          | No                  |
| Setters                | Yes                          | No                  |
| Field modifiers        | `private`                    | `private final`     |
| Class modifier         | Optional                     | `final`             |
| Thread-safe            | No                           | Yes                 |
| Use in HashMap/HashSet | Risky                        | Safe                |
| Easier to reason about | No                           | Yes                 |
| Example                | `ArrayList`, `StringBuilder` | `String`, `Integer` |

---

## Best Practices

### When to Use Encapsulation with Getters/Setters

```java
// ✓ GOOD: Properties that can change, but need validation
public class Student {
    private double gpa;

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        if (gpa >= 0 && gpa <= 4.0) {
            this.gpa = gpa;
        }
    }
}
```

### When to Use Immutability

```java
// ✓ GOOD: Objects representing values (like coordinates, dates, etc.)
// that shouldn't change after creation
public final class Point {
    private final int x;
    private final int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
```

### Common Mistakes

```java
// ✗ BAD: Encapsulation without validation
public void setName(String name) {
    this.name = name;  // No checks!
}

// ✗ BAD: Returning mutable objects without copying
public List<String> getSkills() {
    return skills;  // External code can modify it!
}

// ✗ BAD: Immutable class that can be subclassed
public class Point {  // Not final!
    private final int x;
    private final int y;
}

// ✗ BAD: Immutable class with mutable field, no defensive copy
public final class Employee {
    private final List<String> skills;

    public Employee(List<String> skills) {
        this.skills = skills;  // Direct reference!
    }
}
```

---

## IDE Shortcuts

Most IDEs can auto-generate getters and setters:

- **IntelliJ IDEA**: Right-click class → Generate → Getter and Setter
- **Eclipse**: Right-click class → Source → Generate Getters and Setters
- **VS Code with extensions**: Use refactoring tools

This saves time and ensures consistency!

---

## Key Takeaways

1. **Encapsulation** hides implementation details and controls access
2. **Getters and Setters** provide controlled access to private fields
3. **Validation** in setters ensures objects stay in valid states
4. **Immutable classes** can't change after creation - make them `final`, use `final` fields, no setters
5. **Defensive copies** protect immutable objects from external modifications of mutable fields
6. Always override `equals()` and `hashCode()` for consistency
7. Encapsulation makes code more maintainable and secure
