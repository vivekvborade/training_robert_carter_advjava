# Java Lambdas and `Optional`

These notes introduce lambda expressions, the standard functional interfaces in
`java.util.function`, method references, and the intended use of `Optional`.
The examples use Java 8-compatible syntax unless a version note says otherwise.

## Learning goals

After working through these notes, you should be able to:

- Write a lambda expression for a functional interface.
- Choose and compose common `java.util.function` interfaces.
- Replace a possibly missing return value with `Optional` and process it safely.
- Recognize common `Optional` anti-patterns.

## 1. Functional interfaces

A **functional interface** is an interface with exactly one abstract method. It
describes one operation, so Java can use a lambda expression as an implementation
of that operation.

```java
@FunctionalInterface
interface Greeting {
    String greet(String name);
}
```

`@FunctionalInterface` is optional, but useful: the compiler reports an error if
someone adds another abstract method by mistake. Default and static methods do
not count as extra abstract methods.

You can implement the interface the traditional way:

```java
Greeting greeting = new Greeting() {
    @Override
    public String greet(String name) {
        return "Hello, " + name;
    }
};
```

Or with a lambda:

```java
Greeting greeting = name -> "Hello, " + name;
System.out.println(greeting.greet("Mina")); // Hello, Mina
```

The lambda is not a special kind of object by itself. Its surrounding context
supplies the functional-interface type (`Greeting` here).

## 2. Lambda expression syntax

The general form is:

```text
(parameters) -> expression
(parameters) -> { statements; return value; }
```

Examples:

```java
Runnable task = () -> System.out.println("Working");

java.util.function.Predicate<String> isLong =
        text -> text.length() > 5;

java.util.function.BiFunction<Integer, Integer, Integer> add =
        (left, right) -> left + right;

java.util.function.Consumer<String> printUpper =
        text -> {
            String result = text.toUpperCase();
            System.out.println(result);
        };
```

Notes:

- Use `()` when there are no parameters.
- Parentheses around one inferred parameter are optional: `name -> ...`.
- With multiple parameters, use parentheses: `(a, b) -> ...`.
- A single expression returns its value automatically. A block with a return
  value needs an explicit `return`.
- Parameter types are usually inferred from the functional interface. You may
  write them explicitly when it improves clarity.
- A lambda can use a local variable from its enclosing method only if that
  variable is final or **effectively final** (assigned once and never changed).

## 3. The built-in `java.util.function` interfaces

Import the interfaces you use rather than writing their full package names:

```java
import java.util.function.*;
```

| Interface             | Abstract method shape | Meaning                                 | Example                            |
| --------------------- | --------------------- | --------------------------------------- | ---------------------------------- |
| `Predicate<T>`        | `T -> boolean`        | Test a value                            | `text -> text.isEmpty()`           |
| `Function<T, R>`      | `T -> R`              | Convert a value                         | `text -> text.length()`            |
| `Consumer<T>`         | `T -> void`           | Use a value, usually with a side effect | `text -> System.out.println(text)` |
| `Supplier<T>`         | `() -> T`             | Provide a value                         | `() -> "default"`                  |
| `UnaryOperator<T>`    | `T -> T`              | Transform a value into the same type    | `text -> text.trim()`              |
| `BinaryOperator<T>`   | `(T, T) -> T`         | Combine two values of the same type     | `(a, b) -> a + b`                  |
| `BiPredicate<T, U>`   | `(T, U) -> boolean`   | Test two values                         | `(a, b) -> a.equals(b)`            |
| `BiFunction<T, U, R>` | `(T, U) -> R`         | Convert two values to a result          | `(a, b) -> a + b`                  |
| `BiConsumer<T, U>`    | `(T, U) -> void`      | Use two values                          | `(key, value) -> ...`              |

`T`, `U`, and `R` stand for types. The standard interfaces also provide
primitive-specialized versions, such as `IntPredicate`, `IntFunction<R>`,
`ToIntFunction<T>`, and `IntUnaryOperator`. These can avoid boxing when working
with primitive values; start with the regular generic forms unless performance
or an API calls for a specialized one.

