// Add a default method stop() to Playable and override it in one class only.
package Abstraction_and_Interfaces.PracticeProblem6;

public class PracticeProblem6 {
    public static void main(String[] args) {
        Playable guitar = new Guitar();
        Playable piano = new Piano();

        guitar.play();
        guitar.stop();

        piano.play();
        piano.stop();
    }
}

interface Playable {
    void play();

    default void stop() {
        System.out.println("Playback stopped.");
    }
}

class Guitar implements Playable {
    @Override
    public void play() {
        System.out.println("The guitar is playing.");
    }

    @Override
    public void stop() {
        System.out.println("The guitar stopped playing.");
    }
}

class Piano implements Playable {
    @Override
    public void play() {
        System.out.println("The piano is playing.");
    }
}