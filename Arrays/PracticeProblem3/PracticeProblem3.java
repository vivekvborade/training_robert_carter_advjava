// Reverse an array in place.
package Arrays.PracticeProblem3;

import java.util.Arrays;
import java.util.Scanner;

public class PracticeProblem3 {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter the number of elements: ");
            int size = scanner.nextInt();
            int[] numbers = new int[size];
            for (int i = 0; i < numbers.length; i++) {
                System.out.print("Enter number " + (i + 1) + ": ");
                numbers[i] = scanner.nextInt();
            }

            for (int left = 0, right = numbers.length - 1; left < right; left++, right--) {
                int temp = numbers[left];
                numbers[left] = numbers[right];
                numbers[right] = temp;
            }

            System.out.println("Reversed array: " + Arrays.toString(numbers));
        }
    }
}
