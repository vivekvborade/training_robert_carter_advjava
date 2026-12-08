// Use a static counter to count how many objects of a class were created
package Classes_and_Objects.PracticeProblem8;

public class PracticeProblem8 {
    static int objectCount = 0;

    PracticeProblem8() {
        objectCount++;
    }

    public static void main(String[] args) {
        new PracticeProblem8();
        new PracticeProblem8();
        new PracticeProblem8();

        System.out.println("Objects created: " + objectCount);
    }
}
