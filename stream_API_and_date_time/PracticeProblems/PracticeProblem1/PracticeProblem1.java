// From a list of numbers, print only the even numbers using a stream.
package stream_API_and_date_time.PracticeProblems.PracticeProblem1;

import java.util.Arrays;
import java.util.List;

public class PracticeProblem1 {
    public static void main(String[] args) {
        List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5, 6);

        numbers.stream()
                .filter(number -> number % 2 == 0)
                .forEach(System.out::println);
    }
}
