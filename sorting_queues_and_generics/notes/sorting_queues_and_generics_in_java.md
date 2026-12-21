# Sorting, Queues, and Generics in Java

This guide covers three tools that often work together:

- **Sorting** arranges objects in an order.
- A **queue** holds items until they are ready to be processed.
- **Generics** let classes and methods work with different types while checking those types at compile time.

By the end, you should be able to sort objects with `Comparable` and chained `Comparator`s, choose a suitable `Queue` or `Deque` implementation, and write generic classes and methods using bounds and wildcards. You will also understand the basics of type erasure.

## 1. Sorting objects

Java needs a rule for deciding which of two objects comes first. You can define that rule in the class with `Comparable`, or supply it separately with a `Comparator`.

### Natural order with `Comparable`

Implement `Comparable<T>` when your class has one sensible default order. For example, a `Book` might naturally be ordered by its title.

```java
public class Book implements Comparable<Book> {
    private final String title;
    private final int year;

    public Book(String title, int year) {
        this.title = title;
        this.year = year;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    @Override
    public int compareTo(Book other) {
        return title.compareTo(other.title);
    }
}
```

`compareTo` follows the same sign convention as `String.compareTo`:

- A negative result means this object comes before `other`.
- Zero means the two objects are equal in this ordering.
- A positive result means this object comes after `other`.

Usually, use the result's sign rather than expecting exactly `-1`, `0`, or `1`. For numbers, avoid subtraction such as `this.year - other.year`: it can overflow for extreme values. Use `Integer.compare(this.year, other.year)` instead.

### Other orders with `Comparator`

A class can have only one natural order, but it can have many useful alternate orders. A `Comparator<T>` describes one such order without changing the class:

```java
Comparator<Book> byYear = Comparator.comparingInt(Book::getYear);
```

Sort a list in place with `List.sort`:

```java
List<Book> books = new ArrayList<>();
books.add(new Book("Java Basics", 2021));
books.add(new Book("Generics Made Clear", 2019));

books.sort(Comparator.comparing(Book::getTitle));
```

To use the natural order, use `Collections.sort(books)` or `books.sort(null)`. The class must implement `Comparable` for that to work. Prefer `books.sort(comparator)` when you want the chosen rule to be explicit.

### Chain comparisons for tie-breakers

Use `thenComparing` to compare another field only when the earlier comparison ties:

```java
Comparator<Book> byYearThenTitle =
        Comparator.comparingInt(Book::getYear)
                  .thenComparing(Book::getTitle);

books.sort(byYearThenTitle);
```

This means “oldest year first; for books published in the same year, title alphabetically.” Add more `thenComparing` calls when the class has more useful tie-breaker properties. Each method reference must refer to a field or method available on the compared object. If a property is a primitive `int`, `comparingInt` avoids boxing it into an `Integer`.

Reverse an entire order by reversing the completed comparator:

```java
Comparator<Book> newestFirst =
        Comparator.comparingInt(Book::getYear).reversed();
```

Be careful about where `.reversed()` appears in a chain. It reverses the comparator built up to that point:

```java
Comparator<Book> newestFirstThenTitle =
        Comparator.comparingInt(Book::getYear)
                  .reversed()
                  .thenComparing(Book::getTitle);
```

This sorts by newest year first, then title ascending.

### Null values in sorting

Comparators made with `Comparator.comparing` generally expect the selected property not to be `null`. If the property may be null, specify what to do:

```java
Comparator<Book> byTitleNullLast =
        Comparator.comparing(
                Book::getTitle,
                Comparator.nullsLast(Comparator.naturalOrder()));
```

This handles a null title. If the `Book` object itself might be null, wrap the whole comparator with `Comparator.nullsFirst(...)` or `Comparator.nullsLast(...)`.

### Important sorting details

- Sorting a list changes that list. Copy it first if you need to preserve the original order.
- A comparator must be consistent: it should give stable, transitive ordering decisions. In plain language, if A comes before B and B before C, A should come before C.
- When a `TreeSet` or `TreeMap` uses a comparator, a comparison result of zero means “the same sorted element/key” to that collection. It may treat objects as duplicates even if their `equals` methods say they are different.
- Sorting generally needs only a comparison rule; it does not require the compared objects to be mutable.

## 2. Queues and deques

A `Queue<E>` represents items waiting to be processed. The basic queue pattern is **FIFO**: first in, first out. A `Deque<E>` (pronounced “deck”) is a double-ended queue; it can add and remove at either end and can also act as a stack.

