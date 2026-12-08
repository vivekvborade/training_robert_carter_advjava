//Find the largest and smallest element in an array.
package Arrays.PracticeProblem2;

import java.util.Scanner;

public class PracticeProblem2 {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter the number of elements: ");
            int size = scanner.nextInt();
            if (size <= 0) {
                System.err.println("The array must contain at least one element.");
                return;
            }

            int[] numbers = new int[size];
            for (int i = 0; i < numbers.length; i++) {
                System.out.print("Enter number " + (i + 1) + ": ");
                numbers[i] = scanner.nextInt();
            }

            int smallest = numbers[0];
            int largest = numbers[0];
            for (int i = 1; i < numbers.length; i++) {
                if (numbers[i] < smallest) {
                    smallest = numbers[i];
                }
                if (numbers[i] > largest) {
                    largest = numbers[i];
                }
            }

            System.out.println("Smallest: " + smallest);
            System.out.println("Largest: " + largest);
        }
    }
}
