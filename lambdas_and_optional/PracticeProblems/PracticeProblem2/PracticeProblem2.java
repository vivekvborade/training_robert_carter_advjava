// Use a Predicate<Integer> to check if a number is even
package lambdas_and_optional.PracticeProblems.PracticeProblem2;

import java.util.function.Predicate;

public class PracticeProblem2 {
    public static void main(String[] args) {
        Predicate<Integer> isEven = number -> number % 2 == 0;

        int firstNumber = 10;
        int secondNumber = 7;

        System.out.println(firstNumber + " is even: " + isEven.test(firstNumber));
        System.out.println(secondNumber + " is even: " + isEven.test(secondNumber));
    }
}
