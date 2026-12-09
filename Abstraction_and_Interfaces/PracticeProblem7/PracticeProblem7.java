// Make one class implement two interfaces, Printable and Scannable
package Abstraction_and_Interfaces.PracticeProblem7;

public class PracticeProblem7 {
    public static void main(String[] args) {
        PrinterScanner device = new PrinterScanner();
        device.print();
        device.scan();
    }
}

interface Printable {
    void print();
}

interface Scannable {
    void scan();
}

class PrinterScanner implements Printable, Scannable {
    @Override
    public void print() {
        System.out.println("Printing a document.");
    }

    @Override
    public void scan() {
        System.out.println("Scanning a document.");
    }
}
