// Calculate simple interest from principal, rate and years.

public class PracticeProblem3 {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter principal: ");
        double principal = scanner.nextDouble();
        System.out.print("Enter rate: ");
        double rate = scanner.nextDouble();
        System.out.print("Enter years: ");
        double years = scanner.nextDouble();

        double simpleInterest = (principal * rate * years) / 100.0;
        System.out.println("Simple interest: " + simpleInterest);

        scanner.close();
    }
}
