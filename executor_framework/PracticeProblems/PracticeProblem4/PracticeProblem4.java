// Implement producer-consumer using a BlockingQueue.
package executor_framework.PracticeProblems.PracticeProblem4;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PracticeProblem4 {
    public static void main(String[] args) {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            executor.execute(() -> {
                try {
                    for (int number = 1; number <= 5; number++) {
                        System.out.println("Producing: " + number);
                        queue.put(number);
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    System.err.println("Producer was interrupted.");
                    executor.shutdownNow();
                }
            });

            executor.execute(() -> {
                try {
                    for (int count = 0; count < 5; count++) {
                        System.out.println("Consumed: " + queue.take());
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    System.err.println("Consumer was interrupted.");
                    executor.shutdownNow();
                }
            });
        } finally {
            executor.shutdown();
        }
    }
}
