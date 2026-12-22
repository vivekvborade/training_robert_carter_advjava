# Text Analyzer

Accept a paragraph and report the word count, the frequency of each word (case-insensitive, alphabetical via TreeMap), the longest word, all palindromic words and the vowel/consonant count. Also compress repeated characters (aaabbc → a3b2c1) using StringBuilder.

## Files

- `TextAnalyzer.java` coordinates the application and prints the analysis.
- `TextParser.java` extracts words from the paragraph.
- `WordAnalyzer.java` calculates word frequencies, the longest word, and palindromes.
- `CharacterCounter.java` counts vowels and consonants.
- `CharacterCompressor.java` compresses repeated characters.

## Run

Compile and run from this directory:

```text
javac *.java
java TextAnalyzer
```