### Choosing an interface

Ask what the operation does:

- Does it answer yes/no? Use a `Predicate`.
- Does it turn one type into another? Use a `Function`.
- Does it do something without returning a result? Use a `Consumer`.
- Does it produce a value without input? Use a `Supplier`.
- Does it transform one value while keeping the same type? Use a
  `UnaryOperator`.

For example:

```java
Predicate<String> hasText = text -> !text.isEmpty();
Function<String, Integer> length = text -> text.length();
Consumer<String> logger = text -> System.out.println(text);
Supplier<String> defaultName = () -> "Guest";
UnaryOperator<String> clean = text -> text.trim().toLowerCase();
```

## 4. Composing functions fluently

Functional interfaces provide methods for combining operations. Composition
helps keep transformations small and reusable.

### `Function`: `andThen` and `compose`

`andThen` applies the current function first and the next function second.
`compose` applies the supplied function first.

```java
Function<String, Integer> countCharacters = String::length;
Function<Integer, String> describe = count -> count + " characters";

Function<String, String> description =
        countCharacters.andThen(describe);
System.out.println(description.apply("lambda")); // 6 characters

Function<String, String> trimThenDescribeLength =
        countCharacters.compose(String::trim).andThen(describe);
System.out.println(trimThenDescribeLength.apply(" hello ")); // 5 characters
```

Read a chain from left to right with `andThen`: input text becomes a number,
then becomes a description.

### `Predicate`: `and`, `or`, and `negate`

```java
Predicate<String> notEmpty = text -> !text.isEmpty();
Predicate<String> startsWithA = text -> text.startsWith("A");

Predicate<String> acceptable =
        notEmpty.and(startsWithA);

System.out.println(acceptable.test("Alice")); // true
System.out.println(acceptable.test(""));      // false
System.out.println(notEmpty.negate().test("")); // true
```

`and` and `or` short-circuit: the second predicate is not evaluated if the
result is already known.

### `Consumer`: `andThen`

```java
Consumer<String> print = text -> System.out.println(text);
Consumer<String> audit = text -> System.out.println("Recorded: " + text);

Consumer<String> printAndAudit = print.andThen(audit);
printAndAudit.accept("Saved");
```

Use consumers for actions. Avoid hiding important business logic in long chains
of side effects.

## 5. Method references

A **method reference** is a shorter form of a lambda that calls an existing
method or constructor. Its target functional interface determines which method
signature is required.

| Form                                             | Example                  | Similar lambda                   |
| ------------------------------------------------ | ------------------------ | -------------------------------- |
| Static method                                    | `Integer::parseInt`      | `text -> Integer.parseInt(text)` |
| Instance method on a particular object           | `logger::log`            | `text -> logger.log(text)`       |
| Instance method on an arbitrary object of a type | `String::toUpperCase`    | `text -> text.toUpperCase()`     |
| Constructor                                      | `ArrayList<String>::new` | `() -> new ArrayList<String>()`  |

Examples:

```java
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

Function<String, Integer> parseNumber = Integer::parseInt;
System.out.println(parseNumber.apply("42")); // 42

List<String> names = new ArrayList<String>();
names.add("Ari");
names.forEach(System.out::println);

Function<String, String> uppercase = String::toUpperCase;
System.out.println(uppercase.apply("hello")); // HELLO

Supplier<List<String>> newList = ArrayList<String>::new;
List<String> anotherList = newList.get();
```

`String::toUpperCase` is an instance method reference on an arbitrary
`String`: the first argument supplied to the function becomes the object whose
method is called. A method reference is only a good replacement when it makes
the operation easier to read; keep the lambda if it explains a non-obvious
transformation.

## 6. What `Optional` represents

`Optional<T>` represents either:

- a present non-null value of type `T`, or
- the absence of a value.

It is most useful as a **method return type** when “there may be no result” is a
normal outcome. It makes callers handle absence intentionally.

