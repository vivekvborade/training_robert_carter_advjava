// Use join() so the main thread waits for a workerthread to finish.
package multithreading_basics.PracticeProblems.PracticeProblem7;

public class PracticeProblem7 {
    public static void main(String[] args) {
        Thread worker = new Thread(() -> System.out.println("Worker thread finished."));
        worker.start();

        try {
            worker.join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread was interrupted while waiting for the worker.");
            return;
        }

        System.out.println("Main thread continues after the worker.");
    }
}
