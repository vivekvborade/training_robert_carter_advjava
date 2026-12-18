// Read a file using try-with-resources and handle FileNotFoundException.
package Exception_handling.PracticeProblems.PracticeProblem10;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class PracticeProblem10 {
    public static void main(String[] args) {
        File file = new File("missing.txt");

        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                System.out.println(scanner.nextLine());
            }
        } catch (FileNotFoundException exception) {
            System.out.println("File not found: " + file.getName());
        }
    }
}
