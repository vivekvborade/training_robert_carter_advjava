// Calculate the sum of 1-100 split across 4 Callable tasks.
package executor_framework.PracticeProblems.PracticeProblem3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PracticeProblem3 {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(4);
        List<Future<Integer>> results = new ArrayList<>();

        try {
            for (int first = 1; first <= 100; first += 25) {
                int start = first;
                int end = start + 24;
                Callable<Integer> task = () -> {
                    int sum = 0;
                    for (int number = start; number <= end; number++) {
                        sum += number;
                    }
                    return sum;
                };
                results.add(executor.submit(task));
            }

            int total = 0;
            for (Future<Integer> result : results) {
                total += result.get();
            }
            System.out.println("Sum of 1-100: " + total);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for the results.");
        } catch (ExecutionException exception) {
            System.err.println("A task failed: " + exception.getCause());
        } finally {
            executor.shutdown();
        }
    }
}
