# SOLID Principles and Common Java Design Patterns

## Learning goals

After reading these notes, you should be able to:

- recognise violations of each SOLID principle;
- refactor code so that responsibilities are easier to change and test;
- implement a thread-safe Singleton in four common ways;
- apply the Factory, Builder, Strategy, and Observer patterns.

---

## 1. SOLID principles

SOLID is a set of five object-oriented design principles:

| Letter | Principle                       | Short meaning                                                |
| ------ | ------------------------------- | ------------------------------------------------------------ |
| S      | Single Responsibility Principle | A class should have one reason to change                     |
| O      | Open/Closed Principle           | Add behavior without modifying existing code                 |
| L      | Liskov Substitution Principle   | A subclass must remain usable wherever its base type is used |
| I      | Interface Segregation Principle | Prefer small, focused interfaces                             |
| D      | Dependency Inversion Principle  | Depend on abstractions, not implementations                  |

The principles are guidelines, not rules that require every class to be tiny. Choose the simplest design that separates real responsibilities and makes future change safer.

---

## 2. Single Responsibility Principle (SRP)

> A class should have one responsibility and, therefore, one reason to change.

### Violation

The following class both processes an order and sends email:

```java
class OrderService {

    void placeOrder(Order order) {
        saveOrder(order);
        sendConfirmationEmail(order);
    }

    private void saveOrder(Order order) {
        // Database code
    }

    private void sendConfirmationEmail(Order order) {
        // Email code
    }
}
```

If the database changes, or the email system changes, this one class is affected twice.

### Refactoring

```java
class OrderRepository {
    void save(Order order) {
        // Database code
    }
}

class OrderEmailSender {
    void sendConfirmation(Order order) {
        // Email code
    }
}

class OrderService {
    private final OrderRepository orderRepository;
    private final OrderEmailSender emailSender;

    OrderService(OrderRepository orderRepository,
                 OrderEmailSender emailSender) {
        this.orderRepository = orderRepository;
        this.emailSender = emailSender;
    }

    void placeOrder(Order order) {
        orderRepository.save(order);
        emailSender.sendConfirmation(order);
    }
}
```

`OrderService` now coordinates the operation. Saving and emailing have separate classes and reasons to change.

### Recognition checklist

- Does the class mix unrelated jobs, such as database access and display?
- Would two different teams or features request changes to the same class?
- Is the class difficult to name without words such as "Manager", "Utility", or "Handler"?
- Can its responsibilities be tested separately?

---

## 3. Open/Closed Principle (OCP)

> Classes should be open for extension but closed for modification.

This means new behavior should ideally be added by introducing a new implementation, without rewriting existing working code.

### OCP Violation

```java
class AreaCalculator {

    double calculate(Object shape) {
        if (shape instanceof Circle circle) {
            return Math.PI * circle.radius * circle.radius;
        }
        if (shape instanceof Rectangle rectangle) {
            return rectangle.width * rectangle.height;
        }
        return 0;
    }
}
```

Adding a triangle requires changing `AreaCalculator`.

### OCP Refactoring

```java
interface Shape {
    double area();
}

class Circle implements Shape {
    private final double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}

class Rectangle implements Shape {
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

class AreaCalculator {
    double calculate(Shape shape) {
        return shape.area();
    }
}
```

Adding a triangle does not require changing `AreaCalculator`; create a new class that implements `Shape`.

### OCP Recognition checklist

- New feature requests require many `if`/`else` or `switch` branches.
- Adding a new type means editing an existing core class.
- The code checks `instanceof` to decide behavior.

---

## 4. Liskov Substitution Principle (LSP)

> A subclass must be substitutable for its superclass without changing correct behavior.

If code accepts a `Parent`, it should also work with every `Child` without surprise, rejected operations, or broken expectations.

### Common violation

```java
class Bird {
    void fly() {
        System.out.println("Flying");
    }
}

class Ostrich extends Bird {
    @Override
    void fly() {
        throw new UnsupportedOperationException("Ostriches cannot fly");
    }
}
```

An `Ostrich` is a bird, but it is not substitutable for a bird whose behavior includes flying.

### LSP Refactoring

```java
abstract class Bird {
    void eat() {
        System.out.println("Eating");
    }
}

interface FlyingBird {
    void fly();
}

class Sparrow extends Bird implements FlyingBird {
    @Override
    public void fly() {
        System.out.println("Flying");
    }
}

class Ostrich extends Bird {
    // Ostriches do not implement FlyingBird.
}
```

Do not force every subclass to support a behavior it does not have.

### LSP Recognition checklist

- A subclass throws `UnsupportedOperationException`.
- A subclass ignores or returns incorrect data for a superclass method.
- A method contains `if (object instanceof SubType)` checks.
- Preconditions become stricter in a subclass.
- Postconditions become weaker in a subclass.

