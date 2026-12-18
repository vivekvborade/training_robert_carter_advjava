// Handle an exception in CompletableFuture using exceptionally.
package advanced_concurrency.PracticeProblems.PracticeProblem2;

import java.util.concurrent.CompletableFuture;

public class PracticeProblem2 {
    public static void main(String[] args) {
        CompletableFuture<Integer> result = CompletableFuture
                .supplyAsync(() -> Integer.parseInt("not a number"))
                .exceptionally(exception -> {
                    System.err.println("Could not parse the number: " + exception.getCause());
                    return 0;
                });

        System.out.println("Result: " + result.join());
    }
}
