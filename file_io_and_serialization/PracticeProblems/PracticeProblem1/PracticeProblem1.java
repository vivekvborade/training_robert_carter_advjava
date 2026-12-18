// Write 5 lines of text to a file and read them back
package file_io_and_serialization.PracticeProblems.PracticeProblem1;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PracticeProblem1 {
    public static void main(String[] args) throws IOException {
        Path file = Path.of(
                "file_io_and_serialization", "PracticeProblems",
                "PracticeProblem1", "lines.txt");
        List<String> lines = List.of(
                "First line",
                "Second line",
                "Third line",
                "Fourth line",
                "Fifth line");

        Files.write(file, lines, StandardCharsets.UTF_8);
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            System.out.println(line);
        }
    }
}