---

## 5. Interface Segregation Principle (ISP)

> A class should not be forced to implement methods it does not use.

### ISP Violation

```java
interface Worker {
    void work();
    void attendMeeting();
    void writeCode();
}
```

A designer implementing `Worker` might have no sensible `writeCode()` method.

### ISP Refactoring

```java
interface Workable {
    void work();
}

interface MeetingAttendee {
    void attendMeeting();
}

interface Programmer {
    void writeCode();
}

class Developer implements Workable, MeetingAttendee, Programmer {
    @Override
    public void work() {
        System.out.println("Working");
    }

    @Override
    public void attendMeeting() {
        System.out.println("Attending meeting");
    }

    @Override
    public void writeCode() {
        System.out.println("Writing code");
    }
}

class Designer implements Workable, MeetingAttendee {
    @Override
    public void work() {
        System.out.println("Creating a design");
    }

    @Override
    public void attendMeeting() {
        System.out.println("Attending meeting");
    }
}
```

This is about the client's needs. A class depending on `Workable` only sees `work()`, even though it could implement several interfaces.

### ISP Recognition checklist

- Implementations contain empty methods.
- Implementations throw `UnsupportedOperationException`.
- Most interface methods are unused by a particular client.
- An interface has several unrelated groups of methods.

---

## 6. Dependency Inversion Principle (DIP)

> High-level modules should depend on abstractions, not on low-level concrete classes.

DIP is especially useful for database, network, and external service dependencies.

### DIP Violation

```java
class MySqlUserRepository {
    void save(String user) {
        System.out.println("Saving " + user + " in MySQL");
    }
}

class UserService {
    private final MySqlUserRepository repository =
            new MySqlUserRepository();

    void register(String user) {
        repository.save(user);
    }
}
```

`UserService` is directly tied to MySQL.

### DIP Refactoring

```java
interface UserRepository {
    void save(String user);
}

class MySqlUserRepository implements UserRepository {
    @Override
    public void save(String user) {
        System.out.println("Saving " + user + " in MySQL");
    }
}

class InMemoryUserRepository implements UserRepository {
    @Override
    public void save(String user) {
        System.out.println("Saving " + user + " in memory");
    }
}

class UserService {
    private final UserRepository repository;

    UserService(UserRepository repository) {
        this.repository = repository;
    }

    void register(String user) {
        repository.save(user);
    }
}
```

The constructor receives an implementation. This is dependency injection. It allows testing with `InMemoryUserRepository` and changing databases with a new implementation.

### DIP Recognition checklist

- Business code uses `new` to create external dependencies.
- Testing requires a real database or network service.
- One implementation is hard-coded in a high-level class.
- You cannot replace a dependency with a fake implementation.

---

## 7. SOLID refactoring process

When reviewing code:

1. Find the responsibility or reason to change.
2. Identify `if`/`else` branches based on type.
3. Find empty methods or unsupported operations.
4. Look for classes that directly construct external dependencies.
5. Extract an interface only when it adds useful abstraction.
6. Test each behavior independently.

A useful order is:

- Start with SRP.
- Introduce interfaces for replaceable behavior.
- Use polymorphism to remove type-checking branches.
- Inject dependencies and test the result.

Avoid overengineering small programs. SOLID is most valuable when variation or change is likely.

---

## 8. Singleton design pattern

A Singleton ensures that a class has only one instance and provides a global access point to it.

Common uses include configuration managers and shared caches. Avoid using a Singleton merely because data is convenient to share: shared mutable state can create coupling and thread-safety problems.

All four implementations below are thread-safe.

### Way 1: eager initialization

The instance is created when the class is loaded.

```java
final class EagerSingleton {
    private static final EagerSingleton INSTANCE = new EagerSingleton();

    private EagerSingleton() {
    }

    static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
```

**Advantages**

- Simple.
- Thread-safe.
- No synchronization after class loading.

**Limitations**

- The instance is created even if it is never used.
- Construction exceptions or expensive setup should be considered.

### Way 2: synchronized method

The instance is created lazily, and method synchronization prevents concurrent creation.

```java
final class SynchronizedSingleton {
    private static SynchronizedSingleton instance;

    private SynchronizedSingleton() {
    }

    static synchronized SynchronizedSingleton getInstance() {
        if (instance == null) {
            instance = new SynchronizedSingleton();
        }
        return instance;
    }
}
```

**Advantages**

- Simple to understand.
- Instance is created only when requested.

**Limitations**

- `synchronized` runs on every call, even after initialization.
- It can be slower in high-traffic code.

### Way 3: double-checked locking

The method is synchronized only when the instance might not exist. `volatile` is required so that other threads observe a fully initialized object.

