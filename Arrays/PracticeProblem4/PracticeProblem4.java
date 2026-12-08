// Count how many even and odd numbers are in an array.
package Arrays.PracticeProblem4;

import java.util.Scanner;

public class PracticeProblem4 {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter the number of elements: ");
            int[] numbers = new int[scanner.nextInt()];

            for (int i = 0; i < numbers.length; i++) {
                System.out.print("Enter number " + (i + 1) + ": ");
                numbers[i] = scanner.nextInt();
            }

            int evenCount = 0;
            int oddCount = 0;
            for (int number : numbers) {
                if (number % 2 == 0) {
                    evenCount++;
                } else {
                    oddCount++;
                }
            }

            System.out.println("Even numbers: " + evenCount);
            System.out.println("Odd numbers: " + oddCount);
        }
    }
}
