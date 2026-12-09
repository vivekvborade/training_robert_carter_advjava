// Create an interface Playable with play(), implemented by Guitar and Piano.
package Abstraction_and_Interfaces.PracticeProblem5;

public class PracticeProblem5 {
    public static void main(String[] args) {
        Playable guitar = new Guitar();
        Playable piano = new Piano();

        guitar.play();
        piano.play();
    }
}

interface Playable {
    void play();
}

class Guitar implements Playable {
    @Override
    public void play() {
        System.out.println("The guitar is playing.");
    }
}

class Piano implements Playable {
    @Override
    public void play() {
        System.out.println("The piano is playing.");
    }
}
