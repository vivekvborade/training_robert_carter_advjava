package Multithreading_basics.Vivek_Programs;

// Custom thread class that demonstrates thread execution order based on priority
class MyThread extends Thread {
    // Static variable shared by all thread instances to control execution order
    static int turn = 3;

    // Instance variable to store this thread's execution order number
    int myTurn;

    // Constructor to initialize thread properties
    MyThread(String name, int priority, int order) {
        setName(name);        // Set the name of the thread
        setPriority(priority); // Set the priority level (1=MIN, 5=NORMAL, 10=MAX)
        myTurn = order;        // Store the order in which this thread should execute
    }

    public void run() {
        try {
            // Synchronize to control which thread executes next
            synchronized (MyThread.class) {
                // Wait until this thread's turn arrives
                // This ensures threads execute in the order: t3, t2, t1
                while (turn != myTurn) {
                    MyThread.class.wait(); // Release lock and wait for notification
                }
            }

            // Once it's this thread's turn, display a message with the thread's priority
            System.out.println(
                    getName() + " Started. Priority: " + getPriority());

            // Execute the main task: print numbers 1 to 5 with 2-second delays
            for (int i = 1; i <= 5; i++) {
                System.out.println(getName() + " : " + i);
                Thread.sleep(2000); // Sleep for 2 seconds
            }

            System.out.println(getName() + " Completed.");

            // After completing the task, notify the next thread to begin
            synchronized (MyThread.class) {
                turn--;                  // Decrement turn to wake up the next thread
                MyThread.class.notifyAll(); // Wake up all waiting threads
            }
        } catch (InterruptedException e) {
            // If the thread is interrupted, restore its interrupt status
            Thread.currentThread().interrupt();
        }
    }
}


// Main class that demonstrates controlled thread execution using priority levels
class PriorityThreads {
    public static void main(String args[]) {
        // Create thread 1 with LOW priority and execution order 1 (runs last)
        MyThread t1 = new MyThread(
                "Low Priority", Thread.MIN_PRIORITY, 1);

        // Create thread 2 with NORMAL priority and execution order 2 (runs second)
        MyThread t2 = new MyThread(
                "Normal Priority", Thread.NORM_PRIORITY, 2);

        // Create thread 3 with HIGH priority and execution order 3 (runs first)
        MyThread t3 = new MyThread(
                "High Priority", Thread.MAX_PRIORITY, 3);

        // Start all three threads (but they execute sequentially based on their turn numbers)
        t1.start();
        t2.start();
        t3.start();
    }
}