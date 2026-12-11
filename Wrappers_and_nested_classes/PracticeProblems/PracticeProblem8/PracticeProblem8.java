// Create an anonymous class that implements Runnable and prints a message.
package Wrappers_and_nested_classes.PracticeProblems.PracticeProblem8;

public class PracticeProblem8 {
    public static void main(String[] args) {
        Runnable task = new Runnable() {
            @Override
            public void run() {
                System.out.println("Hello from the Runnable!");
            }
        };

        task.run();
    }
}
