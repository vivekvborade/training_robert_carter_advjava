// Print every element of a list using a method reference.
package lambdas_and_optional.PracticeProblems.PracticeProblem5;

import java.util.Arrays;
import java.util.List;

public class PracticeProblem5 {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Amy", "Robert", "Alexander");

        names.forEach(System.out::println);
    }
}
