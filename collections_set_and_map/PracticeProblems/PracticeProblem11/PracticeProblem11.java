// Find the first non-repeating character in a string using a LinkedHashMap.
import java.util.LinkedHashMap;
import java.util.Map;

public class PracticeProblem11 {
    public static Character findFirstNonRepeatingCharacter(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }

        Map<Character, Integer> characterCounts = new LinkedHashMap<>();
        for (char character : text.toCharArray()) {
            characterCounts.put(character, characterCounts.getOrDefault(character, 0) + 1);
        }

        for (Map.Entry<Character, Integer> entry : characterCounts.entrySet()) {
            if (entry.getValue() == 1) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static void main(String[] args) {
        String text = "swiss";
        Character first = findFirstNonRepeatingCharacter(text);

        if (first == null) {
            System.out.println("No non-repeating character found");
        } else {
            System.out.println("First non-repeating character: " + first);
        }
    }
}
