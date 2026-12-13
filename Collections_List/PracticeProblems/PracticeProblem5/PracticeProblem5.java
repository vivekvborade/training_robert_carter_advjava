// Remove duplicate elements from a list while keeping order.
package Collections_List.PracticeProblems.PracticeProblem5;

import java.util.ArrayList;
import java.util.LinkedHashSet;

public class PracticeProblem5 {
    public static void main(String[] args) {
        ArrayList<Integer> numbers = new ArrayList<>();
        numbers.add(10);
        numbers.add(20);
        numbers.add(25);
        numbers.add(10);
        numbers.add(30);
        numbers.add(20);
        numbers.add(40);

        LinkedHashSet<Integer> uniqueNumbers = new LinkedHashSet<>(numbers);
        ArrayList<Integer> result = new ArrayList<>(uniqueNumbers);

        System.out.println("Without duplicates: " + result);
    }
}
