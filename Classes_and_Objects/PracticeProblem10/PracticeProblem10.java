// Put two classes in different packages and call one from the other
package Classes_and_Objects.PracticeProblem10;

import Classes_and_Objects.PracticeProblem10.greetings.Greeting;

public class PracticeProblem10 {
    public static void main(String[] args) {
        Greeting greeting = new Greeting();
        greeting.sayHello();
    }
}
