# Enums: Type-Safe Constants with Power

## Introduction to Enums

An **enum** (short for "enumeration") is a special class in Java that represents a set of fixed, predefined values. It's used when you have a variable that should only accept a limited set of possible values.

Instead of using unclear numbers or strings:

```java
// ✗ Bad: What do 1, 2, 3 mean?
int dayOfWeek = 2;

// ✗ Bad: Easy to make typos
String color = "Red";  // vs "red" vs "RED"?
```

Use enums:

```java
// ✓ Good: Clear and type-safe
DayOfWeek day = DayOfWeek.WEDNESDAY;
Color color = Color.RED;
```

---

## Basic Enum Syntax

### Creating a Simple Enum

```java
public enum Color {
    RED,
    GREEN,
    BLUE
}
```

### Using an Enum

```java
// Creating enum variables
Color myFavorite = Color.RED;
Color traffic = Color.GREEN;
Color sky = Color.BLUE;

// Printing
System.out.println(myFavorite);    // RED
System.out.println(traffic);       // GREEN

// Comparing
if (traffic == Color.GREEN) {
    System.out.println("Go!");
}
```

### Common Use Cases

```java
// Days of the week
public enum DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}

// Application status
public enum Status {
    PENDING, ACTIVE, COMPLETED, CANCELLED
}

// Size options
public enum Size {
    SMALL, MEDIUM, LARGE, EXTRA_LARGE
}

// Direction
public enum Direction {
    NORTH, SOUTH, EAST, WEST
}
```

---

## Enums with Fields

You can add fields (properties) to enums to store additional data.

### Basic Enum with Fields

```java
public enum Size {
    SMALL("S"),
    MEDIUM("M"),
    LARGE("L"),
    EXTRA_LARGE("XL");

    // Field to store abbreviation
    private String abbreviation;

    // Constructor
    Size(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    // Getter
    public String getAbbreviation() {
        return abbreviation;
    }
}
```

**Usage:**

```java
Size size = Size.LARGE;
System.out.println(size);                    // LARGE
System.out.println(size.getAbbreviation());  // L

// Iterating through all sizes
for (Size s : Size.values()) {
    System.out.println(s + " = " + s.getAbbreviation());
}
// Output:
// SMALL = S
// MEDIUM = M
// LARGE = L
// EXTRA_LARGE = XL
```

### Enum with Multiple Fields

```java
public enum Status {
    // enum constants with constructor arguments
    PENDING(1, "Waiting to process", true),
    ACTIVE(2, "Currently processing", true),
    COMPLETED(3, "Successfully finished", false),
    CANCELLED(4, "Operation cancelled", false);

    // Fields
    private int code;
    private String description;
    private boolean isActive;

    // Constructor
    Status(int code, String description, boolean isActive) {
        this.code = code;
        this.description = description;
        this.isActive = isActive;
    }

    // Getters
    public int getCode() { return code; }
    public String getDescription() { return description; }
    public boolean isActive() { return isActive; }
}
```

**Usage:**

```java
Status status = Status.ACTIVE;
System.out.println(status);                 // ACTIVE
System.out.println(status.getCode());       // 2
System.out.println(status.getDescription()); // Currently processing
System.out.println(status.isActive());      // true
```

### Real-World Example: HTTP Status Codes

```java
public enum HttpStatus {
    OK(200, "OK"),
    CREATED(201, "Created"),
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error");

    private int code;
    private String message;

    HttpStatus(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
}
```

**Usage:**

```java
HttpStatus response = HttpStatus.NOT_FOUND;
System.out.println(response.getCode());     // 404
System.out.println(response.getMessage());  // Not Found
```

---

## Enums with Methods

You can add methods to enums for custom behavior.

### Methods for Computation

```java
public enum Size {
    SMALL(100),
    MEDIUM(150),
    LARGE(200),
    EXTRA_LARGE(250);

    private int pixels;

    Size(int pixels) {
        this.pixels = pixels;
    }

    public int getPixels() {
        return pixels;
    }

    // Custom method
    public boolean isLarge() {
        return this.pixels >= 200;
    }

    // Another custom method
    public Size getNextSize() {
        switch(this) {
            case SMALL: return MEDIUM;
            case MEDIUM: return LARGE;
            case LARGE: return EXTRA_LARGE;
            case EXTRA_LARGE: return EXTRA_LARGE;
            default: return SMALL;
        }
    }
}
```

**Usage:**

