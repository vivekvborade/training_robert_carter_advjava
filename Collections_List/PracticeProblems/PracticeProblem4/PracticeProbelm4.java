// Find the largest number in a list using `Collections.max`.
package Collections_List.PracticeProblems.PracticeProblem4;

import java.util.ArrayList;
import java.util.Collections;

public class PracticeProbelm4 {
    public static void main(String[] args) {
        ArrayList<Integer> numbers = new ArrayList<>();
        numbers.add(12);
        numbers.add(45);
        numbers.add(70);
        numbers.add(38);

        int largestNumber = Collections.max(numbers);
        System.out.println("Largest number: " + largestNumber);
    }
}
