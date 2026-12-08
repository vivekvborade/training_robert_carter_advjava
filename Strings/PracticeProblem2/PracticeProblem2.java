// Reverse the string using StringBuilder
package Strings.PracticeProblem2;

import java.util.Scanner;

public class PracticeProblem2 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter text: ");
        String text = scanner.nextLine();
        String reversed = new StringBuilder(text).reverse().toString();

        System.out.println("Reversed: " + reversed);
        scanner.close();
    }
}
