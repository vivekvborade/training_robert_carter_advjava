# Advanced concurrency in Java

These notes use Java 21. They build on the basics of threads, executors, and
`synchronized`, but review the ideas needed for the examples.

## 1. Start with the problem

**Concurrency** means making progress on multiple tasks during the same period.
**Parallelism** means actually executing multiple tasks at the same time, such
as on different CPU cores. A program can be concurrent without being parallel.

Two common reasons to use concurrency are:

- **Waiting for I/O:** a task waits for a database, network response, or file.
  Another task can make progress while it waits.
- **Doing CPU work:** independent calculations may run in parallel, subject to
  the number of available cores.

When threads share mutable data, a **race condition** can occur: the result
depends on the order in which the threads run. For example, `count++` involves
reading, adding, and writing; two threads can overwrite each other's updates.
Coordination also matters for **visibility**: without a happens-before
relationship, one thread is not guaranteed to see another thread's updates
when expected.

The tools below address different problems:

| Tool | Main use | Important limit |
| --- | --- | --- |
| `CompletableFuture` | Describe and combine stages of work | Does not automatically make shared data safe |
| `Lock` | Protect a shared invariant with explicit control | Must reliably release the lock |
| `ReadWriteLock` | Allow concurrent readers while excluding writers | Useful only when the workload justifies its overhead |
| Atomic classes | Safely update one variable without an explicit lock | Several atomic variables do not form one atomic transaction |
| Virtual threads | Run many mostly waiting tasks using a simple thread-per-task style | Do not make CPU-bound work faster by themselves |

## 2. Compose work with `CompletableFuture`

A `CompletableFuture<T>` represents a result that may be available later, or a
failure. Rather than immediately waiting for it, you can describe what should
happen after it completes. `CompletableFuture<Void>` is useful when there is no
result to return.

### Start, transform, and combine

Save this example as `FutureDemo.java` and run it with Java 21 or later:

```java
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FutureDemo {
    public static void main(String[] args) {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            CompletableFuture<String> name = CompletableFuture
                    .supplyAsync(() -> findName(42), executor);

            CompletableFuture<Integer> points = CompletableFuture
                    .supplyAsync(() -> findPoints(42), executor);

            CompletableFuture<String> greeting = name
                    .thenApply(String::toUpperCase)
                    .thenCombine(points,
                            (upperName, total) -> upperName + ": " + total);

            System.out.println(greeting.join()); // ADA: 100
        }
    }

    private static String findName(int id) {
        return "Ada"; // Imagine an independent service call.
    }

    private static int findPoints(int id) {
        return 100; // Imagine another independent service call.
    }
}
```

The two lookups are submitted independently and *can* run concurrently.
`thenApply` transforms a successful result. `thenCombine` waits for both
successful results and combines them; if either fails, the combined future
completes exceptionally. `join()` waits for the final result, so use it at a
boundary where waiting is appropriate rather than after every stage.

Try-with-resources closes the executor in Java 21 and waits for its submitted
tasks to finish. A real application would normally reuse an appropriately
sized executor and close it during shutdown, not create one for every request.

### Choose the right stage

Assume the variables below are already declared; these are independent
fragments, not another complete program.

```java
// One result becomes another value.
CompletableFuture<Integer> length = name.thenApply(String::length);

// Use a result without producing a useful value.
CompletableFuture<Void> printed = name.thenAccept(System.out::println);

// Start an action that does not need the previous result.
CompletableFuture<Void> finished = name.thenRun(() -> System.out.println("Done"));
```

Use `thenCompose` when the next operation itself returns a future. It flattens
the two dependent stages into one future:

```java
// loadAccount returns CompletableFuture<Account>.
CompletableFuture<Account> account =
        userIdFuture.thenCompose(id -> loadAccount(id));
```

Using `thenApply` here would instead produce a
`CompletableFuture<CompletableFuture<Account>>`. Use `thenCombine` for two
independent futures; use `thenCompose` when starting the second task depends on
the first result.

For several futures, `CompletableFuture.allOf(a, b, c)` returns a
`CompletableFuture<Void>` that completes after **all** inputs finish. It does
not collect their values. If an input failed, the returned future completes
exceptionally once all inputs finish. After successful completion, you can
read the individual results:

```java
CompletableFuture<String> summary = CompletableFuture.allOf(a, b)
        .thenApply(ignored -> a.join() + ", " + b.join());
```

`anyOf(a, b)` completes when an input completes, including exceptionally; its
result type is `Object`. Neither `allOf` nor `anyOf` automatically cancels
the other tasks.

### Threads, failures, and waiting

