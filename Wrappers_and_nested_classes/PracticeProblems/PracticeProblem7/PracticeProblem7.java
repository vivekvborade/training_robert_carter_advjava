// Create an outer class Car with an inner class Engine
package Wrappers_and_nested_classes.PracticeProblems.PracticeProblem7;

class Car {
    private final String name;

    Car(String name) {
        this.name = name;
    }

    class Engine {
        void start() {
            System.out.println("The engine in the " + name + " is starting.");
        }
    }
}

public class PracticeProblem7 {
    public static void main(String[] args) {
        Car car = new Car("sedan");
        Car.Engine engine = car.new Engine();
        engine.start();
    }
}
