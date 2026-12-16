// Calculate a person's age in years from their date of birth using Period.
package stream_API_and_date_time.PracticeProblems.PracticeProblem5;

import java.time.LocalDate;
import java.time.Period;

public class PracticeProblem5 {
    public static void main(String[] args) {
        LocalDate dateOfBirth = LocalDate.of(2000, 1, 1);
        LocalDate today = LocalDate.now();

        Period age = Period.between(dateOfBirth, today);

        System.out.println("Age: " + age.getYears() + " years");
    }
}
