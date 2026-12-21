# Sets and Maps in Java

This guide covers two collection types you will use often:

- A **Set** stores distinct values.
- A **Map** stores associations between keys and values.

By the end, you should be able to choose an implementation based on its ordering and performance, use common `Map` methods, describe how a `HashMap` stores and finds an entry, and build a word-frequency counter.

## 1. The basic idea

### Set: a collection of unique values

A `Set` does not keep duplicate elements. Adding a value that is already present does not add another copy.

```java
Set<String> names = new HashSet<>();
names.add("Maya");
names.add("Leo");
names.add("Maya");

System.out.println(names.size()); // 2
```

Use a set when the important question is whether a value is present, or when you want to remove duplicates.

### Map: keys associated with values

A `Map<K, V>` associates each key with one value. Keys are unique; values do not have to be.

```java
Map<String, Integer> ages = new HashMap<>();
ages.put("Maya", 28);
ages.put("Leo", 28);
ages.put("Maya", 29); // Replaces Maya's previous value

System.out.println(ages.size()); // 2 keys
System.out.println(ages.get("Maya")); // 29
```

Use a map when you want to look up information by a key, such as a username-to-profile association or a word-to-count association.

The examples in this guide need these imports:

```java
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
```

## 2. Choose an implementation: order and performance

The three everyday choices are hash-based, insertion-ordered, and sorted collections.

| What you need | Set | Map | Iteration order | Typical basic-operation cost |
|---|---|---|---|---|
| Fast membership or key lookup; order does not matter | `HashSet` | `HashMap` | No guaranteed order | Average O(1) |
| Remember the order items were added | `LinkedHashSet` | `LinkedHashMap` | Insertion order | Average O(1) |
| Keep items sorted | `TreeSet` | `TreeMap` | Sorted order | O(log n) |

These are typical performance descriptions, not promises about the exact time each operation will take. Hash-based collections can be slower when many values collide, and real performance depends on the data and workload.

### `HashSet` and `HashMap`

Choose these when you mainly need quick membership tests or lookups and do not need a particular iteration order.

```java
Set<String> visited = new HashSet<>();
visited.add("page-1");
visited.add("page-2");

if (visited.contains("page-1")) {
    System.out.println("Already visited");
}
```

Do not rely on the order printed by a `HashSet` or the order in which a `HashMap` returns entries. That order is not guaranteed and may change as the collection changes.

### `LinkedHashSet` and `LinkedHashMap`

Choose these when you need hash-based lookup and also want to iterate in insertion order.

```java
Set<String> steps = new LinkedHashSet<>();
steps.add("start");
steps.add("middle");
steps.add("finish");

System.out.println(steps); // [start, middle, finish]
```

Adding a duplicate does not move it to a new position; the set still contains only one copy.

### `TreeSet` and `TreeMap`

Choose these when you need elements or keys to stay sorted. By default, sorting uses the elements' natural order. You can also supply a `Comparator` to define a different order.

```java
Set<String> sortedNames = new TreeSet<>();
sortedNames.add("Maya");
sortedNames.add("Ari");
sortedNames.add("Leo");

System.out.println(sortedNames); // [Ari, Leo, Maya]
```

Tree collections need to be able to compare their elements (or receive a comparator). Adding values that compare as equal to a `TreeSet` keeps only one of them. A `TreeMap` similarly treats keys that compare as equal as the same key.

### A quick decision guide

Ask yourself:

1. **Do I need unique elements or key-based lookup?** Use a `Set` for the first; a `Map` for the second.
2. **Does order not matter?** Start with `HashSet` or `HashMap`.
3. **Must I preserve the order values were added?** Use `LinkedHashSet` or `LinkedHashMap`.
4. **Must I keep values or keys sorted?** Use `TreeSet` or `TreeMap`.

Do not choose a sorted collection only because sorted output looks nice once. If sorting is needed only for a final display, a hash-based collection may be simpler and faster for the work in between.

## 3. Everyday `Map` operations

### Add and replace with `put`

`put(key, value)` adds a new association or replaces the value for a key that is already present. It returns the previous value, or `null` if there was no previous mapping.

