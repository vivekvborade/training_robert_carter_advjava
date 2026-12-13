// Sort a list of strings alphabetically and in reverse.
package Collections_List.PracticeProblems.PracticeProblem3;

import java.util.ArrayList;
import java.util.Collections;

public class PracticeProblem3 {
    public static void main(String[] args) {
        ArrayList<String> names = new ArrayList<>();
        names.add("Diana");
        names.add("Alex");
        names.add("Chris");
        names.add("Bella");

        Collections.sort(names);
        System.out.println("Alphabetical: " + names);

        Collections.reverse(names);
        System.out.println("Reverse: " + names);
    }
}
