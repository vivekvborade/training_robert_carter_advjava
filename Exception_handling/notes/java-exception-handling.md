# Java Exception Handling

Exception handling lets a Java program respond safely when something goes wrong instead of crashing immediately. Exceptions are objects that contain information about an error and can be created, caught, propagated, or reported.

## Learning outcomes

After this lesson, you should be able to:

- explain the `Throwable` hierarchy and the difference between checked and unchecked exceptions;
- handle failures with `try`, `catch`, `finally`, and try-with-resources;
- decide when to use `throw` and when to use `throws`;
- create an appropriate custom exception; and
- read a Java stack trace confidently.

---

## 1. Exceptions, errors, and the `Throwable` hierarchy

The `Throwable` class is the base class for objects that can be thrown or caught.

```text
Object
└── Throwable
    ├── Exception
    │   ├── RuntimeException
    │   │   ├── NullPointerException
    │   │   ├── IllegalArgumentException
    │   │   └── ArrayIndexOutOfBoundsException
    │   └── IOException
    │       └── FileNotFoundException
    └── Error
        ├── OutOfMemoryError
        └── StackOverflowError
```

### `Exception`

An `Exception` represents a problem that an application might reasonably handle.

Examples include:

- an input/output operation fails;
- a file cannot be found;
- a database connection cannot be made;
- an invalid value is passed to a method.

### `Error`

An `Error` represents a serious problem outside normal application control. Most applications do not catch `Error` objects.

Examples include `OutOfMemoryError` and `StackOverflowError`. A method may catch an `Error`, but doing so is usually not useful unless the program can recover safely.

### `RuntimeException`

`RuntimeException` and its subclasses are **unchecked exceptions**. The compiler does not require methods to declare or catch them.

Common unchecked exceptions:

| Exception                        | Typical cause                                |
| -------------------------------- | -------------------------------------------- |
| `NullPointerException`           | Using a variable whose value is `null`       |
| `IllegalArgumentException`       | Passing an invalid method argument           |
| `ArrayIndexOutOfBoundsException` | Using an array index outside the valid range |
| `NumberFormatException`          | Converting text that is not a valid number   |

Unchecked exceptions usually indicate a programming or input-validation mistake.

---

## 2. Checked versus unchecked exceptions

### Checked exceptions

A checked exception is a subclass of `Exception` that is not a subclass of `RuntimeException`.

The Java compiler requires either:

1. a `catch` block in the method that handles the exception; or
2. a `throws` declaration that passes the exception to the caller.

Examples include `IOException` and `SQLException`.

```java
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileReaderExample {
    public static String read(Path path) throws IOException {
        return Files.readString(path);
    }
}
```

Here, `read` declares `IOException` because it may occur. The caller must handle or propagate it.

### Unchecked exceptions

Unchecked exceptions are subclasses of `RuntimeException`. The compiler does not enforce `catch` or `throws`.

```java
public static int divide(int a, int b) {
    return a / b; // May throw ArithmeticException at runtime.
}
```

Java could catch `ArithmeticException`, but many teams prefer to check the input first:

```java
public static int divide(int a, int b) {
    if (b == 0) {
        throw new IllegalArgumentException("The divisor cannot be zero.");
    }
    return a / b;
}
```

### Quick comparison

| Property                   | Checked exception                       | Unchecked exception                                |
| -------------------------- | --------------------------------------- | -------------------------------------------------- |
| Compiler requires handling | Yes                                     | No                                                 |
| Typical meaning            | A recoverable condition                 | A programming bug or invalid argument              |
| Inheritance                | `Exception`, but not `RuntimeException` | `RuntimeException`                                 |
| Examples                   | `IOException`, `SQLException`           | `NullPointerException`, `IllegalArgumentException` |

Avoid using the term "compile-time exception"; it is the checked/unchecked rule that matters.

---

## 3. Handling exceptions with `try`, `catch`, and `finally`

The basic structure is:

```java
try {
    // Code that might throw an exception
} catch (ExceptionType variableName) {
    // Code that handles the exception
} finally {
    // Code that always runs, when possible
}
```

