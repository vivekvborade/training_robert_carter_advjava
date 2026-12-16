// Count words from 3 strings in parallel into a ConcurrentHashMap.
package executor_framework.PracticeProblems.PracticeProblem5;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PracticeProblem5 {
    public static void main(String[] args) {
        String[] texts = {"java threads run", "java tasks run", "threads run safely"};
        Map<String, Integer> wordCounts = new ConcurrentHashMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<?>> tasks = new ArrayList<>();

        try {
            for (String text : texts) {
                tasks.add(executor.submit(() -> {
                    for (String word : text.split("\\s+")) {
                        wordCounts.merge(word, 1, Integer::sum);
                    }
                }));
            }

            for (Future<?> task : tasks) {
                task.get();
            }
            System.out.println(new TreeMap<>(wordCounts));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for the word counts.");
        } catch (ExecutionException exception) {
            System.err.println("A word-counting task failed: " + exception.getCause());
        } finally {
            executor.shutdown();
        }
    }
}
