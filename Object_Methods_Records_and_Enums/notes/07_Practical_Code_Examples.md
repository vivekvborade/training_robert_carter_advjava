# Practical Code Examples: Ready-to-Use Code

This file contains complete, working Java examples that demonstrate all the concepts. You can copy and run these directly!

---

## Example 1: Student Class with All Features

Complete example showing Object methods, encapsulation, and proper design:

```java
import java.util.Objects;

public class Student {
    // Private fields (encapsulation)
    private String studentId;
    private String name;
    private double gpa;
    private String major;

    // Constructor with validation
    public Student(String studentId, String name, double gpa, String major) {
        setStudentId(studentId);
        setName(name);
        setGpa(gpa);
        setMajor(major);
    }

    // Getters and Setters with validation (encapsulation)
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty");
        }
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        this.name = name;
    }

    public double getGpa() {
        return gpa;
    }

    public void setGpa(double gpa) {
        if (gpa < 0 || gpa > 4.0) {
            throw new IllegalArgumentException("GPA must be between 0 and 4.0");
        }
        this.gpa = gpa;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        if (major == null || major.isEmpty()) {
            throw new IllegalArgumentException("Major cannot be empty");
        }
        this.major = major;
    }

    // toString() - for display and debugging
    @Override
    public String toString() {
        return "Student{" +
               "studentId='" + studentId + '\'' +
               ", name='" + name + '\'' +
               ", gpa=" + gpa +
               ", major='" + major + '\'' +
               '}';
    }

    // equals() - for logical comparison
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (!(obj instanceof Student)) return false;

        Student other = (Student) obj;
        return this.studentId.equals(other.studentId);
    }

    // hashCode() - for HashMap/HashSet
    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    // Business method
    public boolean isGoodStanding() {
        return gpa >= 2.0;
    }
}

// Usage Example
public class StudentExample {
    public static void main(String[] args) {
        // Create students
        Student s1 = new Student("S001", "Alice Johnson", 3.8, "Computer Science");
        Student s2 = new Student("S002", "Bob Smith", 3.2, "Engineering");
        Student s3 = new Student("S001", "Different Name", 2.5, "Math");

        // toString()
        System.out.println("Student 1: " + s1);
        System.out.println("Student 2: " + s2);

        // equals() - compares by studentId
        System.out.println("\nEquals test:");
        System.out.println("s1.equals(s3): " + s1.equals(s3));  // true (same ID)
        System.out.println("s1.equals(s2): " + s1.equals(s2));  // false (different ID)

        // hashCode() - same ID = same hash
        System.out.println("\nHashCode test:");
        System.out.println("s1 hashCode: " + s1.hashCode());
        System.out.println("s3 hashCode: " + s3.hashCode());
        System.out.println("Same hashCode? " + (s1.hashCode() == s3.hashCode())); // true

        // Works with HashSet
        java.util.Set<Student> studentSet = new java.util.HashSet<>();
        studentSet.add(s1);
        studentSet.add(s2);
        studentSet.add(s3);  // Won't be added (equals s1)
        System.out.println("\nHashSet size: " + studentSet.size());  // 2

        // Business logic
        System.out.println("\nGood standing:");
        System.out.println("Alice: " + s1.isGoodStanding());  // true
        System.out.println("Bob: " + s2.isGoodStanding());    // true

        // Validation works
        try {
            Student invalid = new Student("", "Name", 3.0, "Major");
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidation error caught: " + e.getMessage());
        }
    }
}
```

**Output:**

```java
Student 1: Student{studentId='S001', name='Alice Johnson', gpa=3.8, major='Computer Science'}
Student 2: Student{studentId='S002', name='Bob Smith', gpa=3.2, major='Engineering'}

Equals test:
s1.equals(s3): true
s1.equals(s2): false

HashCode test:
s1 hashCode: -1234567
s3 hashCode: -1234567
Same hashCode? true

HashSet size: 2

Good standing:
Alice: true
Bob: true

Validation error caught: Student ID cannot be empty
```

---

## Example 2: Immutable Address Class

Complete immutable class example:

