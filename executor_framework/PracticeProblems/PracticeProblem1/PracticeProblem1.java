// Submit 5 tasks to a fixed thread pool of size 2 and print which thread runs each
package executor_framework.PracticeProblems.PracticeProblem1;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PracticeProblem1 {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            for (int i = 1; i <= 5; i++) {
                int taskNumber = i;
                executor.execute(() -> System.out.println(
                        "Task " + taskNumber + " ran on " + Thread.currentThread().getName()));
            }
        } finally {
            executor.shutdown();
        }
    }
}
