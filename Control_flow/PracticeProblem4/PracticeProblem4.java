// Check whether a number is prime.
package Control_flow.PracticeProblem4;

public class PracticeProblem4 {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter a number: ");
        int number = scanner.nextInt();

        boolean isPrime = number >= 2;

        for (int divisor = 2; isPrime && divisor <= number / 2; divisor++) {
            if (number % divisor == 0) {
                isPrime = false;
            }
        }

        if (isPrime) {
            System.out.println(number + " is prime");
        } else {
            System.out.println(number + " is not prime");
        }

        scanner.close();
    }
}
