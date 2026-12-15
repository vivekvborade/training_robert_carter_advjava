// Sort a list of strings by length using a lambda.
package lambdas_and_optional.PracticeProblems.PracticeProblem3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PracticeProblem3 {
    public static void main(String[] args) {
        List<String> names = new ArrayList<>();
        names.add("Alexander");
        names.add("Amy");
        names.add("Robert");
        names.add("Jo");

        Collections.sort(names, (firstName, secondName) ->
                firstName.length() - secondName.length());

        System.out.println("Sorted by length: " + names);
    }
}
