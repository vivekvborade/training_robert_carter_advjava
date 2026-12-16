// Create two threads that print numbers 1-5 with a 500ms delay.

package multithreading_basics.PracticeProblems.PracticeProblem5;

import java.util.concurrent.CountDownLatch;

public class PracticeProblem5 {
    public static void main(String[] args) {
        CountDownLatch firstNumberPrinted = new CountDownLatch(1);
        Thread firstThread = new Thread(() -> printNumbers("Thread 1", firstNumberPrinted));
        Thread secondThread = new Thread(() -> printNumbers("Thread 2", firstNumberPrinted));

        firstThread.start();

        try {
            firstNumberPrinted.await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread was interrupted.");
            return;
        }

        secondThread.start();
    }

    private static void printNumbers(String threadName, CountDownLatch firstNumberPrinted) {
        for (int number = 1; number <= 5; number++) {
            System.out.println(threadName + ": " + number);

            if (number == 1) {
                firstNumberPrinted.countDown();
            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                System.out.println(threadName + " was interrupted.");
                return;
            }
        }
    }
}
