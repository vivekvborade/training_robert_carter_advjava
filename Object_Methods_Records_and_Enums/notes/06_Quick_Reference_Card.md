# Quick Reference Card: Java OOP Essentials

## 1-Minute Overview

| Topic             | What                  | Why                            | How                                     |
| ----------------- | --------------------- | ------------------------------ | --------------------------------------- |
| **toString()**    | String representation | Debugging & display            | Override to return meaningful text      |
| **equals()**      | Check equivalence     | Compare objects logically      | Override with field comparison          |
| **hashCode()**    | Integer hash value    | Collections (HashMap, HashSet) | Override whenever you override equals() |
| **Encapsulation** | Hide + control        | Security & validation          | Private fields + public getters/setters |
| **Immutable**     | Can't change          | Thread-safe & safe for maps    | final class, final fields, no setters   |
| **Record**        | Auto-generated class  | Less boilerplate               | Use for simple data holders             |
| **Enum**          | Fixed values          | Type safety                    | Use for predefined constant sets        |

---

## Code Templates

### Template 1: toString()

```java
@Override
public String toString() {
    return "ClassName{" +
           "field1=" + field1 +
           ", field2=" + field2 +
           '}';
}
```

### Template 2: equals() and hashCode()

```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    ClassName other = (ClassName) obj;
    return Objects.equals(this.field1, other.field1) &&
           this.field2 == other.field2;
}

@Override
public int hashCode() {
    return Objects.hash(field1, field2);
}
```

### Template 3: Getter & Setter

```java
private String field;

public String getField() {
    return field;
}

public void setField(String field) {
    if (field != null && !field.isEmpty()) {
        this.field = field;
    } else {
        throw new IllegalArgumentException("Field cannot be empty");
    }
}
```

### Template 4: Immutable Class

```java
public final class ImmutableClass {
    private final String field1;
    private final int field2;

    public ImmutableClass(String field1, int field2) {
        if (field1 == null) throw new IllegalArgumentException("field1 required");
        this.field1 = field1;
        this.field2 = field2;
    }

    public String getField1() { return field1; }
    public int getField2() { return field2; }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof ImmutableClass)) return false;
        ImmutableClass other = (ImmutableClass) obj;
        return Objects.equals(this.field1, other.field1) &&
               this.field2 == other.field2;
    }

    @Override
    public int hashCode() { return Objects.hash(field1, field2); }

    @Override
    public String toString() {
        return "ImmutableClass{field1=" + field1 + ", field2=" + field2 + "}";
    }
}
```

### Template 5: Simple Record

```java
public record RecordName(String field1, int field2) {}

// With validation (compact constructor):
public record RecordName(String field1, int field2) {
    public RecordName {
        if (field1 == null || field1.isEmpty())
            throw new IllegalArgumentException("field1 required");
        if (field2 < 0)
            throw new IllegalArgumentException("field2 must be positive");
    }
}
```

### Template 6: Simple Enum

```java
public enum EnumName {
    VALUE1, VALUE2, VALUE3
}
```

### Template 7: Enum with Fields

```java
public enum EnumName {
    VALUE1("code1"), VALUE2("code2");

    private String code;

    EnumName(String code) {
        this.code = code;
    }

    public String getCode() { return code; }
}
```

### Template 8: Enum with Methods

```java
public enum EnumName {
    VALUE1 { @Override public int getValue() { return 1; } },
    VALUE2 { @Override public int getValue() { return 2; } };

    public abstract int getValue();
}
```

---

## Checklist: Do I Need to Override?

### toString()

- [ ] Will objects be printed or displayed? → Override
- [ ] Need debugging output? → Override
- **Answer**: Override for ALL classes (always!)

### equals()

- [ ] Do I need meaningful comparison? → Override
- [ ] Will objects be used in HashMap/HashSet? → Override
- [ ] Should two objects with same values be equal? → Override
- **Answer**: Override when you need logical comparison

### hashCode()

- [ ] Did I override equals()? → MUST override hashCode()
- [ ] Will objects be used in HashMap/HashSet? → Override
- **Answer**: Override whenever you override equals()

### Encapsulation

- [ ] Do I need validation? → Use encapsulation
- [ ] Should fields be private? → Use encapsulation
- [ ] Need to control access? → Use encapsulation
- **Answer**: Always use encapsulation for public classes

### Immutability

- [ ] Should this object never change? → Make it immutable
- [ ] Will multiple threads access it? → Make it immutable
- [ ] Need to use it as HashMap key? → Make it immutable
- [ ] Is it a value object (coordinates, date, etc.)? → Make it immutable
- **Answer**: Use immutability for data objects

### Record

- [ ] Simple data holder (DTO, value object)? → Use record
- [ ] Need minimal boilerplate? → Use record
- [ ] No complex logic needed? → Use record
- [ ] Java 16+? → Use record
- **Answer**: Use records for simple immutable data

### Enum

- [ ] Fixed set of predefined values? → Use enum
- [ ] Need type safety? → Use enum
- [ ] Options are known at compile time? → Use enum
- **Answer**: Use enums for constants

---

## Common Patterns Quick Reference

### Pattern: Safe equals() check

```java
if (!(obj instanceof ClassName)) return false;
ClassName other = (ClassName) obj;
// Now safe to access ClassName fields
```

### Pattern: Creating collections with enums

