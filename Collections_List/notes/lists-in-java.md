# Lists in Java

This guide introduces Java lists: what they are, how they fit into the Collections Framework, how `ArrayList` and `LinkedList` differ, and how to work with and modify lists safely.

> **Java version:** Most examples use features available in Java 8. The `List.of(...)` examples require Java 9 or later.

## 1. Why the Collections Framework exists

Programs often need to keep groups of values: names, orders, scores, or search results. You could store values in an array, but arrays have a fixed length and offer only a small set of built-in operations. You would otherwise have to write and maintain your own resizing, searching, sorting, and iteration code.

The **Java Collections Framework** provides:

- Common data structures, such as lists, sets, queues, and maps.
- Interfaces that describe what a data structure can do, independently of how it stores data.
- Reusable algorithms and helpers, such as sorting and reversing.
- A consistent way to iterate over groups of objects.

For example, code that accepts a `List<String>` can work with an `ArrayList<String>` or a `LinkedList<String>` without changing the method's parameter type.

## 2. How the main interfaces fit together

The core hierarchy for lists is:

```text
Iterable<E>
    └── Collection<E>
          └── List<E>
                ├── ArrayList<E>
                └── LinkedList<E>
```

- **`Iterable<E>`**: provides the ability to get an iterator. This is what makes the enhanced `for` loop possible.
- **`Collection<E>`**: represents a group of elements and defines common operations such as `add`, `remove`, `contains`, and `size`.
- **`List<E>`**: a collection with a defined order, integer indexes, and (usually) permission for duplicate elements.
- **`ArrayList<E>`** and **`LinkedList<E>`**: concrete classes that implement the `List` interface using different internal structures.

`LinkedList<E>` also implements `Deque<E>`, so it can be used as a queue or double-ended queue. That does not make it the best choice for every list.

### A separate branch: `Map`

`Map<K, V>` stores key/value pairs, for example a student ID mapped to a student name. A map is part of the Collections Framework, but it does **not** extend `Collection`; it has a different API and data model.

### Program to the interface

Declare variables and method parameters using the interface when possible:

```java
import java.util.ArrayList;
import java.util.List;

List<String> names = new ArrayList<>();
names.add("Ada");
names.add("Grace");
```

The variable's type (`List<String>`) describes the operations the code needs. The object (`ArrayList<String>`) determines the implementation. This makes it easier to replace the implementation later.

## 3. Basic `List` operations

```java
List<String> names = new ArrayList<>();

names.add("Ada");              // Add at the end
names.add(0, "Grace");         // Insert at index 0; existing elements shift right

String first = names.get(0);   // Read by index
names.set(0, "Katherine");     // Replace; returns the old value

int count = names.size();
boolean hasAda = names.contains("Ada");

names.remove(0);               // Remove the element at index 0
names.remove("Ada");           // Remove the first matching value
```

Indexes start at `0`. A valid index for reading, replacing, or removing an element is from `0` through `size() - 1`. Inserting is also allowed at `size()` to add at the end. An invalid index causes an `IndexOutOfBoundsException`.

### The `remove` overload trap

For `List<Integer>`, these calls mean different things:

```java
List<Integer> numbers = new ArrayList<>(List.of(10, 20, 30));

numbers.remove(1);                    // Removes the element at index 1 (20)
numbers.remove(Integer.valueOf(10));  // Removes the value 10
```

`remove(int)` removes by index; `remove(Object)` removes a matching value. Use `Integer.valueOf(...)` when you specifically mean to remove an integer value.

## 4. Choosing `ArrayList` or `LinkedList`

Both classes preserve order and allow duplicates. Their internal storage leads to different performance characteristics.

### `ArrayList`: a resizable array

An `ArrayList` stores elements in an array. When the internal array fills up, Java allocates a larger array and copies the existing references into it.

Typical performance:

| Operation                                     |                       Typical cost |
| --------------------------------------------- | ---------------------------------: |
| Read or replace by index (`get`, `set`)       |                               O(1) |
| Add to the end                                |                     Amortized O(1) |
| Insert or remove near the beginning or middle | O(n), because later elements shift |
| Search by value (`contains`, `indexOf`)       |                               O(n) |

“Amortized O(1)” means most appends are constant-time, although an occasional append takes longer when the backing array must grow.

### `LinkedList`: a doubly linked chain

A `LinkedList` stores each element in a node. Each node links to the previous and next nodes. The list keeps references to its first and last nodes.

Typical performance:

| Operation                                                     | Typical cost |
| ------------------------------------------------------------- | -----------: |
| Read or replace by index (`get`, `set`)                       |         O(n) |
| Add or remove at either end                                   |         O(1) |
| Insert or remove through an iterator already at that position |         O(1) |
| Find an element or reach an arbitrary index                   |         O(n) |