Declare variables using the interface, then construct the implementation that fits:

```java
Queue<String> tasks = new ArrayDeque<>();
Deque<String> recentActions = new ArrayDeque<>();
```

This keeps the code flexible if the implementation needs to change.

### `Queue` methods: choose how to handle an empty queue

Queue operations have two versions:

| Action                            | Returns a special value if unavailable | Throws an exception if unavailable |
| --------------------------------- | -------------------------------------- | ---------------------------------- |
| Add at the tail                   | `offer(item)`                          | `add(item)`                        |
| Remove from the head              | `poll()`                               | `remove()`                         |
| Look at the head without removing | `peek()`                               | `element()`                        |

For example:

```java
Queue<String> jobs = new ArrayDeque<>();
jobs.offer("email");
jobs.offer("report");

String nextJob = jobs.poll(); // "email"; removes it
String waitingJob = jobs.peek(); // "report"; leaves it in the queue
```

`poll()` and `peek()` return `null` when the queue is empty. Their exception-throwing counterparts are useful when an empty queue indicates a programming error. `offer`, `poll`, and `peek` are often convenient when an empty/full condition is an expected possibility.

Although `LinkedList` permits null elements, avoid putting `null` in a queue: `poll()` and `peek()` use `null` to mean “empty,” so a null element would be ambiguous.

### Which implementation should I choose?

| Implementation                     | Ordering and behavior                                                                                                    | Good starting choice when...                                            |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------- |
| `ArrayDeque<E>`                    | Uses both ends; efficient for ordinary queue and stack operations; does not allow null elements                          | You want a general-purpose FIFO queue or deque                          |
| `LinkedList<E>`                    | Supports queue, deque, and list operations; allows null elements                                                         | You specifically need both linked-list behavior and deque operations    |
| `PriorityQueue<E>`                 | Removes the least element according to natural order or a supplied comparator, not the earliest inserted item            | The most urgent or smallest/largest priority item should come out first |
| `BlockingQueue<E>` implementations | Can wait when taking from an empty queue or putting into a full bounded queue; designed for coordination between threads | Producer and consumer threads need to hand work to each other           |

For most single-threaded FIFO work, start with `ArrayDeque`. It is usually a simpler, more efficient queue choice than `LinkedList` when you do not need list operations. Neither `ArrayDeque` nor `PriorityQueue` permits null elements.

### `PriorityQueue` is not a sorted list

A priority queue lets you retrieve the next highest-priority element efficiently, but iterating over it does **not** promise to visit all elements in sorted order. If you need a fully sorted view, copy the elements and sort them, or use a sorted collection for the appropriate use case.

```java
Queue<Book> byOldestYear =
        new PriorityQueue<>(Comparator.comparingInt(Book::getYear));

byOldestYear.offer(new Book("Newer", 2024));
byOldestYear.offer(new Book("Older", 2018));

Book next = byOldestYear.poll(); // "Older"
```

If two elements have the same priority, do not assume which one is removed first unless you add a tie-breaker to the comparator.

### Use a deque as a stack

For last-in, first-out behavior, use `Deque` rather than the older `Stack` class:

```java
Deque<String> history = new ArrayDeque<>();
history.push("page one");
history.push("page two");

String lastVisited = history.pop(); // "page two"
String nextVisited = history.peek(); // "page one"
```

The stack-style methods are `push` (add at the front), `pop` (remove from the front), and `peek` (look at the front).

### Quick queue decision guide

1. **First-in, first-out work list?** Use `Queue<E>` with `ArrayDeque<E>`.
2. **Need to add/remove at both ends, or need stack behavior?** Use `Deque<E>` with `ArrayDeque<E>`.
3. **Need the next element by priority rather than arrival time?** Use `PriorityQueue<E>` and define its order.
4. **Need threads to wait for work or available capacity?** Look at a suitable `BlockingQueue<E>` implementation.
5. **Need list operations as well as a deque?** Consider `LinkedList<E>`; otherwise, prefer `ArrayDeque` for ordinary queue/deque use.

## 3. Generics: reusable code with type safety

Generics let you describe the kind of values a class or method accepts and returns. The compiler then catches many type mistakes before the program runs.

Without a type parameter, a collection might return `Object`, forcing casts:

```java
List names = new ArrayList();
names.add("Maya");
String name = (String) names.get(0);
```

