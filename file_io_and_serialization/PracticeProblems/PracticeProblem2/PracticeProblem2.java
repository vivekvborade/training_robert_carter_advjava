// Count the lines, words, and characters in a text file
package file_io_and_serialization.PracticeProblems.PracticeProblem2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PracticeProblem2 {
    public static void main(String[] args) throws IOException {
        Path file = Path.of(
                "file_io_and_serialization", "PracticeProblems",
                "PracticeProblem2", "sample.txt");
        String text = "Java reads files.\nCount words here.\nPractice makes progress.";
        Files.writeString(file, text, StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        String contents = Files.readString(file, StandardCharsets.UTF_8);
        int wordCount = contents.isBlank() ? 0 : contents.trim().split("\\s+").length;

        System.out.println("Lines: " + lines.size());
        System.out.println("Words: " + wordCount);
        System.out.println("Characters (including line breaks): " + contents.length());
    }
}