```java
Map<String, String> capitals = new HashMap<>();
capitals.put("Canada", "Ottawa");
capitals.put("Japan", "Tokyo");
capitals.put("Canada", "Ottawa"); // Replaces the existing value
```

### Read with `get` and `getOrDefault`

`get(key)` returns the value, or `null` if the key is not mapped. If `null` could be a valid stored value, use `containsKey` to tell the two cases apart.

```java
String capital = capitals.get("Japan");
boolean hasJapan = capitals.containsKey("Japan");
```

`getOrDefault(key, defaultValue)` is handy when a missing key should have a simple fallback:

```java
Map<String, Integer> points = new HashMap<>();
int mayaPoints = points.getOrDefault("Maya", 0);
```

This reads the default but does **not** insert it into the map.

### Check and remove

```java
if (capitals.containsKey("Canada")) {
    System.out.println("Canada is in the map");
}

capitals.remove("Japan");
```

Use `containsKey` to ask whether a key exists. Checking `map.get(key) != null` is not always equivalent, because a map may allow a key to be explicitly associated with `null`.

### Visit every mapping

Use `entrySet()` when you need both the key and its value. Each item is a `Map.Entry<K, V>`.

```java
for (Map.Entry<String, String> entry : capitals.entrySet()) {
    System.out.println(entry.getKey() + " -> " + entry.getValue());
}
```

Use `keySet()` when you only need keys, and `values()` when you only need values:

```java
for (String country : capitals.keySet()) {
    System.out.println(country);
}
```

### Update a value only when needed

`putIfAbsent(key, value)` adds a mapping only when the key is absent (or currently mapped to `null`).

```java
Map<String, String> settings = new HashMap<>();
settings.putIfAbsent("language", "English");
```

`computeIfAbsent(key, function)` computes and stores a value only when there is no non-null value for that key. It is especially useful when the value is a collection:

```java
Map<String, Set<String>> coursesByStudent = new HashMap<>();

coursesByStudent
        .computeIfAbsent("Maya", name -> new HashSet<>())
        .add("Java");
```

If Maya has no set yet, the map creates one, stores it, and then adds `"Java"` to it.

### Be aware of mutable versus immutable maps

Maps made with `new HashMap<>()` and similar constructors can be changed. `Map.of(...)` is a convenient way to make a small, unmodifiable map:

```java
Map<String, Integer> medalPlaces = Map.of(
        "gold", 1,
        "silver", 2
);
```

Calling `put` or `remove` on that map throws `UnsupportedOperationException`. `Map.of` also does not allow null keys or values.

## 4. How a `HashMap` stores and finds entries

A `HashMap` is built to locate a value by its key without scanning every entry. The central idea is to use the key's hash code to choose a **bucket**.

The exact internal details can vary between Java versions. The following describes the general process and the behavior of common modern Java implementations.

### Storing an entry with `put(key, value)`

Suppose we run:

```java
Map<String, Integer> scores = new HashMap<>();
scores.put("Maya", 95);
```

Here is the process, step by step:

1. **The map checks the key.** A `HashMap` allows one `null` key. For a non-null key such as `"Maya"`, it asks the key for its `hashCode()`.
2. **The hash is spread.** The map transforms the hash bits so that differences in the original hash are more useful when choosing a bucket.
3. **A bucket is selected.** The map uses the hash and the current table size to calculate an array index. In common implementations, this is equivalent to `(table length - 1) & hash`.
4. **The entry goes into that bucket.** If the bucket is empty, the map stores an entry there. The entry contains the key, value, hash, and a link to another entry if needed.
5. **The map checks for an existing key.** If the bucket already has entries, the map compares hashes and then uses `equals()` to decide whether an existing entry has the same key. If it does, `put` replaces that entry's value. Otherwise, it adds another entry to the bucket.
6. **The table may grow.** When the number of entries passes the map's capacity threshold, the map resizes its table and redistributes entries among buckets. The default load factor is `0.75`, which helps balance space use and collisions.

