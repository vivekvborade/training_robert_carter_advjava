// Sort Student objects by marks using Comparable.
import java.util.ArrayList;
import java.util.List;

public class PracticeProblem1 {
    public static class Student implements Comparable<Student> {
        private final String name;
        private final int marks;

        public Student(String name, int marks) {
            this.name = name;
            this.marks = marks;
        }

        public String getName() {
            return name;
        }

        public int getMarks() {
            return marks;
        }

        @Override
        public int compareTo(Student other) {
            return Integer.compare(this.marks, other.marks);
        }

        @Override
        public String toString() {
            return name + ": " + marks;
        }
    }

    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student("Asha", 85));
        students.add(new Student("Ravi", 72));
        students.add(new Student("Meena", 91));

        students.sort(null);

        for (Student student : students) {
            System.out.println(student);
        }
    }
}
