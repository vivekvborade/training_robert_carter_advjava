// Store 5 names in an ArrayList and print them
package Collections_List.PracticeProblems.PracticeProblem1;

import java.util.ArrayList;

public class PracticeProblem1 {
    public static void main(String[] args) {
        ArrayList<String> names = new ArrayList<>();

        names.add("Alex");
        names.add("Bella");
        names.add("Chris");
        names.add("Diana");
        names.add("Ethan");

        for (String name : names) {
            System.out.println(name);
        }
    }
}