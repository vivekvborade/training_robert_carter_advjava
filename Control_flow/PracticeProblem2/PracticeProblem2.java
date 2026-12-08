// Print the day name for a number 1-7 using a swtich expression.
package Control_flow.PracticeProblem2;

import java.util.Scanner;

public class PracticeProblem2 {
    public static void main(String[] args) {
        Scanner scanner = new java.util.Scanner(System.in);

        System.out.print("Enter a number from 1 to 7: ");
        int dayNumber = scanner.nextInt();

        String dayName = switch (dayNumber) {
            case 1 -> "Sunday";
            case 2 -> "Monday";
            case 3 -> "Tuesday";
            case 4 -> "Wednesday";
            case 5 -> "Thursday";
            case 6 -> "Friday";
            case 7 -> "Saturday";
            default -> "Invalid day number";
        };

        System.out.println(dayName);
        scanner.close();
    }
}