```java
import java.util.Optional;

static Optional<String> findNickname(String username) {
    if ("ari".equals(username)) {
        return Optional.of("Ari");
    }
    return Optional.empty();
}
```

### Creating an `Optional`

```java
Optional<String> present = Optional.of("hello");
Optional<String> maybePresent = Optional.ofNullable(possiblyNull);
Optional<String> absent = Optional.empty();
```

- `Optional.of(value)` requires a non-null value; it throws
  `NullPointerException` if given `null`.
- `Optional.ofNullable(value)` creates an empty optional if `value` is `null`.
- `Optional.empty()` explicitly represents no value.

Do not use `Optional` as a way to make `null` acceptable everywhere. Prefer
clear non-null contracts for values that are required.

## 7. Processing an `Optional` safely

### Transform with `map`

`map` applies a function only when a value is present. If the optional is empty,
the result stays empty. A `null` returned by the mapping function becomes empty.

```java
Optional<String> nickname = findNickname("ari");
Optional<Integer> nicknameLength = nickname.map(String::length);
```

This is often clearer than checking for `null`, then transforming the value.

### Filter with `filter`

`filter` keeps the value only if it passes a predicate:

```java
Optional<String> longNickname =
        findNickname("ari").filter(name -> name.length() >= 4);
```

If the optional is empty or the predicate returns `false`, the result is empty.

### Flatten nested optionals with `flatMap`

Use `flatMap` when the mapping function already returns an `Optional`.

```java
static Optional<String> findEmail(String username) {
    if ("ari".equals(username)) {
        return Optional.of("ari@example.com");
    }
    return Optional.empty();
}

Optional<String> email =
        findNickname("ari").flatMap(name -> findEmail(name.toLowerCase()));
```

Using `map` in this case would produce `Optional<Optional<String>>`.
`flatMap` applies the function and flattens the result to one `Optional`.

### Provide a fallback

```java
String name = findNickname("unknown").orElse("Guest");
```

`orElse(value)` evaluates its argument before the call, even if a value is
present. Use `orElseGet(supplier)` when creating the fallback is expensive or
has side effects:

```java
String name = findNickname("unknown").orElseGet(() -> loadDefaultName());
```

Use `orElseThrow` when absence is an error at this point in the program. The
supplier form works in Java 8:

```java
String name = findNickname("unknown")
        .orElseThrow(() -> new IllegalArgumentException("Unknown user"));
```

### Perform an action only when present

```java
findNickname("ari").ifPresent(name -> System.out.println(name));
```

`ifPresent` is appropriate when the present case has an action and doing
nothing for the empty case is correct. If absence needs a different action,
write an explicit branch or choose a fallback.

## 8. Replacing a null check

Suppose an older method returns `null` when it cannot find a user:

```java
static User findUserOrNull(String id) {
    // Returns a User or null.
    return null;
}

User user = findUserOrNull(id);
String city = null;
if (user != null && user.getAddress() != null) {
    city = user.getAddress().getCity();
}
```

Change the method contract to return `Optional<User>` and use `map` to safely
traverse possibly absent values:

```java
static Optional<User> findUser(String id) {
    // Return Optional.of(user) when found, otherwise Optional.empty().
    return Optional.empty();
}

Optional<String> city = findUser(id)
        .map(User::getAddress)
        .map(Address::getCity);
```

This assumes `getAddress()` and `getCity()` return `null` when missing;
`map` converts such a result into an empty optional. If a method already returns
`Optional`, use `flatMap` to avoid nesting:

```java
Optional<String> city = findUser(id)
        .flatMap(User::getAddressOptional)
        .flatMap(Address::getCityOptional);
```

The type name `User`, `Address`, and their getters are illustrative; replace
them with the types in your program.

## 9. `Optional` guidelines and common mistakes

### Good practices

- Use `Optional<T>` mainly for a method result that may legitimately be absent.
- Return `Optional.empty()` instead of `null` from a method whose return type is
  `Optional<T>`.
