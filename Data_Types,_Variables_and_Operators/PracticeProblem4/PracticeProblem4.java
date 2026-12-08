// Swap two numbers without using a third variable

public class PracticeProblem4 {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter the first number: ");
        int first = scanner.nextInt();
        System.out.print("Enter the second number: ");
        int second = scanner.nextInt();

        first = first + second;
        second = first - second;
        first = first - second;

        System.out.println("After swapping:");
        System.out.println("First number: " + first);
        System.out.println("Second number: " + second);

        scanner.close();
    }
}
