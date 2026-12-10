package Multithreading_basics.Vivek_Programs;

// This class represents a shared buffer that is accessed by both Producer and Consumer threads
class SharedBuffer {
    // Variable to store the data being produced
    int data;
    // Flag to track whether data is available for consumption
    boolean available = false;

    // Synchronized method ensures only one thread can execute this at a time
    // This prevents race conditions when multiple threads access this method
    synchronized void produce(int value)
    {
        try {
            // Keep waiting if data is already available (not yet consumed)
            // This ensures producer doesn't overwrite data before consumer uses it
            while (available) {
                wait(); // Release the lock and wait until notified by consumer
            }

            // Store the produced value in the shared buffer
            data = value;

            System.out.println("Produced : " + data);

            // Mark that data is now available for the consumer to use
            available = true;

            // Notify the waiting consumer thread that data is ready
            notify();
        } catch (InterruptedException e) {
            // If thread is interrupted while waiting, restore the interrupt status
            Thread.currentThread().interrupt();
        }
    }

    // Synchronized method ensures thread safety for the consume operation
    synchronized void consume() {
        try {
            // Keep waiting if no data is available yet (producer hasn't produced anything)
            while (!available) {
                wait(); // Release the lock and wait until notified by producer
            }

            // Read and display the produced data
            System.out.println("Consumed : " + data);

            // Mark that data has been consumed and buffer is now empty
            available = false;

            // Notify the waiting producer thread that buffer is ready for new data
            notify();
        } catch (InterruptedException e) {
            // If thread is interrupted while waiting, restore the interrupt status
            Thread.currentThread().interrupt();
        }
    }
}

// Producer thread class that generates data and puts it in the shared buffer
class Producer extends Thread {
    // Reference to the shared buffer to communicate with consumer
    SharedBuffer obj;

    // Constructor to pass the shared buffer to the producer thread
    Producer(SharedBuffer obj) {
        this.obj = obj;
    }

    // The run method is executed when thread.start() is called
    public void run() {
        // Produce 5 items (values 1 through 5)
        for (int i = 1; i <= 5; i++) {
            // Call produce method to put data in the shared buffer
            obj.produce(i);
        }
    }
}

// Consumer thread class that reads data from the shared buffer
class Consumer extends Thread {
    // Reference to the shared buffer to communicate with producer
    SharedBuffer obj;

    // Constructor to pass the shared buffer to the consumer thread
    Consumer(SharedBuffer obj) {
        this.obj = obj;
    }

    // The run method is executed when thread.start() is called
    public void run() {
        // Consume 5 items
        for (int i = 1; i <= 5; i++) {
            // Call consume method to read data from the shared buffer
            obj.consume();
        }
    }
}

// Main class that demonstrates the Producer-Consumer pattern
public class ConsumerProducer {
    public static void main(String args[]) {
        // Create a shared buffer that both threads will use for communication
        SharedBuffer obj = new SharedBuffer();

        // Create a producer thread and pass the shared buffer to it
        Producer p = new Producer(obj);
        // Create a consumer thread and pass the shared buffer to it
        Consumer c = new Consumer(obj);

        // Start the producer thread (begins executing the run method)
        p.start();
        // Start the consumer thread (begins executing the run method)
        c.start();
    }
}
