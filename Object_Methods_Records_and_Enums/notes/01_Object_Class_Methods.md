# Object Class Methods: toString(), equals(), and hashCode()

## Introduction

In Java, every class inherits from the `Object` class, whether explicitly or implicitly. This base class provides several important methods that you can override to customize how your objects behave. Three of the most critical methods are `toString()`, `equals()`, and `hashCode()`. Understanding how these work together is essential for writing robust Java code.

## The Object Class Hierarchy

```text
Object (java.lang.Object)
  ↑
  ├─ Your Custom Class (like Person, Student, etc.)
  ├─ String, Integer, etc.
  └─ ... all other Java classes
```

Every class in Java is a subclass of `Object`, which means all classes inherit these methods by default.

---

## 1. The toString() Method

### What It Does

`toString()` returns a **String representation** of your object. It's called automatically whenever you print an object or convert it to a string.

### Default Implementation (from Object)

### Default equals() Implementation (from Object)

```java
public String toString() {
    return getClass().getName() + "@" + Integer.toHexString(hashCode());
}
```

**Example of default output:**

```text
Person@4f3f5b24
```

This is not very helpful! It just shows the class name and a memory address.

### Why Override It?

Overriding `toString()` makes your objects printable in a human-readable format, making debugging much easier.

### How to Override

```java
public class Person {
    private String name;
    private int age;
    private String email;

    public Person(String name, int age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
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
Person person = new Person("Alice", 25, "alice@email.com");
System.out.println(person);  // Person{name='Alice', age=25, email='alice@email.com'}

// It's called automatically in many contexts:
String description = "Person info: " + person;  // Calls toString() automatically
System.out.printf("Person is: %s%n", person);   // Calls toString() automatically
```

### Tips for toString()

- Include the most important fields that identify the object
- Use a readable format (the `ClassName{field1=value1, field2=value2}` pattern is common)
- If the object contains other objects, their `toString()` methods will be called too
- Don't include sensitive information (like passwords) in production code
- Keep it concise; not every field needs to be included

---

## 2. The equals() Method

### What equals() Does

`equals()` compares two objects to determine if they are **logically equivalent**. It's used by the `==` operator's object counterpart and by collections.

### Object's Default equals() Implementation

```java
public boolean equals(Object obj) {
    return this == obj;  // Just compares memory addresses!
}
```

