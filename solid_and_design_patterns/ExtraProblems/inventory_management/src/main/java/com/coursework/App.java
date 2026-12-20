package com.coursework;

/**
 * A console application that manages products in a store, built with Maven and
 * covered by JUnit test.
 * Utilizing OOP, collections, streams, exceptions, logging and the SOLID
 * principle design
 *
 */
public class App {
    public static void main(String[] args) {
        ProductRepository repository = new InMemoryProductRepository();
        InventoryService service = new InventoryService(repository);
        service.addProduct(Product.builder().id(1).name("Notebook").category("Stationery")
                .price(2.50).quantity(20).build());

        service.lowStockReport(5).forEach(product ->
                System.out.println(product.getName() + ": " + product.getQuantity()));
    }
}