`finally` is optional. At least one `catch` or `finally` is required.

### A simple example

```java
public static int parseAge(String text) {
    try {
        int age = Integer.parseInt(text);
        System.out.println("Valid age: " + age);
        return age;
    } catch (NumberFormatException exception) {
        System.out.println("Please enter a whole number.");
        return -1;
    } finally {
        System.out.println("Age parsing finished.");
    }
}
```

Possible outcomes:

- valid text: `try` runs and `finally` runs;
- invalid text: `catch` handles `NumberFormatException`, then `finally` runs;
- an unexpected exception: `finally` runs, but no matching `catch` exists in this method.

Do not treat an exception as handled if the `catch` block is empty or only hides the problem. Log or report useful context, or return a clear fallback.

### Multiple `catch` blocks

```java
try {
    performTask();
} catch (java.io.FileNotFoundException exception) {
    System.out.println("The file was not found.");
} catch (java.io.IOException exception) {
    System.out.println("The file could not be read.");
}
```

Catch a subclass before its superclass. `FileNotFoundException` is also an `IOException`, so it must appear first.

If two unrelated exceptions receive the same handling, they may be combined:

```java
catch (java.io.IOException | java.sql.SQLException exception) {
    System.out.println("An external resource could not be accessed.");
}
```

The exception types in a multi-catch block cannot have an inheritance relationship.

### `finally`

Use `finally` for cleanup that must run regardless of the outcome. However, try-with-resources is usually preferred for closable resources.

```java
java.io.InputStream input = null;

try {
    input = openInput();
    read(input);
} catch (java.io.IOException exception) {
    System.out.println("Could not read input.");
} finally {
    if (input != null) {
        try {
            input.close();
        } catch (java.io.IOException exception) {
            System.out.println("Could not close input.");
        }
    }
}
```

Try-with-resources performs this cleanup more safely and concisely.

---

## 4. Try-with-resources

A resource implements `AutoCloseable` or `Closeable`. Common examples include files and database connections.

The basic form is:

```java
try (ResourceType resource = createResource()) {
    // Use the resource
} catch (ExceptionType exception) {
    // Handle a failure
}
```

Java closes the resource automatically after the `try` block, including when an exception is thrown.

### Reading a file

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public static void printLines(Path path) {
    try (BufferedReader reader = Files.newBufferedReader(path)) {
        String line;
        while ((line = reader.readLine()) != null) {
            System.out.println(line);
        }
    } catch (IOException exception) {
        System.err.println("Unable to read " + path);
        exception.printStackTrace();
    }
}
```

For beginners, `printStackTrace()` is useful during development, but a real application should generally log through a logging framework or present a suitable message to the user.

### Multiple resources

```java
try (
    java.io.InputStream input = openInput();
    java.io.OutputStream output = openOutput()
) {
    input.transferTo(output);
} catch (java.io.IOException exception) {
    System.err.println("The transfer failed.");
}
```

Java closes resources in reverse declaration order: the output closes before the input.

### Suppressed exceptions

If an exception occurs while the main code is running and another occurs during resource cleanup, the cleanup exception may be attached as a **suppressed exception**. A stack trace often includes:

```text
Suppressed: java.io.IOException: ...
```

Suppressed exceptions preserve cleanup failures while keeping the original exception as the primary failure.

---

## 5. `throw` versus `throws`

These two keywords are easy to confuse because they look similar.

### `throw`: create or raise an exception

Use `throw` inside a method to create or rethrow an exception object:

```java
if (name == null || name.isBlank()) {
    throw new IllegalArgumentException("Name is required.");
}
```

The thrown object must be an instance of `Throwable`.

### `throws`: declare a possible checked exception

Use `throws` in a method signature to say that the method may pass a checked exception to its caller:

```java
public static String readFile(String fileName) throws java.io.IOException {
    return java.nio.file.Files.readString(java.nio.file.Path.of(fileName));
}
```

The `throws` declaration:

- does not throw anything by itself;
- documents checked exceptions that the method can propagate; and
- forces callers to handle or further declare those exceptions.

It may be used for unchecked exceptions, but this is generally unnecessary unless it provides useful API documentation.

### Both together

```java
public static void requirePositive(int number) throws InvalidNumberException {
    if (number <= 0) {
        throw new InvalidNumberException(number);
    }
}

