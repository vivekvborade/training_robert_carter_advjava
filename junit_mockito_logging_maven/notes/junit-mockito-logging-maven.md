# Java Unit Testing, Mockito, Logging, and Maven

These notes introduce a practical workflow for writing unit tests with JUnit 5, replacing test doubles with Mockito mocks, logging with SLF4J and Logback, and managing a Java project with Maven.

## 1. Maven project layout

Maven expects a standard directory structure:

```text
src/
  main/
    java/        application source
    resources/   application configuration, such as logback.xml
  test/
    java/        test source
    resources/   test-only files
pom.xml
```

Keep production code in `src/main` and tests in `src/test`. Maven compiles them separately, and test-scoped libraries are not included in the application's runtime dependencies.

## 2. JUnit 5 basics

JUnit Jupiter is the JUnit 5 programming model. A test method is usually a `void` method annotated with `@Test`. Use assertions to compare the expected result with the actual result.

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CalculatorTest {
    @Test
    void addsTwoNumbers() {
        int result = 2 + 3;

        assertEquals(5, result);
    }
}
```

Put tests in the same package as the code they test when that makes package-private access useful. Name test classes after the production class, for example `CalculatorTest`.

### Common assertions

```java
assertEquals(expected, actual);
assertNotEquals(unexpected, actual);
assertTrue(condition);
assertFalse(condition);
assertNull(value);
assertNotNull(value);
assertSame(expectedObject, actualObject);
```

Put the expected value first in `assertEquals`. A short message can help explain a failure:

```java
assertEquals(5, result, "The total should include both values");
```

### Lifecycle methods

Lifecycle methods let you set up or clean up state around tests:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class CounterTest {
    private Counter counter;

    @BeforeEach
    void setUp() {
        counter = new Counter();
    }

    @AfterEach
    void tearDown() {
        // Close or release a resource here if the test created one.
    }

    @Test
    void startsAtZero() {
        assertEquals(0, counter.value());
    }
}
```

- `@BeforeEach` runs before every test method.
- `@AfterEach` runs after every test method.
- `@BeforeAll` and `@AfterAll` run once per test class. Their methods are normally `static`.

Prefer a fresh, simple setup for each test. Shared mutable state can make tests order-dependent.

### Parameterized tests

Use a parameterized test to run the same behavior with several input and expected-output pairs:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CalculatorTest {
    @ParameterizedTest
    @CsvSource({
        "2, 3, 5",
        "0, 4, 4",
        "-2, 2, 0"
    })
    void addsNumbers(int left, int right, int expected) {
        assertEquals(expected, left + right);
    }
}
```

Other useful sources include `@ValueSource` for a list of single values and `@MethodSource` when test data is more complex. Each row is reported as a separate test invocation.

### Testing exceptions with `assertThrows`

Use `assertThrows` to verify that an operation rejects invalid input. It returns the exception, so its message or other details can also be checked:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class QuantityTest {
    @Test
    void rejectsNegativeQuantity() {
        IllegalArgumentException error = assertThrows(
            IllegalArgumentException.class,
            () -> new Quantity(-1)
        );

        assertEquals("quantity must not be negative", error.getMessage());
    }
}
```

The lambda should contain only the operation expected to throw. Otherwise, an unrelated exception from test setup could make the test pass accidentally.

## 3. Isolating dependencies with Mockito

A unit test should focus on one unit of behavior. Replace collaborators such as repositories, clients, or gateways with mocks so the test does not need a database or network.

Example production code:

```java
interface InventoryRepository {
    int availableFor(String sku);
}

class OrderService {
    private final InventoryRepository inventory;

    OrderService(InventoryRepository inventory) {
        this.inventory = inventory;
    }

    int reserve(String sku, int requested) {
        if (requested <= 0) {
            throw new IllegalArgumentException("requested quantity must be positive");
        }

        return Math.min(inventory.availableFor(sku), requested);
    }
}
```

