// Create an abstract class Shape with abstract area(), and implement Circle and Square.
package Abstraction_and_Interfaces.PracticeProblem4;

public class PracticeProblem4 {
    public static void main(String[] args) {
        Shape circle = new Circle(3);
        Shape square = new Square(4);

        System.out.println("Circle area: " + circle.area());
        System.out.println("Square area: " + square.area());
    }
}

abstract class Shape {
    abstract double area();
}

class Circle extends Shape {
    double radius;

    Circle(double radius) {
        this.radius = radius;
    }

    @Override
    double area() {
        return Math.PI * radius * radius;
    }
}

class Square extends Shape {
    double side;

    Square(double side) {
        this.side = side;
    }

    @Override
    double area() {
        return side * side;
    }
}
