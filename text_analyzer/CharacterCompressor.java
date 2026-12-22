package text_analyzer;

public class CharacterCompressor {
    public String compress(String text) {
        if (text.isEmpty()) {
            return "";
        }

        StringBuilder compressed = new StringBuilder();
        char current = text.charAt(0);
        int count = 1;

        for (int index = 1; index < text.length(); index++) {
            char next = text.charAt(index);
            if (next == current) {
                count++;
            } else {
                compressed.append(current).append(count);
                current = next;
                count = 1;
            }
        }
        compressed.append(current).append(count);
        return compressed.toString();
    }
}
