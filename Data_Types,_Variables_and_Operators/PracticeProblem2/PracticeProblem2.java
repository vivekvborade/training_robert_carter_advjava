// Convert a temperature from Celsius to Fahrienheit

public class PracticeProblem2 {
    public static void main(String[] args) {
        java.util.Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter temperature in Celsius: ");
        double celsius = scanner.nextDouble();
        double fahrenheit = (celsius * 9.0 / 5.0) + 32.0;

        System.out.println("Temperature in Fahrenheit: " + fahrenheit);
        scanner.close();
    }
}
