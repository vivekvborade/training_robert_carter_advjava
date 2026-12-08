// Count the words in a sentence.
package Strings.PracticeProblem4;

import java.util.Scanner;

public class PracticeProblem4 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter a sentence: ");
        String sentence = scanner.nextLine().trim();
        int wordCount = sentence.isEmpty() ? 0 : sentence.split("\\s+").length;

        System.out.println("Words: " + wordCount);
        scanner.close();
    }
}
