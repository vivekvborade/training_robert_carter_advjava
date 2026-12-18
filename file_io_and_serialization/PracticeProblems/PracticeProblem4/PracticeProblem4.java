// List all .java files in a folder using Files.walk
package file_io_and_serialization.PracticeProblems.PracticeProblem4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PracticeProblem4 {
    public static void main(String[] args) throws IOException {
        Path folder = Path.of(
                "file_io_and_serialization", "PracticeProblems",
                "PracticeProblem4");

        try (var paths = Files.walk(folder)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .forEach(System.out::println);
        }
    }
}