class InvalidNumberException extends Exception {
    InvalidNumberException(int number) {
        super("Number must be positive, but it was " + number);
    }
}
```

This example can use `throw` because the method actively raises `InvalidNumberException`, and `throws` because the custom exception is checked.

---

## 6. Choosing a checked or unchecked custom exception

Custom exceptions should represent a meaningful domain or method failure.

Choose a **checked exception** when:

- recovery is reasonable and callers need to make a decision;
- an external operation, file, network, or service can fail predictably; and
- the Java API contract should force callers to handle the failure.

Choose an **unchecked exception** when:

- a method receives invalid arguments or object state;
- the error is a programming mistake;
- it would be unreasonable to force every caller to catch it.

In modern application code, unchecked exceptions are common for validation and domain-rule failures. Do not create a custom exception if an existing exception expresses the problem clearly.

---

## 7. Writing custom exceptions

### Custom unchecked exception

Extend `RuntimeException`:

```java
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(double balance, double amount) {
        super("Insufficient balance: balance=" + balance + ", amount=" + amount);
    }
}
```

Use it:

```java
public void withdraw(double balance, double amount) {
    if (amount > balance) {
        throw new InsufficientBalanceException(balance, amount);
    }
}
```

### Custom checked exception

Extend `Exception`:

```java
public class AccountUnavailableException extends Exception {
    public AccountUnavailableException(String accountId) {
        super("Account is unavailable: " + accountId);
    }

