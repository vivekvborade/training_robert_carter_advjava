// Write an overloaded add method for ints, three ints, and two doubles.
package Inheritance_and_Polymorphism.PracticeProblem3;

public class PracticeProblem3 {
    static int add(int first, int second) {
        return first + second;
    }

    static int add(int first, int second, int third) {
        return first + second + third;
    }

    static double add(double first, double second) {
        return first + second;
    }

    public static void main(String[] args) {
        System.out.println("Two integers: " + add(2, 3));
        System.out.println("Three integers: " + add(2, 3, 4));
        System.out.println("Two doubles: " + add(2.5, 3.5));
    }
}
