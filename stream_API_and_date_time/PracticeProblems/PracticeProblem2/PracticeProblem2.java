// Convert a list of names to uppercase using map
package stream_API_and_date_time.PracticeProblems.PracticeProblem2;

import java.util.Arrays;
import java.util.List;

public class PracticeProblem2 {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Amy", "Robert", "Alexander");

        names.stream()
                .map(name -> name.toUpperCase())
                .forEach(System.out::println);
    }
}
