// Handle NumberFormatException when parsing "abc" to an int
package Exception_handling.PracticeProblems.PracticeProblem8;

public class PracticeProblem8 {
    public static void main(String[] args) {
        String text = "abc";

        try {
            // This text cannot be converted into an integer.
            int number = Integer.parseInt(text);
            System.out.println("Number: " + number);
        } catch (NumberFormatException exception) {
            System.out.println("'" + text + "' is not a valid integer.");
        }
    }
}
