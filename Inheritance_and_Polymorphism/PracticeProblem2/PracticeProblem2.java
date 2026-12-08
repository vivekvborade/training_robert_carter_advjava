// Create Vehicle -> Car and call the parent constructor with super.
package Inheritance_and_Polymorphism.PracticeProblem2;

public class PracticeProblem2 {
    public static void main(String[] args) {
        Car car = new Car("Toyota", "Corolla");
        car.printDetails();
    }
}

class Vehicle {
    String make;

    Vehicle(String make) {
        this.make = make;
    }
}

class Car extends Vehicle {
    String model;

    Car(String make, String model) {
        super(make);
        this.model = model;
    }

    void printDetails() {
        System.out.println("Make: " + make);
        System.out.println("Model: " + model);
    }
}
