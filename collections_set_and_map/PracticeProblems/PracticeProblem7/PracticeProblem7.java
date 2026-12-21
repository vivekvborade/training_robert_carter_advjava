import java.util.LinkedHashSet;
import java.util.Set;

// Find unique elements from an array using a Set.
public class PracticeProblem7 {
    public static void main(String[] args) {
        int[] numbers = {1, 2, 3, 2, 4, 1, 5};
        Set<Integer> uniqueNumbers = new LinkedHashSet<>();

        for (int number : numbers) {
            uniqueNumbers.add(number);
        }

        System.out.println("Unique elements: " + uniqueNumbers);
    }
}