- Use `map`, `flatMap`, and `filter` to transform or narrow a value.
- Use `orElseGet` when fallback creation should be lazy.
- Decide explicitly whether missing data should mean a fallback, no action, or
  an error.

### Avoid these patterns

**Calling `get()` without checking:**

```java
String name = maybeName.get(); // Throws if empty
```

Prefer `map`, `ifPresent`, `orElse`, `orElseGet`, or `orElseThrow`, depending on
the desired behavior. `isPresent()` followed by `get()` can be appropriate in
some control flow, but usually an operation on the optional communicates intent
more clearly.

**Wrapping a value and immediately unwrapping it:**

```java
Optional<String> wrapped = Optional.ofNullable(name);
if (wrapped.isPresent()) {
    name = wrapped.get();
}
```

If all you need is a null check, a normal `if (name != null)` is clearer.
`Optional` is intended to improve API contracts and value processing, not to
replace every null check mechanically.

**Using `Optional` for fields, setters, or method parameters:**

For most Java APIs, keep fields and parameters as their natural types and use
`Optional` as the return type that communicates a possibly absent result.
`Optional` is not designed for serialization or as a general-purpose container.

**Returning `null` from an `Optional` method:**

```java
static Optional<String> lookup() {
    return null; // Incorrect: callers still get a NullPointerException
}
```

Return `Optional.empty()` instead.

**Using `orElse` for expensive work that should be lazy:**

```java
String value = maybeValue.orElse(loadFromDatabase());
```

`loadFromDatabase()` runs whether or not `maybeValue` contains a value. Use
`orElseGet(() -> loadFromDatabase())` if it should run only when the optional is
empty.

## 10. Small end-to-end example

This example finds a user, normalizes a search term, filters users by name,
extracts email addresses, and prints each match:

```java
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

class User {
    private final String name;
    private final String email;

    User(String name, String email) {
        this.name = name;
        this.email = email;
    }

    String getName() {
        return name;
    }

    String getEmail() {
        return email;
    }
}

class UserExample {
    public static void main(String[] args) {
        List<User> users = Arrays.asList(
                new User("Ari", "ari@example.com"),
                new User("Mina", "mina@example.com"));

        Function<String, String> normalize =
                text -> text.trim().toLowerCase();
        Predicate<User> nameStartsWithA =
                user -> normalize.apply(user.getName()).startsWith("a");

        users.stream()
                .filter(nameStartsWithA)
                .map(User::getEmail)
                .forEach(System.out::println);

        Optional<User> firstUser = users.stream().findFirst();
        String firstEmail = firstUser
                .map(User::getEmail)
                .orElse("No user found");
        System.out.println(firstEmail);
    }
}
```

The example uses streams to show how predicates, functions, consumers, and
method references fit together. A stream is not required in order to use
lambdas or `Optional`.

## 11. Practice

Try these without looking at the examples first:

1. Create a `Predicate<Integer>` that accepts even numbers.
2. Create a `Function<String, String>` that trims text and converts it to
   uppercase; compose the steps with `andThen`.
3. Use a method reference to print every value in a `List<String>`.
4. Given `Optional<String> maybeCode`, convert a present code to its length,
   discard lengths below three, and provide `0` if no value remains.
5. Write a lookup method that returns `Optional<String>` rather than `null`,
   then use `orElseThrow` when the value is required.

One possible solution for exercise 4:

```java
int length = maybeCode
        .map(String::length)
        .filter(size -> size >= 3)
        .orElse(0);
```

## Quick reference

```text
Lambda:             (parameters) -> expression
Predicate<T>:       T -> boolean          test(value)
Function<T, R>:     T -> R                apply(value)
Consumer<T>:        T -> void             accept(value)
Supplier<T>:        () -> T               get()
Optional creation:  of / ofNullable / empty
Optional mapping:   map / flatMap / filter
Optional fallback:  orElse / orElseGet / orElseThrow
Optional action:    ifPresent
```