An indexed operation such as `get(i)` must walk through nodes to reach the requested position. Finding the position can therefore take O(n), even though changing links once the node is found is quick.

### Practical rule

Use **`ArrayList` by default** for most lists. It is usually the better choice when code frequently reads by index, loops over every element, or appends elements.

Consider **`LinkedList`** when the program frequently adds or removes elements at the ends, or frequently changes elements through an iterator positioned at the change. Do not choose it just because you expect “many inserts”: finding an arbitrary insertion point is still O(n), and each node also has extra memory overhead.

If you primarily need queue or stack operations, consider declaring the variable using `Deque<E>` and selecting an implementation based on the operations and performance you need.

## 5. Iterating over a list

### Enhanced `for` loop

Use this when you need to read each element and do not need its index:

```java
for (String name : names) {
    System.out.println(name);
}
```

### Index-based loop

Use this when the index is important. It works efficiently with `ArrayList`. Repeated indexed access on a `LinkedList` can make the whole loop O(n²), because each `get(i)` may walk from an end of the chain.

```java
for (int i = 0; i < names.size(); i++) {
    System.out.println(i + ": " + names.get(i));
}
```

### Iterator

An iterator visits elements in order and can remove the current element safely:

```java
Iterator<String> iterator = names.iterator();
while (iterator.hasNext()) {
    String name = iterator.next();
    System.out.println(name);
}
```

Remember to call `next()` only when `hasNext()` is true. Calling `next()` after the end throws `NoSuchElementException`.

## 6. Modifying a list safely while iterating

### Why removing inside an enhanced `for` loop is unsafe

This is a common mistake:

```java
for (String name : names) {
    if (name.isEmpty()) {
        names.remove(name); // Do not structurally modify the list this way
    }
}
```

The enhanced `for` loop uses an iterator behind the scenes. Removing directly from the list bypasses that iterator's tracking. The program may throw `ConcurrentModificationException`. This is a fail-fast bug signal, not a synchronization mechanism and not a guarantee that every unsafe change will be detected.

### Option 1: use `Iterator.remove()`

Use this when your removal decision depends on each item as you examine it:

```java
Iterator<String> iterator = names.iterator();
while (iterator.hasNext()) {
    String name = iterator.next();
    if (name.isEmpty()) {
        iterator.remove();
    }
}
```

Call `iterator.remove()` only after a successful `next()`, and at most once for each `next()`.

### Option 2: use `removeIf` (Java 8+)

For a simple condition, `removeIf` is often the clearest option:

```java
names.removeIf(String::isEmpty);
```

Or use a lambda when the condition needs more explanation:

```java
names.removeIf(name -> name.length() < 3);
```

### Option 3: use `ListIterator` to add or replace while traversing

`ListIterator` can move forward and backward, replace the last returned element, or insert an element at the current position:

```java
ListIterator<String> iterator = names.listIterator();
while (iterator.hasNext()) {
    String name = iterator.next();
    if (name.equals("Ada")) {
        iterator.set("Ada Lovelace"); // Replace the last element returned
    }
    if (name.equals("Grace")) {
        iterator.add("Katherine");    // Insert at the iterator's current position
    }
}
```

As with `Iterator.remove()`, use `set` and `remove` only after `next()` or `previous()` has returned an element. An iterator's own modification methods keep its traversal state consistent.

### Structural changes and concurrency

Adding or removing list elements while an iterator is active is a **structural modification**. Prefer the iterator's own modification methods or a list operation such as `removeIf`. Fail-fast behavior does not make ordinary lists thread-safe; use appropriate synchronization or a concurrent collection if multiple threads must modify shared data.

## 7. The `Collections` utility class

`java.util.Collections` is a class of static helper methods for collections. It is different from the `Collection` interface and the `Collections` Framework as a whole.

```java
import java.util.Collections;
import java.util.List;

List<String> names = new ArrayList<>(List.of("Grace", "Ada", "Katherine"));

Collections.sort(names);                     // Natural order
Collections.reverse(names);                   // Reverse the current order
Collections.shuffle(names);                   // Randomize the current order
int occurrences = Collections.frequency(names, "Ada");
```

To sort by a specific rule, use a comparator:

```java
names.sort(Comparator.comparingInt(String::length));
```

Some other useful methods include:

- `Collections.min(list)` and `Collections.max(list)` find the smallest or largest element according to its natural order.
- `Collections.binarySearch(list, value)` searches a **sorted** list. The result is the index when found; if not found, it returns a negative insertion-point encoding. Sorting with the same ordering is a precondition.
- `Collections.unmodifiableList(list)` creates a read-only **view** of a list (explained below).
- `Collections.emptyList()` returns an empty list that cannot be modified.

