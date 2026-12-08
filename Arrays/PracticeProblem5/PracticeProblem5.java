// Add two 3x3 matrices and print the result
package Arrays.PracticeProblem5;

import java.util.Scanner;

public class PracticeProblem5 {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            int[][] first = new int[3][3];
            int[][] second = new int[3][3];

            System.out.println("Enter 9 numbers for the first matrix:");
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    first[row][column] = scanner.nextInt();
                }
            }

            System.out.println("Enter 9 numbers for the second matrix:");
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    second[row][column] = scanner.nextInt();
                }
            }

            System.out.println("Sum:");
            for (int row = 0; row < 3; row++) {
                for (int column = 0; column < 3; column++) {
                    long sum = (long) first[row][column] + second[row][column];
                    System.out.print(sum + " ");
                }
                System.out.println();
            }
        }
    }
}
