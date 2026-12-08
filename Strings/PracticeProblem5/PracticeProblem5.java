// Check whether two strings are anagrams
package Strings.PracticeProblem5;

import java.util.Arrays;
import java.util.Scanner;

public class PracticeProblem5 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the first string: ");
        char[] firstLetters = scanner.nextLine().replace(" ", "").toLowerCase().toCharArray();
        System.out.print("Enter the second string: ");
        char[] secondLetters = scanner.nextLine().replace(" ", "").toLowerCase().toCharArray();

        Arrays.sort(firstLetters);
        Arrays.sort(secondLetters);

        if (Arrays.equals(firstLetters, secondLetters)) {
            System.out.println("The strings are anagrams.");
        } else {
            System.out.println("The strings are not anagrams.");
        }

        scanner.close();
    }
}
