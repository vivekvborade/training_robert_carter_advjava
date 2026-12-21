import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Find common elements between two lists using retainAll.
public class PracticeProblem8 {
    public static void main(String[] args) {
        List<Integer> firstList = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        List<Integer> secondList = Arrays.asList(4, 5, 6, 7, 8);

        firstList.retainAll(secondList);

        System.out.println("Common elements: " + firstList);
    }
}