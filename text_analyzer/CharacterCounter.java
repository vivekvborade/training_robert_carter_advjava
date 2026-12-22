package text_analyzer;

public class CharacterCounter {
    public int countVowels(String text) {
        int count = 0;

        for (char current : text.toLowerCase().toCharArray()) {
            if (isVowel(current)) {
                count++;
            }
        }
        return count;
    }

    public int countConsonants(String text) {
        int count = 0;

        for (char current : text.toLowerCase().toCharArray()) {
            if (current >= 'a' && current <= 'z' && !isVowel(current)) {
                count++;
            }
        }
        return count;
    }

    private boolean isVowel(char current) {
        return current == 'a' || current == 'e' || current == 'i'
                || current == 'o' || current == 'u';
    }
}
