// Write a generic method that prints any array.
public class PracticeProblem4 {
    public static <T> void printArray(T[] array) {
        for (T element : array) {
            System.out.println(element);
        }
    }

    public static void main(String[] args) {
        Integer[] numbers = {1, 2, 3};
        String[] words = {"Java", "Generics"};

        printArray(numbers);
        printArray(words);
    }
}
