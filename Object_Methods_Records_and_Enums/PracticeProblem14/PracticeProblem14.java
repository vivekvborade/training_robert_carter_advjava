// Create an enum Size(SMALL, MEDIUM, LARGE) with a price for each
package Object_Methods_Records_and_Enums.PracticeProblem14;

enum Size {
    SMALL(5.00),
    MEDIUM(7.50),
    LARGE(10.00);

    private final double price;

    // Each size receives its price when the enum constant is created.
    Size(double price) {
        this.price = price;
    }

    public double getPrice() {
        return price;
    }
}

public class PracticeProblem14 {

    public static void main(String[] args) {
        // values() gives us all the constants in the enum.
        for (Size size : Size.values()) {
            System.out.println(size + " costs $" + size.getPrice());
        }
    }
}
