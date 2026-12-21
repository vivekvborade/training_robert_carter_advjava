// Count the frequency of each character in a string using a HashMap.
import java.util.HashMap;
import java.util.Map;

public class PracticeProblem9 {
    public static void main(String[] args) {
        String text = "programming";
        Map<Character, Integer> frequencies = new HashMap<>();

        for (char character : text.toCharArray()) {
            frequencies.put(character, frequencies.getOrDefault(character, 0) + 1);
        }

        for (Map.Entry<Character, Integer> entry : frequencies.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
    }
}
