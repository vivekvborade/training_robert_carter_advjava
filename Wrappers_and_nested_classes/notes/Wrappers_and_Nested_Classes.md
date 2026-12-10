# Wrappers and Nested Classes - Complete Beginner's Guide

## Table of Contents

1. [Wrapper Classes](#wrapper-classes)
2. [Converting Between Primitives, Wrappers, and Strings](#converting-between-primitives-wrappers-and-strings)
3. [Autoboxing and Unboxing](#autoboxing-and-unboxing)
4. [The Integer Cache](#the-integer-cache)
5. [Nested Classes](#nested-classes)
6. [Using `var` Correctly](#using-var-correctly)

---

## Wrapper Classes

### What Are Wrapper Classes?

**Wrapper classes** are objects that "wrap" primitive data types (like `int`, `double`, `boolean`) into objects. They allow primitives to be used where objects are required.

### Why Do We Need Them?

Java has 8 primitive types, but sometimes we need to treat them as objects:

- Collections like `ArrayList` only store objects, not primitives
- APIs may require object parameters
- We need to perform operations that only objects can do (like null handling)

### The Wrapper Classes

Here are Java's eight primitive types and their corresponding wrapper classes:

| Primitive Type | Wrapper Class |
| -------------- | ------------- |
| `byte`         | `Byte`        |
| `short`        | `Short`       |
| `int`          | `Integer`     |
| `long`         | `Long`        |
| `float`        | `Float`       |
| `double`       | `Double`      |
| `boolean`      | `Boolean`     |
| `char`         | `Character`   |

### Example: Why Wrappers Matter

```java
// ❌ This doesn't work - ArrayList requires objects
ArrayList<int> numbers = new ArrayList<>();  // COMPILE ERROR

// ✅ This works - Integer is an object wrapper for int
ArrayList<Integer> numbers = new ArrayList<>();
numbers.add(5);
numbers.add(10);
```

---

## Converting Between Primitives, Wrappers, and Strings

### 1. Primitive to Wrapper (Boxing)

**Manual Boxing** - Creating a wrapper object from a primitive:

```java
// Using the wrapper class constructor
Integer wrapperInt = new Integer(42);
Double wrapperDouble = new Double(3.14);
Boolean wrapperBool = new Boolean(true);
```

> ⚠️ **Note:** Constructor approach is deprecated. Use factory methods instead.

**Modern Approach** - Using `valueOf()`:

```java
Integer wrapperInt = Integer.valueOf(42);
Double wrapperDouble = Double.valueOf(3.14);
Boolean wrapperBool = Boolean.valueOf(true);
Long wrapperLong = Long.valueOf(999999L);
```

### 2. Wrapper to Primitive (Unboxing)

**Using `xxxValue()` methods:**

```java
Integer wrapperInt = Integer.valueOf(42);
int primitive = wrapperInt.intValue();      // Returns: 42

Double wrapperDouble = Double.valueOf(3.14);
double primitive = wrapperDouble.doubleValue();  // Returns: 3.14

Boolean wrapperBool = Boolean.valueOf(true);
boolean primitive = wrapperBool.booleanValue();  // Returns: true
```

### 3. String to Primitive

**Parsing Strings to Primitives:**

```java
// Convert String to int
String strNumber = "42";
int intValue = Integer.parseInt(strNumber);        // Returns: 42

// Convert String to double
String strDouble = "3.14";
double doubleValue = Double.parseDouble(strDouble); // Returns: 3.14

// Convert String to boolean
String strBool = "true";
boolean boolValue = Boolean.parseBoolean(strBool);  // Returns: true
```

### 4. String to Wrapper

```java
// Using valueOf() methods
Integer wrapperInt = Integer.valueOf("42");        // Returns: Integer object with value 42
Double wrapperDouble = Double.valueOf("3.14");     // Returns: Double object with value 3.14
Boolean wrapperBool = Boolean.valueOf("true");     // Returns: Boolean object with value true
```

### 5. Wrapper to String

```java
// Using toString() method
Integer wrapperInt = Integer.valueOf(42);
String strInt = wrapperInt.toString();              // Returns: "42"

// Using String.valueOf()
String strInt2 = String.valueOf(42);                // Returns: "42"

// Using concatenation (implicit conversion)
String strInt3 = "" + 42;                           // Returns: "42"
```

### 6. Primitive to String

```java
// Using String.valueOf()
int primitive = 42;
String str = String.valueOf(primitive);            // Returns: "42"

// Using concatenation
String str2 = "" + primitive;                       // Returns: "42"

// Using Integer.toString() for int specifically
String str3 = Integer.toString(primitive);         // Returns: "42"
```

### Complete Conversion Reference Table

```java
// PRIMITIVE → WRAPPER
int prim = 42;
Integer wrapper = Integer.valueOf(prim);           // ✅

// WRAPPER → PRIMITIVE
Integer wrapper = Integer.valueOf(42);
int prim = wrapper.intValue();                      // ✅

// STRING → PRIMITIVE
String str = "42";
int prim = Integer.parseInt(str);                   // ✅

// STRING → WRAPPER
String str = "42";
Integer wrapper = Integer.valueOf(str);             // ✅

// WRAPPER → STRING
Integer wrapper = Integer.valueOf(42);
String str = wrapper.toString();                    // ✅

// PRIMITIVE → STRING
int prim = 42;
String str = String.valueOf(prim);                  // ✅
```

### Safe Conversion: Handling Errors

When converting strings to numbers, things can go wrong. Always handle `NumberFormatException`:

```java
String userInput = "not-a-number";

try {
    int number = Integer.parseInt(userInput);
    System.out.println("Parsed: " + number);
} catch (NumberFormatException e) {
    System.out.println("Error: Invalid number format");
}
```

---

## Autoboxing and Unboxing

### What is Autoboxing?

**Autoboxing** is the automatic conversion of a primitive type to its wrapper class. The Java compiler does this for you!

### Autoboxing Example

```java
// Without autoboxing (what used to happen)
int primitive = 42;
Integer wrapper = Integer.valueOf(primitive);  // Manual

// With autoboxing (modern Java - automatic)
int primitive = 42;
Integer wrapper = primitive;  // ✅ Java automatically converts!
```

### What is Unboxing?

**Unboxing** is the automatic conversion of a wrapper object to its primitive type.

```java
// Without unboxing (what used to happen)
Integer wrapper = Integer.valueOf(42);
int primitive = wrapper.intValue();  // Manual

// With unboxing (modern Java - automatic)
Integer wrapper = Integer.valueOf(42);
int primitive = wrapper;  // ✅ Java automatically converts!
```

### Autoboxing in Collections

Autoboxing is especially useful with collections:

```java
ArrayList<Integer> numbers = new ArrayList<>();

// Without autoboxing (old way)
numbers.add(Integer.valueOf(5));
numbers.add(Integer.valueOf(10));

// With autoboxing (modern way - much cleaner!)
numbers.add(5);           // ✅ Automatic boxing
numbers.add(10);          // ✅ Automatic boxing

// Autoboxing on retrieval
for (Integer num : numbers) {
    int primitive = num;  // ✅ Automatic unboxing
    System.out.println(primitive);
}
```

### Autoboxing in Method Calls

```java
public void printNumber(Integer num) {
    System.out.println("Number: " + num);
}

// Without autoboxing (old way)
printNumber(Integer.valueOf(42));

// With autoboxing (modern way)
int myInt = 42;
printNumber(myInt);  // ✅ Automatically boxed
```

### Be Careful: Null Pointer Exceptions

A common pitfall with autoboxing is unboxing `null`:

```java
Integer wrapper = null;
int primitive = wrapper;  // ❌ NullPointerException!

// Better approach: check for null
Integer wrapper = null;
if (wrapper != null) {
    int primitive = wrapper;  // ✅ Safe
}

// Or use Optional (more modern)
Optional<Integer> wrapper = Optional.empty();
int primitive = wrapper.orElse(0);  // ✅ Safe, default to 0
```

---

## The Integer Cache

### What is the Integer Cache?

The **Integer Cache** is a performance optimization in Java. For efficiency, wrapper objects for small integers are cached (pre-created and reused).

### How It Works

By default, Java caches Integer objects for values from `-128` to `127`. This means:

```java
Integer a = Integer.valueOf(100);
Integer b = Integer.valueOf(100);

a == b;  // ✅ true (same cached object)
```

### Why This Matters

```java
// Within cache range (-128 to 127)
Integer a = Integer.valueOf(50);
Integer b = Integer.valueOf(50);
System.out.println(a == b);  // ✅ true (same object in cache)

// Outside cache range
Integer a = Integer.valueOf(500);
Integer b = Integer.valueOf(500);
System.out.println(a == b);  // ❌ false (different objects)

// BUT: equals() works for both
System.out.println(a.equals(b));  // ✅ true (same value)
```

### Key Points About the Cache

| Range                       | Cached? | Example                                     |
| --------------------------- | ------- | ------------------------------------------- |
| `-128` to `127`             | ✅ Yes  | `Integer.valueOf(50)` returns cached object |
| Below `-128` or above `127` | ❌ No   | `Integer.valueOf(500)` creates new object   |

### Best Practice: Use `equals()` Not `==`

```java
Integer a = Integer.valueOf(500);
Integer b = Integer.valueOf(500);

a == b;        // ❌ false (unreliable for objects)
a.equals(b);   // ✅ true (reliable)
```

### Autoboxing and the Cache

Autoboxing uses `valueOf()` internally, so it respects the cache:

```java
Integer a = 50;      // Uses cache (within -128 to 127)
Integer b = 50;
a == b;              // ✅ true

Integer x = 500;     // No cache (outside range)
Integer y = 500;
x == y;              // ❌ false
```

---

## Nested Classes

### What Are Nested Classes?

A **nested class** is a class defined inside another class. The outer class is called the **enclosing class**.

```java
public class OuterClass {
    // Nested class lives inside OuterClass
    public class InnerClass {
        // ...
    }
}
```

### Why Use Nested Classes?

- **Organization**: Group related classes together
- **Encapsulation**: Inner classes can access the outer class's members
- **Readability**: Shows that a class is closely related to another
- **Access Control**: Inner classes can be private to hide implementation details

### Types of Nested Classes

There are four types of nested classes:

1. **Static Nested Class**
2. **Inner Class (Non-Static Nested Class)**
3. **Local Inner Class**
4. **Anonymous Inner Class**

---

### 1. Static Nested Class

A static nested class is like a regular class, except it's defined inside another class and doesn't need an instance of the outer class.

**Key Characteristics:**

- Uses `static` keyword
- Cannot access non-static members of outer class
- Can be accessed without an outer class instance
- Has its own static members

**Example:**

```java
public class OuterClass {
    private static String outerStatic = "I'm static";
    private String outerInstance = "I'm an instance member";

    public static class StaticNestedClass {
        public void display() {
            System.out.println(outerStatic);           // ✅ Can access
            // System.out.println(outerInstance);      // ❌ Cannot access
        }
    }
}

// Usage - no outer class instance needed
OuterClass.StaticNestedClass nested = new OuterClass.StaticNestedClass();
nested.display();
```

**When to Use:**

- When the nested class doesn't need access to outer class instance
- When you want to logically group related classes
- When you want to hide the class from other packages

---

### 2. Inner Class (Non-Static Nested Class)

An inner class is a non-static class defined inside another class. It has special access to the outer class's members.

**Key Characteristics:**

- No `static` keyword
- Can access ALL members of outer class (even private ones)
- Needs an instance of outer class to exist
- Each instance of inner class is tied to an instance of outer class

**Example:**

```java
public class OuterClass {
    private String outerField = "I'm private";

    public class InnerClass {
        private String innerField = "I'm an inner member";

        public void display() {
            System.out.println(outerField);  // ✅ Can access private!
            System.out.println(innerField);
        }
    }
}

// Usage - outer class instance required
OuterClass outer = new OuterClass();
OuterClass.InnerClass inner = outer.new InnerClass();
inner.display();
```

**When to Use:**

- When the nested class needs access to outer class's instance members
- When you want tight coupling between outer and inner class
- When you want to reference back to the outer class instance

**Accessing Outer Class from Inner Class:**

```java
public class OuterClass {
    private String outerField = "Hello";

    public class InnerClass {
        public void displayOuter() {
            // Use OuterClass.this to access the outer instance
            System.out.println(OuterClass.this.outerField);
        }
    }
}
```

---

### 3. Local Inner Class

A local inner class is defined inside a method and has access to that method's local variables (if they're `final` or effectively final).

**Key Characteristics:**

- Defined inside a method
- Can only be used within that method
- Can access method's final/effectively final local variables
- Very limited scope

**Example:**

```java
public class OuterClass {
    public void myMethod() {
        final int localValue = 42;  // Must be final or effectively final

        // Local inner class defined in method
        class LocalInnerClass {
            public void display() {
                System.out.println("Local value: " + localValue);
            }
        }

        // Create and use it
        LocalInnerClass local = new LocalInnerClass();
        local.display();
    }
}

// Usage
OuterClass outer = new OuterClass();
outer.myMethod();  // "Local value: 42"
```

**When to Use:**

- When you need a class for a specific task within a method
- When the class is too specialized to be a top-level class
- Rarely used in practice

---

### 4. Anonymous Inner Class

An anonymous inner class is an inner class without a name. It's typically used for one-time implementations, like event handlers or callbacks.

**Key Characteristics:**

- No class name
- Defined and instantiated in one place
- Often implements an interface or extends a class
- Limited to single use

**Example:**

```java
interface Greeting {
    void greet();
}

public class Main {
    public static void main(String[] args) {
        // Anonymous inner class implementing an interface
        Greeting greeting = new Greeting() {
            @Override
            public void greet() {
                System.out.println("Hello from anonymous class!");
            }
        };

        greeting.greet();
    }
}
```

### Modern Alternative: Lambda Expressions

Anonymous inner classes are often replaced by lambda expressions (simpler syntax):

```java
// Old way with anonymous inner class
Greeting greeting = new Greeting() {
    @Override
    public void greet() {
        System.out.println("Hello!");
    }
};

// Modern way with lambda
Greeting greeting = () -> System.out.println("Hello!");
greeting.greet();
```

**When to Use:**

- Implementing simple interfaces (consider lambdas first!)
- Event listeners in GUI programming
- One-off implementations
- Callback functions

---

### Comparison: Choosing the Right Nested Class

| Type              | Static? | Needs Outer Instance? | Accesses Instance Members? | Scope         | Use Case                          |
| ----------------- | ------- | --------------------- | -------------------------- | ------------- | --------------------------------- |
| **Static Nested** | ✅ Yes  | ❌ No                 | ❌ No                      | Package       | Utility classes, logical grouping |
| **Inner Class**   | ❌ No   | ✅ Yes                | ✅ Yes                     | Instance tied | Tight coupling, member access     |
| **Local Inner**   | ❌ No   | ✅ Yes                | ✅ Yes                     | Method only   | Method-specific logic             |
| **Anonymous**     | ❌ No   | ✅ Yes                | ✅ Yes                     | Single use    | Listeners, callbacks, lambdas     |

**Decision Tree:**

```text
Does the nested class need access to outer class's instance members?
│
├─ NO  → Use STATIC NESTED CLASS
│        (simpler, doesn't need outer instance)
│
└─ YES → Does it only need to exist within a single method?
         │
         ├─ YES  → Use LOCAL INNER CLASS
         │
         └─ NO   → Is it a one-time implementation (interface/listener)?
                   │
                   ├─ YES  → Use ANONYMOUS INNER CLASS or LAMBDA
                   │
                   └─ NO   → Use INNER CLASS
```

---

### Complete Nested Class Example

```java
public class Database {
    private String connectionString = "localhost:5432";

    // 1. Static Nested Class - doesn't need outer instance
    public static class ConnectionConfig {
        public String getDefaultPort() {
            return "5432";
        }
    }

    // 2. Inner Class - needs outer instance, accesses members
    public class Query {
        public void displayConnection() {
            System.out.println("Connected to: " + connectionString);
        }
    }

    // 3. Method with local inner class
    public void performQuery() {
        final String query = "SELECT * FROM users";

        class QueryExecutor {
            void execute() {
                System.out.println("Executing: " + query);
            }
        }

        new QueryExecutor().execute();
    }
}

// Usage
Database db = new Database();
db.performQuery();

Database.ConnectionConfig config = new Database.ConnectionConfig();
Database.Query query = db.new Query();
query.displayConnection();
```

---

## Using `var` Correctly

### What is `var`?

**`var`** is a local variable type inference keyword (introduced in Java 10). It tells Java to infer the type of a local variable based on what's assigned to it.

### Basic Usage

```java
// Without var - explicit type
int age = 25;
String name = "Alice";
ArrayList<String> fruits = new ArrayList<>();

// With var - type inferred
var age = 25;              // ✅ Inferred as int
var name = "Alice";        // ✅ Inferred as String
var fruits = new ArrayList<String>();  // ✅ Inferred as ArrayList<String>
```

### Where `var` Can Be Used

**✅ ALLOWED:**

```java
// Local variables
var x = 10;

// Enhanced for loop
var list = Arrays.asList(1, 2, 3);
for (var item : list) {
    System.out.println(item);
}

// Try-with-resources
try (var reader = new FileReader("file.txt")) {
    // ...
}

// Lambda parameter (Java 11+)
(var x, var y) -> x + y
```

**❌ NOT ALLOWED:**

```java
// Class fields - must have explicit type
public class MyClass {
    var field = 10;  // ❌ Compile error
}

// Method parameters
public void myMethod(var x) {  // ❌ Compile error
    // ...
}

// Method return types
public var getValue() {  // ❌ Compile error
    return 42;
}

// Without initialization
var x;  // ❌ Compile error (can't infer type)
```

### Best Practices for `var`

#### ✅ DO Use `var` When

1. **The type is obvious from context:**

```java
var message = "Hello";     // ✅ Clearly a String
var count = 10;            // ✅ Clearly an int
```

1. **The right-hand side is a constructor with explicit type parameters:**

```java
var list = new ArrayList<String>();     // ✅ Type is clear
var map = new HashMap<String, Integer>(); // ✅ Type is clear
```

1. **The variable name is descriptive:**

```java
var firstName = "Alice";     // ✅ Name makes type obvious
var numberOfUsers = 100;     // ✅ Name makes type obvious
```

1. **In enhanced for loops:**

```java
var userList = getUsers();
for (var user : userList) {  // ✅ Clear and concise
    System.out.println(user.getName());
}
```

#### ❌ DON'T Use `var` When

1. **The type is not immediately obvious:**

```java
// ❌ Bad - what is result?
var result = calculateSomething();

// ✅ Good - explicit type
Integer result = calculateSomething();
```

1. **Using null as initialization:**

```java
// ❌ Bad - type is unknown
var value = null;

// ✅ Good - explicit type
String value = null;
```

1. **Complex or unclear assignments:**

```java
// ❌ Bad - requires reading implementation
var data = getComplexData();

// ✅ Good - explicit type
CustomerRecord data = getComplexData();
```

1. **When communicating intent is important:**

```java
// ❌ Bad - doesn't show intent
var status = getStatus();

// ✅ Good - shows what you expect
OrderStatus status = getStatus();
```

### Real-World Examples

### Example 1: Reading a File

```java
// Without var
try (BufferedReader reader = new BufferedReader(new FileReader("file.txt"))) {
    String line;
    while ((line = reader.readLine()) != null) {
        System.out.println(line);
    }
}

// With var
try (var reader = new BufferedReader(new FileReader("file.txt"))) {
    String line;
    while ((line = reader.readLine()) != null) {
        System.out.println(line);
    }
}
```

### Example 2: Working with Collections

```java
// Without var
ArrayList<User> users = new ArrayList<>();
users.add(new User("Alice"));
users.add(new User("Bob"));

for (User user : users) {
    System.out.println(user.getName());
}

// With var
var users = new ArrayList<User>();
users.add(new User("Alice"));
users.add(new User("Bob"));

for (var user : users) {
    System.out.println(user.getName());
}
```

### Example 3: Know When NOT to Use `var`

```java
// Don't do this - type is hidden
var config = loadConfiguration();

// Do this instead - type is clear
ApplicationConfig config = loadConfiguration();
```

### var and Method Calls

```java
public class Person {
    public String getName() {
        return "Alice";
    }
}

Person person = new Person();

// Good use of var - name makes intent clear
var name = person.getName();  // ✅ Clearly a String

// Bad use of var - method name doesn't clarify type
var result = person.complexMethod();  // ❌ What type is this?
```

### Rules Summary

| Scenario                         | Use `var`? | Example                               |
| -------------------------------- | ---------- | ------------------------------------- |
| Local variable with obvious type | ✅ Yes     | `var message = "Hello";`              |
| Constructor with generic types   | ✅ Yes     | `var list = new ArrayList<String>();` |
| Enhanced for loop                | ✅ Yes     | `for (var item : items)`              |
| Return type unclear              | ❌ No      | Need explicit type                    |
| Method parameters                | ❌ No      | Not allowed                           |
| Class fields                     | ❌ No      | Not allowed                           |
| Assigned null                    | ❌ No      | Need explicit type                    |

---

## Summary Checklist

### Wrapper Classes and Conversions

- [ ] I understand what wrapper classes are and why they exist
- [ ] I can convert between primitives, wrappers, and strings safely
- [ ] I know the difference between `Integer.parseInt()` and `Integer.valueOf()`
- [ ] I handle `NumberFormatException` when parsing strings

### Autoboxing and Unboxing Summary

- [ ] I understand autoboxing (automatic primitive → wrapper)
- [ ] I understand unboxing (automatic wrapper → primitive)
- [ ] I watch out for `NullPointerException` when unboxing null values
- [ ] I use wrapper classes with collections correctly

### Integer Cache

- [ ] I know that integers from -128 to 127 are cached
- [ ] I use `equals()` instead of `==` to compare wrapper objects
- [ ] I understand why cache matters for performance

### Nested Classes Summary

- [ ] I know the four types of nested classes
- [ ] I use static nested classes when inner class doesn't need outer instance
- [ ] I use inner classes for tight coupling with outer class
- [ ] I know when to use anonymous inner classes or lambdas

### Using `var`

- [ ] I use `var` only for local variables
- [ ] I use `var` when the type is obvious
- [ ] I avoid `var` when it hides the actual type
- [ ] I know `var` is not allowed for method parameters, return types, or fields

---

## Practice Exercises

### Exercise 1: Conversion Practice

Write a program that:

1. Accepts a string from user input
2. Safely converts it to an Integer wrapper
3. Unboxes it to a primitive int
4. Performs calculations
5. Converts back to string for display

### Exercise 2: Collection with Autoboxing

Create a program that uses an `ArrayList<Integer>` with autoboxing to:

1. Add primitives directly (no manual boxing)
2. Retrieve and use them (automatic unboxing)
3. Handle null values safely

### Exercise 3: Nested Classes

Create an `Employee` class with:

1. A static nested class `Salary` for salary information
2. An inner class `WorkExperience` that accesses employee details
3. Use both appropriately in a main method

### Exercise 4: `var` Refactoring

Take existing code with explicit types and determine where `var` can be appropriately used while keeping the code readable.

---

**Happy Learning!** Master these concepts, and you'll have a solid foundation for working with Java's type system and advanced class structures.