```java
final class DoubleCheckedSingleton {
    private static volatile DoubleCheckedSingleton instance;

    private DoubleCheckedSingleton() {
    }

    static DoubleCheckedSingleton getInstance() {
        DoubleCheckedSingleton result = instance;

        if (result == null) {
            synchronized (DoubleCheckedSingleton.class) {
                result = instance;
                if (result == null) {
                    instance = result = new DoubleCheckedSingleton();
                }
            }
        }

        return result;
    }
}
```

**Advantages**

- Lazy initialization.
- Fast reads after initialization.

**Limitations**

- More complex.
- `volatile` is easy to forget.

### Way 4: initialization-on-demand holder

The nested holder class is loaded only when `getInstance()` is first called. Java class initialization provides thread safety.

```java
final class HolderSingleton {
    private HolderSingleton() {
    }

    private static class Holder {
        private static final HolderSingleton INSTANCE =
                new HolderSingleton();
    }

    static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

**Advantages**

- Lazy initialization.
- Thread-safe.
- No explicit synchronization.
- Simple implementation.

**Limitations**

- The pattern is slightly less obvious to beginners.

### Bonus: enum Singleton

An enum also provides a thread-safe Singleton and protects against reflection and serialization issues.

```java
enum EnumSingleton {
    INSTANCE;

    public void execute() {
        System.out.println("Using singleton");
    }
}

// EnumSingleton.INSTANCE.execute();
```

For most modern Java applications, enum is a strong choice when a Singleton itself is suitable.

---

## 9. Factory pattern

The Factory pattern creates objects without requiring callers to know the exact concrete class.

### When to use it

Use Factory when:

- object creation is complex;
- the concrete type depends on input;
- callers should not use many `new` calls for related types.

#### Example

```java
interface Notification {
    void send(String message);
}

class EmailNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("Email: " + message);
    }
}

class SmsNotification implements Notification {
    @Override
    public void send(String message) {
        System.out.println("SMS: " + message);
    }
}

class NotificationFactory {
    static Notification create(String type) {
        return switch (type.toLowerCase()) {
            case "email" -> new EmailNotification();
            case "sms" -> new SmsNotification();
            default -> throw new IllegalArgumentException(
                    "Unknown notification type: " + type);
        };
    }
}

public class FactoryExample {
    public static void main(String[] args) {
        Notification notification =
                NotificationFactory.create("email");
        notification.send("Order confirmed");
    }
}
```

The caller does not need to construct `EmailNotification` directly. New notification types still require updating the factory, so for very large systems registration or dependency injection may be more suitable.

---

## 10. Builder pattern

The Builder pattern constructs an object step by step. It is useful when a class has many optional parameters or would otherwise require complex constructor calls.

### Builder example

```java
final class Computer {
    private final String cpu;
    private final int memoryGb;
    private final int storageGb;
    private final boolean hasGraphicsCard;

    private Computer(Builder builder) {
        this.cpu = builder.cpu;
        this.memoryGb = builder.memoryGb;
        this.storageGb = builder.storageGb;
        this.hasGraphicsCard = builder.hasGraphicsCard;
    }

    static Builder builder() {
        return new Builder();
    }

    @Override
    public String toString() {
        return "Computer[cpu=" + cpu
                + ", memoryGb=" + memoryGb
                + ", storageGb=" + storageGb
                + ", hasGraphicsCard=" + hasGraphicsCard + "]";
    }

    static class Builder {
        private String cpu = "Standard CPU";
        private int memoryGb = 8;
        private int storageGb = 256;
        private boolean hasGraphicsCard;

        Builder cpu(String cpu) {
            this.cpu = cpu;
            return this;
        }

        Builder memory(int memoryGb) {
            this.memoryGb = memoryGb;
            return this;
        }

        Builder storage(int storageGb) {
            this.storageGb = storageGb;
            return this;
        }

        Builder graphicsCard(boolean hasGraphicsCard) {
            this.hasGraphicsCard = hasGraphicsCard;
            return this;
        }

        Computer build() {
            if (memoryGb <= 0) {
                throw new IllegalArgumentException(
                        "Memory must be positive");
            }
            if (storageGb <= 0) {
                throw new IllegalArgumentException(
                        "Storage must be positive");
            }
            return new Computer(this);
        }
    }
}

class BuilderExample {
    public static void main(String[] args) {
        Computer computer = Computer.builder()
                .cpu("High-performance CPU")
                .memory(32)
                .storage(1000)
                .graphicsCard(true)
                .build();

        System.out.println(computer);
    }
}
```

The result is readable and avoids constructors with many unclear arguments.

### When to use Builder

- Several constructor parameters exist.
- Only some parameters are optional.
- Multiple parameter combinations are likely.
- Validation is needed before object creation.

---

## 11. Strategy pattern

The Strategy pattern defines a family of algorithms and lets the caller choose or replace one at runtime.

### Strategy implementation

```java
interface PaymentStrategy {
    void pay(int amount);
}

