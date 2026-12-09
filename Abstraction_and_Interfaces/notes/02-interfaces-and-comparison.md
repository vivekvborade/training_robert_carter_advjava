# Interfaces and Abstract Classes Compared

This companion to [Abstraction and Abstract Classes](01-abstraction-and-abstract-classes.md) explains Java interfaces, their method types, multiple-interface implementation, and how interfaces compare with abstract classes.

## 1. What is an interface?

An **interface** is a named contract: it describes operations that a class promises to provide. It is useful when different kinds of classes can do the same thing, even if they are not part of the same class family.

For example, a `Report` and a `Photo` might be unrelated kinds of objects, but both could be printable:

```java
interface Printable {
    void print();
}

class Report implements Printable {
    @Override
    public void print() {
        System.out.println("Printing report");
    }
}

class Photo implements Printable {
    @Override
    public void print() {
        System.out.println("Printing photo");
    }
}
```

Code can use the contract without needing to know which implementing class it received:

```java
static void printItem(Printable item) {
    item.print();
}
```

Both `Report` and `Photo` can be passed to `printItem`. This is polymorphism through an interface.

An interface is not constructed with `new Printable()`. A concrete class implements it; an interface can also extend another interface.

## 2. Implementing multiple interfaces

A Java class may extend only one class, but it may implement multiple interfaces:

```java
interface Printable {
    void print();
}

interface Shareable {
    String shareLink();
}

class Document implements Printable, Shareable {
    @Override
    public void print() {
        System.out.println("Printing document");
    }

    @Override
    public String shareLink() {
        return "https://example.test/document";
    }
}
```

This lets a class promise several independent capabilities without pretending that those capabilities are its class ancestry.

If a class implements an interface but does not implement every required abstract method, the class itself must be declared `abstract`.

## 3. Interface method types

Java interfaces can contain abstract, default, static, and private methods. The version notes below refer to standard Java releases: default and static interface methods arrived in Java 8; private interface methods arrived in Java 9.

### Abstract methods

An ordinary method declaration in an interface is abstract by default:

```java
interface Drawable {
    void draw();
}
```

This is effectively `public abstract void draw();`. Implementations must provide a public method, because interface abstract methods are public.

### Default methods

A **default method** has an implementation and is inherited by implementing classes unless they override it:

```java
interface Greetable {
    default String greeting() {
        return "Hello";
    }
}

class Greeter implements Greetable {
    // Inherits greeting(); an override is optional.
}
```

Default methods allow an interface to add reusable behavior while retaining compatibility for existing implementors. They are instance methods and can call other accessible instance methods on `this`.

If a class inherits conflicting default methods from unrelated interfaces, it must resolve the conflict by overriding the method:

```java
interface A {
    default String label() {
        return "A";
    }
}

interface B {
    default String label() {
        return "B";
    }
}

class Item implements A, B {
    @Override
    public String label() {
        return A.super.label() + " and " + B.super.label();
    }
}
```

Conflict-resolution reminders:

1. A concrete method inherited from a superclass takes priority over an interface default method.
2. If one interface is more specific because it extends the other, its override is preferred.
3. If two unrelated interfaces provide the same default signature, the class must override and resolve it.

### Static methods

A **static interface method** belongs to the interface itself:

```java
interface Temperature {
    static double celsiusToFahrenheit(double celsius) {
        return celsius * 9.0 / 5.0 + 32.0;
    }
}

double fahrenheit = Temperature.celsiusToFahrenheit(20);
```

Call it using the interface name. Interface static methods are not inherited as instance methods by implementing classes, and they are not overridden polymorphically.

### Private methods

Since Java 9, an interface can define private helper methods. These help avoid duplicating code inside its own default or static methods:

```java
interface MessageFormatter {
    default String formatForUser(String message) {
        return normalize(message);
    }

    static String formatForLog(String message) {
        return normalize(message);
    }

    private static String normalize(String message) {
        return message.strip();
    }
}
```

The `normalize` helper is an implementation detail of the interface. An implementing class cannot call it as part of the interface's public contract, inherit it, or override it.

### Interface fields

Fields declared in an interface are implicitly `public static final`. They are constants, not per-object state:

```java
interface Limits {
    int MAX_ATTEMPTS = 3; // public static final
}
```

Do not use interface fields to store mutable object state. If each object needs its own value, use a class field.

## 4. Abstract class vs. interface

