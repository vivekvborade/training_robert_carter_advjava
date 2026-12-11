// Convert string "123" to an int and back to a string
package Wrappers_and_nested_classes.PracticeProblems.PracticeProblem5;

public class PracticeProblem5 {
    public static void main(String[] args) {
        String text = "123";

        // Convert the string into an int.
        int number = Integer.parseInt(text);
        System.out.println("Number: " + number);

        // Convert the int back into a string.
        String convertedText = String.valueOf(number);
        System.out.println("String: " + convertedText);
    }
}