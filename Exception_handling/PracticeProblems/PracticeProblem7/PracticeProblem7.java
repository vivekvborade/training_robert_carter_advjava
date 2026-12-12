// Handle ArrayIndexOutOfBoundsException when accessing an invalid index.

package Exception_handling.PracticeProblems.PracticeProblem7;

public class PracticeProblem7 {
    public static void main(String[] args) {
        int[] numbers = {10, 20, 30};

        try {
            // The array has indexes 0, 1, and 2.
            // Index 3 does not exist, so this throws ArrayIndexOutOfBoundsException.
            System.out.println(numbers[3]);
        } catch (ArrayIndexOutOfBoundsException exception) {
            System.out.println("That index is invalid.");
        }
    }
}
