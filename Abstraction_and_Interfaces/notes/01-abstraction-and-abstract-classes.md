# Abstraction and Abstract Classes in Java

These notes assume you already understand variables, methods, classes, and basic inheritance. The goal is to see how Java lets us describe **what an object can do** while controlling how much of its implementation we expose.

## 1. Abstraction: focus on the essential behavior

**Abstraction** means describing the important features of something while leaving out details that a user of that thing does not need to know.

Think about using a vending machine. You choose an item and pay; you do not need to know how its motor moves the item or how it checks its inventory. The buttons and payment slot form a simple view of a more complicated system.

In a program, abstraction helps us:

- Give code a clear, stable way to use an object.
- Keep implementation details behind that way of using it.
- Let different kinds of objects provide their own implementations of the same behavior.
- Reduce how much a caller needs to understand before using a class.

For example, code that calls `account.withdraw(20)` can focus on the operation. The account class can decide how to validate the amount and update its balance.

Abstraction is a design idea, not a feature limited to one Java keyword. Methods, classes, abstract classes, and interfaces can all help express abstractions.

## 2. Abstract classes

An **abstract class** is a class declared with `abstract` that represents a general idea rather than a complete object that should be created directly.

```java
abstract class Animal {
    private final String name;

    protected Animal(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract void makeSound();
}
```

`Animal` captures something shared by animals, but it does not define one universal sound. Specific animal types fill in that behavior:

```java
class Dog extends Animal {
    Dog(String name) {
        super(name);
    }

    @Override
    public void makeSound() {
        System.out.println("Woof");
    }
}

class Cat extends Animal {
    Cat(String name) {
        super(name);
    }

    @Override
    public void makeSound() {
        System.out.println("Meow");
    }
}
```

You cannot create an instance of `Animal` directly:

```java
// Does not compile:
// Animal animal = new Animal("Unknown");

Animal dog = new Dog("Rex");
dog.makeSound(); // Woof
```

The variable has the general type `Animal`, while the object is a `Dog`. Java chooses the overridden method at runtime based on the object's actual type. This is **polymorphism**: one general reference can be used with different specific implementations.

## 3. Abstract methods and concrete methods

An **abstract method** declares a required operation without providing its body:

```java
public abstract void makeSound();
```

The concrete (non-abstract) subclass must implement each inherited abstract method before it can itself be instantiated. If it does not, that subclass must also be declared `abstract`.

An abstract class may contain both abstract and concrete methods:

```java
abstract class Shape {
    public abstract double area();

    public void printArea() {
        System.out.println("Area: " + area());
    }
}
```

`printArea()` is shared behavior. It calls `area()`, whose implementation depends on the specific shape:

```java
class Circle extends Shape {
    private final double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}
```

Calling `new Circle(2).printArea()` uses the shared `printArea()` method, and that method calls `Circle`'s `area()`.

### Important rules

- An abstract class cannot be instantiated, even if it has no abstract methods.
- An abstract class can have fields, constructors, and ordinary methods.
- Constructors initialize the part of an object defined by the abstract parent. A subclass constructor can call one with `super(...)`.
- A concrete subclass must implement all inherited abstract methods, unless it too is abstract.
- An abstract method has no body. It cannot be `private`, `static`, or `final`: those modifiers conflict with the requirement that a subclass provide an implementation.
- An abstract class can extend one class and can implement one or more interfaces.

## 4. When should I use an abstract class?

Use an abstract class when the types form a genuine **is-a** family and their implementations have meaningful shared code or state.

Good reasons include:

1. **Shared state:** each subtype has the same data, such as a `name`, `id`, or creation time.
2. **Shared implementation:** subclasses should reuse common methods or a common algorithm.
3. **A controlled extension point:** the parent defines some steps and asks subclasses to supply the parts that vary.
4. **A common constructor or protected helper:** subclasses need the parent to initialize or safely use shared details.

For example, `Shape` can own a common method that prints an area, while each subtype implements how to calculate it.

Do not choose an abstract class only because several unrelated classes happen to have a method with the same name. An interface is often a better fit for a capability that different class families can share. A Java class can extend only one class, so using a base-class slot has a design cost.

## 5. A practical decision checklist

Ask these questions:

- Do the types represent variations of one meaningful base concept? If yes, inheritance may fit.
- Is there state or implementation that belongs in one shared parent? If yes, consider an abstract class.
- Do I mainly need to require a set of operations, possibly across unrelated types? Consider an interface.
- Would making the class inherit from this parent prevent it from extending another useful class? If yes, an interface may be more flexible.

These are design guidelines, not absolute laws. Prefer the smallest abstraction that communicates the relationship clearly.

## 6. Common misunderstandings

- **“Abstract means no code.”** An abstract class can contain substantial working code; it simply cannot be instantiated directly.
- **“An abstract class must have an abstract method.”** It does not. A class can be abstract because it is intentionally not meant to be instantiated.
- **“A parent-typed variable changes the object.”** It does not. `Animal dog = new Dog(...)` still refers to a `Dog`; the declared type controls which members are available at compile time, and runtime dispatch selects overridden instance methods.
- **“Every shared method belongs in a superclass.”** Shared behavior alone does not always mean the classes are one family. Interfaces can describe shared capabilities without forcing a class hierarchy.

## 7. Quick review

- **Abstraction:** expose the essential operations and hide unnecessary implementation details.
- **Abstract class:** a non-instantiable class that can combine shared state/code with requirements for subclasses.
- **Abstract method:** a method declaration that a concrete subclass must implement.
- Choose an abstract class for a shared base with meaningful common implementation or state; consider an interface for a contract/capability shared across different class families.

Continue with [Interfaces and Abstract Classes Compared](02-interfaces-and-comparison.md) for interface methods, multiple interfaces, and sealed types.
