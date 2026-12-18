// Fetch two values with supplyAsync and add them with thenCombine.
package advanced_concurrency.PracticeProblems.PracticeProblem1;

import java.util.concurrent.CompletableFuture;

public class PracticeProblem1 {
    public static void main(String[] args) {
        CompletableFuture<Integer> first = CompletableFuture.supplyAsync(() -> 20);
        CompletableFuture<Integer> second = CompletableFuture.supplyAsync(() -> 22);

        CompletableFuture<Integer> sum = first.thenCombine(second, Integer::sum);
        System.out.println("Sum: " + sum.join());
    }
}