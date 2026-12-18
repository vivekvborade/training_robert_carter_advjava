// Protect a shared list with a ReentrantLock
package advanced_concurrency.PracticeProblems.PracticeProblem4;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class PracticeProblem4 {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>();
        ReentrantLock lock = new ReentrantLock();
        Runnable task = () -> {
            for (int number = 1; number <= 1000; number++) {
                lock.lock();
                try {
                    numbers.add(number);
                } finally {
                    lock.unlock();
                }
            }
        };

        Thread first = new Thread(task);
        Thread second = new Thread(task);
        first.start();
        second.start();

        try {
            first.join();
            second.join();
            lock.lock();
            try {
                System.out.println("List size: " + numbers.size());
            } finally {
                lock.unlock();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Interrupted while waiting for the workers.");
        }
    }
}