- `supplyAsync` produces a value; `runAsync` is for an action with no result.
  Without an executor argument, these typically use the shared
  `ForkJoinPool.commonPool()`. For blocking work, choose an appropriate
  executor explicitly rather than assuming the common pool is a good fit.
- A non-`Async` stage such as `thenApply` may run in the thread completing the
  previous stage or another caller completing it. It is not a promise of a
  new thread. `thenApplyAsync` schedules the stage asynchronously; pass an
  executor when you need control over where it runs.
- Exceptions thrown by a stage complete that stage exceptionally. Ordinary
  success stages are skipped until a failure is handled.
- `exceptionally` can recover with a replacement value. `handle` receives
  either the result or the failure and can produce a new result.
  `whenComplete` is useful for observing or logging either outcome; it normally
  preserves the original result or failure rather than recovering from it.
- `join()` reports an exceptional completion using an unchecked
  `CompletionException`; `get()` reports it using `ExecutionException` and
  can also throw `InterruptedException`. If you catch interruption and cannot
  propagate it, restore the interrupt with `Thread.currentThread().interrupt()`.
- `orTimeout` completes the **same future** exceptionally after the deadline;
  `completeOnTimeout` completes it with a fallback. A timeout does not
  necessarily stop the underlying work. Likewise, cancelling a
  `CompletableFuture` is not a reliable way to interrupt the task producing
  its result; arrange task-specific cancellation if needed.

For example, handle a failure explicitly rather than silently pretending a
lookup succeeded:

```java
CompletableFuture<String> reported = name.handle((value, error) -> {
    if (error != null) {
        return "Lookup failed: " + error.getMessage();
    }
    return value;
});
```

Whether to retry, use a fallback, or propagate a failure is an application
decision. Avoid blocking on another future inside a stage when you can compose
the dependency instead; blocking can exhaust a small executor.

## 3. Protect shared state with explicit locks

A lock gives one thread at a time access to a protected region. All code
accessing the same protected mutable state must follow the same locking rule.
Unlocking and a later successful locking of the same lock also establish the
visibility needed to see the earlier updates.

```java
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class LockedCounter {
    private final Lock lock = new ReentrantLock();
    private int count;

    public void increment() {
        lock.lock();
        try {
            count++;
        } finally {
            lock.unlock();
        }
    }

    public int getCount() {
        lock.lock();
        try {
            return count;
        } finally {
            lock.unlock();
        }
    }
}
```

Call `lock()` before entering `try`, and always call `unlock()` in `finally`
after successful acquisition. Locking both the read and write protects the
value and its visibility. A `ReentrantLock` is *reentrant*: its owner can
acquire it again, but must release it once for each acquisition.

`synchronized` is often the simplest choice for basic mutual exclusion.
Explicit locks are useful when you need extra control:

- `tryLock()` attempts acquisition without waiting indefinitely. Only unlock if
  acquisition succeeded.
- `tryLock(timeout, unit)` bounds the wait and can be interrupted.
- `lockInterruptibly()` allows a waiting thread to respond to interruption.
- `new ReentrantLock(true)` requests fairer acquisition under contention, often
  at a throughput cost. Fairness does not guarantee fair thread scheduling.

Avoid holding a lock during slow I/O or callbacks when possible. If multiple
locks are necessary, acquire them in a consistent order to reduce deadlock
risk. A lock protects only the code and data that consistently use it.

## 4. Allow multiple readers with a read-write lock

A `ReadWriteLock` provides a read lock and a write lock for the same state:

- Multiple threads can hold the read lock at once.
- A writer holds the write lock exclusively: no other writer or reader can
  hold its lock at the same time.

```java
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class NameDirectory {
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<Integer, String> names = new HashMap<>();

    public String find(int id) {
        lock.readLock().lock();
        try {
            return names.get(id);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(int id, String name) {
        lock.writeLock().lock();
        try {
            names.put(id, name);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

This protects a regular `HashMap` only because every access shown uses the
corresponding lock. Returning a mutable internal object would let callers
change it outside the lock; return an immutable value or a suitable copy
instead. For simple independent map operations, a `ConcurrentHashMap` may be a
better fit, but several operations may still need additional coordination.

Read-write locks can help when reads greatly outnumber writes and read work is
long enough to benefit from concurrent readers. They add overhead and can
delay writers under contention; measure the actual workload. Do not try to
upgrade from a read lock to a write lock while retaining the read lock:
`ReentrantReadWriteLock` does not support that upgrade and the thread can
wait indefinitely. Release the read lock, acquire the write lock, and check
the condition again because the state may have changed.

## 5. Replace a suitable lock with atomic classes

Atomic classes provide thread-safe operations on individual variables.
For a simple counter, `AtomicInteger` replaces both the integer and the lock:

```java
import java.util.concurrent.atomic.AtomicInteger;

