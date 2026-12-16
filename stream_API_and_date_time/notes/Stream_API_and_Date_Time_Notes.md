# Java Stream API and Date/Time

These notes introduce two Java features that work well together:

- The **Stream API** processes data through a sequence of operations.
- The **`java.time` API** represents and manipulates dates and times.

The examples use Java 8-compatible syntax. The Stream API and `java.time` were both introduced in Java 8.

## 1. Stream API basics

A stream is a sequence of values that you can process. A stream does not store data itself; it obtains values from a **source**, passes them through zero or more **intermediate operations**, and finishes with a **terminal operation**.

```text
source -> intermediate operation(s) -> terminal operation
```

For example:

```java
List<String> names = Arrays.asList("Ava", "Noah", "Mia", "Alexander");

List<String> longNames = names.stream()          // source
        .filter(name -> name.length() > 3)       // intermediate
        .map(String::toUpperCase)                // intermediate
        .collect(Collectors.toList());           // terminal
```

The resulting list is `["ALEXANDER"]`.

### Sources

Common sources include:

```java
List<String> list = Arrays.asList("one", "two");
Stream<String> fromList = list.stream();

Stream<String> fromValues = Stream.of("one", "two");
IntStream numbers = IntStream.range(1, 5); // 1, 2, 3, 4
```

Other sources include sets, arrays (`Arrays.stream(array)`), and I/O APIs that provide streams.

### Intermediate operations

Intermediate operations transform a stream into another stream. They are usually chained together.

| Operation  | Purpose                                                      | Example                        |
| ---------- | ------------------------------------------------------------ | ------------------------------ |
| `filter`   | Keep values matching a condition                             | `.filter(n -> n > 0)`          |
| `map`      | Transform each value                                         | `.map(String::toUpperCase)`    |
| `flatMap`  | Transform each value into a stream, then flatten the streams | `.flatMap(Collection::stream)` |
| `distinct` | Remove duplicate values                                      | `.distinct()`                  |
| `sorted`   | Sort values (or use a comparator)                            | `.sorted()`                    |
| `limit`    | Keep at most the first _n_ values                            | `.limit(10)`                   |
| `skip`     | Ignore the first _n_ values                                  | `.skip(5)`                     |
| `peek`     | Observe values as they pass through, commonly for debugging  | `.peek(System.out::println)`   |

Example with multiple operations:

```java
List<String> words = Arrays.asList("pear", "apple", "fig", "apple");

List<String> result = words.stream()
        .filter(word -> word.length() >= 4)
        .distinct()
        .map(String::toUpperCase)
        .sorted()
        .collect(Collectors.toList());

// result: ["APPLE", "PEAR"]
```

`flatMap` is useful for nested collections. This example turns a list of lists into one stream of words:

```java
List<List<String>> groups = Arrays.asList(
        Arrays.asList("red", "blue"),
        Arrays.asList("green"));

List<String> colors = groups.stream()
        .flatMap(Collection::stream)
        .collect(Collectors.toList());
```

### Terminal operations

A terminal operation produces a result or a side effect and consumes the stream. A stream cannot be reused after a terminal operation.

| Operation                                          | Result or effect                                  |
| -------------------------------------------------- | ------------------------------------------------- |
| `collect(...)`                                     | Gather values into a collection or another result |
| `forEach(...)`                                     | Perform an action for each value                  |
| `count()`                                          | Count values (`long`)                             |
| `min(...)`, `max(...)`                             | Find an extreme value, returned as `Optional`     |
| `findFirst()`, `findAny()`                         | Find a value, returned as `Optional`              |
| `anyMatch(...)`, `allMatch(...)`, `noneMatch(...)` | Test a condition and return `boolean`             |
| `reduce(...)`                                      | Combine values into one result                    |

Examples:

```java
long shortWordCount = words.stream()
        .filter(word -> word.length() < 5)
        .count();

Optional<String> first = words.stream().findFirst();
boolean hasFig = words.stream().anyMatch(word -> word.equals("fig"));

int totalLength = words.stream()
        .mapToInt(String::length)
        .sum();
```

`Optional` represents a result that may be absent. Handle it rather than assuming a match exists:

```java
first.ifPresent(System.out::println);
String firstOrDefault = first.orElse("(no word)");
```

For numeric work, `mapToInt`, `mapToLong`, and `mapToDouble` create primitive streams with operations such as `sum()` and `average()`. An average is an `OptionalDouble`, because the stream might be empty.

## 2. Lazy evaluation

Intermediate operations are **lazy**: defining them does not immediately process the source. Processing starts when a terminal operation is called.

```java
Stream<String> pipeline = words.stream()
        .filter(word -> {
            System.out.println("Checking " + word);
            return word.length() >= 4;
        });

System.out.println("Pipeline created");
long count = pipeline.count(); // The filter runs here.
```

Before `count()` runs, the filter does not print anything. The terminal operation triggers the work.

Streams often process values only as far as necessary. For example, `findFirst()` can stop after it finds a matching value; it need not process the rest of the source.

Important consequences:

