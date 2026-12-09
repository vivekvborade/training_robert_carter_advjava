// Create a sealed interface Vehicle that permits only Car and Bike
package Abstraction_and_Interfaces.PracticeProblem8;

public class PracticeProblem8 {
    public static void main(String[] args) {
        Vehicle car = new Car();
        Vehicle bike = new Bike();

        car.move();
        bike.move();
    }
}

sealed interface Vehicle permits Car, Bike {
    void move();
}

final class Car implements Vehicle {
    @Override
    public void move() {
        System.out.println("The car is driving.");
    }
}

final class Bike implements Vehicle {
    @Override
    public void move() {
        System.out.println("The bike is riding.");
    }
}
