// Read a person's age and print "Adult" or "Minor" using the ternary operator

public class PracticeProblem5 {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter your age: ");
        int age = scanner.nextInt();

        String status = age >= 18 ? "Adult" : "Minor";
        System.out.println(status);

        scanner.close();
    }
}
