// use a Callable to return the square of a number and read it with Future
package executor_framework.PracticeProblems.PracticeProblem2;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PracticeProblem2 {
    public static void main(String[] args) {
        int number = 5;
        Callable<Integer> task = () -> number * number;
        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            Future<Integer> result = executor.submit(task);
            System.out.println("Square of " + number + ": " + result.get());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for the result.");
        } catch (ExecutionException exception) {
            System.err.println("The task failed: " + exception.getCause());
        } finally {
            executor.shutdown();
        }
    }
}