Example test using a Mockito mock:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private InventoryRepository inventory;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(inventory);
    }

    @Test
    void reservesNoMoreThanIsAvailable() {
        when(inventory.availableFor("book-1")).thenReturn(3);

        int reserved = service.reserve("book-1", 5);

        assertEquals(3, reserved);
        verify(inventory).availableFor("book-1");
    }

    @Test
    void rejectsZeroRequestedQuantityWithoutCallingRepository() {
        assertThrows(
            IllegalArgumentException.class,
            () -> service.reserve("book-1", 0)
        );

        org.mockito.Mockito.verifyNoInteractions(inventory);
    }
}
```

Mockito patterns:

- `@Mock` creates a mock; `@ExtendWith(MockitoExtension.class)` initializes it for JUnit 5.
- `when(mock.method(...)).thenReturn(value)` configures a response.
- `verify(mock).method(...)` checks an interaction when that interaction is part of the behavior being tested.
- `verifyNoInteractions(mock)` checks that the code did not call a dependency.

Prefer constructor injection in production classes. Avoid mocking the class under test; create the real class and mock its collaborators. Do not verify every internal call: assert the result or observable behavior first, and verify interactions only when they matter.

## 4. SLF4J and Logback instead of `System.out`

`System.out.println` is not a logging system: it has no log levels, configurable destinations, or consistent formatting. Use SLF4J as the logging API and Logback as its implementation.

```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    void process(String orderId) {
        log.info("Processing order {}", orderId);
    }
}
```

Use `{}` placeholders instead of building messages with string concatenation. Common levels, from least to most severe, are `TRACE`, `DEBUG`, `INFO`, `WARN`, and `ERROR`. Choose a level that fits the message; avoid logging sensitive data.

For an exception, pass the exception as the final argument so the logger records its stack trace:

```java
try {
    processOrder(orderId);
} catch (RuntimeException exception) {
    log.error("Could not process order {}", orderId, exception);
}
```

A simple `src/main/resources/logback.xml` configuration:

```xml
<configuration>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%date %-5level [%thread] %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="CONSOLE" />
    </root>
</configuration>
```

Logback's console appender writes to the console, but application code now uses a configurable logging API rather than printing directly. In unit tests, usually assert the method's result or collaborator interaction instead of capturing console output. Test log events only when logging itself is a requirement.

## 5. Maven dependencies and scopes

Add libraries to `pom.xml`. The following versions are example pins, not a claim that they are the latest; use versions approved for the project and keep related SLF4J/Logback versions compatible.

```xml
<properties>
    <maven.compiler.release>17</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <junit.version>5.11.4</junit.version>
    <mockito.version>5.15.2</mockito.version>
    <slf4j.version>2.0.16</slf4j.version>
    <logback.version>1.5.16</logback.version>
</properties>

<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
    </dependency>
    <dependency>
        <groupId>org.mockito</groupId>
        <artifactId>mockito-junit-jupiter</artifactId>
        <version>${mockito.version}</version>
        <scope>test</scope>
    </dependency>

    <dependency>
        <groupId>org.slf4j</groupId>
        <artifactId>slf4j-api</artifactId>
        <version>${slf4j.version}</version>
    </dependency>
    <dependency>
        <groupId>ch.qos.logback</groupId>
        <artifactId>logback-classic</artifactId>
        <version>${logback.version}</version>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

Dependency scopes control where a dependency is available:

| Scope               | Available for                                             | Typical use                                             |
| ------------------- | --------------------------------------------------------- | ------------------------------------------------------- |
| `compile` (default) | main compile, test compile/run, and runtime               | Production APIs used by application code                |
| `provided`          | compile and test, but expected from the runtime/container | APIs supplied by an application server                  |
| `runtime`           | test and runtime, but not main compilation                | Logging implementation such as Logback                  |
| `test`              | test compile and test runtime only                        | JUnit and Mockito                                       |
| `system`            | compile and runtime from a fixed local path               | Avoid; it is not portable or resolved from a repository |
| `import`            | dependency management only, for a BOM                     | Centralize versions from a bill of materials            |

Use the narrowest scope that matches how the code uses a dependency. A test library should not be packaged as an application dependency.

## 6. Maven lifecycle and common commands

Maven runs lifecycle phases in order. Asking for a later phase runs the earlier phases first.

| Phase      | Purpose                                                                |
| ---------- | ---------------------------------------------------------------------- |
| `validate` | Check that the project is valid and required information is present    |
| `compile`  | Compile main source                                                    |
| `test`     | Compile and run tests                                                  |
| `package`  | Create the JAR or other package after tests pass                       |
| `verify`   | Run checks configured to verify the package                            |
| `install`  | Put the package in the local Maven repository for other local projects |
| `deploy`   | Publish the package to a configured remote repository                  |

`clean` is a separate lifecycle; it removes generated output such as `target/`. Common commands:

```text
mvn clean test
mvn clean package
mvn verify
mvn install
```

For reliable JUnit 5 discovery, use a recent Maven Surefire Plugin. Example plugin configuration:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.5.2</version>
        </plugin>
    </plugins>
</build>
```

Run `mvn test` to execute tests during development, then `mvn verify` before treating the build as validated. Maven downloads declared dependencies and plugins from configured repositories as needed.

## Quick checklist

- Each test checks one behavior with clear expected results.
- Setup is independent between tests; exceptions are checked with `assertThrows`.
- Parameterized tests cover multiple meaningful input cases without copy-pasted methods.
- Mockito replaces external collaborators, not the class under test.
- Application code logs through SLF4J; Logback provides the runtime implementation.
- JUnit and Mockito use `test` scope; runtime-only implementations use `runtime` scope.
- Maven tests pass before packaging or publishing the project.
