// Declare variables with var for an int, a string and a list, and print their types.
package Wrappers_and_nested_classes.PracticeProblems.PracticeProblem9;

import java.util.ArrayList;

public class PracticeProblem9 {
    public static void main(String[] args) {
        var number = 42;
        var text = "Hello";
        var numbers = new ArrayList<Integer>();
        numbers.add(number);

        System.out.println("number type: " + int.class.getSimpleName());
        System.out.println("text type: " + text.getClass().getSimpleName());
        System.out.println("numbers type: " + numbers.getClass().getSimpleName());
    }
}
