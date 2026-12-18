// Serialize a Student object to a file, then deserialize it and print it
package file_io_and_serialization.PracticeProblems.PracticeProblem5;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;

public class PracticeProblem5 {
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Path file = Path.of(
                "file_io_and_serialization", "PracticeProblems",
                "PracticeProblem5", "student.ser");
        Student original = new Student("Alex", 101);

        try (ObjectOutputStream output = new ObjectOutputStream(
                Files.newOutputStream(file))) {
            output.writeObject(original);
        }

        Student restored;
        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(file))) {
            restored = (Student) input.readObject();
        }
        System.out.println(restored);
    }

    private static class Student implements Serializable {
        private static final long serialVersionUID = 1L;

        private final String name;
        private final int id;

        private Student(String name, int id) {
            this.name = name;
            this.id = id;
        }

        @Override
        public String toString() {
            return "Student{name='" + name + "', id=" + id + "}";
        }
    }
}
