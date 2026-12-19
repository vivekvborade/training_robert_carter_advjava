import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Palindrome {
    private static final Logger log = LoggerFactory.getLogger(Palindrome.class);

    public boolean isPalindrome(String text) {
        // Original condition check:
        // if (text == null || text.isEmpty()) {
        // String message = "String cannot be null or empty";
        // System.out.println(message);
        // throw new IllegalArgumentException(message);
        // }

        if (text == null || text.isEmpty()) {
            String message = "String cannot be null or empty";
            IllegalArgumentException exception = new IllegalArgumentException(message);
            log.error(message, exception);
            throw exception;
        }

        String normalizedText = text.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        int left = 0;
        int right = normalizedText.length() - 1;

        while (left < right) {
            if (normalizedText.charAt(left) != normalizedText.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}
