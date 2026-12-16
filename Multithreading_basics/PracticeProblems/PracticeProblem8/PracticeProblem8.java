// Increment a shared counter from two threads 1000 times each, then fix the wrong result using synchronized.
package multithreading_basics.PracticeProblems.PracticeProblem8;

public class PracticeProblem8 {
    private int counter = 0;

    private void increment() {
        counter++;
    }

    private synchronized void incrementSynchronized() {
        counter++;
    }

    public static void main(String[] args) {
        PracticeProblem8 sharedCounter = new PracticeProblem8();
        try {
            runThreads(() -> sharedCounter.increment());
            System.out.println("Without synchronization (may vary): " + sharedCounter.counter);

            sharedCounter.counter = 0;
            runThreads(() -> sharedCounter.incrementSynchronized());
            System.out.println("With synchronization: " + sharedCounter.counter);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Main thread was interrupted while waiting for the workers.");
        }
    }

    private static void runThreads(Runnable increment) throws InterruptedException {
        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                increment.run();
            }
        };

        Thread firstThread = new Thread(task);
        Thread secondThread = new Thread(task);
        firstThread.start();
        secondThread.start();

        firstThread.join();
        secondThread.join();
    }
}