With generics, the type is clear and the cast is unnecessary:

```java
List<String> names = new ArrayList<>();
names.add("Maya");
String name = names.get(0);
```

The diamond operator `<>` lets Java infer the type argument from the variable declaration.

### Write a generic class

Put a type parameter in angle brackets after the class name. Here, `Box<T>` can hold one value of whatever type the caller chooses:

```java
public class Box<T> {
    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}
```

Use the class by choosing a type:

```java
Box<String> message = new Box<>();
message.set("Hello");
String text = message.get();

Box<Integer> score = new Box<>();
score.set(95);
```

`T` is a placeholder for a reference type. Primitive types such as `int` cannot be type arguments; use wrapper types such as `Integer` instead. Java automatically boxes and unboxes many primitive values:

```java
Box<Integer> score = new Box<>();
score.set(95); // int is boxed to Integer
int result = score.get(); // Integer is unboxed to int
```

A class can have several type parameters, such as `Pair<K, V>`. Common letters include `T` for type, `E` for element, `K` for key, and `V` for value. These are conventions, not special Java keywords.

### Write a generic method

A generic method declares its own type parameter before its return type:

```java
public static <T> T first(List<T> items) {
    return items.get(0);
}
```

The compiler can infer `T` from the argument:

```java
String firstName = first(List.of("Maya", "Leo"));
Integer firstScore = first(List.of(95, 88));
```

The method above expects a non-empty list; calling it with an empty list causes an `IndexOutOfBoundsException`. Generics ensure the types match, but do not automatically validate collection size or other runtime conditions.

### Bounded type parameters

Sometimes generic code needs to call methods that exist only on certain types. A bound states what the type must support.

For example, `T extends Number` means `T` must be `Number` or a subclass of it:

```java
public static <T extends Number> double doubleValue(T number) {
    return number.doubleValue();
}
```

`Integer`, `Double`, and other numeric wrapper classes satisfy this bound. A `String` does not.

A useful sorting method can require elements to be comparable:

```java
public static <T extends Comparable<? super T>> T smaller(T first, T second) {
    if (first.compareTo(second) <= 0) {
        return first;
    }
    return second;
}
```

The bound says values of type `T` can be compared with each other. `? super T` also allows a type to be compared using a suitable parent type. The `Comparable` interface itself is generic: `Comparable<T>` describes comparison with a type.

For multiple bounds, use `&`; if a class bound is present, it must come first:

```java
<T extends Number & Comparable<T>>
```

This means `T` must be a `Number` and implement `Comparable<T>`. Java allows only one class as a bound, but it can allow multiple interface bounds.

### Invariance: `List<Child>` is not `List<Parent>`

Even when `Integer` is a subtype of `Number`, `List<Integer>` is **not** a subtype of `List<Number>`:

```java
List<Integer> integers = new ArrayList<>();
// List<Number> numbers = integers; // Does not compile
```

If that assignment were allowed, someone could add a `Double` to the `List<Integer>`. Generic types are invariant to prevent this kind of type error.

Wildcards let methods accept more flexible types without making unsafe assignments.

### Upper-bounded wildcard: `? extends T`

Use `? extends T` when you want to read values as `T`, but do not need to add new values (other than `null`):

```java
public static double total(List<? extends Number> numbers) {
    double sum = 0;
    for (Number number : numbers) {
        sum += number.doubleValue();
    }
    return sum;
}
```

This method accepts `List<Integer>`, `List<Double>`, and `List<Number>`. It is safe to read each item as a `Number`. It is not safe to add a `Double` to the list because the actual list might be a `List<Integer>`.

Think of `? extends Number` as “some specific type that is Number or a subtype of Number; I do not know which one.”

### Lower-bounded wildcard: `? super T`

Use `? super T` when a method needs to put values of type `T` into a structure:

```java
public static void addScores(List<? super Integer> destination) {
    destination.add(95);
    destination.add(88);
}
```

This accepts `List<Integer>`, `List<Number>`, or `List<Object>`. An `Integer` can safely be added to all of them. When reading from the list, the compiler can only promise an `Object`, because the actual element type might be `Object`.

Think of `? super Integer` as “some type that is Integer or one of its parent types; I can put Integers in it.”

### The PECS rule

A useful rule of thumb is **PECS**:

