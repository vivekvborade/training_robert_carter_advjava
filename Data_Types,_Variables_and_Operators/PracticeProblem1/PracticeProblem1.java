// Read two numbers and print their sum, difference, product, quotient and remainder

public class PracticeProblem1 {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter the first number: ");
        int first = scanner.nextInt();
        System.out.print("Enter the second number: ");
        int second = scanner.nextInt();

        System.out.println("Sum: " + (first + second));
        System.out.println("Difference: " + (first - second));
        System.out.println("Product: " + (first * second));

        if (second == 0) {
            System.out.println("Quotient: undefined");
            System.out.println("Remainder: undefined");
        } else {
            System.out.println("Quotient: " + (first / second));
            System.out.println("Remainder: " + (first % second));
        }

        scanner.close();
    }
}