- A stream pipeline runs when a terminal operation is invoked, not when it is declared.
- A stream is **single-use**. Create a new stream from the source if you need another pipeline.
- Prefer stateless, side-effect-free operations such as `filter` and `map`. Mutating external variables inside a stream can make the result confusing, especially with parallel streams.
- `peek` is not a substitute for application logic. It is most useful for temporary debugging.
- A stream does not automatically make work faster. Use parallel streams only when the work and data are suitable and you have measured a benefit.

## 3. Collecting and summarizing data

`Collectors` provides reusable collectors for the `collect` terminal operation. Add this import when using them:

```java
import java.util.stream.Collectors;
```

### Collecting into common results

```java
List<String> list = words.stream()
        .collect(Collectors.toList());

Set<String> set = words.stream()
        .collect(Collectors.toSet());

String joined = words.stream()
        .collect(Collectors.joining(", "));
```

`Collectors.toList()` does not promise a particular list implementation or mutability. If the result must be mutable in a specific way, collect explicitly, for example:

```java
List<String> mutableList = words.stream()
        .collect(Collectors.toCollection(ArrayList::new));
```

### Grouping

`groupingBy` groups values using a classification function and returns a `Map`.

```java
Map<Integer, List<String>> wordsByLength = words.stream()
        .collect(Collectors.groupingBy(String::length));
```

The map associates each word length with the words of that length.

You can provide a downstream collector to summarize each group instead of keeping the values:

```java
Map<Integer, Long> countByLength = words.stream()
        .collect(Collectors.groupingBy(
                String::length,
                Collectors.counting()));
```

To group and transform each value in the group:

```java
Map<Integer, Set<String>> wordsByLengthAsSets = words.stream()
        .collect(Collectors.groupingBy(
                String::length,
                Collectors.toSet()));
```

### Partitioning

`partitioningBy` divides values into exactly two groups: those matching a predicate (`true`) and those that do not (`false`).

```java
Map<Boolean, List<String>> byLongWord = words.stream()
        .collect(Collectors.partitioningBy(word -> word.length() >= 5));

List<String> longWords = byLongWord.get(true);
List<String> shorterWords = byLongWord.get(false);
```

Use `groupingBy` for multiple possible categories and `partitioningBy` for a yes/no split.

### Numeric summaries

Use a primitive stream when calculating numeric summaries:

```java
IntSummaryStatistics lengthStats = words.stream()
        .mapToInt(String::length)
        .summaryStatistics();

System.out.println(lengthStats.getCount());
System.out.println(lengthStats.getSum());
System.out.println(lengthStats.getMin());
System.out.println(lengthStats.getMax());
System.out.println(lengthStats.getAverage());
```

To summarize values within groups, use a downstream collector:

```java
Map<Integer, IntSummaryStatistics> statsByLength = words.stream()
        .collect(Collectors.groupingBy(
                String::length,
                Collectors.summarizingInt(String::length)));
```

Other useful downstream collectors include `summingInt`, `averagingInt`, `summarizingInt`, and their `long` and `double` equivalents. For example, `summingInt` adds a numeric property for each group.

### Reducing

`reduce` combines values using an operation, such as addition:

```java
int totalLength = words.stream()
        .map(String::length)
        .reduce(0, Integer::sum);
```

For straightforward numeric totals, `mapToInt(...).sum()` is usually clearer. Use `reduce` when a general combination is needed, and ensure the combining operation is associative (for example, addition) so it works consistently.

## 4. The `java.time` API

The modern date/time API uses separate types for separate concepts. These types are immutable: operations return a new value instead of changing the original.

| Type             | Represents                                         | Example                             |
| ---------------- | -------------------------------------------------- | ----------------------------------- |
| `LocalDate`      | A calendar date, without a time or time zone       | A birthday                          |
| `LocalTime`      | A time of day, without a date or time zone         | A store opening time                |
| `LocalDateTime`  | A date and time, without a time zone               | A local appointment                 |
| `ZonedDateTime`  | A date and time in a named time zone               | An event in `Europe/Paris`          |
| `OffsetDateTime` | A date and time with a UTC offset                  | A timestamp with `+02:00`           |
| `Instant`        | A point on the UTC timeline                        | A machine-generated event timestamp |
| `Period`         | A calendar-based amount in years, months, and days | “One month later”                   |
| `Duration`       | A time-based amount in seconds and nanoseconds     | “90 minutes later”                  |

Choose a type based on what the value means. A `LocalDateTime` does not identify a unique global moment because it has no zone or offset.

### Creating and reading values

```java
LocalDate today = LocalDate.now();
LocalDate launchDay = LocalDate.of(2026, 12, 15);

LocalTime opening = LocalTime.of(9, 30);
LocalDateTime appointment = LocalDateTime.of(launchDay, opening);

ZoneId paris = ZoneId.of("Europe/Paris");
ZonedDateTime parisAppointment = appointment.atZone(paris);

Instant now = Instant.now();
```

Read components with methods such as `getYear()`, `getMonth()`, `getDayOfMonth()`, `getHour()`, and `getMinute()`. Months are represented by `Month` values, such as `Month.DECEMBER`.