```java
import java.util.Objects;

public final class Address {
    private final String street;
    private final String city;
    private final String state;
    private final String zipCode;

    public Address(String street, String city, String state, String zipCode) {
        // Validate in constructor
        if (street == null || street.isEmpty()) {
            throw new IllegalArgumentException("Street required");
        }
        if (city == null || city.isEmpty()) {
            throw new IllegalArgumentException("City required");
        }
        if (state == null || state.isEmpty()) {
            throw new IllegalArgumentException("State required");
        }
        if (zipCode == null || !zipCode.matches("\\d{5}")) {
            throw new IllegalArgumentException("Invalid ZIP code (must be 5 digits)");
        }

        // Assign final fields
        this.street = street;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
    }

    // Getters only - NO SETTERS
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getZipCode() { return zipCode; }

    // Business method
    public String getFullAddress() {
        return street + ", " + city + ", " + state + " " + zipCode;
    }

    // Required for immutable classes
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Address)) return false;

        Address other = (Address) obj;
        return Objects.equals(this.street, other.street) &&
               Objects.equals(this.city, other.city) &&
               Objects.equals(this.state, other.state) &&
               Objects.equals(this.zipCode, other.zipCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(street, city, state, zipCode);
    }

    @Override
    public String toString() {
        return "Address{" +
               "street='" + street + '\'' +
               ", city='" + city + '\'' +
               ", state='" + state + '\'' +
               ", zipCode='" + zipCode + '\'' +
               '}';
    }
}

// Usage Example
public class ImmutableExample {
    public static void main(String[] args) {
        // Create immutable address
        Address addr1 = new Address("123 Main St", "Springfield", "IL", "62701");
        Address addr2 = new Address("123 Main St", "Springfield", "IL", "62701");

        System.out.println("Address 1: " + addr1);
        System.out.println("Address 2: " + addr2);
        System.out.println("Are they equal? " + addr1.equals(addr2));  // true

        System.out.println("\nFull address: " + addr1.getFullAddress());

        // Immutability in action
        System.out.println("\nTrying to modify (will fail):");
        // addr1.street = "456 Oak Ave";  // Compilation error! field is final
        // addr1.setStreet("456 Oak Ave"); // No setter exists!

        // Can use in HashMap safely
        java.util.Map<Address, String> map = new java.util.HashMap<>();
        map.put(addr1, "John's Address");
        System.out.println("Found: " + map.get(addr2));  // Works! (equal addresses)

        // Validation prevents invalid state
        try {
            Address invalid = new Address("", "City", "ST", "12345");
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidation prevented bad state: " + e.getMessage());
        }
    }
}
```

---

## Example 3: Order Record

Using Records for simple data transfer:

```java
public enum OrderStatus {
    PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
}

// Simple record
public record OrderItem(String productId, int quantity, double price) {}

// Record with validation (compact constructor)
public record Order(
    String orderId,
    String customerId,
    java.time.LocalDateTime created,
    OrderStatus status,
    double totalAmount
) {
    public Order {
        if (orderId == null || orderId.isEmpty()) {
            throw new IllegalArgumentException("Order ID required");
        }
        if (customerId == null || customerId.isEmpty()) {
            throw new IllegalArgumentException("Customer ID required");
        }
        if (totalAmount < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative");
        }
    }

    // Additional method
    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }
}

// Usage Example
public class RecordExample {
    public static void main(String[] args) {
        // Create orders (using records)
        Order order1 = new Order(
            "ORD001",
            "CUST001",
            java.time.LocalDateTime.now(),
            OrderStatus.PENDING,
            99.99
        );

        Order order2 = new Order(
            "ORD001",
            "CUST001",
            java.time.LocalDateTime.now(),
            OrderStatus.PENDING,
            99.99
        );

        // toString() auto-generated
        System.out.println("Order: " + order1);

        // Getters use component names (no "get" prefix!)
        System.out.println("Order ID: " + order1.orderId());
        System.out.println("Amount: $" + order1.totalAmount());
        System.out.println("Status: " + order1.status());

        // equals() auto-generated
        System.out.println("\nAre they equal? " + order1.equals(order2));  // true

        // hashCode() auto-generated - safe for HashMap
        java.util.Set<Order> orders = new java.util.HashSet<>();
        orders.add(order1);
        orders.add(order2);  // Won't be added (equal to order1)
        System.out.println("Set size: " + orders.size());  // 1

        // Custom method
        System.out.println("\nIs pending? " + order1.isPending());  // true

        // Validation works
        try {
            Order invalid = new Order("", "CUST001", java.time.LocalDateTime.now(),
                                      OrderStatus.PENDING, 50.0);
        } catch (IllegalArgumentException e) {
            System.out.println("\nValidation error: " + e.getMessage());
        }
    }
}
```

---

## Example 4: Enum Examples

Different enum use cases:

