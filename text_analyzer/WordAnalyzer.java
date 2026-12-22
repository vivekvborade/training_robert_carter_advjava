package text_analyzer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

public class WordAnalyzer {
    public Map<String, Integer> getWordFrequencies(List<String> words) {
        Map<String, Integer> frequencies = new TreeMap<>();

        for (String word : words) {
            String key = word.toLowerCase();
            frequencies.put(key, frequencies.getOrDefault(key, 0) + 1);
        }
        return frequencies;
    }

    public String findLongestWord(List<String> words) {
        String longest = "";

        for (String word : words) {
            if (word.length() > longest.length()) {
                longest = word;
            }
        }
        return longest;
    }

    public List<String> findPalindromicWords(List<String> words) {
        TreeSet<String> palindromes = new TreeSet<>();

        for (String word : words) {
            if (word.length() > 1
                    && word.equals(new StringBuilder(word).reverse().toString())) {
                palindromes.add(word);
            }
        }
        return new ArrayList<>(palindromes);
    }
}