Methods such as `sort`, `reverse`, and `shuffle` rearrange the supplied list. The list must support the relevant modification operation.

## 8. Mutable, fixed-size, and immutable lists

These terms describe whether the list itself can be changed. They do not automatically make the objects stored inside it immutable.

### A mutable list

Use a mutable list when elements need to be added, removed, or replaced:

```java
List<String> mutable = new ArrayList<>(List.of("Ada", "Grace"));
mutable.add("Katherine");
mutable.set(0, "Augusta");
```

`new ArrayList<>(...)` creates a new, modifiable list containing the supplied elements.

### `Arrays.asList`: fixed size, backed by an array

`Arrays.asList(...)` returns a list backed by an array. You can replace an element with `set`, and changes are visible through the original array, but you cannot change the list's size with `add` or `remove`.

```java
String[] namesArray = {"Ada", "Grace"};
List<String> namesView = Arrays.asList(namesArray);

namesView.set(0, "Augusta"); // Also changes namesArray[0]
// namesView.add("Katherine"); // UnsupportedOperationException
```

Make a copy if you need to grow or shrink the list:

```java
List<String> namesCopy = new ArrayList<>(Arrays.asList(namesArray));
namesCopy.add("Katherine");
```

### `List.of`: unmodifiable list (Java 9+)

`List.of(...)` creates an unmodifiable list:

```java
List<String> fixed = List.of("Ada", "Grace");
// fixed.add("Katherine"); // UnsupportedOperationException
// fixed.set(0, "Augusta"); // UnsupportedOperationException
```

It also rejects `null` elements. The list cannot be changed through its own operations, but if an element is a mutable object, that object may still be changed. This is **shallow immutability**.

### `Collections.unmodifiableList`: an unmodifiable view

This method wraps an existing list so callers using the wrapper cannot modify it:

```java
List<String> source = new ArrayList<>(List.of("Ada", "Grace"));
List<String> readOnlyView = Collections.unmodifiableList(source);

// readOnlyView.add("Katherine"); // UnsupportedOperationException
source.add("Katherine");
System.out.println(readOnlyView); // Shows the updated source: [Ada, Grace, Katherine]
```

The wrapper is a **view**, not a snapshot. Changes made through another reference to `source` are visible in `readOnlyView`. If callers should not be able to change the original list either, keep the mutable list private or wrap a defensive copy:

```java
List<String> safeCopy =
        Collections.unmodifiableList(new ArrayList<>(source));
```

### Quick comparison

| Creation                             |        Can add/remove? | Can replace with `set`? | Connected to another array/list?                                 |
| ------------------------------------ | ---------------------: | ----------------------: | ---------------------------------------------------------------- |
| `new ArrayList<>()`                  |                    Yes |                     Yes | No, unless you share this list reference                         |
| `Arrays.asList(array)`               |                     No |                     Yes | Yes, backed by the array                                         |
| `List.of(...)`                       |                     No |                      No | No mutable source list; elements themselves may still be mutable |
| `Collections.unmodifiableList(list)` | No through the wrapper |  No through the wrapper | Yes, it is a view of the supplied list                           |

An attempted unsupported operation typically throws `UnsupportedOperationException`. Read-only does not mean safe for concurrent access, nor does it mean the contained objects are deeply immutable.

## 9. A practical example

This example filters a list safely and sorts the remaining values:

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListExample {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>(
                List.of("Grace", "", "Ada", "Katherine", ""));

        names.removeIf(String::isEmpty);
        Collections.sort(names);

        for (String name : names) {
            System.out.println(name);
        }
    }
}
```

The example uses a mutable `ArrayList` so `removeIf` and sorting can change it. `List.of(...)` supplies the initial values; the `ArrayList` constructor copies them into a modifiable list.

## 10. Key takeaways

- The Collections Framework gives reusable data structures, interfaces, and algorithms.
- `List` is an ordered, index-based interface; `ArrayList` and `LinkedList` are two implementations.
- Prefer `ArrayList` for most everyday list work. `LinkedList` has fast end operations, but slow indexed access and extra node overhead.
- Do not remove directly from a list inside an enhanced `for` loop. Use `Iterator.remove()`, `ListIterator`, or `removeIf`.
- `Collections` provides helpers such as sorting, reversing, shuffling, and read-only wrappers.
- `Arrays.asList` is fixed-size and backed by an array. `List.of` is unmodifiable. `Collections.unmodifiableList` is an unmodifiable view.
- Choose mutability deliberately, and remember that an unmodifiable list does not make its elements immutable.
