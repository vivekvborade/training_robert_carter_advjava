// Create a Student class with two constructors and a method the prints details

package Classes_and_Objects.PracticeProblem7;

public class PracticeProblem7 {
    public static void main(String[] args) {
        Student firstStudent = new Student();
        Student secondStudent = new Student("Alex", 20);

        firstStudent.printDetails();
        secondStudent.printDetails();
    }
}

class Student {
    String name;
    int age;

    Student() {
        name = "Unknown";
        age = 0;
    }

    Student(String name, int age) {
        this.name = name;
        this.age = age;
    }

    void printDetails() {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
    }
}
