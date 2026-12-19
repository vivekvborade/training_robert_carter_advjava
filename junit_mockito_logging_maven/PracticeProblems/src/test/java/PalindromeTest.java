import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class PalindromeTest {
    private final Palindrome palindrome = new Palindrome();

    @ParameterizedTest
    @ValueSource(strings = {"racecar", "level", "madam", "noon", "civic"})
    void recognizesPalindromes(String text) {
        assertTrue(palindrome.isPalindrome(text));
    }

    @Test
    void recognizesNonPalindrome() {
        assertFalse(palindrome.isPalindrome("hello"));
    }

    @Test
    void rejectsEmptyText() {
        assertThrows(IllegalArgumentException.class, () -> palindrome.isPalindrome(""));
    }
}
