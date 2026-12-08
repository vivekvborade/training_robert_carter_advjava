// Print the multiplication table of any number up to 10
package Control_flow.PracticeProblem3;

import java.util.Scanner;

public class PracticeProblem3 {
    public static void main(String[] args) {
        Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter a number: ");
        int number = scanner.nextInt();

        for (int multiplier = 1; multiplier <= 10; multiplier++) {
            System.out.println(number + " x " + multiplier + " = " + (number * multiplier));
        }

        scanner.close();
    }
}