```java
Size[] sizes = Size.values();  // Get all enum values
Size s = Size.valueOf("LARGE"); // Get by name

for (Size size : Size.values()) {
    System.out.println(size);
}
```

### Pattern: Immutable list field

```java
private final List<String> items;

public ImmutableClass(List<String> items) {
    this.items = new ArrayList<>(items);  // Defensive copy
}

public List<String> getItems() {
    return Collections.unmodifiableList(new ArrayList<>(items));
}
```

### Pattern: Safe enum conversion

```java
public static Status fromString(String value) {
    if (value == null) return Status.UNKNOWN;
    try {
        return Status.valueOf(value.toUpperCase());
    } catch (IllegalArgumentException e) {
        return Status.UNKNOWN;
    }
}
```

---

## Rules to Remember

### The equals() Contract (MUST maintain)

1. **Reflexive**: `x.equals(x)` → true
2. **Symmetric**: if `x.equals(y)` then `y.equals(x)`
3. **Transitive**: if `x.equals(y)` and `y.equals(z)` then `x.equals(z)`
4. **Consistent**: multiple calls return same result
5. **Null-safe**: `x.equals(null)` → false

### The equals-hashCode Contract (CRITICAL)

- **If two objects are equal, their hash codes must be equal**
- Violation breaks HashMap and HashSet!
- Reverse is OK: equal hashes ≠ equal objects

### Immutable Class Rules

1. Make class `final`
2. Make all fields `private final`
3. No setters
4. Defensive copies for mutable fields
5. Override equals() and hashCode()

### Record Rules

1. All fields are `private final` (automatic)
2. No setters possible (immutable)
3. Getters use field names, not `get` prefix
4. Can add methods and constructors
5. Can't be extended

### Enum Rules

1. Each constant is a separate instance
2. Enum constants are `public static final`
3. Can't create new instances at runtime
4. Can have fields, constructors, methods
5. Use `values()` to get all, `valueOf()` to get by name

---

## Debugging Tips

### Problem: equals() doesn't work right

**Checklist:**

- [ ] Did you override hashCode() too?
- [ ] Check reflexive: `obj.equals(obj)` = true?
- [ ] Check symmetric: `a.equals(b) == b.equals(a)`?
- [ ] Check null: `obj.equals(null)` = false?
- [ ] Are you comparing the right fields?

### Problem: HashMap can't find my object

**Checklist:**

- [ ] Did you override equals()?
- [ ] Did you override hashCode()?
- [ ] Do equals objects have SAME hashCode?
- [ ] Is your object mutable? (Can cause problems!)

### Problem: Encapsulation seems pointless

**Remember:**

- Validation protects data integrity
- Setters let you change implementation
- Private fields allow refactoring
- Control prevents impossible states

### Problem: Can't extend Record or Enum

**Remember:**

- Records are always final (immutable)
- Enums can't be extended (fixed set)
- This is by design, not a limitation

---

## Quick Decision Matrix

**What class should I use?**

```text
Need immutable data?
  Simple (just fields)?        → RECORD
  Complex (methods, logic)?    → IMMUTABLE CLASS

Need fixed constants?          → ENUM

Need flexibility?
  Can change state?            → REGULAR CLASS with Encapsulation
  Read-only after creation?    → IMMUTABLE CLASS

Not sure?                      → Regular class with Encapsulation
```

**Which methods to override?**

```text
All classes?
  toString()                   → YES (always!)

Need comparison?
  equals()                     → YES
  hashCode()                   → YES (with equals!)

Need just toString?            → That's enough!
```

---

## Example One-Liners

### Create a simple record

```java
public record Point(int x, int y) {}
Point p = new Point(10, 20);
```

### Create a simple enum

```java
public enum Color { RED, GREEN, BLUE }
Color c = Color.RED;
```

### Create immutable value

```java
public final class Value {
    private final int amount;
    public Value(int amount) { this.amount = amount; }
    public int getAmount() { return amount; }
}
```

### Add validation

```java
public record Person(String name, int age) {
    public Person { if (age < 0) throw new IllegalArgumentException(); }
}
```

### Use in switch

```java
switch(status) {
    case ACTIVE -> System.out.println("Active");
    case INACTIVE -> System.out.println("Inactive");
}
```

---

## Resources Summary

| Topic                      | File                                 | Focus                               |
| -------------------------- | ------------------------------------ | ----------------------------------- |
| toString, equals, hashCode | 01_Object_Class_Methods.md           | Contracts & implementations         |
| Encapsulation & Immutable  | 02_Encapsulation_and_Immutability.md | Getters/setters, immutable patterns |
| Records                    | 03_Records.md                        | Boilerplate reduction, validation   |
| Enums                      | 04_Enums.md                          | Type safety, switch statements      |
| Study Guide                | 05_Complete_Study_Guide.md           | Patterns, examples, exercises       |

---

## Practice Checklist

- [ ] Can explain equals contract (reflexive, symmetric, transitive)
- [ ] Know why hashCode must be overridden with equals
- [ ] Can write a proper toString() implementation
- [ ] Understand difference between mutable and immutable
- [ ] Can create an immutable class with defensive copies
- [ ] Know when to use Records instead of classes
- [ ] Can write enum with fields and methods
- [ ] Understand values() and valueOf()
- [ ] Can use enum in switch statement
- [ ] Know the difference between == and equals()

If you can check all boxes, you've mastered the basics!
