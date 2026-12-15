// Write a lambda that adds two numbers using a custom functional interface.
package lambdas_and_optional.PracticeProblems.PracticeProblem1;

public class PracticeProbelm1 {
    public static void main(String[] args) {
        Adder adder = (firstNumber, secondNumber) ->
                firstNumber + secondNumber;

        int sum = adder.add(10, 5);
        System.out.println("Sum: " + sum);
    }

    @FunctionalInterface
    interface Adder {
        int add(int firstNumber, int secondNumber);
    }
}