| Question                                | Abstract class                                          | Interface                                                                            |
| --------------------------------------- | ------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| Main purpose                            | A shared base type with common state and implementation | A contract or capability that different types can share                              |
| Can it hold per-object instance fields? | Yes                                                     | No; interface fields are constants                                                   |
| Can it have a constructor?              | Yes; subclasses invoke it                               | No                                                                                   |
| Can it provide implemented methods?     | Yes                                                     | Yes: default, static, and private methods (subject to Java version and access rules) |
| Can a class use several?                | A class can extend only one class                       | A class can implement multiple interfaces                                            |
| Typical declaration                     | `class Dog extends Animal`                              | `class Report implements Printable`                                                  |
| Good fit when                           | Related types share state or implementation             | Unrelated types promise the same behavior                                            |

Neither option is universally better. A class can extend an abstract class and implement several interfaces at the same time.

## 5. Sealed classes and interfaces: `sealed`, `permits`

**Sealed types** let an API author explicitly control which types may directly extend a class or implement an interface. They are useful when a hierarchy should be closed to arbitrary additions, such as a fixed set of shapes or outcomes.

Sealed classes and interfaces became a permanent Java feature in Java 17. Code using them must be compiled with a compatible Java release.

### Sealed abstract class example

```java
abstract sealed class Shape permits Circle, Rectangle {
    public abstract double area();
}

final class Circle extends Shape {
    private final double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

final class Rectangle extends Shape {
    private final double width;
    private final double height;

    Rectangle(double width, double height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() {
        return width * height;
    }
}
```

`Shape` is still abstract, so it cannot be instantiated. `sealed` answers a different question: **which classes are allowed to extend it?** Here, only the listed direct subclasses may do so.

### Sealed interface example

```java
sealed interface Result permits Success, Failure {
}

record Success(String value) implements Result {
}

record Failure(String reason) implements Result {
}
```

Records are implicitly final, so they are suitable permitted implementations here.

### The three choices for a direct permitted subtype

Every direct subclass of a sealed class, or direct implementor/subinterface of a sealed interface, must declare how its own hierarchy continues:

- **`final`**: no further subclassing.
- **`sealed`**: restrict the next level too, with its own permitted subtypes.
- **`non-sealed`**: reopen that branch to ordinary extension.

For example:

```java
sealed interface Message permits TextMessage, ExtensibleMessage {
}

final class TextMessage implements Message {
}

non-sealed class ExtensibleMessage implements Message {
}
```

`TextMessage` closes its branch. `ExtensibleMessage` makes its branch open to further subclassing.

### `permits` details

- The types named by `permits` must be direct subtypes, not distant descendants.
- Each permitted type must actually extend or implement the sealed type.
- In a named module, permitted types must be in the same module. In an unnamed module, they must be in the same package.
- If all direct permitted types are declared in the same source file as the sealed type, Java can infer the permits list, so an explicit `permits` clause may be omitted.
- A sealed type is not automatically abstract. A sealed class can be concrete; `abstract` is used when direct instances should not be created.
- Sealed types restrict the hierarchy; they do not replace interfaces or abstract classes. A sealed interface can still describe a contract, and a sealed abstract class can still share state and code.

### When are sealed types useful?

Use a sealed class or interface when the allowed set of direct subtypes is part of the design. This makes the hierarchy easier to reason about and can help the compiler and reader understand all supported cases. Do not seal a type just to use a newer keyword; leave it open when third parties or future code should be able to add implementations.

## 6. Common mistakes to avoid

- A class declaration uses `extends` for one parent class and `implements` for interfaces: `class X extends Base implements A, B`.
- Interface static methods are called through the interface name, not through an instance.
- A default method is an instance method; it is different from a static method.
- A private interface helper is for reuse inside that interface, not for implementing classes.
- A concrete class must satisfy all inherited abstract method requirements.
- A sealed type must account for each direct subtype using `final`, `sealed`, or `non-sealed`.

## 7. Quick review

- An interface expresses a contract or capability; a class uses `implements`.
- Classes can implement multiple interfaces.
- Abstract interface methods specify required behavior; default methods provide inherited instance behavior; static methods belong to the interface; private methods are internal helpers.
- An abstract class is useful for related types that share state or implementation. An interface is useful for a contract across types. Java allows a class to use both.
- `sealed` and `permits` restrict which direct subtypes may join a hierarchy; permitted branches must be `final`, `sealed`, or `non-sealed`.
