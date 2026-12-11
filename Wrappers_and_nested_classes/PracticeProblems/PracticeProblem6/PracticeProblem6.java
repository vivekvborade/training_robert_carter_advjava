// Compare two Integer objects holding 127 and 128 using == and explain the result.
package Wrappers_and_nested_classes.PracticeProblems.PracticeProblem6;

public class PracticeProblem6 {
    public static void main(String[] args) {
        Integer first127 = 127;
        Integer second127 = 127;
        Integer first128 = 128;
        Integer second128 = 128;

        System.out.println("127 using ==: " + (first127 == second127));
        System.out.println("128 using ==: " + (first128 == second128));
        System.out.println("128 using equals: " + first128.equals(second128));

        /*
         * == checks whether both variables refer to the same object.
         * Java reuses cached Integer objects for values from -128 to 127,
         * so the two 127 variables refer to the same object.
         * 128 is outside that guaranteed cache range, so == may be false;
         * some Java configurations cache a wider range, making it true.
         * Use equals() to compare the numeric values instead of the objects.
         */
    }
}
