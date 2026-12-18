// Copy one file to another file using Files.copy
package file_io_and_serialization.PracticeProblems.PracticeProblem3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class PracticeProblem3 {
    public static void main(String[] args) throws IOException {
        Path folder = Path.of(
                "file_io_and_serialization", "PracticeProblems",
                "PracticeProblem3");
        Path source = folder.resolve("source.txt");
        Path copy = folder.resolve("copy.txt");

        Files.writeString(source, "This text was copied using Files.copy.",
                StandardCharsets.UTF_8);
        Files.copy(source, copy, StandardCopyOption.REPLACE_EXISTING);
        System.out.println(Files.readString(copy, StandardCharsets.UTF_8));
    }
}