- **Producer Extends:** if a parameter produces values for your code to read as `T`, use `? extends T`.
- **Consumer Super:** if a parameter consumes values of type `T` that your code puts into it, use `? super T`.

For example, a copy method reads from the source and writes to the destination:

```java
public static <T> void copy(List<? extends T> source,
                            List<? super T> destination) {
    for (T item : source) {
        destination.add(item);
    }
}
```

The source produces `T` values, so it uses `extends`. The destination consumes `T` values, so it uses `super`.

Use a plain `List<T>` when the method both reads and writes values of exactly that type, or when wildcards would make the method harder to understand without adding useful flexibility.

## 4. Type erasure

Java generics are mainly a compile-time feature. The compiler checks generic types and then uses **type erasure** to translate them for runtime. In general, type parameters are replaced by their bound (or by `Object` if there is no bound), and the compiler inserts casts where needed.

This is why a `List<String>` gives source code type safety without the runtime keeping a separate `List<String>` class from `List<Integer>`.

### What erasure means in practice

- You cannot use a type parameter directly with `new T()` because the exact type is not available in that form at runtime.
- You cannot create a generic array such as `new T[10]` or `new List<String>[10]`.
- You cannot overload methods using only different generic type arguments, such as `print(List<String>)` and `print(List<Integer>)`; after erasure, both have the same method signature.
- You cannot check `value instanceof List<String>` at runtime. You can check `value instanceof List<?>`, which asks whether it is a list of some kind.
- A class's static field or static method cannot use that class's type parameter as though it belonged to a particular object. Static members are shared by all instances, while each instance can choose a different type argument.

When an API genuinely needs a class at runtime, accept a `Class<T>` argument:

```java
public static <T> T create(Class<T> type)
        throws ReflectiveOperationException {
    return type.getDeclaredConstructor().newInstance();
}
```

This approach works for classes with an accessible no-argument constructor; it cannot recover a generic type argument that erasure removed.

### Avoid raw types and unchecked warnings

A raw type leaves off the generic argument:

```java
List items = new ArrayList(); // Raw types discard generic checking
```

Raw types are allowed mainly for compatibility with older Java code. They can let values of the wrong type into a collection and cause a `ClassCastException` later. Prefer `List<Object>` if the list intentionally holds different kinds of objects; that is still type-checked.

Do not ignore unchecked warnings without understanding them. They often point to code where the compiler cannot guarantee that a generic type promise is true.

## 5. Putting the ideas together

This example stores jobs in a priority queue. The generic queue holds `Job` objects, and a comparator chooses the shortest job first, then uses its name as a tie-breaker:

```java
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

class Job {
    private final String name;
    private final int minutes;

    Job(String name, int minutes) {
        this.name = name;
        this.minutes = minutes;
    }

    String getName() {
        return name;
    }

    int getMinutes() {
        return minutes;
    }
}

public class JobQueueExample {
    public static void main(String[] args) {
        Comparator<Job> byShortestThenName =
                Comparator.comparingInt(Job::getMinutes)
                          .thenComparing(Job::getName);

        Queue<Job> jobs = new PriorityQueue<>(byShortestThenName);
        jobs.offer(new Job("Write notes", 30));
        jobs.offer(new Job("Answer email", 10));
        jobs.offer(new Job("Review code", 20));

        while (!jobs.isEmpty()) {
            Job next = jobs.poll();
            System.out.println(next.getName() + ": " + next.getMinutes());
        }
    }
}
```

The queue uses a comparator rather than requiring `Job` to implement `Comparable`, because this application chooses the priority rule. Its generic type, `Queue<Job>`, prevents unrelated objects from being added by mistake.

Expected output:

```text
Answer email: 10
Review code: 20
Write notes: 30
```

## 6. Quick recap

- Implement `Comparable<T>` for one natural order; use `Comparator<T>` for alternate orders.
- Chain `Comparator.comparing...` with `thenComparing...` to add tie-breakers.
- Use `Queue` for a processing contract and `Deque` when both ends are useful.
- Start with `ArrayDeque` for ordinary single-threaded queues/deques; use `PriorityQueue` when priority determines what comes out next.
- Add type parameters to generic classes and methods to let the compiler check how values are used.
- Use bounds such as `<T extends Number>` when code requires specific abilities from a type.
- Use `? extends T` for a producer and `? super T` for a consumer (PECS).
- Type erasure explains why some generic type information is unavailable at runtime. Avoid raw types to keep compile-time type safety.