    public AccountUnavailableException(String accountId, Throwable cause) {
        super("Account is unavailable: " + accountId, cause);
    }
}
```

Throw it:

```java
public void openAccount(String accountId) throws AccountUnavailableException {
    try {
        connectToAccountService(accountId);
    } catch (java.io.IOException failure) {
        throw new AccountUnavailableException(accountId, failure);
    }
}
```

### Exception naming and constructors

Good custom exception classes:

- have names ending in `Exception`;
- provide a clear message;
- include a constructor that accepts a cause when wrapping lower-level failures;
- avoid storing passwords or sensitive data in messages; and
- do not include unnecessary constructors unless the API needs them.

When wrapping an exception, use `new HighLevelException(message, originalException)` so the original failure remains available in the stack trace.

---

## 8. Exception chaining

A high-level exception can retain its underlying cause:

```java
try {
    loadConfiguration();
} catch (java.io.IOException exception) {
    throw new ConfigurationException(
        "Application configuration could not be loaded",
        exception
    );
}
```

The custom exception constructor can pass the cause to `RuntimeException` or `Exception`:

```java
public class ConfigurationException extends RuntimeException {
    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

The cause is helpful because it preserves context instead of replacing a low-level failure with a new message.

---

## 9. Reading a stack trace

Consider this output:

```text
Exception in thread "main" java.lang.NumberFormatException: For input string: "abc"
    at java.base/java.lang.Integer.parseInt(Integer.java:652)
    at java.base/java.lang.Integer.parseInt(Integer.java:686)
    at com.example.App.parseAge(App.java:18)
    at com.example.App.main(App.java:6)
```

Read it from top to bottom:

1. `Exception in thread "main"` shows where the failure was in flight.
2. `java.lang.NumberFormatException` is the exception class.
3. `For input string: "abc"` is the application or library's message.
4. `at com.example.App.parseAge(App.java:18)` identifies the first line in the application source that is relevant.
5. Lower lines show the chain of method calls that led to that point.

The first `at com.example...` line is usually the best starting point for application debugging. The lines before it may belong to Java libraries.

### Tracing a caused or wrapped exception

```text
com.example.ConfigurationException: Application configuration could not be loaded
    at com.example.App.load(App.java:25)
Caused by: java.io.IOException: Permission denied
    at com.example.FileLoader.read(FileLoader.java:40)
```

Look for:

- `Caused by:` for the underlying exception;
- `Suppressed:` for errors found while closing resources or cleaning up; and
- the oldest relevant application frame in the causation chain.

`printStackTrace()` prints the full trace to standard error. A logger with a stack-trace/exception parameter is usually better for production code.

---

## 10. Exception-handling decisions

A useful decision process:

1. Can the method continue normally by checking state or an argument?
   - Validate first and throw `IllegalArgumentException` or a domain-specific unchecked exception.
2. Can the caller reasonably recover?
   - Catch at the point where recovery is possible.
3. Is the failure caused by an external resource?
   - Use try-with-resources or catch a checked exception such as `IOException`.
4. Does the method know how to fix or explain the failure?
   - Catch and resolve it.
5. Does only a caller higher in the call chain know how to handle it?
   - Declare `throws` or wrap it in a more appropriate custom exception.

Catch exceptions at the most useful boundary. Do not catch broadly just to prevent a crash: catching `Exception` everywhere makes errors harder to diagnose.

---

## 11. Common beginner mistakes

### Catching `Exception` too early

```java
try {
    runImportantOperation();
} catch (Exception exception) {
    // Too broad: hides which failure occurred.
}
```

Prefer a specific exception when recovery differs.

### Swallowing an exception

```java
try {
    save();
} catch (java.io.IOException exception) {
    // Empty catch block
}
```

An empty catch block hides failure. Log, retry, return a result, or propagate a meaningful exception.

### Catching `Throwable`

Do not catch `Throwable` unless a framework or lifecycle requirement genuinely needs to handle every failure. Application code usually should not handle `Error`.

### Using exceptions for normal control flow

Do not use exceptions to replace ordinary conditions:

```java
// Avoid for normal program logic.
try {
    return list.get(100);
} catch (IndexOutOfBoundsException exception) {
    return null;
}
```

Check the index or collection state first.

### Ignoring resource cleanup

Close streams and connections. Try-with-resources prevents many resource-leak bugs.

---

## 12. Practice exercises

### Exercise 1: Identify exception types

For each line, decide whether the exception is checked or unchecked:

1. `throw new IllegalArgumentException("Bad value");`
2. `Files.readString(Path.of("missing.txt"));`
3. `text.toUpperCase();` when `text` is `null`
4. `Class.forName("MissingClass");`

<details>
<summary>Possible answer</summary>

1. unchecked;
2. checked (`IOException`);
3. unchecked (`NullPointerException`);
4. checked (`ClassNotFoundException`).

</details>

### Exercise 2: Use try-with-resources

Write a method that reads a text file and returns its contents. The method should declare or catch `IOException`.

<details>
<summary>Sample solution</summary>

```java
import java.nio.file.Files;
import java.nio.file.Path;

public static String readText(Path path) throws java.io.IOException {
    try (var reader = Files.newBufferedReader(path)) {
        return reader.lines().reduce("", (all, line) -> all + line + "\n");
    }
}
```

</details>

### Exercise 3: Create a custom exception

Create `AccountLockedException` that extends `RuntimeException`, including a constructor that receives an account ID and produces a useful message.

<details>
<summary>Sample solution</summary>

```java
public class AccountLockedException extends RuntimeException {
    public AccountLockedException(String accountId) {
        super("Account is locked: " + accountId);
    }
}
```

</details>

### Exercise 4: Read a stack trace

Given the following trace, identify the exception, the first application frame, and the likely failing line:

```text
Exception in thread "main" java.lang.ArrayIndexOutOfBoundsException: Index 5 out of bounds for length 3
    at java.base/java.util.Objects.checkIndex(Objects.java:372)
    at com.example.App.findThirdItem(App.java:31)
    at com.example.App.main(App.java:9)
```

<details>
<summary>Possible answer</summary>

The exception is `ArrayIndexOutOfBoundsException`. The first application frame is `com.example.App.findThirdItem(App.java:31)`, so debugging should begin near that line.

</details>
