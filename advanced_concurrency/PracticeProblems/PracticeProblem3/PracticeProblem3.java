// Replace synchronized in the counter problem with an AtomicInteger.
package advanced_concurrency.PracticeProblems.PracticeProblem3;

import java.util.concurrent.atomic.AtomicInteger;

public class PracticeProblem3 {
    public static void main(String[] args) {
        AtomicInteger counter = new AtomicInteger();
        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                counter.incrementAndGet();
            }
        };

        Thread first = new Thread(task);
        Thread second = new Thread(task);
        first.start();
        second.start();

        try {
            first.join();
            second.join();
            System.out.println("Final counter: " + counter.get());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for the workers.");
        }
    }
}
