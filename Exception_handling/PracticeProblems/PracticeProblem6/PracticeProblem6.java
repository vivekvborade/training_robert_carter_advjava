// Divide two numbers entered by the user and handle ArithmeticException.
package Exception_handling.PracticeProblems.PracticeProblem6;

import java.util.Scanner;

public class PracticeProblem6 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the first number: ");
        int firstNumber = scanner.nextInt();

        System.out.print("Enter the second number: ");
        int secondNumber = scanner.nextInt();

        try {
            int result = firstNumber / secondNumber;
            System.out.println("Result: " + result);
        } catch (ArithmeticException exception) {
            // This catch runs when the second number is 0.
            System.out.println("Cannot divide by zero.");
        }

        scanner.close();
    }
}