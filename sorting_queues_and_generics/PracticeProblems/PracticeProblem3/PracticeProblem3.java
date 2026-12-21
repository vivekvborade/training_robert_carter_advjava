// Use a PriorityQueue to print numbers from smallest to largest.
import java.util.PriorityQueue;
import java.util.Queue;

public class PracticeProblem3 {
    public static void main(String[] args) {
        Queue<Integer> numbers = new PriorityQueue<>();
        numbers.offer(42);
        numbers.offer(7);
        numbers.offer(19);
        numbers.offer(3);

        while (!numbers.isEmpty()) {
            System.out.println(numbers.poll());
        }
    }
}
