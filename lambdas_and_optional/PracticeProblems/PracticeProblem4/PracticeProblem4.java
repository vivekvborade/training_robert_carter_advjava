// Return an Optional<String> from a search method and print "Not found" when empty.
package lambdas_and_optional.PracticeProblems.PracticeProblem4;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class PracticeProblem4 {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Amy", "Robert", "Alexander");

        Optional<String> foundName = searchName(names, "Robert");
        Optional<String> missingName = searchName(names, "Jo");

        System.out.println(foundName.orElse("Not found"));
        System.out.println(missingName.orElse("Not found"));
    }

    public static Optional<String> searchName(List<String> names, String nameToFind) {
        for (String name : names) {
            if (name.equalsIgnoreCase(nameToFind)) {
                return Optional.of(name);
            }
        }

        return Optional.empty();
    }
}
