// Increment a shared counter from two threads 1000 times each, using synchronized.
package multithreading_basics.PracticeProblems.PracticeProblem8;

public class PracticeProblem8 {
    private int counter = 0;

    private synchronized void increment() {
        counter++;
    }

    public static void main(String[] args) {
        PracticeProblem8 sharedCounter = new PracticeProblem8();
        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                sharedCounter.increment();
            }
        };

        Thread firstThread = new Thread(task);
        Thread secondThread = new Thread(task);
        firstThread.start();
        secondThread.start();

        try {
            firstThread.join();
            secondThread.join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread was interrupted while waiting for the workers.");
            return;
        }

        System.out.println("Final counter: " + sharedCounter.counter);
    }
}