```java
Size size = Size.LARGE;
System.out.println(size.isLarge());        // true
System.out.println(size.getNextSize());    // EXTRA_LARGE

Size small = Size.SMALL;
System.out.println(small.isLarge());       // false
System.out.println(small.getNextSize());   // MEDIUM
```

### Overriding Methods

```java
public enum Coin {
    PENNY(1) {
        @Override
        public String description() {
            return "Worth 1 cent";
        }
    },
    NICKEL(5) {
        @Override
        public String description() {
            return "Worth 5 cents";
        }
    },
    DIME(10) {
        @Override
        public String description() {
            return "Worth 10 cents";
        }
    },
    QUARTER(25) {
        @Override
        public String description() {
            return "Worth 25 cents";
        }
    };

    private int cents;

    Coin(int cents) {
        this.cents = cents;
    }

    public int getCents() { return cents; }

    // Abstract method each enum constant must implement
    public abstract String description();
}
```

**Usage:**

```java
Coin coin = Coin.QUARTER;
System.out.println(coin);                  // QUARTER
System.out.println(coin.getCents());       // 25
System.out.println(coin.description());    // Worth 25 cents

for (Coin c : Coin.values()) {
    System.out.println(c + " = " + c.description());
}
```

---

## Important Enum Methods

### values() and valueOf()

Every enum automatically gets these two static methods:

```java
public enum Color { RED, GREEN, BLUE }

// values() - returns array of all enum constants
Color[] allColors = Color.values();
for (Color c : allColors) {
    System.out.println(c);  // RED, GREEN, BLUE
}

// valueOf() - gets enum constant by name
Color red = Color.valueOf("RED");
System.out.println(red);  // RED

Color green = Color.valueOf("GREEN");
System.out.println(green);  // GREEN

// If the string doesn't match, throws IllegalArgumentException
Color invalid = Color.valueOf("YELLOW");  // IllegalArgumentException!
```

### Safe valueOf() with Enums

```java
// Safe approach using a method
public enum Status {
    ACTIVE, INACTIVE, PENDING;

    public static Status fromString(String value) {
        if (value == null) {
            return PENDING;  // Default value
        }
        try {
            return Status.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING;  // Default value
        }
    }
}

// Usage:
Status s1 = Status.fromString("ACTIVE");   // ACTIVE
Status s2 = Status.fromString("unknown");  // PENDING (default)
Status s3 = Status.fromString(null);       // PENDING (default)
```

---

## Enums in Switch Statements

Enums work beautifully with switch statements because the compiler can check that you've handled all cases.

### Basic Switch with Enum

```java
public enum DayOfWeek {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
}

public class Schedule {
    public String getSchedule(DayOfWeek day) {
        switch(day) {
            case MONDAY:
                return "Team meeting at 10am";
            case TUESDAY:
                return "Project review at 2pm";
            case WEDNESDAY:
                return "Free day";
            case THURSDAY:
                return "Client call at 3pm";
            case FRIDAY:
                return "Sprint planning at 4pm";
            case SATURDAY:
            case SUNDAY:
                return "Weekend - Rest!";
            default:
                return "Unknown day";
        }
    }
}
```

**Usage:**

```java
Schedule schedule = new Schedule();
System.out.println(schedule.getSchedule(DayOfWeek.MONDAY));
// Team meeting at 10am

System.out.println(schedule.getSchedule(DayOfWeek.SATURDAY));
// Weekend - Rest!
```

### Modern Switch Expression (Java 14+)

```java
public String getSchedule(DayOfWeek day) {
    return switch(day) {
        case MONDAY -> "Team meeting at 10am";
        case TUESDAY -> "Project review at 2pm";
        case WEDNESDAY -> "Free day";
        case THURSDAY -> "Client call at 3pm";
        case FRIDAY -> "Sprint planning at 4pm";
        case SATURDAY, SUNDAY -> "Weekend - Rest!";
    };
}
```

### Switch with Enum Fields

```java
public enum Status {
    PENDING(1), ACTIVE(2), COMPLETED(3), CANCELLED(4);

    private int code;
    Status(int code) { this.code = code; }
    public int getCode() { return code; }
}

public class OrderProcessor {
    public void processOrder(Status status) {
        switch(status) {
            case PENDING:
                System.out.println("Waiting for confirmation");
                break;
            case ACTIVE:
                System.out.println("Processing order");
                break;
            case COMPLETED:
                System.out.println("Order shipped!");
                break;
            case CANCELLED:
                System.out.println("Order cancelled");
                break;
        }
    }
}
```

