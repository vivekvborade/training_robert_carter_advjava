// Create a custom exception InvalidAgeException and throw it when age < 18.
package Exception_handling.PracticeProblems.PracticeProblem9;

public class PracticeProblem9 {
    public static void main(String[] args) {
        int age = 15;

        try {
            checkAge(age);
            System.out.println("Age is valid.");
        } catch (InvalidAgeException exception) {
            System.out.println(exception.getMessage());
        }
    }

    public static void checkAge(int age) throws InvalidAgeException {
        if (age < 18) {
            throw new InvalidAgeException("Age must be 18 or older.");
        }
    }

    static class InvalidAgeException extends Exception {
        public InvalidAgeException(String message) {
            super(message);
        }
    }
}