public class AtomicCounter {
    private final AtomicInteger count = new AtomicInteger();

    public int incrementAndGet() {
        return count.incrementAndGet();
    }

    public int getCount() {
        return count.get();
    }
}
```

Other useful types include `AtomicLong`, `AtomicBoolean`, and
`AtomicReference<T>`. Atomic operations provide the documented memory
visibility guarantees as well as atomic updates. Choose an operation that
covers the whole change: `count.get()` followed by `count.set(old + 1)` is
still a race, even though each individual call is atomic.

Compare-and-set (CAS) changes a value only if it still equals the expected
value. For example, `flag.compareAndSet(false, true)` succeeds for only one
thread during a transition from `false` to `true`. A failed CAS means another
thread may have changed the value; a retry loop must reread and recompute.
Functions passed to methods such as `updateAndGet` may be invoked more than
once under contention, so keep them free of side effects.

Do not replace a lock mechanically when it protects a multi-field invariant.
For example, two atomic account balances do not make a transfer between them
atomic; an observer could see the debit without the credit. Use a lock for
the entire invariant, or represent the entire state as one immutable value
and carefully update a single atomic reference.

For a highly contended statistics counter, `LongAdder` can improve update
throughput by distributing updates. Its `sum()` is not an atomic snapshot
during concurrent updates, so it is not a drop-in replacement for a counter
used to enforce a strict limit.

## 6. Know when Java 21 virtual threads fit

Virtual threads are lightweight threads managed by the Java runtime. They
are useful for handling **many concurrent tasks that spend much of their time
waiting**, especially blocking network or database operations. They let you
write straightforward blocking code without dedicating an operating-system
thread to every waiting task.

```java
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class VirtualThreadDemo {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<String>> results = new ArrayList<>();

            for (int id = 1; id <= 3; id++) {
                final int taskId = id;
                results.add(executor.submit(() -> fetch(taskId)));
            }

            for (Future<String> result : results) {
                System.out.println(result.get());
            }
        }
    }

    private static String fetch(int id) throws InterruptedException {
        Thread.sleep(100); // Simulates waiting, not real I/O.
        return "Result " + id;
    }
}
```

Each submitted task gets a new virtual thread. The example waits for results in
submission order; tasks can finish in a different order. Closing the executor
waits for its tasks. In production, use an appropriate timeout and error
handling strategy rather than assuming every call finishes.

**Good fit:** a server handling many independent requests that spend time
waiting on supported blocking I/O. Virtual threads improve *scalability* of
concurrent waiting; they do not necessarily reduce the latency of one request.

**Not the main solution:** CPU-heavy calculations. Those still compete for
finite CPU cores; use bounded CPU parallelism and measure. Virtual threads are
not a replacement for locks, atomics, error handling, or limits on shared
resources. For example, a database still has a finite connection pool; use
appropriate resource limits or a semaphore rather than pooling virtual threads
just to cap concurrency.

In Java 21, a virtual thread can **pin** its carrier platform thread while it
blocks inside a `synchronized` method or block, or while executing native or
foreign code. Frequent, long-lived pinning can reduce scalability. Do not
replace every `synchronized` block automatically: first measure and focus on
long blocking operations. JDK Flight Recorder can help identify pinning.
Pinning behavior is version-specific; later JDKs improved monitor handling.
Also check that libraries, connection pools, and thread-local usage suit a
large number of tasks.

Virtual threads and `CompletableFuture` can be used together, but neither
requires the other. In particular, creating virtual threads does not change
the executor used by `CompletableFuture.supplyAsync` without an explicit
executor argument. Use futures when composing dependent or independent
results is helpful; use virtual threads when a thread-per-task style makes
blocking workflows easier to scale.

## 7. Quick decision guide

1. Need to transform, chain, or combine results that arrive later? Consider
   `CompletableFuture`.
2. Need to protect several related fields or a compound invariant? Start with
   `synchronized` or an explicit lock.
3. Need explicit timed or interruptible acquisition? Consider `ReentrantLock`.
4. Have measured, read-heavy shared state? Consider a read-write lock, or a
   suitable concurrent collection.
5. Need a single independent counter, flag, or reference update? Consider an
   atomic class; keep the entire update atomic.
6. Need many concurrent tasks that mostly wait for I/O? Consider Java 21
   virtual threads, while limiting scarce external resources.

## Further reading

- [CompletableFuture API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html)
- [Locks and read-write locks](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/locks/package-summary.html)
- [Atomic variables](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/atomic/package-summary.html)
- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
