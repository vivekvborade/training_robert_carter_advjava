# Executor Framework

The Java Executor Framework is a set of classes and interfaces in the
`java.util.concurrent` package. It helps a program run tasks in the background
without manually creating and managing `Thread` objects.

## Why use it?

Creating a new thread for every task can waste resources. A thread pool
reuses worker threads, so work is easier to organize and less resource-heavy.

```java
// Creating a thread manually
Thread thread = new Thread(() -> System.out.println("Running"));
thread.start();
```

With an executor, you submit a task instead of managing the thread:

```java
ExecutorService executor = Executors.newFixedThreadPool(2);
executor.submit(() -> System.out.println("Running"));
executor.shutdown();
```

## Important interfaces

| Interface | Purpose |
| --- | --- |
| `Executor` | Provides a basic method for submitting tasks |
| `ExecutorService` | Adds lifecycle methods such as `shutdown()` |
| `ScheduledExecutorService` | Runs delayed or repeated tasks |

## Runnable and Callable

### Runnable

A `Runnable` task does not return a value:

```java
Runnable task = () -> System.out.println("Task finished");
```

### Callable

A `Callable` task returns a value and can throw an exception:

```java
Callable<Integer> task = () -> 20 + 22;
```

Because `Callable` is generic, `Callable<Integer>` means that the task will
return an `Integer`.

## Submitting tasks

Use `execute()` for a `Runnable` when you do not need a result:

```java
executor.execute(() -> System.out.println("No result"));
```

Use `submit()` for either `Runnable` or `Callable`. It returns a `Future`:

```java
Future<Integer> future = executor.submit(() -> 20 + 22);
```

## Future

A `Future` represents the result of a task that may finish later.

```java
ExecutorService executor = Executors.newSingleThreadExecutor();
Future<Integer> future = executor.submit(() -> 20 + 22);

Integer result = future.get();
System.out.println(result); // 42

executor.shutdown();
```

The `get()` method waits until the task is complete. It may throw:

- `InterruptedException` if the waiting thread is interrupted
- `ExecutionException` if the task throws an exception

A method that calls `get()` should handle or declare these exceptions:

```java
try {
    Integer result = future.get();
    System.out.println(result);
} catch (InterruptedException exception) {
    Thread.currentThread().interrupt();
} catch (ExecutionException exception) {
    System.out.println("The task failed: " + exception.getCause());
}
```

## Common thread pools

### Fixed thread pool

```java
ExecutorService executor = Executors.newFixedThreadPool(3);
```

Creates a pool with a fixed number of worker threads. Extra tasks wait in a
queue until a worker becomes available.

### Cached thread pool

```java
ExecutorService executor = Executors.newCachedThreadPool();
```

Creates threads as needed and reuses idle threads when possible. It is useful
for many short tasks, but an unlimited number of tasks can create too many
threads.

### Single-thread executor

```java
ExecutorService executor = Executors.newSingleThreadExecutor();
```

Uses one worker thread. Tasks run in the order in which they are submitted.

### Scheduled executor

```java
ScheduledExecutorService executor =
        Executors.newScheduledThreadPool(2);

executor.schedule(
        () -> System.out.println("Runs once after 1 second"),
        1,
        TimeUnit.SECONDS);

executor.shutdown();
```

Use `scheduleAtFixedRate()` or `scheduleWithFixedDelay()` for repeated tasks.

## Complete example

```java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExecutorExample {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Future<Integer> first = executor.submit(() -> 10 + 20);
        Future<Integer> second = executor.submit(() -> 5 * 4);

        try {
            System.out.println("First result: " + first.get());
            System.out.println("Second result: " + second.get());
        } catch (Exception exception) {
            exception.printStackTrace();
        } finally {
            executor.shutdown();
        }
    }
}
```

The example has a broad `catch (Exception ...)` block for simplicity. In
real applications, separate `InterruptedException` and `ExecutionException`
where practical, as shown earlier.

## Shutting down an executor

Always shut down an executor when its work is finished:

```java
executor.shutdown();
```

`shutdown()` stops accepting new tasks but lets submitted tasks finish.
Avoid creating executors and forgetting to shut them down.

You can stop all active execution with `shutdownNow()`:

```java
executor.shutdownNow();
```

`shutdownNow()` does not guarantee that every task stops immediately.

## Best practices

- Reuse executors instead of creating a thread pool for each small task.
- Always call `shutdown()` when the executor is no longer needed.
- Choose a pool size based on the workload.
- Use `Future` when the task needs to return or report a result.
- Remember that tasks can throw exceptions even though they do not stop the
  main thread.
- Never call blocking `Future.get()` from the event thread of a GUI application
  or use it to block a request thread without considering its timeout.

## Quick summary

- An executor submits work without requiring manual thread management.
- `Runnable` has no result; `Callable` returns a result.
- `submit()` returns a `Future`.
- `Future.get()` waits for the task result.
- `shutdown()` closes the executor after submitted tasks finish.
