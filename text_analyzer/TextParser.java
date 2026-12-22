package text_analyzer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextParser {
    private static final Pattern WORD_PATTERN = Pattern.compile("[A-Za-z]+");

    public List<String> findWords(String text) {
        List<String> words = new ArrayList<>();
        Matcher matcher = WORD_PATTERN.matcher(text);

        while (matcher.find()) {
            words.add(matcher.group().toLowerCase());
        }
        return words;
    }
}