### Parsing and formatting

ISO formats are supported by default:

```java
LocalDate date = LocalDate.parse("2026-12-15");
LocalDateTime dateTime = LocalDateTime.parse("2026-12-15T09:30:00");

String standard = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
```

For a custom format, create a formatter:

```java
DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("MMM d, uuuu");

LocalDate parsed = LocalDate.parse("Dec 15, 2026", formatter);
String display = parsed.format(formatter);
```

Use `uuuu` for the proleptic year in patterns. Pattern letters are case-sensitive: for example, `MM` is a month, while `mm` is a minute.

### Adding, subtracting, and comparing

Date/time values are immutable, so keep the returned value:

```java
LocalDate nextWeek = today.plusWeeks(1);
LocalDate previousDay = today.minusDays(1);
LocalTime later = opening.plusHours(2);

boolean isBefore = today.isBefore(launchDay);
boolean sameDate = today.isEqual(launchDay);
```

For `LocalDate`, methods such as `isBefore` and `isAfter` compare calendar dates. `equals` checks whether two values are equal, including all their represented components.

### Periods and durations

Use `Period` for calendar-based differences and adjustments:

```java
LocalDate start = LocalDate.of(2026, 1, 31);
LocalDate oneMonthLater = start.plus(Period.ofMonths(1));

Period calendarDifference = Period.between(start, LocalDate.of(2026, 3, 5));
```

Adding a month follows calendar rules. Since February does not have a 31st day, adding one month to January 31 adjusts to a valid date in February.

Use `Duration` for elapsed time:

```java
Duration meetingLength = Duration.ofMinutes(90);

Instant meetingStart = Instant.now();
Instant meetingEnd = meetingStart.plus(meetingLength);
Duration elapsed = Duration.between(meetingStart, meetingEnd);
```

`Period.between` is intended for date-based differences. `Duration.between` measures elapsed time between time-based values such as `Instant` or `LocalTime`. Use the type that matches the question: “one calendar day later” can differ from “24 hours later” around a daylight-saving transition.

### Time zones and daylight saving

A named region zone (such as `America/New_York`) contains the rules for that location, including daylight-saving changes. An offset such as `-05:00` is only a fixed difference from UTC and does not carry the full region rules.

```java
ZonedDateTime localEvent =
        ZonedDateTime.of(2026, 12, 15, 9, 30, 0, 0,
                ZoneId.of("America/New_York"));

Instant eventOnTimeline = localEvent.toInstant();
ZonedDateTime shownInTokyo =
        eventOnTimeline.atZone(ZoneId.of("Asia/Tokyo"));
```

For events that must happen at a real moment, store an `Instant` (or a zoned/offset date-time) and use a `ZoneId` when displaying it locally. For a birthday or all-day deadline, a `LocalDate` is usually more appropriate.

## 5. Combining streams with date/time

Streams can filter and summarize date/time values like other objects:

```java
List<LocalDate> deadlines = Arrays.asList(
        LocalDate.of(2026, 12, 10),
        LocalDate.of(2026, 12, 15),
        LocalDate.of(2027, 1, 5));

LocalDate today = LocalDate.now();

List<LocalDate> upcoming = deadlines.stream()
        .filter(date -> !date.isBefore(today))
        .sorted()
        .collect(Collectors.toList());
```

The filter includes today because it rejects only dates before today. To exclude today as well, use `date.isAfter(today)`.

## 6. Common mistakes to avoid

- **Expecting a stream to run immediately:** intermediate operations are lazy; add a terminal operation.
- **Reusing a stream:** a terminal operation consumes it. Start a new stream from the source for another result.
- **Changing external state in a pipeline:** prefer transformations and collectors over side effects.
- **Assuming `toList()` has a particular implementation:** use `toCollection(ArrayList::new)` if a mutable `ArrayList` is required.
- **Using `LocalDateTime` for a global timestamp:** it has no time zone. Use `Instant` or a zoned/offset type for a moment on the timeline.
- **Treating a month as a fixed number of days:** use `Period` for calendar months and `Duration` for elapsed time.
- **Assuming every day has 24 elapsed hours:** daylight-saving transitions can make a local calendar day shorter or longer.
- **Forgetting immutability:** assign the result of `plus...`, `minus...`, or similar methods.
- **Confusing date and time pattern letters:** `MM` means month; `mm` means minute.

## 7. A practical checklist

When building a stream:

1. Identify the source.
2. Decide which values to keep with `filter`.
3. Transform values with `map` or `flatMap`.
4. Choose a terminal operation that matches the result you need.
5. If collecting, select a suitable `Collector` such as `toList`, `groupingBy`, `partitioningBy`, or `summarizingInt`.
6. Remember that evaluation starts at the terminal operation and the stream is then consumed.

When working with date/time:

1. Decide whether you need a date, a local clock time, a local date-time, or a global moment.
2. Include a `ZoneId` when regional time-zone rules matter.
3. Use `Period` for calendar amounts and `Duration` for elapsed time.
4. Parse external text with an appropriate `DateTimeFormatter`.
5. Keep the new value returned by each immutable operation.
