// Run 1000 sleeping tasks on virtual threads and print the total time.
package advanced_concurrency.PracticeProblems.PracticeProblem5;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class PracticeProblem5 {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        long start = System.nanoTime();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<?>> tasks = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                tasks.add(executor.submit(() -> {
                    Thread.sleep(100);
                    return null;
                }));
            }

            for (Future<?> task : tasks) {
                task.get();
            }
        }

        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        System.out.println("Completed 1000 tasks in " + elapsedMillis + " ms.");
    }
}
