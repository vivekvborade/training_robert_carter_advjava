// Create a thread using a lambda Runnable.
package multithreading_basics.PracticeProblems.PracticeProblem6;

public class PracticeProblem6 {
    public static void main(String[] args) {
        Runnable task = () -> System.out.println("Hello from the worker thread!");
        Thread worker = new Thread(task);
        worker.start();
    }
}