This compares **object identity** (whether they're the same object in memory), not **equality** (whether they have the same values).

### Why Override equals()?

```java
Person alice1 = new Person("Alice", 25, "alice@email.com");
Person alice2 = new Person("Alice", 25, "alice@email.com");

System.out.println(alice1 == alice2);        // false (different objects in memory)
System.out.println(alice1.equals(alice2));   // false (default: compares memory address)
```

Both alice1 and alice2 represent the same person, but without overriding `equals()`, Java says they're not equal!

### How to Override equals()

```java
@Override
public boolean equals(Object obj) {
    // 1. Check if comparing to the same object (optimization)
    if (this == obj) {
        return true;
    }

    // 2. Check if obj is null
    if (obj == null) {
        return false;
    }

    // 3. Check if obj is the correct type
    if (getClass() != obj.getClass()) {
        return false;
    }

    // 4. Cast and compare fields
    Person other = (Person) obj;
    return this.name.equals(other.name) &&
           this.age == other.age &&
           this.email.equals(other.email);
}
```

**Now it works:**

```java
Person alice1 = new Person("Alice", 25, "alice@email.com");
Person alice2 = new Person("Alice", 25, "alice@email.com");

System.out.println(alice1.equals(alice2));   // true!
```

### The Contract of equals()

When you override `equals()`, you must maintain these properties:

1. **Reflexive**: `x.equals(x)` is always `true`

   ```java
   alice1.equals(alice1);  // Must be true
   ```

2. **Symmetric**: If `x.equals(y)` is `true`, then `y.equals(x)` must be `true`

   ```java
   if (alice1.equals(alice2)) {
       assert alice2.equals(alice1);  // Must also be true
   }
   ```

3. **Transitive**: If `x.equals(y)` and `y.equals(z)`, then `x.equals(z)` must be `true`

   ```java
   if (alice1.equals(alice2) && alice2.equals(alice3)) {
       assert alice1.equals(alice3);  // Must also be true
   }
   ```

4. **Consistent**: Multiple calls to `x.equals(y)` should return the same result (if the objects don't change)

   ```java
   boolean result1 = alice1.equals(alice2);
   boolean result2 = alice1.equals(alice2);
   assert result1 == result2;  // Must be the same
   ```

5. **Null handling**: `x.equals(null)` should always return `false`

   ```java
   alice1.equals(null);  // Must be false
   ```

---

## 3. The hashCode() Method

### What hashCode() Does

`hashCode()` returns an **integer hash value** that represents the object. Objects that are equal according to `equals()` must have the same hash code.

### Default Implementation of hashCode() (from Object)

The default returns a hash based on the object's memory address. This is unique but changes between program runs.

### Why Override hashCode()?

Hash codes are essential for collections like `HashMap`, `HashSet`, and `Hashtable`. Without proper hash codes, these collections don't work correctly.

```java
Set<Person> uniquePeople = new HashSet<>();
uniquePeople.add(alice1);
uniquePeople.add(alice2);

System.out.println(uniquePeople.size());  // Should be 1, but might be 2!
```

If you override `equals()` without overriding `hashCode()`, the HashSet treats alice1 and alice2 as different people!

### How to Override hashCode()

```java
@Override
public int hashCode() {
    return Objects.hash(name, age, email);
}
```

The `Objects.hash()` method is a utility that combines the hash codes of multiple fields.

**Manual approach (if you want more control):**

```java
@Override
public int hashCode() {
    int result = 17;  // Start with a prime number
    result = 31 * result + name.hashCode();     // Prime multiplier
    result = 31 * result + age;
    result = 31 * result + email.hashCode();
    return result;
}
```

**Modern approach (Java 7+):**

```java
@Override
public int hashCode() {
    return Objects.hash(name, age, email);
}
```

---

## The Contract Between equals() and hashCode()

This is **critical**: when you override `equals()`, you **must** override `hashCode()` to maintain this contract:

**If two objects are equal according to `equals()`, they must have the same hash code.**

```java
Person alice1 = new Person("Alice", 25, "alice@email.com");
Person alice2 = new Person("Alice", 25, "alice@email.com");

if (alice1.equals(alice2)) {
    // This MUST be true:
    assert alice1.hashCode() == alice2.hashCode();
}
```

The reverse is **not** required: two objects with the same hash code might not be equal (this is called a "collision" and is acceptable).

### Why This Matters

```java
// Without proper hashCode():
Map<Person, String> map = new HashMap<>();
map.put(alice1, "Student");
System.out.println(map.get(alice2));  // null! But it should be "Student"

// With proper hashCode():
// Now it correctly finds alice2 as the same key as alice1
System.out.println(map.get(alice2));  // "Student"
```

---

## Complete Example

```java
import java.util.Objects;

public class Person {
    private String name;
    private int age;
    private String email;

    public Person(String name, int age, String email) {
        this.name = name;
        this.age = age;
        this.email = email;
    }

    @Override
    public String toString() {
        return "Person{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", email='" + email + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null) return false;
        if (getClass() != obj.getClass()) return false;

        Person other = (Person) obj;
        return this.name.equals(other.name) &&
               this.age == other.age &&
               this.email.equals(other.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, age, email);
    }
}
```

**Testing:**

```java
public static void main(String[] args) {
    Person alice1 = new Person("Alice", 25, "alice@email.com");
    Person alice2 = new Person("Alice", 25, "alice@email.com");
    Person bob = new Person("Bob", 30, "bob@email.com");

    // toString()
    System.out.println(alice1);  // Person{name='Alice', age=25, email='alice@email.com'}

    // equals()
    System.out.println(alice1.equals(alice2));  // true
    System.out.println(alice1.equals(bob));     // false
    System.out.println(alice1.equals(null));    // false

    // hashCode()
    System.out.println(alice1.hashCode() == alice2.hashCode());  // true
    System.out.println(alice1.hashCode() == bob.hashCode());     // false (usually)

    // Works with HashSet
    Set<Person> people = new HashSet<>();
    people.add(alice1);
    people.add(alice2);  // Not added, it's equal to alice1
    people.add(bob);
    System.out.println(people.size());  // 2

    // Works with HashMap
    Map<Person, String> roles = new HashMap<>();
    roles.put(alice1, "Student");
    System.out.println(roles.get(alice2));  // "Student" (found it!)
}
```

---

## Key Takeaways

| Method       | Purpose                           | When to Override                    |
| ------------ | --------------------------------- | ----------------------------------- |
| `toString()` | String representation for display | Always, for readability             |
| `equals()`   | Check logical equivalence         | When you need meaningful comparison |
| `hashCode()` | Integer hash value                | Whenever you override `equals()`    |

- **Always override all three together** if you override any of them
- Use IDE shortcuts: most IDEs can auto-generate these methods
- Remember the contract: equal objects must have equal hash codes
- These methods are fundamental to how Java collections workcodes
- These methods are fundamental to how Java collections work
