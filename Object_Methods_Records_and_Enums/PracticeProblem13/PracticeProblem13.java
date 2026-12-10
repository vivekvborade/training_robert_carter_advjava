// Create record Product(String name, double price) and validate price > 0
package Object_Methods_Records_and_Enums.PracticeProblem13;

// A record automatically provides a constructor, accessors, and toString().
record Product(String name, double price) {
    // This compact constructor checks the price when a Product is created.
    Product {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }
    }
}

public class PracticeProblem13 {

    public static void main(String[] args) {
        Product book = new Product("Java for Beginners", 29.99);

        System.out.println("Product: " + book);
        System.out.println("Name: " + book.name());
        System.out.println("Price: " + book.price());

        // Creating a product with price 0 throws IllegalArgumentException.
        try {
            Product invalidProduct = new Product("Free book", 0);
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not create product: " + exception.getMessage());
        }
    }
}