---

## Complex Enum Example: Operation Calculator

```java
public enum Operation {
    // Each constant defines its own behavior
    ADD("+") {
        @Override
        public double apply(double x, double y) {
            return x + y;
        }
    },
    SUBTRACT("-") {
        @Override
        public double apply(double x, double y) {
            return x - y;
        }
    },
    MULTIPLY("*") {
        @Override
        public double apply(double x, double y) {
            return x * y;
        }
    },
    DIVIDE("/") {
        @Override
        public double apply(double x, double y) {
            if (y == 0) throw new IllegalArgumentException("Division by zero");
            return x / y;
        }
    };

    private String symbol;

    Operation(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() { return symbol; }

    // Abstract method each operation must implement
    public abstract double apply(double x, double y);

    // Static method to get operation by symbol
    public static Operation fromSymbol(String symbol) {
        for (Operation op : Operation.values()) {
            if (op.symbol.equals(symbol)) {
                return op;
            }
        }
        throw new IllegalArgumentException("Unknown operation: " + symbol);
    }
}
```

**Usage:**

```java
// Using enum operations
Operation add = Operation.ADD;
System.out.println(add.apply(10, 5));  // 15

Operation multiply = Operation.MULTIPLY;
System.out.println(multiply.apply(4, 3));  // 12

// Getting operation by symbol
Operation subtract = Operation.fromSymbol("-");
System.out.println(subtract.apply(20, 7));  // 13

// Using in a calculator
double result = Operation.DIVIDE.apply(100, 4);
System.out.println(result);  // 25
```

---

## Enums vs. Constants

### Without Enum (Problematic)

```java
// ✗ Bad: Easy to make mistakes
public static final int STATUS_PENDING = 1;
public static final int STATUS_ACTIVE = 2;
public static final int STATUS_COMPLETED = 3;

// Anyone can pass any integer
public void updateStatus(int status) {
    // What if someone passes 999? No compile-time safety!
}
```

### With Enum (Better)

```java
// ✓ Good: Type-safe, only valid values allowed
public enum Status {
    PENDING, ACTIVE, COMPLETED
}

// Compiler ensures only Status values are passed
public void updateStatus(Status status) {
    // Only Status.PENDING, Status.ACTIVE, or Status.COMPLETED allowed
}
```

---

## Best Practices

### ✓ DO

```java
// Use enum for fixed set of values
public enum Role { ADMIN, USER, GUEST }

// Use switch with enums
switch(status) {
    case ACTIVE: ...
    case PENDING: ...
}

// Add meaningful fields and methods
public enum Priority {
    LOW(1), MEDIUM(2), HIGH(3);
    // ...
}

// Use meaningful names
public enum Color { LIGHT_GRAY, DARK_GRAY }
```

### ✗ DON'T

```java
// ✗ Don't use Enum for things that change frequently
// (Enum values are fixed at compile time)
public enum UserRole { /* changes at runtime */ }

// ✗ Don't return null from enum methods
public Status getStatus() {
    return null;  // Bad!
}

// ✗ Don't create large enums with millions of values
// (Enums should represent a small, fixed set)
```

---

## Comparison Table

| Feature                        | Enum       | Regular Class |
| ------------------------------ | ---------- | ------------- |
| Represents fixed set of values | ✓ Perfect  | ✗ Not ideal   |
| Immutable                      | ✓ Always   | ✗ By choice   |
| Can add fields                 | ✓ Yes      | ✓ Yes         |
| Can add methods                | ✓ Yes      | ✓ Yes         |
| Can extend                     | ✗ No       | ✓ Yes         |
| Type-safe                      | ✓ Yes      | ✗ Depends     |
| Memory efficient               | ✓ Yes      | ✗ Uses more   |
| Singleton pattern              | ✓ Built-in | ✗ Manual      |

---

## Key Takeaways

1. **Enums** represent a fixed set of predefined values
2. **Type-safe** - compiler ensures only valid values are used
3. **Can have fields** - add data to enum constants with constructors
4. **Can have methods** - add behavior and logic
5. **values()** - returns array of all enum constants
6. **valueOf()** - retrieves enum constant by name
7. **Switch statements** - enums work perfectly with switch
8. **Immutable** - enum constants can't be changed
9. **Performance** - more efficient than strings or integers
10. **Readability** - makes code more self-documenting

Enums are one of Java's most powerful features for creating type-safe, readable, and maintainable code!