class CreditCardPayment implements PaymentStrategy {
    @Override
    public void pay(int amount) {
        System.out.println("Paid " + amount
                + " using a credit card");
    }
}

class PayPalPayment implements PaymentStrategy {
    @Override
    public void pay(int amount) {
        System.out.println("Paid " + amount
                + " using PayPal");
    }
}

class ShoppingCart {
    private PaymentStrategy paymentStrategy;

    void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    void checkout(int amount) {
        if (paymentStrategy == null) {
            throw new IllegalStateException(
                    "A payment strategy is required");
        }
        paymentStrategy.pay(amount);
    }
}

class StrategyExample {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart();

        cart.setPaymentStrategy(new CreditCardPayment());
        cart.checkout(100);

        cart.setPaymentStrategy(new PayPalPayment());
        cart.checkout(50);
    }
}
```

This follows OCP: adding a bank-transfer strategy does not require changing `ShoppingCart`.

### Factory and Strategy together

Factory can create a strategy and Strategy can execute it:

```java
PaymentStrategy strategy =
        new PayPalPayment(); // Factory could provide this object
cart.setPaymentStrategy(strategy);
```

---

## 12. Observer pattern

The Observer pattern establishes a one-to-many relationship: when a subject changes, all registered observers are notified.

### Observer example

```java
import java.util.ArrayList;
import java.util.List;

interface Observer {
    void update(String message);
}

interface Subject {
    void registerObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers();
}

class NewsAgency implements Subject {
    private final List<Observer> observers = new ArrayList<>();
    private String news;

    void publish(String news) {
        this.news = news;
        notifyObservers();
    }

    @Override
    public void registerObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update(news);
        }
    }
}

class NewsChannel implements Observer {
    private final String name;

    NewsChannel(String name) {
        this.name = name;
    }

    @Override
    public void update(String message) {
        System.out.println(name + " received: " + message);
    }
}

class ObserverExample {
    public static void main(String[] args) {
        NewsAgency agency = new NewsAgency();
        NewsChannel channel1 = new NewsChannel("Channel One");
        NewsChannel channel2 = new NewsChannel("Channel Two");

        agency.registerObserver(channel1);
        agency.registerObserver(channel2);

        agency.publish("Java training has started");
    }
}
```

The subject does not need to know the concrete observer classes.

Java also provides features that implement similar ideas:

- `java.beans.PropertyChangeListener`;
- event listeners in Swing and JavaFX;
- `Flow` API for reactive-style publishing and subscription.

## Thread consideration

The example's `List` is not thread-safe. If observers may register or be notified from multiple threads, synchronize access or use a thread-safe collection. A list such as `CopyOnWriteArrayList` can be useful for many reads and few writes, but every collection choice has trade-offs.

---

## 13. SOLID and design-pattern practice

## Exercise 1: identify SOLID violations

Review this class:

```java
class ReportManager {
    void generatePdf() {
    }

    void generateCsv() {
    }

    void saveToDatabase() {
    }

    void sendByEmail() {
    }
}
```

Tasks:

1. Identify the responsibilities.
2. Split the class into smaller classes.
3. Introduce interfaces where implementations can vary.
4. Explain which SOLID principle is addressed by each change.

## Exercise 2: fix an Open/Closed violation

Create a `Discount` interface and replace code such as:

```java
if (customerType.equals("student")) {
    return price * 0.9;
} else if (customerType.equals("senior")) {
    return price * 0.8;
}
return price;
```

Add student, senior, and no-discount implementations.

## Exercise 3: Singleton

Implement and test all four Singleton forms in separate classes. Explain:

- when the instance is created;
- how thread safety is provided;
- whether explicit synchronization is used.

## Exercise 4: Factory

Create a `VehicleFactory` that creates `Car`, `Bike`, or `Truck` objects from a string.

## Exercise 5: Builder

Create a `Pizza` builder with optional:

- size;
- cheese;
- pepperoni;
- mushroom.

Validate that size is not missing.

## Exercise 6: Strategy

Replace a shipping-cost method containing many `if` statements with strategies for:

- standard shipping;
- express shipping;
- international shipping.

## Exercise 7: Observer

Create a `TemperatureSensor` subject and two observers:

- a display;
- an alert observer that warns above 30 degrees.

---

## 14. Quick review

## SOLID

- **SRP:** one class, one main responsibility.
- **OCP:** add behavior through extension.
- **LSP:** subclasses preserve the base contract.
- **ISP:** interfaces should be small and relevant.
- **DIP:** depend on abstractions and inject implementations.

## Patterns

- **Singleton:** one controlled instance.
- **Factory:** hides creation and concrete types.
- **Builder:** creates complex objects readably.
- **Strategy:** swaps algorithms at runtime.
- **Observer:** notifies many dependent objects about state changes.
