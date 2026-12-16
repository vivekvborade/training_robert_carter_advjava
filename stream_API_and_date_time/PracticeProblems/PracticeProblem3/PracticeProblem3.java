// Find the sum of all numbers in list using reduce.
package stream_API_and_date_time.PracticeProblems.PracticeProblem3;

import java.util.Arrays;
import java.util.List;

public class PracticeProblem3 {
    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(2, 4, 6, 8);

        int sum = numbers.stream()
                .reduce(0, (total, number) -> total + number);

        System.out.println("Sum: " + sum);
    }
}
