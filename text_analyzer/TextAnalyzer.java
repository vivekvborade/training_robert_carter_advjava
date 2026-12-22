package text_analyzer;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TextAnalyzer {
    private static class TextParser {
        List<String> findWords(String text) {
            List<String> words = new java.util.ArrayList<>();
            java.util.regex.Matcher matcher = java.util.regex.Pattern
                    .compile("\\p{L}+(?:['\\u2019]\\p{L}+)*")
                    .matcher(text);
            while (matcher.find()) {
                words.add(matcher.group());
            }
            return words;
        }
    }

    private final TextParser parser;
    private final WordAnalyzer wordAnalyzer;
    private final CharacterCounter characterCounter;
    private final CharacterCompressor characterCompressor;

    public TextAnalyzer() {
        this.parser = new TextParser();
        this.wordAnalyzer = new WordAnalyzer();
        this.characterCounter = new CharacterCounter();
        this.characterCompressor = new CharacterCompressor();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter a paragraph:");
        String paragraph = scanner.nextLine();
        scanner.close();

        new TextAnalyzer().analyze(paragraph);
    }

    public void analyze(String paragraph) {
        List<String> words = parser.findWords(paragraph);
        Map<String, Integer> frequencies = wordAnalyzer.getWordFrequencies(words);

        printAnalysis(paragraph, words, frequencies);
    }
            
    private void printAnalysis(String paragraph, List<String> words,
                               Map<String, Integer> frequencies) {
        System.out.println("Word count: " + words.size());
        System.out.println("Word frequencies:");
        for (Map.Entry<String, Integer> entry : frequencies.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        System.out.println("Longest word: " + wordAnalyzer.findLongestWord(words));
        System.out.println("Palindromic words: " + wordAnalyzer.findPalindromicWords(words));
        System.out.println("Vowels: " + characterCounter.countVowels(paragraph));
        System.out.println("Consonants: " + characterCounter.countConsonants(paragraph));
        System.out.println("Compressed text: " + characterCompressor.compress(paragraph));
    }

    public static List<String> findWords(String text) {
        return new TextParser().findWords(text);
    }

    public static Map<String, Integer> getWordFrequencies(List<String> words) {
        return new WordAnalyzer().getWordFrequencies(words);
    }

    public static String findLongestWord(List<String> words) {
        return new WordAnalyzer().findLongestWord(words);
    }

    public static List<String> findPalindromicWords(List<String> words) {
        return new WordAnalyzer().findPalindromicWords(words);
    }

    public static int countVowels(String text) {
        return new CharacterCounter().countVowels(text);
    }

    public static int countConsonants(String text) {
        return new CharacterCounter().countConsonants(text);
    }

    public static String compressRepeatedCharacters(String text) {
        return new CharacterCompressor().compress(text);
    }
}
