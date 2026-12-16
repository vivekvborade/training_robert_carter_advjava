// Print even and odd numbers alternately from two threads using wait/notify.
package multithreading_basics.PracticeProblems.PracticeProblem9;

public class PracticeProblem9 {
    private int number = 1;
    private boolean stopped = false;

    private synchronized void printNumbers(int remainder) {
        while (number <= 10 && !stopped) {
            while (number <= 10 && !stopped && number % 2 != remainder) {
                try {
                    wait();
                } catch (InterruptedException exception) {
                    stopped = true;
                    notifyAll();
                    Thread.currentThread().interrupt();
                    System.err.println("A worker thread was interrupted.");
                    return;
                }
            }

            if (number <= 10 && !stopped) {
                System.out.println((remainder == 0 ? "Even: " : "Odd: ") + number);
                number++;
                notifyAll();
            }
        }
    }

    public static void main(String[] args) {
        PracticeProblem9 printer = new PracticeProblem9();
        Thread oddThread = new Thread(() -> printer.printNumbers(1));
        Thread evenThread = new Thread(() -> printer.printNumbers(0));
        oddThread.start();
        evenThread.start();
    }
}