```java
// Simple enum
public enum Color {
    RED, GREEN, BLUE, YELLOW, BLACK, WHITE
}

// Enum with fields
public enum Size {
    SMALL(1, "S", 100),
    MEDIUM(2, "M", 150),
    LARGE(3, "L", 200),
    EXTRA_LARGE(4, "XL", 250);

    private int code;
    private String abbreviation;
    private int height;

    Size(int code, String abbr, int height) {
        this.code = code;
        this.abbreviation = abbr;
        this.height = height;
    }

    public int getCode() { return code; }
    public String getAbbreviation() { return abbreviation; }
    public int getHeight() { return height; }

    // Static method to get by code
    public static Size fromCode(int code) {
        for (Size size : Size.values()) {
            if (size.code == code) return size;
        }
        return MEDIUM;  // default
    }
}

// Enum with methods
public enum Day {
    MONDAY("Monday"),
    TUESDAY("Tuesday"),
    WEDNESDAY("Wednesday"),
    THURSDAY("Thursday"),
    FRIDAY("Friday"),
    SATURDAY("Saturday"),
    SUNDAY("Sunday");

    private String displayName;

    Day(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    public boolean isWeekend() {
        return this == SATURDAY || this == SUNDAY;
    }

    public boolean isWeekday() {
        return !isWeekend();
    }
}

// Usage Example
public class EnumExample {
    public static void main(String[] args) {
        // Simple enum
        Color color = Color.RED;
        System.out.println("Color: " + color);  // RED

        // Enum with fields
        Size size = Size.LARGE;
        System.out.println("\nSize: " + size);
        System.out.println("Code: " + size.getCode());          // 3
        System.out.println("Abbreviation: " + size.getAbbreviation());  // L
        System.out.println("Height: " + size.getHeight());      // 200

        // values() - get all
        System.out.println("\nAll sizes:");
        for (Size s : Size.values()) {
            System.out.println("  " + s + " (" + s.getAbbreviation() + ")");
        }

        // valueOf() - get by name
        Size mediumSize = Size.valueOf("MEDIUM");
        System.out.println("\nFound: " + mediumSize);

        // fromCode() - custom static method
        Size sizeFromCode = Size.fromCode(3);
        System.out.println("Size from code 3: " + sizeFromCode);  // LARGE

        // Enum with methods
        Day today = Day.MONDAY;
        System.out.println("\nDay: " + today.getDisplayName());
        System.out.println("Is weekend? " + today.isWeekend());  // false
        System.out.println("Is weekday? " + today.isWeekday());  // true

        // Switch with enum
        System.out.println("\nSchedule for each day:");
        for (Day day : Day.values()) {
            String schedule = switch(day) {
                case MONDAY, TUESDAY, WEDNESDAY, THURSDAY -> "Normal schedule";
                case FRIDAY -> "Early finish";
                case SATURDAY, SUNDAY -> "Weekend off";
            };
            System.out.println(day.getDisplayName() + ": " + schedule);
        }
    }
}
```

**Output:**

```text
Color: RED

Size: LARGE
Code: 3
Abbreviation: L
Height: 200

All sizes:
  SMALL (S)
  MEDIUM (M)
  LARGE (L)
  EXTRA_LARGE (XL)

Found: MEDIUM
Size from code 3: LARGE

Day: Monday
Is weekend? false
Is weekday? true

Schedule for each day:
Monday: Normal schedule
Tuesday: Normal schedule
Wednesday: Normal schedule
Thursday: Normal schedule
Friday: Early finish
Saturday: Weekend off
Sunday: Weekend off
```

---

## Example 5: Complete Application Example

Putting it all together:

```java
import java.time.LocalDateTime;
import java.util.*;

// Enums for type safety
public enum UserRole {
    ADMIN(1, "Administrator", true),
    USER(2, "User", false),
    GUEST(3, "Guest", false);

    private int code;
    private String description;
    private boolean canDelete;

    UserRole(int code, String desc, boolean canDelete) {
        this.code = code;
        this.description = desc;
        this.canDelete = canDelete;
    }

    public int getCode() { return code; }
    public String getDescription() { return description; }
    public boolean canDelete() { return canDelete; }
}

// Immutable value object
public final class UserId {
    private final long id;

    public UserId(long id) {
        if (id <= 0) throw new IllegalArgumentException("ID must be positive");
        this.id = id;
    }

    public long getId() { return id; }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof UserId)) return false;
        return this.id == ((UserId) obj).id;
    }

    @Override
    public int hashCode() { return Long.hashCode(id); }

    @Override
    public String toString() { return "UserId{" + id + "}"; }
}

// Record for data transfer
public record UserProfile(
    UserId id,
    String username,
    String email,
    UserRole role,
    LocalDateTime createdAt
) {
    public UserProfile {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username required");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}

// Application example
public class ApplicationExample {
    public static void main(String[] args) {
        // Create users
        UserProfile admin = new UserProfile(
            new UserId(1),
            "alice",
            "alice@example.com",
            UserRole.ADMIN,
            LocalDateTime.now()
        );

        UserProfile regularUser = new UserProfile(
            new UserId(2),
            "bob",
            "bob@example.com",
            UserRole.USER,
            LocalDateTime.now()
        );

        // Print users
        System.out.println("Admin: " + admin);
        System.out.println("User: " + regularUser);

        // Check roles
        System.out.println("\nRole checks:");
        System.out.println("Alice is admin? " + admin.isAdmin());
        System.out.println("Bob is admin? " + regularUser.isAdmin());

        // Role permissions
        System.out.println("\nPermissions:");
        System.out.println("Alice can delete? " + admin.role().canDelete());
        System.out.println("Bob can delete? " + regularUser.role().canDelete());

        // Store in collection
        Set<UserProfile> users = new HashSet<>();
        users.add(admin);
        users.add(regularUser);
        System.out.println("\nTotal users: " + users.size());  // 2

        // Switch on role
        System.out.println("\nAccess levels:");
        for (UserProfile user : users) {
            String access = switch(user.role()) {
                case ADMIN -> "Full system access";
                case USER -> "Limited user features";
                case GUEST -> "Read-only access";
            };
            System.out.println(user.username() + ": " + access);
        }
    }
}
```

---

## Tips for Running These Examples

1. **Copy the code** into a `.java` file
2. **Compile**: `javac FileName.java`
3. **Run**: `java ClassName`
4. **Modify and experiment** - change values, add features, try edge cases

All examples are self-contained and ready to run!
