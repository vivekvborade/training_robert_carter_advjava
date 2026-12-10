# Java Multithreading Basics: A Beginner's Guide

## Table of Contents

1. [Processes, Threads, and the Thread Lifecycle](#processes-threads-and-the-thread-lifecycle)
2. [Creating and Controlling Threads](#creating-and-controlling-threads)
3. [Race Conditions and Synchronization](#race-conditions-and-synchronization)
4. [Thread Coordination with wait/notify](#thread-coordination-with-waitnotify)
5. [Recognizing and Avoiding Deadlocks](#recognizing-and-avoiding-deadlocks)

---

## Processes, Threads, and the Thread Lifecycle

### What is a Process?

A **process** is an independent program running on your computer. Each process has:

- Its own memory space
- Its own resources (file handles, network connections, etc.)
- Its own execution environment

**Example:** When you open Chrome and Firefox, each is a separate process with its own memory.

### What is a Thread?

A **thread** (or lightweight process) is a unit of execution within a process. Key points:

- Multiple threads can exist within a **single process**
- Threads share the same memory space and resources
- Threads are lighter weight and faster to create than processes
- Threads allow true multitasking within an application

**Analogy:** If a process is a kitchen, threads are different chefs in that kitchen who share the same ingredients and tools.

### Why Use Threads?

1. **Responsiveness** - GUI apps stay responsive while performing background tasks
2. **Concurrency** - Multiple tasks appear to run simultaneously
3. **Resource Sharing** - Threads efficiently share process resources
4. **Parallelism** - On multi-core systems, threads run truly in parallel

### The Thread Lifecycle

Every thread goes through these states:

```text
┌─────────────┐
│   NEW       │  Thread created but not started
└──────┬──────┘
       │ start()
┌──────▼──────────────────────┐
│   RUNNABLE                   │  Thread can run when scheduler gives CPU time
│  (Ready or Running)          │
└──────┬──────────────────────┘
       │ wait(), sleep(), I/O
┌──────▼──────────────────────┐
│   WAITING/BLOCKED            │  Thread is waiting for something
│  (Not using CPU)             │
└──────┬──────────────────────┘
       │ notify(), or time passes
┌──────▼──────────────────────┐
│   TERMINATED                 │  Thread execution completed
└─────────────────────────────┘
```

**Thread States Detailed:**

1. **NEW** - Thread object created but `start()` not called yet
2. **RUNNABLE** - Thread has called `start()` and waits for CPU time
3. **WAITING** - Thread is waiting for another thread or indefinitely
4. **TIMED_WAITING** - Thread is waiting for a specified amount of time
5. **BLOCKED** - Thread is waiting to acquire a lock
6. **TERMINATED** - Thread has finished executing

```java
Thread thread = new Thread(() -> {});  // State: NEW
thread.start();                         // State: RUNNABLE
```

---

## Creating and Controlling Threads

### Method 1: Extend the Thread Class

```java
class MyThread extends Thread {
    public void run() {
        // Code to execute in this thread
        System.out.println("Thread is running");
    }
}

public class Main {
    public static void main(String[] args) {
        MyThread t = new MyThread();
        t.start();  // Important: call start(), not run()
    }
}
```

**Important:** Call `start()`, not `run()`. Calling `run()` directly executes it in the current thread!

### Method 2: Implement the Runnable Interface (Preferred)

```java
class MyTask implements Runnable {
    public void run() {
        // Code to execute in this thread
        System.out.println("Task is running");
    }
}

public class Main {
    public static void main(String[] args) {
        Thread t = new Thread(new MyTask());
        t.start();

        // Or using Lambda (Java 8+)
        Thread t2 = new Thread(() -> {
            System.out.println("Lambda thread running");
        });
        t2.start();
    }
}
```

**Why Runnable over Thread?**

- Java doesn't support multiple inheritance, so a class can implement Runnable but only extend one class
- Cleaner separation between the task and the threading mechanism

### Thread Control Methods

#### 1. `start()` - Start Thread Execution

```java
Thread t = new Thread(() -> System.out.println("Running"));
t.start();  // Begins execution
```

#### 2. `run()` - The Method to Override

```java
public void run() {
    System.out.println("This runs in the thread");
}
```

#### 3. `sleep(long milliseconds)` - Pause Execution

```java
try {
    Thread.sleep(2000);  // Pause for 2 seconds
    System.out.println("2 seconds passed");
} catch (InterruptedException e) {
    // Handle interruption
}
```

#### 4. `join()` - Wait for Thread to Finish

```java
Thread t = new Thread(() -> {
    System.out.println("Task running");
});
t.start();
t.join();  // Main thread waits here until t finishes
System.out.println("Task completed, continuing...");
```

**Use Case:** When you need to wait for background tasks to complete before continuing.

#### 5. `interrupt()` - Signal Thread to Stop

```java
Thread t = new Thread(() -> {
    try {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println("Working...");
            Thread.sleep(1000);
        }
    } catch (InterruptedException e) {
        System.out.println("Thread interrupted!");
    }
});
t.start();
t.interrupt();  // Signal thread to stop
```

#### 6. `getName()` and `setName()` - Thread Identity

```java
Thread t = new Thread(() -> {
    System.out.println("I am: " + Thread.currentThread().getName());
});
t.setName("Worker-1");
t.start();
```

#### 7. `getPriority()` and `setPriority()` - Thread Priority

```java
Thread t = new Thread(() -> System.out.println("Running"));
t.setPriority(Thread.MAX_PRIORITY);  // Priority 10 (0-10 scale)
t.start();
```

**Priority Levels:**

- `Thread.MIN_PRIORITY` = 1 (lowest)
- `Thread.NORM_PRIORITY` = 5 (default)
- `Thread.MAX_PRIORITY` = 10 (highest)

### Daemon Threads

#### What are Daemon Threads?

A **daemon thread** is a background thread that serves other threads. The key difference from normal (user) threads is:

- **User Threads** (normal) - Program waits for them to complete before exiting
- **Daemon Threads** - Program exits even if they're still running

**Analogy:** Daemon threads are like background services in an operating system. When the system shuts down, background services stop regardless of whether they finished their tasks.

#### When Does a Program Exit?

A Java program exits when:

- `main()` completes AND
- All **user threads** have finished

Daemon threads are ignored - the JVM will forcefully stop them and exit.

```java
class DaemonExample {
    public static void main(String[] args) {
        Thread daemonThread = new Thread(() -> {
            for (int i = 1; i <= 100; i++) {
                System.out.println("Daemon: " + i);
            }
        });

        // Set as daemon BEFORE starting
        daemonThread.setDaemon(true);
        daemonThread.start();

        System.out.println("Main thread finished");
        // Program exits here, daemon thread stops
        // Output: "Main thread finished" and partial daemon output
    }
}

// Output (varies):
// Main thread finished
// Daemon: 1
// Daemon: 2
// (Program exits even though daemon hasn't printed to 100)
```

#### Creating Daemon Threads

**Important:** Set daemon status **before** calling `start()`:

```java
Thread daemon = new Thread(() -> {
    System.out.println("I'm a daemon thread");
});

daemon.setDaemon(true);  // Set BEFORE start()!
daemon.start();

daemon.start();  // Now it's a daemon thread
```

If you try to call `setDaemon()` on a running thread, you'll get an `IllegalThreadStateException`:

```java
Thread t = new Thread(() -> {});
t.start();
t.setDaemon(true);  // ERROR! IllegalThreadStateException
```

#### Checking if a Thread is Daemon

```java
Thread t = new Thread(() -> {});
boolean isDaemon = t.isDaemon();
System.out.println(isDaemon);  // false (default is user thread)
```

#### Use Cases for Daemon Threads

Daemon threads are perfect for:

1. **Background Monitoring** - Monitor system status, log errors

```java
Thread monitor = new Thread(() -> {
    while (true) {
        System.out.println("System health check...");
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            break;
        }
    }
});
monitor.setDaemon(true);
monitor.start();
```

1. **Garbage Collection** - JVM's garbage collector runs as daemon
2. **Connection Pooling** - Maintain database connections in background
3. **Scheduled Tasks** - Periodic cleanup tasks
4. **Input Stream Listeners** - Listen for user input without blocking exit

#### Real Example: Logging Service

```java
class LoggingService implements Runnable {
    private volatile boolean running = true;

    public void run() {
        while (running) {
            System.out.println("[LOG] " + System.currentTimeMillis());
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void stop() {
        running = false;
    }
}

class Main {
    public static void main(String[] args) {
        LoggingService logger = new LoggingService();
        Thread logThread = new Thread(logger);

        logThread.setDaemon(true);  // Set as daemon
        logThread.start();

        // Do some work
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Main finished");
        // Program exits, logging service stops
    }
}
```

#### Daemon vs User Threads Comparison

| Feature               | User Thread                        | Daemon Thread             |
| --------------------- | ---------------------------------- | ------------------------- |
| Program Exit Behavior | Program waits for all user threads | Program exits immediately |
| Resource Cleanup      | Guaranteed to complete             | May be interrupted        |
| Typical Use           | Important tasks                    | Background services       |
| Default               | threads are user threads           | Must explicitly set       |
| Priority              | Usually important                  | Less critical             |
| Example               | Main thread                        | Garbage collector         |

#### Important Rules for Daemon Threads

⚠️ **Don't use daemon threads for:**

- File I/O operations (may lose data)
- Database transactions (may leave locks)
- Resource cleanup that must complete
- Critical business logic

✅ **Use daemon threads for:**

- Monitoring and logging
- Background optimizations
- Periodic housekeeping
- Non-critical services

#### Why Daemon Threads Matter

```java
// WITHOUT daemon thread (program hangs if you don't stop it)
Thread t = new Thread(() -> {
    while (true) {
        System.out.println("Spinning...");
    }
});
t.start();  // User thread - program won't exit!
System.out.println("Main finished");
// Program never exits!

// WITH daemon thread (program exits cleanly)
Thread t = new Thread(() -> {
    while (true) {
        System.out.println("Spinning...");
    }
});
t.setDaemon(true);
t.start();  // Daemon thread - program will exit
System.out.println("Main finished");
// Program exits when main finishes
```

---

## Race Conditions and Synchronization

### What is a Race Condition?

A **race condition** occurs when multiple threads access and modify the same resource without proper coordination. The result depends on the timing (the "race") of execution.

#### Example: Race Condition Problem

```java
class BankAccount {
    private int balance = 1000;

    public void withdraw(int amount) {
        int temp = balance;              // Thread 1 reads: 1000
        // Context switch: Thread 2 runs and withdraws
        temp = temp - amount;            // Thread 1: 1000 - 300 = 700
        balance = temp;                  // Thread 1 writes: 700
        System.out.println("Withdrew: " + amount);
    }

    public void getBalance() {
        return balance;
    }
}

// In main:
BankAccount account = new BankAccount();

Thread t1 = new Thread(() -> account.withdraw(300));
Thread t2 = new Thread(() -> account.withdraw(200));

t1.start();
t2.start();

// Expected final balance: 500
// Actual might be: 700 (race condition!)
```

**What Happened:**

1. Thread 1 reads balance (1000)
2. Thread 2 reads balance (1000) - didn't see Thread 1's change yet!
3. Thread 1 withdraws 300, writes 700
4. Thread 2 withdraws 200, writes 800
5. Result: Both withdrawals applied, but balance shows only one did!

### Solution 1: `synchronized` Keyword

The `synchronized` keyword ensures only one thread can execute a block of code at a time.

#### Synchronized Method

```java
class BankAccount {
    private int balance = 1000;

    public synchronized void withdraw(int amount) {
        int temp = balance;
        temp = temp - amount;
        balance = temp;
        System.out.println("Withdrew: " + amount);
    }
}

// Now thread-safe! Only one thread can call withdraw() at a time
```

#### Synchronized Block

```java
class BankAccount {
    private int balance = 1000;
    private Object lock = new Object();

    public void withdraw(int amount) {
        synchronized (lock) {  // Only this block is synchronized
            int temp = balance;
            temp = temp - amount;
            balance = temp;
        }
        System.out.println("Withdrew: " + amount);  // Not synchronized
    }
}
```

**When to use:**

- **Synchronized method:** Simpler, synchronizes the entire method
- **Synchronized block:** More efficient, synchronizes only the critical section

#### How Synchronized Works

```text
Thread 1                          Thread 2
│                                 │
├─ Requests lock ─────┐          │
│                     │ LOCKED   │
│ (enters monitor)◄───┘          │
│ balance = 700       │          ├─ Requests lock
│                     │          │  (waits for lock)
├─ Releases lock ─────┐          │
│ (exits monitor)     │ UNLOCKED │
│                     │          ├─ Acquires lock
│                     ├─────────►│ (enters monitor)
│                     │          │ balance = 500
│                     │          ├─ Releases lock
│                     └──────────┤
```

### Solution 2: `volatile` Keyword

The `volatile` keyword ensures that all threads see the most recent value of a variable. Use it for:

- Flags that change frequently
- Simple read/write operations (not compound operations)

```java
class StopFlag {
    private volatile boolean shouldStop = false;

    public void work() {
        while (!shouldStop) {  // Thread 1 always sees latest value
            System.out.println("Working...");
        }
    }

    public void stop() {
        shouldStop = true;  // Thread 2 sets flag
    }
}
```

**volatile vs synchronized:**

| Feature     | volatile             | synchronized         |
| ----------- | -------------------- | -------------------- |
| Visibility  | Ensures latest value | Ensures latest value |
| Atomicity   | No                   | Yes                  |
| Performance | Faster               | Slower               |
| Use Case    | Simple flags         | Complex operations   |

#### Example: When volatile is not enough

```java
class Counter {
    private volatile int count = 0;

    public void increment() {
        count++;  // PROBLEM: This is NOT atomic!
        // 1. Read count (0)
        // 2. Add 1 (1)
        // 3. Write count (1)
        // Between steps, another thread can read the old value!
    }
}

// Solution: Use synchronized instead
class Counter {
    private int count = 0;

    public synchronized void increment() {
        count++;  // Now atomic
    }
}
```

### Best Practices for Synchronization

1. **Keep synchronized blocks small** - Only protect the minimum necessary code
2. **Avoid nested locks** - Reduces deadlock risk
3. **Use volatile for flags** - Simpler and faster than synchronized for simple cases
4. **Document why you're synchronizing** - Makes intent clear to future readers

---

## Thread Coordination with wait/notify

### The Problem: Blocking and Polling

Imagine a producer-consumer scenario:

```java
class BadExample {
    private int value = 0;
    private boolean ready = false;

    // Consumer: Polling (BAD - wastes CPU)
    public void consume() {
        while (!ready) {
            // Spinning, checking repeatedly - wastes CPU time!
        }
        System.out.println("Consumed: " + value);
        ready = false;
    }

    // Producer
    public synchronized void produce(int val) {
        value = val;
        ready = true;
    }
}
```

This "busy-waiting" wastes CPU time. Solution: `wait()` and `notify()`.

### The Solution: `wait()` and `notify()`

**`wait()`** - Thread releases lock and waits for notification
**`notify()`** - Wakes up one waiting thread
**`notifyAll()`** - Wakes up all waiting threads

#### Basic Pattern

```java
class ThreadCoordination {
    private int value = 0;
    private boolean ready = false;

    public synchronized void consume() {
        while (!ready) {
            try {
                this.wait();  // Thread releases lock and waits
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println("Consumed: " + value);
        ready = false;
        this.notifyAll();  // Wake waiting threads
    }

    public synchronized void produce(int val) {
        value = val;
        ready = true;
        this.notifyAll();  // Wake consumer thread
    }
}
```

#### Real Example: Producer-Consumer Pattern

```java
class ProducerConsumer {
    private int value;
    private boolean hasData = false;

    // Consumer thread
    public synchronized int consume() {
        while (!hasData) {
            try {
                System.out.println("Consumer: Waiting for data...");
                wait();  // Release lock and wait
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Consumer: Got data: " + value);
        hasData = false;
        notifyAll();  // Notify producer to produce
        return value;
    }

    // Producer thread
    public synchronized void produce(int data) {
        while (hasData) {
            try {
                System.out.println("Producer: Buffer full, waiting...");
                wait();  // Release lock and wait
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        value = data;
        hasData = true;
        System.out.println("Producer: Produced: " + data);
        notifyAll();  // Notify consumer to consume
    }
}

// Usage:
class Main {
    public static void main(String[] args) {
        ProducerConsumer pc = new ProducerConsumer();

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                pc.produce(i);
            }
        });

        Thread consumer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                pc.consume();
            }
        });

        producer.start();
        consumer.start();
    }
}
```

**Output:**

```text
Consumer: Waiting for data...
Producer: Produced: 1
Consumer: Got data: 1
Producer: Produced: 2
Consumer: Got data: 2
...
```

### Why use `while` instead of `if`?

```java
// BAD: Spurious wakeup problem
public synchronized void consume() {
    if (!ready) {  // DON'T USE IF!
        wait();
    }
    // Process data...
}

// GOOD: Protected against spurious wakeups
public synchronized void consume() {
    while (!ready) {  // USE WHILE!
        wait();
    }
    // Process data...
}
```

**Why?** A thread might wake up for reasons other than a `notify()` call (spurious wakeup). Using `while` ensures the condition is actually true before proceeding.

### Key Rules for wait/notify

1. **Always call within synchronized block** - wait/notify require a lock
2. **Always use while, not if** - Protects against spurious wakeups
3. **Use notifyAll() instead of notify()** - Safer, wakes all waiting threads
4. **Call on the lock object** - `lock.wait()`, `lock.notify()`

---

## Recognizing and Avoiding Deadlocks

### What is a Deadlock?

A **deadlock** occurs when two or more threads are blocked forever, each waiting for the other to release a resource.

#### Classic Deadlock Scenario

```text
Thread 1                    Thread 2
│                          │
├─ Locks Resource A ◄──────┤
│                          ├─ Locks Resource B
│ Tries to lock B          │
│ (blocked, waiting)       ├─ Tries to lock A
│                          │ (blocked, waiting)
│ ◄──────────────────────► │
│   Waiting forever...     │
```

#### Deadlock Example in Code

```java
class DeadlockExample {
    static Object lock1 = new Object();
    static Object lock2 = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (lock1) {
                System.out.println("T1: Locked lock1");
                try { Thread.sleep(100); } catch (Exception e) {}

                System.out.println("T1: Waiting for lock2...");
                synchronized (lock2) {
                    System.out.println("T1: Locked lock2");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lock2) {  // T2 locks lock2 first!
                System.out.println("T2: Locked lock2");
                try { Thread.sleep(100); } catch (Exception e) {}

                System.out.println("T2: Waiting for lock1...");
                synchronized (lock1) {
                    System.out.println("T2: Locked lock1");
                }
            }
        });

        t1.start();
        t2.start();

        // This program will hang forever! DEADLOCK!
    }
}
```

**Output:**

```text
T1: Locked lock1
T2: Locked lock2
T1: Waiting for lock2...
T2: Waiting for lock1...
(Program hangs forever)
```

### Conditions for Deadlock

A deadlock requires all four conditions to be true:

1. **Mutual Exclusion** - Resource can't be shared (synchronized lock)
2. **Hold and Wait** - Thread holds one resource while waiting for another
3. **No Preemption** - Can't force a thread to release a resource
4. **Circular Wait** - Thread 1 waits for Thread 2's resource, Thread 2 waits for Thread 1's resource

### Prevention Strategy 1: Order Locks Consistently

Always acquire locks in the same order across all threads:

```java
class DeadlockFixed {
    static Object lock1 = new Object();
    static Object lock2 = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (lock1) {  // ALWAYS acquire lock1 first
                System.out.println("T1: Locked lock1");
                try { Thread.sleep(100); } catch (Exception e) {}

                synchronized (lock2) {
                    System.out.println("T1: Locked lock2");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lock1) {  // ALSO acquire lock1 first (not lock2!)
                System.out.println("T2: Locked lock1");
                try { Thread.sleep(100); } catch (Exception e) {}

                synchronized (lock2) {
                    System.out.println("T2: Locked lock2");
                }
            }
        });

        t1.start();
        t2.start();
        // No deadlock! Circular wait is broken
    }
}
```

### Prevention Strategy 2: Use Timeout

Release locks if you can't acquire them within a timeout:

```java
import java.util.concurrent.locks.*;

class DeadlockWithTimeout {
    static Lock lock1 = new ReentrantLock();
    static Lock lock2 = new ReentrantLock();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            try {
                if (lock1.tryLock(1, java.util.concurrent.TimeUnit.SECONDS)) {
                    System.out.println("T1: Locked lock1");

                    if (lock2.tryLock(1, java.util.concurrent.TimeUnit.SECONDS)) {
                        System.out.println("T1: Locked lock2");
                        lock2.unlock();
                    } else {
                        System.out.println("T1: Couldn't get lock2, releasing lock1");
                    }
                    lock1.unlock();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        Thread t2 = new Thread(() -> {
            try {
                if (lock2.tryLock(1, java.util.concurrent.TimeUnit.SECONDS)) {
                    System.out.println("T2: Locked lock2");

                    if (lock1.tryLock(1, java.util.concurrent.TimeUnit.SECONDS)) {
                        System.out.println("T2: Locked lock1");
                        lock1.unlock();
                    } else {
                        System.out.println("T2: Couldn't get lock1, releasing lock2");
                    }
                    lock2.unlock();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        t1.start();
        t2.start();
    }
}
```

### Prevention Strategy 3: Reduce Lock Scope

Minimize the number of locks each thread needs:

```java
class ReduceLocks {
    private int value1 = 0;
    private int value2 = 0;
    private Object lock = new Object();  // Single lock

    public void update(int v1, int v2) {
        synchronized (lock) {
            value1 = v1;
            value2 = v2;
        }
    }
}
```

### Prevention Strategy 4: Use Higher-Level Constructs

Use Java's built-in thread-safe classes:

```java
import java.util.concurrent.*;

class SafeCount {
    private AtomicInteger count = new AtomicInteger(0);

    public void increment() {
        count.incrementAndGet();  // Atomic, no locks needed!
    }

    public int getCount() {
        return count.get();
    }
}
```

### Detecting Deadlocks

If you suspect a deadlock:

1. **Thread dump:** In Java, press Ctrl+Break (Windows) or send SIGQUIT (Linux) to get a thread dump
2. **Analyze the dump:** Look for threads in "BLOCKED" state waiting for locks held by other blocked threads
3. **Check circular dependencies** between lock acquisition orders

---

## Summary Table: Quick Reference

| Concept            | Purpose                   | Example                              |
| ------------------ | ------------------------- | ------------------------------------ |
| **Thread.start()** | Begin thread execution    | `thread.start()`                     |
| **Thread.sleep()** | Pause execution           | `Thread.sleep(1000)`                 |
| **Thread.join()**  | Wait for thread to finish | `thread.join()`                      |
| **synchronized**   | Mutual exclusion          | `synchronized (lock) { }`            |
| **volatile**       | Visibility guarantee      | `volatile boolean flag`              |
| **wait()**         | Release lock and wait     | `lock.wait()` (in synchronized)      |
| **notify()**       | Wake one waiting thread   | `lock.notify()` (in synchronized)    |
| **notifyAll()**    | Wake all waiting threads  | `lock.notifyAll()` (in synchronized) |

---

## Practice Exercises

### Exercise 1: Thread Basics

Create two threads that print numbers 1-5. One thread prints odd numbers, the other prints even numbers. Ensure they coordinate using wait/notify.

### Exercise 2: Prevent Race Condition

Create a shared counter class that multiple threads increment. Without synchronization, the final count will be wrong. Fix it using synchronized methods.

### Exercise 3: Deadlock Detection

Modify the deadlock example to prevent deadlock by ordering locks consistently. Verify it runs to completion.

### Exercise 4: Producer-Consumer

Implement a bounded queue where producers add items and consumers remove them. Use wait/notify to coordinate.

---

## Common Pitfalls to Avoid

❌ **Calling run() instead of start()** - Executes in current thread, not new thread

```java
thread.run();    // WRONG
thread.start();  // CORRECT
```

❌ **Forgetting synchronized on shared resources** - Causes race conditions

```java
public void method() { }  // WRONG if accessing shared data
public synchronized void method() { }  // CORRECT
```

❌ **Using if instead of while with wait()** - Vulnerable to spurious wakeups

```java
if (!ready) wait();  // WRONG
while (!ready) wait();  // CORRECT
```

❌ **Calling wait() outside synchronized block** - Throws IllegalMonitorStateException

```java
this.wait();  // WRONG if not in synchronized

synchronized (this) {
    this.wait();  // CORRECT
}
```

❌ **Inconsistent lock ordering** - Causes deadlocks

```java
// Thread 1: Lock A, then Lock B
synchronized (lockA) {
    synchronized (lockB) { }
}

// Thread 2: Lock B, then Lock A (WRONG - deadlock!)
synchronized (lockB) {
    synchronized (lockA) { }
}
```

---

## Key Takeaways

✅ **Processes** are independent programs; **threads** are lightweight units of execution within a process

✅ **Thread lifecycle** goes from NEW → RUNNABLE → WAITING/BLOCKED → TERMINATED

✅ **Create threads** by extending Thread or implementing Runnable (Runnable is preferred)

✅ **Prevent race conditions** with `synchronized` blocks/methods and `volatile` for simple flags

✅ **Coordinate threads** using `wait()` and `notify()` for producer-consumer patterns

✅ **Avoid deadlocks** by ordering locks consistently, using timeouts, or reducing lock scope

✅ **Always use `while` with `wait()`** to handle spurious wakeups safely

✅ **Call `notifyAll()`** instead of `notify()` for more robust thread coordination
