package Inheritance_and_Polymorphism.PracticeProblem5;

public class PracticeProblem5 {
    // Try to override a final method and write down the compiler error
    public static void main(String[] args) {
        Dog dog = new Dog();
        dog.sound();
    }
}

class Animal {
    final void sound() {
        System.out.println("The animal makes a sound.");
    }
}

class Dog extends Animal {
    // @Override
    // void sound() {
    //     System.out.println("The dog barks.");
    // }
    // Compiler error: sound() in Dog cannot override sound() in Animal
    // overridden method is final
}