Two different keys can have the same hash code or land in the same bucket. This is called a **collision**. A collision does not mean that one mapping overwrites another: the map checks key equality to distinguish them. Common modern implementations keep colliding entries together in a bucket and may turn a long bucket into a tree under certain conditions.

### Finding an entry with `get(key)`

Now suppose we run:

```java
int score = scores.get("Maya");
```

The map follows the corresponding lookup process:

1. It gets and spreads the lookup key's hash code.
2. It calculates the bucket index using the current table size.
3. It examines entries in that bucket, first using the stored hash as a quick check and then using `equals()` to compare keys.
4. When it finds an equal key, it returns that entry's value. If no equal key is in the bucket, `get` returns `null`.

That is why hash-based lookup is typically O(1) on average: it usually examines only a small number of entries, not the entire map. Heavy collisions can make it slower.

### The `equals` and `hashCode` rule for keys

For a map to find keys reliably, a key class must follow this rule:

> If two keys are equal according to `equals()`, they must return the same `hashCode()`.

The reverse does not have to be true: two unequal keys may share a hash code, and the map uses `equals()` to tell them apart.

Prefer immutable keys. If a key's fields used by `equals()` or `hashCode()` change after it is put into a `HashMap`, the map may search a different bucket than the one holding the entry. For example, `String` is a safe, immutable key type.

## 5. Build a word-frequency counter

A word-frequency counter maps each word to the number of times it appears. That makes a `Map<String, Integer>` a natural fit:

- **Key:** a normalized word
- **Value:** the number of times that word has appeared

This complete example lowercases the text, splits on characters that are not letters or digits, counts each word, and prints the results in alphabetical order.

```java
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class WordFrequency {
    public static void main(String[] args) {
        String text = "Java is fun. Java is useful, and Java is popular!";

        Map<String, Integer> counts = new HashMap<>();
        String[] words = text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+");

        for (String word : words) {
            if (!word.isEmpty()) {
                counts.merge(word, 1, Integer::sum);
            }
        }

        // A TreeMap makes the printed output alphabetical.
        Map<String, Integer> sortedCounts = new TreeMap<>(counts);
        for (Map.Entry<String, Integer> entry : sortedCounts.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
}
```

Expected output:

```text
and: 1
fun: 1
is: 3
java: 3
popular: 1
useful: 1
```

### Understand the counting line

```java
counts.merge(word, 1, Integer::sum);
```

`merge` checks the map for `word`:

- If the word has no value yet, it stores `1`.
- If the word already has a count, it combines the old count with `1`.
- `Integer::sum` means “add the two integer values.”

For example, the first `"java"` stores `java -> 1`; the next one updates it to `java -> 2`; the third updates it to `java -> 3`.

You can write the same update with `getOrDefault` and `put`:

```java
int oldCount = counts.getOrDefault(word, 0);
counts.put(word, oldCount + 1);
```

Both approaches work. `merge` expresses the “add one to this key's count” operation directly.

### Think about text-normalization choices

- Converting to lowercase means `"Java"` and `"java"` count as the same word. For language-sensitive text, use `toLowerCase(Locale.ROOT)` for consistent, locale-independent lowercasing.
- The split pattern treats punctuation and whitespace as separators and keeps letters and digits. Real-world text processing may need extra rules for apostrophes, hyphens, accents, or languages that do not separate words with spaces.
- A `HashMap` is suitable for counting because output order is not important during counting. This example copies the result to a `TreeMap` only to make the final display alphabetical.

## 6. Quick recap

- Use a **Set** for distinct values; use a **Map** for key-to-value associations.
- Start with `HashSet` or `HashMap` when you want typical fast operations and do not need a particular order.
- Choose `LinkedHashSet` or `LinkedHashMap` for insertion order, and `TreeSet` or `TreeMap` for sorted order.
- Use `entrySet()` to loop over keys and values together.
- Use `getOrDefault`, `putIfAbsent`, `computeIfAbsent`, and `merge` to express common map updates clearly.
- A `HashMap` uses a key's hash to find a bucket, then uses equality to find the exact key.
- Keys that are equal must have equal hash codes; immutable keys are safest.
- Word counting is a practical `Map` use: each word is a key and its frequency is the value.
